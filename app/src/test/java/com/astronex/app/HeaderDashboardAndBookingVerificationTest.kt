package com.astronex.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.astronex.app.data.SeedData
import com.astronex.app.model.FeatureAccessPolicy
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NavTab
import com.astronex.app.ui.components.common.isFutureIsoDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HeaderDashboardAndBookingVerificationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun assertTopBarAndMenuIntegrity(label: String) {
        composeTestRule.waitForIdle()
        val topBarBounds = composeTestRule.onNodeWithTag("top_bar").fetchSemanticsNode().boundsInRoot
        val menuNode = composeTestRule.onNodeWithTag("mobile_hamburger_button").fetchSemanticsNode()
        val menuBounds = menuNode.boundsInRoot
        val density = composeTestRule.activity.resources.displayMetrics.density
        val minTouchPx = 48f * density - 1f

        assertTrue(
            "[$label] Menu button width (${menuBounds.width}px) must be >= 48dp (${minTouchPx}px)",
            menuBounds.width >= minTouchPx
        )
        assertTrue(
            "[$label] Menu button height (${menuBounds.height}px) must be >= 48dp (${minTouchPx}px)",
            menuBounds.height >= minTouchPx
        )
        assertTrue(
            "[$label] Menu button (${menuBounds.left}..${menuBounds.right}) must fit inside topBar (${topBarBounds.left}..${topBarBounds.right})",
            menuBounds.left >= topBarBounds.left - 0.5f && menuBounds.right <= topBarBounds.right + 0.5f
        )

        val siblingTags = listOf(
            "astrorashi_logo",
            "language_selector_button",
            "top_bar_guest_profile_button",
            "top_bar_sign_in_button",
            "profile_dropdown_button"
        )
        siblingTags.forEach { tag ->
            val nodes = composeTestRule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, tag))
                .fetchSemanticsNodes()
            nodes.forEach { node ->
                val bounds = node.boundsInRoot
                assertTrue(
                    "[$label] $tag (${bounds.left}..${bounds.right}) must stay left of menu button (${menuBounds.left})",
                    bounds.right <= menuBounds.left + 1f
                )
            }
        }

        // Verify Menu button actually opens and closes the navigation drawer
        composeTestRule.onNodeWithTag("mobile_hamburger_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mobile_navigation_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_mobile_drawer_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mobile_navigation_drawer").assertDoesNotExist()
    }

    private fun verifyResponsiveHeaderAcrossStates(label: String) {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
        }
        assertTopBarAndMenuIntegrity("$label-guest-en")

        // Switch to Hindi / longer localization & test Guest again
        activity.runOnUiThread {
            activity.viewModel.setLanguage(LanguageCode.HI, activity)
        }
        assertTopBarAndMenuIntegrity("$label-guest-hi")

        // Sign in with long user name & test Authenticated header
        activity.runOnUiThread {
            activity.viewModel.setLanguage(LanguageCode.EN, activity)
            activity.viewModel.demoLogin(activity)
        }
        assertTopBarAndMenuIntegrity("$label-auth-en")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi") // 720x1600 standard xhdpi (2.0x)
    fun verifyTopBarMenuIntegrityAt720x1600Xhdpi() {
        verifyResponsiveHeaderAcrossStates("720x1600-xhdpi-360dp")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w480dp-h1066dp-hdpi") // 720x1600 hdpi (1.5x)
    fun verifyTopBarMenuIntegrityAt720x1600Hdpi() {
        verifyResponsiveHeaderAcrossStates("720x1600-hdpi-480dp")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h711dp-xhdpi") // Ultra-narrow 320dp
    fun verifyTopBarMenuIntegrityAt320dp() {
        verifyResponsiveHeaderAcrossStates("320dp")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyTopBarMenuIntegrityAt375dp() {
        verifyResponsiveHeaderAcrossStates("375dp")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
    fun verifyTopBarMenuIntegrityAt412dp() {
        verifyResponsiveHeaderAcrossStates("412dp")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w600dp-h960dp-xhdpi")
    fun verifyTopBarMenuIntegrityAt600dpTablet() {
        verifyResponsiveHeaderAcrossStates("600dp-tablet")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
    fun verifyGuestDashboardStrictlyBlockedAcrossAllEntryPointsAndUnlocksAfterSignIn() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.CHARTS)
        }
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        assertFalse(activity.viewModel.isDashboardAuthorized(activity))
        assertFalse(FeatureAccessPolicy.canAccessDashboard(isAuthenticated = false))
        assertFalse(FeatureAccessPolicy.canAccessDashboard(isAuthenticated = true, isAnonymousSession = true))

        // 1. Bottom Nav Dashboard tap while Guest on Charts tab -> stays on Charts tab & shows popup
        composeTestRule.onNodeWithTag("bottom_nav_dashboard").performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("user_dashboard_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign In to Access Your Dashboard").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Create your free AstroRashi account or sign in to unlock your personalized dashboard, birth chart information, astrology insights, and account features."
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_auth_sign_in_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_auth_create_account_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_auth_close_button").assertIsDisplayed()

        // 2. NOT NOW dismisses popup and keeps user on Charts tab
        composeTestRule.onNodeWithTag("dashboard_auth_close_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertDoesNotExist()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)

        // 3. Mobile Drawer Dashboard tap as Guest -> closes drawer, keeps current tab, opens popup
        composeTestRule.onNodeWithTag("mobile_hamburger_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("drawer_nav_dashboard").performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertIsDisplayed()

        // 4. CREATE FREE ACCOUNT opens AuthModal in Sign-Up mode
        composeTestRule.onNodeWithTag("dashboard_auth_create_account_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertDoesNotExist()
        composeTestRule.onNodeWithTag("auth_modal").assertIsDisplayed()
        assertTrue(activity.viewModel.authStartInSignUp.value)
        composeTestRule.onNodeWithTag("auth_modal_close_button").performClick()
        composeTestRule.waitForIdle()

        // 5. Direct programmatic Dashboard navigation while Guest -> still blocked & opens popup
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.DASHBOARD)
        }
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertIsDisplayed()

        // 6. SIGN IN opens AuthModal; authenticating auto-navigates to Dashboard
        composeTestRule.onNodeWithTag("dashboard_auth_sign_in_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_modal").assertIsDisplayed()
        assertFalse(activity.viewModel.authStartInSignUp.value)
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
        }
        composeTestRule.waitForIdle()
        assertTrue(activity.viewModel.isDashboardAuthorized(activity))
        assertEquals(NavTab.DASHBOARD, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("user_dashboard_screen").assertIsDisplayed()

        // 7. Sign out locks Dashboard again immediately
        activity.runOnUiThread {
            activity.viewModel.logout(activity)
            activity.viewModel.enterGuestMode()
            activity.viewModel.setActiveTab(NavTab.DASHBOARD)
        }
        composeTestRule.waitForIdle()
        assertEquals(NavTab.HOME, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("user_dashboard_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("dashboard_auth_required_dialog").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
    fun verifyUniversalConsultationBookingBlankStartAndInteractivePickersForAllConsultants() {
        assertTrue("Future date must be rejected", isFutureIsoDate("2099-01-01"))
        assertFalse("Past birth date must be allowed", isFutureIsoDate("1998-08-15"))

        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.demoLogin(activity)
            // Authenticated user HAS a saved birth profile ("Arya Sharma", "1996-09-12", "14:30")
            // Consultation booking MUST STILL start 100% blank!
            activity.viewModel.setActiveTab(NavTab.CONSULTANTS)
        }
        composeTestRule.waitForIdle()

        // 0. Verify non-VIP card pricing is preserved for all 4 consultants (₹289, ₹199, ₹399, ₹499)
        listOf(
            "exp-radhakant" to "₹289",
            "exp-meenakshi" to "₹199",
            "exp-somnath" to "₹399",
            "exp-devendra" to "₹499"
        ).forEach { (expertId, expectedPrice) ->
            composeTestRule.onNodeWithTag("consultant_card_$expertId").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText(expectedPrice, substring = true).performScrollTo().assertIsDisplayed()
        }

        // Enable VIP so all consultants remain bookable 24/7 regardless of local IST wall-clock test hour
        activity.runOnUiThread {
            activity.viewModel.setUserPremium(true)
        }
        composeTestRule.waitForIdle()

        // 1. Open Pt. Radhakant Shastri first to confirm zero auto-fill & test validation + pickers
        composeTestRule.onNodeWithTag("book_consultant_exp-radhakant").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_consultation_modal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select Date of Birth").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select Birth Time").assertIsDisplayed()
        assertTrue(
            "Saved profile name Arya Sharma must NEVER auto-fill booking name",
            composeTestRule.onAllNodes(
                hasText("Arya Sharma", substring = true) and hasAnyAncestor(hasTestTag("booking_consultation_modal"))
            ).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Saved profile date must NEVER auto-fill booking DOB",
            composeTestRule.onAllNodes(
                hasText("12 Sep 1996", substring = true) and hasAnyAncestor(hasTestTag("booking_consultation_modal"))
            ).fetchSemanticsNodes().isEmpty()
        )

        // Confirm on blank form fails inline validation for all 4 required fields
        composeTestRule.onNodeWithTag("confirm_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Please enter your full name.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Please select your date of birth.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Please select your birth time.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Please select an option.").assertIsDisplayed()

        // Pick date using interactive Calendar DatePickerDialog
        composeTestRule.onNodeWithTag("booking_dob_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_dob_input_dialog").assertIsDisplayed()
        composeTestRule.onAllNodes(
            hasText("Today", substring = true) and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("booking_dob_input_dialog"))
        ).onFirst().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_dob_input_confirm").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            "Placeholder should disappear once date is picked",
            composeTestRule.onAllNodesWithText("Select Date of Birth").fetchSemanticsNodes().isEmpty()
        )

        // Pick time using interactive Clock TimePicker Dialog + test keyboard mode toggle
        composeTestRule.onNodeWithTag("booking_time_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booking_time_input_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input_confirm").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            "Placeholder should disappear once time is picked",
            composeTestRule.onAllNodesWithText("Select Birth Time").fetchSemanticsNodes().isEmpty()
        )

        // Select Gender & enter Name, then close to verify NO carryover to another consultant
        composeTestRule.onNodeWithTag("booking_name_input").performScrollTo().performTextInput("Kiran Rao")
        composeTestRule.onNodeWithTag("booking_gender_female").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("cancel_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 2. Verify every remaining consultant (including Guru Devendra Nath) opens completely blank
        listOf(
            "exp-meenakshi" to "Dr. Meenakshi Sundaram",
            "exp-somnath" to "Acharya Somnath Joshi",
            "exp-devendra" to "Guru Devendra Nath"
        ).forEach { (expertId, expertName) ->
            composeTestRule.onNodeWithTag("book_consultant_$expertId").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("booking_consultation_modal").assertIsDisplayed()
            composeTestRule.onNodeWithText("with $expertName").assertIsDisplayed()
            composeTestRule.onNodeWithText("Select Date of Birth").assertIsDisplayed()
            composeTestRule.onNodeWithText("Select Birth Time").assertIsDisplayed()
            assertTrue(
                "Previous booking name Kiran Rao must NEVER carry over to $expertId",
                composeTestRule.onAllNodesWithText("Kiran Rao", substring = true).fetchSemanticsNodes().isEmpty()
            )
            composeTestRule.onNodeWithTag("cancel_booking_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }

        // 3. Complete full VIP booking with Guru Devendra Nath using interactive pickers
        composeTestRule.onNodeWithTag("book_consultant_exp-devendra").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("booking_name_input").performScrollTo().performTextInput("Kiran Rao")
        composeTestRule.onNodeWithTag("booking_dob_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(
            hasText("Today", substring = true) and
                hasClickAction() and
                hasAnyAncestor(hasTestTag("booking_dob_input_dialog"))
        ).onFirst().performClick()
        composeTestRule.onNodeWithTag("booking_dob_input_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_gender_other").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("confirm_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("consultation_room_dialog").assertIsDisplayed()
        composeTestRule.onAllNodes(
            hasText("Guru Devendra Nath", substring = true) and
                hasAnyAncestor(hasTestTag("consultation_room_dialog"))
        ).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_consultation_room_button").performClick()
        composeTestRule.waitForIdle()
    }
}
