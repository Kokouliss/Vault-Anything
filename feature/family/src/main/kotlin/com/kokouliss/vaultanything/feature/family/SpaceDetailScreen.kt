package com.kokouliss.vaultanything.feature.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.DocumentSort
import com.kokouliss.vaultanything.core.domain.model.DocumentType
import com.kokouliss.vaultanything.core.domain.model.InviteCode
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role as MemberRole
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.Task
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.BackButton
import com.kokouliss.vaultanything.core.ui.component.ChoiceRow
import com.kokouliss.vaultanything.core.ui.component.ConfirmDialog
import com.kokouliss.vaultanything.core.ui.component.Doodle
import com.kokouliss.vaultanything.core.ui.component.EmptyState
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
import com.kokouliss.vaultanything.core.ui.component.PinDialog
import com.kokouliss.vaultanything.core.ui.component.PopIn
import com.kokouliss.vaultanything.core.ui.component.TextInputDialog
import com.kokouliss.vaultanything.core.ui.component.UndoSnackbar
import com.kokouliss.vaultanything.core.ui.component.canUseDeviceLock
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.confirmWithDeviceLock
import com.kokouliss.vaultanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.vaultanything.core.ui.component.pageWidth
import com.kokouliss.vaultanything.core.ui.settings.GRID_COLUMNS
import com.kokouliss.vaultanything.core.ui.settings.ListStyle
import com.kokouliss.vaultanything.core.ui.settings.SheetSettings
import com.kokouliss.vaultanything.core.ui.settings.saveSheetSettings
import com.kokouliss.vaultanything.core.ui.settings.sheetSettings
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.toHex
import ds.tokens.DsSpace
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private enum class SpaceDialog { None, Rename, Export, Restore, Leave, Delete, ResetCode, DeleteDocuments, View }

