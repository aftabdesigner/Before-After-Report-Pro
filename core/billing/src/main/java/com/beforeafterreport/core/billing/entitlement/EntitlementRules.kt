package com.beforeafterreport.core.billing.entitlement

object EntitlementRules {
    const val FREE_REPORT_LIMIT: Int = 5
    const val MAX_PAIR_LIMIT: Int = 12
    const val FREE_PAIR_LIMIT: Int = 12
    const val YEARLY_SKU = "beforeafter_pro_yearly"
    const val MONTHLY_SKU = "beforeafter_pro_monthly"
    const val LIFETIME_SKU = "beforeafter_pro_lifetime"
    const val YEARLY_ANCHOR_PRICE = "$59.99/yr"

    val ALL_SKUS: Set<String> = setOf(YEARLY_SKU, MONTHLY_SKU, LIFETIME_SKU)

    fun canCreateReport(isPro: Boolean, reportsUsed: Int): Boolean {
        return isPro || reportsUsed < FREE_REPORT_LIMIT
    }

    fun remainingFreeReports(isPro: Boolean, reportsUsed: Int): Int {
        if (isPro) return Int.MAX_VALUE
        return (FREE_REPORT_LIMIT - reportsUsed).coerceAtLeast(0)
    }

    fun canAddPair(isPro: Boolean, currentPairCount: Int): Boolean {
        return currentPairCount < MAX_PAIR_LIMIT
    }

    fun canUseTemplate(isPro: Boolean, templateName: String, isCustom: Boolean, isFree: Boolean): Boolean {
        if (isCustom) return isPro
        return true
    }

    fun canCreateCustomTemplate(isPro: Boolean): Boolean = isPro

    fun canUseCompanyLogo(isPro: Boolean): Boolean = isPro

    fun showPdfFooter(isPro: Boolean): Boolean = !isPro

    fun requiresPaywallForExport(isPro: Boolean, pairCount: Int, wantsCleanBranding: Boolean): Boolean {
        if (isPro) return false
        return wantsCleanBranding
    }
}

enum class PaywallReason {
    LIMIT,
    TEMPLATE,
    BRAND,
    PLAN,
    FREE_REPORT_LIMIT,
    MULTI_PAIR,
    TRADE_TEMPLATES,
    CUSTOM_TEMPLATE,
    COMPANY_LOGO,
    REMOVE_FOOTER,
}
