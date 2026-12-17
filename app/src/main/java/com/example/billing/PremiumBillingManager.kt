package com.example.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PremiumBillingUiState(
    val isUnlocked: Boolean = false,
    val formattedPrice: String = "₱699.00",
    val isStoreReady: Boolean = false,
    val isPurchasing: Boolean = false,
    val statusMessage: String? = null
)

/**
 * Manages the one-time ₱699.00 PHP real-money Premium Sandbox Mode unlock via Google Play Billing.
 * Premium Mode can only be unlocked through verified Google Play Purchase transactions.
 */
class PremiumBillingManager(
    context: Context,
    private val onUnlockedPurchaseVerified: () -> Unit = {}
) : PurchasesUpdatedListener {

    companion object {
        const val PREMIUM_PRODUCT_ID = "tornado_sandbox_premium_699"
        const val DISPLAY_PRICE_PHP = "₱699.00"
        private const val PREFS_NAME = "twister_lab_billing_prefs"
        private const val KEY_PREMIUM_VERIFIED = "premium_verified_token"
    }

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        PremiumBillingUiState(
            isUnlocked = !prefs.getString(KEY_PREMIUM_VERIFIED, null).isNullOrBlank(),
            formattedPrice = DISPLAY_PRICE_PHP
        )
    )
    val state: StateFlow<PremiumBillingUiState> = _state.asStateFlow()

    private var billingClient: BillingClient? = null
    private var cachedProductDetails: com.android.billingclient.api.ProductDetails? = null

    fun initialize() {
        if (billingClient != null) return
        try {
            val client = BillingClient.newBuilder(appContext)
                .setListener(this)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .build()
                )
                .build()
            billingClient = client
            startConnection(client)
        } catch (_: Throwable) {
            _state.value = _state.value.copy(
                isStoreReady = false,
                statusMessage = "Google Play Billing requires an active Play Store account."
            )
        }
    }

    private fun startConnection(client: BillingClient) {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(isStoreReady = true)
                    queryExistingPurchases()
                    queryPremiumProductDetails()
                } else {
                    _state.value = _state.value.copy(
                        isStoreReady = false,
                        statusMessage = "Google Play Billing unavailable (${billingResult.debugMessage.ifBlank { "Store not connected" }})."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.value = _state.value.copy(isStoreReady = false)
            }
        })
    }

    fun queryExistingPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchasesList(purchases, userInitiatedRestore = true)
            }
        }
    }

    private fun queryPremiumProductDetails() {
        val client = billingClient ?: return
        if (!client.isReady) return
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PREMIUM_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()
        client.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK &&
                productDetailsList.isNotEmpty()
            ) {
                val details = productDetailsList.first()
                cachedProductDetails = details
                val offerPrice = details.oneTimePurchaseOfferDetails?.formattedPrice
                _state.value = _state.value.copy(
                    formattedPrice = offerPrice ?: DISPLAY_PRICE_PHP,
                    statusMessage = null
                )
            }
        }
    }

    fun launchPremiumPurchase(activity: Activity?) {
        if (_state.value.isUnlocked) return
        if (activity == null) {
            _state.value = _state.value.copy(
                statusMessage = "Cannot open Google Play checkout without an active window."
            )
            return
        }
        val client = billingClient
        if (client == null || !client.isReady) {
            initialize()
            _state.value = _state.value.copy(
                statusMessage = "Real-money ₱699.00 PHP purchase requires Google Play Store billing configured for '$PREMIUM_PRODUCT_ID'."
            )
            return
        }

        val details = cachedProductDetails
        if (details == null) {
            _state.value = _state.value.copy(isPurchasing = true, statusMessage = "Connecting to Google Play Store...")
            val productList = listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(PREMIUM_PRODUCT_ID)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
            val queryParams = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()
            client.queryProductDetailsAsync(queryParams) { result, list ->
                val found = list.firstOrNull()
                if (result.responseCode == BillingClient.BillingResponseCode.OK && found != null) {
                    cachedProductDetails = found
                    launchFlowWithDetails(client, activity, found)
                } else {
                    _state.value = _state.value.copy(
                        isPurchasing = false,
                        statusMessage = "Play Store SKU '$PREMIUM_PRODUCT_ID' (₱699.00 PHP) is not live on this test build yet. Premium remains locked until purchased with real money on Google Play."
                    )
                }
            }
            return
        }
        launchFlowWithDetails(client, activity, details)
    }

    private fun launchFlowWithDetails(
        client: BillingClient,
        activity: Activity,
        details: com.android.billingclient.api.ProductDetails
    ) {
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val launchResult = client.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.value = _state.value.copy(
                isPurchasing = false,
                statusMessage = "Google Play checkout could not start (${launchResult.debugMessage.ifBlank { "Error ${launchResult.responseCode}" }})."
            )
        } else {
            _state.value = _state.value.copy(isPurchasing = true, statusMessage = null)
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchasesList(purchases, userInitiatedRestore = false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(
                    isPurchasing = false,
                    statusMessage = "Purchase canceled. Premium Mode remains locked (₱699.00 PHP)."
                )
            }
            else -> {
                _state.value = _state.value.copy(
                    isPurchasing = false,
                    statusMessage = "Billing error: ${billingResult.debugMessage.ifBlank { "Code ${billingResult.responseCode}" }}"
                )
            }
        }
    }

    private fun handlePurchasesList(purchases: List<Purchase>, userInitiatedRestore: Boolean) {
        var foundPremium = false
        for (purchase in purchases) {
            if (!purchase.products.contains(PREMIUM_PRODUCT_ID)) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPremium = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient?.acknowledgePurchase(ackParams) { /* acknowledged */ }
                    }
                    prefs.edit().putString(KEY_PREMIUM_VERIFIED, purchase.purchaseToken).apply()
                    val wasLocked = !_state.value.isUnlocked
                    _state.value = _state.value.copy(
                        isUnlocked = true,
                        isPurchasing = false,
                        statusMessage = "Premium Sandbox Mode unlocked!"
                    )
                    if (wasLocked) {
                        onUnlockedPurchaseVerified()
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    _state.value = _state.value.copy(
                        isPurchasing = false,
                        statusMessage = "Payment pending confirmation in Google Play."
                    )
                }
                else -> Unit
            }
        }
        if (userInitiatedRestore && !foundPremium && !_state.value.isUnlocked) {
            _state.value = _state.value.copy(
                isPurchasing = false,
                statusMessage = "No active ₱699.00 Premium purchase found on this Google account."
            )
        }
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    fun release() {
        try {
            billingClient?.endConnection()
        } catch (_: Throwable) {
            Unit
        }
        billingClient = null
    }
}
