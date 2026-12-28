package com.northfield.bandkey.data.billing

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BillingStatus {
    CONNECTING,
    READY,
    UNAVAILABLE,
    PURCHASE_PENDING,
    ERROR,
}

data class BillingProductOffer(
    val productId: String,
    val isSubscription: Boolean,
    val formattedPrice: String,
    val productDetails: ProductDetails? = null,
)

data class BillingUiState(
    val status: BillingStatus = BillingStatus.CONNECTING,
    val hasPlayProEntitlement: Boolean = false,
    val isPurchasePending: Boolean = false,
    val offers: Map<String, BillingProductOffer> = defaultFallbackOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultFallbackOffers(): Map<String, BillingProductOffer> = mapOf(
            BillingManager.PRODUCT_MONTHLY to BillingProductOffer(
                productId = BillingManager.PRODUCT_MONTHLY,
                isSubscription = true,
                formattedPrice = "$3.99/mo",
            ),
            BillingManager.PRODUCT_YEARLY to BillingProductOffer(
                productId = BillingManager.PRODUCT_YEARLY,
                isSubscription = true,
                formattedPrice = "$24.99/yr",
            ),
            BillingManager.PRODUCT_LIFETIME to BillingProductOffer(
                productId = BillingManager.PRODUCT_LIFETIME,
                isSubscription = false,
                formattedPrice = "$44.99",
            ),
        )
    }
}

class BillingManager(context: Context) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val state = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            refreshAll()
            return
        }
        state.value = state.value.copy(status = BillingStatus.CONNECTING)
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        state.value = state.value.copy(status = BillingStatus.READY, statusMessage = null)
                        refreshAll()
                    } else {
                        state.value = state.value.copy(
                            status = BillingStatus.UNAVAILABLE,
                            statusMessage = billingResult.debugMessage,
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    state.value = state.value.copy(status = BillingStatus.UNAVAILABLE)
                }
            },
        )
    }

    fun refreshOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startConnection()
        }
    }

    fun launchPurchase(activity: Activity, productId: String): Boolean {
        if (!billingClient.isReady) {
            state.value = state.value.copy(status = BillingStatus.UNAVAILABLE)
            return false
        }
        val offer = state.value.offers[productId]
        val details = offer?.productDetails ?: return false

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (offer.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return false
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                state.value = state.value.copy(status = BillingStatus.READY, statusMessage = null)
            }
            else -> {
                state.value = state.value.copy(
                    status = BillingStatus.ERROR,
                    statusMessage = billingResult.debugMessage,
                )
            }
        }
    }

    private fun refreshAll() {
        queryCatalog()
        queryActivePurchases()
    }

    private fun queryCatalog() {
        val subParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(subParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    val updated = state.value.offers.toMutableMap()
                    detailsResult.productDetailsList.forEach { details ->
                        val price = details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                            ?: updated[details.productId]?.formattedPrice
                            ?: ""
                        updated[details.productId] = BillingProductOffer(
                            productId = details.productId,
                            isSubscription = true,
                            formattedPrice = price,
                            productDetails = details,
                        )
                    }
                    state.value = state.value.copy(offers = updated)
                }
            }
        }

        billingClient.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    val updated = state.value.offers.toMutableMap()
                    detailsResult.productDetailsList.forEach { details ->
                        val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                            ?: updated[details.productId]?.formattedPrice
                            ?: ""
                        updated[details.productId] = BillingProductOffer(
                            productId = details.productId,
                            isSubscription = false,
                            formattedPrice = price,
                            productDetails = details,
                        )
                    }
                    state.value = state.value.copy(offers = updated)
                }
            }
        }
    }

    private fun queryActivePurchases() {
        val allFound = mutableListOf<Purchase>()
        val subsQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsQuery) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                allFound += subsPurchases
            }
            billingClient.queryPurchasesAsync(inAppQuery) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    allFound += inAppPurchases
                }
                scope.launch {
                    handlePurchases(allFound)
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var entitled = false
        var pending = false

        purchases.forEach { purchase ->
            val matchesBandKey = purchase.products.any { it in ALL_PRODUCT_IDS }
            if (!matchesBandKey) return@forEach

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    entitled = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }

        state.value = state.value.copy(
            status = if (pending) BillingStatus.PURCHASE_PENDING else BillingStatus.READY,
            hasPlayProEntitlement = entitled,
            isPurchasePending = pending,
        )
    }

    companion object {
        const val PRODUCT_MONTHLY = "bandkey_pro_monthly"
        const val PRODUCT_YEARLY = "bandkey_pro_yearly"
        const val PRODUCT_LIFETIME = "bandkey_pro_lifetime"
        val ALL_PRODUCT_IDS = setOf(PRODUCT_MONTHLY, PRODUCT_YEARLY, PRODUCT_LIFETIME)
    }
}