@Composable
internal fun SpaceDetailRoute(
    viewModel: SpaceDetailViewModel,
    onOpenDocument: (documentId: String) -> Unit,
    onAddDocument: (ownerId: String) -> Unit,
    onBack: () -> Unit,
    onGone: (message: String) -> Unit,
    notice: String?,
    onNoticeShown: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenCategories: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ready = uiState as? SpaceDetailUiState.Ready
    // Whose PIN is being asked for, and which child is getting a new one.
    var pinFor by rememberSaveable { mutableStateOf<String?>(null) }
    var resetFor by rememberSaveable { mutableStateOf<String?>(null) }
    var pinResult by remember { mutableStateOf<PinResult?>(null) }
    var pinBusy by remember { mutableStateOf(false) }
    val activity = LocalActivity.current
    val unlockPrompt = stringResource(R.string.feature_family_unlock_prompt)
    // The export under way: documents done so far, and the job to cancel it.
    var exported by remember { mutableStateOf<Int?>(null) }
    // Files of a selection on their way to the share sheet.
    var sharing by remember { mutableStateOf(false) }
    // The restore under way: documents added so far, and the total.
    var restored by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    // The thumbnail refresh under way: documents done so far, and the total.
    var refreshed by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    val exportTo = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        exported = 0
        job = scope.launch {
            val result = try {
                context.contentResolver.openOutputStream(uri)?.use { out -> viewModel.export(out) { exported = it } }
            } catch (e: IOException) {
                null
            } finally {
                exported = null
            }
            if (result == null) {
                // Half a zip is worse than none.
                try {
                    DocumentsContract.deleteDocument(context.contentResolver, uri)
                } catch (e: Exception) {
                    // The picked place does not take deletes: the file stays, and the message says it is no good.
                }
                Toast.makeText(context, R.string.feature_family_export_failed, Toast.LENGTH_LONG).show()
            } else {
                val done = resources.getQuantityString(R.plurals.feature_family_export_done, result.documents, result.documents)
                val missing = resources.getQuantityString(R.plurals.feature_family_export_missing, result.missingFiles, result.missingFiles).takeIf { result.missingFiles > 0 }
                Toast.makeText(context, listOfNotNull(done, missing).joinToString(" "), Toast.LENGTH_LONG).show()
            }
        }
    }
    val restoreFrom = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        restored = 0 to 0
        job = scope.launch {
            // Each restore gets its own folder: the words of the last one's files may still be being read.
            val into = File(context.cacheDir, "restore/${System.currentTimeMillis()}")
            var readable = true
            val result = try {
                context.contentResolver.openInputStream(uri)?.use { input -> viewModel.restore(input, into) { done, total -> restored = done to total } }
                    ?: throw IOException("The picked zip could not be opened")
            } catch (e: IOException) {
                readable = false
                null
            } catch (e: IllegalArgumentException) {
                // A list this app did not write.
                readable = false
                null
            } finally {
                restored = null
            }
            val message = when {
                !readable -> resources.getString(R.string.feature_family_restore_failed)
                result == null -> resources.getString(R.string.feature_family_restore_no_list)
                else -> listOfNotNull(
                    resources.getQuantityString(R.plurals.feature_family_restore_done, result.documents, result.documents),
                    resources.getQuantityString(R.plurals.feature_family_restore_missed, result.failed, result.failed).takeIf { result.failed > 0 },
                ).joinToString(" ")
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    if (uiState is SpaceDetailUiState.Gone) {
        LaunchedEffect(Unit) { onGone(resources.getString(R.string.feature_family_space_gone)) }
    }
    LaunchedEffect(notice) {
        if (notice != null) {
            scope.launch { snackbarHostState.showSnackbar(notice) }
            onNoticeShown()
        }
    }
    UndoSnackbar(viewModel.cancelledInvites, snackbarHostState) {
        resources.getString(R.string.feature_family_invite_cancelled, it)
    }

    SpaceDetailScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onOpenDocument = onOpenDocument,
        onAddDocument = onAddDocument,
        onShowMember = viewModel::showMember,
        onShowCategory = viewModel::showCategory,
        onGroupBy = viewModel::groupBy,
        onGroupDescending = viewModel::setGroupDescending,
        onSort = viewModel::sortBy,
        onShowType = viewModel::showType,
        onShowFavorites = viewModel::showFavorites,
        onSearch = viewModel::search,
        onRenameSpace = viewModel::renameSpace,
        onOpenCategories = onOpenCategories,
        onShareCode = { space ->
            val text = resources.getString(
                R.string.feature_family_share_text,
                space.name,
                space.inviteCode,
                InviteCode.link(space.inviteCode),
            )
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, null))
        },
        onResetCode = viewModel::resetInviteCode,
        onInviteEmail = viewModel::inviteEmail,
        onCancelEmailInvite = viewModel::cancelEmailInvite,
        onSetRole = viewModel::setRole,
        onSetBirthday = viewModel::setBirthday,
        onRemoveMember = viewModel::removeMember,
        onLeaveSpace = viewModel::leaveSpace,
        onDeleteSpace = viewModel::deleteSpace,
        onDeleteDocuments = viewModel::deleteDocuments,
        onShareDocuments = { ids ->
            if (sharing) return@SpaceDetailScreen
            scope.launch {
                sharing = true
                val fetched = viewModel.fetchFiles(ids)
                sharing = false
                if (fetched.missing > 0) {
                    Toast.makeText(context, resources.getQuantityString(R.plurals.feature_family_share_missing, fetched.missing, fetched.missing), Toast.LENGTH_LONG).show()
                }
                if (fetched.paths.isNotEmpty()) context.shareFiles(fetched.paths)
            }
        },
        // One's own open with the phone's own check first, when it has one; the PIN otherwise.
        onUnlock = { ownerId ->
            pinResult = null
            if (ownerId == ready?.currentUserId && activity != null && canUseDeviceLock(context)) {
                activity.confirmWithDeviceLock(unlockPrompt) { confirmed -> if (confirmed) viewModel.unlockSelf() else pinFor = ownerId }
            } else {
                pinFor = ownerId
            }
        },
        onSetAllLocked = viewModel::setAllLocked,
        onResetPin = {
            pinResult = null
            resetFor = it
        },
        onOpenActivity = onOpenActivity,
        onExport = { ready?.let { exportTo.launch("${it.space.name}.zip") } },
        onRestore = { restoreFrom.launch(arrayOf("application/zip")) },
        onRefreshThumbnails = {
            refreshed = 0 to 0
            job = scope.launch {
                val failed = try {
                    viewModel.refreshThumbnails { done, total -> refreshed = done to total }
                } finally {
                    refreshed = null
                }
                val message = listOfNotNull(
                    resources.getString(R.string.feature_family_refresh_done),
                    failed?.takeIf { it > 0 }?.let { resources.getQuantityString(R.plurals.feature_family_refresh_missed, it, it) },
                ).joinToString(" ")
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        },
    )

    exported?.let { done ->
        val total = ready?.allDocuments?.size ?: 0
        WorkingDialog(stringResource(R.string.feature_family_export), stringResource(R.string.feature_family_exporting, done, total), done, total) { job?.cancel() }
    }
    restored?.let { (done, total) ->
        WorkingDialog(stringResource(R.string.feature_family_restore), stringResource(R.string.feature_family_restoring, done, total), done, total) { job?.cancel() }
    }
    refreshed?.let { (done, total) ->
        WorkingDialog(stringResource(R.string.feature_family_refresh), stringResource(R.string.feature_family_refreshing, done, total), done, total) { job?.cancel() }
    }

    pinFor?.let { ownerId ->
        PinDialog(
            title = if (ownerId == ready?.currentUserId) {
                stringResource(R.string.feature_family_your_pin)
            } else {
                stringResource(R.string.feature_family_pin_of, ready?.space?.member(ownerId)?.name.orEmpty())
            },
            result = pinResult,
            isBusy = pinBusy,
            onConfirm = { pin ->
                scope.launch {
                    pinBusy = true
                    pinResult = viewModel.unlock(ownerId, pin)
                    pinBusy = false
                }
            },
            onUnlocked = { pinFor = null },
            onDismiss = { pinFor = null },
        )
    }
    resetFor?.let { memberId ->
        val name = ready?.space?.member(memberId)?.name.orEmpty()
        PinDialog(
            title = stringResource(R.string.feature_family_new_pin_for, name),
            confirmLabel = stringResource(R.string.feature_family_reset),
            result = pinResult,
            isBusy = pinBusy,
            onConfirm = { pin ->
                scope.launch {
                    pinBusy = true
                    pinResult = viewModel.resetPin(memberId, pin)
                    pinBusy = false
                    if (pinResult == PinResult.Ok) {
                        resetFor = null
                        snackbarHostState.showSnackbar(resources.getString(R.string.feature_family_pin_reset_done, name))
                    }
                }
            },
            onDismiss = { resetFor = null },
        )
    }
}

