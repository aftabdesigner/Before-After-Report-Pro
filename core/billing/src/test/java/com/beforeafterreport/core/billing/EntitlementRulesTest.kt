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
    fun sixthReport_isBlockedOnFree() {
        assertThat(EntitlementRules.canCreateReport(false, 5)).isFalse()
        assertThat(EntitlementRules.remainingFreeReports(false, 5)).isEqualTo(0)
    }

    @Test
    fun pairs_allowUpToTwelve() {
        assertThat(EntitlementRules.canAddPair(false, 11)).isTrue()
        assertThat(EntitlementRules.canAddPair(false, 12)).isFalse()
        assertThat(EntitlementRules.canAddPair(true, 11)).isTrue()
    }

    @Test
    fun customTemplates_requirePro() {
        assertThat(EntitlementRules.canUseTemplate(false, "Handyman", false, true)).isTrue()
        assertThat(EntitlementRules.canUseTemplate(false, "Custom kit", true, false)).isFalse()
        assertThat(EntitlementRules.canCreateCustomTemplate(false)).isFalse()
        assertThat(EntitlementRules.canCreateCustomTemplate(true)).isTrue()
    }

    @Test
    fun pdfFooter_shownOnlyForFreeTier() {
        assertThat(EntitlementRules.showPdfFooter(false)).isTrue()
        assertThat(EntitlementRules.showPdfFooter(true)).isFalse()
        assertThat(EntitlementRules.canUseCompanyLogo(false)).isFalse()
    }

    @Test
    fun skus_matchPlayConsoleIds() {
        assertThat(EntitlementRules.YEARLY_SKU).isEqualTo("beforeafter_pro_yearly")
        assertThat(EntitlementRules.YEARLY_ANCHOR_PRICE).isEqualTo("$59.99/yr")
    }
}
