package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

/** How long the app may be away before it asks for the phone's lock again. */
enum class LockGrace(val seconds: Int) { RIGHT_AWAY(0), HALF_MINUTE(30), FIVE_MINUTES(300), HALF_HOUR(1800) }

private const val PREFERENCES = "lock"
private const val KEY_ON = "on"
private const val KEY_GRACE = "grace"

/** Whether this phone asks for its own lock (fingerprint, face or screen lock) when the app opens. Chosen under Settings. */
fun appLock(context: Context): Boolean = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_ON, false)

fun saveAppLock(context: Context, on: Boolean) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(KEY_ON, on) }
}

fun lockGrace(context: Context): LockGrace = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_GRACE, null)
    .let { saved -> LockGrace.entries.firstOrNull { it.name == saved } ?: LockGrace.RIGHT_AWAY }

fun saveLockGrace(context: Context, grace: LockGrace) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putString(KEY_GRACE, grace.name) }
}

/**
 * Whether the app locks on coming back: it is set to, it was away (left at [awaySince], a clock
 * reading, or below 0 when it was not), and for at least [grace].
 */
fun locksOnReturn(on: Boolean, awaySince: Long, now: Long, grace: LockGrace): Boolean =
    on && awaySince >= 0 && now - awaySince >= grace.seconds * 1000L
