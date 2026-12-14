package com.kokouliss.vaultanything.feature.family

import android.content.Intent
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.InviteCode
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORY_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_FIELDS
import com.kokouliss.vaultanything.core.domain.model.MAX_FIELD_LENGTH
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role as MemberRole
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.folded
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.BUILT_IN_FIELDS
import com.kokouliss.vaultanything.core.ui.component.BackButton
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
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.toHex
import ds.tokens.DsSpace
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private enum class SpaceDialog { None, Rename, Categories, Export, Leave, Delete, ResetCode }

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
    var exportJob by remember { mutableStateOf<Job?>(null) }
    val exportTo = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        exported = 0
        exportJob = scope.launch {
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
        onShowFavorites = viewModel::showFavorites,
        onSearch = viewModel::search,
        onRenameSpace = viewModel::renameSpace,
        onSetCategories = viewModel::setCategories,
        onSetCategoryFields = viewModel::setCategoryFields,
        onSetHiddenCategories = viewModel::setHiddenCategories,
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
    )

    exported?.let { done ->
        val total = ready?.allDocuments?.size ?: 0
        val label = stringResource(R.string.feature_family_exporting, done, total)
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.feature_family_export)) },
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
            dismissButton = { TextButton(onClick = { exportJob?.cancel() }) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
        )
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
    onShowFavorites: () -> Unit,
    onSearch: (String) -> Unit,
    onRenameSpace: (String) -> Unit,
    /** The whole list the space's documents pick their category from. */
    onSetCategories: (List<String>) -> Unit,
    onSetCategoryFields: (Map<String, List<String>>) -> Unit,
    onSetHiddenCategories: (List<String>) -> Unit,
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
    /** Asks for the PIN of [ownerId], one's own or another member's, to show their locked documents. */
    onUnlock: (ownerId: String) -> Unit,
    onSetAllLocked: (Boolean) -> Unit,
    onResetPin: (memberId: String) -> Unit,
    onOpenActivity: () -> Unit,
    /** Saves every document on show as one zip, once the person has said where. */
    onExport: () -> Unit,
) {
    var dialog by rememberSaveable { mutableStateOf(SpaceDialog.None) }
    var showMembers by rememberSaveable { mutableStateOf(false) }
    // The same documents as a line by date instead of in folders.
    var showTimeline by rememberSaveable { mutableStateOf(false) }
    var memberToRemove by rememberSaveable { mutableStateOf<String?>(null) }
    val ready = uiState as? SpaceDetailUiState.Ready
    val closeDialog = { dialog = SpaceDialog.None }

    val title = ready?.space?.name.orEmpty()
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        // The open sheet covers this host, so it shows its own copy of the snackbar instead.
        snackbarHost = { if (!showMembers) SnackbarHost(snackbarHostState) },
        topBar = {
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
                        SpaceMenu(ready, onSelect = { dialog = it }, onSetAllLocked = onSetAllLocked, onOpenActivity = onOpenActivity)
                    }
                },
            )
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
                    Documents(ready, onOpenDocument, onShowMember, onShowCategory, onShowFavorites, onSearch, onUnlock, timeline = showTimeline)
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
        SpaceDialog.Categories -> CategoriesDialog(
            initial = ready?.space?.categories.orEmpty(),
            initialFields = ready?.space?.categoryFields.orEmpty(),
            initialHidden = ready?.space?.hiddenCategories.orEmpty(),
            onConfirm = { categories, fields, hidden ->
                onSetCategories(categories)
                onSetCategoryFields(fields)
                onSetHiddenCategories(hidden)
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

/**
 * The space's categories: each can go or be switched off, a new one is typed in, and under each what
 * its documents ask for, as one line of names. Save stores the whole list, the fields of every
 * category and which ones are off.
 */
@Composable
private fun CategoriesDialog(
    initial: List<String>,
    initialFields: Map<String, List<String>>,
    initialHidden: List<String>,
    onConfirm: (categories: List<String>, fields: Map<String, List<String>>, hidden: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var items by rememberSaveable { mutableStateOf(initial) }
    var hidden by rememberSaveable { mutableStateOf(initialHidden) }
    // The built-in fields are typed and shown in the phone's language, and stored as their keys.
    val labels = BUILT_IN_FIELDS.mapValues { stringResource(it.value) }
    var fieldLines by rememberSaveable { mutableStateOf(initial.associateWith { category -> initialFields[category].orEmpty().joinToString(", ") { labels[it] ?: it } }) }
    var draft by rememberSaveable { mutableStateOf("") }
    val name = draft.trim()
    // shortcut: a duplicate is the same spelling only, so a typed "Health" stands next to the built-in one, until labels are compared.
    val canAdd = name.isNotEmpty() && name !in items && items.size < MAX_CATEGORIES
    val add = {
        if (canAdd) {
            items = items + name
            draft = ""
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_family_categories)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.feature_family_categories_hint), Modifier.padding(bottom = DsSpace.space8), style = MaterialTheme.typography.bodyMedium)
                items.forEach { category ->
                    val label = categoryLabel(category)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val shown = stringResource(R.string.feature_family_show_category, label)
                        Switch(
                            checked = category !in hidden,
                            onCheckedChange = { on -> hidden = if (on) hidden - category else hidden + category },
                            modifier = Modifier.semantics { contentDescription = shown },
                        )
                        IconButton(onClick = { items = items - category }) {
                            AppIcon(AppIcons.Close, stringResource(R.string.feature_family_remove_category, label))
                        }
                    }
                    OutlinedTextField(
                        value = fieldLines[category].orEmpty(),
                        onValueChange = { fieldLines = fieldLines + (category to it) },
                        label = { Text(stringResource(R.string.feature_family_fields, label)) },
                        placeholder = { Text(stringResource(R.string.feature_family_fields_example)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = DsSpace.space8),
                    )
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(MAX_CATEGORY_LENGTH) },
                    label = { Text(stringResource(R.string.feature_family_new_category)) },
                    singleLine = true,
                    enabled = items.size < MAX_CATEGORIES,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { add() }),
                    trailingIcon = {
                        IconButton(onClick = add, enabled = canAdd) {
                            AppIcon(AppIcons.Add, stringResource(R.string.feature_family_add_category))
                        }
                    },
                    supportingText = if (items.size >= MAX_CATEGORIES) {
                        { Text(stringResource(R.string.feature_family_categories_full, MAX_CATEGORIES)) }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = DsSpace.space8),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val keyOf = labels.entries.associate { (key, label) -> label.folded() to key }
                val fields = items.associateWith { category -> parseFields(fieldLines[category].orEmpty()).map { keyOf[it.folded()] ?: it } }
                onConfirm(items, fields.filterValues { it.isNotEmpty() }, hidden.filter { it in items })
            }) { Text(stringResource(CoreR.string.core_ui_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
    )
}

/** The fields typed as one line, separated by commas: trimmed, cut to size, no empty ones and no repeats. */
private fun parseFields(line: String): List<String> =
    line.split(',').map { it.trim().take(MAX_FIELD_LENGTH) }.filter { it.isNotEmpty() }.distinctBy { it.folded() }.take(MAX_FIELDS)

@Composable
private fun SpaceMenu(state: SpaceDetailUiState.Ready, onSelect: (SpaceDialog) -> Unit, onSetAllLocked: (Boolean) -> Unit, onOpenActivity: () -> Unit) {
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
                    onClick = { select(SpaceDialog.Categories) },
                )
            }
            // Everyone takes their own view home: the documents on show, as files and a list.
            if (state.allDocuments.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_family_export)) },
                    leadingIcon = { AppIcon(AppIcons.Download, null) },
                    onClick = { select(SpaceDialog.Export) },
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
                    Document("d1", "1", "u1", "Passport", DocumentKind.FILE, DocumentDetails("identity", expiresDay = today + 40, isFavorite = true, fields = mapOf("number" to "AB1234567")), pageCount = 3),
                    Document("d2", "1", "u3", "School report", DocumentKind.IMAGE, DocumentDetails("school", dateDay = today - 12)),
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
            onShowFavorites = {},
            onSearch = {},
            onRenameSpace = {},
            onSetCategories = {},
            onSetCategoryFields = {},
            onSetHiddenCategories = {},
            onShareCode = {},
            onResetCode = {},
            onInviteEmail = {},
            onCancelEmailInvite = {},
            onSetRole = { _, _ -> },
            onSetBirthday = { _, _ -> },
            onRemoveMember = {},
            onLeaveSpace = {},
            onDeleteSpace = {},
            onUnlock = {},
            onSetAllLocked = {},
            onResetPin = {},
            onOpenActivity = {},
            onExport = {},
        )
    }
}
