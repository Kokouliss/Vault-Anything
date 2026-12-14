package com.kokouliss.vaultanything.core.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** One thing the app did or could not do, at [atMillis]. */
data class LogLine(val atMillis: Long, val text: String)

/** How many lines [AppLog] keeps: the latest ones. */
const val MAX_LOG_LINES = 200

/**
 * What the app did lately, for when something needs looking into: uploads, and writes the server
 * turned down. Kept while the app runs, shown under Settings. A line names no document, member or
 * space, so it can be sent to whoever helps.
 */
object AppLog {
    private val _lines = MutableStateFlow<List<LogLine>>(emptyList())
    val lines: StateFlow<List<LogLine>> = _lines.asStateFlow()

    fun add(text: String, atMillis: Long = System.currentTimeMillis()) {
        _lines.update { (it + LogLine(atMillis, text)).takeLast(MAX_LOG_LINES) }
    }
}
