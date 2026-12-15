package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.InviteCode
import com.kokouliss.vaultanything.core.domain.model.JoinResult
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.Doodle
import com.kokouliss.vaultanything.core.ui.component.EmptyState
import com.kokouliss.vaultanything.core.ui.component.InitialAvatar
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
import com.kokouliss.vaultanything.core.ui.component.PopIn
import com.kokouliss.vaultanything.core.ui.component.SheetCard
import com.kokouliss.vaultanything.core.ui.component.TextInputDialog
import com.kokouliss.vaultanything.core.ui.component.UndoSnackbar
import com.kokouliss.vaultanything.core.ui.component.pageWidth
import com.kokouliss.vaultanything.core.ui.component.elastics
import com.kokouliss.vaultanything.core.ui.component.pressScale
import com.kokouliss.vaultanything.core.ui.settings.dossierCounts
import com.kokouliss.vaultanything.core.ui.settings.recentCount
import com.kokouliss.vaultanything.core.ui.settings.recentDocuments
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.memberAccent
import com.kokouliss.vaultanything.core.ui.theme.pressboardColors
import com.kokouliss.vaultanything.core.ui.theme.toHex
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import ds.tokens.DsSpace

private enum class SpacesDialog { None, Create, Join }

@Composable
internal fun SpacesRoute(
    onOpenSpace: (String) -> Unit,
    onOpenDocument: (spaceId: String, documentId: String) -> Unit,
    onOpenProfile: () -> Unit,
    notice: String?,
    onNoticeShown: () -> Unit,
    inviteCode: String? = null,
    onInviteHandled: () -> Unit = {},
    viewModel: SpacesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val showMessage = { message: Int ->
        scope.launch { snackbarHostState.showSnackbar(resources.getString(message)) }
    }
    // Read again each time this screen comes back, since a document was opened or Settings changed meanwhile.
    val recentRefs = remember { recentDocuments(context) }
    val recentCount = remember { recentCount(context) }
    val recent by remember(recentRefs) { viewModel.recent(recentRefs) }.collectAsStateWithLifecycle(emptyList())
    val showCounts = remember { dossierCounts(context) }
    val counts by remember(showCounts) { if (showCounts) viewModel.documentCounts else flowOf(emptyMap()) }.collectAsStateWithLifecycle(emptyMap())

    // An invite link opened the app, so join right away. The result arrives like any other join.
    LaunchedEffect(inviteCode) {
        if (inviteCode != null) {
            viewModel.joinWithCode(inviteCode)
            onInviteHandled()
        }
    }

    UndoSnackbar(viewModel.declines, snackbarHostState) {
        resources.getString(R.string.feature_family_invitation_declined, it.name)
    }
    LaunchedEffect(notice) {
        if (notice != null) {
            scope.launch { snackbarHostState.showSnackbar(notice) }
            onNoticeShown()
        }
    }

    SpacesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onOpenSpace = onOpenSpace,
        recent = recent.take(recentCount),
        onOpenDocument = onOpenDocument,
        documentCounts = counts,
        onCreateSpace = viewModel::createSpace,
        onJoinWithCode = viewModel::joinWithCode,
        onJoinShown = viewModel::joinShown,
        onScanCode = {
            // The camera screen comes from Google Play services, so the app needs no camera permission.
            val options = GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
            GmsBarcodeScanning.getClient(context, options).startScan()
                .addOnSuccessListener { barcode ->
                    val code = barcode.rawValue?.let(InviteCode::fromLink)
                    if (code != null) viewModel.joinWithCode(code) else showMessage(R.string.feature_family_scan_not_invite)
                }
                // Closing the scanner is reported as a cancel, not as a failure.
                .addOnFailureListener { showMessage(R.string.feature_family_scan_failed) }
        },
        onAcceptInvitation = viewModel::acceptInvitation,
        onDeclineInvitation = viewModel::declineInvitation,
        onOpenProfile = onOpenProfile,
        onRetry = viewModel::retry,
    )
}

