package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.ui.InsetPolicy
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class InsetPolicyTest {
    @Test
    fun statusBarInset_appliedOnce() {
        assertThat(InsetPolicy.shouldApplyStatusBarInset(alreadyConsumedByParent = false)).isTrue()
        assertThat(InsetPolicy.shouldApplyStatusBarInset(alreadyConsumedByParent = true)).isFalse()
    }

    @Test
    fun navigationBarInset_appliedOnce() {
        assertThat(InsetPolicy.shouldApplyNavigationBarInset(alreadyConsumedByParent = false)).isTrue()
        assertThat(InsetPolicy.shouldApplyNavigationBarInset(alreadyConsumedByParent = true)).isFalse()
    }
}
