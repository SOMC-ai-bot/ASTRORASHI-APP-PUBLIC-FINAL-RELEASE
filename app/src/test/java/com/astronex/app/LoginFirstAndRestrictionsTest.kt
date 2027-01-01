package com.astronex.app

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.BeginnerPanchangExplainer
import com.astronex.app.i18n.AppI18n
import com.astronex.app.i18n.BeginnerExplainerTranslations
import com.astronex.app.model.FeatureAccessPolicy
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NavTab
import com.astronex.app.utils.KundliMatchPdfGenerator
import com.astronex.app.utils.LifeReportDocGenerator
import com.astronex.app.utils.LifeReportPdfGenerator
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class LoginFirstAndRestrictionsTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun saveScreenshot(name: String) {
        composeTestRule.waitForIdle()
        val activity: Activity = composeTestRule.activity
        activity.runOnUiThread {
            val rootView = activity.window.decorView.rootView
            val width = rootView.width.coerceAtLeast(1080)
            val height = rootView.height.coerceAtLeast(1920)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            rootView.draw(canvas)
            val buildDir = File("build/screenshots")
            buildDir.mkdirs()
            val target = File(buildDir, name)
            FileOutputStream(target).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bitmap.recycle()
            println("Saved screenshot: ${target.absolutePath}")
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun unauthenticatedColdStartShowsLoginEntryThenGuestMode() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
        }
        composeTestRule.waitForIdle()

        // 1. Login-first screen must appear immediately after splash
        composeTestRule.onNodeWithTag("auth_entry_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Welcome to AstroRashi").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_entry_sign_in_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_entry_create_account_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_entry_continue_guest_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("discover_screen").assertDoesNotExist()
        saveScreenshot("verify_login_first_entry.png")

        // 2. Continue as Guest opens main shell without authenticated session
        composeTestRule.onNodeWithTag("auth_entry_continue_guest_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(activity.viewModel.isAuthenticated.value)
        assertTrue(activity.viewModel.isGuestModeEntered.value)
        composeTestRule.onNodeWithTag("app_shell").assertIsDisplayed()
    }

    @Test
    fun guestReportsStrictlyLockedAndRegisteredUserUnlocks() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.REPORTS)
        }
        composeTestRule.waitForIdle()

        // Guest sees ONLY locked insights prompt — zero report cards or previews
        composeTestRule.onNodeWithTag("reports_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("locked_insights_auth_prompt").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unlock Your Astrological Insights").assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_life-insights").assertDoesNotExist()
        composeTestRule.onNodeWithTag("unlock_all_reports_banner_button").assertDoesNotExist()
        saveScreenshot("verify_guest_reports_locked.png")

        // Generator layer strictly denies guests & anonymous users
        val profile = activity.viewModel.activeProfile.value
        val chart = activity.viewModel.natalChart.value
        val moonLon = chart.planets.find { it.name == "Moon" }?.fullDegree ?: 120.0
        val matchResult = AstrologyCalculator.calculateAshtakootMatching(moonLon, moonLon, profile.name, profile.name)
        assertThrows(SecurityException::class.java) {
            LifeReportPdfGenerator.generateLifeReportPdf(activity, profile, "life-insights", ownerUid = null, isAuthenticated = false)
        }
        assertThrows(SecurityException::class.java) {
            LifeReportDocGenerator.generateLifeReportDoc(activity, profile, "life-insights", ownerUid = "guest-123", isAuthenticated = true)
        }
        assertThrows(SecurityException::class.java) {
            KundliMatchPdfGenerator.generateKundliMatchPdf(activity, profile, profile, chart, chart, matchResult, ownerUid = "guest", isAuthenticated = true)
        }
        assertFalse(FeatureAccessPolicy.canAccessReports(isAuthenticated = false))
        assertFalse(FeatureAccessPolicy.canAccessReports(isAuthenticated = true, isAnonymousSession = true))
        assertTrue(FeatureAccessPolicy.canAccessReports(isAuthenticated = true, isAnonymousSession = false))

        // Sign in → reports unlock
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.REPORTS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("locked_insights_auth_prompt").assertDoesNotExist()
        composeTestRule.onNodeWithTag("report_card_life-insights").performScrollTo().assertIsDisplayed()

        // Logout returns cleanly to Login Entry screen and clears guest mode
        activity.runOnUiThread {
            activity.viewModel.logout(activity)
        }
        composeTestRule.waitForIdle()
        assertFalse(activity.viewModel.isAuthenticated.value)
        assertFalse(activity.viewModel.isGuestModeEntered.value)
        composeTestRule.onNodeWithTag("auth_entry_screen").assertIsDisplayed()
    }

    @Test
    fun calendarTerminologyAndSimplifiedImportantTimesToday() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.PANCHANG)
        }
        composeTestRule.waitForIdle()

        // Verify NavTab display label and translated titles use Calendar, never Panchang
        assertEquals("Calendar", NavTab.PANCHANG.label)
        assertFalse(AppI18n.t(LanguageCode.EN, "nav.panchang").contains("Panchang", ignoreCase = true))
        assertFalse(AppI18n.t(LanguageCode.EN, "panchang.title").contains("Panchang", ignoreCase = true))
        assertFalse(BeginnerExplainerTranslations.panchangTitle(LanguageCode.EN).contains("Panchang", ignoreCase = true))
        assertFalse(BeginnerExplainerTranslations.panchangMeaningTitle(LanguageCode.EN).contains("Panchang", ignoreCase = true))

        // Simplified Important Times Today section visible with calculated timings
        composeTestRule.onNodeWithTag("panchang_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("IMPORTANT TIMES TODAY").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("GOOD AND AVOID TIMES").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Vedic Muhurat Timings").assertDoesNotExist()
        saveScreenshot("verify_calendar_simplified_timings.png")

        // Verify calculated timings dynamically change by date
        val p1 = AstrologyCalculator.calculateDailyPanchang("2026-05-01", 28.6139, 77.2090, "New Delhi", "Asia/Kolkata")
        val p2 = AstrologyCalculator.calculateDailyPanchang("2026-05-02", 28.6139, 77.2090, "New Delhi", "Asia/Kolkata")
        val e1 = BeginnerPanchangExplainer.explain(p1, "May 1, 2026", "New Delhi")
        val e2 = BeginnerPanchangExplainer.explain(p2, "May 2, 2026", "New Delhi")
        assertNotEquals(
            "Rahu Kaal should vary dynamically across dates",
            e1.timings.first { it.name == "Rahu Kaal" }.window,
            e2.timings.first { it.name == "Rahu Kaal" }.window
        )
        assertEquals("Favourable", e1.timings.first { it.name == "Abhijit Muhurat" }.badge)
        assertEquals("Avoid", e1.timings.first { it.name == "Rahu Kaal" }.badge)
    }

    @Test
    fun authenticatedUserBypassesLoginEntryAfterSplash() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.finishSplash(activity)
        }
        composeTestRule.waitForIdle()

        assertTrue(activity.viewModel.isAuthenticated.value)
        assertEquals(NavTab.DASHBOARD, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("auth_entry_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("app_shell").assertIsDisplayed()
    }
}
