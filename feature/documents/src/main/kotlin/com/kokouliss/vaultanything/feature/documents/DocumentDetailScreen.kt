package com.kokouliss.vaultanything.feature.documents

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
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
import androidx.print.PrintHelper
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.MAX_FILE_BYTES
import com.kokouliss.vaultanything.core.domain.model.SHARE_HOURS
import com.kokouliss.vaultanything.core.domain.model.Share
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.Task
import com.kokouliss.vaultanything.core.domain.model.MAX_TASKS
import com.kokouliss.vaultanything.core.domain.model.MAX_TASK_LENGTH
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.style.TextDecoration
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.BackButton
import com.kokouliss.vaultanything.core.ui.component.ConfirmDialog
import com.kokouliss.vaultanything.core.ui.component.Doodle
import com.kokouliss.vaultanything.core.ui.component.EmptyState
import com.kokouliss.vaultanything.core.ui.component.LoadingCrossfade
import com.kokouliss.vaultanything.core.ui.component.PinDialog
import com.kokouliss.vaultanything.core.ui.component.TextInputDialog
import com.kokouliss.vaultanything.core.ui.component.canUseDeviceLock
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.fieldLabel
import com.kokouliss.vaultanything.core.ui.component.confirmWithDeviceLock
import com.kokouliss.vaultanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.vaultanything.core.ui.settings.pdfOutside
import com.kokouliss.vaultanything.core.ui.component.expiryLabel
import com.kokouliss.vaultanything.core.ui.component.icon
import com.kokouliss.vaultanything.core.ui.component.pageWidth
import com.kokouliss.vaultanything.core.ui.component.rememberImageBitmap
import com.kokouliss.vaultanything.core.ui.component.strap
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import ds.tokens.DsSpace
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What is done with the file once it is on the phone. */
private enum class FileAction { Open, Share, Print, Crop }

