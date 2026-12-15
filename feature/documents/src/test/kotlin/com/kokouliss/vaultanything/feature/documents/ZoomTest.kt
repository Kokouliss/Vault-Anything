package com.kokouliss.vaultanything.feature.documents

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ZoomTest {
    private val box = IntSize(400, 600)

    @Test
    fun `a zoomed page pans only as far as its edges, and sits still when it fits`() {
        assertThat(panInBox(Offset(50f, -80f), 2f, box)).isEqualTo(Offset(50f, -80f))
        assertThat(panInBox(Offset(900f, -900f), 2f, box)).isEqualTo(Offset(200f, -300f))
        assertThat(panInBox(Offset(900f, 900f), 1f, box)).isEqualTo(Offset.Zero)
    }
}
