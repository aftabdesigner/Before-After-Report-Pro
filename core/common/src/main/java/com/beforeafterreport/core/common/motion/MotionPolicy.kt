package com.beforeafterreport.core.common.motion

object MotionPolicy {
    fun reducedMotion(animatorDurationScale: Float): Boolean = animatorDurationScale == 0f
}

object HeaderLayout {
    const val NARROW_MAX_DP = 345f
    const val TITLE_MAX_WIDTH_DP = 86f
    const val TITLE_SP = 16f
    const val TITLE_LINE_HEIGHT_EM = 1.04f
    const val ICON_DP = 33f
    const val MIN_CONTROL_DP = 48f

    fun wrapTitle(widthDp: Float): Boolean = widthDp <= NARROW_MAX_DP
}

object BrandTokens {
    const val LIGHT_CANVAS = 0xFFF3F6F2
    const val INK = 0xFF102E2C
    const val PRIMARY = 0xFF0B3431
    const val LIME = 0xFFB9F468
    const val REPORTS_H1_SP = 34f
    const val REPORTS_SIDE_MARGIN_DP = 18f
    const val HERO_RADIUS_DP = 21f
}

object ShareStatusRules {
    fun statusAfterShareSheet(currentStatus: String, confirmedSent: Boolean): String {
        return if (confirmedSent) "SENT" else currentStatus
    }
}
