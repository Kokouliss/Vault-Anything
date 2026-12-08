package com.kokouliss.vaultanything.feature.documents

import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import java.io.File

/** A password for a PDF: short ones are guessed in no time. */
internal const val MIN_PDF_PASSWORD_LENGTH = 4

/**
 * Blocking. Writes to [target] a copy of the PDF at [source] that opens only with [password]
 * (AES-256, which every current reader knows). Throws IOException for a file that is not a PDF.
 */
internal fun protectPdf(source: File, target: File, password: String) {
    // Pages are kept in a temporary file, not in memory: a scan runs to the 25 MB limit.
    PDDocument.load(source, MemoryUsageSetting.setupTempFileOnly()).use { pdf ->
        pdf.protect(
            StandardProtectionPolicy(password, password, AccessPermission()).apply {
                encryptionKeyLength = 256
                setPreferAES(true)
            },
        )
        target.parentFile?.mkdirs()
        pdf.save(target)
    }
}
