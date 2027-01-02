package com.astronex.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.i18n.appT
import com.astronex.app.model.AISpecialist
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart
import com.astronex.app.model.NavTab
import com.astronex.app.model.TransitEvent
import com.astronex.app.model.UserProfile
import com.astronex.app.ui.components.charts.NorthIndianChart
import com.astronex.app.ui.components.layout.CompanyFooter
import com.astronex.app.ui.components.mystic.ZodiacCatalog
import com.astronex.app.ui.components.mystic.ZodiacSignData
import com.astronex.app.ui.theme.FontDisplay
import com.astronex.app.ui.theme.FontMono
import com.astronex.app.ui.theme.FontSans

private data class AstrologerConsultCard(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val prompt: String,
    val badgeColor: Color
)

private val CONSULT_SPECIALISTS = listOf(
    AstrologerConsultCard(
        id = "vedic",
        badge = "CLASSIC",
        title = "Vedic Master Astrologer",
        subtitle = "Janam Kundli, Dasha & planetary reading",
        prompt = "Give me a complete reading of my Janam Kundli and current Mahadasha.",
        badgeColor = Color(0xFFF97316)
    ),
    AstrologerConsultCard(
        id = "love",
        badge = "ROMANCE",
        title = "Love & Relationship Astrologer",
        subtitle = "7th house, Venus, marriage timing & partner bond",
        prompt = "Analyze my 7th house and Venus for love, marriage timing, and relationship harmony.",
        badgeColor = Color(0xFFEC4899)
    ),
    AstrologerConsultCard(
        id = "career",
        badge = "CAREER",
        title = "Career & Wealth Astrologer",
        subtitle = "10th house, Dhana yogas, job growth & finance",
        prompt = "Analyze my 10th house and Dhana yogas for career growth and wealth opportunities.",
        badgeColor = Color(0xFF10B981)
    ),
    AstrologerConsultCard(
        id = "match",
        badge = "MATCHING",
        title = "Kundli Milan & Marriage",
        subtitle = "36-Guna Ashtakoot, Manglik & compatibility",
        prompt = "Explain my Kundli Milan compatibility, Ashtakoot factors, and Manglik status.",
        badgeColor = Color(0xFFF43F5E)
    ),
    AstrologerConsultCard(
        id = "remedy",
        badge = "REMEDIES",
        title = "Dosha & Remedial Specialist",
        subtitle = "Sade Sati, Manglik, gemstones, mantras & charities",
        prompt = "Recommend authentic Vedic remedies, gemstones, and mantras for my active doshas.",
        badgeColor = Color(0xFFA855F7)
    )
)

private data class DashboardDossierEntry(
    val id: String,
    val title: String,
    val category: String,
    val icon: String,
    val description: String
)

