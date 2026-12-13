package com.astronex.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.astronex.app.model.NavTab
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AiChatInterstitialRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetFileProviderCache() {
        try {
            val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            val cache = field.get(null) as? MutableMap<*, *>
            cache?.clear()
        } catch (_: Exception) {
        }
    }

    private fun ensureNotStreaming() {
        composeTestRule.waitForIdle()
        val isStopVisible = composeTestRule.onAllNodes(
            hasContentDescription("Stop generating"),
            useUnmergedTree = true
        ).fetchSemanticsNodes().isNotEmpty()
        if (isStopVisible) {
            composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5000L) {
                composeTestRule.onAllNodes(
                    hasContentDescription("Send"),
                    useUnmergedTree = true
                ).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyInterstitialAppearsEveryTimeOnAiSendForGuestAndFreeUsersOnly() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate to AI Chat as non-login Guest user
        composeTestRule.onNodeWithTag("bottom_nav_ai").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_chat_screen").assertIsDisplayed()

        // 1st Send click -> Interstitial appears
        composeTestRule.onNodeWithTag("ai_chat_input").performTextReplacement("What is my Moon sign?")
        composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_send_interstitial_dialog").assertIsDisplayed()

        // Dismiss interstitial
        composeTestRule.onNodeWithTag("close_ai_interstitial_ad_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithTag("ai_send_interstitial_dialog")
                .fetchSemanticsNodes().isEmpty()
        )

        // Ensure 1st generation has stopped/finished before 2nd send
        ensureNotStreaming()

        // 2nd Send click -> Interstitial appears AGAIN
        composeTestRule.onNodeWithTag("ai_chat_input").performTextReplacement("Tell me about my career")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_send_interstitial_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_ai_interstitial_ad_button").performClick()
        composeTestRule.waitForIdle()

        // Logged-in Free user -> Interstitial appears
        ensureNotStreaming()
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setUserPremium(false)
            activity.viewModel.setActiveTab(NavTab.AI)
        }
        composeTestRule.waitForIdle()
        ensureNotStreaming()
        composeTestRule.onNodeWithTag("ai_chat_input").performTextReplacement("Free logged-in query")
        composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_send_interstitial_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_ai_interstitial_ad_button").performClick()
        composeTestRule.waitForIdle()

        // Upgrade to Premium -> Interstitial must NOT appear on Send
        ensureNotStreaming()
        activity.runOnUiThread {
            activity.viewModel.setUserPremium(true)
        }
        composeTestRule.waitForIdle()
        ensureNotStreaming()
        composeTestRule.onNodeWithTag("ai_chat_input").performTextReplacement("Premium query check")
        composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithTag("ai_send_interstitial_dialog")
                .fetchSemanticsNodes().isEmpty()
        )
    }
}
