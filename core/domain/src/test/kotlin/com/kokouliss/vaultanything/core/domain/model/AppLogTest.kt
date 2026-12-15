package com.kokouliss.vaultanything.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppLogTest {

    @Test
    fun `the log keeps the latest lines, in order`() {
        repeat(MAX_LOG_LINES + 5) { AppLog.add("line $it", atMillis = it.toLong()) }

        assertThat(AppLog.lines.value).hasSize(MAX_LOG_LINES)
        assertThat(AppLog.lines.value.first()).isEqualTo(LogLine(5L, "line 5"))
        assertThat(AppLog.lines.value.last().text).isEqualTo("line ${MAX_LOG_LINES + 4}")
    }
}
