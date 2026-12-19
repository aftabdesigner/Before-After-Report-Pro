package com.beforeafterreport.app.ui.splash

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.seed.SampleReportSeeder
import com.beforeafterreport.core.database.seed.TradeTemplateSeeder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@Immutable
data class SplashUiState(
    val ready: Boolean = false,
)

sealed interface SplashEvent {
    data object OpenOnboarding : SplashEvent
    data object OpenReports : SplashEvent
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val seeder: TradeTemplateSeeder,
    private val sampleSeeder: SampleReportSeeder,
    private val preferences: AppPreferences,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<SplashEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    init {
        analytics.logEvent(AnalyticsEvents.SPLASH_VIEW)
        viewModelScope.launch(io) {
            var onboarded = false
            try {
                withTimeoutOrNull(MAX_SPLASH_MS) {
                    seeder.seedIfNeeded()
                    sampleSeeder.seedIfNeeded()
                    onboarded = preferences.onboardingComplete.first()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "splash", feature = "startup")
            } finally {
                analytics.logEvent(AnalyticsEvents.SPLASH_DONE)
                _uiState.value = SplashUiState(ready = true)
                eventsChannel.send(if (onboarded) SplashEvent.OpenReports else SplashEvent.OpenOnboarding)
            }
        }
    }

    companion object {
        const val MAX_SPLASH_MS: Long = 4_000L
    }
}
