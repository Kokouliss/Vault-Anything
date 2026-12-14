package com.kokouliss.vaultanything.feature.documents

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CropTest {
    @Test
    fun `a turned frame follows its picture, the top left corner becomes the top right`() {
        val frame = CropFrame(listOf(Offset(0.1f, 0.2f), Offset(0.9f, 0.2f), Offset(0.9f, 0.8f), Offset(0.1f, 0.8f)))

        val turned = frame.turnedCw()

        // The old top left (0.1, 0.2) lands at (0.8, 0.1), as the new top right.
        assertThat(turned.corners[1].x).isWithin(0.001f).of(0.8f)
        assertThat(turned.corners[1].y).isWithin(0.001f).of(0.1f)
        assertThat(turned.corners[0].x).isWithin(0.001f).of(0.2f)
        assertThat(turned.corners[0].y).isWithin(0.001f).of(0.1f)
        turned.turnedCw().turnedCw().turnedCw().corners.zip(frame.corners).forEach { (back, original) ->
            assertThat(back.x).isWithin(0.001f).of(original.x)
            assertThat(back.y).isWithin(0.001f).of(original.y)
        }
        assertThat(CropFrame().turnedCw().isFull).isTrue()
    }

    @Test
    fun `a corner moved off the picture stays on its edge, and the cut is as big as its edges are`() {
        val frame = CropFrame().with(2, Offset(1.4f, 0.5f))

        assertThat(frame.corners[2]).isEqualTo(Offset(1f, 0.5f))
        assertThat(cutSize(listOf(Offset(0f, 0f), Offset(100f, 0f), Offset(100f, 50f), Offset(0f, 50f)))).isEqualTo(IntSize(100, 50))
        // Slanted: the top edge is 100 wide and the bottom 60, so the cut is 80 wide; its sides run 54 long.
        assertThat(cutSize(listOf(Offset(0f, 0f), Offset(100f, 0f), Offset(80f, 50f), Offset(20f, 50f)))).isEqualTo(IntSize(80, 54))
    }
}
