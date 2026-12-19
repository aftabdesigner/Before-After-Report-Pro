package com.beforeafterreport.core.common.ui

/**
 * Debounces rapid repeated taps so a single user action cannot fire twice
 * (double PDF export, double purchase, double capture).
 */
class ClickGuard(
    private val intervalMs: Long = DEFAULT_INTERVAL_MS,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    @Volatile
    private var lastClickAt: Long = 0L

    fun tryAcquire(): Boolean {
        val now = clock()
        synchronized(this) {
            if (now - lastClickAt < intervalMs) return false
            lastClickAt = now
            return true
        }
    }

    fun reset() {
        synchronized(this) { lastClickAt = 0L }
    }

    companion object {
        const val DEFAULT_INTERVAL_MS: Long = 600L
    }
}
