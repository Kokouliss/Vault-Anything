package com.kokouliss.vaultanything

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kokouliss.vaultanything.core.domain.repository.AuthRepository
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.EmptyState
import com.kokouliss.vaultanything.core.ui.component.LoadingBox
import com.kokouliss.vaultanything.core.ui.theme.Motion
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.pageChange
import com.kokouliss.vaultanything.core.ui.theme.rememberReducedMotion
import com.kokouliss.vaultanything.feature.auth.FirstNamePrompt
import com.kokouliss.vaultanything.feature.auth.ProfileKey
import com.kokouliss.vaultanything.feature.auth.SignInRoute
import com.kokouliss.vaultanything.feature.auth.profileEntries
import com.kokouliss.vaultanything.feature.documents.DocumentDetailKey
import com.kokouliss.vaultanything.core.ui.settings.RecentRef
import com.kokouliss.vaultanything.core.ui.settings.noteOpened
import com.kokouliss.vaultanything.feature.documents.EditDocumentKey
import com.kokouliss.vaultanything.feature.documents.ShareKey
import com.kokouliss.vaultanything.feature.documents.documentsEntries
import com.kokouliss.vaultanything.feature.family.ActivityKey
import com.kokouliss.vaultanything.feature.family.CategoriesKey
import com.kokouliss.vaultanything.feature.family.SpaceDetailKey
import com.kokouliss.vaultanything.feature.family.SpacesKey
import com.kokouliss.vaultanything.feature.family.familyEntries
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal enum class AuthState { Loading, SignedOut, SignedIn }

@HiltViewModel
internal class AppViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {
    val authState: StateFlow<AuthState> = authRepository.currentUser
        .map { user -> if (user == null) AuthState.SignedOut else AuthState.SignedIn }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    /** The signed-in person's own colour (`#rrggbb`), the app's accent; null for the app's mauve. */
    val color: StateFlow<String?> = authRepository.ownColor.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        // On every start and after every sign-in, because the address notifications go to can change.
        viewModelScope.launch {
            authRepository.currentUser.filterNotNull().collect { authRepository.registerDevice() }
        }
    }

    /** Each time the app comes back, for example from the mail app after tapping the confirmation link. */
    fun onAppStart() {
        viewModelScope.launch { authRepository.refreshEmailVerification() }
    }
}

@Composable
internal fun VaultAnythingApp(launch: Launch, onLaunchHandled: () -> Unit, opened: Boolean, viewModel: AppViewModel = hiltViewModel()) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    LifecycleStartEffect(Unit) {
        viewModel.onAppStart()
        onStopOrDispose {}
    }
    // Just [opened], the app shows one whole loop of the loader, however fast it knows who is signed in. The
    // screen fades in over the loop's last part, where the pieces fade too. Not with animations off.
    val still = rememberReducedMotion()
    var opening by remember { mutableStateOf(opened && !still) }
    if (opening) LaunchedEffect(Unit) {
        delay((Motion.LOADER_LOOP - Motion.LONG).toLong())
        opening = false
    }
    Crossfade(if (opening) AuthState.Loading else authState, animationSpec = tween(Motion.LONG), label = "auth") { state ->
        when (state) {
            AuthState.Loading -> Surface { LoadingBox() }
            AuthState.SignedOut -> SignInRoute()
            // Until then [launch] waits, so an invite link also works for someone who signs in first.
            AuthState.SignedIn -> {
                SignedInNavigation(launch, onLaunchHandled)
                FirstNamePrompt()
                RatingPrompt()
            }
        }
    }
}

@Composable
private fun SignedInNavigation(launch: Launch, onLaunchHandled: () -> Unit) {
    val backStack = rememberNavBackStack(SpacesKey)
    val goBack: () -> Unit = { backStack.removeLastOrNull() }
    // A screen that closes itself because its document or space is gone says so on the screen below it.
    var notice by remember { mutableStateOf<String?>(null) }
    val onGone = { message: String ->
        goBack()
        notice = message
    }

    // Reminders about documents that run out go to everyone who may see them, so the question comes
    // right after sign-in. Android shows it at most twice; after an answer it shows nothing.
    val context = LocalContext.current
    var askedForNotifications by rememberSaveable { mutableStateOf(false) }
    val askForNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (!askedForNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            askedForNotifications = true
            askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(launch) {
        launch.shared?.let {
            backStack.add(ShareKey(uri = it.uri, text = it.text))
            onLaunchHandled()
        }
        launch.document?.let {
            backStack.add(SpaceDetailKey(it.spaceId))
            backStack.add(DocumentDetailKey(it.spaceId, it.documentId))
            onLaunchHandled()
        }
    }

    // Deeper comes in from the right, back from the left, also under a back swipe.
    val slide = !rememberReducedMotion()
    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        transitionSpec = { pageChange(forward = true, slide) },
        popTransitionSpec = { pageChange(forward = false, slide) },
        predictivePopTransitionSpec = { pageChange(forward = false, slide) },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            familyEntries(
                onOpenSpace = { spaceId -> backStack.add(SpaceDetailKey(spaceId)) },
                onOpenDocument = { spaceId, documentId ->
                    // Every way to a document's page comes through here, so this is where the home screen's Recent list is kept.
                    noteOpened(context, RecentRef(spaceId, documentId))
                    backStack.add(DocumentDetailKey(spaceId, documentId))
                },
                onAddDocument = { spaceId, ownerId -> backStack.add(EditDocumentKey(spaceId, ownerId = ownerId)) },
                onOpenProfile = { backStack.add(ProfileKey) },
                onOpenActivity = { spaceId -> backStack.add(ActivityKey(spaceId)) },
                onOpenCategories = { spaceId -> backStack.add(CategoriesKey(spaceId)) },
                onBack = goBack,
                onGone = onGone,
                notice = notice,
                onNoticeShown = { notice = null },
                inviteCode = launch.inviteCode,
                onInviteHandled = onLaunchHandled,
            )
            documentsEntries(
                onBack = goBack,
                onGone = onGone,
                onEdit = { spaceId, documentId -> backStack.add(EditDocumentKey(spaceId, documentId = documentId)) },
                onShareInto = { spaceId, uri, text ->
                    // The editor takes the place of the "which family?" screen.
                    backStack.removeLastOrNull()
                    backStack.add(EditDocumentKey(spaceId, sharedUri = uri, sharedText = text))
                },
                onSharedSaved = { spaceId ->
                    // The family's vault takes the place of the editor, with the new document on top.
                    backStack.removeLastOrNull()
                    backStack.add(SpaceDetailKey(spaceId))
                },
            )
            profileEntries(onBack = goBack)
        },
    )
}

/** Shown by builds made without `app/google-services.json`, instead of crashing on the first Firebase call. */
@Composable
internal fun SetupNeededScreen() {
    Surface {
        EmptyState(
            icon = AppIcons.Refresh,
            title = stringResource(R.string.setup_needed_title),
            body = stringResource(R.string.setup_needed_body),
        )
    }
}

@PreviewLightDark
@Composable
private fun SetupNeededScreenPreview() {
    VaultAnythingTheme { SetupNeededScreen() }
}
