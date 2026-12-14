package com.kokouliss.vaultanything.feature.documents

import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TextPreviewTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun `a short file is shown whole, a long one is cut with an ellipsis`() {
        val short = folder.newFile().apply { writeText("Dear all,\nsee you Sunday.") }
        val long = folder.newFile().apply { writeText("x".repeat(30)) }

        assertThat(readTextPreview(short.path, limit = 100)).isEqualTo("Dear all,\nsee you Sunday.")
        assertThat(readTextPreview(long.path, limit = 10)).isEqualTo("x".repeat(10) + "…")
        assertThat(readTextPreview(folder.root.resolve("missing.txt").path)).isNull()
    }
}
