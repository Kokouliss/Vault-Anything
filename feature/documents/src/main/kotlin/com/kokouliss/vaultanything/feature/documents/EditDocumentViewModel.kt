package com.kokouliss.vaultanything.feature.documents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORY_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_FIELD_VALUE_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_NOTE_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_TITLE_LENGTH
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.normalizeLink
import com.kokouliss.vaultanything.core.domain.model.parseTags
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import com.kokouliss.vaultanything.core.domain.repository.AuthRepository
import com.kokouliss.vaultanything.core.domain.repository.DocumentRepository
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What a new document is made of. An existing one keeps what it has. */
internal sealed interface Attachment {
    data class File(val uri: String, val name: String) : Attachment
    data class Link(val text: String) : Attachment {
        val normalized: String? get() = normalizeLink(text)
    }

    /** Nothing but the details. */
    data object None : Attachment
}

internal enum class SaveError { TooLarge, Unreadable, Failed }

internal data class EditDocumentUiState(
    /** False until an existing document has arrived, or at once for a new one. */
    val isLoaded: Boolean = false,
    val isNew: Boolean = true,
    val title: String = "",
    val attachment: Attachment? = null,
    /** The file an existing document already has: shown, not changeable. */
    val existingFileName: String? = null,
    /** One of [categories], or empty for none. */
    val category: String = "",
    /** The space's list to pick from. */
    val categories: List<String> = emptyList(),
    /** Adults may add to the space's list from here. */
    val canAddCategory: Boolean = false,
    /** What each category asks for, from the space. */
    val categoryFields: Map<String, List<String>> = emptyMap(),
    /** What was typed for the fields, by field name. */
    val fields: Map<String, String> = emptyMap(),
    val tags: String = "",
    val expiresDay: Long? = null,
    /** The day the document is about, when it has one. */
    val dateDay: Long? = null,
    val note: String = "",
    val isFavorite: Boolean = false,
    /** Whose document it will be, and who it could belong to. One choice means no picker. */
    val ownerId: String = "",
    val owners: List<Member> = emptyList(),
    val isSaving: Boolean = false,
    /** A PDF over the limit is being redrawn smaller before it is saved. */
    val isShrinking: Boolean = false,
    val error: SaveError? = null,
    /** Set once the document is saved; the screen then leaves. */
    val savedId: String? = null,
) {
    /** The fields to ask for: the category's, and any the document has from before. */
    val shownFields: List<String> get() = (categoryFields[category].orEmpty() + fields.keys).distinct()

    /** The link field explains itself once something is typed that is not a web address. */
    val linkError: Boolean get() = (attachment as? Attachment.Link)?.let { it.text.isNotBlank() && it.normalized == null } == true

    val canSave: Boolean
        get() = isLoaded && !isSaving && title.isNotBlank() && when {
            !isNew -> true
            attachment is Attachment.File -> true
            attachment is Attachment.Link -> attachment.normalized != null
            attachment is Attachment.None -> true
            else -> false
        }
}

