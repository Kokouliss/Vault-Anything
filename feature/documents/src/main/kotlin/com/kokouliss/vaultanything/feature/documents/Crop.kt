package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.createBitmap
import com.kokouliss.vaultanything.core.domain.model.fitWithin
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import ds.tokens.DsSpace
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The widest a picture is worked on; the cut is taken from this, and the size chosen under Settings applies after. */
private const val CROP_MAX_PX = 2400

/** The JPEG quality a cut is written at: the picture is saved smaller again when it is added. */
private const val CROP_QUALITY = 92

/**
 * The four corners of the cut, as fractions of the picture's width and height, clockwise from the
 * top left. The corners need not make a rectangle: a page photographed at a slant is pulled straight.
 */
internal data class CropFrame(val corners: List<Offset> = FULL) {
    val isFull: Boolean get() = corners == FULL

    /** The same cut once the picture turned a quarter clockwise: what was the top left is now the top right. */
    fun turnedCw(): CropFrame {
        val moved = corners.map { Offset(1f - it.y, it.x) }
        return CropFrame(listOf(moved[3], moved[0], moved[1], moved[2]))
    }

    /** The cut with corner [index] at [corner], kept on the picture. */
    fun with(index: Int, corner: Offset): CropFrame =
        CropFrame(corners.mapIndexed { i, old -> if (i == index) Offset(corner.x.coerceIn(0f, 1f), corner.y.coerceIn(0f, 1f)) else old })

    companion object {
        val FULL = listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(1f, 1f), Offset(0f, 1f))
    }
}

/** How big the cut comes out, in pixels: as wide as its top and bottom edges on average, as tall as its sides. */
internal fun cutSize(corners: List<Offset>): IntSize {
    val (tl, tr, br, bl) = corners
    val width = ((tr - tl).getDistance() + (br - bl).getDistance()) / 2
    val height = ((bl - tl).getDistance() + (br - tr).getDistance()) / 2
    return IntSize(width.roundToInt().coerceAtLeast(1), height.roundToInt().coerceAtLeast(1))
}

/** Blocking. The part of this picture inside [frame], pulled square. */
internal fun Bitmap.cut(frame: CropFrame): Bitmap {
    val corners = frame.corners.map { Offset(it.x * width, it.y * height) }
    val size = cutSize(corners)
    val from = corners.flatMap { listOf(it.x, it.y) }.toFloatArray()
    val to = floatArrayOf(0f, 0f, size.width.toFloat(), 0f, size.width.toFloat(), size.height.toFloat(), 0f, size.height.toFloat())
    val matrix = Matrix().apply { setPolyToPoly(from, 0, to, 0, 4) }
    return createBitmap(size.width, size.height).also {
        android.graphics.Canvas(it).drawBitmap(this, matrix, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    }
}

/** Blocking. This picture turned a quarter clockwise. */
internal fun Bitmap.turnedCw(): Bitmap = Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(90f) }, true)

/** Blocking. The picture at [uri], upright and at most [CROP_MAX_PX] wide or tall, or null when it cannot be read. */
internal fun Context.pictureToCrop(uri: Uri): Bitmap? = try {
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val (width, height) = fitWithin(info.size.width, info.size.height, CROP_MAX_PX)
        decoder.setTargetSize(width, height)
    }
} catch (e: IOException) {
    null
} catch (e: SecurityException) {
    null
}

/** Blocking. [picture] written as a JPEG under the app's cache, named after [name], as a uri. */
@Throws(IOException::class)
internal fun Context.writeCut(picture: Bitmap, name: String): Uri {
    val target = File(cacheDir, "crops/" + name.substringBeforeLast('.').replace('/', '_').ifBlank { "picture" } + ".jpg")
    target.parentFile?.mkdirs()
    target.outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, CROP_QUALITY, it) }
    return Uri.fromFile(target)
}

