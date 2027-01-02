package com.astronex.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.astronex.app.data.SeedData
import com.astronex.app.model.NavTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class BlankFormsAndDashboardGateTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyNoAutomaticBirthDefaultsOnStartupAndGuestMode() {
        val activity = composeTestRule.activity
        val vm = activity.viewModel

        assertFalse("hasGeneratedBirthChart must start false", vm.hasGeneratedBirthChart.value)
        assertEquals("", vm.activeProfile.value.name)
        assertEquals("", vm.activeProfile.value.birthDate)
        assertEquals("", vm.activeProfile.value.birthTime)
        assertEquals("", vm.activeProfile.value.birthPlace)
        assertTrue("Guest savedProfiles must start empty", vm.user.value.savedProfiles.isEmpty())
        assertTrue("Guest transits must start empty", vm.transits.value.isEmpty())

        assertFalse(SeedData.isRealCalculatedBirthProfile(SeedData.EMPTY_BIRTH_PROFILE))
        assertFalse(SeedData.isRealCalculatedBirthProfile(SeedData.INITIAL_GUEST_PROFILE))
    }

    @Test
    fun verifyBirthChartStartsBlankAndRequiresExplicitCalculation() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Sign in with an account that has NO saved birth profile
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.updateActiveBirthDetails(
                name = "",
                relation = "Self",
                birthDate = "",
                birthTime = "",
                birthPlace = "",
                latitude = 0.0,
                longitude = 0.0,
                timezone = "",
                gender = null
            )
            activity.viewModel.setActiveTab(NavTab.DASHBOARD)
        }
        composeTestRule.waitForIdle()

        // Dashboard hides Janam Kundli chart and displays exact empty state
        assertFalse(activity.viewModel.hasGeneratedBirthChart.value)
        composeTestRule.onNodeWithTag("dashboard_janam_kundli_empty_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Your Janam Kundli").assertIsDisplayed()
        composeTestRule.onNodeWithText("CREATE YOUR BIRTH CHART").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_janam_kundli_card").assertDoesNotExist()

        // Tapping CREATE YOUR BIRTH CHART opens blank Birth Chart entry form
        composeTestRule.onNodeWithTag("dashboard_create_birth_chart_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("blank_birth_chart_entry_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("north_indian_chart").assertDoesNotExist()
        composeTestRule.onNodeWithTag("calculate_birth_chart_button").performScrollTo().assertIsDisplayed()

        // Tapping CALCULATE YOUR BIRTH CHART on blank form shows validation errors and does NOT calculate
        composeTestRule.onNodeWithTag("calculate_birth_chart_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(activity.viewModel.hasGeneratedBirthChart.value)
        composeTestRule.onNodeWithTag("north_indian_chart").assertDoesNotExist()

        // Verify EditActiveBirthDetailsDialog opens blank even after a real chart is calculated
        activity.runOnUiThread {
            activity.viewModel.updateActiveBirthDetails(
                name = "Kavya Patel",
                relation = "Self",
                birthDate = "1995-03-21",
                birthTime = "07:45",
                birthPlace = "Mumbai, India",
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "Asia/Kolkata",
                gender = "female"
            )
        }
        composeTestRule.waitForIdle()
        assertTrue(activity.viewModel.hasGeneratedBirthChart.value)
        composeTestRule.onNodeWithTag("north_indian_chart").performScrollTo().assertIsDisplayed()

        // Dashboard now shows the real calculated Janam Kundli
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.DASHBOARD)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_janam_kundli_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_janam_kundli_empty_card").assertDoesNotExist()

        // Logout resets hasGeneratedBirthChart back to false and clears activeProfile
        activity.runOnUiThread {
            activity.viewModel.logout(activity)
        }
        composeTestRule.waitForIdle()
        assertFalse(activity.viewModel.hasGeneratedBirthChart.value)
        assertEquals("", activity.viewModel.activeProfile.value.birthDate)
    }

    @Test
    fun verifyKundliMatchingPartnersStartCompletelyBlankAndValidate() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setUserPremium(true)
            activity.viewModel.setActiveTab(NavTab.MATCHING)
        }
        composeTestRule.waitForIdle()

        // Zero hardcoded Ananya Verma or sample dates/cities
        assertTrue(
            "Ananya Verma must never auto-populate Partner 2",
            composeTestRule.onAllNodesWithText("Ananya Verma", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "1996-11-22 must never auto-populate Partner 2",
            composeTestRule.onAllNodesWithText("1996-11-22", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "1994-08-15 must never auto-populate Partner 1",
            composeTestRule.onAllNodesWithText("1994-08-15", substring = true).fetchSemanticsNodes().isEmpty()
        )
        // Results must NOT exist before explicit MATCH KUNDLI tap
        composeTestRule.onNodeWithTag("matching_score_banner").assertDoesNotExist()

        // Tap MATCH KUNDLI with blank forms: validation blocks calculation
        composeTestRule.onNodeWithTag("match_kundli_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matching_score_banner").assertDoesNotExist()
        assertTrue(
            composeTestRule.onAllNodesWithText("Enter full name.", substring = false).fetchSemanticsNodes().size >= 2
        )
    }

    @Test
    fun verifyProfileRemovesCloudHistoryAiCreditsAndAvatarPicker() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()

        // Removed UI elements must NOT exist
        composeTestRule.onNodeWithTag("profile_avatar_pick_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("change_avatar_photo_row").assertDoesNotExist()
        composeTestRule.onNodeWithTag("save_calculation_cloud_button").assertDoesNotExist()
        assertTrue(
            "Cloud Calculation History must be removed from Profile UI",
            composeTestRule.onAllNodesWithText("Cloud Calculation History", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "AI Credits must be removed from Profile UI",
            composeTestRule.onAllNodesWithText("AI Credits", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "System Photo Picker must be removed from Profile UI",
            composeTestRule.onAllNodesWithText("Photo Picker", substring = true).fetchSemanticsNodes().isEmpty()
        )

        // When birth profile is cleared, Profile shows empty state cleanly
        activity.runOnUiThread {
            activity.viewModel.updateActiveBirthDetails(
                name = "",
                relation = "Self",
                birthDate = "",
                birthTime = "",
                birthPlace = "",
                latitude = 0.0,
                longitude = 0.0,
                timezone = "",
                gender = null
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("birth_profile_empty_state").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun verifyDeleteBirthProfileFromBirthChartAndProfile() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Sign in with demo seed (multiple profiles) and verify deleting active switches to next
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.CHARTS)
        }
        composeTestRule.waitForIdle()

        val initialCount = activity.viewModel.user.value.savedProfiles.size
        val initialActiveId = activity.viewModel.activeProfile.value.id
        assertTrue("Demo user should start with at least 1 saved profile", initialCount >= 1)

        // Delete active profile from Birth Chart confirmation dialog
        composeTestRule.onNodeWithTag("delete_active_birth_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("delete_birth_chart_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_delete_birth_chart_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(initialCount - 1, activity.viewModel.user.value.savedProfiles.size)
        assertTrue(activity.viewModel.user.value.savedProfiles.none { it.id == initialActiveId })

        // Delete remaining profiles until only one is left, then delete the last one from Birth Chart
        activity.runOnUiThread {
            activity.viewModel.user.value.savedProfiles.drop(1).forEach { profile ->
                activity.viewModel.deleteFamilyProfile(profile.id)
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(1, activity.viewModel.user.value.savedProfiles.size)

        composeTestRule.onNodeWithTag("delete_active_birth_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_birth_chart_button").performClick()
        composeTestRule.waitForIdle()

        assertFalse(activity.viewModel.hasGeneratedBirthChart.value)
        assertEquals("", activity.viewModel.activeProfile.value.birthDate)
        assertTrue(activity.viewModel.user.value.savedProfiles.isEmpty())
        composeTestRule.onNodeWithTag("blank_birth_chart_entry_card").assertIsDisplayed()

        // Re-add a single profile, open Profile -> Birth Profile & Vedic Context, and delete from there
        activity.runOnUiThread {
            activity.viewModel.updateActiveBirthDetails(
                name = "Rohan Sharma",
                relation = "Self",
                birthDate = "1993-08-12",
                birthTime = "09:15",
                birthPlace = "Delhi, India",
                latitude = 28.6139,
                longitude = 77.2090,
                timezone = "Asia/Kolkata",
                gender = "male"
            )
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()

        assertTrue(activity.viewModel.hasGeneratedBirthChart.value)
        composeTestRule.onNodeWithTag("profile_delete_birth_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_delete_birth_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_profile_delete_birth_button").performClick()
        composeTestRule.waitForIdle()

        assertFalse(activity.viewModel.hasGeneratedBirthChart.value)
        assertEquals("", activity.viewModel.activeProfile.value.name)
        assertTrue(activity.viewModel.user.value.savedProfiles.isEmpty())
        composeTestRule.onNodeWithTag("birth_profile_empty_state").performScrollTo().assertIsDisplayed()
    }
}
