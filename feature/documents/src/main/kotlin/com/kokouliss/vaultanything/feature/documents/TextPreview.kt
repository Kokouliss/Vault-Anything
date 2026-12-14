package com.kokouliss.vaultanything.feature.documents

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import ds.tokens.DsSpace
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How much of a text file the page shows. Enough for a letter or a list; the rest is a tap away in Open. */
internal const val TEXT_PREVIEW_CHARS = 10_000

/** Blocking. The first [TEXT_PREVIEW_CHARS] of the text file at [path], with "…" when there is more, or null when it cannot be read. */
internal fun readTextPreview(path: String, limit: Int = TEXT_PREVIEW_CHARS): String? = try {
    File(path).bufferedReader().use { reader ->
        val chars = CharArray(limit)
        var read = 0
        while (read < limit) {
            val n = reader.read(chars, read, limit - read)
            if (n < 0) break
            read += n
        }
        String(chars, 0, read) + if (reader.read() >= 0) "…" else ""
    }
} catch (e: IOException) {
    null
}

/** The start of the text file at [path], to scroll through on the document's page. */
@Composable
internal fun TextPreview(path: String, modifier: Modifier = Modifier) {
    val text by produceState<String?>(null, path) { value = withContext(Dispatchers.IO) { readTextPreview(path) } }
    Box(modifier.verticalScroll(rememberScrollState()).padding(DsSpace.space16)) {
        Text(
            text ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
