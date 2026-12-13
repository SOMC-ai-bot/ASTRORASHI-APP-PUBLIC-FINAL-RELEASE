package com.astronex.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.BuildConfig
import com.astronex.app.billing.PlayBillingManager
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.theme.*

/**
 * Exact native Compose implementation of components/subscription/SubscriptionScreen.tsx.
 * Features:
 * - "Manage Your Celestial Membership" heading with status capsule & Billing/Receipts modal
 * - "Remove All Ads Forever" one-time Google Play In-App Purchase card (₹149)
 * - Monthly vs Yearly billing cycle selector pill with "BEST VALUE" badge
 * - Free Plan vs Premium Celestial Membership comparison cards with detailed feature bullets
 * - Authentic Google Play Billing v7/v9 integration with live catalog pricing
 * - Separate isAdFree vs isPremium entitlements (Remove Ads does not grant premium reports)
 * - Restore Purchases with truthful status feedback (never fake success)
 */
@Composable
fun SubscriptionScreen(
    user: UserProfile,
    viewModel: AstroRashiViewModel,
    onNavigateTab: (NavTab) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val billingManager = remember { PlayBillingManager.getInstance(context) }

    val isBillingReady by billingManager.isBillingReady.collectAsState()
    val playRemoveAdsPrice by billingManager.removeAdsPrice.collectAsState()
    val playMonthlyPrice by billingManager.monthlyPrice.collectAsState()
    val playYearlyPrice by billingManager.yearlyPrice.collectAsState()
    val playBillingNotice by billingManager.billingNotice.collectAsState()

    var billingCycle by remember { mutableStateOf("monthly") } // "monthly" | "yearly"
    var isPurchasingRemoveAds by remember { mutableStateOf(false) }
    var isPurchasingSub by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var isManageModalOpen by remember { mutableStateOf(false) }

    var successBanner by remember { mutableStateOf<String?>(null) }
    var infoBanner by remember { mutableStateOf<String?>(null) }
    var errorBanner by remember { mutableStateOf<String?>(null) }

    val hasAdFree = user.isAdFree || user.isPremium
    val adFreePurchased = user.isAdFree

    val statusBadgeText = when {
        user.isPremium -> "PRO MEMBER"
        hasAdFree -> "AD-FREE ACTIVE"
        else -> "FREE TIER ACTIVE"
    }

    val currentPlanLabel = when {
        user.isPremium -> "Pro Astrologer Member (Zero Ads)"
        hasAdFree -> "Free Tier • Ads Permanently Removed"
        else -> "Free Standard Tier"
    }

    // Connect Play Billing & synchronize verified entitlements on screen launch
    val playPremiumActive by billingManager.isPremiumActive.collectAsState()
    val playAdFreeActive by billingManager.isAdFreePurchased.collectAsState()

    LaunchedEffect(Unit) {
        billingManager.startConnection {
            billingManager.queryCatalog()
            billingManager.queryPurchases()
        }
    }

    LaunchedEffect(playPremiumActive, playAdFreeActive, isBillingReady) {
        if (isBillingReady) {
            viewModel.syncEntitlementsFromBilling(
                isPremium = playPremiumActive,
                isAdFree = playAdFreeActive
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("subscription_screen"),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Success Banner
        if (successBanner != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x3310B981))
                    .border(1.dp, Color(0xFF10B981), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                    Text(text = successBanner!!, color = Color(0xFF34D399), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Info / Notice Banner
        if (infoBanner != null || playBillingNotice != null) {
            val noticeText = infoBanner ?: playBillingNotice
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x223B82F6))
                    .border(1.dp, Color(0x733B82F6), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
                        Text(text = noticeText ?: "", color = Color(0xFF93C5FD), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Dismiss",
                        color = Color(0xFF93C5FD),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            infoBanner = null
                            billingManager.clearNotice()
                        }
                    )
                }
            }
        }

        // Error Banner
        if (errorBanner != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x33EF4444))
                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                        Text(text = errorBanner!!, color = Color(0xFFFCA5A5), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Dismiss",
                        color = Color(0xFFFCA5A5),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { errorBanner = null }
                    )
                }
            }
        }

        // 1. Header Banner: "Manage Your Celestial Membership"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x667C3AED),
                            Color(0xFA0E091C)
                        ),
                        radius = 800f
                    )
                )
                .border(1.dp, Color(0x59A855F7), RoundedCornerShape(18.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (hasAdFree) MysticGold.copy(alpha = 0.2f) else Color(0x33FFFFFF))
                        .border(1.dp, if (hasAdFree) MysticGold else Color(0x44FFFFFF), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = statusBadgeText, color = if (hasAdFree) MysticGold else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (user.email.isNotBlank()) {
                    Text(text = "Account: ${user.email}", color = Color(0xFFDDD6FE), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Text(
                text = appT("store.title"),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontSerif
            )

            Text(
                text = "Go completely ad-free with a one-time Remove Ads pass, or unlock all 33+ certified tools, reports, and unlimited AI consultations with Premium.",
                color = Color(0xFFA79BBF),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // Current Status Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xD9080512))
                    .border(if (hasAdFree) 1.5.dp else 1.dp, if (hasAdFree) Color(0xFF10B981) else Color(0x4DA855F7), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = if (hasAdFree) MysticGold else Color(0xFF71648A), modifier = Modifier.size(16.dp))
                Text(text = "Current Plan: $currentPlanLabel", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Text(
                    text = "Billing & Receipts",
                    color = Color(0xFFC084FC),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { isManageModalOpen = true }
                        .testTag("billing_receipts_button")
                )

                if (user.isPremium && BuildConfig.DEBUG) {
                    Text(
                        text = "Reset Free",
                        color = Color(0xFFF87171),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            viewModel.setUserPremium(false)
                            billingManager.setPremiumState(false)
                            successBanner = "Switched to Free Tier. Premium benefits cleared."
                        }
                    )
                }
            }
        }

        // 2. Remove All Ads Forever Card (One-Time In-App Purchase)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xF00E182A),
                            Color(0xF50F0C1C)
                        )
                    )
                )
                .border(
                    1.5.dp,
                    if (adFreePurchased) Color(0x8C10B981) else Color(0x6638BDF8),
                    RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
                .testTag("remove_ads_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (adFreePurchased) Color(0x2910B981) else Color(0x2438BDF8))
                            .border(1.dp, if (adFreePurchased) Color(0x6610B981) else Color(0x5938BDF8), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = if (adFreePurchased) Color(0xFF34D399) else Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = appT("store.remove_ads_title"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (adFreePurchased) Color(0x3310B981) else MysticGold.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (adFreePurchased) "PURCHASED" else "ONE-TIME IN-APP PURCHASE",
                                    color = if (adFreePurchased) Color(0xFF34D399) else MysticGold,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Pay once via Google Play to permanently remove all Interstitial and Inline Adaptive Banner advertisements while keeping your Free tools. (Already included free with any Premium subscription.)",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = playRemoveAdsPrice, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text(text = "One-time • Lifetime", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }

                when {
                    user.isPremium -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x33FFFFFF))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = "Included in Premium", color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    adFreePurchased -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x2910B981))
                                .border(1.dp, Color(0xFF10B981), RoundedCornerShape(10.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = "✓ Ads Permanently Removed", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Button(
                            onClick = {
                                if (activity != null) {
                                    isPurchasingRemoveAds = true
                                    errorBanner = null
                                    billingManager.launchRemoveAdsPurchase(activity) { success, msg ->
                                        isPurchasingRemoveAds = false
                                        if (success) {
                                            viewModel.setUserAdFree(true)
                                            successBanner = "All advertisements permanently removed! Your account is now Ad-Free."
                                        } else {
                                            errorBanner = msg
                                        }
                                    }
                                } else {
                                    errorBanner = "Activity reference not available for Play Billing flow."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("buy_button_astrorashi_remove_ads")
                        ) {
                            Text(
                                text = if (isPurchasingRemoveAds) "Connecting Play Store..." else "Remove Ads ($playRemoveAdsPrice)",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Billing Cycle Toggle Pill (Monthly vs Yearly)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xF20F0C1C))
                    .border(1.5.dp, Color(0x59F59E0B), RoundedCornerShape(999.dp))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (billingCycle == "monthly") AstroPrimary else Color.Transparent)
                        .clickable { billingCycle = "monthly" }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("billing_interval_monthly")
                ) {
                    Text(
                        text = appT("store.monthly"),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (billingCycle == "monthly") FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (billingCycle == "yearly") Color(0xFF10B981) else Color.Transparent)
                        .clickable { billingCycle = "yearly" }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("billing_interval_yearly")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${appT("store.yearly")} (Save 30%)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (billingCycle == "yearly") FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x4D000000))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BEST VALUE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Text(
                text = if (billingCycle == "yearly")
                    "Yearly billing: Premium $playYearlyPrice/yr (Save 30%)"
                else
                    "Monthly billing: Premium $playMonthlyPrice/mo (Flexible cancel anytime)",
                color = Color(0xFFCBD5E1),
                fontSize = 11.5.sp
            )
        }

        // 4. Free vs Premium Plan Cards
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 640.dp
            if (isCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PlanCard(
                        title = appT("store.free_plan"),
                        subtitle = "Begin your cosmic journey",
                        price = "₹0",
                        cadence = if (billingCycle == "yearly") "/year" else "/month",
                        isPopular = false,
                        isCurrent = !user.isPremium,
                        features = listOf(
                            "Daily Horoscope & Panchang Summary",
                            "Basic Zodiac Insights & Energy",
                            "Weekly Cosmic Forecast",
                            "Community Discussions Access",
                            "Basic Birth Chart (Sun, Moon, Rising)",
                            "AstroRashi Specialist Access (1 Mode only)",
                            "15 Minutes consultation session limit ONLY AFTER THAT NO ACCESS",
                            "Life Insights & Cosmic Blueprint ACCESS ONLY",
                            "Only 2 Astrology Tools accessible (Others locked)",
                            "Only 2 Reports download accessible"
                        ),
                        buttonText = if (!user.isPremium) "Current Active Plan" else if (BuildConfig.DEBUG) "Switch to Free" else "Manage in Play Store",
                        buttonEnabled = user.isPremium,
                        onButtonClick = {
                            if (BuildConfig.DEBUG) {
                                viewModel.setUserPremium(false)
                                billingManager.setPremiumState(false)
                                successBanner = "Switched to Free Tier successfully."
                            } else {
                                isManageModalOpen = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    PlanCard(
                        title = appT("store.premium_plan"),
                        subtitle = "Everything unlimited available features ($playMonthlyPrice/mo or $playYearlyPrice/yr)",
                        price = if (billingCycle == "yearly") playYearlyPrice else playMonthlyPrice,
                        cadence = if (billingCycle == "yearly") "/year" else "/month",
                        isPopular = true,
                        isCurrent = user.isPremium,
                        badge = "Ultimate VIP",
                        features = listOf(
                            "100% Ad-Free Experience (Zero Banners & Interstitials)",
                            "Everything Unlimited & 100% Accessible (No Restrictions)",
                            "Unlimited Astrologer Chat & All Specialist Modes",
                            "Advanced Sidereal & Tropical Natal Suite",
                            "Full Transit Analysis & Sade Sati Tracker",
                            "Career & Financial Cycles Astrology",
                            "Family Chart Multi-Profile Support",
                            "Full Birth Chart Dossier PDF Direct Download",
                            "Kundli Match with Ashtakoot 36-Point Analysis",
                            "All 33+ Calculators & Astrology Tools Unlocked",
                            "All 10 In-Depth Certified Reports Unlocked",
                            "VIP Priority Support & Early Feature Access"
                        ),
                        buttonText = if (user.isPremium) "VIP Membership Active" else "Subscribe ($playMonthlyPrice/mo)",
                        buttonEnabled = !user.isPremium,
                        onButtonClick = {
                            if (activity != null) {
                                isPurchasingSub = true
                                errorBanner = null
                                billingManager.launchSubscription(activity, billingCycle == "yearly") { success, msg ->
                                    isPurchasingSub = false
                                    if (success) {
                                        viewModel.setUserPremium(true)
                                        successBanner = "Congratulations! Your Premium Celestial Membership is now active."
                                    } else {
                                        errorBanner = msg
                                    }
                                }
                            } else {
                                errorBanner = "Activity reference not available for Play Billing flow."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PlanCard(
                        title = appT("store.free_plan"),
                        subtitle = "Begin your cosmic journey",
                        price = "₹0",
                        cadence = if (billingCycle == "yearly") "/year" else "/month",
                        isPopular = false,
                        isCurrent = !user.isPremium,
                        features = listOf(
                            "Daily Horoscope & Panchang Summary",
                            "Basic Zodiac Insights & Energy",
                            "Weekly Cosmic Forecast",
                            "Community Discussions Access",
                            "Basic Birth Chart (Sun, Moon, Rising)",
                            "AstroRashi Specialist Access (1 Mode only)",
                            "15 Minutes consultation session limit ONLY AFTER THAT NO ACCESS",
                            "Life Insights & Cosmic Blueprint ACCESS ONLY",
                            "Only 2 Astrology Tools accessible (Others locked)",
                            "Only 2 Reports download accessible"
                        ),
                        buttonText = if (!user.isPremium) "Current Active Plan" else if (BuildConfig.DEBUG) "Switch to Free" else "Manage in Play Store",
                        buttonEnabled = user.isPremium,
                        onButtonClick = {
                            if (BuildConfig.DEBUG) {
                                viewModel.setUserPremium(false)
                                billingManager.setPremiumState(false)
                                successBanner = "Switched to Free Tier successfully."
                            } else {
                                isManageModalOpen = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )

                    PlanCard(
                        title = appT("store.premium_plan"),
                        subtitle = "Everything unlimited available features ($playMonthlyPrice/mo or $playYearlyPrice/yr)",
                        price = if (billingCycle == "yearly") playYearlyPrice else playMonthlyPrice,
                        cadence = if (billingCycle == "yearly") "/year" else "/month",
                        isPopular = true,
                        isCurrent = user.isPremium,
                        badge = "Ultimate VIP",
                        features = listOf(
                            "100% Ad-Free Experience (Zero Banners & Interstitials)",
                            "Everything Unlimited & 100% Accessible (No Restrictions)",
                            "Unlimited Astrologer Chat & All Specialist Modes",
                            "Advanced Sidereal & Tropical Natal Suite",
                            "Full Transit Analysis & Sade Sati Tracker",
                            "Career & Financial Cycles Astrology",
                            "Family Chart Multi-Profile Support",
                            "Full Birth Chart Dossier PDF Direct Download",
                            "Kundli Match with Ashtakoot 36-Point Analysis",
                            "All 33+ Calculators & Astrology Tools Unlocked",
                            "All 10 In-Depth Certified Reports Unlocked",
                            "VIP Priority Support & Early Feature Access"
                        ),
                        buttonText = if (user.isPremium) "VIP Membership Active" else "Subscribe ($playMonthlyPrice/mo)",
                        buttonEnabled = !user.isPremium,
                        onButtonClick = {
                            if (activity != null) {
                                isPurchasingSub = true
                                errorBanner = null
                                billingManager.launchSubscription(activity, billingCycle == "yearly") { success, msg ->
                                    isPurchasingSub = false
                                    if (success) {
                                        viewModel.setUserPremium(true)
                                        successBanner = "Congratulations! Your Premium Celestial Membership is now active."
                                    } else {
                                        errorBanner = msg
                                    }
                                }
                            } else {
                                errorBanner = "Activity reference not available for Play Billing flow."
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Restore Purchases Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                    .clickable {
                        isRestoring = true
                        infoBanner = null
                        errorBanner = null
                        billingManager.queryPurchases { found ->
                            isRestoring = false
                            if (found) {
                                val isPrem = billingManager.isPremiumActive.value
                                val isAdF = billingManager.isAdFreePurchased.value
                                if (isPrem) viewModel.setUserPremium(true)
                                if (isAdF) viewModel.setUserAdFree(true)
                                successBanner = "Google Play purchases restored! Your active entitlements are now enabled."
                            } else {
                                infoBanner = "No active Google Play subscriptions or Remove Ads purchases were found for this account."
                            }
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .testTag("restore_purchases_button")
            ) {
                Text(
                    text = if (isRestoring) "Querying Google Play..." else appT("store.restore_purchases"),
                    color = AstroTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Manage Subscription Modal
    if (isManageModalOpen) {
        Dialog(
            onDismissRequest = { isManageModalOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable { isManageModalOpen = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .widthIn(max = 480.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF131418))
                        .border(1.dp, AstroBorder, RoundedCornerShape(18.dp))
                        .clickable(enabled = false) {}
                        .padding(24.dp)
                        .testTag("billing_receipts_modal"),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Google Play Billing & Receipts", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AstroTextSecondary,
                            modifier = Modifier
                                .clickable { isManageModalOpen = false }
                                .testTag("close_billing_receipts_modal")
                        )
                    }

                    HorizontalDivider(color = AstroBorder)

                    Text(text = "Current Status: $currentPlanLabel", color = AstroPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Google Play manages all recurring billing, receipts, payment methods, and cancellations securely on Google servers. To cancel or modify your plan, visit Google Play Store -> Payments & Subscriptions.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )

                    Button(
                        onClick = {
                            try {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/account/subscriptions?package=${context.packageName}")
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Google Play Subscriptions", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { isManageModalOpen = false },
                        colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(appT("common.close"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    subtitle: String,
    price: String,
    cadence: String,
    isPopular: Boolean,
    isCurrent: Boolean,
    badge: String? = null,
    features: List<String>,
    buttonText: String,
    buttonEnabled: Boolean,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag("plan_card_${title.lowercase()}")
            .clip(RoundedCornerShape(16.dp))
            .background(if (isPopular) Color(0xFF1C1425) else Color(0xFF131418))
            .border(
                width = if (isPopular) 1.5.dp else 1.dp,
                color = if (isPopular) AstroPrimary else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(AstroPrimary)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = badge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                } else if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x3310B981))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Active", color = Color(0xFF34D399), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(text = subtitle, color = Color(0xFFA79BBF), fontSize = 11.5.sp, lineHeight = 16.sp)

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = price, color = if (isPopular) AstroPrimary else Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text(text = cadence, color = Color(0xFF94A3B8), fontSize = 11.sp, modifier = Modifier.padding(bottom = 3.dp))
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                features.forEach { feat ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isPopular) Color(0xFF34D399) else Color(0xFF94A3B8),
                            modifier = Modifier
                                .size(14.dp)
                                .padding(top = 2.dp)
                        )
                        Text(text = feat, color = Color(0xFFE2E8F0), fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onButtonClick,
            enabled = buttonEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPopular) AstroPrimary else Color(0xFF262626),
                disabledContainerColor = Color(0xFF1E1E24),
                disabledContentColor = Color(0xFF94A3B8)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("plan_card_button_${title.lowercase()}")
        ) {
            Text(text = buttonText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
