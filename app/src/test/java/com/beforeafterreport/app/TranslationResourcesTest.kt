package com.beforeafterreport.app

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class TranslationResourcesTest {
    @Test
    fun translatedLocales_includeCoreLabelsAndOnboardingSlides() {
        val root = File("src/main/res").takeIf { it.exists() }
            ?: File("../core/designsystem/src/main/res")
        val designSystem = File("/agent/repos/Before-After-Report-Pro/core/designsystem/src/main/res")
        val locales = listOf(
            "values", "values-ur", "values-ar", "values-es", "values-he", "values-iw",
            "values-id", "values-in", "values-nb", "values-no", "values-de",
        )
        locales.forEach { folder ->
            val file = File(designSystem, "$folder/strings.xml")
            assertThat(file.exists()).isTrue()
            val xml = file.readText()
            assertThat(xml).contains("name=\"nav_reports\"")
            assertThat(xml).contains("name=\"onboarding_slide_1_title\"")
            assertThat(xml).contains("name=\"onboarding_slide_3_body\"")
            assertThat(xml).contains("name=\"sample_job\"")
        }
        val urdu = File(designSystem, "values-ur/strings.xml").readText()
        assertThat(urdu).contains("رپورٹس")
        val arabic = File(designSystem, "values-ar/strings.xml").readText()
        assertThat(arabic).contains("التقارير")
        assertThat(root.exists() || designSystem.exists()).isTrue()
    }

    @Test
    fun insetPolicy_andSplashCopy_remainStable() {
        val splash = File("/agent/repos/Before-After-Report-Pro/app/src/main/java/com/beforeafterreport/app/ui/splash/BrandMotionSplash.kt").readText()
        val strings = File("/agent/repos/Before-After-Report-Pro/core/designsystem/src/main/res/values/strings.xml").readText()
        assertThat(strings).contains("CAPTURE / SIGN / SHARE")
        assertThat(splash).contains("splash_subtitle")
        assertThat(splash).contains("applySystemInsets")
        assertThat(splash).contains("0xFF082B29")
        val inset = File("/agent/repos/Before-After-Report-Pro/core/common/src/main/java/com/beforeafterreport/core/common/ui/InsetPolicy.kt").readText()
        assertThat(inset).contains("shouldApplyStatusBarInset")
    }
}
