package com.kokouliss.vaultanything.feature.documents

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.FileType
import com.kokouliss.vaultanything.core.domain.model.fileTypeOf
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORY_FIELDS
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.MAX_CATEGORY_LENGTH
import com.kokouliss.vaultanything.core.domain.model.MAX_FILE_BYTES
import com.kokouliss.vaultanything.core.domain.model.MAX_TITLE_LENGTH
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.BackButton
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
import com.kokouliss.vaultanything.core.ui.component.TextInputDialog
import com.kokouliss.vaultanything.core.ui.component.categoryIcon
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.markName
import com.kokouliss.vaultanything.core.ui.settings.autoCrop
import com.kokouliss.vaultanything.core.ui.theme.markColor
import com.kokouliss.vaultanything.core.domain.model.MARKS
import com.kokouliss.vaultanything.core.domain.model.iconKeyOf
import com.kokouliss.vaultanything.core.ui.component.fieldLabel
import com.kokouliss.vaultanything.core.ui.component.pageWidth
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ds.tokens.DsSpace

private const val MILLIS_PER_DAY = 86_400_000L

/** Pages in one scan. A thicker contract is better kept as the PDF its sender mailed. */
internal const val MAX_SCAN_PAGES = 20

/** A card has a front and a back. */
private const val ID_SIDES = 2

/** The two days a document has: the one it is about, and the one it stops being valid. */
private enum class DateField { About, Expiry }

@Composable
internal fun EditDocumentRoute(viewModel: EditDocumentViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.savedId) { if (uiState.savedId != null) onSaved() }

    // A picture being cropped: the one just taken or picked, when the phone is set to crop by itself, or on Crop.
    var cropping by remember { mutableStateOf<Attachment.File?>(null) }
    val cropsByItself = remember { autoCrop(context) }
    val setPicked = { uri: Uri, name: String, readTitle: Boolean ->
        viewModel.setFile(uri.toString(), name, readTitle)
        if (cropsByItself && context.isPicture(uri)) cropping = Attachment.File(uri.toString(), name)
    }
    // The camera writes here; the file is uploaded from here, so one file is enough.
    val captureUri = remember { captureUri(context) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) setPicked(captureUri, "photo.jpg", true)
    }
    // Several at once make a document each; one is a document like any other.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        when (uris.size) {
            0 -> Unit
            1 -> setPicked(uris[0], context.displayName(uris[0]), false)
            else -> viewModel.setFiles(uris.map { it.toString() to context.displayName(it) })
        }
    }
    val activity = LocalActivity.current
    val scanner = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pdf?.uri?.let { viewModel.setFile(it.toString(), "scan.pdf", readTitle = true) }
    }
    // The two sides come back as pictures and go on one page, as a photocopy of a card would.
    val scope = rememberCoroutineScope()
    val idScanner = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val sides = GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pages?.map { it.imageUri }.orEmpty()
        if (sides.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val page = File(context.cacheDir, "scans/id-card.pdf")
            val written = withContext(Dispatchers.IO) {
                try {
                    context.writeIdCardPage(sides, page)
                    true
                } catch (e: IOException) {
                    false
                }
            }
            if (written) viewModel.setFile(Uri.fromFile(page).toString(), page.name, readTitle = true) else Toast.makeText(context, R.string.feature_documents_unreadable, Toast.LENGTH_SHORT).show()
        }
    }
    // A shared file comes without its name; the picker's name is looked up the same way.
    LaunchedEffect(uiState.attachment) {
        val file = uiState.attachment as? Attachment.File
        if (file != null && file.name.isEmpty()) viewModel.setFile(file.uri, context.displayName(Uri.parse(file.uri)))
    }

    EditDocumentScreen(
        uiState = uiState,
        onBack = onBack,
        onScan = { activity?.let { startScan(it, MAX_SCAN_PAGES, GmsDocumentScannerOptions.RESULT_FORMAT_PDF, scanner::launch) } },
        onScanId = { activity?.let { startScan(it, ID_SIDES, GmsDocumentScannerOptions.RESULT_FORMAT_JPEG, idScanner::launch) } },
        onTakePhoto = { camera.launch(captureUri) },
        onChooseFile = { picker.launch(arrayOf("*/*")) },
        onPasteLink = { viewModel.setLink("") },
        onDetailsOnly = viewModel::setDetailsOnly,
        onClearAttachment = viewModel::clearAttachment,
        onCrop = (uiState.attachment as? Attachment.File)?.takeIf { context.isPicture(Uri.parse(it.uri)) }?.let { file -> { cropping = file } },
        onFileTitleChange = viewModel::setFileTitle,
        onRemoveFile = viewModel::removeFile,
        onTitleChange = viewModel::setTitle,
        onLinkChange = viewModel::setLink,
        onCategoryChange = viewModel::toggleCategory,
        onAddCategory = viewModel::addCategory,
        onFieldChange = viewModel::setField,
        onTagsChange = viewModel::setTags,
        onDateDayChange = viewModel::setDateDay,
        onExpiresDayChange = viewModel::setExpiresDay,
        onNoteChange = viewModel::setNote,
        onFavoriteChange = viewModel::setFavorite,
        onMarkChange = viewModel::setMark,
        onOwnerChange = viewModel::setOwner,
        onSave = {
            viewModel.save(
                shrink = { uri, name -> context.applicationContext.smallerPdf(uri, name) },
                prepare = { uri, name -> context.applicationContext.smallerPicture(uri, name) },
            )
        },
    )

    cropping?.let { file ->
        CropDialog(
            uri = Uri.parse(file.uri),
            name = file.name,
            // The cut takes the picked file's place; its name and the title stay.
            onDone = { cut ->
                cropping = null
                viewModel.setFile(cut.toString(), file.name)
            },
            onDismiss = { cropping = null },
        )
    }
}

