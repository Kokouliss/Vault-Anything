package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import android.graphics.ImageDecoder
import android.net.Uri
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.FileType
import com.kokouliss.vaultanything.core.domain.model.fileTypeOf
import com.kokouliss.vaultanything.core.domain.model.fitWithin
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import java.io.DataInputStream
import java.io.File
import java.io.FileNotFoundException
import kotlin.math.max

/** A picture or a PDF: a document whose file is made of pages, to swipe through and to add to. */
internal val Document.hasPages: Boolean get() = mimeType == "application/pdf" || kind == DocumentKind.IMAGE

/** A plain text file: read on its page, not drawn as pages. */
internal val Document.isText: Boolean get() = kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) == FileType.TEXT

/** The long side of a picture's page in points: an A4 sheet's, so a photo prints like a scan. */
private const val PAGE_POINTS = 842f

/** The long side of a picture on a page, in pixels: enough to read, little enough to keep the file small. */
private const val PAGE_PX = 2000

private const val JPEG_QUALITY = 0.85f

/** One page to write: page [index] of [pdf], or the picture at [picture]. */
private class Page(val pdf: PDDocument?, val index: Int, val picture: Uri?)

/**
 * Blocking. Writes to [target] one PDF of the pages at [sources], in that order: a PDF's own
 * pages, or one page for a picture. [order] gets the indexes of all those pages and gives back
 * the ones to keep, in the order wanted; it keeps them all as they are when left out. Throws
 * IOException for a source that cannot be read, or a PDF that needs a password.
 */
internal fun Context.writePages(sources: List<Uri>, target: File, order: (List<Int>) -> List<Int> = { it }) {
    val opened = mutableListOf<PDDocument>()
    try {
        val pages = sources.flatMap { uri ->
            if (isPdf(uri)) {
                val pdf = contentResolver.openInputStream(uri).use { PDDocument.load(it, MemoryUsageSetting.setupTempFileOnly()) }
                opened += pdf
                (0 until pdf.numberOfPages).map { Page(pdf, it, null) }
            } else {
                listOf(Page(null, 0, uri))
            }
        }
        PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { out ->
            for (index in order(pages.indices.toList())) {
                val page = pages[index]
                if (page.pdf != null) out.importPage(page.pdf.getPage(page.index)) else out.addPicturePage(this, page.picture!!)
            }
            target.parentFile?.mkdirs()
            out.save(target)
        }
    } finally {
        opened.forEach { it.close() }
    }
}

/** Blocking. Whether the file at [uri] starts the way every PDF does. Anything else is taken for a picture. */
private fun Context.isPdf(uri: Uri): Boolean {
    val head = ByteArray(4)
    contentResolver.openInputStream(uri)?.use { DataInputStream(it).readFully(head) } ?: throw FileNotFoundException(uri.toString())
    return head.contentEquals("%PDF".toByteArray())
}

/** Draws the picture at [uri] on a new last page, the page the picture's shape. */
private fun PDDocument.addPicturePage(context: Context, uri: Uri) {
    val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val (width, height) = fitWithin(info.size.width, info.size.height, PAGE_PX)
        decoder.setTargetSize(width, height)
    }
    try {
        val picture = JPEGFactory.createFromImage(this, bitmap, JPEG_QUALITY)
        val scale = PAGE_POINTS / max(bitmap.width, bitmap.height)
        val page = PDPage(PDRectangle(bitmap.width * scale, bitmap.height * scale))
        addPage(page)
        PDPageContentStream(this, page).use { it.drawImage(picture, 0f, 0f, page.mediaBox.width, page.mediaBox.height) }
    } finally {
        bitmap.recycle()
    }
}
