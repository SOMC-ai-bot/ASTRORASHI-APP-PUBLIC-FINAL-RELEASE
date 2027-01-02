package com.astronex.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.inspector.WindowInspector
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.astronex.app.billing.PlayBillingManager
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.NavTab
import com.astronex.app.model.ReportsEngine
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.utils.BirthChartPdfGenerator
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @org.junit.Before
    fun resetFileProviderCache() {
        try {
            val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            val cache = field.get(null) as? MutableMap<*, *>
            cache?.clear()
        } catch (_: Exception) {
        }
    }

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

    private fun runCompleteMilestone1Verification(prefix: String) {
        val activity = composeTestRule.activity

        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_01_splash.png")
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()

        composeTestRule.onNodeWithTag("app_shell").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav").assertIsDisplayed()
        composeTestRule.onNodeWithTag("discover_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vedic Wisdom & Astrological Readings").assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_02_discover_top.png")

        composeTestRule.onNodeWithTag("animated_kundli_chart").performScrollTo()
        composeTestRule.onNodeWithTag("kundli_mode_d9").performClick()
        composeTestRule.onNodeWithTag("kundli_mode_d1").performClick()
        saveWindowStackScreenshot("${prefix}_03_discover_mid.png")

        composeTestRule.onNodeWithTag("zodiac_wheel_cards").performScrollTo()
        composeTestRule.onNodeWithTag("zodiac_card_leo").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("zodiac_masterclass_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_zodiac_modal_button").performClick()

        composeTestRule.onNodeWithTag("testimonials_section").performScrollTo()
        saveWindowStackScreenshot("${prefix}_04_discover_bottom.png")

        composeTestRule.onNodeWithText("Vedic Wisdom & Astrological Readings").performScrollTo()

        composeTestRule.onNodeWithTag("top_bar_sign_in_button").performClick()
        composeTestRule.onNodeWithTag("auth_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_google_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3_000L) {
            try {
                composeTestRule.onNodeWithTag("auth_error_banner").assertIsDisplayed()
                true
            } catch (_: AssertionError) {
                false
            }
        }
        composeTestRule.onNodeWithTag("auth_error_banner").assertIsDisplayed()
        assertFalse(activity.viewModel.isAuthenticated.value)
        assertFalse(activity.viewModel.isFirebaseAuthConnected.value)
        saveWindowStackScreenshot("${prefix}_05_auth_modal.png")
        composeTestRule.onNodeWithTag("auth_modal_close_button").performClick()

        composeTestRule.onNodeWithTag("mobile_hamburger_button").performClick()
        composeTestRule.onNodeWithTag("mobile_navigation_drawer").assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_06_mobile_drawer.png")
        composeTestRule.onNodeWithTag("close_mobile_drawer_button").performClick()

        composeTestRule.onNodeWithTag("bottom_nav_ai").performClick()
        assertEquals(NavTab.AI, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("ai_chat_screen").assertIsDisplayed()
        activity.viewModel.setActiveTab(NavTab.HOME)
        assertEquals(NavTab.HOME, activity.viewModel.activeTab.value)

        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
        }
        composeTestRule.waitForIdle()
        assertTrue(activity.viewModel.isAuthenticated.value)
        assertEquals("local_seed_demo", activity.viewModel.authSessionMode.value)
        assertEquals(NavTab.DASHBOARD, activity.viewModel.activeTab.value)

        composeTestRule.onNodeWithTag("user_dashboard_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("READY TO DECODE YOUR DESTINY?").assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_07_dashboard_top.png")

        composeTestRule.onNodeWithTag("dashboard_horoscope_card").performScrollTo()
        composeTestRule.onNodeWithTag("horoscope_timeframe_Today").performClick()
        composeTestRule.onNodeWithTag("horoscope_timeframe_Weekly").performClick()
        composeTestRule.onNodeWithTag("horoscope_timeframe_Monthly").performClick()
        composeTestRule.onNodeWithTag("next_zodiac_sign_button").performClick()
        composeTestRule.onNodeWithTag("open_full_horoscope_modal_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("full_horoscope_modal").assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_10_full_horoscope_modal.png")
        composeTestRule.onNodeWithTag("close_full_horoscope_modal").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_featured_report_card").performScrollTo()
        saveWindowStackScreenshot("${prefix}_08_dashboard_mid.png")

        composeTestRule.onNodeWithTag("dashboard_janam_kundli_card").performScrollTo()
        saveWindowStackScreenshot("${prefix}_09_dashboard_bottom.png")

        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        assertEquals(NavTab.HOME, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("discover_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_dashboard").performClick()
        assertEquals(NavTab.DASHBOARD, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("user_dashboard_screen").assertIsDisplayed()
    }

    private fun runCompleteMilestone2BirthChartVerification(prefix: String) {
        val activity = composeTestRule.activity

        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
        }
        composeTestRule.waitForIdle()

        // Navigate to Birth Chart (NavTab.CHARTS) via BottomNav "Kundli" item
        composeTestRule.onNodeWithTag("bottom_nav_charts").performClick()
        assertEquals(NavTab.CHARTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("charts_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vedic Birth Chart (D1 Kundli)").assertIsDisplayed()

        // 1. North Indian Diamond Chart (D1 Lagna) + Header Context
        composeTestRule.onNodeWithText("Tip: Tap one or more planets", substring = true).performScrollTo()
        composeTestRule.onNodeWithTag("north_indian_chart").assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_01_north_d1.png")

        // 2. South Indian Fixed-Sign 4x4 Chart (centered in viewport)
        composeTestRule.onNodeWithTag("chart_style_south").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Tip: Tap one or more planets", substring = true).performScrollTo()
        composeTestRule.onNodeWithTag("south_indian_chart").assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_02_south_d1.png")

        // 3. East Indian Surya-Chakra Chart (centered in viewport)
        composeTestRule.onNodeWithTag("chart_style_east").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Tip: Tap one or more planets", substring = true).performScrollTo()
        composeTestRule.onNodeWithTag("east_indian_chart").assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_03_east_d1.png")

        // 4. Western Circular Zodiac Wheel (Tropical System, centered in viewport)
        composeTestRule.onNodeWithTag("system_toggle_western").performScrollTo().performClick()
        assertEquals("tropical", activity.viewModel.chartSystem.value)
        composeTestRule.onNodeWithText("Western Natal Chart").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Tip: Tap one or more planets", substring = true).performScrollTo()
        composeTestRule.onNodeWithTag("zodiac_wheel_chart").assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_04_western_wheel.png")

        // Switch back to Vedic (Sidereal) and North style
        composeTestRule.onNodeWithTag("system_toggle_vedic").performScrollTo().performClick()
        assertEquals("sidereal", activity.viewModel.chartSystem.value)
        composeTestRule.onNodeWithTag("chart_style_north").performScrollTo().performClick()

        // 5. Sub-Chart Switching: Lagna (D1) -> Moon -> Venus -> Navamsa (D9)
        composeTestRule.onNodeWithTag("subchart_tab_moon").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("subchart_tab_venus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("subchart_tab_navamsa").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Navamsa Chart (D9)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tip: Tap one or more planets", substring = true).performScrollTo()
        saveWindowStackScreenshot("m2_${prefix}_05_navamsa_d9.png")
        composeTestRule.onNodeWithTag("subchart_tab_lagna").performScrollTo().performClick()

        // 6. Multi-Planet Selection & Planet Positions Table
        composeTestRule.onNodeWithTag("planet_positions_card").performScrollTo()
        composeTestRule.onNodeWithTag("planet_row_sun").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("planet_row_moon").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("planet_row_ascendant").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_06_planet_positions.png")

        // 7. Deep Analysis Subpanels:
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("placement_cards_panel").assertExists()
        composeTestRule.onNodeWithTag("placement_card_sun").performScrollTo().assertIsDisplayed()

        // 7b. Vimshottari Dasha 3-level drill-down (Mahadasha -> Antardasha -> Pratyantardasha)
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("analysis_tab_dasha").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("vimshottari_dasha_panel").assertExists()
        composeTestRule.onNodeWithTag("mahadasha_row_venus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("antardasha_row_sun").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("pratyantardasha_list").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_07_dasha_drilldown.png")

        // 7c. Yogas & Doshas Panel
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("analysis_tab_yogas").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("yogas_and_doshas_panel").assertExists()
        composeTestRule.onNodeWithText("CLASSICAL PARASHARI YOGAS", substring = true).performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_08_yogas_doshas.png")

        // 7d. Jaimini Karakas & KP Sub-Lords + KP Horary 1-249 Lookup Panel
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("analysis_tab_jaimini_kp").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("jaimini_and_kp_panel").assertExists()
        composeTestRule.onNodeWithText("JAIMINI KARAKAMSA & ISHTA DEVATA", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("kp_horary_249_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("kp_horary_preset_249").performScrollTo().performClick()
        saveWindowStackScreenshot("m2_${prefix}_09_jaimini_kp.png")

        // 7e. Ashtakavarga SAV & BAV Matrix Panel
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("analysis_tab_ashtakavarga").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("ashtakavarga_panel").assertExists()
        composeTestRule.onNodeWithText("SARVASHTAKAVARGA (SAV)", substring = true).performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_10_ashtakavarga.png")

        // 7f. Shadbala, Sudarshana Chakra, Bhava Chalit, Planetary Aspects & Transits Panel
        composeTestRule.onNodeWithTag("analysis_tabs_row").performScrollTo()
        composeTestRule.onNodeWithTag("analysis_tab_bhava_aspects").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("bhava_aspects_transits_panel").assertExists()
        composeTestRule.onNodeWithTag("shadbala_panel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("sudarshana_chakra_panel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("BHAVA CHALIT CUSP & PLANET SHIFT TABLE", substring = true).performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_11_bhava_aspects.png")

        // 8. Saved Family Profile Switching & Persistence Verification
        val initialSunLon = activity.viewModel.natalChart.value.planets.first { it.name == "Sun" }.fullDegree
        composeTestRule.onNodeWithTag("family_profile_selector_row").performScrollTo()
        composeTestRule.onNodeWithTag("profile_chip_profile_partner_sample").performScrollTo().performClick()
        assertEquals("Priya Sharma", activity.viewModel.activeProfile.value.name)
        val partnerSunLon = activity.viewModel.natalChart.value.planets.first { it.name == "Sun" }.fullDegree
        assertNotEquals(initialSunLon, partnerSunLon)

        // Verify SharedPreferences profile persistence across a fresh ViewModel hydration
        val restoredVm = com.astronex.app.state.AstroRashiViewModel()
        restoredVm.hydrateFromPrefs(activity)
        assertEquals("Priya Sharma", restoredVm.activeProfile.value.name)

        // 9. PDF Generation & 4-Page Visual PNG Rendering (`your_birth_chart.pdf`)
        composeTestRule.onNodeWithTag("download_your_birth_chart_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("birth_chart_download_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_generate_pdf_button").performClick()
        composeTestRule.onNodeWithTag("pdf_export_status_banner").assertIsDisplayed()
        saveWindowStackScreenshot("m2_${prefix}_12_pdf_modal.png")

        val generatedPdf = File(activity.cacheDir, BirthChartPdfGenerator.DEFAULT_FILE_NAME)
        assertTrue("Expected your_birth_chart.pdf to exist", generatedPdf.exists())
        assertTrue("Expected your_birth_chart.pdf to be non-empty", generatedPdf.length() > 1000L)
        val rawPdfText = generatedPdf.readText(Charsets.ISO_8859_1)
        assertTrue("Expected PDF header %PDF-", rawPdfText.startsWith("%PDF-"))
        assertTrue("Expected PDF to contain active profile name Priya Sharma", rawPdfText.contains("Priya Sharma"))
        assertTrue("Expected PDF to contain New Delhi, India", rawPdfText.contains("New Delhi, India"))

        val pdfPngFiles = BirthChartPdfGenerator.renderPagesToPng(
            profile = activity.viewModel.activeProfile.value,
            chart = activity.viewModel.natalChart.value,
            outputDir = File("build/screenshots")
        )
        assertEquals(4, pdfPngFiles.size)
        pdfPngFiles.forEach { f ->
            assertTrue("Expected rendered PDF page PNG ${f.name} to exist", f.exists() && f.length() > 5000L)
        }

        composeTestRule.onNodeWithTag("close_birth_chart_modal_button").performClick()
    }

    private fun runCompleteMilestone3Verification(prefix: String) {
        val activity = composeTestRule.activity
        activity.viewModel.finishSplash(activity)
        activity.viewModel.demoLogin(activity)
        activity.viewModel.setActiveTab(NavTab.MATCHING)
        composeTestRule.waitForIdle()

        // 1. Kundli Matching Screen Header & Partner 1 / Partner 2 Forms
        composeTestRule.onNodeWithTag("kundli_matching_screen").assertExists()
        composeTestRule.onNodeWithText("Kundli Matching & Synastry").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("partner_a_form_card").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_01_matching_forms.png")

        // Verify City Autocomplete on Partner A
        composeTestRule.onNodeWithTag("partner_a_city_suggestions_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("partner_a_city_autocomplete_list").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("partner_a_city_option_in-vns").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Verify Saved Profile Dropdown on Partner A
        composeTestRule.onNodeWithTag("partner_a_profile_dropdown_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("partner_a_profile_dropdown_menu").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("partner_a_profile_dropdown_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Scroll to Partner B Form Card & capture Partner B screenshot
        composeTestRule.onNodeWithTag("partner_b_form_card").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_01b_partner_b_form.png")

        // 2. Verify Empty State when Partner B birth details are cleared (no invented score)
        composeTestRule.onNodeWithTag("clear_partner_b_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matching_empty_state_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Enter Groom & Bride Details to Match Kundlis").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_02_matching_empty_state.png")

        // Restore Partner A & B details
        composeTestRule.onNodeWithTag("restore_partner_details_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 3. 36-Guna Ashtakoot Score Banner & Dual North Indian Chart Comparison
        composeTestRule.onNodeWithTag("matching_score_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ashtakoot_score_circle").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_03a_matching_score_banner.png")

        composeTestRule.onNodeWithTag("dual_natal_kundli_comparison_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("partner_a_north_chart").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("partner_b_north_chart").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_03_matching_score_and_charts.png")

        // 4. All 8 Kootas Compatibility Grid
        composeTestRule.onNodeWithTag("ashtakoot_8_koota_grid_card").performScrollTo()
        composeTestRule.onNodeWithTag("koota_row_varna_koota").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_04_matching_8_kootas.png")
        composeTestRule.onNodeWithTag("koota_row_nadi_koota").performScrollTo().assertIsDisplayed()

        // 5. Dosha Analysis (Mangal Dosha, Nadi & Bhakoot) & Relationship Strengths/Remedies
        composeTestRule.onNodeWithTag("mangal_dosha_comparison_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nadi_bhakoot_dosha_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("matching_strengths_remedies_card").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_05_matching_doshas_remedies.png")

        // 6. Enable Pro Preview & Generate/Preview Kundli Match PDF Dossier
        activity.viewModel.setUserPremium(true)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("download_match_dossier_pdf_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("match_pdf_preview_dialog").assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_06_matching_pdf_preview.png")
        composeTestRule.onNodeWithTag("close_match_pdf_preview_button").performClick()
        composeTestRule.waitForIdle()

        // Also render high-res A4 Match Dossier PNG to build/screenshots
        val pA = activity.viewModel.activeProfile.value
        val pB = com.astronex.app.model.BirthProfile(
            id = "match-b",
            name = "Ananya Verma",
            relation = "Partner",
            birthDate = "1996-11-22",
            birthTime = "16:45",
            birthPlace = "Mumbai, India",
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata"
        )
        val cA = AstrologyCalculator.calculateNatalChart(pA, "sidereal")
        val cB = AstrologyCalculator.calculateNatalChart(pB, "sidereal")
        val mRes = AstrologyCalculator.validateAndCalculateMatch(pA, pB)!!
        val matchPng = com.astronex.app.utils.KundliMatchPdfGenerator.renderMatchDossierToPngFile(
            outputFile = File("build/screenshots/m3_${prefix}_match_dossier_a4.png"),
            partnerA = pA,
            partnerB = pB,
            chartA = cA,
            chartB = cB,
            matchResult = mRes
        )
        assertTrue("Expected rendered Match Dossier PNG to exist", matchPng.exists() && matchPng.length() > 5000L)

        // 7. Navigate to Panchang Screen & Verify Daily Calculation Cards
        activity.viewModel.setActiveTab(NavTab.PANCHANG)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_screen").assertExists()
        composeTestRule.onNodeWithText("Monthly Hindu Panchang & Festival Calendar").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("panchang_top_status_widgets").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_panchang_calculation_cards").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_07_panchang_daily_cards.png")

        // Verify live City Switch (Varanasi -> New Delhi) updates coordinates badge
        composeTestRule.onNodeWithTag("panchang_city_selector_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_city_dropdown_menu").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("panchang_city_option_in-del").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("28.61°N, 77.21°E (New Delhi)").performScrollTo().assertIsDisplayed()

        // Switch back to Varanasi
        composeTestRule.onNodeWithTag("panchang_city_selector_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_city_option_in-vns").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 8. Monthly Hindu Panchang Calendar Grid & Selected Day Detail Card
        composeTestRule.onNodeWithTag("panchang_monthly_calendar_card").performScrollTo()
        composeTestRule.onNodeWithTag("panchang_calendar_day_14").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_selected_day_detail_card").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_08_panchang_calendar.png")

        // 9. Daytime & Night-time Choghadiya, Gowri Panchangam & 24-Hour Planetary Hora Tables
        composeTestRule.onNodeWithTag("panchang_choghadiya_hora_section").performScrollTo()
        composeTestRule.onNodeWithTag("choghadiya_day_row_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("choghadiya_night_row_1").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_09_panchang_choghadiya_hora.png")
        composeTestRule.onNodeWithTag("gowri_panchangam_container").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hora_row_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hora_row_24").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m3_${prefix}_10_panchang_gowri_hora.png")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyMilestone1_iPhoneSE_Viewport_375x667dp() {
        runCompleteMilestone1Verification("se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyMilestone1_iPhone16_Viewport_393x852dp() {
        runCompleteMilestone1Verification("ip16")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyMilestone2_BirthChart_iPhoneSE_Viewport_375x667dp() {
        runCompleteMilestone2BirthChartVerification("se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyMilestone2_BirthChart_iPhone16_Viewport_393x852dp() {
        runCompleteMilestone2BirthChartVerification("ip16")
    }

    private fun runCompleteMilestone4Verification(prefix: String) {
        val activity = composeTestRule.activity
        activity.viewModel.finishSplash(activity)
        activity.viewModel.demoLogin(activity)
        activity.viewModel.setActiveTab(NavTab.TOOLS)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tools_directory_screen").assertExists()
        composeTestRule.onNodeWithText("33+ Vedic Astrology Calculators Directory").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m4_${prefix}_01_tools_directory.png")

        // Click on Vimshottari Dasha tool card
        composeTestRule.onNodeWithTag("tool_card_dasha").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_calculator_dialog").assertIsDisplayed()
        saveWindowStackScreenshot("m4_${prefix}_02_tool_dasha_dialog.png")
        composeTestRule.onNodeWithTag("close_tool_dialog_button").performClick()
        composeTestRule.waitForIdle()

        // Click on Sade Sati tool card
        composeTestRule.onNodeWithTag("tool_card_sadesati").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_calculator_dialog").assertIsDisplayed()
        saveWindowStackScreenshot("m4_${prefix}_03_tool_sadesati_dialog.png")
        composeTestRule.onNodeWithTag("close_tool_dialog_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyMilestone4_ToolsDirectory_iPhoneSE_Viewport_375x667dp() {
        runCompleteMilestone4Verification("se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyMilestone4_ToolsDirectory_iPhone16_Viewport_393x852dp() {
        runCompleteMilestone4Verification("ip16")
    }

    private fun runCompleteMilestone5Verification(prefix: String) {
        val activity = composeTestRule.activity
        activity.viewModel.finishSplash(activity)
        activity.viewModel.demoLogin(activity)
        activity.viewModel.setActiveTab(NavTab.REPORTS)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reports_screen").assertExists()
        composeTestRule.onNodeWithText("Astrological Reports & Deep Insights").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m5_${prefix}_01_reports_catalogue.png")

        // Click on Life Insights report card
        composeTestRule.onNodeWithTag("report_card_life-insights").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_viewer_dialog").assertIsDisplayed()
        saveWindowStackScreenshot("m5_${prefix}_02_report_viewer.png")

        // Click Download PDF
        composeTestRule.onNodeWithTag("download_report_pdf_button").performClick()
        composeTestRule.waitForIdle()

        // Click Download Word .doc
        composeTestRule.onNodeWithTag("download_report_doc_button").performClick()
        composeTestRule.waitForIdle()
        saveWindowStackScreenshot("m5_${prefix}_03_report_exported.png")

        composeTestRule.onNodeWithTag("close_report_viewer_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyMilestone5_ReportsAndExports_iPhoneSE_Viewport_375x667dp() {
        runCompleteMilestone5Verification("se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyMilestone5_ReportsAndExports_iPhone16_Viewport_393x852dp() {
        runCompleteMilestone5Verification("ip16")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifySubscriptionAndDrawerReportsForGuest() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_entry_continue_guest_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 1. Verify Guest User Mobile Drawer includes Reports tab (locked for guests)
        composeTestRule.onNodeWithTag("mobile_hamburger_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mobile_navigation_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawer_nav_reports").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.REPORTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("reports_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("locked_insights_auth_prompt").assertIsDisplayed()

        // 2. Navigate to Subscription Screen
        activity.viewModel.setActiveTab(NavTab.SUBSCRIPTION)
        composeTestRule.waitForIdle()
        assertEquals(NavTab.SUBSCRIPTION, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("remove_ads_card").assertDoesNotExist()

        // 3. Test Billing Cycle Toggle (Monthly vs Yearly)
        composeTestRule.onNodeWithTag("billing_interval_yearly").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("billing_interval_monthly").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 4. Test Billing Receipts dialog
        composeTestRule.onNodeWithTag("billing_receipts_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("billing_receipts_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_billing_receipts_modal").performClick()
        composeTestRule.waitForIdle()

        // 5. Navigate to Consultants Screen & Verify Faculty Cards
        activity.viewModel.setActiveTab(NavTab.CONSULTANTS)
        composeTestRule.waitForIdle()
        assertEquals(NavTab.CONSULTANTS, activity.viewModel.activeTab.value)
        composeTestRule.onNodeWithTag("consultants_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultant_card_exp-radhakant").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultant_card_exp-meenakshi").performScrollTo().assertIsDisplayed()
    }

    private fun runSubscriptionFullPageVerification(prefix: String) {
        val activity = composeTestRule.activity
        activity.viewModel.finishSplash(activity)
        activity.viewModel.demoLogin(activity)
        activity.viewModel.setActiveTab(NavTab.SUBSCRIPTION)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Manage Your Celestial Membership").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_01_top.png")

        // Billing cycle toggle
        composeTestRule.onNodeWithTag("billing_interval_yearly").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("billing_interval_monthly").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Remove ads option removed
        composeTestRule.onNodeWithTag("remove_ads_card").assertDoesNotExist()

        // Free and Premium plan cards
        composeTestRule.onNodeWithTag("plan_card_free").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("plan_card_premium").performScrollTo().assertIsDisplayed()

        // Restore purchases button
        composeTestRule.onNodeWithTag("restore_purchases_button").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_02_bottom.png")

        // Billing receipts dialog
        composeTestRule.onNodeWithTag("billing_receipts_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("billing_receipts_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_billing_receipts_modal").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifySubscriptionFullPageScrolling_iPhoneSE_Viewport_375x667dp() {
        runSubscriptionFullPageVerification("sub_se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifySubscriptionFullPageScrolling_iPhone16_Viewport_393x852dp() {
        runSubscriptionFullPageVerification("sub_ip16")
    }

    private fun runReportsCatalogueAndCardHeightVerification(prefix: String) {
        val activity = composeTestRule.activity
        activity.viewModel.finishSplash(activity)
        activity.viewModel.demoLogin(activity)
        activity.viewModel.setActiveTab(NavTab.REPORTS)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reports_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Astrological Reports & Deep Insights").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("${prefix}_01_top.png")

        // Verify all 10 reports in catalogue
        assertEquals(10, ReportsEngine.CATALOGUE.size)
        composeTestRule.onNodeWithTag("report_card_life-insights").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_love-marriage").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_career-wealth").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_dosha-remedial").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_vimshottari-timeline").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_gemstones-mantras").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_varshphala").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_transits").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_ashtakoot-matching").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_numerology-grid").performScrollTo().assertIsDisplayed()

        saveWindowStackScreenshot("${prefix}_02_bottom.png")

        // Test category filtering
        composeTestRule.onNodeWithTag("report_cat_core_blueprints").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_card_life-insights").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_career-wealth").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_numerology-grid").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("report_cat_love_&_marriage").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_card_love-marriage").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_ashtakoot-matching").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("report_cat_timelines_&_transits").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_card_vimshottari-timeline").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_transits").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_varshphala").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("report_cat_doshas_&_remedies").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_card_dosha-remedial").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("report_card_gemstones-mantras").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("report_cat_all_10_reports").performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w375dp-h667dp-xhdpi")
    fun verifyReportsCatalogueContentAndCardHeight_iPhoneSE_Viewport_375x667dp() {
        runReportsCatalogueAndCardHeightVerification("rep_se")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyReportsCatalogueContentAndCardHeight_iPhone16_Viewport_393x852dp() {
        runReportsCatalogueAndCardHeightVerification("rep_ip16")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyPrivacyConsentPersistenceAndReopen() {
        val activity = composeTestRule.activity
        val context = activity.applicationContext

        context.getSharedPreferences(AstroRashiViewModel.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(AstroRashiViewModel.KEY_COOKIE_CONSENT)
            .remove("astronex_analytics_consent")
            .apply()

        activity.runOnUiThread {
            activity.viewModel.finishSplash(activity)
            activity.viewModel.reopenCookieConsent()
        }
        composeTestRule.waitForIdle()

        // 1. Verify Cookie Consent Banner is visible
        composeTestRule.onNodeWithTag("cookie_consent_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cookie_accept_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cookie_reject_button").assertIsDisplayed()

        // 2. Click Accept All
        composeTestRule.onNodeWithTag("cookie_accept_button").performClick()
        composeTestRule.waitForIdle()

        // Assert ViewModel & SharedPreferences state
        assertTrue(activity.viewModel.hasCookieConsent.value)
        assertTrue(activity.viewModel.analyticsConsent.value)
        val prefs = context.getSharedPreferences(AstroRashiViewModel.PREFS_NAME, Context.MODE_PRIVATE)
        assertTrue(prefs.getBoolean(AstroRashiViewModel.KEY_COOKIE_CONSENT, false))
        assertTrue(prefs.getBoolean("astronex_analytics_consent", false))

        // Assert banner dismissed
        composeTestRule.onNodeWithTag("cookie_consent_banner").assertDoesNotExist()

        // 3. Navigate to Profile Settings
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("profile_settings_screen").assertIsDisplayed()

        // 4. Click Manage Privacy Choices
        composeTestRule.onNodeWithTag("manage_privacy_choices_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 5. Verify banner reopened
        composeTestRule.onNodeWithTag("cookie_consent_banner").assertIsDisplayed()

        // 6. Click Reject Optional
        composeTestRule.onNodeWithTag("cookie_reject_button").performClick()
        composeTestRule.waitForIdle()

        // Assert analytics is rejected while cookie consent acknowledged
        assertTrue(activity.viewModel.hasCookieConsent.value)
        assertFalse(activity.viewModel.analyticsConsent.value)
        assertTrue(prefs.getBoolean(AstroRashiViewModel.KEY_COOKIE_CONSENT, false))
        assertFalse(prefs.getBoolean("astronex_analytics_consent", true))
        composeTestRule.onNodeWithTag("cookie_consent_banner").assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyPlayBillingPurchaseStateAndEntitlements() {
        val activity = composeTestRule.activity
        val billingManager = PlayBillingManager.getInstance(activity)

        // Verify fallback catalog prices
        assertEquals("₹59", billingManager.monthlyPrice.value)
        assertEquals("₹499", billingManager.yearlyPrice.value)

        // Verify Product ID Constants
        assertEquals("astrorashi_premium", PlayBillingManager.SUB_PREMIUM)
        assertEquals("monthly-plan", PlayBillingManager.BASE_PLAN_MONTHLY)
        assertEquals("yearly-plan", PlayBillingManager.BASE_PLAN_YEARLY)
        assertEquals("astrorashi_consult_radhakant", PlayBillingManager.PRODUCT_CONSULT_RADHAKANT)
        assertEquals("astrorashi_consult_meenakshi", PlayBillingManager.PRODUCT_CONSULT_MEENAKSHI)
        assertEquals("astrorashi_consult_somnath", PlayBillingManager.PRODUCT_CONSULT_SOMNATH)
        assertEquals("astrorashi_consult_devendra", PlayBillingManager.PRODUCT_CONSULT_DEVENDRA)

        // Test entitlement updates
        billingManager.setPremiumState(true)
        assertTrue(billingManager.isPremiumActive.value)

        activity.runOnUiThread {
            activity.viewModel.setUserPremium(true)
        }
        composeTestRule.waitForIdle()

        assertTrue(activity.viewModel.user.value.isAdFree)
        assertTrue(activity.viewModel.user.value.isPremium)

        // Reset to Free Tier
        activity.runOnUiThread {
            activity.viewModel.setUserPremium(false)
            activity.viewModel.setUserAdFree(false)
            billingManager.setPremiumState(false)
        }
        composeTestRule.waitForIdle()

        assertFalse(activity.viewModel.user.value.isPremium)
        assertFalse(activity.viewModel.user.value.isAdFree)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyAiAndConsultantsBookingFlow() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.AI)
        }
        composeTestRule.waitForIdle()

        // 1. Verify AI Chat screen & specialist switcher
        composeTestRule.onNodeWithTag("ai_chat_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("specialist_mode_love-relationship").performClick()
        composeTestRule.waitForIdle()

        // 2. Navigate to Consultants tab
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.CONSULTANTS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("consultants_screen").assertIsDisplayed()

        // 3. Verify 4 Faculty cards exist
        composeTestRule.onNodeWithTag("consultant_card_exp-radhakant").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultant_card_exp-meenakshi").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultant_card_exp-somnath").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultant_card_exp-devendra").performScrollTo().assertIsDisplayed()

        // 4. Click Book on Pt. Radhakant Shastri (enable VIP if test runs outside 9 AM - 8 PM IST window)
        val istHour = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata"))
            .get(java.util.Calendar.HOUR_OF_DAY)
        if (istHour !in 9 until 20) {
            activity.runOnUiThread {
                activity.viewModel.setUserPremium(true)
            }
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("book_consultant_exp-radhakant").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 5. Verify Booking Modal starts completely blank & has interactive pickers
        composeTestRule.onNodeWithTag("booking_consultation_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booking_name_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booking_dob_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booking_time_input").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select Date of Birth").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select Birth Time").assertIsDisplayed()

        // 5b. Tapping confirm while blank blocks checkout and shows validation errors
        composeTestRule.onNodeWithTag("confirm_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_name_error").assertIsDisplayed()
        composeTestRule.onNodeWithText("Please select your date of birth.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Please select your birth time.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booking_gender_error").assertIsDisplayed()

        // 5c. Fill Name, choose Date from Calendar Picker, choose Time from Clock Picker, choose Gender
        composeTestRule.onNodeWithTag("booking_name_input").performScrollTo().performTextInput("Arya Sharma")
        composeTestRule.onNodeWithTag("booking_dob_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(
            androidx.compose.ui.test.hasText("Today", substring = true) and
                androidx.compose.ui.test.hasClickAction() and
                androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("booking_dob_input_dialog"))
        ).onFirst().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_dob_input_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_time_input_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("booking_gender_female").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        if (istHour in 9 until 20) {
            // 6. Test non-VIP consumable purchase attempt: Play Store is simulated
            composeTestRule.onNodeWithTag("confirm_booking_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Grant VIP access to test full 15-minute consultation room lifecycle
            activity.runOnUiThread {
                activity.viewModel.setUserPremium(true)
            }
            composeTestRule.waitForIdle()
        }

        // 7. Confirm Booking as VIP & Open Consultation Room
        composeTestRule.onNodeWithTag("confirm_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // 8. Verify Consultation Room Dialog & Timer
        composeTestRule.onNodeWithTag("consultation_room_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("consultation_timer_badge").assertIsDisplayed()

        // 9. End Consultation
        composeTestRule.onNodeWithTag("close_consultation_room_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("consultation_room_dialog").assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyExpandedProductionFeaturesFileProviderAndScreenshots() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // 1. Tools Directory: 34 tools, first 2 free, 32 gated unless Pro
        assertEquals(34, com.astronex.app.ui.screens.VEDIC_TOOLS_DIRECTORY.size)
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setUserPremium(false)
            activity.viewModel.setActiveTab(NavTab.TOOLS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tools_directory_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_card_prashna").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(NavTab.SUBSCRIPTION, activity.viewModel.activeTab.value)

        // Unlock VIP and verify interactive Prashna calculator
        activity.runOnUiThread {
            activity.viewModel.setUserPremium(true)
            activity.viewModel.setActiveTab(NavTab.TOOLS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_card_prashna").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_calculator_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("prashna_number_input").performTextReplacement("144")
        composeTestRule.waitForIdle()
        saveWindowStackScreenshot("m6_tools_prashna.png")
        composeTestRule.onNodeWithTag("close_tool_dialog_button").performClick()
        composeTestRule.waitForIdle()

        // 2. AI Chat History & High Thinking
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.AI)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("high_thinking_toggle").performClick()
        composeTestRule.onNodeWithTag("ai_history_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_history_modal").assertIsDisplayed()
        saveWindowStackScreenshot("m6_ai_history.png")
        composeTestRule.onNodeWithTag("close_ai_history_button").performClick()
        composeTestRule.waitForIdle()
        saveWindowStackScreenshot("m6_ai_chat.png")

        // 3. Consultants Voice Call Modal
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.CONSULTANTS)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("book_consultant_exp-radhakant").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_booking_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_voice_call_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("voice_call_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_mute_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_speaker_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_pause_button").assertIsDisplayed()
        saveWindowStackScreenshot("m6_voice_call.png")
        composeTestRule.onNodeWithTag("end_voice_call_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("close_consultation_room_button").performClick()
        composeTestRule.waitForIdle()

        // 4. Reports: Multi-page PDF & FileProvider Share URIs across all 4 exporters
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.REPORTS)
        }
        composeTestRule.waitForIdle()
        saveWindowStackScreenshot("m6_reports.png")
        val profile = activity.viewModel.activeProfile.value
        val chart = activity.viewModel.natalChart.value
        val lifePdf = com.astronex.app.utils.LifeReportPdfGenerator.generateLifeReportPdf(
            context = activity,
            profile = profile,
            reportId = "life-insights",
            ownerUid = "demo_test_user",
            isAuthenticated = true
        )
        val lifeDoc = com.astronex.app.utils.LifeReportDocGenerator.generateLifeReportDoc(
            context = activity,
            profile = profile,
            reportId = "life-insights",
            ownerUid = "demo_test_user",
            isAuthenticated = true
        )
        val birthPdf = BirthChartPdfGenerator.generateFullBirthChartPdf(
            context = activity,
            profile = profile,
            chart = chart,
            ownerUid = "demo_test_user",
            isAuthenticated = true
        )
        val moonLon = chart.planets.find { it.name == "Moon" }?.fullDegree ?: 120.0
        val matchResult = AstrologyCalculator.calculateAshtakootMatching(moonLon, moonLon, profile.name, profile.name)
        val matchPdf = com.astronex.app.utils.KundliMatchPdfGenerator.generateKundliMatchPdf(
            context = activity,
            partnerA = profile,
            partnerB = profile,
            chartA = chart,
            chartB = chart,
            matchResult = matchResult,
            ownerUid = "demo_test_user",
            isAuthenticated = true
        )

        listOf(
            com.astronex.app.utils.LifeReportPdfGenerator.shareLifeReportPdf(activity, lifePdf, "Life Insights"),
            com.astronex.app.utils.LifeReportDocGenerator.shareLifeReportDoc(activity, lifeDoc, "Life Insights"),
            BirthChartPdfGenerator.shareBirthChartPdf(
                context = activity,
                pdfFile = birthPdf,
                profileName = profile.name,
                ownerUid = "demo_test_user",
                isAuthenticated = true
            ),
            com.astronex.app.utils.KundliMatchPdfGenerator.shareKundliMatchPdf(activity, matchPdf, profile.name, profile.name)
        ).forEach { intent ->
            val streamUri = intent.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)
            assertTrue("Missing FileProvider URI on share intent", streamUri != null)
            assertTrue(
                "Unexpected FileProvider authority: $streamUri",
                streamUri.toString().contains("${activity.packageName}.fileprovider")
            )
            assertTrue((intent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        }

        // 5. Profile Settings: Language persistence & Data Privacy Request modal
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_lang_option_hi").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(com.astronex.app.model.LanguageCode.HI, activity.viewModel.language.value)
        composeTestRule.onNodeWithTag("open_privacy_request_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("company_policy_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_email_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_submit_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_policy_modal_button").performClick()
        composeTestRule.waitForIdle()
        saveWindowStackScreenshot("m6_profile_settings.png")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1180dp-xhdpi")
    fun verifyTabletResponsiveLayout_840dp() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Guest Discover screen shows Life Reports card and inline banner cleanly on Tablet
        composeTestRule.onNodeWithTag("discover_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("portal_reports_card").performScrollTo().assertIsDisplayed()
        saveWindowStackScreenshot("m6_tablet_discover.png")

        // Subscription screen on Tablet 840dp
        activity.runOnUiThread {
            activity.viewModel.setActiveTab(NavTab.SUBSCRIPTION)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        saveWindowStackScreenshot("m6_tablet_subscription.png")
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyReleaseGateFirebaseDeletionPolicyAndAll10Exports() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        // 1. Verify provisioned Firebase config & named Firestore DB ID resolve cleanly without crashing
        assertTrue(com.astronex.app.data.FirebaseRepository.isFirebaseConfigured(activity))
        assertEquals("gen-lang-client-0338440315", activity.getString(R.string.project_id))
        assertTrue(activity.getString(R.string.default_web_client_id).isNotBlank())
        assertEquals(
            "ai-studio-android-astroras-854a29f0-e9be-479f-87c9-7cc275ba21bd",
            activity.getString(R.string.firestore_database_id)
        )
        assertFalse(activity.viewModel.isFirebaseAuthConnected.value)

        // 2. Verify PlayBillingManager initial verification state is fail-closed UNKNOWN
        val billingManager = PlayBillingManager.getInstance(activity)
        assertEquals(
            com.astronex.app.billing.EntitlementVerificationState.UNKNOWN,
            billingManager.entitlementVerificationState.value
        )

        // 3. Measure navigation latency across key tabs & verify all 10 PDF + DOC exports succeed
        val startNavNs = System.nanoTime()
        listOf(NavTab.CHARTS, NavTab.MATCHING, NavTab.PANCHANG, NavTab.TOOLS, NavTab.REPORTS, NavTab.PROFILE).forEach { tab ->
            activity.runOnUiThread { activity.viewModel.setActiveTab(tab) }
            composeTestRule.waitForIdle()
        }
        val elapsedNavMs = (System.nanoTime() - startNavNs) / 1_000_000L
        assertTrue("Navigation cycle across 6 tabs unexpectedly slow: ${elapsedNavMs}ms", elapsedNavMs < 15_000L)

        // 4. Verify all 10 Reports generate non-empty PDF and Word (.doc) files
        val profile = activity.viewModel.activeProfile.value
        ReportsEngine.CATALOGUE.forEach { item ->
            val pdfFile = com.astronex.app.utils.LifeReportPdfGenerator.generateLifeReportPdf(
                context = activity,
                profile = profile,
                reportId = item.id,
                ownerUid = "demo_test_user",
                isAuthenticated = true
            )
            val docFile = com.astronex.app.utils.LifeReportDocGenerator.generateLifeReportDoc(
                context = activity,
                profile = profile,
                reportId = item.id,
                ownerUid = "demo_test_user",
                isAuthenticated = true
            )
            assertTrue("Missing PDF for ${item.id}", pdfFile.exists() && pdfFile.length() > 800L)
            assertTrue("Missing DOC for ${item.id}", docFile.exists() && docFile.length() > 400L)
        }

        // 5. Verify Privacy Request validation and Delete Account confirmation flow in ProfileSettingsScreen
        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.PROFILE)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("open_privacy_request_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("privacy_name_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_submit_button").performClick()
        composeTestRule.onNodeWithTag("company_form_feedback").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_policy_modal_button").performClick()
        composeTestRule.waitForIdle()

        // Delete Account flow resets session to Guest on NavTab.HOME
        composeTestRule.onNodeWithTag("delete_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("delete_account_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_delete_account_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3_000L) { !activity.viewModel.isAuthenticated.value }
        composeTestRule.waitForIdle()

        assertFalse(activity.viewModel.isAuthenticated.value)
        assertEquals(NavTab.HOME, activity.viewModel.activeTab.value)
        assertEquals("Guest Traveler", activity.viewModel.user.value.name)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
    fun verifyAiChatValidationErrorAndNoFakeFallbackOnFailure() {
        val activity = composeTestRule.activity
        composeTestRule.onNodeWithTag("splash_skip_button").performClick()
        composeTestRule.waitForIdle()

        activity.runOnUiThread {
            activity.viewModel.demoLogin(activity)
            activity.viewModel.setActiveTab(NavTab.AI)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ai_chat_screen").assertIsDisplayed()
        val oversizedPrompt = "Kundli question ".repeat(120) // > 1500 chars
        composeTestRule.onNodeWithTag("ai_chat_input").performTextReplacement(oversizedPrompt)
        composeTestRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeTestRule.waitForIdle()

        // Must surface explicit error banner instead of emitting a canned fallback message
        composeTestRule.onNodeWithTag("ai_error_banner").assertIsDisplayed()
    }
}


