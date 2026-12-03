package com.example.monetization

import android.content.Context

/** FOSS build: no ad network. */
object BannerAdDisplayManager {
    fun initialize(context: Context, onComplete: (() -> Unit)? = null) { onComplete?.invoke() }
}
