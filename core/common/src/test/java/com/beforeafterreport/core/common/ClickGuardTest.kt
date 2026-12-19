package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.ui.ClickGuard
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ClickGuardTest {
    @Test
    fun firstClick_isAccepted() {
        var now = 1_000L
        val guard = ClickGuard(intervalMs = 600L, clock = { now })
        assertThat(guard.tryAcquire()).isTrue()
    }

    @Test
    fun rapidSecondClick_isRejected() {
        var now = 1_000L
        val guard = ClickGuard(intervalMs = 600L, clock = { now })
        assertThat(guard.tryAcquire()).isTrue()
        now = 1_200L
        assertThat(guard.tryAcquire()).isFalse()
    }

    @Test
    fun clickAfterInterval_isAccepted() {
        var now = 1_000L
        val guard = ClickGuard(intervalMs = 600L, clock = { now })
        assertThat(guard.tryAcquire()).isTrue()
        now = 1_700L
        assertThat(guard.tryAcquire()).isTrue()
    }
}