private val DASHBOARD_REPORT_CATALOGUE = listOf(
    DashboardDossierEntry(
        id = "life_blueprint",
        title = "Life Insights & Cosmic Blueprint",
        category = "core",
        icon = "📜",
        description = "Complete Parashari Janam Kundli analysis, Lagna lord dignity, Moon Nakshatra psychology, and soul purpose."
    ),
    DashboardDossierEntry(
        id = "love_marriage",
        title = "Love, Marriage & Relational Destiny",
        category = "partner",
        icon = "❤️",
        description = "7th house, Navamsa (D9) spouse traits, Venus/Jupiter blessings, and auspicious marriage timing windows."
    ),
    DashboardDossierEntry(
        id = "career_wealth",
        title = "Career, Dharma & Financial Abundance",
        category = "core",
        icon = "💼",
        description = "10th house Dasamsa (D10) career trajectory, Dhana & Raja Yogas, promotion cycles, and business vs job analysis."
    ),
    DashboardDossierEntry(
        id = "dosha_remedies",
        title = "Complete Dosha & Remedial Audit",
        category = "remedy",
        icon = "🔱",
        description = "Manglik, Kaal Sarp, Shani Sade Sati, and Pitra Dosha evaluation with authentic Vedic cancellation rules and remedies."
    ),
    DashboardDossierEntry(
        id = "vimshottari_dasha",
        title = "120-Year Vimshottari Dasha Timeline",
        category = "timing",
        icon = "⏳",
        description = "Detailed Mahadasha and Antardasha planetary period roadmap with peak activation dates and life-stage themes."
    ),
    DashboardDossierEntry(
        id = "gemstone_rudraksha",
        title = "Gemstones, Rudraksha & Sacred Mantras",
        category = "remedy",
        icon = "💎",
        description = "Ratna Shastra prescription for your exact Lagna, auspicious metals, wearing muhurat, and Beej Mantra sadhana."
    ),
    DashboardDossierEntry(
        id = "varshaphala_annual",
        title = "Varshaphala (Annual Solar Return)",
        category = "timing",
        icon = "☀️",
        description = "Tajika annual horoscope, Muntha placement, Varsheshwar (Lord of the Year), and month-by-month forecast."
    ),
    DashboardDossierEntry(
        id = "gochar_transit",
        title = "Planetary Transits (Gochar) Forecast",
        category = "timing",
        icon = "🪐",
        description = "Live Jupiter, Saturn, Rahu, and Ketu transits over your natal Moon and Lagna with Vedha obstruction checks."
    ),
    DashboardDossierEntry(
        id = "ashtakoot_match",
        title = "Ashtakoot 36-Point Compatibility Report",
        category = "partner",
        icon = "🪷",
        description = "8-Koota Guna Milan matrix, Nadi & Bhakoot harmony, Kuja Dosha comparison, and relational guidance."
    ),
    DashboardDossierEntry(
        id = "numerology_loshu",
        title = "Numerology Blueprint & Lo Shu Grid",
        category = "core",
        icon = "🔢",
        description = "Mulank (Psychic Number), Bhagyank (Destiny Number), Lo Shu 9-square energy arrows, and name vibration audit."
    )
)

private data class FeatureShowcaseSlide(
    val id: String,
    val tabLabel: String,
    val tabEmoji: String,
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    val ctaLabel: String,
    val targetTab: NavTab,
    val metricValue: String,
    val metricSub: String
)

