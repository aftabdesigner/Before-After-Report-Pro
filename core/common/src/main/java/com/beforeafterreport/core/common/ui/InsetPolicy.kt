package com.beforeafterreport.core.common.ui

/**
 * Status-bar and navigation-bar insets must be applied once per screen.
 * Nested scaffolds or a second statusBarsPadding() create the shifted-down title bar.
 */
object InsetPolicy {
    fun shouldApplyStatusBarInset(alreadyConsumedByParent: Boolean): Boolean = !alreadyConsumedByParent

    fun shouldApplyNavigationBarInset(alreadyConsumedByParent: Boolean): Boolean = !alreadyConsumedByParent
}
