package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

private const val PREFERENCES = "dossiers"
private const val KEY_COUNTS = "counts"

/** Whether each dossier on the home screen says how many documents this member may see in it. Chosen under Settings. */
fun dossierCounts(context: Context): Boolean = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_COUNTS, true)

fun saveDossierCounts(context: Context, on: Boolean) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(KEY_COUNTS, on) }
}
