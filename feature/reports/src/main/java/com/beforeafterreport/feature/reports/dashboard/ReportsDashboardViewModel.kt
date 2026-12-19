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
import com.beforeafterreport.core.common.media.ReportThumbnail
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.ReportRules
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class ReportsDashboardUiState(
    val query: String = "",
    val tradeFilter: String? = null,
    val statusFilter: String = "All",
    val reports: List<ReportEntity> = emptyList(),
    val trades: List<String> = emptyList(),
    val hero: ReportEntity? = null,
    val heroPairs: List<PhotoPairEntity> = emptyList(),
    val thumbnails: Map<Long, String> = emptyMap(),
    val businessName: String = "",
    val isPro: Boolean = false,
    val remainingFreeReports: Int = EntitlementRules.FREE_REPORT_LIMIT,
    val reportsUsed: Int = 0,
    val hideSamples: Boolean = false,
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
    private val preferences: AppPreferences,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val tradeFilter = MutableStateFlow<String?>(null)
    private val statusFilter = MutableStateFlow("All")
    private val heroPairs = MutableStateFlow<List<PhotoPairEntity>>(emptyList())
    private val thumbnails = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val eventsChannel = Channel<ReportsDashboardEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<ReportsDashboardUiState> = combine(
        repository.observeReports(),
        query,
        tradeFilter,
        statusFilter,
        combine(
            entitlementRepository.snapshot,
            preferences.hideSamples,
            repository.observeCompany(),
            heroPairs,
            thumbnails,
        ) { entitlement, hide, company, pairs, thumbs ->
            DashboardExtra(entitlement, hide, company?.companyName.orEmpty(), pairs, thumbs)
        },
    ) { reports, q, trade, status, extra ->
        val visible = reports.filter { report ->
            val hideSample = extra.hide && report.isSample
            !hideSample &&
                ReportRules.matchesSearch(report, emptyList(), q) &&
                ReportRules.matchesStatus(report, status) &&
                (trade == null || report.tradeName == trade)
        }
        val hero = visible.firstOrNull { !it.isSample } ?: visible.firstOrNull()
        ReportsDashboardUiState(
            query = q,
            tradeFilter = trade,
            statusFilter = status,
            reports = visible,
            trades = reports.map { it.tradeName }.distinct().sorted(),
            hero = hero,
            heroPairs = extra.pairs,
            thumbnails = extra.thumbs,
            businessName = extra.business,
            isPro = extra.entitlement.isPro,
            remainingFreeReports = extra.entitlement.remainingFreeReports,
            reportsUsed = extra.entitlement.reportsUsed,
            hideSamples = extra.hide,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsDashboardUiState())

    init {
        viewModelScope.launch(io) {
            repository.observeReports().collect { reports ->
                val hide = preferences.hideSamples.first()
                val visible = reports.filter { report -> !(hide && report.isSample) }
                val hero = visible.firstOrNull { !it.isSample } ?: visible.firstOrNull()
                heroPairs.value = hero?.let { repository.getPairs(it.id) }.orEmpty()
                val next = mutableMapOf<Long, String>()
                reports.forEach { report ->
                    val pair = repository.getPairs(report.id).firstOrNull()
                    val path = ReportThumbnail.resolve(pair?.beforePhotoPath, pair?.afterPhotoPath)
                    if (!path.isNullOrBlank()) next[report.id] = path
                }
                thumbnails.value = next
            }
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onTradeFilter(value: String?) {
        tradeFilter.value = value
    }

    fun onStatusFilter(value: String) {
        statusFilter.value = value
    }

    fun onReportClick(id: Long) {
        viewModelScope.launch { eventsChannel.send(ReportsDashboardEvent.OpenReport(id)) }
    }

    fun onNewReport() {
        val state = uiState.value
        viewModelScope.launch(io) {
            if (!EntitlementRules.canCreateReport(state.isPro, state.reportsUsed)) {
                eventsChannel.send(ReportsDashboardEvent.OpenPaywall(PaywallReason.LIMIT.name))
            } else {
                analytics.logEvent(AnalyticsEvents.REPORT_START)
                eventsChannel.send(ReportsDashboardEvent.OpenTemplates)
            }
        }
    }

    fun onDuplicate(id: Long) {
        viewModelScope.launch(io) {
            val newId = repository.duplicateReport(id) ?: return@launch
            eventsChannel.send(ReportsDashboardEvent.OpenReport(newId))
        }
    }

    fun onDelete(id: Long) {
        viewModelScope.launch(io) { repository.deleteReport(id) }
    }

    fun onSettings() {
        viewModelScope.launch { eventsChannel.send(ReportsDashboardEvent.OpenSettings) }
    }

    private data class DashboardExtra<A>(
        val entitlement: A,
        val hide: Boolean,
        val business: String,
        val pairs: List<PhotoPairEntity>,
        val thumbs: Map<Long, String>,
    )
}
