package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Copies user-selected images from Android's zero-permission Photo Picker into
 * private app storage, downscaled to crisp feed dimensions for fast loading and
 * permanent on-device persistence without requiring storage permissions.
 */
object MediaStorageHelper {
    private const val MAX_DIMENSION_PX = 1080
    private const val JPEG_QUALITY = 84

    suspend fun persistPickedImage(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val mediaDir = File(appContext.filesDir, "vibe_media").apply { mkdirs() }
                val destFile = File(mediaDir, "vibe_${UUID.randomUUID()}.jpg")

                // Decode bounds first
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }

                var sampleSize = 1
                while (boundsOpts.outWidth / sampleSize > MAX_DIMENSION_PX * 2 ||
                    boundsOpts.outHeight / sampleSize > MAX_DIMENSION_PX * 2
                ) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = appContext.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Could not decode image"))

                val scaled = scaleDownIfNeeded(rawBitmap, MAX_DIMENSION_PX)
                FileOutputStream(destFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                }
                if (scaled !== rawBitmap) rawBitmap.recycle()
                rawBitmap.recycle()

                Result.success(Uri.fromFile(destFile).toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = maxOf(width, height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
