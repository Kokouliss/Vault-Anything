package com.kokouliss.vaultanything.feature.family

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.DocumentSort
import com.kokouliss.vaultanything.core.domain.model.DocumentType
import com.kokouliss.vaultanything.core.domain.model.isOf
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.expiringSoon
import com.kokouliss.vaultanything.core.domain.model.matches
import com.kokouliss.vaultanything.core.domain.model.normalizeEmail
import com.kokouliss.vaultanything.core.domain.model.normalizeLink
import com.kokouliss.vaultanything.core.domain.model.sortedForDisplay
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import com.kokouliss.vaultanything.core.domain.repository.AuthRepository
import com.kokouliss.vaultanything.core.domain.repository.DocumentRepository
import com.kokouliss.vaultanything.core.domain.repository.LockRepository
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import com.kokouliss.vaultanything.core.ui.component.Undoable
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Which documents the list shows. Nothing set means every document this member may see. */
internal data class DocumentFilter(
    /** One member's documents, or everyone's. */
    val memberId: String? = null,
    /** One of the space's categories. */
    val category: String? = null,
    val favoritesOnly: Boolean = false,
    /** Words to look for in titles, tags, notes and the text read off scans. */
    val query: String = "",
    /** A field of [category] to group the list by, and which way round the groups go. */
    val groupBy: String? = null,
    val groupDescending: Boolean = false,
    /** The order of the list; favourites always come first. */
    val sort: DocumentSort = DocumentSort.NEWEST,
    /** One kind of document, or every kind. */
    val type: DocumentType? = null,
)

/** The documents whose field grouped by says [value], or those without it when null. */
internal data class DocumentGroup(val value: String?, val documents: List<Document>)

/** Values sorted as numbers when they both are, else as words, case aside: 95 before 120, "March" before "May". */
private val VALUE_ORDER = Comparator<String> { a, b ->
    val x = a.toDoubleOrNull()
    val y = b.toDoubleOrNull()
    if (x != null && y != null) x.compareTo(y) else a.compareTo(b, ignoreCase = true)
}

/** Under categories that are all switched off: out of the list until searched for. */
private fun Document.isPutAway(hidden: List<String>): Boolean = details.allCategories.let { it.isNotEmpty() && it.all { category -> category in hidden } }

/** Under [category] itself, or under one of its children. */
private fun Document.isUnder(category: String, space: Space): Boolean = details.allCategories.any { space.isUnder(it, category) }

internal sealed interface SpaceDetailUiState {
    data object Loading : SpaceDetailUiState

    /** The space was deleted, or this user left or was removed. The screen closes itself. */
    data object Gone : SpaceDetailUiState

