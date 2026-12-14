package com.kokouliss.vaultanything.core.ui.component

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.FileType
import com.kokouliss.vaultanything.core.domain.model.fileTypeOf
import com.kokouliss.vaultanything.core.domain.model.ImageData
import com.kokouliss.vaultanything.core.ui.R
import ds.tokens.DsSpace

// DEFAULT_CATEGORIES in core/domain, each in the phone's language.
private val BUILT_IN_CATEGORIES = mapOf(
    "identity" to R.string.core_ui_category_identity,
    "health" to R.string.core_ui_category_health,
    "home" to R.string.core_ui_category_home,
    "car" to R.string.core_ui_category_car,
    "school" to R.string.core_ui_category_school,
    "finance" to R.string.core_ui_category_finance,
    "other" to R.string.core_ui_category_other,
)

/** A category as the screens show it: a built-in one in the phone's language, a family's own by its name. */
@Composable
fun categoryLabel(category: String): String = BUILT_IN_CATEGORIES[category]?.let { stringResource(it) } ?: category

// DEFAULT_CATEGORY_FIELDS in core/domain, each in the phone's language.
val BUILT_IN_FIELDS = mapOf(
    "number" to R.string.core_ui_field_number,
    "issued_by" to R.string.core_ui_field_issued_by,
    "doctor" to R.string.core_ui_field_doctor,
    "medication" to R.string.core_ui_field_medication,
    "dose" to R.string.core_ui_field_dose,
    "provider" to R.string.core_ui_field_provider,
    "account_number" to R.string.core_ui_field_account_number,
    "plate" to R.string.core_ui_field_plate,
    "insurer" to R.string.core_ui_field_insurer,
    "school" to R.string.core_ui_field_school,
    "grade" to R.string.core_ui_field_grade,
    "amount" to R.string.core_ui_field_amount,
    "payee" to R.string.core_ui_field_payee,
)

/** A field a category asks for, as the screens show it: a built-in one in the phone's language, a family's own by its name. */
@Composable
fun fieldLabel(field: String): String = BUILT_IN_FIELDS[field]?.let { stringResource(it) } ?: field

/** The icon of a document without a picture of its own: a link, or the kind of file it is. */
val Document.icon: Int
    @DrawableRes get() = when (kind) {
        DocumentKind.LINK -> AppIcons.Link
        DocumentKind.NOTE -> AppIcons.StickyNote
        DocumentKind.IMAGE -> AppIcons.Image
        DocumentKind.FILE -> when (fileTypeOf(mimeType, fileName)) {
            FileType.PDF -> AppIcons.PictureAsPdf
            FileType.PICTURE -> AppIcons.Image
            FileType.WORD -> AppIcons.Article
            FileType.SHEET -> AppIcons.Table
            FileType.SLIDES -> AppIcons.Slideshow
            FileType.TEXT -> AppIcons.TextSnippet
            FileType.OTHER -> AppIcons.Document
        }
    }

/** Decoded once per picture. Thumbnails are a few kilobytes, so decoding them here is quicker than a round trip. */
@Composable
fun rememberImageBitmap(image: ImageData?): ImageBitmap? =
    remember(image) { image?.let { BitmapFactory.decodeByteArray(it.bytes, 0, it.bytes.size)?.asImageBitmap() } }

/** The small picture of a document, or the icon of its kind. Decoration: the title next to it says what it is. */
@Composable
fun DocumentThumbnail(document: Document, modifier: Modifier = Modifier, size: Dp = DsSpace.sizeRowLg) {
    val bitmap = rememberImageBitmap(document.thumbnail)
    Box(
        modifier.size(size).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            AppIcon(document.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** "Expires in 12 days", "Expires today" or "Expired 3 days ago". */
@Composable
fun expiryLabel(daysLeft: Long): String = when {
    daysLeft > 0 -> pluralStringResource(R.plurals.core_ui_expires_in, daysLeft.toInt(), daysLeft.toInt())
    daysLeft == 0L -> stringResource(R.string.core_ui_expires_today)
    else -> pluralStringResource(R.plurals.core_ui_expired_ago, (-daysLeft).toInt(), (-daysLeft).toInt())
}
