package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

private const val PREFERENCES = "viewer"
private const val KEY_PDF_OUTSIDE = "pdf_outside"

/**
 * Whether this phone skips the app's own pages for a PDF: the document page then shows the first
 * page's picture only, and Open hands the file to another app. Chosen under Settings.
 */
fun pdfOutside(context: Context): Boolean = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_PDF_OUTSIDE, false)

fun savePdfOutside(context: Context, outside: Boolean) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(KEY_PDF_OUTSIDE, outside) }
}
