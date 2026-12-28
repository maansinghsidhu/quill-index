package com.northfield.quillindex.data.billing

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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.quillindex.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlan(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
    val isBestValue: Boolean = false,
) {
    MONTHLY(
        productId = "quillindex_pro_monthly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$5.99 / mo",
    ),
    YEARLY(
        productId = "quillindex_pro_yearly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$39.99 / yr",
        isBestValue = true,
    ),
    LIFETIME(
        productId = "quillindex_pro_lifetime",
        productType = BillingClient.ProductType.INAPP,
        fallbackPrice = "$69.99",
    ),
}

data class ProOfferUi(
    val plan: ProPlan,
    val formattedPrice: String,
    val isStoreLive: Boolean,
)

data class BillingEntitlementState(
    val hasPlayPurchase: Boolean = false,
    val debugProPreview: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isConnecting: Boolean = false,
    val billingReady: Boolean = false,
    val statusNote: String? = null,
    val offers: List<ProOfferUi> = ProPlan.entries.map {
        ProOfferUi(plan = it, formattedPrice = it.fallbackPrice, isStoreLive = false)
    },
) {
    val effectiveTier: AppTier
        get() = if (hasPlayPurchase || (BuildConfig.DEBUG && debugProPreview)) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }

    val isPro: Boolean
        get() = effectiveTier == AppTier.PRO
}

class PlayBillingRepository(
    context: Context,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(BillingEntitlementState())
    val state: StateFlow<BillingEntitlementState> = _state.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient by lazy {
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .build()
    }

    fun startConnection() {
        if (billingClient.isReady) {
            scope.launch {
                queryAvailableProducts()
                refreshPurchases()
            }
            return
        }
        _state.update { it.copy(isConnecting = true) }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ok = result.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update {
                            it.copy(
                                isConnecting = false,
                                billingReady = ok,
                            )
                        }
                        if (ok) {
                            scope.launch {
                                queryAvailableProducts()
                                refreshPurchases()
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(billingReady = false, isConnecting = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isConnecting = false, billingReady = false) }
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (BuildConfig.DEBUG) {
            _state.update { it.copy(debugProPreview = enabled) }
        }
    }

    fun refreshOnResume() {
        if (billingClient.isReady) {
            scope.launch { refreshPurchases() }
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _state.update { it.copy(statusNote = "Play Billing reconnecting...") }
            return
        }
        scope.launch {
            refreshPurchases()
            val hasPro = _state.value.hasPlayPurchase
            _state.update {
                it.copy(
                    statusNote = if (hasPro) {
                        "Pro entitlement restored."
                    } else {
                        "No active Google Play purchases found."
                    },
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan) {
        val details = productDetailsById[plan.productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusNote = "Play store pricing unavailable offline. " +
                        "Use Debug Pro Preview to test Pro tools.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusNote = "No active subscription offer found.") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK &&
            result.responseCode != BillingClient.BillingResponseCode.USER_CANCELED
        ) {
            _state.update { it.copy(statusNote = "Billing response: ${result.debugMessage}") }
        }
    }

    fun clearStatusNote() {
        _state.update { it.copy(statusNote = null) }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    scope.launch { handlePurchases(purchases) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusNote = "Purchase cancelled.") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch { refreshPurchases() }
            }
            else -> {
                _state.update { it.copy(statusNote = result.debugMessage.ifBlank { "Store update pending." }) }
            }
        }
    }

    private suspend fun queryAvailableProducts() {
        val subProducts = ProPlan.entries
            .filter { it.productType == BillingClient.ProductType.SUBS }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        val inAppProducts = ProPlan.entries
            .filter { it.productType == BillingClient.ProductType.INAPP }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }

        if (subProducts.isNotEmpty()) {
            val subsResult = billingClient.queryProductDetails(
                QueryProductDetailsParams.newBuilder().setProductList(subProducts).build(),
            )
            subsResult.productDetailsList?.forEach { productDetailsById[it.productId] = it }
        }

        if (inAppProducts.isNotEmpty()) {
            val inAppResult = billingClient.queryProductDetails(
                QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
            )
            inAppResult.productDetailsList?.forEach { productDetailsById[it.productId] = it }
        }

        val updatedOffers = ProPlan.entries.map { plan ->
            val details = productDetailsById[plan.productId]
            val livePrice = when (plan.productType) {
                BillingClient.ProductType.SUBS ->
                    details?.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                else -> details?.oneTimePurchaseOfferDetails?.formattedPrice
            }
            ProOfferUi(
                plan = plan,
                formattedPrice = livePrice ?: plan.fallbackPrice,
                isStoreLive = livePrice != null,
            )
        }
        _state.update { it.copy(offers = updatedOffers) }
    }

    private suspend fun refreshPurchases() {
        val subsPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )
        val inAppPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        val all = subsPurchases.purchasesList + inAppPurchases.purchasesList
        handlePurchases(all)
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        var activePro = false
        var pending = false

        for (purchase in purchases) {
            val matchesPro = purchase.products.any { it in validIds }
            if (!matchesPro) continue

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    activePro = true
                    if (!purchase.isAcknowledged) {
                        val ack = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ack)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }

        _state.update {
            it.copy(
                hasPlayPurchase = activePro,
                hasPendingPurchase = pending,
                statusNote = if (pending) "Purchase pending confirmation." else it.statusNote,
            )
        }
    }
}
