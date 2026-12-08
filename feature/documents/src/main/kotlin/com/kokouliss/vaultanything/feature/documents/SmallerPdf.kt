package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** How sharp the pages of a shrunk PDF are tried, sharpest first. A typed page still reads well at the last. */
private val SHRINK_DPI = intArrayOf(150, 110, 80)

/** The long side of a page picture at most, so a poster-sized page does not run out of memory. */
private const val MAX_PAGE_PIXELS = 2400

private const val JPEG_QUALITY = 0.7f

private const val POINTS_PER_INCH = 72f

/** The picture size, in pixels, for a page of [widthPt] × [heightPt] points at [dpi]. */
internal fun pagePixels(widthPt: Int, heightPt: Int, dpi: Int): Pair<Int, Int> {
    val scale = min(dpi / POINTS_PER_INCH, MAX_PAGE_PIXELS.toFloat() / max(widthPt, heightPt))
    return (widthPt * scale).roundToInt().coerceAtLeast(1) to (heightPt * scale).roundToInt().coerceAtLeast(1)
}

/**
 * Blocking. Writes to [target] the PDF at [source] with each page redrawn as a JPEG picture, at the
 * sharpest of [SHRINK_DPI] that comes to [maxBytes] or less. False when it is not a PDF, needs a
 * password, or does not fit even at the lowest. The words on it stop being selectable text; the app
 * still reads them off the pictures for search.
 */
internal fun Context.shrinkPdf(source: Uri, target: File, maxBytes: Long): Boolean {
    target.parentFile?.mkdirs()
    // PdfRenderer needs a file it can jump around in; what a picker hands over may only stream.
    val copy = File(target.parentFile, "${target.name}.source")
    try {
        contentResolver.openInputStream(source)?.use { input -> copy.outputStream().use { input.copyTo(it) } } ?: return false
        ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                for (dpi in SHRINK_DPI) {
                    writePages(renderer, dpi, target)
                    if (target.length() <= maxBytes) return true
                }
            }
        }
    } catch (e: IOException) {
        // Not a PDF, or not readable.
    } catch (e: SecurityException) {
        // A PDF with a password: PdfRenderer cannot open it.
    } finally {
        copy.delete()
    }
    target.delete()
    return false
}

private fun writePages(renderer: PdfRenderer, dpi: Int, target: File) {
    PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { pdf ->
        repeat(renderer.pageCount) { index ->
            renderer.openPage(index).use { page ->
                val (width, height) = pagePixels(page.width, page.height, dpi)
                val bitmap = createBitmap(width, height)
                // A PDF page has no colour of its own under the ink; paper is white.
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                val picture = JPEGFactory.createFromImage(pdf, bitmap, JPEG_QUALITY)
                bitmap.recycle()
                // The page keeps its size on paper; only the picture on it is coarser.
                val box = PDRectangle(page.width.toFloat(), page.height.toFloat())
                val out = PDPage(box)
                pdf.addPage(out)
                PDPageContentStream(pdf, out).use { it.drawImage(picture, 0f, 0f, box.width, box.height) }
            }
        }
        pdf.save(target)
    }
}
