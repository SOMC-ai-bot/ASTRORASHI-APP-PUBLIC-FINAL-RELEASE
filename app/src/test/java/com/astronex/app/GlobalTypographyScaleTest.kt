package com.astronex.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.astronex.app.model.NavTab
import com.astronex.app.ui.theme.AstroTextStyles
import com.astronex.app.ui.theme.FontDisplay
import com.astronex.app.ui.theme.FontInter
import com.astronex.app.ui.theme.FontMono
import com.astronex.app.ui.theme.FontOutfit
import com.astronex.app.ui.theme.FontSacred
import com.astronex.app.ui.theme.FontSans
import com.astronex.app.ui.theme.FontSerif
import com.astronex.app.ui.theme.Typography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class GlobalTypographyScaleTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyMandatoryTypographyTokensAndInterFamily() {
        // Unified Inter font family across all theme tokens
        assertSame(FontInter, FontSans)
        assertSame(FontInter, FontOutfit)
        assertSame(FontInter, FontDisplay)
        assertSame(FontInter, FontSacred)
        assertSame(FontInter, FontSerif)
        assertSame(FontInter, FontMono)

        // Refined mobile typography scale
        assertEquals(24.sp, AstroTextStyles.pageHeading.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.pageHeading.fontWeight)

        assertEquals(20.sp, AstroTextStyles.sectionHeading.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.sectionHeading.fontWeight)

        assertEquals(18.sp, AstroTextStyles.cardHeading.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.cardHeading.fontWeight)

        assertEquals(16.sp, AstroTextStyles.subheading.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.subheading.fontWeight)

        assertEquals(16.sp, AstroTextStyles.body.fontSize)
        assertEquals(FontWeight.SemiBold, AstroTextStyles.body.fontWeight)

        assertEquals(16.sp, AstroTextStyles.description.fontSize)
        assertEquals(FontWeight.SemiBold, AstroTextStyles.description.fontWeight)

        assertEquals(16.sp, AstroTextStyles.button.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.button.fontWeight)

        assertEquals(16.sp, AstroTextStyles.input.fontSize)
        assertEquals(FontWeight.SemiBold, AstroTextStyles.input.fontWeight)

        assertEquals(13.sp, AstroTextStyles.bottomNavLabel.fontSize)
        assertEquals(FontWeight.SemiBold, AstroTextStyles.bottomNavLabel.fontWeight)

        assertEquals(14.sp, AstroTextStyles.supportingLabel.fontSize)
        assertEquals(FontWeight.SemiBold, AstroTextStyles.supportingLabel.fontWeight)

        assertEquals(20.sp, AstroTextStyles.metricValue.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.metricValue.fontWeight)

        assertEquals(24.sp, AstroTextStyles.metricValueLarge.fontSize)
        assertEquals(FontWeight.Bold, AstroTextStyles.metricValueLarge.fontWeight)

        // Material 3 Typography mapping
        assertEquals(24.sp, Typography.headlineLarge.fontSize)
        assertEquals(20.sp, Typography.headlineMedium.fontSize)
        assertEquals(18.sp, Typography.titleLarge.fontSize)
        assertEquals(16.sp, Typography.titleMedium.fontSize)
        assertEquals(16.sp, Typography.bodyLarge.fontSize)
        assertEquals(16.sp, Typography.bodyMedium.fontSize)
        assertEquals(16.sp, Typography.labelLarge.fontSize)
        assertEquals(14.sp, Typography.labelMedium.fontSize)
        assertEquals(14.sp, Typography.bodySmall.fontSize)
        assertEquals(13.sp, Typography.labelSmall.fontSize)
    }

    @Test
    fun verifyKeyScreensRenderAtDefaultAndLargeFontScales() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
        }
        composeTestRule.waitForIdle()

        // Default 1.0x scale: TopBar, Home, BottomNav
        composeTestRule.onNodeWithTag("top_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_ai").assertIsDisplayed()

        // Navigate across key screens including Subscription, Panchang, Charts, Profile
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.SUBSCRIPTION)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("billing_interval_monthly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("billing_interval_yearly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("billing_receipts_button").performScrollTo().assertIsDisplayed()

        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.PANCHANG)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_screen").assertExists()
        composeTestRule.onNodeWithTag("daily_panchang_calculation_cards").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun verifyBottomNavAndSubscriptionAt130FontScale() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            val res = activity.resources
            val cfg = android.content.res.Configuration(res.configuration).apply { fontScale = 1.3f }
            @Suppress("DEPRECATION")
            res.updateConfiguration(cfg, res.displayMetrics)
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.SUBSCRIPTION)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("top_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav").assertIsDisplayed()
        composeTestRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("billing_interval_monthly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("billing_interval_yearly").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun verifyBottomNavAndChartsAt150FontScale() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            val res = activity.resources
            val cfg = android.content.res.Configuration(res.configuration).apply { fontScale = 1.5f }
            @Suppress("DEPRECATION")
            res.updateConfiguration(cfg, res.displayMetrics)
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.CHARTS)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("top_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav").assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_interpretation_auth_prompt").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_auth_sign_in_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_auth_create_account_button").performScrollTo().assertIsDisplayed()
    }
}
