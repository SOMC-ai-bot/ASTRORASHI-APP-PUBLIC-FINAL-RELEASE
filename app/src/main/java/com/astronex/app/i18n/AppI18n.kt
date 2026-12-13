package com.astronex.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.astronex.app.model.LanguageCode

val LocalAppLanguage = compositionLocalOf { LanguageCode.EN }

@Composable
fun appT(key: String): String = AppI18n.t(LocalAppLanguage.current, key)

object AppI18n {
    val enStrings: Map<String, String> = mapOf(
        "nav.home" to "Home",
        "nav.dashboard" to "Dashboard",
        "nav.discover" to "Discover",
        "nav.charts" to "Birth Chart",
        "nav.matching" to "Matchmaking",
        "nav.panchang" to "Panchang",
        "nav.tools" to "Astrology Tools",
        "nav.reports" to "Life Reports",
        "nav.ai" to "AI Astrologer",
        "nav.consultants" to "Consultants",
        "nav.subscription" to "Store",
        "nav.profile" to "Profile",
        "nav.kundli_short" to "Kundli",
        "nav.experts_short" to "Experts",
        "nav.ai_chat" to "AI Chat",
        "nav.profile_settings" to "Profile & Settings",
        "header.subtitle" to "Modern Vedic & Cosmic Guidance",
        "header.GoPro" to "Upgrade",
        "header.ProActive" to "VIP Active",
        "header.select_language" to "SELECT LANGUAGE (15)",
        "common.sign_in" to "Sign In",
        "common.create_account" to "Create Account",
        "common.sign_in_register" to "Sign In / Register",
        "common.sign_out" to "Sign Out",
        "common.cancel" to "Cancel",
        "common.close" to "Close",
        "common.save" to "Save",
        "common.upgrade_now" to "Upgrade Now",
        "common.premium_only" to "Premium Only",
        "common.unlock_pro" to "Unlock Pro →",
        "common.free_tier" to "Free Tier",
        "common.pro_active" to "Pro Active",
        "home.welcome_to" to "WELCOME TO",
        "home.hero_title" to "Vedic Wisdom & Astrological Readings",
        "home.hero_desc" to "Unveil your sacred destiny through authentic Vedic ephemeris calculations, 27 Nakshatras, Lahiri Ayanamsa, and timeless planetary alignments.",
        "home.consult_astrologers" to "Consult Astrologers",
        "home.explore_birth_chart" to "Explore Birth Chart",
        "home.greeting" to "Namaste",
        "home.focusScore" to "Cosmic Alignment",
        "home.luckyWindow" to "Shubh Muhurat",
        "home.powerColor" to "Auspicious Color",
        "home.QuickActions" to "Explore Your Cosmic Blueprint",
        "home.daily_horoscope" to "Daily Horoscope",
        "home.janam_kundli" to "Your Janam Kundli",
        "home.kundli_match" to "Kundli Match",
        "home.readings_title" to "YOUR ASTROLOGY READINGS",
        "charts.badge" to "✦ BIRTH CHART",
        "charts.title" to "VEDIC BIRTH CHART (D1 KUNDLI)",
        "charts.vedic_sidereal" to "Vedic (Sidereal)",
        "charts.western_tropical" to "Western (Tropical)",
        "charts.ask_kundli" to "Ask about this Kundli",
        "charts.edit_birth_details" to "Edit Birth Details",
        "charts.planet_positions" to "PLANET POSITIONS",
        "charts.download_pdf" to "Unlock PDF Export (Premium)",
        "charts.download_pdf_unlocked" to "Download Birth Chart",
        "charts.share_pdf" to "Share PDF",
        "charts.pdf_locked_title" to "Birth Chart PDF Export & Share is a Premium Feature",
        "charts.pdf_locked_desc" to "Free and non-logged-in users can view charts on-screen. Sign in and upgrade to Premium to export or share your 4-page Birth Chart PDF.",
        "charts.north" to "North",
        "charts.south" to "South",
        "charts.east" to "East",
        "matching.badge" to "VEDIC ASHTAKOOT 36 GUNA MILAN",
        "matching.title" to "Kundli Matching & Synastry",
        "matching.subtitle" to "Enter accurate birth dates, times, and locations for both partners to dynamically compute their natal kundlis, Ashtakoot 36-Guna score, and Mangal Dosha checks.",
        "matching.groom_title" to "First Partner (Boy / Groom)",
        "matching.bride_title" to "Second Partner (Girl / Bride)",
        "matching.full_name" to "FULL NAME",
        "matching.birth_date" to "BIRTH DATE (YYYY-MM-DD)",
        "matching.birth_time" to "BIRTH TIME (HH:MM)",
        "matching.birth_place" to "BIRTH PLACE",
        "matching.clear_form" to "Clear Form",
        "matching.download_pdf" to "Unlock Match PDF (Premium)",
        "matching.download_pdf_unlocked" to "Download Match Dossier (PDF)",
        "matching.share_pdf" to "Share Match PDF",
        "matching.ask_ai" to "Ask AI Synastry",
        "matching.dual_charts" to "Dual Natal Kundli Comparison (Lagna Charts)",
        "matching.gate_title" to "Kundli Matching is a Premium Feature",
        "matching.gate_desc" to "Sign in and upgrade to Premium to unlock full 36-Guna Kundli Matching & Match Dossier PDF downloads.",
        "panchang.title" to "Vedic Panchang Calendar",
        "panchang.rahu_kaal" to "RAHU KAAL WINDOW",
        "panchang.abhijit_muhurat" to "ABHIJIT MUHURAT",
        "panchang.tithi_moon" to "TITHI & MOON PHASE",
        "panchang.current_month" to "Current Month",
        "panchang.all" to "All",
        "panchang.festivals" to "Festivals",
        "panchang.special_yogas" to "Special Yogas",
        "panchang.daily_details" to "Selected Day Panchang Details",
        "panchang.complete_daily" to "Complete Daily Panchang",
        "tools.title" to "33+ Vedic Astrology Calculators Directory",
        "tools.subtitle" to "Parashari, Jaimini, KP & Numerology calculators synchronized with active ephemeris.",
        "tools.search_hint" to "Search 33+ calculators (Vimshottari, KP, Lo Shu)...",
        "tools.all_tools" to "All Tools",
        "tools.info_guide" to "Info & Guide",
        "tools.calculate" to "Calculate →",
        "tools.ask_ai" to "Ask AI",
        "reports.title" to "Astrological Reports & Deep Insights",
        "reports.subtitle" to "Multi-chapter, calculation-grounded dossiers with structured tables and visual charts synthesized deterministically from Chitra Paksha sidereal ephemeris.",
        "reports.all_10" to "All 10 Reports",
        "reports.unlock_all" to "Unlock All Reports (Premium ₹59)",
        "reports.generate_view" to "Generate & View Dossier →",
        "reports.export_pdf" to "Export & Share PDF",
        "reports.export_doc" to "Export .doc (Word)",
        "reports.pdf_locked_msg" to "PDF Export & Share is locked for Free and non-logged-in users. Sign in and upgrade to Premium to export or share dossiers.",
        "ai.history" to "History",
        "ai.deep_think_on" to "Deep Think: ON",
        "ai.deep_think_off" to "Deep Think: OFF",
        "ai.ask_placeholder" to "Ask AstroRashi AI...",
        "ai.copy" to "Copy",
        "ai.copied" to "Copied",
        "ai.regenerate" to "Regenerate",
        "experts.faculty_badge" to "AstroRashi Certified Faculty",
        "experts.verified_scholars" to "100% Verified Vedic Scholars",
        "experts.title" to "EXPERT ASTROLOGERS",
        "experts.subtitle" to "Book dedicated 1-on-1 consultations with recognized Vedic scholars and specialists. The full-sized interactive consultation chat interface unlocks exclusively upon booking or for VIP members.",
        "experts.book_vip" to "Book 1-on-1 Consultation (Free VIP)",
        "experts.unlock_book" to "Unlock & Book",
        "experts.chat_locked" to "Chat Locked",
        "store.title" to "Manage Your Celestial Membership",
        "store.remove_ads_title" to "Remove All Ads Forever",
        "store.monthly" to "Monthly",
        "store.yearly" to "Yearly",
        "store.free_plan" to "Free Plan",
        "store.premium_plan" to "Premium Membership",
        "store.restore_purchases" to "Restore Purchases",
        "profile.account_title" to "AstroRashi Account",
        "profile.signin_subtitle" to "Sign in or create an account to save your birth profile, personal information, and consultation history.",
        "profile.privacy_note" to "No personal details or user profiles are saved or displayed until you sign in.",
        "profile.subscription_services" to "Subscription & Services",
        "profile.manage_subscription" to "Manage Subscription",
        "profile.app_settings" to "Application Settings",
        "profile.app_language" to "App Language",
        "profile.ephemeris_ayanamsa" to "Ephemeris Ayanamsa",
        "profile.house_system" to "House System",
        "profile.chart_style" to "Default Chart Style",
        "profile.notifications" to "Cosmic Alerts & Transit Reminders",
        "profile.account_privacy" to "Account & Privacy",
        "profile.privacy_policy" to "Privacy Policy & Data Rights",
        "profile.delete_account" to "Delete Account & Cloud Data",
        "profile.personal_info" to "Personal Information",
        "profile.birth_profile" to "Birth Profile & Vedic Context",
        "profile.astrology_hub" to "My Astrology Hub",
        "auth.welcome_back" to "Sign In to AstroRashi",
        "auth.create_free_account" to "Create Free Account",
        "auth.continue_google" to "Continue with Google",
        "auth.email_label" to "Email Address",
        "auth.password_label" to "Password",
        "auth.name_label" to "Full Name",
        "auth.forgot_password" to "Forgot Password?"
    )

    fun mapFor(language: LanguageCode): Map<String, String> = when (language) {
        LanguageCode.EN -> enStrings
        LanguageCode.HI -> IndicTranslationsGroup1.hi
        LanguageCode.HINGLISH -> IndicTranslationsGroup1.hinglish
        LanguageCode.BN -> IndicTranslationsGroup1.bn
        LanguageCode.MR -> IndicTranslationsGroup1.mr
        LanguageCode.GU -> IndicTranslationsGroup1.gu
        LanguageCode.TA -> IndicTranslationsGroup2.ta
        LanguageCode.TE -> IndicTranslationsGroup2.te
        LanguageCode.KN -> IndicTranslationsGroup2.kn
        LanguageCode.ML -> IndicTranslationsGroup2.ml
        LanguageCode.PA -> IndicTranslationsGroup2.pa
        LanguageCode.OR -> IndicTranslationsGroup3.orMap
        LanguageCode.AS -> IndicTranslationsGroup3.asMap
        LanguageCode.UR -> IndicTranslationsGroup3.ur
        LanguageCode.AR -> IndicTranslationsGroup3.ar
    }

    fun t(language: LanguageCode, key: String): String {
        val map = mapFor(language)
        return map[key] ?: enStrings[key] ?: key
    }
}
