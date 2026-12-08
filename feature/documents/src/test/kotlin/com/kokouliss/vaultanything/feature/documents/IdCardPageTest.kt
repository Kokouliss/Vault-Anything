package com.kokouliss.vaultanything.feature.documents

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IdCardPageTest {

    @Test
    fun `two sides of a card sit at real size, one above the other, in the middle of the page`() {
        val (front, back) = placeSides(listOf(1712 to 1080, 1712 to 1080))

        assertThat(front.width).isWithin(0.5f).of(CARD_LONG_SIDE)
        assertThat(front.height).isWithin(0.5f).of(CARD_LONG_SIDE * 1080 / 1712)
        assertThat(front.left).isWithin(0.5f).of((A4_WIDTH - CARD_LONG_SIDE) / 2)
        assertThat(back.left).isEqualTo(front.left)
        assertThat(back.top).isWithin(0.5f).of(front.top + front.height + SIDE_GAP)
        // As much paper above the front as below the back.
        assertThat(front.top).isWithin(0.5f).of(A4_HEIGHT - back.top - back.height)
    }

    @Test
    fun `a side scanned upright is scaled by its height, and one side alone is centred`() {
        val only = placeSides(listOf(600 to 900)).single()

        assertThat(only.height).isWithin(0.5f).of(CARD_LONG_SIDE)
        assertThat(only.width).isWithin(0.5f).of(CARD_LONG_SIDE * 600 / 900)
        assertThat(only.top).isWithin(0.5f).of((A4_HEIGHT - CARD_LONG_SIDE) / 2)
    }
}
