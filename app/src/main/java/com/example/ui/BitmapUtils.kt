package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

object BitmapUtils {
    private const val MAX_DIMENSION_PX = 1024

    suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val rawW = boundsOpts.outWidth
                val rawH = boundsOpts.outHeight
                if (rawW <= 0 || rawH <= 0) return@withContext null

                var sampleSize = 1
                while (max(rawW / sampleSize, rawH / sampleSize) > MAX_DIMENSION_PX * 2) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null

                val longest = max(decoded.width, decoded.height)
                if (longest <= MAX_DIMENSION_PX) {
                    decoded
                } else {
                    val scale = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
                    val newW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                    val newH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, newW, newH, true)
                }
            } catch (_: Exception) {
                null
            }
        }
}
