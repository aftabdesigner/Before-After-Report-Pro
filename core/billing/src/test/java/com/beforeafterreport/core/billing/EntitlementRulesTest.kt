package com.beforeafterreport.core.billing

import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class EntitlementRulesTest {
    @Test
    fun freeUser_canCreateUntilFiveReports() {
        assertThat(EntitlementRules.canCreateReport(isPro = false, reportsUsed = 0)).isTrue()
        assertThat(EntitlementRules.canCreateReport(isPro = false, reportsUsed = 4)).isTrue()
        assertThat(EntitlementRules.canCreateReport(isPro = false, reportsUsed = 5)).isFalse()
    }

    @Test
    fun proUser_canAlwaysCreateReports() {
        assertThat(EntitlementRules.canCreateReport(isPro = true, reportsUsed = 99)).isTrue()
    }

    @Test
    fun remainingFreeReports_countsDownFromFive() {
        assertThat(EntitlementRules.remainingFreeReports(false, 0)).isEqualTo(5)
        assertThat(EntitlementRules.remainingFreeReports(false, 3)).isEqualTo(2)
        assertThat(EntitlementRules.remainingFreeReports(false, 8)).isEqualTo(0)
    }

    @Test
    fun freeUser_limitedToTwoPairs() {
        assertThat(EntitlementRules.canAddPair(false, 1)).isTrue()
        assertThat(EntitlementRules.canAddPair(false, 2)).isFalse()
        assertThat(EntitlementRules.canAddPair(true, 8)).isTrue()
    }

    @Test
    fun freeTemplates_areGeneralPlusTwoStarters() {
        assertThat(EntitlementRules.canUseTemplate(false, "General / Handyman", false, true)).isTrue()
        assertThat(EntitlementRules.canUseTemplate(false, "Pressure Washing", false, true)).isTrue()
        assertThat(EntitlementRules.canUseTemplate(false, "Auto Detailing", false, true)).isTrue()
        assertThat(EntitlementRules.canUseTemplate(false, "Roofing & Gutter", false, false)).isFalse()
        assertThat(EntitlementRules.canUseTemplate(false, "Custom Wash", true, false)).isFalse()
        assertThat(EntitlementRules.canUseTemplate(true, "Roofing & Gutter", false, false)).isTrue()
    }

    @Test
    fun pdfFooter_shownOnlyForFreeTier() {
        assertThat(EntitlementRules.showPdfFooter(false)).isTrue()
        assertThat(EntitlementRules.showPdfFooter(true)).isFalse()
        assertThat(EntitlementRules.canUseCompanyLogo(false)).isFalse()
        assertThat(EntitlementRules.canUseCompanyLogo(true)).isTrue()
    }

    @Test
    fun skus_matchPlayConsoleIds() {
        assertThat(EntitlementRules.YEARLY_SKU).isEqualTo("beforeafter_pro_yearly")
        assertThat(EntitlementRules.MONTHLY_SKU).isEqualTo("beforeafter_pro_monthly")
        assertThat(EntitlementRules.LIFETIME_SKU).isEqualTo("beforeafter_pro_lifetime")
        assertThat(EntitlementRules.YEARLY_ANCHOR_PRICE).isEqualTo("$59.99/yr")
    }
}
