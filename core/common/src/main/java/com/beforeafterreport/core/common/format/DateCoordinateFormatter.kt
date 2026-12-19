package com.beforeafterreport.core.common.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object DateCoordinateFormatter {
    private val timestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

    private val reportDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    fun formatTimestamp(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(timestampFormatter)
    }

    fun formatReportDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(reportDateFormatter)
    }

    fun formatCoordinates(latitude: Double, longitude: Double): String {
        val latHemisphere = if (latitude >= 0) "N" else "S"
        val lngHemisphere = if (longitude >= 0) "E" else "W"
        return String.format(
            Locale.US,
            "%.5f°%s, %.5f°%s",
            abs(latitude),
            latHemisphere,
            abs(longitude),
            lngHemisphere,
        )
    }

    fun watermarkLine(
        epochMillis: Long,
        latitude: Double?,
        longitude: Double?,
        includeTimestamp: Boolean,
        includeGps: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val parts = mutableListOf<String>()
        if (includeTimestamp) parts += formatTimestamp(epochMillis, zoneId)
        if (includeGps && latitude != null && longitude != null) {
            parts += formatCoordinates(latitude, longitude)
        }
        return parts.joinToString("  ·  ")
    }
}
