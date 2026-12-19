package com.beforeafterreport.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.datastore.AppPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

data class ProductOffer(
    val sku: String,
    val title: String,
    val priceLabel: String,
    val details: ProductDetails?,
)

@Singleton
class BillingService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: AppPreferences,
    @IoDispatcher private val io: CoroutineDispatcher,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + io)
    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    private val _offers = MutableStateFlow(defaultOffers())
    val offers: StateFlow<List<ProductOffer>> = _offers.asStateFlow()

    private var billingClient: BillingClient? = null

    init {
        scope.launch {
            preferences.cachedProEntitlement.collect { cached ->
                if (cached) _isPro.value = true
            }
        }
    }

    fun start() {
        if (billingClient?.isReady == true) return
        val client = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder().enableOneTimeProducts().build(),
            )
            .build()
        billingClient = client
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    scope.launch {
                        queryProducts()
                        restorePurchases()
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // Next restore/purchase call reconnects.
            }
        })
    }

    suspend fun restorePurchases(): Boolean = withContext(io) {
        val client = billingClient ?: return@withContext _isPro.value
        if (!client.isReady) return@withContext _isPro.value
        try {
            val subs = queryPurchases(client, BillingClient.ProductType.SUBS)
            val inapp = queryPurchases(client, BillingClient.ProductType.INAPP)
            val owned = (subs + inapp).any { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    purchase.products.any { it in EntitlementRules.ALL_SKUS }
            }
            setPro(owned)
            owned
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _isPro.value
        }
    }

    fun launchPurchase(activity: Activity, sku: String): BillingResult? {
        val client = billingClient ?: return null
        if (!client.isReady) return null
        if (activity.isFinishing || activity.isDestroyed) return null
        val offer = _offers.value.firstOrNull { it.sku == sku } ?: return null
        val details = offer.details ?: return null
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (sku != EntitlementRules.LIFETIME_SKU) {
            val token = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (token.isNullOrBlank()) return null
            productParams.setOfferToken(token)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams.build()))
            .build()
        return client.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK || purchases == null) return
        scope.launch {
            purchases.forEach { acknowledgeIfNeeded(it) }
            restorePurchases()
        }
    }

    private suspend fun queryProducts() {
        val client = billingClient ?: return
        if (!client.isReady) return
        val subs = queryProductDetails(
            client,
            listOf(EntitlementRules.YEARLY_SKU, EntitlementRules.MONTHLY_SKU),
            BillingClient.ProductType.SUBS,
        )
        val inapp = queryProductDetails(
            client,
            listOf(EntitlementRules.LIFETIME_SKU),
            BillingClient.ProductType.INAPP,
        )
        val mapped = (subs + inapp).map { details ->
            val price = details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
                ?: details.oneTimePurchaseOfferDetails?.formattedPrice
                ?: fallbackPrice(details.productId)
            ProductOffer(
                sku = details.productId,
                title = details.title,
                priceLabel = price,
                details = details,
            )
        }
        if (mapped.isNotEmpty()) {
            _offers.value = defaultOffers().map { fallback ->
                mapped.firstOrNull { it.sku == fallback.sku } ?: fallback
            }
        }
    }

    private suspend fun queryProductDetails(
        client: BillingClient,
        skus: List<String>,
        type: String,
    ): List<ProductDetails> = suspendCancellableCoroutine { cont ->
        val products = skus.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(type)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        client.queryProductDetailsAsync(params) { result, details ->
            if (cont.isActive) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    cont.resume(details)
                } else {
                    cont.resume(emptyList())
                }
            }
        }
    }

    private suspend fun queryPurchases(client: BillingClient, type: String): List<Purchase> =
        suspendCancellableCoroutine { cont ->
            val params = QueryPurchasesParams.newBuilder().setProductType(type).build()
            client.queryPurchasesAsync(params) { result, purchases ->
                if (cont.isActive) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        cont.resume(purchases)
                    } else {
                        cont.resume(emptyList())
                    }
                }
            }
        }

    private suspend fun acknowledgeIfNeeded(purchase: Purchase) {
        val client = billingClient ?: return
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        if (purchase.isAcknowledged) return
        suspendCancellableCoroutine { cont ->
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            client.acknowledgePurchase(params) {
                if (cont.isActive) cont.resume(Unit)
            }
        }
    }

    private suspend fun setPro(isPro: Boolean) {
        _isPro.value = isPro
        preferences.setCachedProEntitlement(isPro)
    }

    companion object {
        fun defaultOffers(): List<ProductOffer> = listOf(
            ProductOffer(
                sku = EntitlementRules.YEARLY_SKU,
                title = "Pro Yearly",
                priceLabel = EntitlementRules.YEARLY_ANCHOR_PRICE,
                details = null,
            ),
            ProductOffer(
                sku = EntitlementRules.MONTHLY_SKU,
                title = "Pro Monthly",
                priceLabel = "Monthly",
                details = null,
            ),
            ProductOffer(
                sku = EntitlementRules.LIFETIME_SKU,
                title = "Pro Lifetime",
                priceLabel = "Lifetime",
                details = null,
            ),
        )

        private fun fallbackPrice(sku: String): String = when (sku) {
            EntitlementRules.YEARLY_SKU -> EntitlementRules.YEARLY_ANCHOR_PRICE
            EntitlementRules.MONTHLY_SKU -> "Monthly"
            else -> "Lifetime"
        }
    }
}