    data class Ready(
        val space: Space,
        val currentUserId: String,
        /**
         * Every document this member sees right now: everyone's unlocked ones for an adult, their
         * own for a child, and the locked ones that were opened on this phone.
         */
        val allDocuments: List<Document>,
        val filter: DocumentFilter = DocumentFilter(),
        /** Days since 1970, so "expires in 12 days" is counted from the same day everywhere. */
        val today: Long = LocalDate.now().toEpochDay(),
        /** This member's own documents, the locked ones too, whether shown or not. */
        val ownDocuments: List<Document> = emptyList(),
        /** The members whose locked documents are open on this phone right now. */
        val unlockedOwners: Set<String> = emptySet(),
        val hasPin: Boolean = false,
    ) : SpaceDetailUiState {
        val isOwner: Boolean get() = space.ownerId == currentUserId
        val isAdult: Boolean get() = space.isAdult(currentUserId)

        val lockedOwnCount: Int get() = ownDocuments.count { it.isLocked }

        /** Own locked documents wait behind the PIN or the phone's lock. Without a PIN there is nothing to ask for. */
        val ownLockedHidden: Boolean get() = lockedOwnCount > 0 && hasPin && currentUserId !in unlockedOwners

        /** Nothing to show, and nothing waiting behind the PIN either. */
        val isEmpty: Boolean get() = allDocuments.isEmpty() && lockedOwnCount == 0

        /** The members whose documents this member may look at: the family for an adult, themselves for a child. */
        val visibleMembers get() = space.visibleMembers(currentUserId)

        /** The chips at the top: the top-level categories that are on and hold at least one document this member sees, under them too. */
        val chipCategories: List<String>
            get() = space.shownCategories.filter { category -> space.parentOf(category) == null && allDocuments.any { it.isUnder(category, space) } }

        /** The parent of the chosen category, or the chosen one itself when it is top level. */
        val chosenParent: String? get() = filter.category?.let { space.parentOf(it) ?: it }

        /** The second row: the children of [chosenParent] that are on and hold a document. Empty when there is nothing to narrow to. */
        val childChips: List<String>
            get() = chosenParent?.let { parent -> space.childrenOf(parent).filter { it in space.shownCategories && allDocuments.any { document -> document.details.has(it) } } }.orEmpty()

        /** The documents the filter leaves, favorites first. A switched-off category is only searched. */
        val documents: List<Document>
            get() = allDocuments.filter { document ->
                (filter.memberId == null || document.ownerId == filter.memberId) &&
                    (filter.category == null || document.isUnder(filter.category, space)) &&
                    (filter.query.isNotEmpty() || !document.isPutAway(space.hiddenCategories)) &&
                    (!filter.favoritesOnly || document.isFavorite) &&
                    (filter.type == null || document.isOf(filter.type)) &&
                    document.matches(filter.query)
            }.sortedForDisplay(filter.sort)

        /** The kinds of document this member has, to narrow the list to one; the chip is offered from two kinds on. */
        val types: List<DocumentType> get() = DocumentType.entries.filter { type -> allDocuments.any { it.isOf(type) } }

        /** The fields the chosen category asks for, to group its documents by. None without a category. */
        val groupFields: List<String> get() = filter.category?.let { space.fieldsOf(it) }.orEmpty()

        /** The documents by what the field grouped by says, in order of that, those without it last. Null when not grouped. */
        val groups: List<DocumentGroup>?
            get() = filter.groupBy?.let { field ->
                val (with, without) = documents.partition { it.details.fields[field].orEmpty().isNotBlank() }
                val sorted = with.groupBy { it.details.fields.getValue(field).trim() }.entries.sortedWith(compareBy(VALUE_ORDER) { it.key })
                (if (filter.groupDescending) sorted.reversed() else sorted).map { DocumentGroup(it.key, it.value) } +
                    listOfNotNull(without.takeIf { it.isNotEmpty() }?.let { DocumentGroup(null, it) })
            }

        /** The documents of the timeline: whose and the words searched for count, not the kind. */
        val timelineDocuments: List<Document>
            get() = allDocuments.filter {
                (filter.memberId == null || it.ownerId == filter.memberId) &&
                    (filter.query.isNotEmpty() || !it.isPutAway(space.hiddenCategories)) &&
                    it.matches(filter.query)
            }

        /** Documents that run out within three months, soonest first, whatever the filter says. */
        val expiring: List<Document> get() = allDocuments.expiringSoon(today)

        /** Whose documents an added one belongs to: the member being looked at, else the signed-in one. */
        val addFor: String get() = filter.memberId ?: currentUserId

        /** Whether this member may delete the document [id]: their own, or a child's when they are an adult. */
        fun canDelete(id: String): Boolean = allDocuments.firstOrNull { it.id == id }?.let { space.canManageDocumentsOf(currentUserId, it.ownerId) } == true
    }
}

/** What a share of several documents found on this phone: [paths] to send, and how many files could not be had. */
internal data class FetchedFiles(val paths: List<String>, val missing: Int)

