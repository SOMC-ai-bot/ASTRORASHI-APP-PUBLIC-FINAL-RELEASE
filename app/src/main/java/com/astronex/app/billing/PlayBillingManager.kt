package com.astronex.app.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.astronex.app.BuildConfig
import com.astronex.app.api.ApiClient
import com.astronex.app.api.EntitlementVerifyRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EntitlementVerificationState {
    UNKNOWN,
    VERIFIED_ACTIVE,
    VERIFIED_INACTIVE,
    OFFLINE_UNVERIFIED
}

/**
 * Native Google Play Billing 9.1.0 client implementation for AstroRashi (com.astronex.app).
 * Product IDs aligned with Play Console:
 * - In-App: astrorashi_remove_ads (one-time lifetime ad removal)
 * - Subscriptions: astrorashi_premium (monthly-plan, yearly-plan), astrorashi_premium_monthly, astrorashi_premium_yearly
 * - Consumables: astrorashi_consult_radhakant, astrorashi_consult_meenakshi, astrorashi_consult_somnath, astrorashi_consult_devendra
 */
class PlayBillingManager private constructor(private val appContext: Context) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "PlayBillingManager"

        const val PRODUCT_REMOVE_ADS = "astrorashi_remove_ads"

        const val PRODUCT_CONSULT_RADHAKANT = "astrorashi_consult_radhakant"
        const val PRODUCT_CONSULT_MEENAKSHI = "astrorashi_consult_meenakshi"
        const val PRODUCT_CONSULT_SOMNATH = "astrorashi_consult_somnath"
        const val PRODUCT_CONSULT_DEVENDRA = "astrorashi_consult_devendra"

        const val SUB_PREMIUM = "astrorashi_premium"
        const val BASE_PLAN_MONTHLY = "monthly-plan"
        const val BASE_PLAN_YEARLY = "yearly-plan"

        const val SUB_PREMIUM_MONTHLY_ALT = "astrorashi_premium_monthly"
        const val SUB_PREMIUM_YEARLY_ALT = "astrorashi_premium_yearly"

        const val FALLBACK_REMOVE_ADS_PRICE = "₹149"
        const val FALLBACK_MONTHLY_PRICE = "₹59"
        const val FALLBACK_YEARLY_PRICE = "₹499"

        @Volatile
        private var instance: PlayBillingManager? = null

        fun getInstance(context: Context): PlayBillingManager {
            return instance ?: synchronized(this) {
                instance ?: PlayBillingManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isBillingReady = MutableStateFlow(false)
    val isBillingReady: StateFlow<Boolean> = _isBillingReady.asStateFlow()

    private val _removeAdsPrice = MutableStateFlow(FALLBACK_REMOVE_ADS_PRICE)
    val removeAdsPrice: StateFlow<String> = _removeAdsPrice.asStateFlow()

    private val _monthlyPrice = MutableStateFlow(FALLBACK_MONTHLY_PRICE)
    val monthlyPrice: StateFlow<String> = _monthlyPrice.asStateFlow()

    private val _yearlyPrice = MutableStateFlow(FALLBACK_YEARLY_PRICE)
    val yearlyPrice: StateFlow<String> = _yearlyPrice.asStateFlow()

    private val _isAdFreePurchased = MutableStateFlow(false)
    val isAdFreePurchased: StateFlow<Boolean> = _isAdFreePurchased.asStateFlow()

    private val _isPremiumActive = MutableStateFlow(false)
    val isPremiumActive: StateFlow<Boolean> = _isPremiumActive.asStateFlow()

    private val _entitlementVerificationState = MutableStateFlow(EntitlementVerificationState.UNKNOWN)
    val entitlementVerificationState: StateFlow<EntitlementVerificationState> = _entitlementVerificationState.asStateFlow()

    private val _purchasedConsultants = MutableStateFlow<Set<String>>(emptySet())
    val purchasedConsultants: StateFlow<Set<String>> = _purchasedConsultants.asStateFlow()

    private val _billingNotice = MutableStateFlow<String?>(null)
    val billingNotice: StateFlow<String?> = _billingNotice.asStateFlow()

    private val cachedProductDetails = mutableMapOf<String, ProductDetails>()

    private var billingClient: BillingClient? = null
    private var pendingPurchaseCallback: ((Boolean, String) -> Unit)? = null
    private var pendingConsultantExpertId: String? = null

    init {
        initializeBillingClient()
    }

    private fun initializeBillingClient() {
        val pendingParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .enablePrepaidPlans()
            .build()

        billingClient = BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(pendingParams)
            .enableAutoServiceReconnection()
            .build()

        startConnection()
    }

    fun startConnection(onReady: (() -> Unit)? = null) {
        val client = billingClient ?: return
        if (client.isReady) {
            _isBillingReady.value = true
            queryCatalog()
            queryPurchases()
            onReady?.invoke()
            return
        }

        try {
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isBillingReady.value = true
                        queryCatalog()
                        queryPurchases()
                        onReady?.invoke()
                    } else {
                        _isBillingReady.value = false
                        if (BuildConfig.DEBUG) {
                            Log.w(TAG, "Billing setup finished with code=${billingResult.responseCode} (${billingResult.debugMessage})")
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _isBillingReady.value = false
                    if (BuildConfig.DEBUG) {
                        Log.w(TAG, "Billing service disconnected. Auto-reconnection enabled in PBL 9.1.")
                    }
                }
            })
        } catch (t: Throwable) {
            _isBillingReady.value = false
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "Billing connection unavailable: ${t.message}")
            }
        }
    }

    fun queryCatalog() {
        val client = billingClient
        if (client == null || !client.isReady) return

        // 1. Query INAPP products (Remove Ads + 4 Consultant passes)
        val inAppProducts = listOf(
            PRODUCT_REMOVE_ADS,
            PRODUCT_CONSULT_RADHAKANT,
            PRODUCT_CONSULT_MEENAKSHI,
            PRODUCT_CONSULT_SOMNATH,
            PRODUCT_CONSULT_DEVENDRA
        ).map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(inAppProducts)
            .build()

        client.queryProductDetailsAsync(inAppParams) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { details ->
                    cachedProductDetails[details.productId] = details
                    if (details.productId == PRODUCT_REMOVE_ADS) {
                        details.oneTimePurchaseOfferDetails?.formattedPrice?.let {
                            _removeAdsPrice.value = it
                        }
                    }
                }
                if (BuildConfig.DEBUG && productDetailsResult.unfetchedProductList.isNotEmpty()) {
                    Log.w(TAG, "Unfetched INAPP products: ${productDetailsResult.unfetchedProductList.map { it.productId }}")
                }
            }
        }

        // 2. Query SUBS products (astrorashi_premium, astrorashi_premium_monthly, astrorashi_premium_yearly)
        val subsProducts = listOf(
            SUB_PREMIUM,
            SUB_PREMIUM_MONTHLY_ALT,
            SUB_PREMIUM_YEARLY_ALT
        ).map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(subsProducts)
            .build()

        client.queryProductDetailsAsync(subsParams) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { details ->
                    cachedProductDetails[details.productId] = details
                    details.subscriptionOfferDetails?.forEach { offer ->
                        if (offer.basePlanId == BASE_PLAN_MONTHLY || details.productId == SUB_PREMIUM_MONTHLY_ALT) {
                            offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice?.let {
                                _monthlyPrice.value = it
                            }
                        }
                        if (offer.basePlanId == BASE_PLAN_YEARLY || details.productId == SUB_PREMIUM_YEARLY_ALT) {
                            offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice?.let {
                                _yearlyPrice.value = it
                            }
                        }
                    }
                }
            }
        }
    }

    internal fun evaluateSubscriptionEntitlementActive(purchase: Purchase): Boolean {
        return purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isSuspended
    }

    fun queryPurchases(onComplete: ((Boolean) -> Unit)? = null) {
        val client = billingClient
        if (client == null || !client.isReady) {
            _entitlementVerificationState.value = EntitlementVerificationState.UNKNOWN
            onComplete?.invoke(false)
            return
        }

        var foundAny = false

        // Query INAPP
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                var hasAdFree = false
                purchases.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        acknowledgeIfNeeded(purchase)
                        if (purchase.products.contains(PRODUCT_REMOVE_ADS)) {
                            hasAdFree = true
                            foundAny = true
                            syncEntitlementWithBackend(purchase)
                        }
                    }
                }
                _isAdFreePurchased.value = hasAdFree
            }

            // Query SUBS (PBL 9.1 suspended check: !purchase.isSuspended)
            val subsParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()

            client.queryPurchasesAsync(subsParams) { subResult, subPurchases ->
                if (subResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    var hasSub = false
                    var hasSuspendedSub = false
                    subPurchases.forEach { purchase ->
                        if (evaluateSubscriptionEntitlementActive(purchase)) {
                            acknowledgeIfNeeded(purchase)
                            hasSub = true
                            foundAny = true
                            syncEntitlementWithBackend(purchase)
                        } else if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && purchase.isSuspended) {
                            hasSuspendedSub = true
                        }
                    }
                    _isPremiumActive.value = hasSub
                    if (hasSuspendedSub && !hasSub) {
                        _billingNotice.value = "Subscription payment is on hold / suspended in Google Play. Update payment method in Play Store to restore Premium."
                    }
                    _entitlementVerificationState.value = if (hasSub || _isAdFreePurchased.value) {
                        EntitlementVerificationState.VERIFIED_ACTIVE
                    } else {
                        EntitlementVerificationState.VERIFIED_INACTIVE
                    }
                }
                onComplete?.invoke(foundAny)
            }
        }
    }

    fun launchRemoveAdsPurchase(activity: Activity, onResult: (Boolean, String) -> Unit) {
        pendingConsultantExpertId = null
        launchInAppPurchase(activity, PRODUCT_REMOVE_ADS, onResult)
    }

    fun launchConsultantPurchase(activity: Activity, expertId: String, onResult: (Boolean, String) -> Unit) {
        val productId = when (expertId) {
            "exp-radhakant", "c1" -> PRODUCT_CONSULT_RADHAKANT
            "exp-meenakshi", "c2" -> PRODUCT_CONSULT_MEENAKSHI
            "exp-somnath", "c3" -> PRODUCT_CONSULT_SOMNATH
            "exp-devendra", "c4" -> PRODUCT_CONSULT_DEVENDRA
            else -> PRODUCT_CONSULT_RADHAKANT
        }
        pendingConsultantExpertId = expertId
        launchInAppPurchase(activity, productId) { success, msg ->
            if (success) {
                _purchasedConsultants.value = _purchasedConsultants.value + expertId
            }
            pendingConsultantExpertId = null
            onResult(success, msg)
        }
    }

    private fun launchInAppPurchase(activity: Activity, productId: String, onResult: (Boolean, String) -> Unit) {
        val client = billingClient
        if (client == null || !client.isReady || !_isBillingReady.value) {
            startConnection()
            onResult(false, "Google Play Store billing service is unavailable on this device.")
            return
        }

        val details = cachedProductDetails[productId]
        if (details == null) {
            val completed = java.util.concurrent.atomic.AtomicBoolean(false)
            val finishOnce: (Boolean, String) -> Unit = { ok, msg ->
                if (completed.compareAndSet(false, true)) {
                    onResult(ok, msg)
                }
            }

            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(productId)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    )
                )
                .build()

            val timeoutJob = scope.launch {
                kotlinx.coroutines.delay(4_000L)
                finishOnce(false, "Google Play Store billing request timed out. Please try again.")
            }

            client.queryProductDetailsAsync(params) { res, productDetailsResult ->
                scope.launch {
                    timeoutJob.cancel()
                    val prod = productDetailsResult.productDetailsList.firstOrNull()
                    if (res.responseCode == BillingClient.BillingResponseCode.OK && prod != null) {
                        cachedProductDetails[productId] = prod
                        if (completed.compareAndSet(false, true)) {
                            launchProductFlow(activity, prod, null, onResult)
                        }
                    } else {
                        finishOnce(false, "Play Store item not found for '$productId'. Install from Play Store internal testing to purchase.")
                    }
                }
            }
            return
        }

        launchProductFlow(activity, details, null, onResult)
    }

    fun launchSubscription(activity: Activity, isYearly: Boolean, onResult: (Boolean, String) -> Unit) {
        pendingConsultantExpertId = null
        val client = billingClient
        if (client == null || !client.isReady || !_isBillingReady.value) {
            startConnection()
            onResult(false, "Google Play Store billing service is unavailable on this device.")
            return
        }

        val targetId = if (isYearly) SUB_PREMIUM_YEARLY_ALT else SUB_PREMIUM_MONTHLY_ALT
        val cached = cachedProductDetails[SUB_PREMIUM] ?: cachedProductDetails[targetId]
        if (cached != null) {
            startSubscriptionOfferFlow(activity, cached, isYearly, onResult)
            return
        }

        val completed = java.util.concurrent.atomic.AtomicBoolean(false)
        val finishOnce: (Boolean, String) -> Unit = { ok, msg ->
            if (completed.compareAndSet(false, true)) {
                onResult(ok, msg)
            }
        }

        val subsProducts = listOf(SUB_PREMIUM, targetId).map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build()
        val timeoutJob = scope.launch {
            kotlinx.coroutines.delay(4_000L)
            finishOnce(false, "Google Play Store subscription lookup timed out. Please try again.")
        }
        client.queryProductDetailsAsync(params) { res, productDetailsResult ->
            scope.launch {
                timeoutJob.cancel()
                productDetailsResult.productDetailsList.forEach { cachedProductDetails[it.productId] = it }
                val loaded = cachedProductDetails[SUB_PREMIUM] ?: cachedProductDetails[targetId]
                if (res.responseCode == BillingClient.BillingResponseCode.OK && loaded != null) {
                    if (completed.compareAndSet(false, true)) {
                        startSubscriptionOfferFlow(activity, loaded, isYearly, onResult)
                    }
                } else {
                    finishOnce(false, "Subscription details not loaded. Please ensure Play Store account is configured.")
                }
            }
        }
    }

    private fun startSubscriptionOfferFlow(
        activity: Activity,
        details: ProductDetails,
        isYearly: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        val targetBasePlan = if (isYearly) BASE_PLAN_YEARLY else BASE_PLAN_MONTHLY
        val selectedOffer = details.subscriptionOfferDetails?.find { it.basePlanId == targetBasePlan }
            ?: details.subscriptionOfferDetails?.firstOrNull()

        if (selectedOffer == null) {
            onResult(false, "Subscription base plan not found in Play Console.")
            return
        }

        launchProductFlow(activity, details, selectedOffer.offerToken, onResult)
    }

    private fun launchProductFlow(
        activity: Activity,
        details: ProductDetails,
        offerToken: String?,
        onResult: (Boolean, String) -> Unit
    ) {
        val client = billingClient ?: run {
            onResult(false, "Billing client not initialized.")
            return
        }
        val productParamBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (offerToken != null) {
            productParamBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamBuilder.build()))
            .build()

        pendingPurchaseCallback = onResult
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            pendingPurchaseCallback = null
            onResult(false, "Google Play purchase initiation failed (${result.responseCode}): ${result.debugMessage}")
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        val callback = pendingPurchaseCallback
        pendingPurchaseCallback = null
        val code = billingResult.responseCode
        if (code == BillingClient.BillingResponseCode.OK && purchases != null) {
            var grantedAny = false
            var pendingDetected = false
            purchases.forEach { purchase ->
                when (purchase.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> {
                        if (purchase.isSuspended) {
                            _billingNotice.value = "Subscription is suspended due to a Play Store payment issue."
                        } else {
                            handleSuccessfulPurchase(purchase)
                            grantedAny = true
                        }
                    }
                    Purchase.PurchaseState.PENDING -> {
                        pendingDetected = true
                        _billingNotice.value = "Payment is pending confirmation from Google Play. Entitlements will unlock automatically once settled."
                    }
                }
            }
            if (grantedAny) {
                callback?.invoke(true, "Purchase completed and verified with Google Play.")
            } else if (pendingDetected) {
                callback?.invoke(false, "Payment is pending settlement on Google Play.")
            } else {
                callback?.invoke(false, "Purchase state was not completed.")
            }
        } else if (code == BillingClient.BillingResponseCode.USER_CANCELED) {
            val msg = "Purchase cancelled by user."
            _billingNotice.value = msg
            callback?.invoke(false, msg)
        } else if (code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryPurchases { restored ->
                val msg = if (restored) {
                    "Item is already owned. Entitlements have been restored."
                } else {
                    "Item owned in Google Play; refreshing entitlements."
                }
                _billingNotice.value = msg
                callback?.invoke(restored, msg)
            }
        } else {
            val msg = "Google Play notice (code $code): ${billingResult.debugMessage.ifBlank { "Transaction incomplete." }}"
            if (BuildConfig.DEBUG) Log.w(TAG, msg)
            _billingNotice.value = msg
            callback?.invoke(false, msg)
        }
    }

    private fun handleSuccessfulPurchase(purchase: Purchase) {
        if (!evaluateSubscriptionEntitlementActive(purchase)) return

        acknowledgeIfNeeded(purchase)
        syncEntitlementWithBackend(purchase)

        purchase.products.forEach { prodId ->
            when (prodId) {
                PRODUCT_REMOVE_ADS -> {
                    _isAdFreePurchased.value = true
                }
                SUB_PREMIUM, SUB_PREMIUM_MONTHLY_ALT, SUB_PREMIUM_YEARLY_ALT -> {
                    _isPremiumActive.value = true
                }
                PRODUCT_CONSULT_RADHAKANT -> {
                    consumePurchase(purchase)
                    _purchasedConsultants.value = _purchasedConsultants.value + "exp-radhakant"
                }
                PRODUCT_CONSULT_MEENAKSHI -> {
                    consumePurchase(purchase)
                    _purchasedConsultants.value = _purchasedConsultants.value + "exp-meenakshi"
                }
                PRODUCT_CONSULT_SOMNATH -> {
                    consumePurchase(purchase)
                    _purchasedConsultants.value = _purchasedConsultants.value + "exp-somnath"
                }
                PRODUCT_CONSULT_DEVENDRA -> {
                    consumePurchase(purchase)
                    _purchasedConsultants.value = _purchasedConsultants.value + "exp-devendra"
                }
            }
        }
        _entitlementVerificationState.value = EntitlementVerificationState.VERIFIED_ACTIVE
    }

    private fun syncEntitlementWithBackend(purchase: Purchase) {
        val productId = purchase.products.firstOrNull() ?: return
        scope.launch(Dispatchers.IO) {
            try {
                val resp = ApiClient.apiService.verifyEntitlement(
                    EntitlementVerifyRequest(
                        platform = "android",
                        productId = productId,
                        purchaseToken = purchase.purchaseToken,
                        orderId = purchase.orderId,
                        isAcknowledged = purchase.isAcknowledged,
                        isAutoRenewing = purchase.isAutoRenewing
                    )
                )
                if (!resp.isSuccessful && BuildConfig.DEBUG) {
                    Log.w(TAG, "Backend entitlement sync returned HTTP ${resp.code()}")
                }
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    Log.w(TAG, "Backend entitlement sync unavailable: ${e.message}")
                }
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        val client = billingClient ?: return
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            client.acknowledgePurchase(params) { ackRes ->
                if (BuildConfig.DEBUG) Log.d(TAG, "Acknowledge result: ${ackRes.responseCode}")
            }
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val client = billingClient ?: return
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.consumeAsync(params) { consumeResult, _ ->
            if (BuildConfig.DEBUG) Log.d(TAG, "Consume result: ${consumeResult.responseCode}")
        }
    }

    fun clearNotice() {
        _billingNotice.value = null
    }

    // Debug-only preview helpers (strictly disabled in release builds)
    fun setAdFreeState(adFree: Boolean) {
        if (!BuildConfig.DEBUG) return
        _isAdFreePurchased.value = adFree
    }

    fun setPremiumState(premium: Boolean) {
        if (!BuildConfig.DEBUG) return
        _isPremiumActive.value = premium
    }
}
