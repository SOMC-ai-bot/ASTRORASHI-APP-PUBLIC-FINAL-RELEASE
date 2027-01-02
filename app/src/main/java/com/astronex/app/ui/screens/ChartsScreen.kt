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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.*
import com.astronex.app.ui.components.common.M3BirthDateField
import com.astronex.app.ui.components.common.M3BirthTimeField
import com.astronex.app.ui.components.common.OptionalGenderSelector
import com.astronex.app.ui.components.common.VerifiedPlaceAutocompleteField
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
    authenticatedOwnerUid: String? = null,
    hasUnsavedGuestChartEdits: Boolean = false,
    onEditActiveProfile: ((name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, latitude: Double, longitude: Double, timezone: String, gender: String?) -> Unit)? = null,
    onSaveToProfile: (() -> String?)? = null,
    onOpenSignIn: (() -> Unit)? = null,
    onOpenCreateAccount: (() -> Unit)? = null,
    hasGeneratedBirthChart: Boolean = false,
    openBlankBirthForm: Boolean = false,
    onConsumeOpenBlankBirthForm: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isVedic = chartSystem != "tropical" && chartSystem != "western"
    var chartStyle by remember(defaultChartStyle) { mutableStateOf(defaultChartStyle) }
    var subChartTab by remember { mutableStateOf("lagna") }
    var selectedPlanets by remember { mutableStateOf(listOf<String>()) }
    var activeAnalysisTab by remember { mutableStateOf("grahas") }
    var showDownloadModal by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showEditBirthDialog by remember(isAuthenticated) { mutableStateOf(false) }
    var profilePendingDelete by remember(isAuthenticated) { mutableStateOf<BirthProfile?>(null) }
    var saveBannerMsg by remember { mutableStateOf<String?>(null) }
    var lastExportedPdfName by remember(isAuthenticated, authenticatedOwnerUid, activeProfile.id) { mutableStateOf<String?>(null) }
    var pdfErrorMessage by remember(isAuthenticated, authenticatedOwnerUid) { mutableStateOf<String?>(null) }

    LaunchedEffect(openBlankBirthForm) {
        if (openBlankBirthForm) {
            if (isAuthenticated && hasGeneratedBirthChart && onEditActiveProfile != null) {
                showEditBirthDialog = true
            }
            onConsumeOpenBlankBirthForm()
        }
    }

    val activeChart = remember(natalChart, subChartTab) {
        AstrologyCalculator.transformSubChart(natalChart, subChartTab)
    }

    // Both signed-in Free AND signed-in Premium users unlock Birth Chart interpretations & PDFs.
    // Guest and anonymous sessions are strictly restricted.
    val isPermanentUser = isAuthenticated && !authenticatedOwnerUid.isNullOrBlank() &&
        !authenticatedOwnerUid.startsWith("guest", ignoreCase = true)
    val canViewInterpretation = FeatureAccessPolicy.canViewBirthChartInterpretation(isPermanentUser)
    val canExportAndSharePdf = FeatureAccessPolicy.canExportOrShareBirthChartPdf(isPermanentUser)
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

    if (!hasGeneratedBirthChart) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .testTag("charts_screen"),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = appT("charts.badge"),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = appT("charts.title"),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif,
                lineHeight = 31.sp,
                textAlign = TextAlign.Center
            )

            if (isAuthenticated && onEditActiveProfile != null) {
                BlankBirthChartEntryCard(
                    onCalculate = { name, relation, date, time, place, lat, lon, tz, gender ->
                        onEditActiveProfile(name, relation, date, time, place, lat, lon, tz, gender)
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkCardBg)
                        .border(1.dp, PanelBorder, RoundedCornerShape(20.dp))
                        .padding(22.dp)
                        .testTag("guest_empty_birth_chart_card"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = OrangeAccent,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "Your Birth Chart",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sign in or create a free account to enter your birth details and calculate your personalized Janam Kundli.",
                        color = AstroTextSecondary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(OrangeAccent)
                                .clickable { onOpenSignIn?.invoke() ?: onNavigateTab(NavTab.PROFILE) }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("empty_chart_sign_in_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(appT("common.sign_in"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF151924))
                                .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
                                .clickable { onOpenCreateAccount?.invoke() ?: onNavigateTab(NavTab.PROFILE) }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("empty_chart_create_account_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(appT("common.create_account"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            InlineAdaptiveBanner(
                isAdFreeOrPremium = isAdFreeOrPremium,
                screenId = "charts",
                testTag = "charts_ad_banner"
            )
        }
        return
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
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )

            val showProfileOwnerName = isAuthenticated &&
                activeProfile.name.isNotBlank() &&
                !activeProfile.name.equals("Guest Traveler", ignoreCase = true)
            Text(
                text = buildAnnotatedString {
                    if (showProfileOwnerName && lang == LanguageCode.EN) {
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
                            append(
                                ChartsUiTranslations.contextLine(
                                    lang = lang,
                                    isVedic = isVedic,
                                    ownerName = if (showProfileOwnerName) activeProfile.name else null,
                                    birthDate = activeProfile.birthDate,
                                    birthTime = activeProfile.birthTime,
                                    birthPlace = activeProfile.birthPlace
                                )
                            )
                        }
                    }
                },
                fontSize = 16.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .testTag("active_profile_context_text")
            )

            val heroTitle = when {
                !isVedic -> ChartsUiTranslations.heroTitleWestern(lang)
                subChartTab == "navamsa" -> ChartsUiTranslations.heroTitleNavamsa(lang)
                subChartTab == "moon" -> ChartsUiTranslations.heroTitleMoon(lang)
                subChartTab == "venus" -> ChartsUiTranslations.heroTitleVenus(lang)
                else -> appT("charts.title")
            }
            Text(
                text = heroTitle,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif,
                lineHeight = 31.sp,
                textAlign = TextAlign.Center
            )

            // Edit Birth Details + Save to Profile controls
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAuthenticated && onEditActiveProfile != null) {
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
                        Text(appT("charts.edit_birth_details"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                            text = appT("charts.save_to_profile"),
                            color = AstroPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (isAuthenticated) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .clickable { profilePendingDelete = activeProfile }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("delete_active_birth_profile_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                        Text(
                            text = "Delete Profile",
                            color = Color(0xFFF87171),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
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
                    Text(saveBannerMsg!!, color = EmeraldGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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

                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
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
                            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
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
                            text = "${profile.name} (${LocaleUtils.translateRelation(profile.relation, lang)})",
                            color = if (isActive) Color.White else AstroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { profilePendingDelete = profile }
                                .testTag("delete_profile_button_${profile.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "${appT("common.delete")} ${profile.name}",
                                tint = AstroTextMuted,
                                modifier = Modifier.size(14.dp)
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
                        Text(appT("profile.add_profile"), color = AstroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                        fontSize = 16.sp,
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
                        text = appT("charts.western_tropical"),
                        color = if (!isVedic) Color.White else AstroTextSecondary,
                        fontSize = 16.sp,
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
                    "lagna" to ChartsUiTranslations.subTabLagna(lang),
                    "moon" to LocaleUtils.translatePlanet("Moon", lang),
                    "venus" to LocaleUtils.translatePlanet("Venus", lang),
                    "navamsa" to appT("charts.tab_d9")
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                    text = appT("charts.ask_kundli"),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                FlowRow(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF14151C))
                        .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("north" to appT("charts.north"), "south" to appT("charts.south"), "east" to appT("charts.east")).forEach { (styleId, label) ->
                        val active = chartStyle == styleId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) OrangeAccent else Color.Transparent)
                                .clickable { chartStyle = styleId }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("chart_style_$styleId")
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else AstroTextSecondary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (lang == LanguageCode.EN) "Western Tropical Wheel • Ecliptic" else appT("charts.western_tropical"),
                    color = OrangeAccent,
                    fontSize = 16.sp,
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
                            text = ChartsUiTranslations.selectedPlanetsHeader(selectedPlanets.size, lang),
                            color = OrangeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = ChartsUiTranslations.clearSelection(lang),
                            color = AstroTextSecondary,
                            fontSize = 14.sp,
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
                                    text = if (lang == LanguageCode.EN) {
                                        "${PLANET_ICONS[p.name] ?: "✨"} ${p.name} in ${p.sign} (H${p.house})"
                                    } else {
                                        "${PLANET_ICONS[p.name] ?: "✨"} ${LocaleUtils.translatePlanet(p.name, lang)} • ${LocaleUtils.translateSign(p.sign, lang)} (${appT("charts.house")} ${LocaleUtils.formatInt(p.house, lang)})"
                                    },
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                            text = ChartsUiTranslations.askSelectedBtn(
                                singlePlanetLoc = if (selectedPlanets.size == 1) LocaleUtils.translatePlanet(selectedPlanets.first(), lang) else null,
                                lang = lang
                            ),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = ChartsUiTranslations.tapPlanetTip(lang),
                    color = AstroTextMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2b. Birth Chart Interpretation — strictly unlocked for authenticated registered users (Free OR Premium).
        // Guests see the authentication prompt only, with zero restricted interpretation text rendered.
        if (canViewInterpretation) {
            BirthChartExplainedSection(chart = activeChart)
        } else {
            BirthChartInterpretationAuthPrompt(
                onSignIn = { onOpenSignIn?.invoke() ?: onNavigateTab(NavTab.PROFILE) },
                onCreateAccount = { onOpenCreateAccount?.invoke() ?: onNavigateTab(NavTab.PROFILE) }
            )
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
                    text = "🪐 ${appT("charts.planet_positions")}",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSerif,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = ChartsUiTranslations.tapMultipleCompare(lang),
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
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
                            fontSize = 16.sp
                        )
                        Text(
                            text = LocaleUtils.translatePlanet(planet.name, lang),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (planet.isRetrograde) {
                            Text(
                                text = "[R]",
                                color = RoseBadge,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontMono
                            )
                        }
                        if (planet.isCombust) {
                            Text(
                                text = "[C]",
                                color = OrangeAccent,
                                fontSize = 14.sp,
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
                            text = "${LocaleUtils.translateSign(planet.sign, lang)} ${LocaleUtils.formatInt(planet.degree, lang)}°${LocaleUtils.formatInt(planet.minute, lang).padStart(2, '0')}'",
                            color = EmeraldGreen,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E2230))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (lang == LanguageCode.EN) "H${planet.house}" else "${appT("charts.house")} ${LocaleUtils.formatInt(planet.house, lang)}",
                                color = OrangeAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                    Text(text = "⬆️", fontSize = 16.sp)
                    Text(
                        text = appT("dashboard.ascendant"),
                        color = OrangeAccent,
                        fontSize = 16.sp,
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
                        text = "${LocaleUtils.translateSign(activeChart.ascendant.sign, lang)} ${LocaleUtils.formatInt(activeChart.ascendant.degree, lang)}°${LocaleUtils.formatInt(activeChart.ascendant.minute, lang).padStart(2, '0')}'",
                        color = EmeraldGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E2230))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (lang == LanguageCode.EN) "H1" else "${appT("charts.house")} ${LocaleUtils.formatInt(1, lang)}",
                            color = OrangeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Detailed Vedic & Astronomical Analysis Suite — unlocked ONLY for authenticated registered users
        if (canViewInterpretation) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = ChartsUiTranslations.analysisSuiteHeader(lang),
                    color = OrangeAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                val analysisTabs = listOf(
                    "grahas" to appT("charts.tab_placements"),
                    "dasha" to appT("charts.tab_dasha"),
                    "yogas" to appT("charts.tab_yogas"),
                    "jaimini_kp" to appT("charts.tab_jaimini_kp"),
                    "ashtakavarga" to appT("charts.tab_ashtakavarga"),
                    "bhava_aspects" to appT("charts.tab_bhava")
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
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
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
        }

        // 5. Birth Chart PDF Section — unlocked for ALL signed-in users (Free & Premium); restricted for guests
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isPdfLocked) {
                BirthChartPdfAuthPrompt(
                    onSignIn = { onOpenSignIn?.invoke() ?: onNavigateTab(NavTab.PROFILE) },
                    onCreateAccount = { onOpenCreateAccount?.invoke() ?: onNavigateTab(NavTab.PROFILE) }
                )
            } else {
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
                                try {
                                    pdfErrorMessage = null
                                    val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                        context = context,
                                        profile = activeProfile,
                                        chart = activeChart,
                                        fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME,
                                        ownerUid = authenticatedOwnerUid,
                                        isAuthenticated = true
                                    )
                                    lastExportedPdfName = file.name
                                    showDownloadModal = true
                                } catch (sec: SecurityException) {
                                    pdfErrorMessage = sec.message ?: "Authentication required."
                                }
                            }
                            .padding(horizontal = 22.dp, vertical = 12.dp)
                            .testTag("download_your_birth_chart_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = appT("charts.download_pdf_unlocked"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF151924))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .clickable {
                                try {
                                    pdfErrorMessage = null
                                    val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                        context = context,
                                        profile = activeProfile,
                                        chart = activeChart,
                                        fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME,
                                        ownerUid = authenticatedOwnerUid,
                                        isAuthenticated = true
                                    )
                                    lastExportedPdfName = file.name
                                    BirthChartPdfGenerator.shareBirthChartPdf(
                                        context = context,
                                        pdfFile = file,
                                        profileName = activeProfile.name,
                                        ownerUid = authenticatedOwnerUid,
                                        isAuthenticated = true
                                    )
                                } catch (sec: SecurityException) {
                                    pdfErrorMessage = sec.message ?: "Authentication required."
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .testTag("direct_share_birth_chart_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = AstroPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = appT("charts.share_pdf"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (pdfErrorMessage != null) {
                    Text(
                        text = pdfErrorMessage ?: "",
                        color = RoseBadge,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (lastExportedPdfName != null) {
                    val suffix = if (activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)) {
                        " (${activeProfile.name})"
                    } else ""
                    Text(
                        text = "✓ ${appT("common.saved")}: $lastExportedPdfName$suffix",
                        color = EmeraldGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("generated_pdf_confirmation_text")
                    )
                }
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
        isAuthenticated = canExportAndSharePdf,
        ownerUid = authenticatedOwnerUid,
        onOpenSignIn = { onOpenSignIn?.invoke() ?: onNavigateTab(NavTab.PROFILE) },
        onOpenCreateAccount = { onOpenCreateAccount?.invoke() ?: onNavigateTab(NavTab.PROFILE) },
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

    if (isAuthenticated && showEditBirthDialog && onEditActiveProfile != null) {
        EditActiveBirthDetailsDialog(
            profile = activeProfile,
            onDismiss = { showEditBirthDialog = false },
            onSave = { name, relation, date, time, place, lat, lon, tz, gender ->
                onEditActiveProfile(name, relation, date, time, place, lat, lon, tz, gender)
                showEditBirthDialog = false
            }
        )
    }

    val targetDeleteProfile = profilePendingDelete
    if (isAuthenticated && targetDeleteProfile != null) {
        AlertDialog(
            onDismissRequest = { profilePendingDelete = null },
            containerColor = AstroSurface,
            title = {
                Text(
                    text = "Delete Birth Profile?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("delete_birth_chart_confirm_dialog")
                )
            },
            text = {
                Text(
                    text = "This will permanently remove ${targetDeleteProfile.name.ifBlank { "this profile" }}'s birth details and calculated chart from your account.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(targetDeleteProfile.id)
                        selectedPlanets = emptyList()
                        saveBannerMsg = null
                        profilePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_birth_chart_button")
                ) {
                    Text("Delete Profile", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { profilePendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel", color = AstroTextSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun BlankBirthChartEntryCard(
    onCalculate: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, lat: Double, lon: Double, tz: String, gender: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<CityLocation?>(null) }
    var gender by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var placeError by remember { mutableStateOf<String?>(null) }

    val invalidDateMsg = appT("common.invalid_date")
    val invalidTimeMsg = appT("common.invalid_time")
    val invalidPlaceMsg = appT("common.location_unverified_error")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF12131B))
            .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(18.dp)
            .testTag("blank_birth_chart_entry_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Edit Birth Details",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Enter your exact birth details below. Your chart will only be generated after you tap the calculate button.",
            color = AstroTextSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = null
            },
            label = { Text(appT("charts.profile_name_label")) },
            placeholder = { Text("Enter your full name", color = Color(0xFF64748B)) },
            singleLine = true,
            isError = nameError != null,
            supportingText = if (nameError != null) {
                { Text(nameError!!, color = RoseBadge, fontSize = 14.sp) }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
            modifier = Modifier.fillMaxWidth().testTag("birth_form_name_input")
        )

        M3BirthDateField(
            label = appT("common.date_of_birth"),
            isoDate = birthDate,
            onDateSelected = {
                birthDate = it
                dateError = null
            },
            accentColor = OrangeAccent,
            errorMessage = dateError,
            testTag = "birth_form_date_input",
            placeholder = "Select your date of birth"
        )

        M3BirthTimeField(
            label = appT("common.birth_time"),
            hhMm = birthTime,
            onTimeSelected = {
                birthTime = it
                timeError = null
            },
            accentColor = OrangeAccent,
            errorMessage = timeError,
            testTag = "birth_form_time_input",
            placeholder = "Select your birth time"
        )

        VerifiedPlaceAutocompleteField(
            label = appT("common.birth_city"),
            placeText = birthPlace,
            isVerified = selectedCity != null,
            accentColor = OrangeAccent,
            errorMessage = placeError,
            onPlaceTextChange = { text ->
                birthPlace = text
                selectedCity = AstrologyCalculator.POPULAR_CITIES.firstOrNull {
                    it.displayLabel.equals(text.trim(), ignoreCase = true) ||
                        it.name.equals(text.trim(), ignoreCase = true)
                }
                placeError = null
            },
            onCitySelected = { city ->
                birthPlace = city.displayLabel
                selectedCity = city
                placeError = null
            },
            inputTestTag = "birth_form_place_input",
            toggleTestTag = "birth_form_place_toggle",
            listTestTag = "birth_form_place_list",
            optionTagPrefix = "birth_form_place_option",
            placeholder = "Search your birth location"
        )

        OptionalGenderSelector(
            selectedGender = gender,
            onGenderChange = { gender = it },
            accentColor = OrangeAccent,
            testTagPrefix = "birth_form_gender"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OrangeAccent)
                .clickable {
                    val cleanName = name.trim()
                    val d = birthDate.trim()
                    val t = birthTime.trim()
                    val p = birthPlace.trim()
                    var hasError = false
                    if (cleanName.isEmpty()) {
                        nameError = "Please enter your full name."
                        hasError = true
                    }
                    if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                        dateError = invalidDateMsg
                        hasError = true
                    }
                    if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                        timeError = invalidTimeMsg
                        hasError = true
                    }
                    if (p.length < 2) {
                        placeError = invalidPlaceMsg
                        hasError = true
                    }
                    if (hasError) return@clickable
                    val resolved = selectedCity ?: AstrologyCalculator.resolveCityFromPlaceName(p)
                    onCalculate(
                        cleanName,
                        "Self",
                        d,
                        t,
                        p,
                        resolved.latitude,
                        resolved.longitude,
                        resolved.timezone,
                        gender
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("calculate_birth_chart_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "CALCULATE YOUR BIRTH CHART",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EditActiveBirthDetailsDialog(
    profile: BirthProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, lat: Double, lon: Double, tz: String, gender: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<CityLocation?>(null) }
    var gender by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var placeError by remember { mutableStateOf<String?>(null) }

    val invalidDateMsg = appT("common.invalid_date")
    val invalidTimeMsg = appT("common.invalid_time")
    val invalidPlaceMsg = appT("common.location_unverified_error")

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = appT("charts.edit_dialog_title"),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text(appT("charts.profile_name_label")) },
                placeholder = { Text("Enter your full name", color = Color(0xFF64748B)) },
                singleLine = true,
                isError = nameError != null,
                supportingText = if (nameError != null) {
                    { Text(nameError!!, color = RoseBadge, fontSize = 14.sp) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_chart_name_input")
            )
            M3BirthDateField(
                label = appT("common.date_of_birth"),
                isoDate = birthDate,
                onDateSelected = {
                    birthDate = it
                    dateError = null
                },
                accentColor = OrangeAccent,
                errorMessage = dateError,
                testTag = "edit_chart_date_input",
                placeholder = "Select your date of birth"
            )
            M3BirthTimeField(
                label = appT("common.birth_time"),
                hhMm = birthTime,
                onTimeSelected = {
                    birthTime = it
                    timeError = null
                },
                accentColor = OrangeAccent,
                errorMessage = timeError,
                testTag = "edit_chart_time_input",
                placeholder = "Select your birth time"
            )
            VerifiedPlaceAutocompleteField(
                label = appT("common.birth_city"),
                placeText = birthPlace,
                isVerified = selectedCity != null,
                accentColor = OrangeAccent,
                errorMessage = placeError,
                onPlaceTextChange = { text ->
                    birthPlace = text
                    selectedCity = AstrologyCalculator.POPULAR_CITIES.firstOrNull {
                        it.displayLabel.equals(text.trim(), ignoreCase = true) ||
                            it.name.equals(text.trim(), ignoreCase = true)
                    }
                    placeError = null
                },
                onCitySelected = { city ->
                    birthPlace = city.displayLabel
                    selectedCity = city
                    placeError = null
                },
                inputTestTag = "edit_chart_place_input",
                toggleTestTag = "edit_chart_place_toggle",
                listTestTag = "edit_chart_place_list",
                optionTagPrefix = "edit_chart_place_option",
                placeholder = "Search your birth location"
            )
            OptionalGenderSelector(
                selectedGender = gender,
                onGenderChange = { gender = it },
                accentColor = OrangeAccent,
                testTagPrefix = "edit_chart_gender"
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
                    Text(appT("common.cancel"), color = AstroTextSecondary, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrangeAccent)
                        .clickable {
                            val cleanName = name.trim()
                            val d = birthDate.trim()
                            val t = birthTime.trim()
                            val p = birthPlace.trim()
                            var hasError = false
                            if (cleanName.isEmpty()) {
                                nameError = "Please enter your full name."
                                hasError = true
                            }
                            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                                dateError = invalidDateMsg
                                hasError = true
                            }
                            if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                                timeError = invalidTimeMsg
                                hasError = true
                            }
                            if (p.length < 2) {
                                placeError = invalidPlaceMsg
                                hasError = true
                            }
                            if (hasError) return@clickable
                            val resolved = selectedCity ?: AstrologyCalculator.resolveCityFromPlaceName(p)
                            onSave(
                                cleanName,
                                profile.relation.ifBlank { "Self" },
                                d,
                                t,
                                p,
                                resolved.latitude,
                                resolved.longitude,
                                resolved.timezone,
                                gender
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("save_edit_birth_details_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CALCULATE YOUR BIRTH CHART",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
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
    var relation by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<CityLocation?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var placeError by remember { mutableStateOf<String?>(null) }

    val invalidDateMsg = appT("common.invalid_date")
    val invalidTimeMsg = appT("common.invalid_time")
    val invalidPlaceMsg = appT("common.location_unverified_error")

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF12131B))
                .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
                .testTag("add_family_profile_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = appT("charts.add_profile_title"),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text(appT("charts.profile_name_label")) },
                placeholder = { Text("Enter full name", color = Color(0xFF64748B)) },
                singleLine = true,
                isError = nameError != null,
                supportingText = if (nameError != null) {
                    { Text(nameError!!, color = RoseBadge, fontSize = 14.sp) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("new_profile_name_input")
            )
            OutlinedTextField(
                value = relation,
                onValueChange = { relation = it },
                label = { Text(appT("charts.relation_label")) },
                placeholder = { Text("e.g., Partner, Parent, Sibling", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("new_profile_relation_input")
            )
            M3BirthDateField(
                label = appT("common.date_of_birth"),
                isoDate = birthDate,
                onDateSelected = {
                    birthDate = it
                    dateError = null
                },
                accentColor = OrangeAccent,
                errorMessage = dateError,
                testTag = "new_profile_date_input",
                placeholder = "Select date of birth"
            )
            M3BirthTimeField(
                label = appT("common.birth_time"),
                hhMm = birthTime,
                onTimeSelected = {
                    birthTime = it
                    timeError = null
                },
                accentColor = OrangeAccent,
                errorMessage = timeError,
                testTag = "new_profile_time_input",
                placeholder = "Select birth time"
            )
            VerifiedPlaceAutocompleteField(
                label = appT("common.birth_city"),
                placeText = birthPlace,
                isVerified = selectedCity != null,
                accentColor = OrangeAccent,
                errorMessage = placeError,
                onPlaceTextChange = { text ->
                    birthPlace = text
                    selectedCity = AstrologyCalculator.POPULAR_CITIES.firstOrNull {
                        it.displayLabel.equals(text.trim(), ignoreCase = true) ||
                            it.name.equals(text.trim(), ignoreCase = true)
                    }
                    placeError = null
                },
                onCitySelected = { city ->
                    birthPlace = city.displayLabel
                    selectedCity = city
                    placeError = null
                },
                inputTestTag = "new_profile_place_input",
                toggleTestTag = "new_profile_place_toggle",
                listTestTag = "new_profile_place_list",
                optionTagPrefix = "new_profile_place_option",
                placeholder = "Search birth location"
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
                    Text(appT("common.cancel"), color = AstroTextSecondary, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrangeAccent)
                        .clickable {
                            val cleanName = name.trim()
                            val d = birthDate.trim()
                            val t = birthTime.trim()
                            val p = birthPlace.trim()
                            var hasError = false
                            if (cleanName.isEmpty()) {
                                nameError = "Please enter full name."
                                hasError = true
                            }
                            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                                dateError = invalidDateMsg
                                hasError = true
                            }
                            if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                                timeError = invalidTimeMsg
                                hasError = true
                            }
                            if (p.length < 2) {
                                placeError = invalidPlaceMsg
                                hasError = true
                            }
                            if (hasError) return@clickable
                            val resolved = selectedCity ?: AstrologyCalculator.resolveCityFromPlaceName(p)
                            onSave(cleanName, relation.trim().ifBlank { "Other" }, d, t, p.ifBlank { resolved.displayLabel })
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("save_family_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(appT("common.save"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
