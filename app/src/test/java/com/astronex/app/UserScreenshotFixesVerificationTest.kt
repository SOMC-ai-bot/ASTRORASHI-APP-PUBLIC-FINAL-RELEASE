package com.astronex.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.inspector.WindowInspector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w375dp-h812dp-xxhdpi")
class UserScreenshotFixesVerificationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun saveWindowStackScreenshot(fileName: String) {
        composeTestRule.waitForIdle()
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            val baseRoot: View = activity.window.decorView.rootView
            val width = baseRoot.width.coerceAtLeast(750)
            val height = baseRoot.height.coerceAtLeast(1334)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val windowViews = try {
                WindowInspector.getGlobalWindowViews()
            } catch (_: Throwable) {
                emptyList()
            }

            if (windowViews.isNotEmpty()) {
                windowViews.forEach { winView ->
                    val loc = IntArray(2)
                    winView.getLocationOnScreen(loc)
                    canvas.save()
                    canvas.translate(loc[0].toFloat(), loc[1].toFloat())
                    winView.draw(canvas)
                    canvas.restore()
                }
            } else {
                baseRoot.draw(canvas)
            }

            val outDir = File("build/screenshots")
            outDir.mkdirs()
            val outFile = File(outDir, fileName)
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun verifyUserReportedScreensFixed() {
        val activity = composeTestRule.activity
        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.enterGuestMode()
        }
        composeTestRule.waitForIdle()

        // Dismiss cookie banner so footer and ribbon are completely visible
        if (composeTestRule.onAllNodesWithTag("cookie_dismiss_button").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("cookie_dismiss_button").performClick()
            composeTestRule.waitForIdle()
        }

        // 1. Screenshot 3 fix: MoonPhasesRibbon (Live Now + Tithi pills + Current Sky badge)
        composeTestRule.onNodeWithTag("moon_phases_ribbon").performScrollTo()
        composeTestRule.onNodeWithTag("moon_phases_ribbon").assertIsDisplayed()
        saveWindowStackScreenshot("fix_01_moon_phases_ribbon.png")

        // Also capture animated kundli chart + bottom explanation capsule right below it
        composeTestRule.onNodeWithTag("animated_kundli_chart").performScrollTo()
        composeTestRule.onNodeWithTag("animated_kundli_chart").assertIsDisplayed()
        saveWindowStackScreenshot("fix_01b_animated_kundli_chart.png")

        composeTestRule.onNodeWithTag("kundli_consult_house_button").performScrollTo()
        saveWindowStackScreenshot("fix_01c_kundli_capsule.png")

        // 2. Screenshot 2 fix: ZodiacWheelCards modal footer (Calculate Birth Chart + Ask Astrologer + Close Dossier)
        composeTestRule.onNodeWithTag("zodiac_wheel_cards").performScrollTo()
        composeTestRule.onNodeWithTag("zodiac_card_virgo").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("zodiac_masterclass_modal").assertIsDisplayed()
        saveWindowStackScreenshot("fix_02_zodiac_modal_footer.png")
        composeTestRule.onNodeWithTag("close_zodiac_modal_button").performClick()

        // 3. Screenshot 1 fix: CompanyFooter bottom (NASA JPL Ephemeris + Secure 256-Bit SSL badge)
        composeTestRule.onNodeWithTag("company_footer").performScrollTo()
        composeTestRule.onNodeWithText("Secure 256-Bit SSL").performScrollTo()
        composeTestRule.onNodeWithText("Secure 256-Bit SSL").assertIsDisplayed()
        saveWindowStackScreenshot("fix_03_company_footer.png")
    }
}
