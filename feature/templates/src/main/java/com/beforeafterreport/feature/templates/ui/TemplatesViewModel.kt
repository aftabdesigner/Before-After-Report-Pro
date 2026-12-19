package com.beforeafterreport.feature.templates.ui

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
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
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
data class TemplatesUiState(
    val templates: List<TradeTemplateEntity> = emptyList(),
    val isPro: Boolean = false,
    val customName: String = "",
    val customDescription: String = "",
)

sealed interface TemplatesEvent {
    data class ReportCreated(val reportId: Long) : TemplatesEvent
    data class Paywall(val reason: String) : TemplatesEvent
}

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val repository: ReportRepository,
    entitlementRepository: EntitlementRepository,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val customName = MutableStateFlow("")
    private val customDescription = MutableStateFlow("")
    private val eventsChannel = Channel<TemplatesEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<TemplatesUiState> = combine(
        repository.observeTemplates(),
        entitlementRepository.isPro,
        customName,
        customDescription,
    ) { templates, isPro, name, description ->
        TemplatesUiState(templates, isPro, name, description)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TemplatesUiState())

    fun onCustomName(value: String) {
        customName.value = value
    }

    fun onCustomDescription(value: String) {
        customDescription.value = value
    }

    fun onSelect(template: TradeTemplateEntity) {
        val isPro = uiState.value.isPro
        viewModelScope.launch(io) {
            if (!EntitlementRules.canUseTemplate(isPro, template.name, template.isCustom, template.isFree)) {
                eventsChannel.send(TemplatesEvent.Paywall(PaywallReason.TRADE_TEMPLATES.name))
                return@launch
            }
            analytics.logEvent(AnalyticsEvents.REPORT_START, mapOf("trade" to template.name))
            val id = repository.createReport(
                title = "${template.name} report",
                tradeTemplateId = template.id,
                tradeName = template.name,
            )
            eventsChannel.send(TemplatesEvent.ReportCreated(id))
        }
    }

    fun onCreateCustom() {
        val state = uiState.value
        viewModelScope.launch(io) {
            if (!EntitlementRules.canCreateCustomTemplate(state.isPro)) {
                eventsChannel.send(TemplatesEvent.Paywall(PaywallReason.CUSTOM_TEMPLATE.name))
                return@launch
            }
            if (state.customName.isBlank()) return@launch
            repository.addCustomTemplate(state.customName.trim(), state.customDescription.trim())
            customName.value = ""
            customDescription.value = ""
        }
    }

    fun onDeleteCustom(id: Long) {
        viewModelScope.launch(io) { repository.deleteCustomTemplate(id) }
    }
}
