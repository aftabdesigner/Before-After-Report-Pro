package com.beforeafterreport.app

import android.app.Application
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.seed.SampleReportSeeder
import com.beforeafterreport.core.database.seed.TradeTemplateSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltAndroidApp
class App : Application() {

    @Inject lateinit var seeder: TradeTemplateSeeder
    @Inject lateinit var sampleSeeder: SampleReportSeeder
    @Inject lateinit var analytics: FirebaseLogUtils
    @Inject lateinit var billingService: BillingService
    @Inject @IoDispatcher lateinit var io: CoroutineDispatcher

    override fun onCreate() {
        super.onCreate()
        // Tier A: lightweight process start only. Heavy work is deferred.
        CoroutineScope(SupervisorJob() + io).launch {
            try {
                analytics.initialize()
                seeder.seedIfNeeded()
                sampleSeeder.seedIfNeeded()
                billingService.start()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "app", feature = "startup")
            }
        }
    }
}
