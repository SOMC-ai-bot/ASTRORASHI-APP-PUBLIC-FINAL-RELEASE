package com.astronex.app.ads

import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.astronex.app.BuildConfig
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.*
import java.time.LocalDate

/**
 * Native AdMob & UMP Ads Manager for AstroRashi (com.astronex.app).
 * Exact parity with original AdMobConfig / AdFrequencyManager:
 * - Interstitial cooldown: 5 minutes (300,000ms)
 * - Interstitial daily cap: 3 per calendar day (midnight reset)
 * - Grace windows: 30s post-launch, 60s post-auth transition
 * - Protected flow lock & excluded screens (ai, consultants, subscription, profile, auth, charts)
 * - Banner-eligible screens: reports, report_viewer, tools, learn, panchang
 * - UMP consent gating before MobileAds initialization & Privacy Options re-entry
 * - Complete exclusion for Ad-Free and Premium users
 */
object AdsManager {
    private const val TAG = "AdsManager"

    // Production AdMob Ad Unit IDs (used in release builds)
    const val PROD_BANNER_ID = "ca-app-pub-3952656538471200/9493674491"
    const val PROD_INTERSTITIAL_ID = "ca-app-pub-3952656538471200/8344244358"

    // Official Google Test Ad Units (used in debug builds to prevent invalid traffic)
    const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

    val BANNER_AD_UNIT_ID: String
        get() = if (BuildConfig.DEBUG) TEST_BANNER_ID else PROD_BANNER_ID

    val INTERSTITIAL_AD_UNIT_ID: String
        get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID

    const val COOLDOWN_MILLIS = 300_000L // 5 minutes between interstitials
    const val MAX_DAILY_INTERSTITIALS = 3
    const val POST_LAUNCH_GRACE_PERIOD_MS = 30_000L
    const val POST_AUTH_GRACE_PERIOD_MS = 60_000L

    val EXCLUDED_SCREENS = setOf("ai", "consultants", "subscription", "profile", "auth", "charts")
    val BANNER_EXCLUDED_SCREENS = setOf("profile", "subscription", "auth")

    private var isInitialized = false
    private var isConsentObtained = false
    private var canRequestAdsFlag = false
    private var interstitialAd: InterstitialAd? = null
    private var aiChatInterstitialAd: InterstitialAd? = null
    private var isAiChatAdLoading = false

    private var appLaunchTimeMillis = 0L
    private var lastAuthTransitionMillis = 0L
    private var lastInterstitialTime = 0L
    private var dailyInterstitialCount = 0
    private var lastDailyResetDate = ""
    private var isProtectedFlowActive = false

    internal fun defaultTodayDate(): String = try {
        LocalDate.now().toString()
    } catch (_: Exception) {
        "2026-12-09"
    }

    fun markAppLaunch(nowMillis: Long = System.currentTimeMillis()) {
        appLaunchTimeMillis = nowMillis
    }

    fun recordAuthTransition(nowMillis: Long = System.currentTimeMillis()) {
        lastAuthTransitionMillis = nowMillis
    }

    fun setProtectedFlow(active: Boolean) {
        isProtectedFlowActive = active
    }

    fun isBannerAllowedOnScreen(screenId: String?): Boolean {
        if (screenId == null) return true
        return screenId.lowercase() !in BANNER_EXCLUDED_SCREENS
    }

    fun canRequestAds(): Boolean = canRequestAdsFlag

    internal fun resetForTest(launchMillis: Long = 0L) {
        appLaunchTimeMillis = launchMillis
        lastAuthTransitionMillis = 0L
        lastInterstitialTime = 0L
        dailyInterstitialCount = 0
        lastDailyResetDate = ""
        isProtectedFlowActive = false
    }

    internal fun ensureDailyCounterReset(today: String = defaultTodayDate()) {
        if (lastDailyResetDate != today) {
            lastDailyResetDate = today
            dailyInterstitialCount = 0
        }
    }

    internal fun getDailyInterstitialCount(): Int = dailyInterstitialCount

    internal fun recordInterstitialShownForTest(
        nowMillis: Long = System.currentTimeMillis(),
        today: String = defaultTodayDate()
    ) {
        ensureDailyCounterReset(today)
        lastInterstitialTime = nowMillis
        dailyInterstitialCount++
    }

