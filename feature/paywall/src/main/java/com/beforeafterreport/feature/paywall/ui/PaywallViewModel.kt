package com.beforeafterreport.feature.paywall.ui

import android.app.Activity
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.billing.ProductOffer
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class PaywallUiState(
    val reason: String = "",
    val offers: List<ProductOffer> = emptyList(),
    val isPro: Boolean = false,
    val message: String? = null,
)

sealed interface PaywallEvent {
    data object Close : PaywallEvent
}

@HiltViewModel
class PaywallViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val billingService: BillingService,
    private val analytics: FirebaseLogUtils,
) : ViewModel() {
    private val reason: String = savedStateHandle.get<String>("reason").orEmpty()
    private val eventsChannel = Channel<PaywallEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()
    private val message = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    val uiState: StateFlow<PaywallUiState> = combine(
        billingService.offers,
        billingService.isPro,
        message,
    ) { offers, isPro, msg ->
        PaywallUiState(reason = reason, offers = offers, isPro = isPro, message = msg)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        PaywallUiState(reason = reason, offers = BillingService.defaultOffers()),
    )

    init {
        analytics.logEvent(AnalyticsEvents.PRO_VIEW, mapOf("reason" to reason))
        billingService.start()
    }

    fun purchase(activity: Activity?, sku: String) {
        analytics.logEvent(AnalyticsEvents.PRO_PURCHASE_CLICK, mapOf("sku" to sku))
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            message.value = "Purchases need an active screen. Try again."
            return
        }
        val result = billingService.launchPurchase(activity, sku)
        if (result == null) {
            message.value = "Play Billing is unavailable on this device right now. You can restore purchases from Settings."
        }
    }

    fun restore() {
        viewModelScope.launch {
            val restored = billingService.restorePurchases()
            if (restored) {
                analytics.logEvent(AnalyticsEvents.PURCHASE)
                eventsChannel.send(PaywallEvent.Close)
            } else {
                message.value = "No Pro purchase found for this Google account."
            }
        }
    }

    fun yearlySku(): String = EntitlementRules.YEARLY_SKU
}
