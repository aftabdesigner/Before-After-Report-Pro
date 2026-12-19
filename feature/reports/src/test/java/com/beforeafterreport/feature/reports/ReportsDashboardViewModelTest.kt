package com.beforeafterreport.feature.reports

import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.entitlement.EntitlementRepository
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.billing.entitlement.EntitlementSnapshot
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardEvent
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsDashboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val reports = MutableStateFlow(
        listOf(
            ReportEntity(
                id = 1,
                title = "Driveway wash",
                clientName = "Ada",
                clientAddress = "12 Oak",
                notes = "",
                tradeTemplateId = 1,
                tradeName = "Pressure Washing",
                status = "DRAFT",
                createdAt = 0,
                updatedAt = 0,
                technicianName = "",
                clientSignaturePath = null,
                technicianSignaturePath = null,
            ),
            ReportEntity(
                id = 2,
                title = "Sedan detail",
                clientName = "Lin",
                clientAddress = "9 Pine",
                notes = "",
                tradeTemplateId = 2,
                tradeName = "Auto Detailing",
                status = "COMPLETE",
                createdAt = 0,
                updatedAt = 0,
                technicianName = "",
                clientSignaturePath = null,
                technicianSignaturePath = null,
            ),
        ),
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun searchAndTradeFilter_narrowDashboardResults() = runTest(dispatcher) {
        val viewModel = createViewModel(isPro = false, used = 2)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        viewModel.onQueryChange("drive")
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.reports.map { it.id }).containsExactly(1L)

        viewModel.onQueryChange("")
        viewModel.onTradeFilter("Auto Detailing")
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.reports.map { it.id }).containsExactly(2L)
        assertThat(viewModel.uiState.value.remainingFreeReports).isEqualTo(3)
    }

    @Test
    fun newReport_opensTemplatesWhenFreeQuotaRemains() = runTest(dispatcher) {
        val viewModel = createViewModel(isPro = false, used = 2)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        viewModel.onNewReport()
        advanceUntilIdle()
        assertThat(viewModel.events.first()).isEqualTo(ReportsDashboardEvent.OpenTemplates)
    }

    @Test
    fun newReport_opensPaywallWhenFreeQuotaIsExhausted() = runTest(dispatcher) {
        val viewModel = createViewModel(isPro = false, used = EntitlementRules.FREE_REPORT_LIMIT)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        viewModel.onNewReport()
        advanceUntilIdle()
        val event = viewModel.events.first()
        assertThat(event).isInstanceOf(ReportsDashboardEvent.OpenPaywall::class.java)
    }

    private fun createViewModel(isPro: Boolean, used: Int): ReportsDashboardViewModel {
        val repository = mockk<ReportRepository>(relaxed = true)
        every { repository.observeReports() } returns reports
        val entitlement = mockk<EntitlementRepository>()
        every { entitlement.snapshot } returns MutableStateFlow(
            EntitlementSnapshot(
                isPro = isPro,
                reportsUsed = used,
                remainingFreeReports = EntitlementRules.remainingFreeReports(isPro, used),
            ),
        )
        val analytics = mockk<FirebaseLogUtils>(relaxed = true)
        val preferences = mockk<com.beforeafterreport.core.database.datastore.AppPreferences>(relaxed = true)
        every { preferences.hideSamples } returns MutableStateFlow(false)
        every { repository.observeCompany() } returns MutableStateFlow(null)
        coEvery { repository.getPairs(any()) } returns emptyList()
        coEvery { analytics.logEvent(any(), any()) } returns Unit
        return ReportsDashboardViewModel(
            repository = repository,
            entitlementRepository = entitlement,
            preferences = preferences,
            analytics = analytics,
            io = dispatcher,
        )
    }
}
