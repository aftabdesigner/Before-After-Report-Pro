package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.media.BundledPhotos
import com.beforeafterreport.core.common.media.ReportThumbnail
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReportThumbnailTest {
    @Test
    fun resolve_prefersAfterPhotoThenBefore() {
        assertThat(ReportThumbnail.resolve("/tmp/before.webp", "/tmp/after.webp")).isEqualTo("/tmp/after.webp")
        assertThat(ReportThumbnail.resolve("/tmp/before.webp", null)).isEqualTo("/tmp/before.webp")
        assertThat(ReportThumbnail.resolve("  ", "")).isNull()
        assertThat(ReportThumbnail.resolve(null, null)).isNull()
    }

    @Test
    fun bundledCovers_mapNineFieldKits() {
        assertThat(BundledPhotos.coverForTrade("Pressure washing")).isEqualTo(BundledPhotos.drivewayAfter)
        assertThat(BundledPhotos.coverForTrade("Auto detailing")).isEqualTo(BundledPhotos.detailingAfter)
        assertThat(BundledPhotos.coverForTrade("Landscaping")).isEqualTo(BundledPhotos.gardenAfter)
        assertThat(BundledPhotos.coverForTrade("Cleaning")).isEqualTo(BundledPhotos.cleaning)
        assertThat(BundledPhotos.coverForTrade("HVAC service")).isEqualTo(BundledPhotos.hvac)
        assertThat(BundledPhotos.coverForTrade("Roofing")).isEqualTo(BundledPhotos.roofing)
        assertThat(BundledPhotos.coverForTrade("Remodeling")).isEqualTo(BundledPhotos.remodeling)
        assertThat(BundledPhotos.coverForTrade("Pest control")).isEqualTo(BundledPhotos.pestControl)
        assertThat(BundledPhotos.coverForTrade("Handyman")).isEqualTo(BundledPhotos.handyman)
    }
}
