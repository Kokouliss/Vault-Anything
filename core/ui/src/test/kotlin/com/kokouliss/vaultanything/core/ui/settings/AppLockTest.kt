package com.kokouliss.vaultanything.core.ui.settings

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class AppLockTest {
    @Test
    fun `the app locks on return only when set to, after being away for the grace`() {
        assertTrue(locksOnReturn(on = true, awaySince = 1_000, now = 31_000, grace = LockGrace.HALF_MINUTE))
        assertFalse(locksOnReturn(on = true, awaySince = 1_000, now = 30_000, grace = LockGrace.HALF_MINUTE))
        assertTrue(locksOnReturn(on = true, awaySince = 1_000, now = 1_001, grace = LockGrace.RIGHT_AWAY))
        assertFalse(locksOnReturn(on = true, awaySince = -1, now = 99_000, grace = LockGrace.RIGHT_AWAY))
        assertFalse(locksOnReturn(on = false, awaySince = 1_000, now = 99_000, grace = LockGrace.RIGHT_AWAY))
    }
}
