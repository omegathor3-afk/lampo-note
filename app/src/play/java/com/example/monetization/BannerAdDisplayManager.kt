package com.example.monetization

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.LocalAppTheme
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * BannerAdDisplayManager is the central controller for Google Mobile Ads (AdMob) banner display.
 * It manages:
 * - SDK initialization and readiness verification
 * - App ID verification
 * - Banner lifecycle binding (resume, pause, destroy)
 * - Safe fallback and error recovery
 * - User ad-free access enforcement
 */
object BannerAdDisplayManager {

    private const val TAG = "BannerAdDisplayManager"

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _lastAdLoadError = MutableStateFlow<String?>(null)
    val lastAdLoadError: StateFlow<String?> = _lastAdLoadError.asStateFlow()

    /**
     * Initializes Google Mobile Ads SDK with optimized settings for banner display.
     */
    fun initialize(context: Context, onComplete: (() -> Unit)? = null) {
        if (_isInitialized.value) {
            onComplete?.invoke()
            return
        }

        try {
            // Nothing above a general audience. The app has no age gate and no
            // adult content, so an ad that needs one has no business here: the
            // rating cap is set in code rather than left to the account's
            // defaults, which is the only part of this the app can guarantee.
            val requestConfig = RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
            MobileAds.setRequestConfiguration(requestConfig)

            MobileAds.initialize(context.applicationContext) { status ->
                _isInitialized.value = true
                Log.d(TAG, "AdMob MobileAds initialized successfully: ${status.adapterStatusMap.keys}")
                onComplete?.invoke()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MobileAds", e)
            _lastAdLoadError.value = e.message
        }
    }

    /**
     * Builds a standard AdRequest with non-personalized ad extras if applicable.
     */
    fun buildAdRequest(): AdRequest {
        val extras = Bundle().apply {
            // Set npa=1 for non-personalized fallback if needed
            putString("npa", "0")
        }
        return AdRequest.Builder()
            .addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            .build()
    }

    /**
     * BannerAdView Composable
     * Automatically coordinates lifecycle (resume, pause, destroy), adheres to ad-free status,
     * and shows a calm, non-disruptive placeholder while loading or in preview mode.
     */
    @Composable
    fun BannerAdView(
        modifier: Modifier = Modifier,
        adSize: AdSize? = null,
        adUnitId: String = AdMobConstants.bannerUnitId
    ) {
        val monetizationState by MonetizationManager.state.collectAsState()
        val appTheme = LocalAppTheme.current
        val isPreview = LocalInspectionMode.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val context = LocalContext.current
        val density = LocalDensity.current

        // Ad-free if premium, if an ad-earned pass is open, or if an achievement
        // opened one. AdFreeGate is the single answer both flavors ask.
        if (AdFreeGate.isAdFree(context, monetizationState.isAdFree)) {
            return
        }

        var adLoaded by remember { mutableStateOf(false) }
        var adFailed by remember { mutableStateOf(false) }
        var adViewInstance by remember { mutableStateOf<AdView?>(null) }

        // Bind lifecycle to pause/resume/destroy adView
        DisposableEffect(lifecycleOwner, adViewInstance) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> adViewInstance?.resume()
                    Lifecycle.Event.ON_PAUSE -> adViewInstance?.pause()
                    Lifecycle.Event.ON_DESTROY -> adViewInstance?.destroy()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                adViewInstance?.destroy()
            }
        }

        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .testTag("home_admob_banner"),
            contentAlignment = Alignment.Center
        ) {
            val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
            val resolvedAdSize = adSize ?: remember(context, adWidthDp) {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
            }
            val bannerHeightDp = remember(resolvedAdSize, context, density) {
                val px = resolvedAdSize.getHeightInPixels(context)
                if (px > 0) with(density) { px.toDp() }.coerceAtLeast(50.dp) else 50.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (adLoaded || isPreview) bannerHeightDp else 0.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(appTheme.cardColor.copy(alpha = 0.45f))
                    .border(0.5.dp, appTheme.primaryColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isPreview) {
                    Text(
                        text = "Google AdMob Adaptive Banner (Preview)",
                        color = appTheme.textMutedColor,
                        fontSize = 11.sp
                    )
                } else {
                    key(adUnitId, resolvedAdSize) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(bannerHeightDp),
                            factory = { viewContext ->
                                AdView(viewContext).apply {
                                    setAdSize(resolvedAdSize)
                                    this.adUnitId = adUnitId
                                    this.adListener = object : AdListener() {
                                        override fun onAdLoaded() {
                                            super.onAdLoaded()
                                            adLoaded = true
                                            adFailed = false
                                            _lastAdLoadError.value = null
                                            Log.d(TAG, "Adaptive banner ad loaded successfully")
                                        }

                                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                            super.onAdFailedToLoad(loadAdError)
                                            adLoaded = false
                                            adFailed = true
                                            _lastAdLoadError.value = loadAdError.message
                                            Log.w(TAG, "Adaptive banner ad failed to load: ${loadAdError.code} - ${loadAdError.message}")
                                        }

                                        override fun onAdOpened() {
                                            super.onAdOpened()
                                            Log.d(TAG, "Banner ad opened")
                                        }

                                        override fun onAdClicked() {
                                            super.onAdClicked()
                                            Log.d(TAG, "Banner ad clicked")
                                        }

                                        override fun onAdClosed() {
                                            super.onAdClosed()
                                            Log.d(TAG, "Banner ad closed")
                                        }
                                    }
                                    adViewInstance = this
                                    loadAd(buildAdRequest())
                                }
                            },
                            update = {
                                adViewInstance = it
                            }
                        )
                    }

                }
            }
        }
    }
}
