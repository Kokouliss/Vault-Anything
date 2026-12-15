package com.kokouliss.vaultanything.feature.documents

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.createBitmap
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.theme.tabular
import ds.tokens.DsSpace
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The widest a page is drawn, in pixels, however wide the screen: enough to read, little enough to keep in memory. */
private const val MAX_PAGE_WIDTH = 1600

/**
 * The pages of a PDF on this phone. PdfRenderer draws one page at a time, so every use goes
 * through one lock, closing too: a page being drawn is finished before the file is let go.
 */
private class Pdf(file: File) {
    private val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = PdfRenderer(descriptor)
    private var closed = false
    val count: Int = renderer.pageCount

    /** Blocking. Page [index] drawn [width] pixels wide on white paper, or null once closed. */
    fun draw(index: Int, width: Int): Bitmap? = synchronized(this) {
        if (closed) return null
        renderer.openPage(index).use { page ->
            val height = (width.toLong() * page.height / page.width).toInt().coerceAtLeast(1)
            createBitmap(width, height).also {
                it.eraseColor(Color.WHITE)
                page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
        }
    }

    fun close() = synchronized(this) {
        closed = true
        renderer.close()
        descriptor.close()
    }
}

/** A document's file on this phone as pages: a PDF's own, or the one page of a picture. */
internal class FilePages private constructor(private val path: String, private val pdf: Pdf?) {
    val count: Int = pdf?.count ?: 1

    /** Blocking. Page [index] at most [width] pixels wide, or null when it cannot be drawn. */
    fun draw(index: Int, width: Int): Bitmap? = try {
        if (pdf != null) pdf.draw(index, width) else decodePicture(path, width)
    } catch (e: IOException) {
        null
    }

    fun close() {
        pdf?.close()
    }

    companion object {
        /** Null for a PDF that cannot be opened, or one that needs a password of its own. */
        fun open(path: String, isPdf: Boolean): FilePages? = try {
            FilePages(path, if (isPdf) Pdf(File(path)) else null).takeIf { it.count > 0 }
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
    }
}

/** The pages of the file at [path], let go when the screen is. Null when they cannot be shown. */
@Composable
internal fun rememberFilePages(path: String, isPdf: Boolean): FilePages? {
    val pages = remember(path, isPdf) { FilePages.open(path, isPdf) }
    DisposableEffect(pages) { onDispose { pages?.close() } }
    return pages
}

/**
 * [pages] side by side to swipe through, each drawn at the width of the screen, with "2 / 5" under
 * them. Someone who may change the pages gets [onMove] and [onRemove] beside it: the page shown
 * moves one earlier or later, or goes. [showPage] is the page to swipe to once the pages changed.
 */
@Composable
internal fun PageSwiper(
    pages: FilePages,
    modifier: Modifier = Modifier,
    showPage: Int? = null,
    onMove: ((from: Int, to: Int) -> Unit)? = null,
    onRemove: ((Int) -> Unit)? = null,
    enabled: Boolean = true,
) {
    val count = pages.count
    val pager = rememberPagerState { count }
    // The page pinched larger, if any: while it is, a drag pans it instead of turning the page.
    var zoomedPage by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(pages, showPage) { showPage?.let { pager.scrollToPage(it.coerceIn(0, count - 1)) } }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DsSpace.space8)) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
            val width = with(LocalDensity.current) { maxWidth.roundToPx() }.coerceAtMost(MAX_PAGE_WIDTH)
            HorizontalPager(pager, Modifier.fillMaxSize(), pageSpacing = DsSpace.space8, userScrollEnabled = zoomedPage != pager.currentPage) { index ->
                val picture by produceState<ImageBitmap?>(null, pages, index, width) {
                    value = withContext(Dispatchers.IO) { pages.draw(index, width)?.asImageBitmap() }
                }
                DisposableEffect(index) { onDispose { if (zoomedPage == index) zoomedPage = null } }
                picture?.let {
                    ZoomablePage(
                        it,
                        contentDescription = if (count > 1) stringResource(R.string.feature_documents_page_of, index + 1, count) else null,
                        onZoomChange = { zoomed -> if (zoomed) zoomedPage = index else if (zoomedPage == index) zoomedPage = null },
                    )
                }
            }
        }
        val current = pager.currentPage
        val counter = stringResource(R.string.feature_documents_page_count, current + 1, count)
        if (count > 1 && onMove != null && onRemove != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onMove(current, current - 1) }, enabled = enabled && current > 0) {
                    AppIcon(AppIcons.ArrowBack, stringResource(R.string.feature_documents_page_earlier))
                }
                Text(counter, style = MaterialTheme.typography.labelLarge.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = { onMove(current, current + 1) }, enabled = enabled && current < count - 1) {
                    AppIcon(AppIcons.ArrowForward, stringResource(R.string.feature_documents_page_later))
                }
                IconButton(onClick = { onRemove(current) }, enabled = enabled) {
                    AppIcon(AppIcons.Delete, stringResource(R.string.feature_documents_remove_page))
                }
            }
        } else if (count > 1) {
            Text(
                counter,
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The most a page is pinched larger than it fits. */
private const val MAX_ZOOM = 4f

/** What a double tap zooms to; the second double tap fits the page again. */
private const val DOUBLE_TAP_ZOOM = 2.5f

/**
 * One page, fitted to its box, that a pinch makes larger and a drag then pans, kept inside the
 * box; a double tap zooms in on the spot, or fits it again. [onZoomChange] says when it is larger
 * than it fits, so the pager stops turning pages under a pan.
 */
@Composable
private fun ZoomablePage(picture: ImageBitmap, contentDescription: String?, onZoomChange: (Boolean) -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    fun set(newScale: Float, wanted: Offset) {
        scale = newScale
        offset = panInBox(wanted, newScale, size)
        onZoomChange(newScale > 1f)
    }
    val transform = rememberTransformableState { zoom, pan, _ -> set((scale * zoom).coerceIn(1f, MAX_ZOOM), offset + pan) }
    Image(
        picture,
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { tap ->
                    // Zooms in around the tapped spot: the spot stays under the finger.
                    val centre = Offset(size.width / 2f, size.height / 2f)
                    if (scale > 1f) set(1f, Offset.Zero) else set(DOUBLE_TAP_ZOOM, (centre - tap) * (DOUBLE_TAP_ZOOM - 1))
                })
            }
            .transformable(transform, canPan = { scale > 1f })
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
        contentScale = ContentScale.Fit,
        alignment = Alignment.Center,
    )
}

/** Where a page scaled by [scale] in a box of [size] may sit when it wants to be at [wanted]: it never leaves the box, and fits it again at 1. */
internal fun panInBox(wanted: Offset, scale: Float, size: IntSize): Offset {
    if (scale <= 1f) return Offset.Zero
    val maxX = size.width * (scale - 1) / 2
    val maxY = size.height * (scale - 1) / 2
    return Offset(wanted.x.coerceIn(-maxX, maxX), wanted.y.coerceIn(-maxY, maxY))
}

/** Blocking. The picture at [path], at most [width] pixels wide, turned the way the camera held it. */
private fun decodePicture(path: String, width: Int): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(File(path))) { decoder, info, _ ->
        if (info.size.width > width) decoder.setTargetSize(width, (info.size.height.toLong() * width / info.size.width).toInt().coerceAtLeast(1))
    }