/** A picture by what its provider says, or by its name for a file of the app's own. */
private fun Context.isPicture(uri: Uri): Boolean =
    contentResolver.getType(uri)?.startsWith("image/") == true || fileTypeOf(null, uri.lastPathSegment) == FileType.PICTURE

/** A copy of the PDF at [uri] that fits the 25 MB limit, as a uri, or null when it is no PDF or will not fit. */
private suspend fun Context.smallerPdf(uri: String, name: String): String? = withContext(Dispatchers.IO) {
    // The copy keeps the picked file's name, which the saved document shows.
    val target = File(cacheDir, "shrunk/" + name.substringBeforeLast('.').replace('/', '_').ifBlank { "document" } + ".pdf")
    if (shrinkPdf(uri.toUri(), target, MAX_FILE_BYTES)) Uri.fromFile(target).toString() else null
}

/** Opens Google's scanner, which finds the edges of up to [pageLimit] pages and hands them back as [format]: one PDF of them all, or a picture each. */
internal fun startScan(activity: Activity, pageLimit: Int, format: Int, onReady: (IntentSenderRequest) -> Unit) {
    val options = GmsDocumentScannerOptions.Builder()
        .setGalleryImportAllowed(true)
        .setPageLimit(pageLimit)
        .setResultFormats(format)
        // The full mode also wipes shadows and a finger off the page, and gets Google's later improvements.
        .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
        .build()
    GmsDocumentScanning.getClient(options).getStartScanIntent(activity)
        .addOnSuccessListener { onReady(IntentSenderRequest.Builder(it).build()) }
        // The scanner lives in Google Play services, not in the app, so a phone without them has none.
        .addOnFailureListener { Toast.makeText(activity, R.string.feature_documents_scan_unavailable, Toast.LENGTH_LONG).show() }
}

