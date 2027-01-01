package com.example.utils

import android.app.Activity
import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayBillingState(
    val isReady: Boolean = false,
    val isLoading: Boolean = false,
    val productAvailable: Boolean = false,
    val formattedPrice: String = "",
    val hasActivePro: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val statusMessage: String? = null
)

/**
 * Google Play Billing Library 9.2.1 integration for Clutch11 PRO monthly subscription.
 * Complies with Google Play Payments Policy (no external checkout links for in-app PRO features).
 */
class PlayBillingManager(context: Context) {

    companion object {
        const val PRO_SUBSCRIPTION_ID = "clutch11_pro_monthly"
        private const val TAG = "PlayBillingManager"
    }

    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(PlayBillingState())
    val state: StateFlow<PlayBillingState> = _state.asStateFlow()

    @Volatile
    private var proProductDetails: ProductDetails? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchasesList(purchases.orEmpty(), isUserAction = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(isLoading = false, statusMessage = "Purchase cancelled.") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _state.update { it.copy(isLoading = false) }
                restorePurchases(userInitiated = true)
            }
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = "Google Play Billing is unavailable on this device."
                    )
                }
            }
            else -> {
                Log.w(TAG, "Purchase update error ${billingResult.responseCode}: ${billingResult.debugMessage}")
                _state.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = "Unable to complete purchase. Please try again."
                    )
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            querySubscriptionProduct()
            restorePurchases(userInitiated = false)
            return
        }
        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(isReady = true) }
                        querySubscriptionProduct()
                        restorePurchases(userInitiated = false)
                    } else {
                        Log.w(TAG, "Billing setup returned ${billingResult.responseCode}: ${billingResult.debugMessage}")
                        _state.update { it.copy(isReady = false) }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Handled automatically by enableAutoServiceReconnection()
                    _state.update { it.copy(isReady = false) }
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Billing connection skipped: ${e.message}")
        }
    }

    fun querySubscriptionProduct(onLoaded: ((ProductDetails?) -> Unit)? = null) {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PRO_SUBSCRIPTION_ID)
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = result.productDetailsList.firstOrNull { it.productId == PRO_SUBSCRIPTION_ID }
                proProductDetails = details
                val price = details?.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                    .orEmpty()
                _state.update {
                    it.copy(
                        isReady = true,
                        productAvailable = details != null,
                        formattedPrice = price
                    )
                }
                onLoaded?.invoke(details)
            } else {
                Log.w(TAG, "queryProductDetailsAsync failed ${billingResult.responseCode}: ${billingResult.debugMessage}")
                onLoaded?.invoke(null)
            }
        }
    }

    fun launchSubscriptionPurchase(activity: Activity?, accountId: String) {
        if (activity == null || activity.isFinishing) {
            _state.update { it.copy(statusMessage = "Unable to open Google Play checkout.") }
            return
        }
        val cached = proProductDetails
        if (cached != null) {
            launchWithProductDetails(activity, cached, accountId)
            return
        }

        _state.update { it.copy(isLoading = true, statusMessage = null) }
        if (!billingClient.isReady) {
            startConnection()
        }
        querySubscriptionProduct { loaded ->
            if (loaded != null) {
                activity.runOnUiThread {
                    launchWithProductDetails(activity, loaded, accountId)
                }
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = "Subscription plan is syncing with Google Play. Please try again after installing from Play Store."
                    )
                }
            }
        }
    }

    private fun launchWithProductDetails(
        activity: Activity,
        details: ProductDetails,
        accountId: String
    ) {
        val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        if (offerToken.isNullOrBlank()) {
            _state.update {
                it.copy(
                    isLoading = false,
                    statusMessage = "No active subscription offer found in Google Play."
                )
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()

        val flowBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))

        val safeAccount = accountId.trim()
        if (safeAccount.isNotEmpty()) {
            flowBuilder.setObfuscatedAccountId(safeAccount.take(64))
        }

        val result = billingClient.launchBillingFlow(activity, flowBuilder.build())
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.w(TAG, "launchBillingFlow failed ${result.responseCode}: ${result.debugMessage}")
            _state.update {
                it.copy(
                    isLoading = false,
                    statusMessage = "Could not open Google Play payment sheet."
                )
            }
        } else {
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun restorePurchases(userInitiated: Boolean = true) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchasesList(purchases, isUserAction = userInitiated)
            } else if (userInitiated) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = "Could not check Google Play purchases right now."
                    )
                }
            }
        }
    }

    private fun handlePurchasesList(purchases: List<Purchase>, isUserAction: Boolean) {
        val proPurchases = purchases.filter { PRO_SUBSCRIPTION_ID in it.products }
        val activePurchased = proPurchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val hasPending = proPurchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        activePurchased.forEach { purchase ->
            if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { ackResult ->
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        Log.w(TAG, "Acknowledge failed: ${ackResult.debugMessage}")
                    }
                }
            }
        }

        val isActive = activePurchased.isNotEmpty()
        val msg = when {
            isActive && isUserAction -> "ClutchZone PRO unlocked via Google Play!"
            hasPending && isUserAction -> "Payment pending confirmation in Google Play."
            isUserAction -> "No active ClutchZone PRO subscription found on this Google account."
            else -> null
        }

        _state.update {
            it.copy(
                isLoading = false,
                hasActivePro = isActive,
                isPendingPurchase = hasPending,
                statusMessage = msg
            )
        }
    }

    fun clearMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun release() {
        try {
            billingClient.endConnection()
        } catch (_: Exception) {
        }
    }
}
