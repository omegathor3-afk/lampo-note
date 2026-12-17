/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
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

sealed class BillingState {
    object Idle : BillingState()
    object Loading : BillingState()
    object Available : BillingState()
    object Unavailable : BillingState()
    object Purchasing : BillingState()
    object Purchased : BillingState()
    data class Error(val message: String) : BillingState()
}

/**
 * Real production Google Play Billing Manager.
 * Connects to Google Play BillingClient, queries purchases on startup,
 * acknowledges non-consumable licenses, handles pending purchases,
 * and maintains reactive ad-free entitlement.
 */
object BillingManager : PurchasesUpdatedListener, BillingClientStateListener {

    private const val PREFS_NAME = "lampo_billing_cache"
    private const val KEY_CACHED_PERMANENT_AD_FREE = "cached_permanent_ad_free"

    private lateinit var appContext: Context
    private lateinit var prefs: SharedPreferences
    private var billingClient: BillingClient? = null

    private val _billingState = MutableStateFlow<BillingState>(BillingState.Idle)
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val _isPermanentlyAdFree = MutableStateFlow(false)
    val isPermanentlyAdFree: StateFlow<Boolean> = _isPermanentlyAdFree.asStateFlow()

    private var permanentProductDetails: ProductDetails? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var retryCount = 0

    fun init(context: Context) {
        appContext = context.applicationContext
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Read cached entitlement as fallback during offline startup
        _isPermanentlyAdFree.value = prefs.getBoolean(KEY_CACHED_PERMANENT_AD_FREE, false)

        val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .build()

        billingClient = BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(pendingPurchasesParams)
            .build()

        startConnection()
    }

    fun startConnection() {
        val client = billingClient
        if (client == null) {
            _billingState.value = BillingState.Unavailable
            return
        }
        try {
            _billingState.value = BillingState.Loading
            client.startConnection(this)
        } catch (_: Exception) {
            _billingState.value = BillingState.Unavailable
        }
    }

    override fun onBillingSetupFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            retryCount = 0
            queryPurchases()
            queryProductDetails()
        } else {
            permanentProductDetails = null
            if (!_isPermanentlyAdFree.value) {
                _billingState.value = BillingState.Unavailable
            }
        }
    }

    override fun onBillingServiceDisconnected() {
        if (retryCount < 3) {
            retryCount++
            mainHandler.postDelayed({ startConnection() }, 2000L * retryCount)
        } else {
            permanentProductDetails = null
            if (!_isPermanentlyAdFree.value) {
                _billingState.value = BillingState.Unavailable
            }
        }
    }

    /**
     * Queries existing active purchases from Google Play (Source of Truth).
     */
    fun queryPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(params) { billingResult, purchasesList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchases(purchasesList)
            }
        }
    }

    private fun queryProductDetails() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(MonetizationConfig.SKU_PERMANENT_REMOVE_ADS)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        client.queryProductDetailsAsync(params) { billingResult, queryProductDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                permanentProductDetails = queryProductDetailsList.firstOrNull()
                if (_billingState.value !is BillingState.Purchased && !_isPermanentlyAdFree.value) {
                    _billingState.value = if (permanentProductDetails != null) {
                        BillingState.Available
                    } else {
                        BillingState.Unavailable
                    }
                }
            } else if (_billingState.value !is BillingState.Purchased && !_isPermanentlyAdFree.value) {
                permanentProductDetails = null
                _billingState.value = BillingState.Unavailable
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processPurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.value = if (permanentProductDetails != null) BillingState.Available else BillingState.Unavailable
            }
            else -> {
                _billingState.value = if (billingResult.responseCode == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ||
                    billingResult.responseCode == BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE
                ) {
                    BillingState.Unavailable
                } else {
                    BillingState.Error(billingResult.debugMessage)
                }
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>, onVerifiedComplete: ((Boolean) -> Unit)? = null) {
        var foundAcknowledgedPurchase = false
        var pendingAcknowledgement = false

        for (purchase in purchases) {
            if (purchase.products.contains(MonetizationConfig.SKU_PERMANENT_REMOVE_ADS)) {
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    if (purchase.isAcknowledged) {
                        foundAcknowledgedPurchase = true
                    } else {
                        pendingAcknowledgement = true
                        acknowledgePurchase(purchase, onVerifiedComplete)
                    }
                }
            }
        }

        if (!pendingAcknowledgement) {
            updateAdFreeState(foundAcknowledgedPurchase)
            onVerifiedComplete?.invoke(foundAcknowledgedPurchase)
        }
    }

    private fun acknowledgePurchase(purchase: Purchase, onVerifiedComplete: ((Boolean) -> Unit)? = null) {
        val client = billingClient ?: run {
            onVerifiedComplete?.invoke(false)
            return
        }
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        client.acknowledgePurchase(params) { result ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                updateAdFreeState(true)
                onVerifiedComplete?.invoke(true)
            } else {
                _billingState.value = BillingState.Error(result.debugMessage)
                onVerifiedComplete?.invoke(false)
            }
        }
    }

    private fun updateAdFreeState(isPurchased: Boolean) {
        _isPermanentlyAdFree.value = isPurchased
        prefs.edit().putBoolean(KEY_CACHED_PERMANENT_AD_FREE, isPurchased).apply()
        _billingState.value = when {
            isPurchased -> BillingState.Purchased
            permanentProductDetails != null && billingClient?.isReady == true -> BillingState.Available
            else -> BillingState.Unavailable
        }
        MonetizationManager.restoreAndRefreshState()
    }

    /**
     * Launches the native Google Play purchase flow for "remove_ads_permanently".
     */
    fun launchPurchaseFlow(activity: Activity): Boolean {
        val client = billingClient
        if (client == null || !client.isReady) {
            startConnection()
            return false
        }
        val details = permanentProductDetails ?: run {
            queryProductDetails()
            return false
        }

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
                .build()
        )

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        _billingState.value = BillingState.Purchasing
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingState.value = BillingState.Error(result.debugMessage)
            return false
        }
        return true
    }

    /**
     * Restores real purchases directly from Google Play Billing (never grants local fallbacks).
     */
    fun restorePurchases(onResult: (restored: Boolean, billingUnavailable: Boolean) -> Unit) {
        val client = billingClient
        if (client == null || !client.isReady) {
            startConnection()
            mainHandler.post { onResult(false, true) }
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(params) { billingResult, purchasesList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchases(purchasesList) { verified ->
                    mainHandler.post { onResult(verified, false) }
                }
            } else {
                mainHandler.post { onResult(false, true) }
            }
        }
    }
}
