package com.beforeafterreport.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * Single-background-thread analytics facade. Safe when google-services.json is
 * absent: Firebase is treated as unavailable and calls become no-ops.
 */
@Singleton
class FirebaseLogUtils @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "firebase-log").apply { isDaemon = true }
    }

    @Volatile
    private var firebaseReady: Boolean = false

    fun initialize() {
        executor.execute {
            firebaseReady = try {
                FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
        }
    }

    fun logEvent(name: String, params: Map<String, String> = emptyMap()) {
        executor.execute {
            if (!firebaseReady) return@execute
            try {
                val bundle = Bundle()
                params.forEach { (key, value) -> bundle.putString(key, value) }
                FirebaseAnalytics.getInstance(context).logEvent(name, bundle)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Analytics must never crash the job-site flow.
            }
        }
    }

    fun recordException(
        error: Throwable,
        screen: String,
        feature: String,
        billingCode: String? = null,
    ) {
        executor.execute {
            if (!firebaseReady) return@execute
            try {
                val crashlytics = FirebaseCrashlytics.getInstance()
                crashlytics.setCustomKey("screen", screen)
                crashlytics.setCustomKey("feature", feature)
                if (billingCode != null) {
                    crashlytics.setCustomKey("billing_code", billingCode)
                }
                crashlytics.recordException(error)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Crash reporting must never crash the app.
            }
        }
    }

    fun isFirebaseReady(): Boolean = firebaseReady
}
