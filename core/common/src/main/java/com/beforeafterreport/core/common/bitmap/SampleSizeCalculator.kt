package com.beforeafterreport.core.common.bitmap

/**
 * Pure math for [android.graphics.BitmapFactory.Options.inSampleSize].
 * Keeps decoded bitmaps at or under [maxEdgePx] on the longest side.
 */
object SampleSizeCalculator {
    const val PREVIEW_MAX_EDGE_PX: Int = 1080
    const val PDF_MAX_EDGE_PX: Int = 2048

    fun calculateInSampleSize(width: Int, height: Int, maxEdgePx: Int): Int {
        if (width <= 0 || height <= 0 || maxEdgePx <= 0) return 1
        var sample = 1
        var longest = maxOf(width, height)
        while (longest / (sample * 2) >= maxEdgePx) {
            sample *= 2
        }
        if (longest / sample > maxEdgePx) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    fun scaledSize(width: Int, height: Int, maxEdgePx: Int): Pair<Int, Int> {
        if (width <= 0 || height <= 0) return 0 to 0
        val longest = maxOf(width, height)
        if (longest <= maxEdgePx) return width to height
        val scale = maxEdgePx.toFloat() / longest.toFloat()
        val w = (width * scale).toInt().coerceAtLeast(1)
        val h = (height * scale).toInt().coerceAtLeast(1)
        return w to h
    }
}
