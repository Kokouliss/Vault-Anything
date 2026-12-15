package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

/** How the sheets on a space page read: with or without the document's date, in full or on one line. Chosen under Settings. */
data class SheetSettings(val showDates: Boolean = true, val short: Boolean = false)

private const val PREFERENCES = "sheets"
private const val KEY_DATES = "dates"
private const val KEY_SHORT = "short"

/** What this phone chose. */
fun sheetSettings(context: Context): SheetSettings = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).let {
    SheetSettings(showDates = it.getBoolean(KEY_DATES, true), short = it.getBoolean(KEY_SHORT, false))
}

fun saveSheetSettings(context: Context, settings: SheetSettings) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit {
        putBoolean(KEY_DATES, settings.showDates)
        putBoolean(KEY_SHORT, settings.short)
    }
}
