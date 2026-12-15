package com.kokouliss.vaultanything.core.ui.settings

import kotlin.test.assertEquals
import org.junit.Test

class RecentDocumentsTest {
    @Test
    fun `an opened document goes on top once, and the list stays short`() {
        val a = RecentRef("s1", "a")
        val b = RecentRef("s1", "b")
        assertEquals(listOf(b, a), listOf(a).withOpened(b))
        assertEquals(listOf(a, b), listOf(b, a).withOpened(a))
        val many = (1..RECENT_KEPT).map { RecentRef("s1", "d$it") }
        val longer = many.withOpened(RecentRef("s2", "new"))
        assertEquals(RECENT_KEPT, longer.size)
        assertEquals(RecentRef("s2", "new"), longer.first())
        assertEquals(many.dropLast(1), longer.drop(1))
    }
}
