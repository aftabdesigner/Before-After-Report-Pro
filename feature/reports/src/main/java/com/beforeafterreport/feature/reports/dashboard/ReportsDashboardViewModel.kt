package com.beforeafterreport.feature.reports.dashboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.entitlement.EntitlementRepository
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.billing.entitlement.PaywallReason
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.entity.ReportEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class ReportsDashboardUiState(
    val query: String = "",
    val tradeFilter: String? = null,
    val reports: List<ReportEntity> = emptyList(),
    val trades: List<String> = emptyList(),
    val isPro: Boolean = false,
    val remainingFreeReports: Int = EntitlementRules.FREE_REPORT_LIMIT,
    val reportsUsed: Int = 0,
    val isLoading: Boolean = true,
)

sealed interface ReportsDashboardEvent {
    data class OpenReport(val reportId: Long) : ReportsDashboardEvent
    data object OpenTemplates : ReportsDashboardEvent
    data class OpenPaywall(val reason: String) : ReportsDashboardEvent
    data object OpenSettings : ReportsDashboardEvent
}

@HiltViewModel
class ReportsDashboardViewModel @Inject constructor(
    private val repository: ReportRepository,
    entitlementRepository: EntitlementRepository,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val tradeFilter = MutableStateFlow<String?>(null)
    private val eventsChannel = Channel<ReportsDashboardEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<ReportsDashboardUiState> = combine(
        repository.observeReports(),
        query,
        tradeFilter,
        entitlementRepository.snapshot,
    ) { reports, q, trade, entitlement ->
        val filtered = reports.filter { report ->
            val matchesQuery = q.isBlank() ||
                report.title.contains(q, true) ||
                report.clientName.contains(q, true) ||
                report.clientAddress.contains(q, true) ||
                report.tradeName.contains(q, true)
            val matchesTrade = trade == null || report.tradeName == trade
            matchesQuery && matchesTrade
        }
        ReportsDashboardUiState(
            query = q,
            tradeFilter = trade,
            reports = filtered,
            trades = reports.map { it.tradeName }.distinct().sorted(),
            isPro = entitlement.isPro,
            remainingFreeReports = entitlement.remainingFreeReports,
            reportsUsed = entitlement.reportsUsed,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsDashboardUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onTradeFilter(value: String?) {
        tradeFilter.value = value
    }

    fun onReportClick(id: Long) {
        viewModelScope.launch { eventsChannel.send(ReportsDashboardEvent.OpenReport(id)) }
    }

    fun onNewReport() {
        val state = uiState.value
        viewModelScope.launch(io) {
            if (!EntitlementRules.canCreateReport(state.isPro, state.reportsUsed)) {
                eventsChannel.send(ReportsDashboardEvent.OpenPaywall(PaywallReason.FREE_REPORT_LIMIT.name))
            } else {
                analytics.logEvent(AnalyticsEvents.REPORT_START)
                eventsChannel.send(ReportsDashboardEvent.OpenTemplates)
            }
        }
    }

    fun onSettings() {
        viewModelScope.launch { eventsChannel.send(ReportsDashboardEvent.OpenSettings) }
    }
}