private val FEATURE_SHOWCASE_SLIDES = listOf(
    FeatureShowcaseSlide(
        id = "matching",
        tabLabel = "Kundli Matching",
        tabEmoji = "❤️",
        badge = "KUNDLI MATCHING",
        title = "36-Guna Milan & Marriage Synergy",
        description = "Evaluate deep marital harmony using authentic Vedic Ashtakoot 36-Guna scoring, Manglik Dosha cancellation rules, and Nadi/Bhakoot remedies.",
        highlights = listOf("Ashtakoot 36-Point Matrix", "Manglik & Nadi Dosha Check", "Instant Remedy Guidance"),
        ctaLabel = "Match Horoscopes Now",
        targetTab = NavTab.MATCHING,
        metricValue = "36 Gunas",
        metricSub = "ACCURACY"
    ),
    FeatureShowcaseSlide(
        id = "ai",
        tabLabel = "AI Vedic Advisor",
        tabEmoji = "✨",
        badge = "24/7 JYOTISH AI",
        title = "Ask Anything to Your Personal Vedic AI",
        description = "Instant, context-aware answers grounded in your exact Lagna, Moon Nakshatra, and active Vimshottari Mahadasha — available in 10 Indian languages.",
        highlights = listOf("5 Specialist Personas", "Live Dasha-Aware Answers", "10 Regional Languages"),
        ctaLabel = "Start AI Consultation",
        targetTab = NavTab.AI,
        metricValue = "24/7 Live",
        metricSub = "INSTANT JYOTISH"
    ),
    FeatureShowcaseSlide(
        id = "panchang",
        tabLabel = "Daily Calendar",
        tabEmoji = "📅",
        badge = "VEDIC CALENDAR",
        title = "Auspicious Muhurta, Tithi & Choghadiya",
        description = "Plan every important action with real-time Tithi, Nakshatra, Yoga, Karana, Rahu Kaal alerts, and Abhijit Muhurta windows for your city.",
        highlights = listOf("Rahu Kaal & Abhijit Windows", "Day & Night Choghadiya", "Hora Planetary Hours"),
        ctaLabel = "Explore Daily Calendar",
        targetTab = NavTab.PANCHANG,
        metricValue = "5 Angas",
        metricSub = "LIVE EPHEMERIS"
    ),
    FeatureShowcaseSlide(
        id = "reports",
        tabLabel = "Certified Dossiers",
        tabEmoji = "📄",
        badge = "10 LIFE DOSSIERS",
        title = "Comprehensive Multi-Page Vedic Reports",
        description = "Generate personalized dossiers covering your 120-Year Vimshottari Dasha timeline, Career & Wealth yogas, Marriage destiny, and Gemstone prescriptions.",
        highlights = listOf("10 Specialized Dossiers", "120-Year Dasha Roadmap", "Print-Ready PDF Export"),
        ctaLabel = "Browse All 10 Reports",
        targetTab = NavTab.REPORTS,
        metricValue = "10 Reports",
        metricSub = "CERTIFIED PDF"
    ),
    FeatureShowcaseSlide(
        id = "charts",
        tabLabel = "Interactive Kundli",
        tabEmoji = "🧭",
        badge = "DIVISIONAL CHARTS",
        title = "North/South Indian Kundli & Shodashvarga",
        description = "Inspect your Lagna (D1), Navamsa (D9), Dasamsa (D10), planetary degrees, retrograde markers, and nakshatra padas with precision Lahiri Ayanamsa.",
        highlights = listOf("North & South Chart Styles", "D1, D9, D10 & Varga Suite", "Exact Sidereal Degrees"),
        ctaLabel = "Open My Natal Chart",
        targetTab = NavTab.CHARTS,
        metricValue = "16 Vargas",
        metricSub = "LAHIRI SIDEREAL"
    )
)

private data class SignHoroscopeDigest(
    val summary: String,
    val compatibilityScore: Int,
    val luckyTimeWindow: String,
    val luckyColor: String,
    val luckyGemstone: String,
    val loveText: String,
    val loveScore: Int,
    val careerText: String,
    val careerScore: Int,
    val financeText: String,
    val financeScore: Int,
    val healthText: String,
    val healthScore: Int
)