@HiltViewModel(assistedFactory = EditDocumentViewModel.Factory::class)
internal class EditDocumentViewModel @AssistedInject constructor(
    @Assisted private val key: EditDocumentKey,
    private val documentRepository: DocumentRepository,
    private val spaceRepository: SpaceRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val state = MutableStateFlow(EditDocumentUiState(isNew = key.isNew))
    val uiState: StateFlow<EditDocumentUiState> = state

    init {
        viewModelScope.launch {
            // Who it can belong to: the family for an adult, only themselves for a child.
            val (space, user) = combine(spaceRepository.observeSpace(key.spaceId), authRepository.currentUser) { s, u -> s to u }
                .first { (s, u) -> s != null && u != null }
            val owners = space!!.visibleMembers(user!!.id)
            val owner = key.ownerId?.takeIf { id -> owners.any { it.id == id } } ?: user.id
            if (key.documentId == null) {
                // Shared text is a link when it looks like one; otherwise it is a start for the title.
                val sharedLink = key.sharedText?.takeIf { normalizeLink(it) != null }
                state.update {
                    it.copy(
                        isLoaded = true,
                        owners = owners,
                        ownerId = owner,
                        categories = space.categories,
                        categoryFields = space.categoryFields,
                        canAddCategory = space.isAdult(user.id),
                        attachment = when {
                            key.sharedUri != null -> Attachment.File(key.sharedUri, "")
                            sharedLink != null -> Attachment.Link(sharedLink)
                            else -> null
                        },
                        title = if (sharedLink == null) key.sharedText.orEmpty().trim().take(MAX_TITLE_LENGTH) else "",
                    )
                }
            } else {
                val document = documentRepository.observeDocument(key.spaceId, key.documentId).filterNotNull().first()
                state.update {
                    it.copy(
                        isLoaded = true,
                        owners = owners,
                        ownerId = document.ownerId,
                        title = document.title,
                        attachment = if (document.kind == DocumentKind.LINK) Attachment.Link(document.link.orEmpty()) else null,
                        existingFileName = document.fileName,
                        categories = space.categories,
                        categoryFields = space.categoryFields,
                        canAddCategory = space.isAdult(user.id),
                        category = document.details.category,
                        fields = document.details.fields,
                        tags = document.details.tags.joinToString(", "),
                        expiresDay = document.details.expiresDay,
                        dateDay = document.details.dateDay,
                        note = document.details.note.orEmpty(),
                        isFavorite = document.isFavorite,
                    )
                }
            }
        }
    }

    fun setTitle(title: String) = state.update { it.copy(title = title.take(MAX_TITLE_LENGTH)) }

    /**
     * [name] is what the picker called the file; it becomes the title when there is none yet. With
     * [readTitle], for a scan or a photo whose name says nothing, the first line of words on it
     * takes that place a moment later, unless the person typed a title meanwhile.
     */
    fun setFile(uri: String, name: String, readTitle: Boolean = false) {
        val fromName = name.substringBeforeLast('.').take(MAX_TITLE_LENGTH)
        state.update { it.copy(attachment = Attachment.File(uri, name), title = it.title.ifBlank { fromName }, error = null) }
        if (!readTitle) return
        viewModelScope.launch {
            val suggested = documentRepository.suggestTitle(uri) ?: return@launch
            state.update { if (it.attachment == Attachment.File(uri, name) && it.title == fromName) it.copy(title = suggested) else it }
        }
    }

    fun setLink(text: String) = state.update { it.copy(attachment = Attachment.Link(text), error = null) }

    fun setDetailsOnly() = state.update { it.copy(attachment = Attachment.None, error = null) }

    fun clearAttachment() = state.update { it.copy(attachment = null) }

    /** Another category asks for other things: what was typed for the old one's fields goes. */
    fun setCategory(category: String) =
        state.update { it.copy(category = category, fields = it.fields.filterKeys { name -> name in it.categoryFields[category].orEmpty() }) }

    fun setField(name: String, value: String) = state.update { it.copy(fields = it.fields + (name to value.take(MAX_FIELD_VALUE_LENGTH))) }

    /** Adds [name] to the family's list, as the space's Categories dialog does, and picks it. */
    fun addCategory(name: String) {
        val category = name.trim().take(MAX_CATEGORY_LENGTH)
        if (category.isEmpty()) return
        val categories = state.value.categories
        // shortcut: a duplicate is the same spelling only, as in the space's Categories dialog, until labels are compared.
        if (category !in categories) {
            if (categories.size >= MAX_CATEGORIES) return
            state.update { it.copy(categories = categories + category) }
            viewModelScope.launch { spaceRepository.setCategories(key.spaceId, categories + category) }
        }
        setCategory(category)
    }

    fun setTags(tags: String) = state.update { it.copy(tags = tags) }

    fun setExpiresDay(day: Long?) = state.update { it.copy(expiresDay = day) }

    fun setDateDay(day: Long?) = state.update { it.copy(dateDay = day) }

    fun setNote(note: String) = state.update { it.copy(note = note.take(MAX_NOTE_LENGTH)) }

    fun setFavorite(favorite: Boolean) = state.update { it.copy(isFavorite = favorite) }

    fun setOwner(ownerId: String) = state.update { it.copy(ownerId = ownerId) }

    /**
     * [prepare] may hand back a copy to upload instead of the picked file, such as a picture made
     * smaller, or null to keep it; [shrink] makes a smaller copy of a file that is too large, when
     * it can: its uri, or null.
     */
    fun save(shrink: (suspend (uri: String, name: String) -> String?)? = null, prepare: (suspend (uri: String, name: String) -> String?)? = null) {
        val form = state.value
        if (!form.canSave) return
        state.update { it.copy(isSaving = true, error = null) }
        val details = DocumentDetails(
            category = form.category,
            tags = parseTags(form.tags),
            expiresDay = form.expiresDay,
            note = form.note.trim().ifBlank { null },
            isFavorite = form.isFavorite,
            dateDay = form.dateDay,
            fields = form.fields.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() },
        )
        val title = form.title.trim()
        viewModelScope.launch {
            val documentId = key.documentId
            val attachment = form.attachment
            when {
                documentId != null -> {
                    documentRepository.update(key.spaceId, documentId, title, details)
                    state.update { it.copy(isSaving = false, savedId = documentId) }
                }
                attachment is Attachment.Link -> {
                    val id = documentRepository.addLink(key.spaceId, form.ownerId, title, attachment.normalized!!, details)
                    state.update { it.copy(isSaving = false, savedId = id) }
                }
                attachment is Attachment.None -> {
                    val id = documentRepository.addNote(key.spaceId, form.ownerId, title, details)
                    state.update { it.copy(isSaving = false, savedId = id) }
                }
                attachment is Attachment.File -> {
                    val source = prepare?.invoke(attachment.uri, attachment.name) ?: attachment.uri
                    var result = documentRepository.addFile(key.spaceId, form.ownerId, title, source, details)
                    if (result == AddResult.TooLarge && shrink != null) {
                        state.update { it.copy(isShrinking = true) }
                        val smaller = shrink(source, attachment.name)
                        state.update { it.copy(isShrinking = false) }
                        if (smaller != null) result = documentRepository.addFile(key.spaceId, form.ownerId, title, smaller, details)
                    }
                    state.update {
                        when (result) {
                            is AddResult.Added -> it.copy(isSaving = false, savedId = result.documentId)
                            AddResult.TooLarge -> it.copy(isSaving = false, error = SaveError.TooLarge, attachment = null)
                            AddResult.Unreadable -> it.copy(isSaving = false, error = SaveError.Unreadable, attachment = null)
                            AddResult.Failed -> it.copy(isSaving = false, error = SaveError.Failed)
                        }
                    }
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: EditDocumentKey): EditDocumentViewModel
    }
}
