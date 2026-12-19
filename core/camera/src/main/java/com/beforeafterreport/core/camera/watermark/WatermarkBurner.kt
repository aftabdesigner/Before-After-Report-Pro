package com.beforeafterreport.core.camera.watermark

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.beforeafterreport.core.common.bitmap.BitmapDecodeHelper
import com.beforeafterreport.core.common.dispatchers.DefaultDispatcher
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.common.format.DateCoordinateFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class WatermarkBurner @Inject constructor(
    @IoDispatcher private val io: CoroutineDispatcher,
    @DefaultDispatcher private val default: CoroutineDispatcher,
) {
    suspend fun burnAndSave(
        sourcePath: String,
        destFile: File,
        epochMillis: Long,
        latitude: Double?,
        longitude: Double?,
        includeTimestamp: Boolean,
        includeGps: Boolean,
    ): String? = withContext(io) {
        val decoded = BitmapDecodeHelper.decodeForPdf(sourcePath) ?: return@withContext null
        try {
            val stamped = withContext(default) {
                burn(
                    source = decoded,
                    epochMillis = epochMillis,
                    latitude = latitude,
                    longitude = longitude,
                    includeTimestamp = includeTimestamp,
                    includeGps = includeGps,
                )
            }
            destFile.parentFile?.mkdirs()
            FileOutputStream(destFile).use { out ->
                stamped.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (stamped != decoded) BitmapDecodeHelper.recycleQuietly(stamped)
            destFile.absolutePath
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } finally {
            BitmapDecodeHelper.recycleQuietly(decoded)
        }
    }

    fun burn(
        source: Bitmap,
        epochMillis: Long,
        latitude: Double?,
        longitude: Double?,
        includeTimestamp: Boolean,
        includeGps: Boolean,
    ): Bitmap {
        val line = DateCoordinateFormatter.watermarkLine(
            epochMillis = epochMillis,
            latitude = latitude,
            longitude = longitude,
            includeTimestamp = includeTimestamp,
            includeGps = includeGps,
        )
        if (line.isBlank()) return source
        val mutable = source.copy(Bitmap.Config.ARGB_8888, true) ?: return source
        val canvas = Canvas(mutable)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (mutable.width.coerceAtMost(mutable.height) * 0.035f).coerceIn(22f, 48f)
            setShadowLayer(4f, 0f, 1f, Color.BLACK)
        }
        val padding = textPaint.textSize * 0.6f
        val textWidth = textPaint.measureText(line)
        val textHeight = textPaint.textSize
        val left = padding
        val bottom = mutable.height - padding
        val bg = Paint().apply { color = Color.argb(150, 0, 0, 0) }
        canvas.drawRoundRect(
            RectF(
                left - padding / 2,
                bottom - textHeight - padding / 2,
                left + textWidth + padding,
                bottom + padding / 2,
            ),
            8f,
            8f,
            bg,
        )
        canvas.drawText(line, left, bottom, textPaint)
        return mutable
    }
}
