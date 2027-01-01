package com.astronex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.ads.AdsManager
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.VedicCalculators
import com.astronex.app.model.*
import com.astronex.app.ui.theme.*
import java.time.LocalDate

data class VedicToolItem(
    val id: String,
    val title: String,
    val category: String,
    val iconName: String,
    val description: String,
    val badge: String,
    val isFree: Boolean = false
)

// 34 Genuine Vedic & Cosmic Astrology Calculators (First 2 accessible on Free tier per plan comparison)
val VEDIC_TOOLS_DIRECTORY = listOf(
    VedicToolItem("dasha", "120-Year Vimshottari Dasha", "Timing & Dashas", "Timeline", "Sequential analysis of all 9 Mahadashas and active Antardashas mapped across your life journey.", "Core D1", isFree = true),
    VedicToolItem("sadesati", "Sade Sati Phase Calculator", "Timing & Dashas", "Alarm", "7.5-year Saturn transit over natal Moon (Rising, Peak, Setting) with precise remediation.", "Transit", isFree = true),
    VedicToolItem("kaalsarp", "Kaal Sarp Dosha Detector", "Doshas & Karma", "Warning", "Analysis of all 12 Kaal Sarp variations (Anant to Sheshnag) and nodal karmic blocks.", "Karmic"),
    VedicToolItem("manglik", "Manglik Dosha & Cancellation", "Doshas & Karma", "Favorite", "Kuja Dosha verification from Lagna & Moon in houses 1, 4, 7, 8, 12, with cancellations.", "Marriage"),
    VedicToolItem("pitradosha", "Pitra Dosha & Ancestral Karma", "Doshas & Karma", "Group", "Sun, Saturn, Rahu afflictions in 9th house and ancestral tarpan remedies.", "Karma"),
    VedicToolItem("gemstone", "Gemstone Prescription (Ratna)", "Remedies & Stones", "Diamond", "Ratna Shastra based on Lagna & 5th/9th lords, carat weight, metal, finger, and mantra.", "Prescription"),
    VedicToolItem("rudraksha", "Rudraksha & Sacred Beads", "Remedies & Stones", "Circle", "1 to 14 Mukhi Rudraksha prescription mapped to Lagna & Moon Nakshatra lords.", "Healing"),
    VedicToolItem("numerology", "Numerology & Lo Shu Grid", "Numerology & Names", "Grid", "Mulank, Bhagyank, Kua Number, Chaldean name vibration, and 3x3 Lo Shu planes.", "Lo Shu"),
    VedicToolItem("babynames", "Baby Names & Nakshatra Namakaran", "Numerology & Names", "ChildCare", "Phonetic Sanskrit syllables based on Moon Nakshatra pada for auspicious naming.", "Auspicious"),
    VedicToolItem("kp", "KP System Sub-Lord (1-249)", "Advanced Jyotish", "Tune", "Krishnamurti Paddhati cuspal sub-lords & live ruling planets for event timing.", "Precision"),
    VedicToolItem("jaimini", "Jaimini Astrology & Chara Karakas", "Advanced Jyotish", "Star", "8 Chara Karakas, Atmakaraka, Karakamsa Ishta Devata, and Arudha Lagna analysis.", "Jaimini"),
    VedicToolItem("prashna", "Prashna Horary Oracle (1-249)", "Advanced Jyotish", "Help", "Instant horary query resolution using interactive number 1 to 249 and KP Sub-Lords.", "Horary"),
    VedicToolItem("varshphal", "Varshphala Annual Solar Return", "Timing & Dashas", "WbSunny", "Tajika annual chart evaluation, Muntha sign & house, and Lord of the Year.", "Solar Return"),
    VedicToolItem("ashtakavarga", "Ashtakavarga SAV & BAV Matrix", "Advanced Jyotish", "TableChart", "Sarvashtakavarga 337-bindu distribution across 12 signs for transit potency.", "Ephemeris"),
    VedicToolItem("shadbala", "Shadbala Planetary Strength", "Advanced Jyotish", "Bolt", "Six-fold planetary potency (Sthana, Dig, Kala, Cheshta, Naisargika rupas).", "Potency"),
    VedicToolItem("navamsa", "Navamsa (D9) Marriage Chart", "Advanced Jyotish", "AutoAwesome", "Divisional D9 Lagna, Vargottama planets, and inner matrimonial stability.", "D9 Chart"),
    VedicToolItem("dasamsa", "Dasamsa (D10) Career Matrix", "Advanced Jyotish", "Work", "10th divisional career chart showing vocational authority and societal prestige.", "D10 Career"),
    VedicToolItem("bhavachalit", "Bhava Chalit Cusp Shift", "Advanced Jyotish", "Layers", "Sripati mid-cusp house table highlighting planets shifting across houses.", "Sripati"),
    VedicToolItem("yogas", "Parashari Raja & Dhana Yogas", "Advanced Jyotish", "WorkspacePremium", "Detects classical Kendra-Trikona Raja Yogas and wealth combinations.", "Yogas"),
    VedicToolItem("choghadiya", "Daily Choghadiya Muhurat", "Timing & Dashas", "Schedule", "8 daytime & 8 night-time Amrit, Shubh, Labh & Rog muhurat slots for your city.", "Muhurat"),
    VedicToolItem("hora", "24-Hour Planetary Hora Clock", "Timing & Dashas", "AccessTime", "Hourly Sun, Venus, Mercury, Moon, Saturn, Jupiter & Mars activity windows.", "Hora"),
    VedicToolItem("gowri", "Gowri Calendar Timings", "Timing & Dashas", "CalendarMonth", "Traditional South Indian 8-part auspicious Amirtha, Dhanam & Uthi windows.", "Gowri"),
    VedicToolItem("nakshatrapada", "Janma Nakshatra & Pada Explorer", "Numerology & Names", "NightsStay", "Full Nakshatra Pada, Gana, Yoni, Nadi, deity, element & syllable dossier.", "Nakshatra"),
    VedicToolItem("tarabala", "Daily Tara Bala (9-Star Transit)", "Timing & Dashas", "Star", "Computes today's 9-Tara synergy (Sampat, Kshema, Sadhaka, Mitra) from Birth Star.", "Transit"),
    VedicToolItem("chandrabala", "Daily Chandra Bala Calculator", "Timing & Dashas", "Brightness2", "Evaluates today's Moon transit house from your natal Janma Rashi & Chandrashtama.", "Lunar"),
    VedicToolItem("ishta_kashta", "Ishta & Kashta Phala Strength", "Advanced Jyotish", "Balance", "Measures benefic vs challenging planetary delivery per Graha dignity.", "Phala"),
    VedicToolItem("panchamahapurusha", "Pancha Mahapurusha Yoga Audit", "Doshas & Karma", "MilitaryTech", "Checks Ruchaka, Bhadra, Hamsa, Malavya, and Sasa Kendra placements.", "5 Yogas"),
    VedicToolItem("gajakesari", "Gajakesari & Chandra-Mangala", "Advanced Jyotish", "TrendingUp", "Audits Jupiter-Moon angular elevation and Mars-Moon wealth momentum.", "Prosperity"),
    VedicToolItem("grahan_shrapit", "Grahan & Shrapit Dosha Audit", "Doshas & Karma", "Security", "Detects Sun/Moon nodal eclipses and Saturn-Rahu karmic conjunctions.", "Dosha"),
    VedicToolItem("nadi_compat", "Nakshatra Porutham & Nadi Check", "Numerology & Names", "Favorite", "Compare any 2 Nakshatras for Nadi, Gana, Yoni & Tara harmony.", "Synastry"),
    VedicToolItem("loshu_compat", "Birthdate Life-Path Synergy", "Numerology & Names", "Grid", "Compare Mulank & Bhagyank compatibility percentage between two birthdates.", "Synergy"),
    VedicToolItem("upapada", "Jaimini Upapada & Arudha Lagna", "Advanced Jyotish", "AutoAwesome", "Calculates Arudha Lagna (AL) public image and Upapada (UL) marriage pillar.", "Jaimini UL"),
    VedicToolItem("kalsarpa_mantra", "Personal Dasha Mantra Planner", "Remedies & Stones", "SelfImprovement", "Customizes daily 108-count Beej mantra sadhana for active Mahadasha & Lagna.", "Sadhana"),
    VedicToolItem("transit_gochar", "Live Planetary Gochar Forecast", "Timing & Dashas", "Public", "Personal Saturn, Jupiter, Rahu & Ketu transit house effects on your natal chart.", "Gochar")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolsDirectoryScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    isAuthenticated: Boolean = false,
    onNavigateTab: (NavTab) -> Unit,
    onAskAI: (prompt: String) -> Unit
) {
    val hasDisplayProfile = isAuthenticated && activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeToolDetail by remember { mutableStateOf<VedicToolItem?>(null) }
    var activeToolGuide by remember { mutableStateOf<VedicToolItem?>(null) }

    val categories = listOf("All", "Timing & Dashas", "Doshas & Karma", "Remedies & Stones", "Numerology & Names", "Advanced Jyotish")

    val chart = remember(activeProfile) {
        AstrologyCalculator.calculateNatalChart(activeProfile, "sidereal")
    }
    val moon = remember(chart) { chart.planets.find { it.name == "Moon" } }
    val dashaData = remember(activeProfile, moon) {
        AstrologyCalculator.calculateVimshottariDasha(activeProfile.birthDate, moon?.fullDegree ?: 45.0)
    }
    val kaalSarpData = remember(chart) { AstrologyCalculator.calculateKaalSarpDosha(chart) }
    val sadeSatiData = remember(chart) { AstrologyCalculator.calculateSadeSati(chart) }

    val filteredTools = remember(searchQuery, selectedCategory) {
        VEDIC_TOOLS_DIRECTORY.filter { tool ->
            val matchesCat = selectedCategory == "All" || tool.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                tool.title.lowercase().contains(searchQuery.lowercase()) ||
                tool.description.lowercase().contains(searchQuery.lowercase()) ||
                tool.badge.lowercase().contains(searchQuery.lowercase())
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("tools_directory_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header Banner & Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            AstroPrimary.copy(alpha = 0.14f),
                            MysticViolet.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(1.dp, AstroPrimary.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Build, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(20.dp))
                Text(
                    text = com.astronex.app.i18n.appT("tools.title"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSerif
                )
            }
            val profileContextNote = if (hasDisplayProfile) " (${activeProfile.name})" else ""
            Text(
                text = "${com.astronex.app.i18n.appT("tools.subtitle")}$profileContextNote (${if (user.isPremium) "All Unlocked" else "2 Free Tools • Pro Unlocks All"}).",
                color = AstroTextSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            // Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = AstroTextSecondary, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp, fontFamily = FontSans),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("tools_search_input"),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = com.astronex.app.i18n.appT("tools.search_hint"),
                                color = AstroTextSecondary,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = AstroTextSecondary,
                        modifier = Modifier.size(16.dp).clickable { searchQuery = "" }
                    )
                }
            }

            // Category Filter Pills
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val active = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) AstroPrimary else Color.White.copy(alpha = 0.05f))
                            .border(
                                1.dp,
                                if (active) AstroPrimary else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(999.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("tools_cat_${cat.lowercase().replace(" ", "_")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (cat == "All") com.astronex.app.i18n.appT("tools.all_tools") else cat,
                            color = if (active) Color.White else AstroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Free-Tier Premium Banner (Responsive so text never gets crushed next to CTA)
        if (!user.isPremium) {
            val freeCount = remember { VEDIC_TOOLS_DIRECTORY.count { it.isFree } }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(MysticGold.copy(alpha = 0.12f), Color(0xFF17140E))
                        )
                    )
                    .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("tools_free_tier_banner")
            ) {
                val isCompact = maxWidth < 460.dp
                if (isCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MysticGold,
                                modifier = Modifier.size(20.dp).padding(top = 2.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Advanced Astrology Tools Are Premium Features",
                                    color = MysticGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Free tier gives access to $freeCount core calculators. Upgrade to Premium for all ${VEDIC_TOOLS_DIRECTORY.size} specialized Vedic calculators.",
                                    color = AstroTextSecondary,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MysticOrange)
                                .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("tools_upgrade_now_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = com.astronex.app.i18n.appT("common.upgrade_now"),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MysticGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Advanced Astrology Tools Are Premium Features",
                                    color = MysticGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Free tier gives access to $freeCount core calculators. Upgrade to Premium for all ${VEDIC_TOOLS_DIRECTORY.size} specialized Vedic calculators.",
                                    color = AstroTextSecondary,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MysticOrange)
                                .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("tools_upgrade_now_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = com.astronex.app.i18n.appT("common.upgrade_now"),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        InlineAdaptiveBanner(isAdFreeOrPremium = user.isAdFree || user.isPremium, screenId = "tools")

        // 2. Calculators Grid / List
        val launchCalculator: (VedicToolItem, Boolean) -> Unit = { tool, isUnlocked ->
            if (!isUnlocked) {
                onNavigateTab(NavTab.SUBSCRIPTION)
            } else {
                val adFreeOrPrem = user.isAdFree || user.isPremium
                if (activity != null && !adFreeOrPrem) {
                    AdsManager.showInterstitialIfAllowed(
                        activity = activity,
                        isAdFreeOrPremium = adFreeOrPrem,
                        screenId = "tools"
                    ) {
                        activeToolDetail = tool
                    }
                } else {
                    activeToolDetail = tool
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filteredTools.forEach { tool ->
                val isUnlocked = tool.isFree || user.isPremium
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF131418))
                        .border(
                            1.dp,
                            if (isUnlocked) Color.White.copy(alpha = 0.1f) else MysticGold.copy(alpha = 0.25f),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { launchCalculator(tool, isUnlocked) }
                        .padding(16.dp)
                        .testTag("tool_card_${tool.id}"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isUnlocked) AstroPrimary.copy(alpha = 0.15f) else MysticGold.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (tool.iconName) {
                                        "Timeline" -> Icons.Default.Timeline
                                        "Alarm" -> Icons.Default.Alarm
                                        "Warning" -> Icons.Default.Warning
                                        "Favorite" -> Icons.Default.Favorite
                                        "Diamond" -> Icons.Default.Diamond
                                        "Grid" -> Icons.Default.GridOn
                                        "Tune" -> Icons.Default.Tune
                                        "Star" -> Icons.Default.Star
                                        "Work" -> Icons.Default.Work
                                        "Schedule", "AccessTime" -> Icons.Default.Schedule
                                        else -> Icons.Default.Calculate
                                    },
                                    contentDescription = null,
                                    tint = if (isUnlocked) AstroPrimary else MysticGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = tool.title,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontSerif
                                )
                                Text(
                                    text = tool.category,
                                    color = AstroTextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!isUnlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "Pro", tint = MysticGold, modifier = Modifier.size(13.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (tool.isFree) AstroSuccess.copy(alpha = 0.16f) else MysticGold.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (tool.isFree) "FREE" else tool.badge,
                                    color = if (tool.isFree) AstroSuccess else MysticGold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = tool.description,
                        color = Color(0xFFCBD5E1),
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )

                    if (!isUnlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MysticGold.copy(alpha = 0.12f))
                                .border(1.dp, MysticGold.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MysticGold,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Premium Tool",
                                    color = MysticGold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0E1420))
                                .border(1.dp, AstroPrimary.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { activeToolGuide = tool }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("tool_info_button_${tool.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ ${com.astronex.app.i18n.appT("tools.info_guide")}",
                                color = AstroPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MysticOrange)
                                .clickable { launchCalculator(tool, isUnlocked) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("tool_calculate_button_${tool.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isUnlocked) com.astronex.app.i18n.appT("tools.calculate") else com.astronex.app.i18n.appT("common.unlock_pro"),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Tool Detail / Interactive Calculator Modal Dialog
    if (activeToolDetail != null) {
        val tool = activeToolDetail!!
        Dialog(
            onDismissRequest = { activeToolDetail = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var prashnaNumInput by remember(tool.id) { mutableStateOf("108") }
            var numerologyNameInput by remember(tool.id, hasDisplayProfile) { mutableStateOf(if (hasDisplayProfile) activeProfile.name else "") }
            var numerologyDobInput by remember(tool.id) { mutableStateOf(activeProfile.birthDate) }
            var varshphalaYearInput by remember(tool.id) { mutableStateOf(LocalDate.now().year.toString()) }
            var partnerDobCompareInput by remember(tool.id) { mutableStateOf("1997-04-19") }
            var nakIdxA by remember(tool.id) { mutableIntStateOf(0) }
            var nakIdxB by remember(tool.id) { mutableIntStateOf(3) }

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .heightIn(max = 680.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, AstroPrimary, RoundedCornerShape(20.dp))
                    .padding(20.dp)
                    .testTag("tool_calculator_dialog"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasDisplayProfile) "Active Profile: ${activeProfile.name}" else "Active Birth Coordinates: ${activeProfile.birthDate}",
                            color = AstroPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .clickable { activeToolDetail = null }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("close_tool_dialog_button")
                    ) {
                        Text("✕ Close", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (tool.id) {
                        "dasha" -> {
                            Text("Current Mahadasha: ${dashaData.currentMahadasha}", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Active Antardasha: ${dashaData.currentAntardasha}", color = Color.White, fontSize = 16.sp)
                            Text("Balance at Birth: ${dashaData.balanceYearsAtBirth} years", color = AstroTextSecondary, fontSize = 16.sp)
                            Text("120-Year Mahadasha Sequence:", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            dashaData.mahadashas.forEach { m ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (m.isCurrent) AstroPrimary.copy(alpha = 0.18f) else Color(0xFF0C0D10))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${m.lord} (${m.durationYears}y)", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("${m.startDate} — ${m.endDate}", color = AstroPrimary, fontSize = 14.sp, fontFamily = FontMono)
                                }
                            }
                        }
                        "sadesati" -> {
                            Text(
                                text = "Sade Sati Status: ${if (sadeSatiData.isActive) "Active (Shani Transit over Natal Moon)" else "Not Currently Active"}",
                                color = if (sadeSatiData.isActive) AstroDanger else AstroSuccess,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Natal Moon Sign: ${sadeSatiData.natalMoonSign}", color = Color.White, fontSize = 16.sp)
                            sadeSatiData.phases.forEach { p ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0C0D10))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(p.phase, color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Duration: ${p.approxPeriod}", color = AstroTextSecondary, fontSize = 14.sp, fontFamily = FontMono)
                                    Text(p.focus, color = Color(0xFFCBD5E1), fontSize = 14.sp)
                                }
                            }
                        }
                        "kaalsarp" -> {
                            Text(
                                text = "Kaal Sarp Yoga: ${kaalSarpData.typeName}",
                                color = if (kaalSarpData.isPresent) AstroDanger else AstroSuccess,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(kaalSarpData.description, color = Color(0xFFCBD5E1), fontSize = 16.sp, lineHeight = 22.sp)
                            if (kaalSarpData.remedies.isNotEmpty()) {
                                Text("Remedial Guidance:", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                kaalSarpData.remedies.forEach { r ->
                                    Text("• $r", color = AstroTextSecondary, fontSize = 16.sp)
                                }
                            }
                        }
                        "prashna" -> {
                            val num = (prashnaNumInput.toIntOrNull() ?: 108).coerceIn(1, 249)
                            val kpRes = AstrologyCalculator.calculateKpHorary(num)
                            val rulings = AstrologyCalculator.calculateKpRulingPlanetsNow(activeProfile.latitude, activeProfile.longitude)
                            OutlinedTextField(
                                value = prashnaNumInput,
                                onValueChange = { v -> if (v.length <= 3 && v.all { it.isDigit() }) prashnaNumInput = v },
                                label = { Text("Enter Horary Number (1 – 249)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("prashna_number_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = AstroPrimary,
                                    unfocusedBorderColor = AstroBorder
                                )
                            )
                            Text("Prashna Ascendant (#$num): ${kpRes.sign} ${kpRes.startingDegree}°", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Nakshatra: ${kpRes.nakshatra} • Star Lord: ${kpRes.starLord} • Sub-Lord: ${kpRes.subLord}", color = Color.White, fontSize = 16.sp)
                            Text("Current Ruling Planets: Day=${rulings.dayLord}, Moon Star=${rulings.moonStarLord}, Lagna=${rulings.ascendantSignLord}", color = AstroTextSecondary, fontSize = 16.sp)
                            val subMatchesRuling = kpRes.subLord in listOf(rulings.dayLord, rulings.moonStarLord, rulings.ascendantSignLord)
                            Text(
                                text = if (subMatchesRuling) "Verdict: Favourable Horary Alignment — Sub-lord resonates with current Ruling Planets." else "Verdict: Requires Patient Timing — Wait for Sub-Lord ${kpRes.subLord} transit resonance.",
                                color = if (subMatchesRuling) AstroSuccess else MysticGold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        "numerology" -> {
                            OutlinedTextField(
                                value = numerologyNameInput,
                                onValueChange = { numerologyNameInput = it },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AstroPrimary, unfocusedBorderColor = AstroBorder)
                            )
                            OutlinedTextField(
                                value = numerologyDobInput,
                                onValueChange = { numerologyDobInput = it },
                                label = { Text("Birth Date (YYYY-MM-DD)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AstroPrimary, unfocusedBorderColor = AstroBorder)
                            )
                            val numRes = VedicCalculators.computeNumerology(numerologyNameInput, numerologyDobInput)
                            Text("Mulank: ${numRes.mulank} • Bhagyank: ${numRes.bhagyank} • Kua: ${numRes.kuaNumber} • Name No.: ${numRes.chaldeanNameNumber}", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(numRes.insight, color = Color(0xFFCBD5E1), fontSize = 16.sp)
                            // 3x3 Lo Shu Grid
                            val rows = listOf(listOf(4, 9, 2), listOf(3, 5, 7), listOf(8, 1, 6))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                rows.forEach { rowDigits ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        rowDigits.forEach { digit ->
                                            val count = numRes.loShuCounts[digit] ?: 0
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (count > 0) AstroPrimary.copy(alpha = 0.2f) else Color(0xFF0C0D10))
                                                    .border(1.dp, if (count > 0) AstroPrimary else Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (count > 0) digit.toString().repeat(count) else "($digit)",
                                                    color = if (count > 0) Color.White else AstroTextSecondary,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            numRes.activePlanes.forEach { plane ->
                                Text("• $plane", color = AstroSuccess, fontSize = 16.sp)
                            }
                        }
                        "babynames" -> {
                            val baby = VedicCalculators.computeBabyNames(chart)
                            Text("Janma Nakshatra: ${baby.nakshatra} (Pada ${baby.pada}) • Rashi: ${baby.rashi}", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Auspicious Syllables: ${baby.syllables.joinToString(", ")}", color = Color.White, fontSize = 16.sp)
                            Text("Boy Names: ${baby.boyNames.joinToString(", ")}", color = Color(0xFF38BDF8), fontSize = 16.sp)
                            Text("Girl Names: ${baby.girlNames.joinToString(", ")}", color = Color(0xFFF472B6), fontSize = 16.sp)
                        }
                        "varshphal" -> {
                            OutlinedTextField(
                                value = varshphalaYearInput,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) varshphalaYearInput = it },
                                label = { Text("Solar Return Year") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AstroPrimary, unfocusedBorderColor = AstroBorder)
                            )
                            val yr = varshphalaYearInput.toIntOrNull() ?: LocalDate.now().year
                            val v = VedicCalculators.computeVarshphala(activeProfile, chart, yr)
                            Text("Target Year: ${v.targetYear} (Age ${v.completedAge})", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Muntha Sign: ${v.munthaSign} (House ${v.munthaHouse}, Lord ${v.munthaLord})", color = Color.White, fontSize = 16.sp)
                            Text("Varshesha (Lord of Year): ${v.yearLord}", color = AstroPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(v.verdict, color = Color(0xFFCBD5E1), fontSize = 16.sp)
                        }
                        "nadi_compat" -> {
                            val allNaks = AstrologyCalculator.NAKSHATRAS
                            val n1 = allNaks[nakIdxA.coerceIn(0, allNaks.lastIndex)]
                            val n2 = allNaks[nakIdxB.coerceIn(0, allNaks.lastIndex)]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(onClick = { nakIdxA = (nakIdxA + 1) % allNaks.size }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E212D))) {
                                    Text("Star 1: ${n1.name}", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(onClick = { nakIdxB = (nakIdxB + 1) % allNaks.size }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E212D))) {
                                    Text("Star 2: ${n2.name}", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            val nadiSafe = n1.nadi != n2.nadi
                            val ganaMatch = n1.gana == n2.gana || (n1.gana != "Rakshasa" && n2.gana != "Rakshasa")
                            Text(
                                text = "Nadi Check: ${n1.nadi} vs ${n2.nadi} -> ${if (nadiSafe) "Favourable (8/8)" else "Same Nadi Caution (Check Sign Exception)"}",
                                color = if (nadiSafe) AstroSuccess else AstroDanger,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Gana Compatibility: ${n1.gana} & ${n2.gana} (${if (ganaMatch) "Harmonious" else "Temperament Adjustment Advised"})", color = Color(0xFFCBD5E1), fontSize = 16.sp)
                            Text("Yoni Symbols: ${n1.yoni} & ${n2.yoni}", color = MysticGold, fontSize = 16.sp)
                        }
                        "loshu_compat" -> {
                            OutlinedTextField(
                                value = partnerDobCompareInput,
                                onValueChange = { partnerDobCompareInput = it },
                                label = { Text("Partner Birth Date (YYYY-MM-DD)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AstroPrimary, unfocusedBorderColor = AstroBorder)
                            )
                            val selfNum = VedicCalculators.computeNumerology(activeProfile.name, activeProfile.birthDate)
                            val partNum = VedicCalculators.computeNumerology("Partner", partnerDobCompareInput)
                            val overlap = (1..9).count { (selfNum.loShuCounts[it] ?: 0) > 0 && (partNum.loShuCounts[it] ?: 0) > 0 }
                            val synergyPct = (55 + overlap * 5).coerceAtMost(98)
                            Text("Numerology Synergy Score: $synergyPct%", color = AstroSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Your Mulank/Bhagyank: ${selfNum.mulank}/${selfNum.bhagyank} • Partner: ${partNum.mulank}/${partNum.bhagyank}", color = Color.White, fontSize = 16.sp)
                        }
                        else -> {
                            val out = VedicCalculators.evaluateGenericTool(tool.id, activeProfile, chart)
                            val headlineColor = when (out.statusColorKey) {
                                "green" -> AstroSuccess
                                "red" -> AstroDanger
                                "cyan" -> AstroPrimary
                                else -> MysticGold
                            }
                            Text(out.headline, color = headlineColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                out.metrics.forEach { (k, v) ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF0C0D10))
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) {
                                        Text(k, color = AstroTextSecondary, fontSize = 14.sp)
                                        Text(v, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            out.findings.forEach { f ->
                                Text("• $f", color = Color(0xFFCBD5E1), fontSize = 16.sp, lineHeight = 22.sp)
                            }
                            if (out.remedies.isNotEmpty()) {
                                Text("Remedial Notes:", color = MysticGold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                out.remedies.forEach { r ->
                                    Text("✦ $r", color = AstroTextSecondary, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstroPrimary)
                            .clickable {
                                val targetLabel = if (hasDisplayProfile) activeProfile.name else "my chart"
                                val prompt = "Provide a detailed astrological consultation on ${tool.title} for $targetLabel (${chart.ascendant.sign} Lagna, Moon in ${moon?.sign})."
                                onAskAI(prompt)
                                activeToolDetail = null
                                onNavigateTab(NavTab.AI)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("tool_ask_ai_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ask AI Oracle about ${tool.title}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // Tool Info & Classical Guide Dialog
    if (activeToolGuide != null) {
        val guideTool = activeToolGuide!!
        val guideUnlocked = guideTool.isFree || user.isPremium
        Dialog(
            onDismissRequest = { activeToolGuide = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, AstroPrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
                    .testTag("tool_guide_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = guideTool.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontSerif
                        )
                        Text(
                            text = "${guideTool.category} • ${if (guideTool.isFree) "Included in Free Tier" else "Premium Tool (${guideTool.badge})"}",
                            color = if (guideTool.isFree) AstroSuccess else MysticGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .clickable { activeToolGuide = null }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("close_tool_guide_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕ Close", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                Text(
                    text = guideTool.description,
                    color = Color(0xFFE2E8F0),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SYNCHRONIZED CHART INPUTS",
                        color = AstroPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (hasDisplayProfile) "• Profile: ${activeProfile.name} (${activeProfile.birthDate}, ${activeProfile.birthTime})" else "• Birth Ephemeris: ${activeProfile.birthDate}, ${activeProfile.birthTime}",
                        color = AstroTextSecondary,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "• Lagna: ${chart.ascendant.sign} • Moon Sign: ${moon?.sign ?: "N/A"}",
                        color = AstroTextSecondary,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "• Methodology: Sidereal Lahiri Ayanamsa ephemeris calculations",
                        color = AstroTextSecondary,
                        fontSize = 16.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0E1420))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .clickable {
                                val targetDesc = if (hasDisplayProfile) "${activeProfile.name}'s chart" else "my chart"
                                val prompt = "Explain how ${guideTool.title} applies to $targetDesc (${chart.ascendant.sign} Lagna, Moon in ${moon?.sign})."
                                onAskAI(prompt)
                                activeToolGuide = null
                                onNavigateTab(NavTab.AI)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✦ ${com.astronex.app.i18n.appT("tools.ask_ai")}",
                            color = AstroPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MysticOrange)
                            .clickable {
                                activeToolGuide = null
                                if (guideUnlocked) {
                                    activeToolDetail = guideTool
                                } else {
                                    onNavigateTab(NavTab.SUBSCRIPTION)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (guideUnlocked) com.astronex.app.i18n.appT("tools.calculate") else com.astronex.app.i18n.appT("common.unlock_pro"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
