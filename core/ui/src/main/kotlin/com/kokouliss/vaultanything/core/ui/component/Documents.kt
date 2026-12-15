package com.kokouliss.vaultanything.core.ui.component

import android.content.Context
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

/** The same, outside composition: for text that leaves the app. */
fun Context.categoryLabel(category: String): String = BUILT_IN_CATEGORIES[category]?.let { getString(it) } ?: category

/** The icons a category can have, by the key the database stores (DEFAULT_CATEGORY_ICONS in core/domain): drawable and name. */
val CATEGORY_ICONS: Map<String, Pair<Int, Int>> = mapOf(
    "badge" to (AppIcons.Badge to R.string.core_ui_icon_badge),
    "health" to (AppIcons.Hospital to R.string.core_ui_icon_health),
    "home" to (AppIcons.Home to R.string.core_ui_icon_home),
    "car" to (AppIcons.Car to R.string.core_ui_icon_car),
    "school" to (AppIcons.School to R.string.core_ui_icon_school),
    "finance" to (AppIcons.Bank to R.string.core_ui_icon_bank),
    "folder" to (AppIcons.Folder to R.string.core_ui_icon_folder),
    "pets" to (AppIcons.Pets to R.string.core_ui_icon_pets),
    "work" to (AppIcons.Work to R.string.core_ui_icon_work),
    "travel" to (AppIcons.Flight to R.string.core_ui_icon_travel),
    "insurance" to (AppIcons.Shield to R.string.core_ui_icon_insurance),
    "receipt" to (AppIcons.Receipt to R.string.core_ui_icon_receipt),
    "person" to (AppIcons.Person to R.string.core_ui_icon_person),
    "star" to (AppIcons.Star to R.string.core_ui_icon_star),
    "event" to (AppIcons.Event to R.string.core_ui_icon_calendar),
    "mail" to (AppIcons.Mail to R.string.core_ui_icon_mail),
)

/** What a mark's flag says to TalkBack (MARKS in core/domain). */
@Composable
fun markName(mark: String): String = stringResource(
    when (mark) {
        "red" -> R.string.core_ui_mark_red
        "orange" -> R.string.core_ui_mark_orange
        "gold" -> R.string.core_ui_mark_gold
        "green" -> R.string.core_ui_mark_green
        "blue" -> R.string.core_ui_mark_blue
        else -> R.string.core_ui_mark_purple
    },
)

/** The drawable for an icon key; a key this build does not know shows a folder. */
@DrawableRes
fun categoryIcon(key: String): Int = CATEGORY_ICONS[key]?.first ?: AppIcons.Folder

@Composable
fun categoryIconName(key: String): String = stringResource(CATEGORY_ICONS[key]?.second ?: R.string.core_ui_icon_folder)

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

/** The same, outside composition: for text that leaves the app. */
fun Context.fieldLabel(field: String): String = BUILT_IN_FIELDS[field]?.let { getString(it) } ?: field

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
