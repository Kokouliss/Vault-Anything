package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/** An A4 page in points, as PdfDocument counts them. */
internal const val A4_WIDTH = 595
internal const val A4_HEIGHT = 842

/** The long side of an identity card, a driving licence or an insurance card (ID-1, 85.6 mm) in points: the page shows each side at its real size. */
internal const val CARD_LONG_SIDE = 243f

/** Between the two sides, half an inch of paper. */
internal const val SIDE_GAP = 36f

/** The longest side of a scan as it is drawn: enough for the small print on a card, without holding two camera-sized pictures. */
private const val SCAN_PX = 2000

/** Where one side goes on the page, in points from the top left. */
internal data class Placed(val left: Float, val top: Float, val width: Float, val height: Float)

/**
 * Lays [sides] (each a width and a height, in any unit) on an A4 page: every side scaled so its
 * longer edge is [CARD_LONG_SIDE], stacked [SIDE_GAP] apart and centred both ways, like the front
 * and back of a card photocopied onto one sheet.
 */
internal fun placeSides(sides: List<Pair<Int, Int>>): List<Placed> {
    val sizes = sides.map { (width, height) ->
        val scale = CARD_LONG_SIDE / max(width, height)
        width * scale to height * scale
    }
    val total = sizes.sumOf { it.second.toDouble() }.toFloat() + SIDE_GAP * (sizes.size - 1).coerceAtLeast(0)
    var top = (A4_HEIGHT - total) / 2
    return sizes.map { (width, height) ->
        Placed((A4_WIDTH - width) / 2, top, width, height).also { top += height + SIDE_GAP }
    }
}

/** Blocking. Draws the scans at [sides] on one A4 page and writes it as a PDF to [target]. Throws IOException for a picture that cannot be read. */
internal fun Context.writeIdCardPage(sides: List<Uri>, target: File) {
    val bitmaps = sides.map { uri ->
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = max(info.size.width, info.size.height)
            if (longest > SCAN_PX) {
                val scale = SCAN_PX.toFloat() / longest
                decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
            }
        }
    }
    try {
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        placeSides(bitmaps.map { it.width to it.height }).forEachIndexed { index, at ->
            page.canvas.drawBitmap(bitmaps[index], null, RectF(at.left, at.top, at.left + at.width, at.top + at.height), paint)
        }
        pdf.finishPage(page)
        target.parentFile?.mkdirs()
        FileOutputStream(target).use { pdf.writeTo(it) }
        pdf.close()
    } finally {
        bitmaps.forEach { it.recycle() }
    }
}
