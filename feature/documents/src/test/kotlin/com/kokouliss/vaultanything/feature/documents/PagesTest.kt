package com.kokouliss.vaultanything.feature.documents

import android.net.Uri
import org.robolectric.RuntimeEnvironment
import com.google.common.truth.Truth.assertThat
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// PdfBox-Android logs through android.util.Log, so the test runs on Robolectric.
@RunWith(RobolectricTestRunner::class)
class PagesTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val context = RuntimeEnvironment.getApplication()

    /** A PDF whose pages are [widths] points wide, so each page is told apart by its width. */
    private fun pdf(name: String, vararg widths: Float): Uri {
        val file = folder.newFile(name)
        PDDocument().use { pdf ->
            widths.forEach { pdf.addPage(PDPage(PDRectangle(it, 800f))) }
            pdf.save(file)
        }
        return Uri.fromFile(file)
    }

    private fun widthsOf(file: File): List<Float> = PDDocument.load(file).use { pdf -> pdf.pages.map { it.mediaBox.width } }

    @Test
    fun `the pages of several PDFs are written as one, in the order asked, and some can be left out`() {
        val contract = pdf("contract.pdf", 100f, 200f)
        val annex = pdf("annex.pdf", 300f)
        val out = File(folder.root, "out/pages.pdf")

        context.writePages(listOf(contract, annex), out)
        assertThat(widthsOf(out)).containsExactly(100f, 200f, 300f).inOrder()

        // The annex moved first, and the second page taken out.
        context.writePages(listOf(Uri.fromFile(out)), out) { pages -> listOf(2, 0) }
        assertThat(widthsOf(out)).containsExactly(300f, 100f).inOrder()
    }
}
