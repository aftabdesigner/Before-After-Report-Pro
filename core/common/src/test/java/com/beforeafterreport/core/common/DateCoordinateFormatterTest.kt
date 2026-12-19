package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.format.DateCoordinateFormatter
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.ZoneOffset

class DateCoordinateFormatterTest {
    @Test
    fun formatTimestamp_usesUtcPattern() {
        val formatted = DateCoordinateFormatter.formatTimestamp(0L, ZoneOffset.UTC)
        assertThat(formatted).isEqualTo("1970-01-01 00:00")
    }

    @Test
    fun formatCoordinates_northernEastern() {
        val text = DateCoordinateFormatter.formatCoordinates(37.7749, -122.4194)
        assertThat(text).isEqualTo("37.77490°N, 122.41940°W")
    }

    @Test
    fun formatCoordinates_southernEastern() {
        val text = DateCoordinateFormatter.formatCoordinates(-33.8688, 151.2093)
        assertThat(text).isEqualTo("33.86880°S, 151.20930°E")
    }

    @Test
    fun watermarkLine_omitsGpsWhenDisabled() {
        val line = DateCoordinateFormatter.watermarkLine(
            epochMillis = 0L,
            latitude = 10.0,
            longitude = 20.0,
            includeTimestamp = true,
            includeGps = false,
            zoneId = ZoneOffset.UTC,
        )
        assertThat(line).isEqualTo("1970-01-01 00:00")
        assertThat(line).doesNotContain("°")
    }

    @Test
    fun watermarkLine_includesGpsWhenEnabled() {
        val line = DateCoordinateFormatter.watermarkLine(
            epochMillis = 0L,
            latitude = 10.0,
            longitude = 20.0,
            includeTimestamp = true,
            includeGps = true,
            zoneId = ZoneOffset.UTC,
        )
        assertThat(line).contains("1970-01-01 00:00")
        assertThat(line).contains("10.00000°N")
        assertThat(line).contains("20.00000°E")
    }
}
