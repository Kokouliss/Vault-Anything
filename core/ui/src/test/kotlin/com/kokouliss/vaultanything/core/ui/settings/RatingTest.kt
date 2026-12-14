package com.kokouliss.vaultanything.core.ui.settings

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class RatingTest {

    private val day = 24 * 60 * 60 * 1000L

    @Test
    fun `the app asks two weeks after the first opening, and not before`() {
        assertFalse(ratingDue(sinceMillis = 1_000L, postponed = 0, answered = false, nowMillis = 1_000L + 13 * day))
        assertTrue(ratingDue(sinceMillis = 1_000L, postponed = 0, answered = false, nowMillis = 1_000L + 14 * day))
    }

    @Test
    fun `an answer, three laters, or an unknown first opening stop the asking`() {
        assertFalse(ratingDue(sinceMillis = 1_000L, postponed = 0, answered = true, nowMillis = 1_000L + 30 * day))
        assertTrue(ratingDue(sinceMillis = 1_000L, postponed = 2, answered = false, nowMillis = 1_000L + 30 * day))
        assertFalse(ratingDue(sinceMillis = 1_000L, postponed = 3, answered = false, nowMillis = 1_000L + 30 * day))
        assertFalse(ratingDue(sinceMillis = 0L, postponed = 0, answered = false, nowMillis = 30 * day))
    }
}
