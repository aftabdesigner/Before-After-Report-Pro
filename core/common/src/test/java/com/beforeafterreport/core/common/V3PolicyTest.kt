package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.locale.LanguageCatalog
import com.beforeafterreport.core.common.motion.BrandTokens
import com.beforeafterreport.core.common.motion.HeaderLayout
import com.beforeafterreport.core.common.motion.MotionPolicy
import com.beforeafterreport.core.common.motion.ShareStatusRules
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class V3PolicyTest {
    @Test
    fun reducedMotion_whenAnimatorScaleIsZero() {
        assertThat(MotionPolicy.reducedMotion(0f)).isTrue()
        assertThat(MotionPolicy.reducedMotion(1f)).isFalse()
    }

    @Test
    fun narrowHeader_wrapsAt345dp() {
        assertThat(HeaderLayout.wrapTitle(320f)).isTrue()
        assertThat(HeaderLayout.wrapTitle(345f)).isTrue()
        assertThat(HeaderLayout.wrapTitle(390f)).isFalse()
        assertThat(HeaderLayout.TITLE_MAX_WIDTH_DP).isEqualTo(86f)
        assertThat(HeaderLayout.ICON_DP).isEqualTo(33f)
    }

    @Test
    fun rtlHelper_flagsUrduAndArabic() {
        assertThat(LanguageCatalog.isRtl("ur")).isTrue()
        assertThat(LanguageCatalog.isRtl("ar")).isTrue()
        assertThat(LanguageCatalog.isRtl("en")).isFalse()
        assertThat(LanguageCatalog.all).hasSize(184)
    }

    @Test
    fun brandTokens_matchOfficialPalette() {
        assertThat(BrandTokens.LIGHT_CANVAS).isEqualTo(0xFFF3F6F2)
        assertThat(BrandTokens.INK).isEqualTo(0xFF102E2C)
        assertThat(BrandTokens.PRIMARY).isEqualTo(0xFF0B3431)
        assertThat(BrandTokens.LIME).isEqualTo(0xFFB9F468)
        assertThat(BrandTokens.REPORTS_H1_SP).isEqualTo(34f)
        assertThat(BrandTokens.HERO_RADIUS_DP).isEqualTo(21f)
    }

    @Test
    fun cancelShare_doesNotMarkSent() {
        assertThat(ShareStatusRules.statusAfterShareSheet("SIGNED", confirmedSent = false)).isEqualTo("SIGNED")
        assertThat(ShareStatusRules.statusAfterShareSheet("DRAFT", confirmedSent = false)).isEqualTo("DRAFT")
        assertThat(ShareStatusRules.statusAfterShareSheet("SIGNED", confirmedSent = true)).isEqualTo("SENT")
    }
}