@Composable
internal fun SpacesScreen(
    uiState: SpacesUiState,
    snackbarHostState: SnackbarHostState,
    onOpenSpace: (String) -> Unit,
    /** The documents last opened on this phone, newest first, listed under the dossiers. */
    recent: List<Document> = emptyList(),
    onOpenDocument: (spaceId: String, documentId: String) -> Unit = { _, _ -> },
    /** How many documents this member may see in each space, by space id, when the phone shows that. */
    documentCounts: Map<String, Int> = emptyMap(),
    onCreateSpace: (String) -> Unit,
    onJoinWithCode: (String) -> Unit,
    /** The result of a join has been shown; the next state is Idle. */
    onJoinShown: () -> Unit,
    onScanCode: () -> Unit,
    onAcceptInvitation: (String) -> Unit,
    onDeclineInvitation: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onRetry: () -> Unit,
) {
    var dialog by rememberSaveable { mutableStateOf(SpacesDialog.None) }
    val ready = uiState as? SpacesUiState.Ready
    val title = stringResource(R.string.feature_family_title)
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()

    val join = ready?.join
    LaunchedEffect(join) {
        if (join !is JoinState.Done) return@LaunchedEffect
        // A code that did not work stays in the dialog, with the reason under the field.
        if (dialog == SpacesDialog.Join && join.result.failed) return@LaunchedEffect
        if (dialog == SpacesDialog.Join) dialog = SpacesDialog.None
        onJoinShown()
        scope.launch { snackbarHostState.showSnackbar(resources.getString(join.result.message)) }
    }

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    if (ready != null) {
                        IconButton(onClick = onScanCode) {
                            AppIcon(AppIcons.QrCodeScanner, stringResource(R.string.feature_family_scan_code))
                        }
                        IconButton(onClick = { dialog = SpacesDialog.Join }) {
                            AppIcon(AppIcons.GroupAdd, stringResource(R.string.feature_family_join_with_code))
                        }
                        // The avatar itself is decorative, so the button carries the name.
                        val profileLabel = stringResource(R.string.feature_family_account)
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.semantics { contentDescription = profileLabel },
                        ) {
                            InitialAvatar(ready.userName, size = DsSpace.sizeControlSm)
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            PopIn(ready != null && (ready.spaces.isNotEmpty() || ready.invitations.isNotEmpty())) {
                // The mauve of every other main action, not Material's tint.
                ExtendedFloatingActionButton(
                    onClick = { dialog = SpacesDialog.Create },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { AppIcon(AppIcons.Add, null) },
                    text = { Text(stringResource(R.string.feature_family_new_space)) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .pageWidth(),
        ) {
            LoadingCrossfade(uiState == SpacesUiState.Loading) {
                when (uiState) {
                    SpacesUiState.Loading -> Unit
                    SpacesUiState.Error -> EmptyState(
                        icon = AppIcons.Group,
                        title = stringResource(R.string.feature_family_error_title),
                        body = stringResource(CoreR.string.core_ui_error_generic),
                    ) {
                        Button(onClick = onRetry) { Text(stringResource(R.string.feature_family_retry)) }
                    }
                    is SpacesUiState.Ready -> {
                        if (uiState.spaces.isEmpty() && uiState.invitations.isEmpty()) {
                            EmptyState(
                                icon = AppIcons.Group,
                                title = stringResource(R.string.feature_family_empty_title),
                                body = stringResource(R.string.feature_family_empty_body),
                                doodle = Doodle.Dossier,
                            ) {
                                Button(onClick = { dialog = SpacesDialog.Create }) {
                                    Text(stringResource(R.string.feature_family_new_space))
                                }
                                OutlinedButton(onClick = { dialog = SpacesDialog.Join }) {
                                    Text(stringResource(R.string.feature_family_join_with_code))
                                }
                                TextButton(onClick = onScanCode) {
                                    Text(stringResource(R.string.feature_family_scan_code))
                                }
                            }
                        } else {
                            SpaceList(uiState, recent, documentCounts, onOpenSpace, onOpenDocument, onAcceptInvitation, onDeclineInvitation)
                        }
                        if (uiState.join == JoinState.Joining) {
                            val joining = stringResource(R.string.feature_family_joining)
                            LinearProgressIndicator(
                                Modifier.fillMaxWidth().semantics {
                                    contentDescription = joining
                                    liveRegion = LiveRegionMode.Polite
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    when (dialog) {
        SpacesDialog.None -> Unit
        SpacesDialog.Create -> TextInputDialog(
            title = stringResource(R.string.feature_family_new_space),
            label = stringResource(R.string.feature_family_space_name),
            supportingText = stringResource(R.string.feature_family_space_name_hint),
            confirmLabel = stringResource(R.string.feature_family_create),
            onConfirm = {
                onCreateSpace(it)
                dialog = SpacesDialog.None
            },
            onDismiss = { dialog = SpacesDialog.None },
        )
        SpacesDialog.Join -> TextInputDialog(
            title = stringResource(R.string.feature_family_join_title),
            label = stringResource(R.string.feature_family_invite_code),
            confirmLabel = stringResource(R.string.feature_family_join),
            capitalization = KeyboardCapitalization.Characters,
            maxLength = 12,
            isBusy = join == JoinState.Joining,
            errorText = (join as? JoinState.Done)?.result?.takeIf { it.failed }?.let { stringResource(it.message) },
            onConfirm = onJoinWithCode,
            onDismiss = {
                dialog = SpacesDialog.None
                onJoinShown()
            },
        )
    }
}

@Composable
private fun SpaceList(
    state: SpacesUiState.Ready,
    recent: List<Document>,
    documentCounts: Map<String, Int>,
    onOpenSpace: (String) -> Unit,
    onOpenDocument: (spaceId: String, documentId: String) -> Unit,
    onAcceptInvitation: (String) -> Unit,
    onDeclineInvitation: (String) -> Unit,
) {
    // A document of a space this member has since left has no dossier to belong to.
    val recentHere = recent.filter { document -> state.spaces.any { it.id == document.spaceId } }
    LazyColumn(
        // Bottom room so the last box is not hidden behind the floating button.
        contentPadding = PaddingValues(start = DsSpace.space16, end = DsSpace.space16, top = DsSpace.space8, bottom = DsSpace.space96),
        verticalArrangement = Arrangement.spacedBy(DsSpace.space16),
    ) {
        items(state.invitations, key = { "invite-${it.id}" }) { space ->
            InvitationCard(space, onAccept = { onAcceptInvitation(space.id) }, onDecline = { onDeclineInvitation(space.id) })
        }
        items(state.spaces, key = { it.id }) { space ->
            SpaceDossier(space, documentCounts[space.id], onClick = { onOpenSpace(space.id) }, modifier = Modifier.animateItem())
        }
        if (recentHere.isNotEmpty()) {
            item("recent") { GroupHeader(stringResource(R.string.feature_family_recent)) }
            items(recentHere, key = { "recent-${it.spaceId}/${it.id}" }) { document ->
                val space = state.spaces.first { it.id == document.spaceId }
                RecentSheet(document, space, onClick = { onOpenDocument(document.spaceId, document.id) })
            }
        }
    }
}

/**
 * One of the documents last opened on this phone: its title and the space it is in, with its owner's
 * colour down the edge as on the space page, once the space has more than one member.
 */
@Composable
private fun RecentSheet(document: Document, space: Space, onClick: () -> Unit) {
    val owner = if (space.members.size > 1) memberAccent(space.member(document.ownerId)?.color).primary else null
    SheetCard(owner = owner, onClick = onClick) {
        Column(
            Modifier.padding(horizontal = DsSpace.space16, vertical = DsSpace.space12),
            verticalArrangement = Arrangement.spacedBy(DsSpace.space2),
        ) {
            Text(document.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                space.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val JoinResult.failed: Boolean
    get() = this == JoinResult.InvalidCode || this == JoinResult.Unavailable

private val JoinResult.message: Int
    get() = when (this) {
        JoinResult.Joined -> R.string.feature_family_join_done
        JoinResult.AlreadyMember -> R.string.feature_family_join_already_member
        JoinResult.InvalidCode -> R.string.feature_family_join_invalid_code
        JoinResult.Unavailable -> R.string.feature_family_join_unavailable
    }

/**
 * A family's dossier, closed: a pressboard cover with its spine, the elastic bands over its right
 * corners, and a white label window with the family's name, its members and, when the phone shows
 * it, how many documents ([count]) this member may see inside.
 */
@Composable
private fun SpaceDossier(space: Space, count: Int?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val board = pressboardColors()
    val touch = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .pressScale(touch)
            .clip(MaterialTheme.shapes.small)
            .background(board.cover)
            .elastics(board.elastic)
            .clickable(touch, LocalIndication.current, role = SemanticsRole.Button, onClick = onClick),
    ) {
        // The spine, with the rivets of the rings inside.
        Column(
            Modifier.width(DsSpace.space24).fillMaxHeight().background(board.spine),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(2) { Box(Modifier.size(DsSpace.space6).background(MaterialTheme.colorScheme.outline, CircleShape)) }
        }
        Column(
            Modifier
                .padding(start = DsSpace.space20, top = DsSpace.space24, bottom = DsSpace.space24, end = DsSpace.sizeStrapReach)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.small)
                .padding(horizontal = DsSpace.space16, vertical = DsSpace.space12),
            verticalArrangement = Arrangement.spacedBy(DsSpace.space2),
        ) {
            Text(space.name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(
                    pluralStringResource(R.plurals.feature_family_member_count, space.members.size, space.members.size),
                    count?.let { pluralStringResource(R.plurals.feature_family_document_count, it, it) },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InvitationCard(space: Space, onAccept: () -> Unit, onDecline: () -> Unit) {
    Card(
        // A note in the app's tint, left on the pile of boxes.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(DsSpace.space16), verticalArrangement = Arrangement.spacedBy(DsSpace.space4)) {
            Text(
                stringResource(R.string.feature_family_invitation_title, space.name),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                pluralStringResource(R.plurals.feature_family_member_count, space.members.size, space.members.size),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DsSpace.space8, Alignment.End),
            ) {
                // Every card has these two buttons, so each one names its space for a screen reader.
                val declineLabel = stringResource(R.string.feature_family_decline_space, space.name)
                val acceptLabel = stringResource(R.string.feature_family_accept_space, space.name)
                TextButton(
                    onClick = onDecline,
                    // A text button's mauve cannot be read on the tint at night.
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier.semantics { contentDescription = declineLabel },
                ) { Text(stringResource(R.string.feature_family_decline)) }
                Button(onClick = onAccept, modifier = Modifier.semantics { contentDescription = acceptLabel }) {
                    Text(stringResource(R.string.feature_family_accept))
                }
            }
        }
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun SpacesScreenPreview() {
    VaultAnythingTheme { PreviewHome() }
}

/** The same home on the phone of a person who picked a colour: the dossiers take it, as the buttons do. */
@PreviewLightDark
@Composable
private fun SpacesColouredPreview() {
    VaultAnythingTheme(color = Color.hsv(190f, 0.8f, 1f).toHex()) { PreviewHome() }
}

@Composable
private fun PreviewHome() {
    val family = Space("1", "Family", "u1", "ABCD2345", listOf(Member("u1", "Panos", Role.ADULT), Member("u2", "Maria", Role.ADULT)), emptyList())
    SpacesScreen(
        uiState = SpacesUiState.Ready(
            userName = "Panos",
            spaces = listOf(family),
            invitations = listOf(family.copy(id = "2", name = "Flatmates")),
            join = JoinState.Idle,
        ),
        snackbarHostState = SnackbarHostState(),
        onOpenSpace = {},
        recent = listOf(Document("d1", "1", "u2", "Passport", DocumentKind.FILE, DocumentDetails("identity"))),
        documentCounts = mapOf("1" to 12),
        onCreateSpace = {},
        onJoinWithCode = {},
        onJoinShown = {},
        onScanCode = {},
        onAcceptInvitation = {},
        onDeclineInvitation = {},
        onOpenProfile = {},
        onRetry = {},
    )
}

/** A first start: no space yet, the dossier drawing and the three ways in. */
@PreviewLightDark
@Composable
private fun SpacesEmptyPreview() {
    VaultAnythingTheme {
        SpacesScreen(
            uiState = SpacesUiState.Ready(userName = "Panos", spaces = emptyList(), invitations = emptyList(), join = JoinState.Idle),
            snackbarHostState = SnackbarHostState(),
            onOpenSpace = {},
            onCreateSpace = {},
            onJoinWithCode = {},
            onJoinShown = {},
            onScanCode = {},
            onAcceptInvitation = {},
            onDeclineInvitation = {},
            onOpenProfile = {},
            onRetry = {},
        )
    }
}