@HiltViewModel(assistedFactory = SpaceDetailViewModel.Factory::class)
internal class SpaceDetailViewModel @AssistedInject constructor(
    @Assisted private val key: SpaceDetailKey,
    private val spaceRepository: SpaceRepository,
    private val documentRepository: DocumentRepository,
    authRepository: AuthRepository,
    private val lockRepository: LockRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(DocumentFilter())

    /** Email invites taken off the list at once and cancelled only once their Undo snackbar is gone. */
    val cancelledInvites = Undoable<String>(viewModelScope) { spaceRepository.cancelEmailInvite(key.spaceId, it) }

    private val space = spaceRepository.observeSpace(key.spaceId)

    // The query depends on the role: a child may only ask for their own documents. It is sent again
    // only when the role changes, not on every change to the space.
    private val documents = combine(space, authRepository.currentUser) { space, user ->
        user?.id?.let { it to (space?.isAdult(it) ?: false) }
    }.distinctUntilChanged().flatMapLatest { member ->
        if (member == null) flowOf(emptyList()) else documentRepository.observeDocuments(key.spaceId, member.first, member.second)
    }

    // The locked documents of other members opened on this phone. The server sends them only while
    // the unlock lasts; their own locked documents come with the query above.
    private val lockedOfOthers = combine(authRepository.currentUser, lockRepository.unlockedOwners) { user, owners -> owners - setOfNotNull(user?.id) }
        .distinctUntilChanged()
        .flatMapLatest { owners ->
            if (owners.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(owners.map { documentRepository.observeLockedDocuments(key.spaceId, it) }) { lists -> lists.flatMap { it } }
            }
        }

    private class Content(val documents: List<Document>, val lockedOfOthers: List<Document>, val unlocked: Set<String>, val hasPin: Boolean)

    private val content = combine(documents, lockedOfOthers, lockRepository.unlockedOwners, lockRepository.hasPin) { d, l, u, h -> Content(d, l, u, h) }

    val uiState: StateFlow<SpaceDetailUiState> = combine(
        space,
        content,
        authRepository.currentUser,
        cancelledInvites.pending,
        filter,
    ) { space, content, user, cancelled, filter ->
        if (space == null || user == null) {
            SpaceDetailUiState.Gone
        } else {
            val invited = space.invitedEmails.filter { it != cancelled?.removal }
            // A locked document shows once its owner's PIN was given on this phone. One's own show without a PIN to ask for.
            val shown = content.documents.filter { !it.isLocked || it.ownerId in content.unlocked || (it.ownerId == user.id && !content.hasPin) }
            val all = (shown + content.lockedOfOthers).distinctBy { it.id }
            // A member who left takes their filter with them, and so does a category taken off the list, switched off or emptied.
            val category = filter.category?.takeIf { category -> category in space.shownCategories && all.any { it.isUnder(category, space) } }
            val kept = filter.copy(
                memberId = filter.memberId?.takeIf { space.member(it) != null },
                category = category,
                groupBy = filter.groupBy?.takeIf { field -> category != null && field in space.fieldsOf(category) },
            )
            SpaceDetailUiState.Ready(
                space = space.copy(invitedEmails = invited),
                currentUserId = user.id,
                allDocuments = all,
                filter = kept,
                ownDocuments = content.documents.filter { it.ownerId == user.id },
                unlockedOwners = content.unlocked,
                hasPin = content.hasPin,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SpaceDetailUiState.Loading)

    private val readySpace: Space? get() = (uiState.value as? SpaceDetailUiState.Ready)?.space

    fun showMember(memberId: String?) = filter.update { it.copy(memberId = memberId) }

    /** Another category asks for other fields, so the grouping goes with the old one. */
    fun showCategory(category: String?) = filter.update { it.copy(category = category, favoritesOnly = false, groupBy = null) }

    /** Groups the chosen category's documents by one of its fields, or by nothing. */
    fun groupBy(field: String?) = filter.update { it.copy(groupBy = field) }

    fun setGroupDescending(descending: Boolean) = filter.update { it.copy(groupDescending = descending) }

    fun sortBy(sort: DocumentSort) = filter.update { it.copy(sort = sort) }

    fun showType(type: DocumentType?) = filter.update { it.copy(type = type) }

    fun showFavorites() = filter.update { it.copy(category = null, favoritesOnly = true) }

    fun search(query: String) = filter.update { it.copy(query = query) }

    /** Puts every document of the signed-in member behind their PIN, or takes them all out. */
    fun setAllLocked(locked: Boolean) {
        val own = (uiState.value as? SpaceDetailUiState.Ready)?.ownDocuments ?: return
        viewModelScope.launch { own.filter { it.isLocked != locked }.forEach { documentRepository.setLocked(it, locked) } }
    }

    /**
     * Writes the documents this member sees right now, locked ones only when they are open, as one
     * zip to [out]. [onProgress] counts them off. Null when the space is not here yet.
     */
    suspend fun export(out: OutputStream, onProgress: (done: Int) -> Unit): ExportResult? {
        val state = uiState.value as? SpaceDetailUiState.Ready ?: return null
        return withContext(Dispatchers.IO) { exportDocuments(state.space, state.allDocuments, documentRepository::fetchFile, out, onProgress) }
    }

    /**
     * Adds the documents of a backup zip, read from [input], to this space as this member's own, their
     * files first put under [into]. Null when the zip has no list of documents, or the space is not here yet.
     */
    suspend fun restore(input: InputStream, into: File, onProgress: (done: Int, total: Int) -> Unit): RestoreResult? {
        val me = (uiState.value as? SpaceDetailUiState.Ready)?.currentUserId ?: return null
        return withContext(Dispatchers.IO) {
            restoreDocuments(input, into, onProgress) { document, file ->
                when {
                    file != null -> documentRepository.addFile(key.spaceId, me, document.title, Uri.fromFile(file).toString(), document.details) is AddResult.Added
                    document.kind == DocumentKind.LINK.key -> normalizeLink(document.link.orEmpty())?.also { documentRepository.addLink(key.spaceId, me, document.title, it, document.details) } != null
                    // A note, or a file the backup did not have: its details are kept as a note.
                    else -> true.also { documentRepository.addNote(key.spaceId, me, document.title, document.details) }
                }
            }
        }
    }

    /** Checks [ownerId]'s PIN with the server. Ok shows their locked documents here for a while. */
    suspend fun unlock(ownerId: String, pin: String): PinResult = lockRepository.unlock(key.spaceId, ownerId, pin)

    /** The phone confirmed it is the person: their own locked documents show. */
    fun unlockSelf() = lockRepository.unlockSelf()

    /** An adult gives a child of the space a new PIN. */
    suspend fun resetPin(memberId: String, pin: String): PinResult = lockRepository.resetPin(key.spaceId, memberId, pin)

    fun renameSpace(name: String) {
        viewModelScope.launch { spaceRepository.renameSpace(key.spaceId, name) }
    }

    /** The screen only enables sending for a valid address; the new invite then shows up in the pending list. */
    fun inviteEmail(input: String) {
        val email = normalizeEmail(input) ?: return
        viewModelScope.launch { spaceRepository.inviteEmail(key.spaceId, email) }
    }

    fun cancelEmailInvite(email: String) = cancelledInvites.remove(email)

    fun setRole(memberId: String, role: Role) {
        viewModelScope.launch { spaceRepository.setRole(key.spaceId, memberId, role) }
    }

    fun setBirthday(memberId: String, day: Long?) {
        viewModelScope.launch { spaceRepository.setBirthday(key.spaceId, memberId, day) }
    }

    fun removeMember(memberId: String) {
        val space = readySpace ?: return
        viewModelScope.launch { spaceRepository.removeMember(space, memberId) }
    }

    /**
     * Writes the thumbnails and page counts of the file documents this member may manage anew, from
     * their files. Null when the space is not here yet; else how many could not be done.
     */
    suspend fun refreshThumbnails(onProgress: (done: Int, total: Int) -> Unit): Int? {
        val state = uiState.value as? SpaceDetailUiState.Ready ?: return null
        val wanted = state.allDocuments.filter { it.kind.hasFile && it.isUploaded && state.canDelete(it.id) }
        var failed = 0
        wanted.forEachIndexed { index, document ->
            if (!documentRepository.refreshThumbnail(document)) failed++
            onProgress(index + 1, wanted.size)
        }
        return failed
    }

    fun resetInviteCode() {
        val space = readySpace ?: return
        viewModelScope.launch { spaceRepository.resetInviteCode(space) }
    }

    fun leaveSpace() {
        viewModelScope.launch { spaceRepository.leaveSpace(key.spaceId) }
    }

    fun deleteSpace() {
        val space = readySpace ?: return
        viewModelScope.launch { spaceRepository.deleteSpace(space) }
    }

    /**
     * The files of the documents picked out, on this phone, for a share of them all: a path for each
     * that has a file and could be fetched, in the order of the list. Links and notes have none.
     */
    suspend fun fetchFiles(ids: Set<String>): FetchedFiles {
        val ready = uiState.value as? SpaceDetailUiState.Ready ?: return FetchedFiles(emptyList(), 0)
        val wanted = ready.allDocuments.filter { it.id in ids && it.kind.hasFile && it.isUploaded }
        val paths = wanted.mapNotNull { documentRepository.fetchFile(it) }
        return FetchedFiles(paths, wanted.size - paths.size)
    }

    /** Removes the documents picked out, skipping any this member may not delete. */
    fun deleteDocuments(ids: Set<String>) {
        val ready = uiState.value as? SpaceDetailUiState.Ready ?: return
        viewModelScope.launch {
            ready.allDocuments.filter { it.id in ids && ready.canDelete(it.id) }.forEach { documentRepository.delete(it) }
        }
    }

    override fun onCleared() = cancelledInvites.flush()

    @AssistedFactory
    interface Factory {
        fun create(key: SpaceDetailKey): SpaceDetailViewModel
    }
}
