package com.beforeafterreport.app.ui.settings

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.billing.entitlement.PaywallReason
import com.beforeafterreport.core.camera.capture.PhotoStore
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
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
)

sealed interface SettingsEvent {
    data class Paywall(val reason: String) : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ReportRepository,
    private val billingService: BillingService,
    private val photoStore: PhotoStore,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val restoreMessage = MutableStateFlow<String?>(null)
    private val eventsChannel = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeCompany(),
        billingService.isPro,
        restoreMessage,
    ) { company, isPro, message ->
        SettingsUiState(
            company = company ?: SettingsUiState().company,
            isPro = isPro,
            restoreMessage = message,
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
                eventsChannel.send(SettingsEvent.Paywall(PaywallReason.COMPANY_LOGO.name))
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
}