/** Where the camera app writes a new picture. */
private fun captureUri(context: Context): Uri {
    val file = File(context.cacheDir, "camera/capture.jpg").apply { parentFile?.mkdirs() }
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/** What the picker calls the file, or "file" when it does not say. */
private fun Context.displayName(uri: Uri): String {
    val name = try {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (e: SecurityException) {
        null
    }
    return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "file"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EditDocumentScreen(
    uiState: EditDocumentUiState,
    onBack: () -> Unit,
    onScan: () -> Unit,
    /** Both sides of a card, scanned one after the other, onto one page. */
    onScanId: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseFile: () -> Unit,
    onPasteLink: () -> Unit,
    /** No file and no link: a card's numbers, a policy's terms, typed in. */
    onDetailsOnly: () -> Unit,
    onClearAttachment: () -> Unit,
    /** Null when the picked file is no picture. */
    onCrop: (() -> Unit)? = null,
    onFileTitleChange: (index: Int, title: String) -> Unit,
    onRemoveFile: (Int) -> Unit,
    onTitleChange: (String) -> Unit,
    onLinkChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAddCategory: (String) -> Unit,
    onFieldChange: (name: String, value: String) -> Unit,
    onTagsChange: (String) -> Unit,
    onDateDayChange: (Long?) -> Unit,
    onExpiresDayChange: (Long?) -> Unit,
    onNoteChange: (String) -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    onMarkChange: (String?) -> Unit,
    onOwnerChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val title = stringResource(if (uiState.isNew) R.string.feature_documents_add_title else R.string.feature_documents_edit_title)
    var picking by rememberSaveable { mutableStateOf<DateField?>(null) }
    var namingCategory by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    val haptics = LocalHapticFeedback.current
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onSave()
                        },
                        enabled = uiState.canSave,
                    ) { Text(stringResource(CoreR.string.core_ui_save)) }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(!uiState.isLoaded) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).imePadding().padding(DsSpace.space16),
                    verticalArrangement = Arrangement.spacedBy(DsSpace.space16),
                ) {
                    if (uiState.isShrinking) {
                        Text(stringResource(R.string.feature_documents_shrinking), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (uiState.isSaving) {
                        val label = stringResource(if (uiState.isShrinking) R.string.feature_documents_shrinking else R.string.feature_documents_uploading)
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth().semantics {
                                contentDescription = label
                                liveRegion = LiveRegionMode.Polite
                            },
                        )
                    }
                    if (uiState.isNew) {
                        AttachmentPicker(uiState, onScan, onScanId, onTakePhoto, onChooseFile, onPasteLink, onDetailsOnly, onClearAttachment, onLinkChange, onFileTitleChange, onRemoveFile, onCrop)
                    } else {
                        // What the document is stays as it was; only the words around it change.
                        val existing = uiState.existingFileName ?: (uiState.attachment as? Attachment.Link)?.text
                        if (existing != null) {
                            Text(existing, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    uiState.error?.let { error ->
                        Text(
                            stringResource(
                                when (error) {
                                    SaveError.TooLarge -> R.string.feature_documents_too_large
                                    SaveError.Unreadable -> R.string.feature_documents_unreadable
                                    SaveError.Failed -> R.string.feature_documents_failed
                                },
                            ),
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    // Several files are each named above; everything else is one title.
                    if (uiState.attachment !is Attachment.Files) {
                        OutlinedTextField(
                            value = uiState.title,
                            onValueChange = onTitleChange,
                            label = { Text(stringResource(R.string.feature_documents_title_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            supportingText = if (uiState.title.length >= MAX_TITLE_LENGTH) {
                                { Text(stringResource(CoreR.string.core_ui_at_limit, MAX_TITLE_LENGTH)) }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (uiState.isNew && uiState.owners.size > 1) {
                        SectionTitle(stringResource(R.string.feature_documents_owner_label))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                            uiState.owners.forEach { member ->
                                FilterChip(
                                    selected = member.id == uiState.ownerId,
                                    onClick = { onOwnerChange(member.id) },
                                    label = { Text(member.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                )
                            }
                        }
                    }

                    SectionTitle(stringResource(R.string.feature_documents_category_label))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                        // A category the family took off its list stays on the document until it is dropped here.
                        val shown = uiState.categories + uiState.allCategories.filter { it !in uiState.categories }
                        shown.forEach { category ->
                            // A child chip says its parent too: "Health › Dentist".
                            val label = uiState.categoryParents[category]?.let { "${categoryLabel(it)} › ${categoryLabel(category)}" } ?: categoryLabel(category)
                            FilterChip(
                                selected = category in uiState.allCategories,
                                onClick = { onCategoryChange(category) },
                                label = { Text(label) },
                                leadingIcon = { AppIcon(categoryIcon(iconKeyOf(category, uiState.categoryIcons)), null, Modifier.size(DsSpace.sizeIconSm)) },
                            )
                        }
                        // The family's list is the adults' to grow; the built-in ones are only its start.
                        if (uiState.canAddCategory && uiState.categories.size < MAX_CATEGORIES) {
                            AssistChip(
                                onClick = { namingCategory = true },
                                label = { Text(stringResource(R.string.feature_documents_new_category)) },
                                leadingIcon = { AppIcon(AppIcons.Add, null, Modifier.size(DsSpace.sizeIconSm)) },
                            )
                        }
                    }

                    // What the category asks for: a number, a doctor, an amount.
                    uiState.shownFields.forEach { field ->
                        OutlinedTextField(
                            value = uiState.fields[field].orEmpty(),
                            onValueChange = { onFieldChange(field, it) },
                            label = { Text(fieldLabel(field)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    OutlinedTextField(
                        value = uiState.tags,
                        onValueChange = onTagsChange,
                        label = { Text(stringResource(R.string.feature_documents_tags_label)) },
                        supportingText = { Text(stringResource(R.string.feature_documents_tags_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    DateRow(
                        uiState.dateDay,
                        R.string.feature_documents_dated, R.string.feature_documents_date_none, R.string.feature_documents_clear_date,
                        onPick = { picking = DateField.About },
                        onClear = { onDateDayChange(null) },
                    )
                    DateRow(
                        uiState.expiresDay,
                        R.string.feature_documents_expires_on, R.string.feature_documents_expiry_none, R.string.feature_documents_clear_expiry,
                        onPick = { picking = DateField.Expiry },
                        onClear = { onExpiresDayChange(null) },
                    )

                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = onNoteChange,
                        label = { Text(stringResource(R.string.feature_documents_note_label)) },
                        minLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val favoriteLabel = stringResource(R.string.feature_documents_favorite_label)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .toggleable(uiState.isFavorite, role = Role.Switch, onValueChange = onFavoriteChange)
                            .semantics { toggleableState = if (uiState.isFavorite) ToggleableState.On else ToggleableState.Off }
                            .padding(vertical = DsSpace.space8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(favoriteLabel, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = uiState.isFavorite, onCheckedChange = null)
                    }

                    // A small colour flag on its sheet, one of six, or none.
                    SectionTitle(stringResource(R.string.feature_documents_mark_label))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                        FilterChip(selected = uiState.mark == null, onClick = { onMarkChange(null) }, label = { Text(stringResource(R.string.feature_documents_mark_none)) })
                        MARKS.forEach { mark ->
                            FilterChip(
                                selected = uiState.mark == mark,
                                onClick = { onMarkChange(mark) },
                                label = { Text(markName(mark)) },
                                leadingIcon = { AppIcon(AppIcons.Flag, null, Modifier.size(DsSpace.sizeIconSm), markColor(mark)) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (namingCategory) {
        TextInputDialog(
            title = stringResource(R.string.feature_documents_new_category),
            label = stringResource(R.string.feature_documents_category_label),
            confirmLabel = stringResource(R.string.feature_documents_add_category),
            maxLength = MAX_CATEGORY_LENGTH,
            onConfirm = {
                onAddCategory(it)
                namingCategory = false
            },
            onDismiss = { namingCategory = false },
        )
    }

    picking?.let { field ->
        val (current, onChange) = if (field == DateField.About) uiState.dateDay to onDateDayChange else uiState.expiresDay to onExpiresDayChange
        // The picker counts in UTC days, which is also how the day is stored.
        val picked = rememberDatePickerState((current ?: LocalDate.now().toEpochDay()) * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { picking = null },
            confirmButton = {
                TextButton(onClick = {
                    picked.selectedDateMillis?.let { onChange(it / MILLIS_PER_DAY) }
                    picking = null
                }) { Text(stringResource(CoreR.string.core_ui_save)) }
            },
            dismissButton = {
                TextButton(onClick = { picking = null }) { Text(stringResource(CoreR.string.core_ui_cancel)) }
            },
        ) {
            DatePicker(picked)
        }
    }
}

/** A day is picked, not typed, so the field only opens the picker. [setLabel] takes the date; [noneLabel] stands in without one. */
@Composable
private fun DateRow(
    day: Long?,
    @StringRes setLabel: Int,
    @StringRes noneLabel: Int,
    @StringRes clearLabel: Int,
    onPick: () -> Unit,
    onClear: () -> Unit,
) {
    val date = day?.let { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
        OutlinedButton(onClick = onPick, modifier = Modifier.weight(1f)) {
            AppIcon(AppIcons.Event, null, Modifier.padding(end = DsSpace.space8))
            Text(if (date != null) stringResource(setLabel, date) else stringResource(noneLabel), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (date != null) {
            IconButton(onClick = onClear) {
                AppIcon(AppIcons.Close, stringResource(clearLabel))
            }
        }
    }
}

/** A scan, a photo, a file, a link or the details alone: the ways a new document comes in. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttachmentPicker(
    uiState: EditDocumentUiState,
    onScan: () -> Unit,
    onScanId: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseFile: () -> Unit,
    onPasteLink: () -> Unit,
    onDetailsOnly: () -> Unit,
    onClearAttachment: () -> Unit,
    onLinkChange: (String) -> Unit,
    onFileTitleChange: (index: Int, title: String) -> Unit,
    onRemoveFile: (Int) -> Unit,
    onCrop: (() -> Unit)?,
) {
    when (val attachment = uiState.attachment) {
        null -> {
            Text(stringResource(R.string.feature_documents_attachment_needed), style = MaterialTheme.typography.bodyLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                Button(onClick = onScan) {
                    AppIcon(AppIcons.Document, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_scan_paper))
                }
                OutlinedButton(onClick = onScanId) {
                    AppIcon(AppIcons.Badge, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_scan_id))
                }
                OutlinedButton(onClick = onTakePhoto) {
                    AppIcon(AppIcons.Camera, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_take_photo))
                }
                OutlinedButton(onClick = onChooseFile) {
                    AppIcon(AppIcons.AttachFile, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_choose_file))
                }
                OutlinedButton(onClick = onPasteLink) {
                    AppIcon(AppIcons.Link, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_paste_link))
                }
                OutlinedButton(onClick = onDetailsOnly) {
                    AppIcon(AppIcons.StickyNote, null, Modifier.padding(end = DsSpace.space8))
                    Text(stringResource(R.string.feature_documents_details_only))
                }
            }
        }
        Attachment.None -> Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(AppIcons.StickyNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.feature_documents_no_file), Modifier.weight(1f).padding(horizontal = DsSpace.space12))
            TextButton(onClick = onClearAttachment, enabled = !uiState.isSaving) { Text(stringResource(R.string.feature_documents_change)) }
        }
        is Attachment.File -> Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(AppIcons.AttachFile, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                attachment.name,
                Modifier.weight(1f).padding(horizontal = DsSpace.space12),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (onCrop != null) TextButton(onClick = onCrop, enabled = !uiState.isSaving) { Text(stringResource(R.string.feature_documents_crop)) }
            TextButton(onClick = onClearAttachment, enabled = !uiState.isSaving) { Text(stringResource(R.string.feature_documents_change)) }
        }
        is Attachment.Files -> Column(verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(AppIcons.AttachFile, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.feature_documents_files_hint, attachment.files.size), Modifier.weight(1f).padding(horizontal = DsSpace.space12))
                TextButton(onClick = onClearAttachment, enabled = !uiState.isSaving) { Text(stringResource(R.string.feature_documents_change)) }
            }
            attachment.files.forEachIndexed { index, file ->
                OutlinedTextField(
                    value = file.title,
                    onValueChange = { onFileTitleChange(index, it) },
                    label = { Text(stringResource(R.string.feature_documents_title_label)) },
                    supportingText = { Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    enabled = !uiState.isSaving,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    trailingIcon = {
                        IconButton(onClick = { onRemoveFile(index) }, enabled = !uiState.isSaving) {
                            AppIcon(AppIcons.Close, stringResource(R.string.feature_documents_remove_file, file.name))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        is Attachment.Link -> Row(verticalAlignment = Alignment.Top) {
            LinkField(uiState, onLinkChange, Modifier.weight(1f))
            TextButton(onClick = onClearAttachment, Modifier.padding(top = DsSpace.space8), enabled = !uiState.isSaving) {
                Text(stringResource(R.string.feature_documents_change))
            }
        }
    }
}

@Composable
private fun LinkField(uiState: EditDocumentUiState, onLinkChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = (uiState.attachment as? Attachment.Link)?.text.orEmpty(),
        onValueChange = onLinkChange,
        label = { Text(stringResource(R.string.feature_documents_link_label)) },
        isError = uiState.linkError,
        supportingText = if (uiState.linkError) {
            { Text(stringResource(R.string.feature_documents_link_invalid)) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun EditDocumentScreenPreview() {
    VaultAnythingTheme {
        EditDocumentScreen(
            uiState = EditDocumentUiState(
                isLoaded = true,
                title = "Passport",
                attachment = Attachment.File("content://x", "passport.pdf"),
                category = "identity",
                categories = DEFAULT_CATEGORIES,
                categoryFields = DEFAULT_CATEGORY_FIELDS,
                fields = mapOf("number" to "AB1234567"),
                canAddCategory = true,
                dateDay = 20_000,
                ownerId = "u1",
                owners = listOf(Member("u1", "Panos"), Member("u3", "Nikos")),
            ),
            onBack = {},
            onScan = {},
            onScanId = {},
            onTakePhoto = {},
            onChooseFile = {},
            onPasteLink = {},
            onDetailsOnly = {},
            onClearAttachment = {},
            onFileTitleChange = { _, _ -> },
            onRemoveFile = {},
            onTitleChange = {},
            onLinkChange = {},
            onCategoryChange = {},
            onAddCategory = {},
            onFieldChange = { _, _ -> },
            onTagsChange = {},
            onDateDayChange = {},
            onExpiresDayChange = {},
            onNoteChange = {},
            onFavoriteChange = {},
            onMarkChange = {},
            onOwnerChange = {},
            onSave = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun EditDocumentFilesPreview() {
    VaultAnythingTheme {
        EditDocumentScreen(
            uiState = EditDocumentUiState(
                isLoaded = true,
                attachment = Attachment.Files(
                    listOf(
                        Attachment.Picked("content://1", "DEI-2026-03.pdf", "Electricity, March"),
                        Attachment.Picked("content://2", "DEI-2026-04.pdf", "DEI-2026-04"),
                    ),
                ),
                category = "finance",
                categories = DEFAULT_CATEGORIES,
                categoryFields = DEFAULT_CATEGORY_FIELDS,
                canAddCategory = true,
                dateDay = 20_000,
                ownerId = "u1",
                owners = listOf(Member("u1", "Panos"), Member("u3", "Nikos")),
            ),
            onBack = {},
            onScan = {},
            onScanId = {},
            onTakePhoto = {},
            onChooseFile = {},
            onPasteLink = {},
            onDetailsOnly = {},
            onClearAttachment = {},
            onFileTitleChange = { _, _ -> },
            onRemoveFile = {},
            onTitleChange = {},
            onLinkChange = {},
            onCategoryChange = {},
            onAddCategory = {},
            onFieldChange = { _, _ -> },
            onTagsChange = {},
            onDateDayChange = {},
            onExpiresDayChange = {},
            onNoteChange = {},
            onFavoriteChange = {},
            onMarkChange = {},
            onOwnerChange = {},
            onSave = {},
        )
    }
}
