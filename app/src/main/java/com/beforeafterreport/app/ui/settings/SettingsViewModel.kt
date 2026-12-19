package com.beforeafterreport.app.ui.settings

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.billing.entitlement.PaywallReason
import com.beforeafterreport.core.camera.capture.PhotoStore
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.backup.BackupManager
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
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
import kotlin.coroutines.cancellation.CancellationException

@Immutable
data class SettingsUiState(
    val company: CompanyProfileEntity = CompanyProfileEntity(
        companyName = "",
        logoPath = null,
        phone = "",
        email = "",
        address = "",
        defaultTimestampWatermark = true,
        defaultGpsWatermark = false,
    ),
    val isPro: Boolean = false,
    val restoreMessage: String? = null,
    val backupMessage: String? = null,
    val paperSize: String = "A4",
    val themeMode: String = "system",
    val hideSamples: Boolean = false,
    val reportsUsed: Int = 0,
    val activityJson: String = "{}",
)

sealed interface SettingsEvent {
    data class Paywall(val reason: String) : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ReportRepository,
    private val billingService: BillingService,
    private val photoStore: PhotoStore,
    private val preferences: AppPreferences,
    private val backupManager: BackupManager,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val restoreMessage = MutableStateFlow<String?>(null)
    private val backupMessage = MutableStateFlow<String?>(null)
    private val eventsChannel = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeCompany(),
        billingService.isPro,
        restoreMessage,
        backupMessage,
        combine(preferences.paperSize, preferences.themeMode, preferences.hideSamples, repository.observeReports(), preferences.activityJson) { paper, theme, hide, reports, activity ->
            SettingsBits(paper, theme, hide, reports.count { !it.isSample }, activity)
        },
    ) { company, isPro, message, backup, bits ->
        SettingsUiState(
            company = company ?: SettingsUiState().company,
            isPro = isPro,
            restoreMessage = message,
            backupMessage = backup,
            paperSize = bits.paper,
            themeMode = bits.theme,
            hideSamples = bits.hide,
            reportsUsed = bits.used,
            activityJson = bits.activity,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun updateCompany(transform: (CompanyProfileEntity) -> CompanyProfileEntity) {
        viewModelScope.launch(io) {
            repository.saveCompany(transform(uiState.value.company))
        }
    }

    fun onLogoPicked(uri: Uri) {
        viewModelScope.launch(io) {
            if (!EntitlementRules.canUseCompanyLogo(uiState.value.isPro)) {
                eventsChannel.send(SettingsEvent.Paywall(PaywallReason.BRAND.name))
                return@launch
            }
            val path = photoStore.copyUriToStore(uri, "logo") ?: return@launch
            repository.saveCompany(uiState.value.company.copy(logoPath = path))
        }
    }

    fun restorePurchases() {
        viewModelScope.launch(io) {
            val restored = billingService.restorePurchases()
            restoreMessage.value = if (restored) "Pro restored." else "No Pro purchase found."
        }
    }

    fun setPaper(size: String) {
        viewModelScope.launch(io) { preferences.setPaperSize(size) }
    }

    fun setTheme(mode: String) {
        viewModelScope.launch(io) { preferences.setThemeMode(mode) }
    }

    fun setHideSamples(hide: Boolean) {
        viewModelScope.launch(io) { preferences.setHideSamples(hide) }
    }

    fun replayFirstLaunch() {
        viewModelScope.launch(io) { preferences.setOnboardingComplete(false) }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch(io) {
            val result = backupManager.exportTo(uri)
            backupMessage.value = if (result.isSuccess) "Backup exported." else "Could not export backup."
            result.exceptionOrNull()?.let { error ->
                if (error is CancellationException) throw error
                analytics.recordException(error, screen = "settings", feature = "backup_export")
            }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch(io) {
            val result = backupManager.restoreFrom(uri)
            backupMessage.value = when {
                result.isSuccess -> "Backup restored."
                result.exceptionOrNull()?.message?.contains("PDF Work Report") == true ->
                    "That file is not a PDF Work Report backup."
                else -> "Could not restore backup."
            }
            result.exceptionOrNull()?.let { error ->
                if (error is CancellationException) throw error
                analytics.recordException(error, screen = "settings", feature = "backup_restore")
            }
        }
    }

    private data class SettingsBits(
        val paper: String,
        val theme: String,
        val hide: Boolean,
        val used: Int,
        val activity: String,
    )
}