    internal fun canShowInterstitialNow(
        isAdFreeOrPremium: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
        today: String = defaultTodayDate(),
        screenId: String? = null
    ): Boolean {
        if (isAdFreeOrPremium) return false
        if (isProtectedFlowActive) return false
        if (screenId != null && screenId.lowercase() in EXCLUDED_SCREENS) return false
        if (appLaunchTimeMillis > 0L && (nowMillis - appLaunchTimeMillis) < POST_LAUNCH_GRACE_PERIOD_MS) return false
        if (lastAuthTransitionMillis > 0L && (nowMillis - lastAuthTransitionMillis) < POST_AUTH_GRACE_PERIOD_MS) return false
        ensureDailyCounterReset(today)
        if (lastInterstitialTime > 0L && (nowMillis - lastInterstitialTime) < COOLDOWN_MILLIS) return false
        if (dailyInterstitialCount >= MAX_DAILY_INTERSTITIALS) return false
        return true
    }

    fun initialize(context: Context, onComplete: (() -> Unit)? = null) {
        if (isInitialized) {
            onComplete?.invoke()
            return
        }
        if (!canRequestAdsFlag && !BuildConfig.DEBUG) {
            onComplete?.invoke()
            return
        }

        try {
            MobileAds.initialize(context) { status ->
                if (BuildConfig.DEBUG) Log.d(TAG, "MobileAds initialized: $status")
                isInitialized = true
                if (canRequestAdsFlag) {
                    loadInterstitial(context)
                }
                if (canRequestAdsFlag || BuildConfig.DEBUG) {
                    loadAiChatInterstitial(context)
                }
                onComplete?.invoke()
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "MobileAds init exception (safe fallback): ${e.message}")
            onComplete?.invoke()
        }
    }

