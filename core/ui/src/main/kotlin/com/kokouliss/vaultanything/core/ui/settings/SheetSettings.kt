package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

/** How the sheets lie on the page: one under the other, as one line each, or two to a row with the thumbnail on top. */
enum class ListStyle { SHEETS, COMPACT, GRID }

/**
 * How the sheets on a space page read: with or without the document's date, in full or on one line
 * (chosen under Settings), and how they lie on the page (chosen on the page's menu).
 */
data class SheetSettings(val showDates: Boolean = true, val short: Boolean = false, val style: ListStyle = ListStyle.SHEETS)

private const val PREFERENCES = "sheets"
private const val KEY_DATES = "dates"
private const val KEY_SHORT = "short"
private const val KEY_STYLE = "style"

/** What this phone chose. */
fun sheetSettings(context: Context): SheetSettings = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).let {
    SheetSettings(
        showDates = it.getBoolean(KEY_DATES, true),
        short = it.getBoolean(KEY_SHORT, false),
        style = ListStyle.entries.firstOrNull { style -> style.name == it.getString(KEY_STYLE, null) } ?: ListStyle.SHEETS,
    )
}

fun saveSheetSettings(context: Context, settings: SheetSettings) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit {
        putBoolean(KEY_DATES, settings.showDates)
        putBoolean(KEY_SHORT, settings.short)
        putString(KEY_STYLE, settings.style.name)
    }
}