@Composable
internal fun SpaceDetailScreen(
    uiState: SpaceDetailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenDocument: (documentId: String) -> Unit,
    onAddDocument: (ownerId: String) -> Unit,
    onShowMember: (memberId: String?) -> Unit,
    onShowCategory: (String?) -> Unit,
    onGroupBy: (String?) -> Unit,
    onGroupDescending: (Boolean) -> Unit,
    onSort: (DocumentSort) -> Unit,
    onShowType: (DocumentType?) -> Unit,
    onShowFavorites: () -> Unit,
    onSearch: (String) -> Unit,
    onRenameSpace: (String) -> Unit,
    /** The whole list the space's documents pick their category from. */
    onOpenCategories: () -> Unit,
    onShareCode: (Space) -> Unit,
    onResetCode: () -> Unit,
    onInviteEmail: (String) -> Unit,
    onCancelEmailInvite: (String) -> Unit,
    onSetRole: (memberId: String, MemberRole) -> Unit,
    /** An adult sets a child's birthday (days since 1970), or forgets it with null. */
    onSetBirthday: (memberId: String, day: Long?) -> Unit,
    onRemoveMember: (memberId: String) -> Unit,
    onLeaveSpace: () -> Unit,
    onDeleteSpace: () -> Unit,
    /** Removes the documents picked out, for every member. */
    onDeleteDocuments: (Set<String>) -> Unit,
    onShareDocuments: (Set<String>) -> Unit = {},
    /** Asks for the PIN of [ownerId], one's own or another member's, to show their locked documents. */
    onUnlock: (ownerId: String) -> Unit,
    onSetAllLocked: (Boolean) -> Unit,
    onResetPin: (memberId: String) -> Unit,
    onOpenActivity: () -> Unit,
    /** Saves every document on show as one zip, once the person has said where. */
    onExport: () -> Unit,
    /** Asks for a zip from [onExport] and adds its documents to this space as the member's own. */
    onRestore: () -> Unit,
    /** Writes the thumbnails of the file documents the member may manage anew, from their files. */
    onRefreshThumbnails: () -> Unit = {},
    /** How the sheets read and lie; null reads what this phone chose. */
    initialSheets: SheetSettings? = null,
) {
    var dialog by rememberSaveable { mutableStateOf(SpaceDialog.None) }
    // Read once per visit: Settings is another page, so coming back reads its new choice; the style changes here.
    val context = LocalContext.current
    var sheets by remember { mutableStateOf(initialSheets ?: sheetSettings(context)) }
    var showMembers by rememberSaveable { mutableStateOf(false) }
    // The same documents as a line by date instead of in folders.
    var showTimeline by rememberSaveable { mutableStateOf(false) }
    var memberToRemove by rememberSaveable { mutableStateOf<String?>(null) }
    // The sheets held down and picked out, to delete together. Back lets go of them.
    var selected by remember { mutableStateOf(emptySet<String>()) }
    BackHandler(selected.isNotEmpty()) { selected = emptySet() }
    val ready = uiState as? SpaceDetailUiState.Ready
    val closeDialog = { dialog = SpaceDialog.None }

    val title = ready?.space?.name.orEmpty()
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        // The open sheet covers this host, so it shows its own copy of the snackbar instead.
        snackbarHost = { if (!showMembers) SnackbarHost(snackbarHostState) },
        topBar = {
            if (selected.isNotEmpty()) {
                TopAppBar(
                    title = { Text(pluralStringResource(R.plurals.feature_family_selected_count, selected.size, selected.size)) },
                    navigationIcon = {
                        IconButton(onClick = { selected = emptySet() }) { AppIcon(AppIcons.Close, stringResource(R.string.feature_family_clear_selection)) }
                    },
                    actions = {
                        // Every file picked out goes to one share sheet; links and notes have none to send.
                        val shareable = ready?.allDocuments?.any { it.id in selected && it.kind.hasFile && it.isUploaded } == true
                        IconButton(
                            onClick = {
                                onShareDocuments(selected)
                                selected = emptySet()
                            },
                            enabled = shareable,
                        ) { AppIcon(AppIcons.Share, stringResource(R.string.feature_family_share_selected)) }
                        IconButton(onClick = { dialog = SpaceDialog.DeleteDocuments }, enabled = ready != null && selected.all { ready.canDelete(it) }) {
                            AppIcon(AppIcons.Delete, stringResource(CoreR.string.core_ui_delete))
                        }
                    },
                )
            } else {
                TopAppBar(
                title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (ready != null) {
                        IconButton(onClick = { showTimeline = !showTimeline }) {
                            if (showTimeline) {
                                AppIcon(AppIcons.Folder, stringResource(R.string.feature_family_show_folders))
                            } else {
                                AppIcon(AppIcons.Event, stringResource(R.string.feature_family_show_timeline))
                            }
                        }
                        IconButton(onClick = { showMembers = true }) {
                            AppIcon(AppIcons.Group, stringResource(R.string.feature_family_members))
                        }
                        SpaceMenu(ready, onSelect = { dialog = it }, onSetAllLocked = onSetAllLocked, onOpenActivity = onOpenActivity, onOpenCategories = onOpenCategories, onRefreshThumbnails = onRefreshThumbnails)
                    }
                },
                )
            }
        },
        floatingActionButton = {
            // The mauve of every other main action, not Material's tint.
            PopIn(ready != null && !ready.isEmpty) {
                ExtendedFloatingActionButton(
                    onClick = { ready?.let { onAddDocument(it.addFor) } },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { AppIcon(AppIcons.Add, null) },
                    text = { Text(stringResource(R.string.feature_family_add_document)) },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .pageWidth(),
        ) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                // The welcome for a fresh space. A family already in it gets the list with its filters and
                // its locked rows, even when nothing shows yet.
                if (ready.isEmpty && ready.visibleMembers.size <= 1) {
                    EmptyState(
                        icon = AppIcons.Folder,
                        title = stringResource(R.string.feature_family_documents_empty_title),
                        body = stringResource(R.string.feature_family_documents_empty_body),
                        doodle = Doodle.Folder,
                    ) {
                        Button(onClick = { onAddDocument(ready.addFor) }) {
                            Text(stringResource(R.string.feature_family_add_document))
                        }
                    }
                } else {
                    Documents(ready, onOpenDocument, onShowMember, onShowCategory, onShowFavorites, onSearch, onUnlock, timeline = showTimeline, onGroupBy = onGroupBy, onGroupDescending = onGroupDescending, onSort = onSort, onShowType = onShowType, selected = selected, onToggleSelect = { id -> selected = if (id in selected) selected - id else selected + id }, settings = sheets)
                }
            }
        }
    }

    if (ready != null && showMembers) {
        MembersSheet(
            state = ready,
            snackbarHostState = snackbarHostState,
            onDismiss = { showMembers = false },
            onShareCode = { onShareCode(ready.space) },
            onResetCode = { dialog = SpaceDialog.ResetCode },
            onInviteEmail = onInviteEmail,
            onCancelEmailInvite = onCancelEmailInvite,
            onSetRole = onSetRole,
            onSetBirthday = onSetBirthday,
            onRemoveMember = { memberToRemove = it },
            onResetPin = onResetPin,
        )
    }

    when (dialog) {
        SpaceDialog.None -> Unit
        SpaceDialog.Rename -> TextInputDialog(
            title = stringResource(R.string.feature_family_rename_space),
            label = stringResource(R.string.feature_family_space_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = ready?.space?.name.orEmpty(),
            onConfirm = {
                onRenameSpace(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        SpaceDialog.Export -> {
            val count = ready?.allDocuments?.size ?: 0
            AlertDialog(
                onDismissRequest = closeDialog,
                title = { Text(stringResource(R.string.feature_family_export_confirm_title)) },
                text = { Text(pluralStringResource(R.plurals.feature_family_export_confirm_text, count, count), Modifier.verticalScroll(rememberScrollState())) },
                confirmButton = {
                    TextButton(onClick = {
                        closeDialog()
                        onExport()
                    }) { Text(stringResource(CoreR.string.core_ui_save)) }
                },
                dismissButton = { TextButton(onClick = closeDialog) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
            )
        }
        SpaceDialog.Restore -> ConfirmDialog(
            title = stringResource(R.string.feature_family_restore),
            text = stringResource(R.string.feature_family_restore_confirm_text),
            confirmLabel = stringResource(R.string.feature_family_restore_choose),
            onConfirm = {
                closeDialog()
                onRestore()
            },
            onDismiss = closeDialog,
        )
        SpaceDialog.Leave -> ConfirmDialog(
            title = stringResource(R.string.feature_family_leave_space),
            text = stringResource(R.string.feature_family_leave_confirm_text),
            confirmLabel = stringResource(R.string.feature_family_leave),
            onConfirm = {
                closeDialog()
                onLeaveSpace()
            },
            onDismiss = closeDialog,
        )
        SpaceDialog.Delete -> ConfirmDialog(
            title = stringResource(R.string.feature_family_delete_space),
            text = stringResource(R.string.feature_family_delete_confirm_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                closeDialog()
                onDeleteSpace()
            },
            onDismiss = closeDialog,
        )
        SpaceDialog.View -> AlertDialog(
            onDismissRequest = closeDialog,
            title = { Text(stringResource(R.string.feature_family_view)) },
            text = {
                Column(Modifier.selectableGroup()) {
                    ListStyle.entries.forEach { style ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = sheets.style == style, role = Role.RadioButton) {
                                    sheets = sheets.copy(style = style)
                                    saveSheetSettings(context, sheets)
                                    closeDialog()
                                }
                                .padding(vertical = DsSpace.space12),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = sheets.style == style, onClick = null)
                            Text(stringResource(style.label), Modifier.padding(start = DsSpace.space16), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    // Under Grid: how many to a row. Picking a count picks the grid too.
                    ChoiceRow(
                        title = stringResource(R.string.feature_family_view_columns),
                        options = GRID_COLUMNS.map { it to it.toString() },
                        selected = sheets.columns,
                        onSelect = { columns ->
                            sheets = sheets.copy(style = ListStyle.GRID, columns = columns)
                            saveSheetSettings(context, sheets)
                            closeDialog()
                        },
                        contentPadding = PaddingValues(vertical = DsSpace.space12),
                    )
                }
            },
            confirmButton = { TextButton(onClick = closeDialog) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
        )
        SpaceDialog.DeleteDocuments -> ConfirmDialog(
            title = pluralStringResource(R.plurals.feature_family_delete_documents_title, selected.size, selected.size),
            text = stringResource(R.string.feature_family_delete_documents_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                closeDialog()
                onDeleteDocuments(selected)
                selected = emptySet()
            },
            onDismiss = closeDialog,
        )
        SpaceDialog.ResetCode -> ConfirmDialog(
            title = stringResource(R.string.feature_family_reset_code_confirm_title),
            text = stringResource(R.string.feature_family_reset_code_confirm_text),
            confirmLabel = stringResource(R.string.feature_family_reset_code),
            onConfirm = {
                closeDialog()
                onResetCode()
            },
            onDismiss = closeDialog,
        )
    }

    val removing = ready?.space?.members?.firstOrNull { it.id == memberToRemove }
    if (removing != null) {
        ConfirmDialog(
            title = stringResource(R.string.feature_family_remove_member, removing.name),
            text = stringResource(R.string.feature_family_remove_member_confirm_text, removing.name),
            confirmLabel = stringResource(R.string.feature_family_remove),
            onConfirm = {
                memberToRemove = null
                onRemoveMember(removing.id)
            },
            onDismiss = { memberToRemove = null },
        )
    }
}

/** A job under way, with a bar and a Cancel: [done] of [total] documents, said by [label]. */
@Composable
private fun WorkingDialog(title: String, label: String, done: Int, total: Int, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
                )
                Text(label, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
    )
}

@Composable
private fun SpaceMenu(
    state: SpaceDetailUiState.Ready,
    onSelect: (SpaceDialog) -> Unit,
    onSetAllLocked: (Boolean) -> Unit,
    onOpenActivity: () -> Unit,
    onOpenCategories: () -> Unit,
    onRefreshThumbnails: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val select = { target: SpaceDialog ->
        expanded = false
        onSelect(target)
    }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(CoreR.string.core_ui_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (state.isAdult) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_activity)) },
                    leadingIcon = { AppIcon(AppIcons.History, null) },
                    onClick = {
                        expanded = false
                        onOpenActivity()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_categories)) },
                    leadingIcon = { AppIcon(AppIcons.Folder, null) },
                    onClick = {
                        expanded = false
                        onOpenCategories()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_family_view)) },
                leadingIcon = { AppIcon(AppIcons.GridView, null) },
                onClick = { select(SpaceDialog.View) },
            )
            // Everyone takes their own view home: the documents on show, as files and a list.
            if (state.allDocuments.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_export)) },
                    leadingIcon = { AppIcon(AppIcons.Download, null) },
                    onClick = { select(SpaceDialog.Export) },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_family_restore)) },
                leadingIcon = { AppIcon(AppIcons.Upload, null) },
                onClick = { select(SpaceDialog.Restore) },
            )
            // For a thumbnail or page count that looks wrong: read again from the files.
            if (state.allDocuments.any { it.kind.hasFile && it.isUploaded && state.canDelete(it.id) }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_refresh)) },
                    leadingIcon = { AppIcon(AppIcons.Refresh, null) },
                    onClick = {
                        expanded = false
                        onRefreshThumbnails()
                    },
                )
            }
            // Locking takes a PIN. Unlocking everything takes the locked ones being open already, or no PIN left to ask for.
            if (state.hasPin && state.ownDocuments.any { !it.isLocked }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_lock_all)) },
                    leadingIcon = { AppIcon(AppIcons.Lock, null) },
                    onClick = {
                        expanded = false
                        onSetAllLocked(true)
                    },
                )
            }
            if (state.lockedOwnCount > 0 && !state.ownLockedHidden) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_unlock_all)) },
                    leadingIcon = { AppIcon(AppIcons.LockOpen, null) },
                    onClick = {
                        expanded = false
                        onSetAllLocked(false)
                    },
                )
            }
            if (state.isOwner) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_rename_space)) },
                    leadingIcon = { AppIcon(AppIcons.Edit, null) },
                    onClick = { select(SpaceDialog.Rename) },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_delete_space)) },
                    leadingIcon = { AppIcon(AppIcons.Delete, null) },
                    colors = destructiveMenuItemColors(),
                    onClick = { select(SpaceDialog.Delete) },
                )
            } else {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_leave_space)) },
                    leadingIcon = { AppIcon(AppIcons.Logout, null) },
                    onClick = { select(SpaceDialog.Leave) },
                )
            }
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
internal fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private val ListStyle.label: Int
    get() = when (this) {
        ListStyle.SHEETS -> R.string.feature_family_view_sheets
        ListStyle.COMPACT -> R.string.feature_family_view_compact
        ListStyle.GRID -> R.string.feature_family_view_grid
    }

