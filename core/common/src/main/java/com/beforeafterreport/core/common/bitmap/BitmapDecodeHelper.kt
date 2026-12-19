package com.beforeafterreport.core.common.bitmap

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileInputStream
import kotlin.coroutines.cancellation.CancellationException

/**
 * OOM-safe bitmap decoding: bounds-only pass, power-of-two [inSampleSize],
 * EXIF rotation, and a recycle helper that never throws.
 */
object BitmapDecodeHelper {

    fun decodePreview(path: String): Bitmap? =
        decodeSampled(path, SampleSizeCalculator.PREVIEW_MAX_EDGE_PX)

    fun decodeForPdf(path: String): Bitmap? =
        decodeSampled(path, SampleSizeCalculator.PDF_MAX_EDGE_PX)

    fun decodeSampled(path: String, maxEdgePx: Int): Bitmap? {
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            FileInputStream(file).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val decode = BitmapFactory.Options().apply {
                inJustDecodeBounds = false
                inSampleSize = SampleSizeCalculator.calculateInSampleSize(
                    bounds.outWidth,
                    bounds.outHeight,
                    maxEdgePx,
                )
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = FileInputStream(file).use {
                BitmapFactory.decodeStream(it, null, decode)
            } ?: return null

            val rotated = applyExifRotation(file, decoded)
            scaleDownIfNeeded(rotated, maxEdgePx)
        } catch (e: CancellationException) {
            throw e
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }

    fun applyExifRotation(file: File, bitmap: Bitmap): Bitmap {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        return try {
            val matrix = Matrix().apply { postRotate(degrees) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) recycleQuietly(bitmap)
            rotated
        } catch (_: OutOfMemoryError) {
            bitmap
        } catch (_: Exception) {
            bitmap
        }
    }

    fun scaleDownIfNeeded(bitmap: Bitmap, maxEdgePx: Int): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= maxEdgePx) return bitmap
        val (w, h) = SampleSizeCalculator.scaledSize(bitmap.width, bitmap.height, maxEdgePx)
        return try {
            val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
            if (scaled != bitmap) recycleQuietly(bitmap)
            scaled
        } catch (_: OutOfMemoryError) {
            bitmap
        }
    }

    fun recycleQuietly(bitmap: Bitmap?) {
        if (bitmap != null && !bitmap.isRecycled) {
            try {
                bitmap.recycle()
            } catch (_: Exception) {
                // Recycle is best-effort; never crash the report flow.
            }
        }
    }
}
