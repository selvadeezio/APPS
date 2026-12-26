package com.example.billing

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
import com.example.ai.SubscriptionPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "PlayBillingManager"

/**
 * Google Play Console product IDs. Create matching IDs under:
 * - Monetize -> Products -> Subscriptions: [PRODUCT_PRO_MONTHLY], [PRODUCT_PRO_ANNUAL]
 * - Monetize -> Products -> In-app products: [PRODUCT_LEGACY_AI]
 */
object PlayBillingProducts {
    const val PRODUCT_PRO_MONTHLY = "formpulse_pro_monthly"
    const val PRODUCT_PRO_ANNUAL = "formpulse_pro_annual"
    const val PRODUCT_LEGACY_AI = "formpulse_lifetime_ai"
}

data class PlayBillingState(
    val isConnected: Boolean = false,
    val isQuerying: Boolean = false,
    val monthlyPriceLabel: String? = null,
    val annualPriceLabel: String? = null,
    val legacyAiPriceLabel: String? = null,
    val statusMessage: String? = null
)

/**
 * Production-ready Google Play Billing Library 9.x manager for FormPulse subscriptions
 * and one-time lifetime/legacy AI purchase restoration.
 *
 * Security note: For production release, verify [Purchase.purchaseToken] on your backend
 * (e.g., Cloud Functions + Google Play Developer API) before granting permanent server entitlements.
 */
