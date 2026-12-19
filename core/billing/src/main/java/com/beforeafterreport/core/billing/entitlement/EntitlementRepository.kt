package com.beforeafterreport.core.billing.entitlement

import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.database.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

data class EntitlementSnapshot(
    val isPro: Boolean,
    val reportsUsed: Int,
    val remainingFreeReports: Int,
)

@Singleton
class EntitlementRepository @Inject constructor(
    private val billingService: BillingService,
    private val reportRepository: ReportRepository,
) {
    val isPro: Flow<Boolean> = billingService.isPro

    val snapshot: Flow<EntitlementSnapshot> = combine(
        billingService.isPro,
        reportRepository.observeReports(),
    ) { isPro, reports ->
        val used = reports.count { !it.isSample }
        EntitlementSnapshot(
            isPro = isPro,
            reportsUsed = used,
            remainingFreeReports = EntitlementRules.remainingFreeReports(isPro, used),
        )
    }

    fun canCreateReport(isPro: Boolean, reportsUsed: Int): Boolean =
        EntitlementRules.canCreateReport(isPro, reportsUsed)

    fun canAddPair(isPro: Boolean, pairCount: Int): Boolean =
        EntitlementRules.canAddPair(isPro, pairCount)

    suspend fun restore(): Boolean = billingService.restorePurchases()
}