/** One category's documents grouped by what they say for one of its fields, in order of that. */
@PreviewLightDark
@Composable
private fun SpaceGroupedPreview() {
    val today = 20_000L
    VaultAnythingTheme {
        SpaceDetailScreen(
            uiState = SpaceDetailUiState.Ready(
                space = Space(id = "1", name = "Our family", ownerId = "u1", inviteCode = "ABCD2345", members = listOf(Member("u1", "Panos", MemberRole.ADULT)), invitedEmails = emptyList()),
                currentUserId = "u1",
                allDocuments = listOf(
                    Document("b1", "1", "u1", "Electricity, March", DocumentKind.FILE, DocumentDetails("finance", fields = mapOf("amount" to "120", "payee" to "DEI"))),
                    Document("b2", "1", "u1", "Water", DocumentKind.FILE, DocumentDetails("finance", fields = mapOf("amount" to "95"))),
                    Document("b3", "1", "u1", "Internet", DocumentKind.FILE, DocumentDetails("finance")),
                ),
                filter = DocumentFilter(category = "finance", groupBy = "amount"),
                today = today,
            ),
            snackbarHostState = SnackbarHostState(),
            onBack = {},
            onOpenDocument = {},
            onAddDocument = {},
            onShowMember = {},
            onShowCategory = {},
            onGroupBy = {},
            onGroupDescending = {},
            onSort = {},
            onShowType = {},
            onShowFavorites = {},
            onSearch = {},
            onRenameSpace = {},
            onOpenCategories = {},
            onShareCode = {},
            onResetCode = {},
            onInviteEmail = {},
            onCancelEmailInvite = {},
            onSetRole = { _, _ -> },
            onSetBirthday = { _, _ -> },
            onRemoveMember = {},
            onLeaveSpace = {},
            onDeleteSpace = {},
            onDeleteDocuments = {},
            onUnlock = {},
            onSetAllLocked = {},
            onResetPin = {},
            onOpenActivity = {},
            onExport = {},
            onRestore = {},
        )
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun SpaceDetailScreenPreview() {
    val today = 20_000L
    VaultAnythingTheme {
        SpaceDetailScreen(
            uiState = SpaceDetailUiState.Ready(
                space = Space(
                    id = "1",
                    name = "Our family",
                    ownerId = "u1",
                    inviteCode = "ABCD2345",
                    members = listOf(Member("u1", "Panos", MemberRole.ADULT), Member("u2", "Maria", MemberRole.ADULT, color = Color.hsv(190f, 0.8f, 1f).toHex()), Member("u3", "Nikos", birthDay = today - 17 * 365, color = Color.hsv(85f, 0.6f, 1f).toHex())),
                    invitedEmails = listOf("grandma@example.com"),
                ),
                currentUserId = "u1",
                allDocuments = listOf(
                    Document("d1", "1", "u1", "Passport", DocumentKind.FILE, DocumentDetails("identity", expiresDay = today + 40, isFavorite = true, fields = mapOf("number" to "AB1234567"), tasks = listOf(Task("Book", true), Task("Photos")), mark = "green"), pageCount = 3),
                    Document("d2", "1", "u3", "School report", DocumentKind.IMAGE, DocumentDetails("school", dateDay = today - 12, extraCategories = listOf("health"))),
                    Document("d3", "1", "u2", "Insurance portal", DocumentKind.LINK, DocumentDetails("car"), link = "https://example.com"),
                ),
                today = today,
            ),
            snackbarHostState = SnackbarHostState(),
            onBack = {},
            onOpenDocument = {},
            onAddDocument = {},
            onShowMember = {},
            onShowCategory = {},
            onGroupBy = {},
            onGroupDescending = {},
            onSort = {},
            onShowType = {},
            onShowFavorites = {},
            onSearch = {},
            onRenameSpace = {},
            onOpenCategories = {},
            onShareCode = {},
            onResetCode = {},
            onInviteEmail = {},
            onCancelEmailInvite = {},
            onSetRole = { _, _ -> },
            onSetBirthday = { _, _ -> },
            onRemoveMember = {},
            onLeaveSpace = {},
            onDeleteSpace = {},
            onDeleteDocuments = {},
            onUnlock = {},
            onSetAllLocked = {},
            onResetPin = {},
            onOpenActivity = {},
            onExport = {},
            onRestore = {},
        )
    }
}

/** The same page with the sheets two to a row, the thumbnail on top. */
@PreviewLightDark
@Composable
private fun SpaceGridPreview() {
    val today = 20_000L
    VaultAnythingTheme {
        SpaceDetailScreen(
            uiState = SpaceDetailUiState.Ready(
                space = Space(
                    id = "1",
                    name = "Our family",
                    ownerId = "u1",
                    inviteCode = "ABCD2345",
                    members = listOf(Member("u1", "Panos", MemberRole.ADULT), Member("u2", "Maria", MemberRole.ADULT, color = Color.hsv(190f, 0.8f, 1f).toHex()), Member("u3", "Nikos", birthDay = today - 17 * 365, color = Color.hsv(85f, 0.6f, 1f).toHex())),
                    invitedEmails = listOf("grandma@example.com"),
                ),
                currentUserId = "u1",
                allDocuments = listOf(
                    Document("d1", "1", "u1", "Passport", DocumentKind.FILE, DocumentDetails("identity", expiresDay = today + 40, isFavorite = true, fields = mapOf("number" to "AB1234567"), tasks = listOf(Task("Book", true), Task("Photos")), mark = "green"), pageCount = 3),
                    Document("d2", "1", "u3", "School report", DocumentKind.IMAGE, DocumentDetails("school", dateDay = today - 12, extraCategories = listOf("health"))),
                    Document("d3", "1", "u2", "Insurance portal", DocumentKind.LINK, DocumentDetails("car"), link = "https://example.com"),
                ),
                today = today,
            ),
            snackbarHostState = SnackbarHostState(),
            onBack = {},
            onOpenDocument = {},
            onAddDocument = {},
            onShowMember = {},
            onShowCategory = {},
            onGroupBy = {},
            onGroupDescending = {},
            onSort = {},
            onShowType = {},
            onShowFavorites = {},
            onSearch = {},
            onRenameSpace = {},
            onOpenCategories = {},
            onShareCode = {},
            onResetCode = {},
            onInviteEmail = {},
            onCancelEmailInvite = {},
            onSetRole = { _, _ -> },
            onSetBirthday = { _, _ -> },
            onRemoveMember = {},
            onLeaveSpace = {},
            onDeleteSpace = {},
            onDeleteDocuments = {},
            onUnlock = {},
            onSetAllLocked = {},
            onResetPin = {},
            onOpenActivity = {},
            onExport = {},
            onRestore = {},
            initialSheets = SheetSettings(style = ListStyle.GRID, columns = 3),
        )
    }
}

/** Hands the files at [paths] to another app together, as one share. */
private fun Context.shareFiles(paths: List<String>) {
    val uris = paths.map { FileProvider.getUriForFile(this, "$packageName.fileprovider", File(it)) }
    val types = paths.map { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it.substringAfterLast('.', "").lowercase()) ?: "application/octet-stream" }.toSet()
    val send = Intent(Intent.ACTION_SEND_MULTIPLE)
        .setType(types.singleOrNull() ?: "*/*")
        .putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        startActivity(Intent.createChooser(send, null))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.feature_family_no_app, Toast.LENGTH_SHORT).show()
    }
}