@Composable
internal fun DocumentDetailRoute(
    viewModel: DocumentDetailViewModel,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    onGone: (message: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shares by viewModel.shares.collectAsStateWithLifecycle()
    val isKept by viewModel.kept.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var fetching by remember { mutableStateOf(false) }
    var askLink by rememberSaveable { mutableStateOf(false) }
    var askShare by rememberSaveable { mutableStateOf(false) }
    var askPin by rememberSaveable { mutableStateOf(false) }
    var pinResult by remember { mutableStateOf<PinResult?>(null) }
    var checkingPin by remember { mutableStateOf(false) }
    // A locked PDF on its way out: the document and its file on this phone, waiting for a password.
    var passwordFor by remember { mutableStateOf<Pair<Document, File>?>(null) }
    // A picture on this phone being cropped: the cut takes the file's place.
    var cropFile by remember { mutableStateOf<File?>(null) }
    val targetSpaces by viewModel.targetSpaces.collectAsStateWithLifecycle()
    var askMove by rememberSaveable { mutableStateOf(false) }
    var protecting by remember { mutableStateOf(false) }
    val activity = LocalActivity.current
    val unlockPrompt = stringResource(R.string.feature_documents_unlock_prompt)

    if (uiState is DocumentDetailUiState.Gone) {
        LaunchedEffect(Unit) { onGone(resources.getString(R.string.feature_documents_document_gone)) }
    }

    val toast = { message: Int -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
    // The details going out beside a locked PDF, once its password is typed.
    var passwordText by remember { mutableStateOf<String?>(null) }
    val withFile = { document: Document, action: FileAction, text: String? ->
        when {
            document.kind == DocumentKind.LINK -> context.act(action, Uri.parse(document.link), "text/plain", document.title, toast)
            !document.isUploaded -> toast(R.string.feature_documents_still_uploading)
            fetching -> Unit
            else -> scope.launch {
                fetching = true
                val path = viewModel.localFile()
                fetching = false
                if (path == null) {
                    toast(R.string.feature_documents_could_not_fetch)
                } else if (action == FileAction.Share && document.isLocked && document.mimeType == "application/pdf") {
                    // What is locked here stays locked out there: the copy leaves with a password on it.
                    passwordText = text
                    passwordFor = document to File(path)
                } else if (action == FileAction.Crop) {
                    cropFile = File(path)
                } else {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
                    context.act(action, uri, document.mimeType ?: "application/octet-stream", document.title, toast, File(path), text)
                }
            }
        }
    }

    // The link goes out through the share sheet as text, like the address of a link document.
    val sendLink = { document: Document, share: Share -> context.act(FileAction.Share, Uri.parse(share.url), "text/plain", document.title, toast) }

    // The pages to swipe through: the file comes to the phone as the page opens, as it would for Open.
    var file by remember { mutableStateOf<String?>(null) }
    val shownDocument = (uiState as? DocumentDetailUiState.Ready)?.takeIf { !it.isSealed }?.document
    // A phone set to open PDFs outside keeps the first page's picture and leaves the pages to Open.
    val pdfOutside = remember { pdfOutside(context) }
    val hasPages = shownDocument != null && shownDocument.isUploaded && shownDocument.hasPages && !(pdfOutside && shownDocument.mimeType == "application/pdf")
    // A text file is read on the page too, up to a point.
    val showsFile = hasPages || (shownDocument != null && shownDocument.isUploaded && shownDocument.isText)
    // The size changes when pages were added or taken out: the file is fetched anew.
    LaunchedEffect(shownDocument?.id, showsFile, shownDocument?.sizeBytes) { file = if (showsFile) viewModel.localFile() else null }

    var savingPages by remember { mutableStateOf(false) }
    var showPage by remember { mutableStateOf<Int?>(null) }
    // Writes the pages anew, those of the document and then [added], kept and ordered as [order] says, and puts the result in its place.
    val editPages = { added: List<Uri>, order: (List<Int>) -> List<Int>, thenShow: Int? ->
        val document = shownDocument
        if (document != null && !savingPages && !fetching) {
            scope.launch {
                savingPages = true
                val current = viewModel.localFile()
                val pages = File(context.cacheDir, "pages/${document.id}.pdf")
                val written = current != null && withContext(Dispatchers.IO) {
                    try {
                        context.writePages(listOf(Uri.fromFile(File(current))) + added, pages, order)
                        true
                    } catch (e: IOException) {
                        false
                    }
                }
                var result = if (written) viewModel.replaceFile(Uri.fromFile(pages).toString()) else null
                if (result == AddResult.TooLarge) {
                    // Too big with the new pages: redrawn coarser, as a big PDF is when it is added.
                    val smaller = File(context.cacheDir, "pages/${document.id}-small.pdf")
                    if (withContext(Dispatchers.IO) { context.shrinkPdf(Uri.fromFile(pages), smaller, MAX_FILE_BYTES) }) {
                        result = viewModel.replaceFile(Uri.fromFile(smaller).toString())
                    }
                }
                savingPages = false
                when (result) {
                    is AddResult.Added -> showPage = thenShow
                    AddResult.TooLarge -> toast(R.string.feature_documents_pages_too_large)
                    else -> toast(R.string.feature_documents_could_not_save_pages)
                }
            }
        }
    }
    val pageScanner = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pdf?.uri?.let { editPages(listOf(it), { pages -> pages }, Int.MAX_VALUE) }
    }

    DocumentDetailScreen(
        uiState = uiState,
        fetching = fetching,
        shares = shares,
        isKept = isKept,
        file = file,
        onBack = onBack,
        onEdit = onEdit,
        onSetFavorite = viewModel::setFavorite,
        onDelete = {
            viewModel.delete()
            onBack()
        },
        // The phone's own check first, when it has one; the PIN when it fails or there is none.
        onUnlock = {
            pinResult = null
            if (activity != null && canUseDeviceLock(context)) {
                activity.confirmWithDeviceLock(unlockPrompt) { confirmed -> if (confirmed) viewModel.unlockSelf() else askPin = true }
            } else {
                askPin = true
            }
        },
        onSetLocked = { locked ->
            viewModel.setLocked(locked)
            // A document just locked goes back behind the list's "locked documents" row.
            if (locked) onBack()
        },
        onOpen = { withFile(it, FileAction.Open, null) },
        onCrop = { withFile(it, FileAction.Crop, null) },
        // A file asks what goes: the file, the file with its details, or the details alone. A note has only details.
        onShare = { document ->
            when (document.kind) {
                DocumentKind.LINK -> withFile(document, FileAction.Share, null)
                DocumentKind.NOTE -> context.act(FileAction.Share, Uri.EMPTY, "text/plain", document.title, toast, text = context.detailsText(document))
                else -> askShare = true
            }
        },
        onPrint = { withFile(it, FileAction.Print, null) },
        onShareLink = { askLink = true },
        onSendLink = sendLink,
        onStopLink = { viewModel.unshare(it.id) },
        onMove = if (targetSpaces.isEmpty()) null else ({ askMove = true }),
        onTasksChange = viewModel::setTasks,
        onCopyDetails = {
            shownDocument?.let { document ->
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(document.title, context.detailsText(document))))
                    // From Android 13 the phone says so itself.
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) toast(R.string.feature_documents_copied)
                }
            }
        },
        onSetKept = { kept ->
            if (!fetching) {
                scope.launch {
                    fetching = true
                    val done = viewModel.setKept(kept)
                    fetching = false
                    toast(if (!done) R.string.feature_documents_could_not_fetch else if (kept) R.string.feature_documents_kept_done else R.string.feature_documents_unkept_done)
                }
            }
        },
        savingPages = savingPages,
        showPage = showPage,
        onAddPages = { activity?.let { startScan(it, MAX_SCAN_PAGES, GmsDocumentScannerOptions.RESULT_FORMAT_PDF, pageScanner::launch) } },
        onMovePage = { from, to -> editPages(emptyList(), { pages -> pages.toMutableList().apply { add(to, removeAt(from)) } }, to) },
        onRemovePage = { index -> editPages(emptyList(), { pages -> pages.filter { it != index } }, index) },
    )

    if (askShare) {
        ShareDialog(
            onPick = { choice ->
                askShare = false
                shownDocument?.let { document ->
                    when (choice) {
                        ShareChoice.FILE -> withFile(document, FileAction.Share, null)
                        ShareChoice.FILE_AND_DETAILS -> withFile(document, FileAction.Share, context.detailsText(document))
                        ShareChoice.DETAILS -> context.act(FileAction.Share, Uri.EMPTY, "text/plain", document.title, toast, text = context.detailsText(document))
                    }
                }
            },
            onDismiss = { askShare = false },
        )
    }

    cropFile?.let { file ->
        CropDialog(
            uri = Uri.fromFile(file),
            name = file.name,
            onDone = { cut ->
                cropFile = null
                scope.launch {
                    savingPages = true
                    val result = viewModel.replaceFile(cut.toString())
                    savingPages = false
                    if (result !is AddResult.Added) toast(R.string.feature_documents_could_not_save_pages)
                }
            },
            onDismiss = { cropFile = null },
        )
    }

    if (askMove) {
        MoveDialog(
            spaces = targetSpaces,
            onPick = { space ->
                askMove = false
                if (!fetching) {
                    scope.launch {
                        fetching = true
                        val done = viewModel.move(space.id)
                        fetching = false
                        if (done) {
                            Toast.makeText(context, resources.getString(R.string.feature_documents_moved, space.name), Toast.LENGTH_SHORT).show()
                            onBack()
                        } else {
                            toast(R.string.feature_documents_could_not_move)
                        }
                    }
                }
            },
            onDismiss = { askMove = false },
        )
    }

    if (askLink) {
        val document = (uiState as? DocumentDetailUiState.Ready)?.document
        LinkDialog(
            onPick = { hours ->
                askLink = false
                if (document != null && !fetching) {
                    scope.launch {
                        fetching = true
                        val share = viewModel.share(hours)
                        fetching = false
                        if (share == null) toast(R.string.feature_documents_could_not_share) else sendLink(document, share)
                    }
                }
            },
            onDismiss = { askLink = false },
        )
    }

    passwordFor?.let { (document, file) ->
        TextInputDialog(
            title = stringResource(R.string.feature_documents_pdf_password_title),
            label = stringResource(R.string.feature_documents_pdf_password_label),
            confirmLabel = stringResource(R.string.feature_documents_share),
            supportingText = stringResource(R.string.feature_documents_pdf_password_hint),
            minLength = MIN_PDF_PASSWORD_LENGTH,
            isPassword = true,
            isBusy = protecting,
            onConfirm = { password ->
                scope.launch {
                    protecting = true
                    val protected = withContext(Dispatchers.IO) {
                        val copy = File(context.cacheDir, "documents/${document.id}/protected/${file.name}")
                        try {
                            protectPdf(file, copy, password)
                            copy
                        } catch (e: IOException) {
                            null
                        }
                    }
                    protecting = false
                    passwordFor = null
                    if (protected == null) {
                        toast(R.string.feature_documents_could_not_protect)
                    } else {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", protected)
                        context.act(FileAction.Share, uri, "application/pdf", document.title, toast, protected, passwordText)
                    }
                }
            },
            onDismiss = { if (!protecting) passwordFor = null },
        )
    }

    if (askPin) {
        PinDialog(
            title = stringResource(R.string.feature_documents_your_pin),
            result = pinResult,
            isBusy = checkingPin,
            onConfirm = { pin ->
                scope.launch {
                    checkingPin = true
                    pinResult = viewModel.unlock(pin)
                    checkingPin = false
                }
            },
            onUnlocked = { askPin = false },
            onDismiss = { askPin = false },
        )
    }
}

