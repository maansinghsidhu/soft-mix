package com.northfield.softmix.data.billing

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
import com.northfield.softmix.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BillingPlanOffer(
    val productId: String,
    val formattedPrice: String,
    val isAvailableFromPlay: Boolean,
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasActiveSub: Boolean = false,
    val hasLifetimeUnlock: Boolean = false,
    val hasPendingSub: Boolean = false,
    val hasPendingInApp: Boolean = false,
    val debugPreviewEnabled: Boolean = false,
    val plans: Map<String, BillingPlanOffer> = defaultPlanMap(),
    val statusMessage: String? = null,
) {
    val hasPendingPurchase: Boolean
        get() = hasPendingSub || hasPendingInApp

    val isProActive: Boolean
        get() = hasActiveSub || hasLifetimeUnlock || (BuildConfig.DEBUG && debugPreviewEnabled)

    companion object {
        const val PRODUCT_PRO_MONTHLY = "softmix_pro_monthly"
        const val PRODUCT_PRO_YEARLY = "softmix_pro_yearly"
        const val PRODUCT_PRO_LIFETIME = "softmix_pro_lifetime"

        fun defaultPlanMap(): Map<String, BillingPlanOffer> = mapOf(
            PRODUCT_PRO_MONTHLY to BillingPlanOffer(PRODUCT_PRO_MONTHLY, "$3.99", false),
            PRODUCT_PRO_YEARLY to BillingPlanOffer(PRODUCT_PRO_YEARLY, "$24.99", false),
            PRODUCT_PRO_LIFETIME to BillingPlanOffer(PRODUCT_PRO_LIFETIME, "$49.99", false),
        )
    }
}

class SoftMixBillingManager(
    context: Context,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val stateFlow = MutableStateFlow(BillingUiState())
    val billingState: StateFlow<BillingUiState> = stateFlow.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (!BuildConfig.BILLING_ENABLED) return
        if (billingClient.isReady) {
            queryCatalogAndEntitlements()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    stateFlow.update { it.copy(isConnected = ok) }
                    if (ok) {
                        queryCatalogAndEntitlements()
                    }
                }

                override fun onBillingServiceDisconnected() {
                    stateFlow.update { it.copy(isConnected = false) }
                }
            },
        )
    }

    fun onResumeRefresh() {
        if (!BuildConfig.BILLING_ENABLED) return
        if (billingClient.isReady) {
            queryActivePurchases(announceRestore = false)
        } else {
            startConnection()
        }
    }

    fun setDebugPreviewEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        stateFlow.update { it.copy(debugPreviewEnabled = enabled) }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            stateFlow.update { it.copy(statusMessage = "Connecting to Google Play Billing...") }
            startConnection()
            return
        }
        queryActivePurchases(announceRestore = true)
    }

    fun launchPurchase(activity: Activity, productId: String): Boolean {
        val details = productDetailsCache[productId]
        if (details == null || !billingClient.isReady) {
            stateFlow.update {
                it.copy(statusMessage = "Play Store billing catalog not ready yet.")
            }
            return false
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (productId == BillingUiState.PRODUCT_PRO_LIFETIME) {
            val oneTimeToken = details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
            if (!oneTimeToken.isNullOrBlank()) {
                paramsBuilder.setOfferToken(oneTimeToken)
            }
        } else {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                stateFlow.update { it.copy(statusMessage = "No active subscription offer found.") }
                return false
            }
            paramsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processPurchaseList(purchases, isSubQuery = null)
                    queryActivePurchases(announceRestore = false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                stateFlow.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                stateFlow.update { it.copy(statusMessage = billingResult.debugMessage.ifBlank { null }) }
            }
        }
    }

    private fun queryCatalogAndEntitlements() {
        querySubsCatalog()
        queryInAppCatalog()
        queryActivePurchases(announceRestore = false)
    }

    private fun querySubsCatalog() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingUiState.PRODUCT_PRO_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingUiState.PRODUCT_PRO_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updated = stateFlow.value.plans.toMutableMap()
                for (pd in detailsResult.productDetailsList) {
                    productDetailsCache[pd.productId] = pd
                    val price = pd.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        updated[pd.productId] = BillingPlanOffer(pd.productId, price, true)
                    }
                }
                stateFlow.update { it.copy(plans = updated) }
            }
        }
    }

    private fun queryInAppCatalog() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingUiState.PRODUCT_PRO_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updated = stateFlow.value.plans.toMutableMap()
                for (pd in detailsResult.productDetailsList) {
                    productDetailsCache[pd.productId] = pd
                    val price = pd.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
                        ?: pd.oneTimePurchaseOfferDetails?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        updated[pd.productId] = BillingPlanOffer(pd.productId, price, true)
                    }
                }
                stateFlow.update { it.copy(plans = updated) }
            }
        }
    }

    private fun queryActivePurchases(announceRestore: Boolean) {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchaseList(purchases, isSubQuery = true)
                if (announceRestore) {
                    val active = stateFlow.value.isProActive
                    stateFlow.update {
                        it.copy(
                            statusMessage = if (active) {
                                "Pro entitlement restored."
                            } else {
                                "No active Play purchases found."
                            },
                        )
                    }
                }
            }
        }

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchaseList(purchases, isSubQuery = false)
            }
        }
    }

    private fun processPurchaseList(purchases: List<Purchase>, isSubQuery: Boolean?) {
        var subActive = if (isSubQuery == true) false else stateFlow.value.hasActiveSub
        var lifetimeActive = if (isSubQuery == false) false else stateFlow.value.hasLifetimeUnlock
        var pendingSub = if (isSubQuery == true) false else stateFlow.value.hasPendingSub
        var pendingInApp = if (isSubQuery == false) false else stateFlow.value.hasPendingInApp

        for (purchase in purchases) {
            val isLifetime = BillingUiState.PRODUCT_PRO_LIFETIME in purchase.products
            val isSub = BillingUiState.PRODUCT_PRO_MONTHLY in purchase.products ||
                BillingUiState.PRODUCT_PRO_YEARLY in purchase.products

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { ackResult ->
                            if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                                stateFlow.update {
                                    it.copy(
                                        statusMessage = "Purchase acknowledgment pending retry: " +
                                            ackResult.debugMessage,
                                    )
                                }
                            }
                        }
                    }
                    if (isLifetime) lifetimeActive = true
                    if (isSub) subActive = true
                }
                Purchase.PurchaseState.PENDING -> {
                    if (isLifetime) pendingInApp = true
                    if (isSub) pendingSub = true
                }
            }
        }

        stateFlow.update {
            it.copy(
                hasActiveSub = subActive,
                hasLifetimeUnlock = lifetimeActive,
                hasPendingSub = pendingSub,
                hasPendingInApp = pendingInApp,
            )
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
