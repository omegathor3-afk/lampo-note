/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.content.Context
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

/** FOSS build: no billing. Everything is free and ad free. */
object BillingManager {
    val billingState: StateFlow<BillingState> = MutableStateFlow<BillingState>(BillingState.Unavailable).asStateFlow()
    val isPermanentlyAdFree: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()
    fun init(context: Context) {}
    fun launchPurchaseFlow(activity: Activity): Boolean = false
    fun restorePurchases(onResult: (restored: Boolean, billingUnavailable: Boolean) -> Unit) { onResult(true, false) }
}