/**
 * The picture at [uri] with a frame to pull by its corners, a Rotate and a Reset: "Use this" writes
 * the cut and hands its uri to [onDone]. Closing keeps the picture as it was.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CropDialog(uri: Uri, name: String, onDone: (Uri) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var picture by remember { mutableStateOf<Bitmap?>(null) }
    var unreadable by remember { mutableStateOf(false) }
    var frame by remember { mutableStateOf(CropFrame()) }
    var reloads by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(uri, reloads) {
        picture = withContext(Dispatchers.IO) { context.pictureToCrop(uri) }
        unreadable = picture == null
    }
    val shown = picture
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.feature_documents_crop_title)) },
                    navigationIcon = { IconButton(onClick = onDismiss) { AppIcon(AppIcons.Close, stringResource(CoreR.string.core_ui_cancel)) } },
                    actions = {
                        TextButton(
                            enabled = shown != null && !busy,
                            onClick = {
                                val source = shown ?: return@TextButton
                                scope.launch {
                                    busy = true
                                    val written = withContext(Dispatchers.IO) {
                                        try {
                                            context.writeCut(source.cut(frame), name)
                                        } catch (e: IOException) {
                                            null
                                        }
                                    }
                                    busy = false
                                    if (written != null) onDone(written) else unreadable = true
                                }
                            },
                        ) { Text(stringResource(R.string.feature_documents_use_crop)) }
                    },
                )
                Box(Modifier.weight(1f).fillMaxWidth().padding(DsSpace.space16), contentAlignment = Alignment.Center) {
                    when {
                        shown != null -> CropEditor(shown, frame, onFrameChange = { frame = it }, Modifier.fillMaxSize())
                        unreadable -> Text(stringResource(R.string.feature_documents_unreadable), style = MaterialTheme.typography.bodyLarge)
                        else -> CircularProgressIndicator()
                    }
                }
                Row(Modifier.fillMaxWidth().padding(DsSpace.space16), horizontalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
                    OutlinedButton(
                        enabled = shown != null && !busy,
                        onClick = {
                            val source = shown ?: return@OutlinedButton
                            scope.launch {
                                busy = true
                                picture = withContext(Dispatchers.IO) { source.turnedCw() }
                                frame = frame.turnedCw()
                                busy = false
                            }
                        },
                    ) {
                        AppIcon(AppIcons.RotateRight, null, Modifier.padding(end = DsSpace.space8))
                        Text(stringResource(R.string.feature_documents_rotate))
                    }
                    // Back to the picture as picked: its frame whole and its turns undone.
                    OutlinedButton(
                        enabled = shown != null && !busy,
                        onClick = {
                            frame = CropFrame()
                            reloads++
                        },
                    ) { Text(stringResource(R.string.feature_documents_reset)) }
                }
            }
        }
    }
}

/** Where [picture] sits in a box of [box], fitted whole and centred. */
private fun fitted(box: Size, picture: Bitmap): Rect {
    val scale = minOf(box.width / picture.width, box.height / picture.height)
    val size = Size(picture.width * scale, picture.height * scale)
    return Rect(Offset((box.width - size.width) / 2, (box.height - size.height) / 2), size)
}

private fun Rect.at(fraction: Offset): Offset = Offset(left + fraction.x * width, top + fraction.y * height)

private fun Rect.fractionOf(point: Offset): Offset = Offset((point.x - left) / width, (point.y - top) / height)

/** [picture] with [frame] drawn over it: the outside shaded, a line round the cut, a handle at each corner to drag. */
@Composable
private fun CropEditor(picture: Bitmap, frame: CropFrame, onFrameChange: (CropFrame) -> Unit, modifier: Modifier = Modifier) {
    val image = remember(picture) { picture.asImageBitmap() }
    val current by rememberUpdatedState(frame)
    val line = MaterialTheme.colorScheme.primary
    val handleRing = MaterialTheme.colorScheme.onPrimary
    val shade = MaterialTheme.colorScheme.scrim.copy(alpha = SHADE_ALPHA)
    val description = stringResource(R.string.feature_documents_crop_frame)
    Canvas(
        modifier
            .pointerInput(picture) {
                val reach = DsSpace.sizeTargetTouch.toPx()
                var held: Int? = null
                detectDragGestures(
                    onDragStart = { at ->
                        val rect = fitted(size.toSize(), picture)
                        held = current.corners.indices
                            .minByOrNull { (rect.at(current.corners[it]) - at).getDistance() }
                            ?.takeIf { (rect.at(current.corners[it]) - at).getDistance() <= reach }
                    },
                    onDragEnd = { held = null },
                    onDragCancel = { held = null },
                ) { change, dragged ->
                    val index = held ?: return@detectDragGestures
                    change.consume()
                    val rect = fitted(size.toSize(), picture)
                    onFrameChange(current.with(index, rect.fractionOf(rect.at(current.corners[index]) + dragged)))
                }
            }
            .semantics { contentDescription = description },
    ) {
        val rect = fitted(size, picture)
        drawImage(
            image,
            dstOffset = IntOffset(rect.left.roundToInt(), rect.top.roundToInt()),
            dstSize = IntSize(rect.width.roundToInt(), rect.height.roundToInt()),
        )
        val points = frame.corners.map { rect.at(it) }
        val cut = Path().apply {
            moveTo(points[0].x, points[0].y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        drawPath(Path().apply { fillType = PathFillType.EvenOdd; addRect(rect); addPath(cut) }, shade)
        drawPath(cut, line, style = Stroke(DsSpace.borderWidth2.toPx()))
        points.forEach {
            drawCircle(line, DsSpace.space12.toPx(), it)
            drawCircle(handleRing, DsSpace.space12.toPx(), it, style = Stroke(DsSpace.borderWidth2.toPx()))
        }
    }
}

/** How much the picture outside the cut is dimmed. */
private const val SHADE_ALPHA = 0.5f

@PreviewLightDark
@Composable
private fun CropEditorPreview() {
    // A pale "page" on a darker table, as a photographed letter would look.
    val picture = remember {
        createBitmap(300, 400).also {
            it.eraseColor(android.graphics.Color.HSVToColor(floatArrayOf(30f, 0.4f, 0.45f)))
            android.graphics.Canvas(it).drawRect(50f, 40f, 260f, 370f, Paint().apply { color = android.graphics.Color.HSVToColor(floatArrayOf(40f, 0.05f, 0.98f)) })
        }
    }
    VaultAnythingTheme {
        Surface {
            CropEditor(
                picture,
                CropFrame(listOf(Offset(0.15f, 0.1f), Offset(0.88f, 0.12f), Offset(0.85f, 0.92f), Offset(0.18f, 0.9f))),
                onFrameChange = {},
                Modifier.fillMaxWidth().height(DsSpace.sizePreviewMax).padding(DsSpace.space16),
            )
        }
    }
}
