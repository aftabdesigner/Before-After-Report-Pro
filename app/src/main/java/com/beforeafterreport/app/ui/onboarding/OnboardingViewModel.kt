package com.beforeafterreport.app.ui.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.common.locale.AppLanguage
import com.beforeafterreport.core.common.locale.LanguageCatalog
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.seed.TradeTemplateSeeder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class OnboardingUiState(
    val step: Int = 0,
    val query: String = "",
    val languages: List<AppLanguage> = LanguageCatalog.all,
    val selectedLanguage: String = "en",
    val selectedTrade: String = "Handyman",
    val companyName: String = "",
    val trades: List<String> = listOf(
        "Pressure washing",
        "Auto detailing",
        "Landscaping",
        "Cleaning",
        "HVAC service",
        "Roofing",
        "Remodeling",
        "Pest control",
        "Handyman",
        "Other",
    ),
)

sealed interface OnboardingEvent {
    data object FinishedToReports : OnboardingEvent
    data class FinishedToEditor(val reportId: Long) : OnboardingEvent
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferences: AppPreferences,
    private val repository: ReportRepository,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    fun onQuery(value: String) {
        _uiState.update { it.copy(query = value, languages = LanguageCatalog.search(value)) }
    }

    fun onLanguage(tag: String) {
        _uiState.update { it.copy(selectedLanguage = tag) }
        viewModelScope.launch(io) { preferences.setLanguageTag(tag) }
    }

    fun onTrade(trade: String) {
        _uiState.update { it.copy(selectedTrade = trade) }
    }

    fun onCompanyName(value: String) {
        _uiState.update { it.copy(companyName = value) }
    }

    fun next() {
        _uiState.update { it.copy(step = (it.step + 1).coerceAtMost(4)) }
    }

    fun previous() {
        _uiState.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    fun skipToReports() {
        viewModelScope.launch(io) {
            persistSetup()
            preferences.setOnboardingComplete(true)
            eventsChannel.send(OnboardingEvent.FinishedToReports)
        }
    }

    fun startFirstReport() {
        viewModelScope.launch(io) {
            persistSetup()
            preferences.setOnboardingComplete(true)
            val trade = _uiState.value.selectedTrade
            val kit = TradeTemplateSeeder.STARTER_TEMPLATES.firstOrNull { it.name == trade }
            val zones = kit?.zonesJson
                ?.removePrefix("[")
                ?.removeSuffix("]")
                ?.split(",")
                ?.map { it.trim().removeSurrounding("\"") }
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val id = repository.createReport(
                title = "$trade report",
                tradeTemplateId = kit?.id,
                tradeName = trade,
                zones = zones,
                checklistJson = kit?.checklistJson ?: "[]",
            )
            eventsChannel.send(OnboardingEvent.FinishedToEditor(id))
        }
    }

    private suspend fun persistSetup() {
        preferences.setDefaultTrade(_uiState.value.selectedTrade)
        val companyName = _uiState.value.companyName.trim()
        if (companyName.isNotBlank()) {
            val current = repository.getCompany()
            if (current != null) {
                repository.saveCompany(current.copy(companyName = companyName))
            }
        }
    }
}
