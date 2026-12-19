package com.beforeafterreport.app

import com.beforeafterreport.app.ui.splash.SplashViewModel
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SplashTimeoutTest {
    @Test
    fun splashTimeout_isFourSeconds() {
        assertThat(SplashViewModel.MAX_SPLASH_MS).isEqualTo(4_000L)
    }
}
