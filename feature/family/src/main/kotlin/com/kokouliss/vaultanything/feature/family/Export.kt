package com.kokouliss.vaultanything.feature.family

import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.Space
import java.io.File
import java.io.OutputStream
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/** What came of an export: how many documents are in the zip, and how many of their files could not be fetched. */
internal data class ExportResult(val documents: Int, val missingFiles: Int)

/** The list of every document with its details, inside the zip. Its name carries the format's version, as anything that leaves the app does. */
internal const val EXPORT_LIST = "documents-v1.csv"

private val EXPORT_COLUMNS = listOf("Title", "Owner", "Category", "Tags", "Date", "Valid until", "Note", "Fields", "Tasks", "Link", "File", "Added by")

/** What a file name may not hold on a phone or a computer. */
private val UNSAFE_IN_NAME = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

/**
 * Blocking apart from [fetch]: run it off the main thread. Writes [documents], the ones the member
 * sees, as one zip to [out]: each file under `files/<owner>/`, then [EXPORT_LIST] with every detail,
 * links included. [fetch] gives the path of a document's file on this phone, or null when it cannot
 * be had; such a document is listed without a file. [onProgress] is called with the count so far.
 */
internal suspend fun exportDocuments(
    space: Space,
    documents: List<Document>,
    fetch: suspend (Document) -> String?,
    out: OutputStream,
    onProgress: (done: Int) -> Unit = {},
): ExportResult {
    val rows = mutableListOf(EXPORT_COLUMNS)
    val taken = mutableSetOf<String>()
    var missing = 0
    ZipOutputStream(out).use { zip ->
        documents.forEachIndexed { index, document ->
            coroutineContext.ensureActive()
            val owner = space.member(document.ownerId)?.name ?: document.ownerId
            var entry: String? = null
            if (document.kind.hasFile) {
                val path = fetch(document)
                if (path == null) {
                    missing++
                } else {
                    entry = uniqueName("files/${safeName(owner)}/${safeName(document.title)}${extensionOf(document.fileName)}", taken)
                    zip.putNextEntry(ZipEntry(entry))
                    File(path).inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            rows += listOf(
                document.title,
                owner,
                document.details.allCategories.joinToString("; "),
                document.details.tags.joinToString(", "),
                document.details.dateDay?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty(),
                document.details.expiresDay?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty(),
                document.details.note.orEmpty(),
                document.details.fields.entries.joinToString("; ") { (field, value) -> "$field: $value" },
                document.details.tasks.joinToString("; ") { (if (it.isDone) "[x] " else "[ ] ") + it.text },
                document.link.orEmpty(),
                entry.orEmpty(),
                document.addedByName,
            )
            onProgress(index + 1)
        }
        zip.putNextEntry(ZipEntry(EXPORT_LIST))
        // The byte-order mark makes spreadsheets read the Greek as UTF-8.
        zip.write(("\uFEFF" + rows.joinToString("") { row -> row.joinToString(",", postfix = "\r\n") { csvCell(it) } }).toByteArray())
        zip.closeEntry()
    }
    return ExportResult(documents.size, missing)
}

private fun safeName(name: String): String = name.replace(UNSAFE_IN_NAME, "_").trim().ifEmpty { "document" }

/** ".pdf" from "scan.pdf"; nothing when the name has no extension. */
private fun extensionOf(fileName: String?): String = fileName?.substringAfterLast('.', "")?.takeIf { it.isNotEmpty() }?.let { ".$it" }.orEmpty()

/** [name], or "name (2)", "name (3)" when it is taken already, keeping the extension at the end. */
private fun uniqueName(name: String, taken: MutableSet<String>): String {
    var candidate = name
    var n = 1
    while (!taken.add(candidate)) {
        n++
        val dot = name.lastIndexOf('.').takeIf { it > name.lastIndexOf('/') } ?: name.length
        candidate = name.substring(0, dot) + " ($n)" + name.substring(dot)
    }
    return candidate
}

private fun csvCell(value: String): String =
    if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + value.replace("\"", "\"\"") + "\"" else value