    fun requestUmpConsent(activity: Activity, onConsentReady: () -> Unit) {
        if (isConsentObtained) {
            onConsentReady()
            return
        }
        try {
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()

            val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null && BuildConfig.DEBUG) {
                            Log.w(TAG, "UMP consent form error: ${formError.message}")
                        }
                        canRequestAdsFlag = consentInformation.canRequestAds()
                        isConsentObtained = true
                        onConsentReady()
                    }
                },
                { requestConsentError ->
                    if (BuildConfig.DEBUG) {
                        Log.w(TAG, "UMP consent request failed: ${requestConsentError.message}")
                    }
                    canRequestAdsFlag = consentInformation.canRequestAds()
                    isConsentObtained = true
                    onConsentReady()
                }
            )
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "UMP setup skipped: ${e.message}")
            canRequestAdsFlag = false
            onConsentReady()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onResult: (String) -> Unit) {
        try {
            val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
            if (consentInformation.privacyOptionsRequirementStatus != ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
                onResult("Privacy options form is not currently required in your region; use Cookie Choices above for in-app analytics preferences.")
                return
            }
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                canRequestAdsFlag = consentInformation.canRequestAds()
                if (formError != null) {
                    onResult("Unable to open ad privacy form: ${formError.message}")
                } else {
                    onResult("Ad consent privacy preferences updated.")
                }
            }
        } catch (e: Exception) {
            onResult("UMP privacy options unavailable on this device: ${e.localizedMessage}")
        }
    }

    fun loadInterstitial(context: Context) {
        if (interstitialAd != null) return
        if (!canRequestAdsFlag) return
        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        if (BuildConfig.DEBUG) Log.d(TAG, "Interstitial loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        if (BuildConfig.DEBUG) Log.w(TAG, "Interstitial failed to load: ${error.message}")
                    }
                }
            )
        } catch (_: Exception) {
        }
    }

    fun showInterstitialIfAllowed(
        context: Context,
        isAdFreeOrPremium: Boolean,
        screenId: String? = null,
        onDismiss: () -> Unit = {}
    ) {
        val activity = context as? Activity
        if (activity == null) {
            onDismiss()
            return
        }
        showInterstitialIfAllowed(activity, isAdFreeOrPremium, screenId, onDismiss)
    }

    fun showInterstitialIfAllowed(
        activity: Activity,
        isAdFreeOrPremium: Boolean,
        screenId: String? = null,
        onDismiss: () -> Unit = {}
    ) {
        if (!canShowInterstitialNow(isAdFreeOrPremium, screenId = screenId)) {
            onDismiss()
            return
        }

        val ad = interstitialAd
        if (ad != null && canRequestAdsFlag) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    ensureDailyCounterReset()
                    lastInterstitialTime = System.currentTimeMillis()
                    dailyInterstitialCount++
                    loadInterstitial(activity)
                    onDismiss()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    interstitialAd = null
                    loadInterstitial(activity)
                    onDismiss()
                }
            }
            ad.show(activity)
        } else {
            loadInterstitial(activity)
            onDismiss()
        }
    }

    /**
     * AI Chat Send button interstitial policy:
     * - Shown every time a free or non-logged-in user clicks Send in AI Chat ("ai").
     * - Never shown to Premium/VIP or Ad-Free users.
     * - Never applied to Expert Consultation Chat ("consultants") or other screens.
     */
    fun canShowAiChatSendInterstitial(
        isAdFreeOrPremium: Boolean,
        screenId: String = "ai"
    ): Boolean {
        if (isAdFreeOrPremium) return false
        if (!screenId.equals("ai", ignoreCase = true)) return false
        if (isProtectedFlowActive) return false
        return true
    }

    fun loadAiChatInterstitial(context: Context) {
        if (aiChatInterstitialAd != null || isAiChatAdLoading) return
        if (!canRequestAdsFlag && !BuildConfig.DEBUG) return
        isAiChatAdLoading = true
        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isAiChatAdLoading = false
                        aiChatInterstitialAd = ad
                        if (BuildConfig.DEBUG) Log.d(TAG, "AI Chat Send Interstitial loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isAiChatAdLoading = false
                        aiChatInterstitialAd = null
                        if (BuildConfig.DEBUG) Log.w(TAG, "AI Chat Send Interstitial failed to load: ${error.message}")
                    }
                }
            )
        } catch (_: Exception) {
            isAiChatAdLoading = false
        }
    }

    fun showAiChatSendInterstitial(
        context: Context,
        isAdFreeOrPremium: Boolean,
        screenId: String = "ai",
        onShowFallbackOverlay: () -> Unit = {},
        onDismiss: () -> Unit = {}
    ) {
        if (!canShowAiChatSendInterstitial(isAdFreeOrPremium = isAdFreeOrPremium, screenId = screenId)) {
            onDismiss()
            return
        }
        val activity = context as? Activity
        if (activity == null) {
            onDismiss()
            return
        }

        val ad = aiChatInterstitialAd ?: interstitialAd
        if (ad != null && (canRequestAdsFlag || BuildConfig.DEBUG)) {
            if (ad === aiChatInterstitialAd) {
                aiChatInterstitialAd = null
            } else {
                interstitialAd = null
            }
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadAiChatInterstitial(activity)
                    onDismiss()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    loadAiChatInterstitial(activity)
                    onShowFallbackOverlay()
                }
            }
            ad.show(activity)
        } else {
            loadAiChatInterstitial(activity)
            onShowFallbackOverlay()
        }
    }
}

@Composable
fun InlineAdaptiveBanner(
    isAdFreeOrPremium: Boolean,
    modifier: Modifier = Modifier,
    screenId: String? = null,
    testTag: String = "inline_adaptive_banner"
) {
    if (isAdFreeOrPremium || LocalInspectionMode.current || !AdsManager.isBannerAllowedOnScreen(screenId)) {
        return
    }

    val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (isRobolectric) {
            Text(
                text = "Ad Space • Upgrade to Premium",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else if (AdsManager.canRequestAds()) {
            var adViewRef by remember { mutableStateOf<AdView?>(null) }

            DisposableEffect(Unit) {
                onDispose {
                    adViewRef?.destroy()
                    adViewRef = null
                }
            }

            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { context ->
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = AdsManager.BANNER_AD_UNIT_ID
                        loadAd(AdRequest.Builder().build())
                        adViewRef = this
                    }
                }
            )
        } else {
            Text(
                text = "Upgrade to Premium for Ad-Free",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