/**
 * Hands [uri] to another app, or to the printer. [file] is the same thing as a path, for printing a
 * PDF. [text] goes along with a share: the details beside the file, or alone when there is no file.
 */
private fun Context.act(action: FileAction, uri: Uri, mimeType: String, title: String, toast: (Int) -> Unit, file: File? = null, text: String? = null) {
    try {
        when (action) {
            FileAction.Open -> startActivity(
                if (mimeType == "text/plain") {
                    Intent(Intent.ACTION_VIEW, uri)
                } else {
                    Intent(Intent.ACTION_VIEW).setDataAndType(uri, mimeType).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
            )
            // Email, nearby phones, messaging apps and printers that take a share all sit in this sheet.
            FileAction.Share -> {
                val send = Intent(Intent.ACTION_SEND).setType(mimeType).putExtra(Intent.EXTRA_SUBJECT, title)
                if (mimeType == "text/plain") {
                    send.putExtra(Intent.EXTRA_TEXT, text ?: uri.toString())
                } else {
                    send.putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (text != null) send.putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(send, title))
            }
            FileAction.Crop -> Unit
            FileAction.Print -> when {
                mimeType.startsWith("image/") -> PrintHelper(this).apply { scaleMode = PrintHelper.SCALE_MODE_FIT }.printBitmap(title, uri)
                file != null -> (getSystemService(Context.PRINT_SERVICE) as PrintManager).print(title, PdfPrintAdapter(title, file), null)
            }
        }
    } catch (e: ActivityNotFoundException) {
        toast(R.string.feature_documents_no_app)
    } catch (e: IOException) {
        // PrintHelper could not read the picture.
        toast(R.string.feature_documents_could_not_fetch)
    }
}

/** Sends a PDF to the printer as it is. The print system does the paging. */
private class PdfPrintAdapter(private val title: String, private val file: File) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal,
        callback: LayoutResultCallback,
        extras: Bundle?,
    ) {
        if (cancellationSignal.isCanceled) {
            callback.onLayoutCancelled()
            return
        }
        val info = PrintDocumentInfo.Builder(title).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build()
        callback.onLayoutFinished(info, oldAttributes == null)
    }

    override fun onWrite(
        pages: Array<PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal,
        callback: WriteResultCallback,
    ) {
        try {
            FileInputStream(file).use { input -> FileOutputStream(destination.fileDescriptor).use { input.copyTo(it) } }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: IOException) {
            callback.onWriteFailed(e.message)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DocumentDetailScreen(
    uiState: DocumentDetailUiState,
    fetching: Boolean,
    shares: List<Share>,
    isKept: Boolean,
    /** The document's file on this phone, once fetched, for its pages. */
    file: String?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onSetFavorite: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onUnlock: () -> Unit,
    onSetLocked: (Boolean) -> Unit,
    onOpen: (Document) -> Unit,
    onCrop: (Document) -> Unit = {},
    onShare: (Document) -> Unit,
    onPrint: (Document) -> Unit,
    onShareLink: () -> Unit,
    onSendLink: (Document, Share) -> Unit,
    onStopLink: (Share) -> Unit,
    onSetKept: (Boolean) -> Unit,
    onCopyDetails: () -> Unit = {},
    /** Null when there is no other space to move it to. */
    onMove: (() -> Unit)? = null,
    onTasksChange: (List<Task>) -> Unit = {},
    /** The pages are being written anew and put up. */
    savingPages: Boolean = false,
    /** The page to swipe to once the pages changed. */
    showPage: Int? = null,
    onAddPages: () -> Unit = {},
    onMovePage: (from: Int, to: Int) -> Unit = { _, _ -> },
    onRemovePage: (Int) -> Unit = {},
) {
    val ready = uiState as? DocumentDetailUiState.Ready
    val document = ready?.document
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var removePage by rememberSaveable { mutableStateOf<Int?>(null) }
    val title = document?.title.orEmpty()

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (document != null && !ready.isSealed) {
                        if (ready.canEdit) {
                            val haptics = LocalHapticFeedback.current
                            IconButton(onClick = {
                                haptics.performHapticFeedback(if (document.isFavorite) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                                onSetFavorite(!document.isFavorite)
                            }) {
                                AppIcon(
                                    if (document.isFavorite) AppIcons.Star else AppIcons.StarOutline,
                                    stringResource(if (document.isFavorite) R.string.feature_documents_unfavorite else R.string.feature_documents_favorite),
                                    tint = if (document.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        DocumentMenu(
                            onCopyDetails = onCopyDetails,
                            onEdit = onEdit.takeIf { ready.canEdit },
                            onDelete = { confirmDelete = true },
                            onSetLocked = if (ready.canLock) onSetLocked else null,
                            isLocked = document.isLocked,
                            onSetKept = if (document.hasFile) onSetKept else null,
                            isKept = isKept,
                            onMove = onMove.takeIf { ready.canEdit },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .pageWidth(),
        ) {
            LoadingCrossfade(document == null) {
                if (document == null) return@LoadingCrossfade
                if (ready.isSealed) {
                    EmptyState(
                        icon = AppIcons.Lock,
                        title = stringResource(R.string.feature_documents_locked_title),
                        body = stringResource(R.string.feature_documents_locked_body),
                        doodle = Doodle.Padlock,
                    ) {
                        Button(onClick = onUnlock) {
                            AppIcon(AppIcons.LockOpen, null, Modifier.padding(end = DsSpace.space8))
                            Text(stringResource(CoreR.string.core_ui_unlock))
                        }
                    }
                    return@LoadingCrossfade
                }
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(DsSpace.space16),
                    verticalArrangement = Arrangement.spacedBy(DsSpace.space16),
                ) {
                    val canPage = ready.canEdit && document.hasPages && document.isUploaded
                    Preview(
                        document,
                        file,
                        showPage = showPage,
                        onMovePage = onMovePage.takeIf { canPage },
                        onRemovePage = if (canPage) ({ index: Int -> removePage = index }) else null,
                        pagesEnabled = !savingPages && !fetching,
                    )
                    if (fetching || savingPages) {
                        val label = stringResource(if (savingPages) R.string.feature_documents_saving_pages else R.string.feature_documents_fetching)
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth().semantics {
                                contentDescription = label
                                liveRegion = LiveRegionMode.Polite
                            },
                        )
                    }
                    // Wraps, so all three fit at a large font.
                    // A document with nothing but details has nothing to open; its details still go out as text.
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                        if (document.kind != DocumentKind.NOTE) Button(onClick = { onOpen(document) }) {
                            AppIcon(AppIcons.OpenInNew, null, Modifier.padding(end = DsSpace.space8))
                            Text(stringResource(R.string.feature_documents_open))
                        }
                        OutlinedButton(onClick = { onShare(document) }) {
                            AppIcon(AppIcons.Share, null, Modifier.padding(end = DsSpace.space8))
                            Text(stringResource(R.string.feature_documents_share))
                        }
                        // Only pictures and PDFs print; other files go to the app that knows them.
                        if (document.mimeType?.startsWith("image/") == true || document.mimeType == "application/pdf") {
                            OutlinedButton(onClick = { onPrint(document) }) {
                                AppIcon(AppIcons.Print, null, Modifier.padding(end = DsSpace.space8))
                                Text(stringResource(R.string.feature_documents_print))
                            }
                        }
                        // A link for someone outside the family: shareDocument in firebase/functions allows the same people.
                        if (document.hasFile && ready.canEdit && (!document.isLocked || ready.isOwner)) {
                            OutlinedButton(onClick = onShareLink, enabled = !fetching) {
                                AppIcon(AppIcons.Link, null, Modifier.padding(end = DsSpace.space8))
                                Text(stringResource(R.string.feature_documents_share_link))
                            }
                        }
                        // More scans onto a picture or a PDF, which becomes one PDF of them all.
                        if (canPage) {
                            OutlinedButton(onClick = onAddPages, enabled = !savingPages && !fetching) {
                                AppIcon(AppIcons.Add, null, Modifier.padding(end = DsSpace.space8))
                                Text(stringResource(R.string.feature_documents_add_pages))
                            }
                        }
                        // A picture pulled straight or turned; the pages of a PDF stay as scanned.
                        if (canPage && document.kind == DocumentKind.IMAGE) {
                            OutlinedButton(onClick = { onCrop(document) }, enabled = !savingPages && !fetching) {
                                AppIcon(AppIcons.Crop, null, Modifier.padding(end = DsSpace.space8))
                                Text(stringResource(R.string.feature_documents_crop))
                            }
                        }
                    }
                    Details(ready, isKept)
                    if (document.details.tasks.isNotEmpty() || ready.canEdit) {
                        Checklist(document.details.tasks, onChange = if (ready.canEdit) onTasksChange else null)
                    }
                    if (shares.isNotEmpty()) Links(shares, onSend = { onSendLink(document, it) }, onStop = onStopLink)
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.feature_documents_delete_confirm_title),
            text = stringResource(R.string.feature_documents_delete_confirm_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false },
        )
    }

    removePage?.let { index ->
        ConfirmDialog(
            title = stringResource(R.string.feature_documents_remove_page_confirm_title, index + 1),
            text = stringResource(R.string.feature_documents_remove_page_confirm_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                removePage = null
                onRemovePage(index)
            },
            onDismiss = { removePage = null },
        )
    }
}

/**
 * The document's own pages once its [file] is on this phone, to swipe through; until then the
 * picture of its first page, else the icon of its kind on a card. A locked one keeps its strap.
 */
@Composable
private fun Preview(
    document: Document,
    file: String?,
    showPage: Int?,
    onMovePage: ((Int, Int) -> Unit)?,
    onRemovePage: ((Int) -> Unit)?,
    pagesEnabled: Boolean,
) {
    val bitmap = rememberImageBitmap(document.thumbnail)
    val strap = MaterialTheme.colorScheme.primary
    ElevatedCard(Modifier.fillMaxWidth().then(if (document.isLocked) Modifier.strap(strap) else Modifier)) {
        Box(Modifier.fillMaxWidth().heightIn(min = DsSpace.sizePreviewMin, max = DsSpace.sizePreviewMax), contentAlignment = Alignment.Center) {
            val pages = file?.takeIf { document.hasPages }?.let { rememberFilePages(it, isPdf = document.mimeType == "application/pdf") }
            when {
                file != null && document.isText -> TextPreview(file, Modifier.fillMaxWidth().heightIn(max = DsSpace.sizePreviewMax))
                pages != null -> PageSwiper(
                    pages,
                    Modifier.fillMaxWidth().height(DsSpace.sizePreviewMax).padding(vertical = DsSpace.space8),
                    showPage = showPage,
                    onMove = onMovePage,
                    onRemove = onRemovePage,
                    enabled = pagesEnabled,
                )
                bitmap != null -> Image(
                    bitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Fit,
                )
                else -> AppIcon(document.icon, null, Modifier.size(DsSpace.sizeIconHero), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** An uploaded file or picture: what a link can point at, and what can be kept on the phone. */
private val Document.hasFile: Boolean get() = kind.hasFile && isUploaded

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(state: DocumentDetailUiState.Ready, isKept: Boolean) {
    val document = state.document
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
            document.details.allCategories.forEach { category -> AssistChip(onClick = {}, enabled = false, label = { Text(categoryLabel(category)) }) }
            document.details.tags.forEach { tag -> AssistChip(onClick = {}, enabled = false, label = { Text(tag) }) }
        }
        document.details.fields.forEach { (field, value) -> Line("${fieldLabel(field)}: $value") }
        Line(stringResource(R.string.feature_documents_belongs_to, state.ownerName))
        document.details.dateDay?.let { day ->
            Line(stringResource(R.string.feature_documents_dated, LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))))
        }
        document.daysLeft(state.today)?.let { days ->
            val date = LocalDate.ofEpochDay(document.details.expiresDay!!).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
            Line(
                stringResource(R.string.feature_documents_expires_on, date) + " · " + expiryLabel(days),
                emphasis = days <= 0,
            )
        }
        document.link?.let { Line(it) }
        document.fileName?.let { name ->
            val size = document.sizeBytes?.let { Formatter.formatShortFileSize(context, it) }
            Line(listOfNotNull(name, size).joinToString(" · "))
        }
        if (!document.isUploaded) Line(stringResource(R.string.feature_documents_still_uploading))
        document.details.note?.let { note ->
            Text(
                stringResource(R.string.feature_documents_note),
                Modifier.padding(top = DsSpace.space8).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(note, style = MaterialTheme.typography.bodyLarge)
        }
        Line(stringResource(R.string.feature_documents_added_by, document.addedByName))
        if (isKept) Line(stringResource(R.string.feature_documents_kept))
    }
}

/**
 * Things to do about the document, each ticked off in place. [onChange] is null for someone who
 * only looks: the boxes then do nothing, and there is no field to add one.
 */
@Composable
private fun Checklist(tasks: List<Task>, onChange: ((List<Task>) -> Unit)?) {
    var draft by rememberSaveable { mutableStateOf("") }
    val text = draft.trim()
    val canAdd = onChange != null && text.isNotEmpty() && tasks.size < MAX_TASKS
    val add = {
        if (canAdd) {
            onChange?.invoke(tasks + Task(text))
            draft = ""
        }
    }
    Column {
        Text(
            stringResource(R.string.feature_documents_checklist),
            Modifier.padding(top = DsSpace.space8).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        tasks.forEachIndexed { index, task ->
            val set = { done: Boolean -> onChange?.invoke(tasks.mapIndexed { i, t -> if (i == index) t.copy(isDone = done) else t }) }
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = task.isDone, enabled = onChange != null, role = Role.Checkbox, onValueChange = { set(it) }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = task.isDone, onCheckedChange = null, enabled = onChange != null)
                Text(
                    task.text,
                    Modifier.weight(1f).padding(horizontal = DsSpace.space8),
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                )
                if (onChange != null) {
                    IconButton(onClick = { onChange(tasks.filterIndexed { i, _ -> i != index }) }) {
                        AppIcon(AppIcons.Close, stringResource(R.string.feature_documents_remove_task, task.text))
                    }
                }
            }
        }
        if (onChange != null && tasks.size < MAX_TASKS) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(MAX_TASK_LENGTH) },
                label = { Text(stringResource(R.string.feature_documents_add_task)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add() }),
                trailingIcon = {
                    IconButton(onClick = add, enabled = canAdd) {
                        AppIcon(AppIcons.Add, stringResource(R.string.feature_documents_add_task))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The share links that still work. A tap sends one again; the cross stops it. */
@Composable
private fun Links(shares: List<Share>, onSend: (Share) -> Unit, onStop: (Share) -> Unit) {
    val format = remember { DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT) }
    Column {
        Text(
            stringResource(R.string.feature_documents_links),
            Modifier.padding(top = DsSpace.space8).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        shares.forEach { share ->
            val until = Instant.ofEpochMilli(share.expiresAtMillis).atZone(ZoneId.systemDefault()).format(format)
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = { AppIcon(AppIcons.Link, null) },
                headlineContent = { Text(stringResource(R.string.feature_documents_link_until, until)) },
                supportingContent = { Text(share.createdByName) },
                trailingContent = {
                    IconButton(onClick = { onStop(share) }) {
                        AppIcon(AppIcons.Close, stringResource(R.string.feature_documents_stop_link))
                    }
                },
                modifier = Modifier.clickable(role = Role.Button) { onSend(share) },
            )
        }
    }
}

/** How long the new link should work. */
/** The other spaces the document can go to, one row each. */
@Composable
private fun MoveDialog(spaces: List<Space>, onPick: (Space) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_documents_move_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                spaces.forEach { space ->
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = { Text(space.name) },
                        modifier = Modifier.clickable(role = Role.Button) { onPick(space) },
                    )
                }
                Text(stringResource(R.string.feature_documents_move_hint), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
    )
}

/** What a share of a file takes along. */
private enum class ShareChoice(val label: Int) {
    FILE(R.string.feature_documents_share_file),
    FILE_AND_DETAILS(R.string.feature_documents_share_file_details),
    DETAILS(R.string.feature_documents_share_details),
}

@Composable
private fun ShareDialog(onPick: (ShareChoice) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_documents_share_what)) },
        text = {
            Column {
                ShareChoice.entries.forEach { choice ->
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = { Text(stringResource(choice.label)) },
                        modifier = Modifier.clickable(role = Role.Button) { onPick(choice) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
    )
}

@Composable
private fun LinkDialog(onPick: (hours: Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_documents_share_link_title)) },
        text = {
            Column {
                SHARE_HOURS.forEach { hours ->
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = {
                            Text(
                                stringResource(
                                    when (hours) {
                                        1 -> R.string.feature_documents_one_hour
                                        24 -> R.string.feature_documents_one_day
                                        else -> R.string.feature_documents_one_week
                                    },
                                ),
                            )
                        },
                        modifier = Modifier.clickable(role = Role.Button) { onPick(hours) },
                    )
                }
                Text(stringResource(R.string.feature_documents_share_link_hint), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
    )
}

@Composable
private fun Line(text: String, emphasis: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (emphasis) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * Everyone may copy the details they see. [onEdit] is null for someone who only looks at this document, which also hides delete. [onSetLocked]
 * is null for someone who may not lock it: not its owner, or without a PIN. [onSetKept] is null for a link.
 */
@Composable
private fun DocumentMenu(
    onCopyDetails: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit,
    onSetLocked: ((Boolean) -> Unit)?,
    isLocked: Boolean,
    onSetKept: ((Boolean) -> Unit)?,
    isKept: Boolean,
    onMove: (() -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(CoreR.string.core_ui_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_documents_copy_details)) },
                leadingIcon = { AppIcon(AppIcons.ContentCopy, null) },
                onClick = {
                    expanded = false
                    onCopyDetails()
                },
            )
            if (onSetKept != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(if (isKept) R.string.feature_documents_unkeep else R.string.feature_documents_keep)) },
                    leadingIcon = { AppIcon(if (isKept) AppIcons.CloudOff else AppIcons.Download, null) },
                    onClick = {
                        expanded = false
                        onSetKept(!isKept)
                    },
                )
            }
            if (onEdit == null) return@DropdownMenu
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_documents_edit)) },
                leadingIcon = { AppIcon(AppIcons.Edit, null) },
                onClick = {
                    expanded = false
                    onEdit()
                },
            )
            if (onMove != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_documents_move)) },
                    leadingIcon = { AppIcon(AppIcons.Folder, null) },
                    onClick = {
                        expanded = false
                        onMove()
                    },
                )
            }
            if (onSetLocked != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(if (isLocked) R.string.feature_documents_remove_lock else R.string.feature_documents_lock)) },
                    leadingIcon = { AppIcon(if (isLocked) AppIcons.LockOpen else AppIcons.Lock, null) },
                    onClick = {
                        expanded = false
                        haptics.performHapticFeedback(if (isLocked) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                        onSetLocked(!isLocked)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(CoreR.string.core_ui_delete)) },
                leadingIcon = { AppIcon(AppIcons.Delete, null) },
                colors = destructiveMenuItemColors(),
                onClick = {
                    expanded = false
                    onDelete()
                },
            )
        }
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun DocumentDetailScreenPreview() {
    val today = 20_000L
    VaultAnythingTheme {
        DocumentDetailScreen(
            file = null,
            uiState = DocumentDetailUiState.Ready(
                document = Document(
                    id = "d1",
                    spaceId = "s1",
                    ownerId = "u1",
                    title = "Passport",
                    kind = DocumentKind.FILE,
                    details = DocumentDetails(
                        "identity", listOf("travel", "Panos"), today + 40, "Renew at the police station.", true, dateDay = today - 300,
                        fields = mapOf("number" to "AB1234567", "issued_by" to "Chania"),
                        tasks = listOf(Task("Book the appointment", isDone = true), Task("Bring two photos")),
                    ),
                    fileName = "passport.pdf",
                    mimeType = "application/pdf",
                    sizeBytes = 1_234_567,
                    addedByName = "Panos",
                ),
                ownerName = "Panos",
                canEdit = true,
                today = today,
            ),
            fetching = false,
            onBack = {},
            onEdit = {},
            shares = emptyList(),
            isKept = false,
            onSetFavorite = {},
            onDelete = {},
            onUnlock = {},
            onSetLocked = {},
            onShareLink = {},
            onSendLink = { _, _ -> },
            onStopLink = {},
            onSetKept = {},
            onOpen = {},
            onShare = {},
            onPrint = {},
        )
    }
}
