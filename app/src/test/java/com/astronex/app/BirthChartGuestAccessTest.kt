package com.astronex.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.SeedData
import com.astronex.app.model.FeatureAccessPolicy
import com.astronex.app.model.NavTab
import com.astronex.app.utils.BirthChartPdfGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BirthChartGuestAccessTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyPolicySeparatesAuthFromPremiumAndRejectsAnonymous() {
        // Guest: denied
        assertFalse(FeatureAccessPolicy.canViewBirthChartInterpretation(isAuthenticated = false))
        assertFalse(FeatureAccessPolicy.canExportOrShareBirthChartPdf(isAuthenticated = false))

        // Anonymous Firebase session: denied even if flag is true
        assertFalse(FeatureAccessPolicy.canViewBirthChartInterpretation(isAuthenticated = true, isAnonymousSession = true))
        assertFalse(FeatureAccessPolicy.canExportOrShareBirthChartPdf(isAuthenticated = true, isAnonymousSession = true))

        // Permanent registered Free user: allowed!
        assertTrue(FeatureAccessPolicy.canViewBirthChartInterpretation(isAuthenticated = true, isAnonymousSession = false))
        assertTrue(FeatureAccessPolicy.canExportOrShareBirthChartPdf(isAuthenticated = true, isAnonymousSession = false))
    }

    @Test
    fun verifyPdfGeneratorBlocksGuestsAnonymousAndCrossAccountAccess() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = SeedData.INITIAL_GUEST_PROFILE
        val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")

        // Guest call must throw SecurityException
        try {
            BirthChartPdfGenerator.generateFullBirthChartPdf(
                context = context,
                profile = profile,
                chart = chart,
                ownerUid = null,
                isAuthenticated = false
            )
            fail("Expected SecurityException for unauthenticated PDF generation")
        } catch (_: SecurityException) {
            // expected
        }

        // Guest UID string must also be rejected even if isAuthenticated = true
        try {
            BirthChartPdfGenerator.generateFullBirthChartPdf(
                context = context,
                profile = profile,
                chart = chart,
                ownerUid = "guest_temp_123",
                isAuthenticated = true
            )
            fail("Expected SecurityException for guest UID")
        } catch (_: SecurityException) {
            // expected
        }

        // Signed-in User A generates PDF into private user-scoped folder
        val userAPdf = BirthChartPdfGenerator.generateFullBirthChartPdf(
            context = context,
            profile = profile,
            chart = chart,
            ownerUid = "user-alpha",
            isAuthenticated = true
        )
        assertTrue(userAPdf.exists())
        assertTrue(userAPdf.canonicalPath.contains("private_birth_chart_pdfs"))
        assertTrue(userAPdf.canonicalPath.contains("user-alpha"))

        // User B must NOT be allowed to share User A's private PDF
        try {
            BirthChartPdfGenerator.shareBirthChartPdf(
                context = context,
                pdfFile = userAPdf,
                profileName = profile.name,
                ownerUid = "user-beta",
                isAuthenticated = true
            )
            fail("Expected SecurityException when User B attempts to share User A's PDF")
        } catch (_: SecurityException) {
            // expected
        }

        // Logout cache wipe removes private PDFs
        BirthChartPdfGenerator.clearPrivatePdfCache(context)
        assertFalse(userAPdf.exists())
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyGuestRestrictionAndSeamlessUnlockPreservingChartAndTab() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_entry_continue_guest_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Navigate to Birth Chart as Guest and enter custom birth details
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.CHARTS)
            activity.viewModel.updateActiveBirthDetails(
                name = "Rohan Guest",
                relation = "Self",
                birthDate = "1995-08-14",
                birthTime = "09:42",
                birthPlace = "Mumbai, India",
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "Asia/Kolkata"
            )
        }
        composeTestRule.waitForIdle()

        // Guest CAN view the graphical birth chart & basic planet positions table
        composeTestRule.onNodeWithTag("north_indian_chart").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("planet_positions_card").performScrollTo().assertIsDisplayed()

        // Guest sees auth prompts instead of detailed interpretation, analysis suite, and PDF buttons
        composeTestRule.onNodeWithTag("birth_chart_interpretation_auth_prompt").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_pdf_auth_prompt").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_explained_section").assertDoesNotExist()
        composeTestRule.onNodeWithTag("analysis_tabs_row").assertDoesNotExist()
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("edit_active_birth_details_button").assertDoesNotExist()

        // Sign in button opens the existing AuthModal
        composeTestRule.onNodeWithTag("birth_chart_auth_sign_in_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_modal").assertIsDisplayed()
        // Cancel modal: stays on ChartsScreen with restricted content hidden
        composeTestRule.onNodeWithTag("auth_modal_close_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("birth_chart_explained_section").assertDoesNotExist()

        // Successful sign-in (Free user): stays on CHARTS, preserves custom guest birth details, unlocks everything!
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setUserPremium(false)
        }
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        assertEquals("Rohan Guest", activity.viewModel.activeProfile.value.name)
        assertEquals("1995-08-14", activity.viewModel.activeProfile.value.birthDate)

        // Signed-in Free user sees edit birth details, interpretation, analysis suite, AND unlocked PDF buttons
        composeTestRule.onNodeWithTag("edit_active_birth_details_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_explained_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_interpretation_auth_prompt").assertDoesNotExist()
        composeTestRule.onNodeWithTag("birth_chart_pdf_auth_prompt").assertDoesNotExist()
        // Free user still sees ads on ChartsScreen
        composeTestRule.onNodeWithTag("charts_ad_banner").performScrollTo().assertIsDisplayed()

        // Premium user also keeps interpretation & PDF access
        activity.runOnUiThread {
            activity.viewModel.setUserPremium(true)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("birth_chart_explained_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").performScrollTo().assertIsDisplayed()

        // Logout returns to Login Entry screen; continuing as Guest starts with no auto-generated chart
        activity.runOnUiThread {
            activity.viewModel.logout(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.CHARTS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("guest_empty_birth_chart_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("north_indian_chart").assertDoesNotExist()
        composeTestRule.onNodeWithTag("birth_chart_explained_section").assertDoesNotExist()
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("edit_active_birth_details_button").assertDoesNotExist()

        // Even after explicitly entering birth details as Guest, restricted interpretation/PDF stay locked
        activity.runOnUiThread {
            activity.viewModel.updateActiveBirthDetails(
                name = "Guest Test",
                relation = "Self",
                birthDate = "1995-08-14",
                birthTime = "09:42",
                birthPlace = "Mumbai, India",
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "Asia/Kolkata"
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("birth_chart_interpretation_auth_prompt").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_pdf_auth_prompt").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("birth_chart_explained_section").assertDoesNotExist()
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("edit_active_birth_details_button").assertDoesNotExist()

        // Guest on Profile screen must not see Edit Birth Data button
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_edit_birth_button").assertDoesNotExist()

        // Simplified Daily Panchang shows toggle for extra timings
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.PANCHANG)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_panchang_calculation_cards").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("panchang_toggle_more_timings").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }
}
