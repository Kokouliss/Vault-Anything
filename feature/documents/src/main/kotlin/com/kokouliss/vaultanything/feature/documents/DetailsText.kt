package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.component.fieldLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The document's details as plain text, a line each, as its page shows them: the title, the
 * categories and tags, the fields, the date, the expiry, the link and the note. For the clipboard,
 * and for a share without the file. Who owns it and who added it stay in the app.
 */
internal fun Context.detailsText(document: Document): String {
    val details = document.details
    val day = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
    return buildList {
        add(document.title)
        (details.allCategories.map { categoryLabel(it) } + details.tags).takeIf { it.isNotEmpty() }?.let { add(it.joinToString(", ")) }
        details.fields.forEach { (field, value) -> add("${fieldLabel(field)}: $value") }
        details.dateDay?.let { add(getString(R.string.feature_documents_dated, LocalDate.ofEpochDay(it).format(day))) }
        details.expiresDay?.let { add(getString(R.string.feature_documents_expires_on, LocalDate.ofEpochDay(it).format(day))) }
        document.link?.let { add(it) }
        details.note?.let { add("${getString(R.string.feature_documents_note)}: $it") }
    }.joinToString("\n")
}
