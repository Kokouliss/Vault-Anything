package com.kokouliss.vaultanything.feature.family

import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.JoinResult
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.Share
import com.kokouliss.vaultanything.core.domain.model.User
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import com.kokouliss.vaultanything.core.domain.repository.AuthRepository
import com.kokouliss.vaultanything.core.domain.repository.DocumentRepository
import com.kokouliss.vaultanything.core.domain.repository.EmailAuthResult
import com.kokouliss.vaultanything.core.domain.repository.LockRepository
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// Shared by the tests of this module: two files with the same private class would clash.
internal class FakeAuthRepository(user: User = User("u1", "Panos", "panos@example.com")) : AuthRepository {
    override val currentUser: Flow<User?> = flowOf(user)
    override suspend fun signInWithGoogle(idToken: String) = true
    override suspend fun registerDevice() = Unit
    override suspend fun signOut() = Unit
    override suspend fun deleteAccount(idToken: String) = true
    override suspend fun signInWithEmail(email: String, password: String) = EmailAuthResult.Success
    override suspend fun createAccount(name: String, email: String, password: String) = EmailAuthResult.Success
    override suspend fun sendPasswordReset(email: String) = EmailAuthResult.Success
    override suspend fun sendVerificationEmail() = true
    override suspend fun refreshEmailVerification() = Unit
    override suspend fun deleteAccountWithPassword(password: String) = true
    override suspend fun confirmIdentity(idToken: String) = true
    override suspend fun confirmIdentityWithPassword(password: String) = true
    override val asksForName: Flow<Boolean> = flowOf(false)
    override suspend fun setName(name: String) = true
    override fun keepName() = Unit
    override val ownColor: Flow<String?> = flowOf(null)
    override fun setOwnColor(color: String?) = Unit
}

internal class FakeSpaceRepository(initial: Space? = null) : SpaceRepository {
    val spaces = MutableStateFlow(listOfNotNull(initial))
    val invitations = MutableStateFlow(emptyList<Space>())
    var failSpaces = false
    var joinResult = JoinResult.Joined
    val declined = mutableListOf<String>()

    override fun observeSpaces(): Flow<List<Space>> = flow {
        if (failSpaces) throw IOException("permission denied")
        emitAll(spaces)
    }

    override fun observeInvitations(): Flow<List<Space>> = invitations
    override fun observeSpace(spaceId: String): Flow<Space?> = spaces.map { all -> all.firstOrNull { it.id == spaceId } }
    override suspend fun joinWithCode(code: String) = joinResult

    override suspend fun createSpace(name: String) = Unit
    override suspend fun renameSpace(spaceId: String, name: String) = Unit
    override suspend fun acceptInvitation(spaceId: String) = Unit
    override suspend fun declineInvitation(spaceId: String) {
        declined += spaceId
    }
    override suspend fun inviteEmail(spaceId: String, email: String) = Unit
    override suspend fun cancelEmailInvite(spaceId: String, email: String) = Unit
    override suspend fun removeMember(space: Space, memberId: String) = Unit
    override suspend fun resetInviteCode(space: Space) = Unit
    override suspend fun setRole(spaceId: String, memberId: String, role: Role) = Unit
    override suspend fun setBirthday(spaceId: String, memberId: String, day: Long?) = Unit
    override suspend fun setCategories(spaceId: String, categories: List<String>) = Unit
    override suspend fun setCategoryFields(spaceId: String, fields: Map<String, List<String>>) = Unit
    override suspend fun setHiddenCategories(spaceId: String, hidden: List<String>) = Unit
    override suspend fun setCategoryParents(spaceId: String, parents: Map<String, String>) = Unit
    override suspend fun setCategoryIcons(spaceId: String, icons: Map<String, String>) = Unit
    override suspend fun leaveSpace(spaceId: String) = Unit
    override suspend fun deleteSpace(space: Space) = Unit
}

internal class FakeLockRepository(hasPin: Boolean = false) : LockRepository {
    override val hasPin = MutableStateFlow(hasPin)
    override val unlockedOwners = MutableStateFlow(emptySet<String>())
    val resets = mutableListOf<Pair<String, String>>()

    override suspend fun setPin(pin: String, current: String?) = PinResult.Ok
    override suspend fun removePin(current: String?) = PinResult.Ok
    override suspend fun unlock(spaceId: String, ownerId: String, pin: String): PinResult {
        if (pin != "1234") return PinResult.Wrong
        unlockedOwners.value += ownerId
        return PinResult.Ok
    }
    override fun unlockSelf() {
        unlockedOwners.value += "u1"
    }
    override suspend fun resetPin(spaceId: String, memberId: String, pin: String): PinResult {
        resets += memberId to pin
        return PinResult.Ok
    }
}

internal class FakeDocumentRepository(all: List<Document>) : DocumentRepository {
    val documents = MutableStateFlow(all)
    var lastQuery: Pair<String, Boolean>? = null

    override fun observeDocuments(spaceId: String, userId: String, isAdult: Boolean): Flow<List<Document>> {
        lastQuery = userId to isAdult
        return documents.map { all -> if (isAdult) all else all.filter { it.ownerId == userId } }
    }

    override fun observeLockedDocuments(spaceId: String, ownerId: String): Flow<List<Document>> =
        documents.map { all -> all.filter { it.ownerId == ownerId && it.isLocked } }

    override fun observeDocument(spaceId: String, documentId: String): Flow<Document?> =
        documents.map { all -> all.firstOrNull { it.id == documentId } }

    override suspend fun addLink(spaceId: String, ownerId: String, title: String, link: String, details: DocumentDetails) = "new"
    override suspend fun addNote(spaceId: String, ownerId: String, title: String, details: DocumentDetails) = "new"
    override suspend fun addFile(spaceId: String, ownerId: String, title: String, sourceUri: String, details: DocumentDetails): AddResult = AddResult.Added("new")
    override suspend fun replaceFile(document: Document, sourceUri: String): AddResult = AddResult.Added(document.id)

    override suspend fun update(spaceId: String, documentId: String, title: String, details: DocumentDetails) = Unit
    override suspend fun setFavorite(spaceId: String, documentId: String, favorite: Boolean) = Unit
    override suspend fun setLocked(document: Document, locked: Boolean) = Unit
    override suspend fun suggestTitle(sourceUri: String): String? = null
    val deleted = mutableListOf<String>()
    override suspend fun delete(document: Document) {
        deleted += document.id
    }
    override suspend fun move(document: Document, toSpaceId: String): Boolean = true
    /** The documents whose file this phone can fetch, by id. */
    val onPhone = mutableSetOf<String>()
    override suspend fun fetchFile(document: Document): String? = if (document.id in onPhone) "/files/${document.id}" else null
    override fun observeShares(document: Document): Flow<List<Share>> = MutableStateFlow(emptyList())
    override suspend fun share(document: Document, hours: Int): Share? = null
    override suspend fun unshare(shareId: String) = true
    override suspend fun isKept(document: Document) = false
    override suspend fun setKept(document: Document, kept: Boolean) = true
    override suspend fun forgetFiles() = Unit
    override suspend fun refreshThumbnail(document: Document) = true
}