class PlayBillingManager(
    context: Context,
    private val onActiveEntitlements: (proPlan: SubscriptionPlan?, ownsLegacyAi: Boolean, statusMessage: String?) -> Unit,
    private val onBillingEventMessage: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val _billingState = MutableStateFlow(PlayBillingState())
    val billingState: StateFlow<PlayBillingState> = _billingState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    handlePurchases(purchases, notifyIfRestored = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onBillingEventMessage("Purchase canceled")
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                onBillingEventMessage("Already owned — restoring your access...")
                restorePurchases()
            }
            else -> {
                Log.w(TAG, "Purchase update failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
                onBillingEventMessage(
                    billingResult.debugMessage.ifBlank { "Google Play Billing error (${billingResult.responseCode})" }
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryAllProducts()
            queryActivePurchases(notifyIfEmpty = false)
            return
        }
        _billingState.update { it.copy(isQuerying = true, statusMessage = null) }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _billingState.update { it.copy(isConnected = true, isQuerying = false, statusMessage = null) }
                    queryAllProducts()
                    queryActivePurchases(notifyIfEmpty = false)
                } else {
                    Log.w(TAG, "Billing setup unavailable: ${billingResult.responseCode} ${billingResult.debugMessage}")
                    _billingState.update {
                        it.copy(
                            isConnected = false,
                            isQuerying = false,
                            statusMessage = "Google Play Store not ready (${billingResult.responseCode}). Configure product IDs in Play Console."
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // enableAutoServiceReconnection() automatically retries on the next billing call.
                _billingState.update { it.copy(isConnected = false) }
            }
        })
    }

    private fun queryAllProducts() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PlayBillingProducts.PRODUCT_PRO_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PlayBillingProducts.PRODUCT_PRO_ANNUAL)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                val monthlyPrice = productDetailsMap[PlayBillingProducts.PRODUCT_PRO_MONTHLY]
                    ?.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.lastOrNull()
                    ?.formattedPrice
                val annualPrice = productDetailsMap[PlayBillingProducts.PRODUCT_PRO_ANNUAL]
                    ?.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.lastOrNull()
                    ?.formattedPrice

                _billingState.update {
                    it.copy(
                        monthlyPriceLabel = monthlyPrice?.let { p -> "$p/mo" } ?: it.monthlyPriceLabel,
                        annualPriceLabel = annualPrice?.let { p -> "$p/yr" } ?: it.annualPriceLabel,
                        statusMessage = if (productDetailsResult.productDetailsList.isEmpty()) {
                            "Subscription IDs not published in Play Console yet."
                        } else {
                            null
                        }
                    )
                }
            }
        }

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PlayBillingProducts.PRODUCT_LEGACY_AI)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(inAppParams) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                val legacyPrice = productDetailsMap[PlayBillingProducts.PRODUCT_LEGACY_AI]
                    ?.oneTimePurchaseOfferDetails
                    ?.formattedPrice
                if (legacyPrice != null) {
                    _billingState.update { it.copy(legacyAiPriceLabel = legacyPrice) }
                }
            }
        }
    }

    /**
     * Launches the official Google Play Store checkout sheet for the selected subscription plan.
     * Returns true if Play checkout launched, or false if the product isn't configured on Play Store yet.
     */
    fun launchSubscriptionPurchase(activity: Activity, plan: SubscriptionPlan): Boolean {
        val productId = when (plan) {
            SubscriptionPlan.MONTHLY -> PlayBillingProducts.PRODUCT_PRO_MONTHLY
            SubscriptionPlan.ANNUAL -> PlayBillingProducts.PRODUCT_PRO_ANNUAL
            SubscriptionPlan.FREE -> return false
        }
        val details = productDetailsMap[productId]
        val offerToken = details?.subscriptionOfferDetails?.firstOrNull()?.offerToken

        if (!billingClient.isReady) {
            startConnection()
            onBillingEventMessage("Connecting to Google Play Store — please try again in a moment.")
            return false
        }

        if (details == null || offerToken.isNullOrBlank()) {
            onBillingEventMessage(
                "Create subscription '$productId' in Google Play Console (Internal Testing) to accept real payments."
            )
            return false
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .setOfferToken(offerToken)
                        .build()
                )
            )
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            onBillingEventMessage("Could not open Play checkout (${result.responseCode})")
            return false
        }
        return true
    }

    /**
     * Queries both active subscriptions and previously owned one-time AI purchases from Google Play.
     */
    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            onBillingEventMessage("Connecting to Google Play to check purchases...")
            return
        }
        _billingState.update { it.copy(isQuerying = true) }
        queryActivePurchases(notifyIfEmpty = true)
    }

    private fun queryActivePurchases(notifyIfEmpty: Boolean) {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            val activeSubs = if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subsPurchases
            } else {
                emptyList()
            }

            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                _billingState.update { it.copy(isQuerying = false) }
                val activeInApp = if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppPurchases
                } else {
                    emptyList()
                }
                val combined = activeSubs + activeInApp
                if (combined.isNotEmpty()) {
                    handlePurchases(combined, notifyIfRestored = notifyIfEmpty)
                } else if (notifyIfEmpty) {
                    onBillingEventMessage("No previous Google Play purchases found on this account.")
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>, notifyIfRestored: Boolean) {
        var matchedSubPlan: SubscriptionPlan? = null
        var ownsLegacyAi = false
        var hasPending = false

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { ackResult ->
                            if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                                Log.w(TAG, "Acknowledge failed: ${ackResult.responseCode} ${ackResult.debugMessage}")
                            }
                        }
                    }
                    when {
                        PlayBillingProducts.PRODUCT_PRO_ANNUAL in purchase.products -> matchedSubPlan = SubscriptionPlan.ANNUAL
                        PlayBillingProducts.PRODUCT_PRO_MONTHLY in purchase.products -> if (matchedSubPlan == null) {
                            matchedSubPlan = SubscriptionPlan.MONTHLY
                        }
                    }
                    if (PlayBillingProducts.PRODUCT_LEGACY_AI in purchase.products) {
                        ownsLegacyAi = true
                    }
                }
                Purchase.PurchaseState.PENDING -> hasPending = true
                else -> Unit
            }
        }

        if (matchedSubPlan != null || ownsLegacyAi) {
            val msg = if (notifyIfRestored) {
                when {
                    matchedSubPlan != null -> "Verified ${matchedSubPlan!!.label} via Google Play"
                    else -> "Restored Lifetime AI purchase via Google Play"
                }
            } else null
            onActiveEntitlements(matchedSubPlan, ownsLegacyAi, msg)
        } else if (hasPending) {
            onBillingEventMessage("Payment is pending in Google Play — access unlocks once cleared.")
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
