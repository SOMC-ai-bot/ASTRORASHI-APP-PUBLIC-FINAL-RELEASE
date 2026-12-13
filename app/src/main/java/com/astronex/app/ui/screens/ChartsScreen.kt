package com.astronex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.*
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.BirthChartPdfGenerator

private val OrangeAccent = Color(0xFFF97316)
private val EmeraldGreen = Color(0xFF10B981)
private val RoseBadge = Color(0xFFFB7185)
private val DarkCardBg = Color(0xFF0C0D12)
private val PanelBorder = Color(0xFF1E2230)

private val PLANET_ICONS = mapOf(
    "Sun" to "☀️",
    "Moon" to "🌙",
    "Mars" to "🔴",
    "Mercury" to "💚",
    "Jupiter" to "🟡",
    "Venus" to "💎",
    "Saturn" to "🪐",
    "Rahu" to "🌑",
    "Ketu" to "☄️",
    "Uranus" to "🌀",
    "Neptune" to "🌊",
    "Pluto" to "🔮"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartsScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    natalChart: NatalChart,
    chartSystem: String,
    transits: List<TransitEvent>,
    onSetChartSystem: (String) -> Unit,
    onSwitchProfile: (String) -> Unit,
    onAddProfile: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onAskAI: (String) -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    defaultChartStyle: String = "north",
    isAuthenticated: Boolean = false,
    hasUnsavedGuestChartEdits: Boolean = false,
    onEditActiveProfile: ((name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, latitude: Double, longitude: Double, timezone: String, gender: String?) -> Unit)? = null,
    onSaveToProfile: (() -> String?)? = null
) {
    val context = LocalContext.current
    val isVedic = chartSystem != "tropical" && chartSystem != "western"
    var chartStyle by remember(defaultChartStyle) { mutableStateOf(defaultChartStyle) }
    var subChartTab by remember { mutableStateOf("lagna") }
    var selectedPlanets by remember { mutableStateOf(listOf<String>()) }
    var activeAnalysisTab by remember { mutableStateOf("grahas") }
    var showDownloadModal by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showEditBirthDialog by remember { mutableStateOf(false) }
    var saveBannerMsg by remember { mutableStateOf<String?>(null) }
    var lastExportedPdfName by remember { mutableStateOf<String?>(null) }

    val activeChart = remember(natalChart, subChartTab) {
        AstrologyCalculator.transformSubChart(natalChart, subChartTab)
    }

    val canExportAndSharePdf = FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated, user.isPremium)
    val isPdfLocked = !canExportAndSharePdf
    val isAdFreeOrPremium = user.isAdFree || user.isPremium

    fun handleSelectPlanet(planetName: String) {
        selectedPlanets = if (selectedPlanets.contains(planetName)) {
            selectedPlanets.filter { it != planetName }
        } else {
            selectedPlanets + planetName
        }
    }

    fun handleAskSelectedPlanets() {
        if (selectedPlanets.isEmpty()) return
        val chosen = activeChart.planets.filter { selectedPlanets.contains(it.name) }
        val details = chosen.joinToString(", ") { p ->
            "${p.name} in ${p.sign} (${p.degree}°${p.minute}', House ${p.house}${if (p.isRetrograde) ", Retrograde" else ""})"
        }
        val chartLabel = when (subChartTab) {
            "navamsa" -> "Navamsa (D9)"
            "moon" -> "Chandra Lagna (Moon Chart)"
            "venus" -> "Shukra Lagna (Venus Chart)"
            else -> "Lagna (D1)"
        }
        val prompt = if (chosen.size == 1) {
            "In my $chartLabel Kundli, I selected $details. Please give a deep Vedic astrological analysis of this placement, its strength, karmic lessons, and how it shapes my career, relationships, and remedies."
        } else {
            "In my $chartLabel Kundli, I selected ${chosen.size} planets together: $details. Please analyze their combined Yoga, mutual aspects/conjunctions, house lordships, and how these energies interact in my life."
        }
        onAskAI(prompt)
    }

    fun handleAskFullKundli() {
        val asc = "${activeChart.ascendant.sign} (${activeChart.ascendant.degree}°${activeChart.ascendant.minute}')"
        val planetSummary = activeChart.planets.joinToString(", ") { p ->
            "${p.name} in ${p.sign} (H${p.house})"
        }
        val chartLabel = when (subChartTab) {
            "navamsa" -> "Navamsa (D9)"
            "moon" -> "Chandra Lagna (Moon)"
            "venus" -> "Shukra Lagna (Venus)"
            else -> "Lagna (D1)"
        }
        onAskAI("Please provide a comprehensive reading of my $chartLabel Kundli. My Ascendant is $asc, and my planetary placements are: $planetSummary. What are my strongest Yogas, key life strengths, and recommended remedies?")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("charts_screen"),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Centered Hero Header & Chart Controls (Matches Reference Screenshot)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = appT("charts.badge"),
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )

            val showProfileOwnerName = isAuthenticated &&
                activeProfile.name.isNotBlank() &&
                !activeProfile.name.equals("Guest Traveler", ignoreCase = true)
            Text(
                text = buildAnnotatedString {
                    if (showProfileOwnerName) {
                        withStyle(SpanStyle(color = AstroTextSecondary)) {
                            append("Viewing ${if (isVedic) "Vedic" else "Western"} horoscope for: ")
                        }
                        withStyle(SpanStyle(color = OrangeAccent, fontWeight = FontWeight.Bold)) {
                            append(activeProfile.name)
                        }
                        withStyle(SpanStyle(color = AstroTextSecondary)) {
                            append(" • Born ${activeProfile.birthDate} at ${activeProfile.birthTime} (${activeProfile.birthPlace})")
                        }
                    } else {
                        withStyle(SpanStyle(color = AstroTextSecondary)) {
                            append("${if (isVedic) "Vedic" else "Western"} Horoscope • Born ${activeProfile.birthDate} at ${activeProfile.birthTime} (${activeProfile.birthPlace})")
                        }
                    }
                },
                fontSize = 12.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .testTag("active_profile_context_text")
            )

            val heroTitle = when {
                !isVedic -> "WESTERN NATAL\nCHART"
                subChartTab == "navamsa" -> "NAVAMSA CHART\n(D9 KUNDLI)"
                subChartTab == "moon" -> "CHANDRA LAGNA\n(MOON CHART)"
                subChartTab == "venus" -> "SHUKRA LAGNA\n(VENUS CHART)"
                else -> appT("charts.title")
            }
            Text(
                text = heroTitle,
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontSerif,
                lineHeight = 33.sp,
                textAlign = TextAlign.Center
            )

            // Edit Birth Details + Save to Profile controls
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onEditActiveProfile != null) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(DarkCardBg)
                            .border(1.dp, PanelBorder, RoundedCornerShape(999.dp))
                            .clickable { showEditBirthDialog = true }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("edit_active_birth_details_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(15.dp))
                        Text(appT("charts.edit_birth_details"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (isAuthenticated && onSaveToProfile != null) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(AstroPrimary.copy(alpha = 0.14f))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .clickable {
                                val msg = onSaveToProfile.invoke()
                                if (msg != null) {
                                    saveBannerMsg = msg
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("save_chart_to_profile_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Save to Profile",
                            color = AstroPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isAuthenticated && saveBannerMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldGreen.copy(alpha = 0.14f))
                        .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("chart_saved_banner")
                ) {
                    Text(saveBannerMsg!!, color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Family Profile Selector (Authenticated users only; hidden for non-logged-in users)
            if (isAuthenticated) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("family_profile_selector_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                user.savedProfiles.forEach { profile ->
                    val isActive = profile.id == activeProfile.id
                    val isDeletable = profile.id !in setOf("profile_default_self", "bp-primary-1", "bp-guest-default")

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isActive) OrangeAccent.copy(alpha = 0.2f)
                                else DarkCardBg
                            )
                            .border(
                                width = 1.dp,
                                color = if (isActive) OrangeAccent else PanelBorder,
                                shape = RoundedCornerShape(999.dp)
                            )
                            .clickable {
                                selectedPlanets = emptyList()
                                onSwitchProfile(profile.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("profile_chip_${profile.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (isActive) OrangeAccent else AstroTextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${profile.name} (${profile.relation})",
                            color = if (isActive) Color.White else AstroTextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        )
                        if (isDeletable && user.savedProfiles.size > 1) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Delete ${profile.name}",
                                tint = AstroTextMuted,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onDeleteProfile(profile.id) }
                                    .testTag("delete_profile_button_${profile.id}")
                            )
                        }
                    }
                }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF141824))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .clickable { showAddProfileDialog = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("add_family_profile_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(14.dp))
                        Text("Add Family Profile", color = AstroPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Full-width Vedic / Western Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(DarkCardBg)
                    .border(1.dp, PanelBorder, RoundedCornerShape(999.dp))
                    .padding(4.dp)
                    .testTag("chart_system_switcher"),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isVedic) OrangeAccent else Color.Transparent)
                        .clickable { onSetChartSystem("sidereal") }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("system_toggle_vedic"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appT("charts.vedic_sidereal"),
                        color = if (isVedic) Color.White else AstroTextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (!isVedic) OrangeAccent else Color.Transparent)
                        .clickable { onSetChartSystem("tropical") }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("system_toggle_western"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Western (Tropical)",
                        color = if (!isVedic) Color.White else AstroTextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Centered Sub-Chart Tabs Container (FlowRow matches screenshot's clean 2-line wrap)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkCardBg)
                    .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val subTabs = listOf(
                    "lagna" to "Lagna (D1)",
                    "moon" to "Moon",
                    "venus" to "Venus",
                    "navamsa" to "Navamsa (D9)"
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subTabs.forEach { (id, label) ->
                        val active = subChartTab == id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) OrangeAccent else Color.Transparent)
                                .clickable {
                                    subChartTab = id
                                    selectedPlanets = emptyList()
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                                .testTag("subchart_tab_$id"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else AstroTextSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Centered Ask about this Kundli Pill Button
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFF97316), Color(0xFFEA580C))
                        )
                    )
                    .clickable { handleAskFullKundli() }
                    .padding(horizontal = 22.dp, vertical = 10.dp)
                    .testTag("ask_about_kundli_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(
                    text = "Ask about this Kundli",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // 2. Chart Visualizer Card (Centered North/South/East switcher + Chart + FlowRow Selected Planet Pills)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
                .testTag("chart_visualizer_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isVedic) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF14151C))
                        .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("north" to "North", "south" to "South", "east" to "East").forEach { (styleId, label) ->
                        val active = chartStyle == styleId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) OrangeAccent else Color.Transparent)
                                .clickable { chartStyle = styleId }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("chart_style_$styleId")
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else AstroTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Western Tropical Wheel • Ecliptic",
                    color = OrangeAccent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val dynamicChartSize = minOf(maxWidth, 320.dp)
                if (isVedic) {
                    when (chartStyle) {
                        "north" -> NorthIndianChart(
                            chart = activeChart,
                            size = dynamicChartSize,
                            selectedPlanets = selectedPlanets,
                            onSelectPlacement = { p -> handleSelectPlanet(p.name) }
                        )
                        "south" -> SouthIndianChart(
                            chart = activeChart,
                            size = dynamicChartSize,
                            selectedPlanets = selectedPlanets,
                            onSelectPlacement = { p -> handleSelectPlanet(p.name) }
                        )
                        else -> EastIndianChart(
                            chart = activeChart,
                            size = dynamicChartSize,
                            selectedPlanets = selectedPlanets,
                            onSelectPlacement = { p -> handleSelectPlanet(p.name) }
                        )
                    }
                } else {
                    ZodiacWheel(
                        chart = activeChart,
                        size = dynamicChartSize,
                        selectedPlanet = selectedPlanets.lastOrNull(),
                        selectedPlanets = selectedPlanets,
                        onSelectPlanet = { p -> handleSelectPlanet(p.name) }
                    )
                }
            }

            if (selectedPlanets.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(OrangeAccent.copy(alpha = 0.08f))
                        .border(1.dp, OrangeAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                        .testTag("selected_planets_banner"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✦ ${selectedPlanets.size} PLANET${if (selectedPlanets.size > 1) "S" else ""} SELECTED:",
                            color = OrangeAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = "Clear Selection",
                            color = AstroTextSecondary,
                            fontSize = 11.5.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable { selectedPlanets = emptyList() }
                                .testTag("clear_selected_planets_button")
                        )
                    }

                    // Compact wrapped pills matching screenshot ("Mars in Gemini (H11)", etc.)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeChart.planets.filter { selectedPlanets.contains(it.name) }.forEach { p ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0E1015))
                                    .border(1.dp, OrangeAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .clickable { handleSelectPlanet(p.name) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${PLANET_ICONS[p.name] ?: "✨"} ${p.name} in ${p.sign} (H${p.house})",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFF97316), Color(0xFFEA580C))
                                )
                            )
                            .clickable { handleAskSelectedPlanets() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("ask_selected_planets_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedPlanets.size == 1) {
                                "Ask Astrologer About ${selectedPlanets.first()}"
                            } else {
                                "Ask Astrologer About Selected Planets"
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = "Tip: Tap one or more planets in the chart or table to inspect and ask the AI Astrologer.",
                    color = AstroTextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3. Planet Positions Card (Matches Screenshot Header + Sleek Rows)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(20.dp))
                .padding(18.dp)
                .testTag("planet_positions_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🪐 PLANET POSITIONS",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontSerif,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = "Tap multiple to compare",
                    color = AstroTextSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.End
                )
            }

            activeChart.planets.forEach { planet ->
                val isSelected = selectedPlanets.contains(planet.name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) OrangeAccent.copy(alpha = 0.14f)
                            else Color(0xFF13151E)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) OrangeAccent else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { handleSelectPlanet(planet.name) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("planet_row_${planet.name.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = PLANET_ICONS[planet.name] ?: "✨",
                            fontSize = 15.sp
                        )
                        Text(
                            text = planet.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (planet.isRetrograde) {
                            Text(
                                text = "[R]",
                                color = RoseBadge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontMono
                            )
                        }
                        if (planet.isCombust) {
                            Text(
                                text = "[C]",
                                color = OrangeAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontMono
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${planet.sign} ${planet.degree}°${planet.minute.toString().padStart(2, '0')}'",
                            color = EmeraldGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E2230))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "H${planet.house}",
                                color = OrangeAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF15121C))
                    .border(1.dp, OrangeAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("planet_row_ascendant"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "⬆️", fontSize = 14.sp)
                    Text(
                        text = "Ascendant (Lagna)",
                        color = OrangeAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${activeChart.ascendant.sign} ${activeChart.ascendant.degree}°${activeChart.ascendant.minute.toString().padStart(2, '0')}'",
                        color = EmeraldGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E2230))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "H1",
                            color = OrangeAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "✦ COMPLETE VEDIC & ASTRONOMICAL ANALYSIS SUITE",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )

            val analysisTabs = listOf(
                "grahas" to "Graha & Nakshatras",
                "dasha" to "Vimshottari Dasha",
                "yogas" to "Yogas & Doshas",
                "jaimini_kp" to "Jaimini & KP",
                "ashtakavarga" to "Ashtakavarga",
                "bhava_aspects" to "Bhava Chalit & Aspects"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkCardBg)
                    .border(1.dp, PanelBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
                    .testTag("analysis_tabs_row"),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                analysisTabs.forEach { (tabId, label) ->
                    val active = activeAnalysisTab == tabId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) OrangeAccent else Color.Transparent)
                            .clickable { activeAnalysisTab = tabId }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("analysis_tab_$tabId")
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else AstroTextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            when (activeAnalysisTab) {
                "grahas" -> PlacementCardsPanel(
                    chart = activeChart,
                    selectedPlanet = selectedPlanets.lastOrNull(),
                    onSelectPlanet = { handleSelectPlanet(it) },
                    onAskAI = onAskAI
                )
                "dasha" -> VimshottariDashaDrilldownPanel(
                    birthDate = activeProfile.birthDate,
                    chart = natalChart
                )
                "yogas" -> YogasAndDoshasPanel(chart = activeChart)
                "jaimini_kp" -> JaiminiAndKpPanel(chart = natalChart)
                "ashtakavarga" -> AshtakavargaPanel(chart = activeChart)
                "bhava_aspects" -> BhavaChalitAspectsTransitsPanel(
                    chart = activeChart,
                    transits = transits,
                    onAskAI = onAskAI
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isPdfLocked) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OrangeAccent.copy(alpha = 0.08f))
                        .border(1.dp, OrangeAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                        .testTag("free_plan_pdf_gate_banner")
                ) {
                    val isWideBanner = maxWidth >= 480.dp

                    @Composable
                    fun PdfGateTextContent(modifier: Modifier = Modifier) {
                        Row(
                            modifier = modifier,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(OrangeAccent.copy(alpha = 0.16f))
                                    .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(18.dp))
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = appT("charts.pdf_locked_title"),
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = appT("charts.pdf_locked_desc"),
                                    color = AstroTextSecondary,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    @Composable
                    fun UpgradePlanButton(modifier: Modifier = Modifier) {
                        Box(
                            modifier = modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(OrangeAccent)
                                .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("free_plan_upgrade_cta_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = appT("common.upgrade_now"),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (isWideBanner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PdfGateTextContent(modifier = Modifier.weight(1f).padding(end = 12.dp))
                            UpgradePlanButton()
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PdfGateTextContent(modifier = Modifier.fillMaxWidth())
                            UpgradePlanButton(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF97316), Color(0xFFEA580C))
                            )
                        )
                        .clickable {
                            if (isPdfLocked) {
                                onNavigateTab(NavTab.SUBSCRIPTION)
                                return@clickable
                            }
                            val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                context = context,
                                profile = activeProfile,
                                chart = activeChart,
                                fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME
                            )
                            lastExportedPdfName = file.name
                            showDownloadModal = true
                        }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                        .testTag("download_your_birth_chart_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isPdfLocked) Icons.Default.Lock else Icons.Default.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isPdfLocked) appT("charts.download_pdf") else appT("charts.download_pdf_unlocked"),
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF151924))
                        .border(1.dp, AstroPrimary.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .clickable {
                            if (isPdfLocked) {
                                onNavigateTab(NavTab.SUBSCRIPTION)
                                return@clickable
                            }
                            val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                context = context,
                                profile = activeProfile,
                                chart = activeChart,
                                fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME
                            )
                            lastExportedPdfName = file.name
                            BirthChartPdfGenerator.shareBirthChartPdf(context, file, activeProfile.name)
                        }
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .testTag("direct_share_birth_chart_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isPdfLocked) Icons.Default.Lock else Icons.Default.Share,
                        contentDescription = null,
                        tint = AstroPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isPdfLocked) appT("common.premium_only") else appT("charts.share_pdf"),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (lastExportedPdfName != null && !isPdfLocked) {
                val suffix = if (isAuthenticated && activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)) {
                    " for ${activeProfile.name}"
                } else ""
                Text(
                    text = "✓ Generated $lastExportedPdfName$suffix",
                    color = EmeraldGreen,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("generated_pdf_confirmation_text")
                )
            }
        }

        InlineAdaptiveBanner(
            isAdFreeOrPremium = isAdFreeOrPremium,
            screenId = "charts",
            testTag = "charts_ad_banner"
        )
    }

    BirthChartDownloadModal(
        isOpen = showDownloadModal,
        onClose = { showDownloadModal = false },
        profile = activeProfile,
        chart = activeChart,
        isFreePlan = isPdfLocked,
        onNavigateUpgrade = { onNavigateTab(NavTab.SUBSCRIPTION) },
        onPdfGenerated = { file -> lastExportedPdfName = file.name }
    )

    if (showAddProfileDialog) {
        AddFamilyProfileDialog(
            onDismiss = { showAddProfileDialog = false },
            onSave = { name, relation, date, time, place ->
                onAddProfile(name, relation, date, time, place)
                showAddProfileDialog = false
            }
        )
    }

    if (showEditBirthDialog && onEditActiveProfile != null) {
        EditActiveBirthDetailsDialog(
            profile = activeProfile,
            onDismiss = { showEditBirthDialog = false },
            onSave = { name, relation, date, time, place, lat, lon, tz, gender ->
                onEditActiveProfile(name, relation, date, time, place, lat, lon, tz, gender)
                showEditBirthDialog = false
            }
        )
    }
}

