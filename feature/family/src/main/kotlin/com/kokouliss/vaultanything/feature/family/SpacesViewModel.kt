package com.kokouliss.vaultanything.feature.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.JoinResult
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.repository.AuthRepository
import com.kokouliss.vaultanything.core.domain.repository.DocumentRepository
import com.kokouliss.vaultanything.core.domain.repository.SpaceRepository
import com.kokouliss.vaultanything.core.ui.component.Undoable
import com.kokouliss.vaultanything.core.ui.settings.RecentRef
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal sealed interface SpacesUiState {
    data object Loading : SpacesUiState

    /** The spaces could not be read, for example because the security rules are not deployed yet. */
    data object Error : SpacesUiState

    data class Ready(
        val userName: String,
        val spaces: List<Space>,
        val invitations: List<Space>,
        val join: JoinState,
    ) : SpacesUiState
}

/** Where joining a space with a code stands. */
internal sealed interface JoinState {
    data object Idle : JoinState
    data object Joining : JoinState

    /** The screen shows [result], then calls [SpacesViewModel.joinShown]. */
    data class Done(val result: JoinResult) : JoinState
}

@HiltViewModel
internal class SpacesViewModel @Inject constructor(
    private val spaceRepository: SpaceRepository,
    authRepository: AuthRepository,
    private val documentRepository: DocumentRepository,
) : ViewModel() {

    private val join = MutableStateFlow<JoinState>(JoinState.Idle)

    /** Invitations taken off the screen at once and declined only once their Undo snackbar is gone. */
    val declines = Undoable<Space>(viewModelScope) { spaceRepository.declineInvitation(it.id) }

    private val retries = MutableStateFlow(0)

    val uiState: StateFlow<SpacesUiState> = retries
        .flatMapLatest {
            combine(
                authRepository.currentUser,
                spaceRepository.observeSpaces(),
                spaceRepository.observeInvitations(),
                join,
                declines.pending,
            ) { user, spaces, invitations, joining, declined ->
                SpacesUiState.Ready(
                    userName = user?.name.orEmpty(),
                    spaces = spaces,
                    invitations = invitations.filter { it.id != declined?.removal?.id },
                    join = joining,
                ) as SpacesUiState
            }.catch { emit(SpacesUiState.Error) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SpacesUiState.Loading)

    /**
     * How many documents this member may see in each of their spaces, by space id: everyone's for
     * an adult, their own for a child. Nothing while the spaces cannot be read.
     */
    val documentCounts: Flow<Map<String, Int>> = combine(authRepository.currentUser, spaceRepository.observeSpaces()) { user, spaces -> user to spaces }
        .flatMapLatest { (user, spaces) ->
            if (user == null || spaces.isEmpty()) {
                flowOf(emptyMap())
            } else {
                combine(spaces.map { space -> documentRepository.observeDocuments(space.id, user.id, space.isAdult(user.id)).map { space.id to it.size } }) { it.toMap() }
            }
        }
        .catch { emit(emptyMap()) }

    /**
     * Of [refs], the documents last opened on this phone, the ones that still exist and this member
     * may still see, in the same order. Each is followed, so a new title or a deletion shows.
     */
    fun recent(refs: List<RecentRef>): Flow<List<Document>> =
        if (refs.isEmpty()) flowOf(emptyList()) else combine(refs.map { documentRepository.observeDocument(it.spaceId, it.documentId) }) { it.filterNotNull() }

    /** A failed stream does not restart by itself, so the error screen offers this. */
    fun retry() {
        retries.update { it + 1 }
    }

    fun createSpace(name: String) {
        viewModelScope.launch { spaceRepository.createSpace(name) }
    }

    fun joinWithCode(code: String) {
        if (join.value == JoinState.Joining) return
        join.value = JoinState.Joining
        viewModelScope.launch { join.value = JoinState.Done(spaceRepository.joinWithCode(code)) }
    }

    fun joinShown() {
        join.update { if (it is JoinState.Done) JoinState.Idle else it }
    }

    fun acceptInvitation(spaceId: String) {
        viewModelScope.launch { spaceRepository.acceptInvitation(spaceId) }
    }

    fun declineInvitation(spaceId: String) {
        val ready = uiState.value as? SpacesUiState.Ready ?: return
        ready.invitations.find { it.id == spaceId }?.let(declines::remove)
    }

    override fun onCleared() = declines.flush()
}
