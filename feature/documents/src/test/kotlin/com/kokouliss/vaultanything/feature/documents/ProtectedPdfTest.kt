package com.kokouliss.vaultanything.feature.documents

import com.google.common.truth.Truth.assertThat
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// PdfBox-Android logs through android.util.Log, so the test runs on Robolectric.
@RunWith(RobolectricTestRunner::class)
class ProtectedPdfTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `the copy opens with the password and with nothing else`() {
        val source = folder.newFile("result.pdf")
        PDDocument().use { pdf ->
            pdf.addPage(PDPage())
            pdf.save(source)
        }
        val target = File(folder.root, "out/result.pdf")

        protectPdf(source, target, "orange tree")

        try {
            PDDocument.load(target).close()
            throw AssertionError("opened without a password")
        } catch (expected: InvalidPasswordException) {
            // Right: the password is needed.
        }
        PDDocument.load(target, "orange tree").use { pdf ->
            assertThat(pdf.isEncrypted).isTrue()
            assertThat(pdf.numberOfPages).isEqualTo(1)
        }
    }
}
