package com.kokouliss.vaultanything.feature.documents

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SmallerPdfTest {

    @Test
    fun `an A4 page is drawn at the asked sharpness`() {
        // 595 × 842 points is A4; at 150 dpi that is about 1240 × 1754 pixels.
        assertThat(pagePixels(595, 842, 150)).isEqualTo(1240 to 1754)
    }

    @Test
    fun `a poster-sized page is capped so it fits in memory`() {
        val (width, height) = pagePixels(2384, 3370, 150)
        assertThat(height).isEqualTo(2400)
        assertThat(width).isEqualTo(1698)
    }
}
