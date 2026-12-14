package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.core.net.toUri
import com.kokouliss.vaultanything.core.domain.model.fitWithin
import com.kokouliss.vaultanything.core.ui.settings.PictureSize
import com.kokouliss.vaultanything.core.ui.settings.pictureSize
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A JPEG copy of the picture at [uri], no bigger than the size chosen under Settings, as a uri;
 * null when [uri] is not a picture, the choice is "as taken", or it cannot be read, so the file
 * goes up as it is. [name] is what the picker called it; the copy keeps that name.
 */
internal suspend fun Context.smallerPicture(uri: String, name: String): String? = withContext(Dispatchers.IO) {
    val size = pictureSize(this@smallerPicture)
    val source = uri.toUri()
    if (size == PictureSize.ORIGINAL || contentResolver.getType(source)?.startsWith("image/") != true) return@withContext null
    try {
        // ImageDecoder applies the camera's rotation, so the copy is upright even without its EXIF.
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, source)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val (width, height) = fitWithin(info.size.width, info.size.height, size.maxPx)
            decoder.setTargetSize(width, height)
        }
        val target = File(cacheDir, "pictures/" + name.substringBeforeLast('.').replace('/', '_').ifBlank { "picture" } + ".jpg")
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, size.quality, it) }
        Uri.fromFile(target).toString()
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }
}
