package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

/** A document opened on this phone: where to find it again. */
data class RecentRef(val spaceId: String, val documentId: String)

/** How many of the documents last opened on this phone the home screen may list; 0 for none. */
val RECENT_COUNTS = listOf(0, 3, 5, 10)
const val DEFAULT_RECENT_COUNT = 5

/** How many are remembered whatever the count shown, so that ones gone or hidden since leave room. */
const val RECENT_KEPT = 10

private const val PREFERENCES = "recent"
private const val KEY_COUNT = "count"
private const val KEY_OPENED = "opened"

/** How many of the documents last opened on this phone the home screen lists. Chosen under Settings. */
fun recentCount(context: Context): Int = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_COUNT, DEFAULT_RECENT_COUNT)

fun saveRecentCount(context: Context, count: Int) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putInt(KEY_COUNT, count) }
}

/** The documents last opened on this phone, newest first. */
fun recentDocuments(context: Context): List<RecentRef> =
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_OPENED, null).orEmpty()
        .lines().filter { it.isNotEmpty() }
        .map { RecentRef(it.substringBefore('/'), it.substringAfter('/')) }

/** Puts [ref] on top of the documents last opened on this phone. */
fun noteOpened(context: Context, ref: RecentRef) {
    val opened = recentDocuments(context).withOpened(ref).joinToString("\n") { "${it.spaceId}/${it.documentId}" }
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putString(KEY_OPENED, opened) }
}

/** This list with [ref] on top, once, and no longer than [RECENT_KEPT]. */
fun List<RecentRef>.withOpened(ref: RecentRef): List<RecentRef> = (listOf(ref) + (this - ref)).take(RECENT_KEPT)