@Composable
private fun EditActiveBirthDetailsDialog(
    profile: BirthProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, lat: Double, lon: Double, tz: String, gender: String?) -> Unit
) {
    var name by remember(profile.id) {
        mutableStateOf(if (profile.name.equals("Guest Traveler", ignoreCase = true)) "" else profile.name)
    }
    var relation by remember(profile.id) { mutableStateOf(profile.relation) }
    var birthDate by remember(profile.id) { mutableStateOf(profile.birthDate) }
    var birthTime by remember(profile.id) { mutableStateOf(profile.birthTime) }
    var birthPlace by remember(profile.id) { mutableStateOf(profile.birthPlace) }
    var gender by remember(profile.id) { mutableStateOf(profile.gender.orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF12131B))
                .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
                .testTag("edit_birth_details_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Edit Birth Chart Details",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (errorText != null) {
                Text(errorText!!, color = Color(0xFFFCA5A5), fontSize = 12.sp)
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_chart_name_input")
            )
            OutlinedTextField(
                value = birthDate,
                onValueChange = { birthDate = it },
                label = { Text("Birth Date (YYYY-MM-DD)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_chart_date_input")
            )
            OutlinedTextField(
                value = birthTime,
                onValueChange = { birthTime = it },
                label = { Text("Birth Time (HH:mm 24h)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_chart_time_input")
            )
            OutlinedTextField(
                value = birthPlace,
                onValueChange = { birthPlace = it },
                label = { Text("Birth City, Country") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_chart_place_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AstrologyCalculator.POPULAR_CITIES.take(6).forEach { city ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1A1D28))
                            .clickable { birthPlace = city.displayLabel }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(city.name, color = AstroTextSecondary, fontSize = 11.sp)
                    }
                }
            }
            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender (optional)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cancel", color = AstroTextSecondary, fontSize = 12.5.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrangeAccent)
                        .clickable {
                            val d = birthDate.trim()
                            val t = birthTime.trim()
                            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                                errorText = "Use YYYY-MM-DD format for birth date."
                                return@clickable
                            }
                            if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                                errorText = "Use 24-hour HH:mm format for birth time."
                                return@clickable
                            }
                            val resolved = AstrologyCalculator.resolveCityFromPlaceName(birthPlace)
                            onSave(
                                name,
                                relation,
                                d,
                                t,
                                birthPlace.ifBlank { resolved.displayLabel },
                                resolved.latitude,
                                resolved.longitude,
                                resolved.timezone,
                                gender.trim().takeIf { it.isNotBlank() }
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("save_edit_birth_details_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Apply & Compute", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AddFamilyProfileDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Partner") }
    var birthDate by remember { mutableStateOf("1998-11-24") }
    var birthTime by remember { mutableStateOf("08:15") }
    var birthPlace by remember { mutableStateOf("New Delhi, India") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF12131B))
                .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(18.dp)
                .testTag("add_family_profile_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Add Family Birth Profile",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_profile_name_input")
            )
            OutlinedTextField(
                value = relation,
                onValueChange = { relation = it },
                label = { Text("Relation (Me, Partner, Parent, Child, Sibling)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_profile_relation_input")
            )
            OutlinedTextField(
                value = birthDate,
                onValueChange = { birthDate = it },
                label = { Text("Birth Date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_profile_date_input")
            )
            OutlinedTextField(
                value = birthTime,
                onValueChange = { birthTime = it },
                label = { Text("Birth Time (HH:mm)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_profile_time_input")
            )
            OutlinedTextField(
                value = birthPlace,
                onValueChange = { birthPlace = it },
                label = { Text("Birth City, Country") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_profile_place_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("Cancel", color = AstroTextSecondary, fontSize = 12.5.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrangeAccent)
                        .clickable {
                            onSave(name, relation, birthDate, birthTime, birthPlace)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("save_family_profile_button")
                ) {
                    Text("Save & Compute Kundli", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