private fun buildHoroscopeDigest(sign: ZodiacSignData, timeframe: String): SignHoroscopeDigest {
    val seed = sign.name.hashCode().let { if (it < 0) -it else it } + timeframe.hashCode()
    val harmony = 84 + (seed % 14)
    val summary = when (timeframe) {
        "Today" -> "Today's sidereal lunar transit harmonizes with ${sign.lord}, activating your ${sign.element} element with clarity, decisive momentum, and favorable dharmic synchronicities. Focus on high-priority commitments during your auspicious Abhijit window."
        "Weekly" -> "This week brings a constructive planetary trine to ${sign.name} (${sign.sanskrit}). Conversations around long-term goals, career alliances, and family harmony gain strong support from ${sign.lord}. Maintain steady discipline and honor your intuition."
        else -> "Throughout this monthly solar-lunar cycle, ${sign.name} (${sign.sanskrit}) enters an expansive phase of karmic realignment. Key houses governing dharma, relationships, and abundance receive favorable aspects—making this an ideal period to consolidate gains and practice daily mantra sadhana."
    }
    return SignHoroscopeDigest(
        summary = summary,
        compatibilityScore = harmony,
        luckyTimeWindow = "10:15 AM – 12:45 PM",
        luckyColor = sign.luckyColor.substringBefore(","),
        luckyGemstone = sign.gemstone.substringBefore(" ("),
        loveText = "Venus and the 7th house lord encourage heartfelt transparency and deeper emotional resonance with your partner or prospective match.",
        loveScore = 86 + (seed % 11),
        careerText = "10th house Karma Bhava indicators favor structured execution, leadership visibility, and strategic mentorship.",
        careerScore = 88 + (seed % 10),
        financeText = "Dhana Yoga alignments in the 2nd and 11th houses support prudent long-term investments and steady cash-flow growth.",
        financeScore = 85 + (seed % 12),
        healthText = "Pay mindful attention to ${sign.bodyPart}. Balanced prana, hydration, and regular rest keep your vitality strong.",
        healthScore = 87 + (seed % 10)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserDashboard(
    user: UserProfile,
    activeProfile: BirthProfile,
    natalChart: NatalChart,
    transits: List<TransitEvent>,
    specialists: List<AISpecialist>,
    onNavigateTab: (NavTab) -> Unit,
    onAskAI: (String) -> Unit,
    onSelectSpecialist: (String) -> Unit,
    onSwitchProfile: (String) -> Unit,
    hasGeneratedBirthChart: Boolean = false,
    onCreateBirthChart: () -> Unit = { onNavigateTab(NavTab.CHARTS) },
    modifier: Modifier = Modifier
) {
    val sun = remember(natalChart) { natalChart.planets.find { it.name.equals("Sun", ignoreCase = true) } }
    val moon = remember(natalChart) { natalChart.planets.find { it.name.equals("Moon", ignoreCase = true) } }
    val asc = natalChart.ascendant

    val zodiacList = ZodiacCatalog.SIGNS
    val initialSignIndex = remember(moon?.sign) {
        val idx = zodiacList.indexOfFirst { it.name.equals(moon?.sign, ignoreCase = true) }
        if (idx >= 0) idx else 4 // Default Leo (Simha)
    }

    var selectedSignIndex by remember(initialSignIndex) { mutableIntStateOf(initialSignIndex) }
    var selectedTimeframe by remember { mutableStateOf("Monthly") } // Today | Weekly | Monthly
    var aiPromptText by remember { mutableStateOf("") }
    var showFullHoroscopeModal by remember { mutableStateOf(false) }

    val selectedSign = zodiacList[selectedSignIndex]
    val horoscopePrediction = remember(selectedSign.id, selectedTimeframe) {
        buildHoroscopeDigest(selectedSign, selectedTimeframe)
    }

    val firstName = activeProfile.name
        .trim()
        .split(" ")
        .firstOrNull()
        ?.takeIf { it.isNotEmpty() }
        ?.uppercase() ?: "SEEKER"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("user_dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header: Greeting + NAMASTE, ARYA + Saved Profile Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Good Day, Cosmic Soul",
                color = Color(0xFF94A3B8),
                fontSize = 16.sp,
                fontFamily = FontSans,
                fontWeight = FontWeight.Bold
            )
            val greetingWord = appT("home.greeting").uppercase()
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) {
                        append("$greetingWord, ")
                    }
                    withStyle(SpanStyle(color = Color(0xFFF97316))) {
                        append(firstName)
                    }
                },
                fontSize = 24.sp,
                fontFamily = FontDisplay,
                fontWeight = FontWeight.Bold
            )

            if (user.savedProfiles.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    user.savedProfiles.forEach { profile ->
                        val isSelected = profile.id == activeProfile.id
                        Box(
                            modifier = Modifier
                                .testTag("switch_profile_${profile.id}")
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) Color(0x26F97316) else Color(0xFF131418)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFFF97316) else Color(0x22FFFFFF),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onSwitchProfile(profile.id) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${profile.name} (${profile.relation})",
                                color = if (isSelected) Color(0xFFFB923C) else Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 2. Vedic AI Insights Prompt Card (Matches Reference Screenshot 1:1)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF131418),
            border = BorderStroke(1.dp, Color(0x18FFFFFF))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "VEDIC AI INSIGHTS",
                        color = Color(0xFFF97316),
                        fontSize = 14.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "READY TO DECODE YOUR DESTINY?",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontFamily = FontDisplay,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 27.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = aiPromptText,
                        onValueChange = { aiPromptText = it },
                        placeholder = {
                            Text(
                                text = "Ask about your future...",
                                color = Color(0xFF64748B),
                                fontSize = 16.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_ai_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF97316),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1B1C22),
                            unfocusedContainerColor = Color(0xFF1B1C22)
                        )
                    )

                    Button(
                        onClick = {
                            val prompt = aiPromptText.ifBlank {
                                "Analyze my natal chart (${asc.sign} Lagna, ${moon?.sign ?: "Leo"} Moon) and current Dasha."
                            }
                            onAskAI(prompt)
                        },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("dashboard_ai_ask_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF97316),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Ask ↗",
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickTopics = listOf(
                        "❤️ Love" to "What does my 7th house and Venus reveal about my love life and marriage timing?",
                        "💼 Career" to "What does my 10th house and Saturn reveal about my career growth and promotions?",
                        "🌿 Health" to "How does my 6th house and current transit impact my vitality and wellness?",
                        "📈 Finance" to "Analyze my 2nd and 11th houses for wealth accumulation and financial yogas."
                    )
                    quickTopics.forEach { (label, prompt) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1B1C22))
                                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                                .clickable { onAskAI(prompt) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = Color(0xFFE2E8F0),
                                fontSize = 14.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 3. CONSULT ASTROLOGERS (5 Specialist Cards)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = appT("home.consult_astrologers").uppercase(),
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = FontDisplay,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pick a specialist mode to open directly into live astrologer chat",
                color = Color(0xFF94A3B8),
                fontSize = 16.sp,
                fontFamily = FontSans
            )

            CONSULT_SPECIALISTS.forEach { spec ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("consult_specialist_${spec.id}")
                        .clickable {
                            onSelectSpecialist(spec.id)
                            onAskAI(spec.prompt)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF131418),
                    border = BorderStroke(1.dp, Color(0x18FFFFFF))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(spec.badgeColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = spec.badgeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(spec.badgeColor.copy(alpha = 0.15f))
                                    .border(1.dp, spec.badgeColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = spec.badge,
                                    color = spec.badgeColor,
                                    fontSize = 14.sp,
                                    fontFamily = FontSans,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = spec.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontDisplay,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = spec.subtitle,
                            color = Color(0xFF94A3B8),
                            fontSize = 16.sp,
                            fontFamily = FontSans
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Open chat →",
                            color = Color(0xFFF97316),
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. YOUR HOROSCOPE — Interactive 12-Sign Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_horoscope_card"),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF131418),
            border = BorderStroke(1.dp, Color(0x18FFFFFF))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📌 ${appT("home.daily_horoscope").uppercase()} — ${selectedSign.name.uppercase()} (${selectedSign.sanskrit.uppercase()})",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontDisplay,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ruler: ${selectedSign.lord} • Element: ${selectedSign.element}",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            fontFamily = FontSans
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = {
                                selectedSignIndex =
                                    (selectedSignIndex - 1 + zodiacList.size) % zodiacList.size
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0x22F97316))
                                .border(1.dp, Color(0x55F97316), CircleShape)
                                .testTag("prev_zodiac_sign_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Sign",
                                tint = Color(0xFFF97316),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                selectedSignIndex = (selectedSignIndex + 1) % zodiacList.size
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0x22F97316))
                                .border(1.dp, Color(0x55F97316), CircleShape)
                                .testTag("next_zodiac_sign_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Sign",
                                tint = Color(0xFFF97316),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Timeframe Switcher (Today | Weekly | Monthly)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1B1C22))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Today", "Weekly", "Monthly").forEach { tf ->
                        val isSelected = selectedTimeframe == tf
                        Box(
                            modifier = Modifier
                                .testTag("horoscope_timeframe_$tf")
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFFF97316) else Color.Transparent)
                                .clickable { selectedTimeframe = tf }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tf,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 12-Sign Horizontal Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    zodiacList.forEachIndexed { idx, sign ->
                        val isSignSelected = idx == selectedSignIndex
                        Box(
                            modifier = Modifier
                                .testTag("dashboard_sign_chip_${sign.id}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSignSelected) Color(0x26F97316) else Color(0xFF1B1C22)
                                )
                                .border(
                                    1.dp,
                                    if (isSignSelected) Color(0xFFF97316) else Color(0x18FFFFFF),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedSignIndex = idx }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = sign.symbol, fontSize = 18.sp)
                                Text(
                                    text = sign.name,
                                    color = if (isSignSelected) Color(0xFFFB923C) else Color(0xFFCBD5E1),
                                    fontSize = 14.sp,
                                    fontFamily = FontSans,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = horoscopePrediction.summary,
                    color = Color(0xFFE2E8F0),
                    fontSize = 16.sp,
                    fontFamily = FontSans,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4 Metric Pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HoroscopeStatBadge("✨ ${horoscopePrediction.compatibilityScore}% Harmony")
                    HoroscopeStatBadge("⏰ ${horoscopePrediction.luckyTimeWindow}")
                    HoroscopeStatBadge("🎨 Color: ${horoscopePrediction.luckyColor}")
                    HoroscopeStatBadge("💎 Gem: ${horoscopePrediction.luckyGemstone}")
                }

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showFullHoroscopeModal = true },
                        modifier = Modifier.testTag("open_full_horoscope_modal_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF97316),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Read Full Horoscope & Charts >",
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1B1C22))
                            .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(12.dp))
                            .clickable {
                                onAskAI(
                                    "Provide a deep ${selectedTimeframe.lowercase()} transit forecast for my ${selectedSign.name} (${selectedSign.sanskrit}) sign."
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "✨ Ask AI Specialist",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 5. YOUR ASTROLOGY READINGS — All 10 Certified Dossiers
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = appT("home.readings_title"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontFamily = FontDisplay,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Complete Certified Reports & Deep Insights (10 Dossiers)",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontFamily = FontSans
                    )
                }
                Text(
                    text = "View all reports →",
                    color = Color(0xFFF97316),
                    fontSize = 14.sp,
                    fontFamily = FontSans,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .clickable { onNavigateTab(NavTab.REPORTS) }
                )
            }

            // Featured Dossier #1: LIFE INSIGHTS & COSMIC BLUEPRINT
            val featuredReport = DASHBOARD_REPORT_CATALOGUE.first()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_featured_report_card")
                    .clickable { onNavigateTab(NavTab.REPORTS) },
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF17141D),
                border = BorderStroke(1.dp, Color(0x44F97316))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = featuredReport.title.uppercase(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontFamily = FontDisplay,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = featuredReport.description,
                        color = Color(0xFFCBD5E1),
                        fontSize = 16.sp,
                        fontFamily = FontSans,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HoroscopeStatBadge("Lagna: ${asc.sign}")
                        HoroscopeStatBadge("Moon: ${moon?.sign ?: "Leo"}")
                        HoroscopeStatBadge("Sun: ${sun?.sign ?: "Virgo"}")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF97316))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Open Dossier →",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Remaining 9 Dossier Cards
            DASHBOARD_REPORT_CATALOGUE.drop(1).forEach { report ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_report_${report.id}")
                        .clickable { onNavigateTab(NavTab.REPORTS) },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF131418),
                    border = BorderStroke(1.dp, Color(0x18FFFFFF))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = report.icon, fontSize = 16.sp)
                                Text(
                                    text = report.category,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    fontFamily = FontMono,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Open →",
                                color = Color(0xFFF97316),
                                fontSize = 14.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = report.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontDisplay,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = report.description,
                            color = Color(0xFF94A3B8),
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }

        // 6. FeatureShowcaseBanner (5 Interactive Slides)
        FeatureShowcaseBanner(onNavigateTab = onNavigateTab)

        // 7. KUNDLI MATCH Quick Card (Matches Reference Screenshot 1:1)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_kundli_match_card"),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF131418),
            border = BorderStroke(1.dp, Color(0x18FFFFFF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = appT("home.kundli_match").uppercase(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = FontDisplay,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Discover your cosmic compatibility with Vedic astrology",
                    color = Color(0xFF94A3B8),
                    fontSize = 16.sp,
                    fontFamily = FontSans,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1B1C22))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Partner 1",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0x26F43F5E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Love Match",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1B1C22))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Partner 2",
                            tint = Color(0xFFF472B6),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1B1C22))
                            .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(12.dp))
                            .clickable { onNavigateTab(NavTab.MATCHING) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Girl Details",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF97316))
                            .clickable { onNavigateTab(NavTab.MATCHING) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Match Now",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 8. YOUR JANAM KUNDLI Card (Shown ONLY after a real birth chart is explicitly generated)
        if (!hasGeneratedBirthChart) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_janam_kundli_empty_card"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131418),
                border = BorderStroke(1.dp, Color(0x28F97316))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Your Janam Kundli",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = FontDisplay,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your personalized birth chart will appear here after you enter your birth details and calculate your chart.",
                        color = Color(0xFF94A3B8),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontFamily = FontSans,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onCreateBirthChart,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF97316),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_create_birth_chart_button")
                    ) {
                        Text(
                            text = "CREATE YOUR BIRTH CHART",
                            fontSize = 16.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_janam_kundli_card"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131418),
                border = BorderStroke(1.dp, Color(0x18FFFFFF))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🔶 ${appT("home.janam_kundli").uppercase()}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = FontDisplay,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeProfile.birthDate} • ${activeProfile.birthTime} • ${activeProfile.birthPlace}",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                fontFamily = FontSans
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    NorthIndianChart(
                        chart = natalChart,
                        size = 250.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KundliTriadBox(
                            label = "In ${asc.sign}",
                            sub = "ASCENDANT",
                            color = Color(0xFFF97316),
                            modifier = Modifier.weight(1f)
                        )
                        KundliTriadBox(
                            label = "In ${sun?.sign ?: "Virgo"}",
                            sub = "SUN SIGN",
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        KundliTriadBox(
                            label = "In ${moon?.sign ?: "Leo"}",
                            sub = "MOON SIGN",
                            color = Color(0xFFA855F7),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 9. AdMob Inline Adaptive Banner (Free Tier)
        InlineAdaptiveBanner(
            isAdFreeOrPremium = user.isAdFree || user.isPremium,
            screenId = "dashboard",
            testTag = "dashboard_ad_banner"
        )

        // 10. Company Footer
        CompanyFooter(onTabChange = onNavigateTab)
    }

    if (showFullHoroscopeModal) {
        FullHoroscopeModalDialog(
            sign = selectedSign,
            timeframe = selectedTimeframe,
            prediction = horoscopePrediction,
            natalChart = natalChart,
            onDismiss = { showFullHoroscopeModal = false },
            onAskAi = { prompt ->
                showFullHoroscopeModal = false
                onAskAI(prompt)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureShowcaseBanner(
    onNavigateTab: (NavTab) -> Unit
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    val slide = FEATURE_SHOWCASE_SLIDES[activeIndex]

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feature_showcase_banner"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF16131C),
        border = BorderStroke(1.dp, Color(0x33F97316))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top 5 Category Pill Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FEATURE_SHOWCASE_SLIDES.forEachIndexed { idx, item ->
                    val isSelected = idx == activeIndex
                    Box(
                        modifier = Modifier
                            .testTag("showcase_tab_${item.id}")
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) Color(0xFFF97316) else Color(0xFF1E1B26)
                            )
                            .clickable { activeIndex = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${item.tabEmoji} ${item.tabLabel.uppercase()}",
                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${slide.badge} ✦ Feature Spotlight",
                    color = Color(0xFFFB923C),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = FontSans,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0x22F97316),
                    border = BorderStroke(1.dp, Color(0x44F97316)),
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = slide.metricValue,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = FontDisplay,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = slide.metricSub,
                            color = Color(0xFFFB923C),
                            fontSize = 14.sp,
                            fontFamily = FontMono,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = slide.title,
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = FontDisplay,
                fontWeight = FontWeight.Bold,
                lineHeight = 27.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = slide.description,
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                fontFamily = FontSans,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slide.highlights.forEach { h ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1F1C28))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = h,
                            color = Color(0xFFE2E8F0),
                            fontSize = 14.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onNavigateTab(slide.targetTab) },
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(min = 48.dp)
                        .padding(end = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF97316),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "${slide.ctaLabel} →",
                        fontSize = 16.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        activeIndex = (activeIndex + 1) % FEATURE_SHOWCASE_SLIDES.size
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F1C28)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Spotlight",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoroscopeStatBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1B1C22))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = Color(0xFFE2E8F0),
            fontSize = 14.sp,
            fontFamily = FontSans,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun KundliTriadBox(
    label: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B1C22))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 16.sp,
            fontFamily = FontDisplay,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sub,
            color = Color(0xFF94A3B8),
            fontSize = 14.sp,
            fontFamily = FontMono,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FullHoroscopeModalDialog(
    sign: ZodiacSignData,
    timeframe: String,
    prediction: SignHoroscopeDigest,
    natalChart: NatalChart,
    onDismiss: () -> Unit,
    onAskAi: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .fillMaxHeight(0.86f)
                    .clickable(enabled = false) {}
                    .testTag("full_horoscope_modal"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF12101B),
                border = BorderStroke(1.dp, Color(0x44F97316))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = sign.symbol, fontSize = 28.sp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${sign.name} (${sign.sanskrit}) — $timeframe Forecast",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = FontDisplay,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ruler: ${sign.lord} • Element: ${sign.element}",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontSans
                                )
                            }
                        }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_full_horoscope_modal")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = prediction.summary,
                    color = Color(0xFFE2E8F0),
                    fontSize = 16.sp,
                    fontFamily = FontSans,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                HoroscopeDimensionSection("❤️ Love & Relationships", prediction.loveText, prediction.loveScore)
                Spacer(modifier = Modifier.height(10.dp))
                HoroscopeDimensionSection("💼 Career & Dharma", prediction.careerText, prediction.careerScore)
                Spacer(modifier = Modifier.height(10.dp))
                HoroscopeDimensionSection("💰 Finance & Abundance", prediction.financeText, prediction.financeScore)
                Spacer(modifier = Modifier.height(10.dp))
                HoroscopeDimensionSection("🌿 Health & Vitality", prediction.healthText, prediction.healthScore)

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    NorthIndianChart(
                        chart = natalChart,
                        size = 220.dp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onAskAi("Give me a complete Vedic remedy and transit breakdown for ${sign.name} (${sign.sanskrit}).")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF97316),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Consult AI Specialist on ${sign.name} Transit",
                        fontSize = 16.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun HoroscopeDimensionSection(
    title: String,
    body: String,
    score: Int
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1726),
        border = BorderStroke(1.dp, Color(0x22FFFFFF))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = FontDisplay,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$score%",
                    color = Color(0xFFF97316),
                    fontSize = 16.sp,
                    fontFamily = FontMono,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                fontFamily = FontSans,
                lineHeight = 22.sp
            )
        }
    }
}
