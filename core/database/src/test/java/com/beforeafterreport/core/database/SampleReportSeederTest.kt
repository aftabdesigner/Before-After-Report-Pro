package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.seed.SampleReportSeeder
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SampleReportSeederTest {
    @Test
    fun sampleTitles_mapToOfficialV3PhotoAssets() {
        assertThat(SampleReportSeeder.assetsFor("Driveway restoration"))
            .isEqualTo("photo_driveway_before.webp" to "photo_driveway_after.webp")
        assertThat(SampleReportSeeder.assetsFor("Exterior detailing"))
            .isEqualTo("photo_detailing_before.webp" to "photo_detailing_after.webp")
        assertThat(SampleReportSeeder.assetsFor("Garden maintenance"))
            .isEqualTo("photo_garden_before.webp" to "photo_garden_after.webp")
    }
}
