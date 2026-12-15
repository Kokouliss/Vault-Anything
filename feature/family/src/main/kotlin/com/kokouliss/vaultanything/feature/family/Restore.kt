package com.kokouliss.vaultanything.feature.family

import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json
import kotlin.coroutines.coroutineContext

/** What came of a restore: how many documents were added, and how many could not be. */
internal data class RestoreResult(val documents: Int, val failed: Int)

/** A manifest from a newer app may name details this one does not know. */
private val manifestJson = Json { ignoreUnknownKeys = true }

/**
 * Blocking apart from [add]: run it off the main thread. Reads a zip from [exportDocuments] out of
 * [input]: its files are put under [into], then [add] is called for each listed document with its
 * file, or null for a link, a note, or a file that was not in the zip, and says whether the document
 * was added. [onProgress] is called with the count so far and the total. Null for a zip without the
 * list, as the ones saved before the list was added are.
 */
internal suspend fun restoreDocuments(
    input: InputStream,
    into: File,
    onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    add: suspend (ExportedDocument, File?) -> Boolean,
): RestoreResult? {
    var manifest: List<ExportedDocument>? = null
    val root = into.canonicalFile
    ZipInputStream(input).use { zip ->
        generateSequence { zip.nextEntry }.forEach { entry ->
            coroutineContext.ensureActive()
            if (entry.name == EXPORT_MANIFEST) {
                manifest = manifestJson.decodeFromString(zip.readBytes().decodeToString())
            } else if (entry.name.startsWith("files/") && !entry.isDirectory) {
                val file = File(root, entry.name).canonicalFile
                // A zip from elsewhere may try to climb out of the folder with "..".
                if (!file.startsWith(root)) return@forEach
                file.parentFile?.mkdirs()
                file.outputStream().use { zip.copyTo(it) }
            }
        }
    }
    val documents = manifest ?: return null
    var failed = 0
    documents.forEachIndexed { index, document ->
        coroutineContext.ensureActive()
        if (!add(document, document.file?.let { File(root, it) }?.takeIf { it.isFile })) failed++
        onProgress(index + 1, documents.size)
    }
    return RestoreResult(documents.size - failed, failed)
}
