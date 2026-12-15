package com.kokouliss.vaultanything.core.ui.settings

import android.content.Context
import androidx.core.content.edit

/**
 * How big a photo or a gallery picture is kept when it is added: its longer side in pixels and
 * the JPEG quality it is saved at. Scans and PDFs are never touched. Chosen under Settings.
 */
enum class PictureSize(val key: String, val maxPx: Int, val quality: Int) {
    SMALL("small", 1200, 70),
    MEDIUM("medium", 2000, 80),
    LARGE("large", 3000, 90),

    /** The picture as it was taken. */
    ORIGINAL("original", 0, 100);

    companion object {
        val DEFAULT = MEDIUM
        fun fromKey(key: String?): PictureSize = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

private const val PREFERENCES = "pictures"
private const val KEY_SIZE = "size"
private const val KEY_AUTO_CROP = "auto_crop"

/** The size chosen on this phone. */
fun pictureSize(context: Context): PictureSize =
    PictureSize.fromKey(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_SIZE, null))

fun savePictureSize(context: Context, size: PictureSize) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putString(KEY_SIZE, size.key) }
}

/** Whether the crop screen opens by itself once a photo is taken or one picture is picked. Chosen under Settings. */
fun autoCrop(context: Context): Boolean = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_CROP, true)

fun saveAutoCrop(context: Context, auto: Boolean) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(KEY_AUTO_CROP, auto) }
}
