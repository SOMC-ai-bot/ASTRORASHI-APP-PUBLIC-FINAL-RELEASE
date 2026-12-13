package com.astronex.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.BuildConfig
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.NorthIndianChart
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.KundliMatchPdfGenerator
import java.io.File

private val GroomBlue = Color(0xFF38BDF8)
private val BrideRose = Color(0xFFF43F5E)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KundliMatchingScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    isAuthenticated: Boolean = false,
    onAddProfile: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, latitude: Double, longitude: Double, timezone: String) -> BirthProfile,
    onDeleteProfile: (profileId: String) -> Unit,
    onAskAI: (prompt: String) -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    onTogglePremiumPreview: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val isAdFreeOrPremium = user.isAdFree || user.isPremium
    val canExportAndShareMatchPdf = FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated, user.isPremium)

    var partnerA by remember(isAuthenticated, activeProfile.id) {
        mutableStateOf(
            if (isAuthenticated) {
                BirthProfile(
                    id = activeProfile.id.ifBlank { "match-a" },
                    name = activeProfile.name.takeUnless { it.equals("Guest Traveler", ignoreCase = true) } ?: "",
                    relation = "Self",
                    birthDate = activeProfile.birthDate.ifBlank { "1994-08-15" },
                    birthTime = activeProfile.birthTime.ifBlank { "10:15" },
                    birthPlace = activeProfile.birthPlace.ifBlank { "New Delhi, India" },
                    latitude = activeProfile.latitude,
                    longitude = activeProfile.longitude,
                    timezone = activeProfile.timezone.ifBlank { "Asia/Kolkata" }
                )
            } else {
                BirthProfile(
                    id = "match-a",
                    name = "",
                    relation = "Partner 1",
                    birthDate = "",
                    birthTime = "",
                    birthPlace = "",
                    latitude = 28.6139,
                    longitude = 77.2090,
                    timezone = "Asia/Kolkata"
                )
            }
        )
    }

    var partnerB by remember(isAuthenticated) {
        mutableStateOf(
            if (isAuthenticated) {
                BirthProfile(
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
            } else {
                BirthProfile(
                    id = "match-b",
                    name = "",
                    relation = "Partner 2",
                    birthDate = "",
                    birthTime = "",
                    birthPlace = "",
                    latitude = 19.0760,
                    longitude = 72.8777,
                    timezone = "Asia/Kolkata"
                )
            }
        )
    }

    var selectedProfileA by remember { mutableStateOf("") }
    var selectedProfileB by remember { mutableStateOf("") }
    var savedFeedbackA by remember { mutableStateOf(false) }
    var savedFeedbackB by remember { mutableStateOf(false) }
    var confirmDeleteA by remember { mutableStateOf(false) }
    var confirmDeleteB by remember { mutableStateOf(false) }

    var showProfileDropdownA by remember { mutableStateOf(false) }
    var showProfileDropdownB by remember { mutableStateOf(false) }
    var showCitySuggestionsA by remember { mutableStateOf(false) }
    var showCitySuggestionsB by remember { mutableStateOf(false) }

    var lastGeneratedPdfFile by remember { mutableStateOf<File?>(null) }
    var showPdfPreviewDialog by remember { mutableStateOf(false) }
    var pdfStatusBanner by remember { mutableStateOf<String?>(null) }

    val chartA = remember(partnerA) {
        AstrologyCalculator.calculateNatalChart(partnerA, "sidereal")
    }
    val chartB = remember(partnerB) {
        AstrologyCalculator.calculateNatalChart(partnerB, "sidereal")
    }

    val moonA = remember(chartA) { chartA.planets.find { it.name == "Moon" } }
    val moonB = remember(chartB) { chartB.planets.find { it.name == "Moon" } }
    val marsA = remember(chartA) { chartA.planets.find { it.name == "Mars" } }
    val marsB = remember(chartB) { chartB.planets.find { it.name == "Mars" } }

    val isManglikA = remember(marsA) { (marsA?.house ?: 0) in listOf(1, 4, 7, 8, 12) }
    val isManglikB = remember(marsB) { (marsB?.house ?: 0) in listOf(1, 4, 7, 8, 12) }

    val mangalDetailA = remember(chartA) { AstrologyCalculator.calculateMangalDosha(chartA) }
    val mangalDetailB = remember(chartB) { AstrologyCalculator.calculateMangalDosha(chartB) }

    // Exact validation rule from KundliMatchingScreen.tsx line 12743:
    // If either partner's name or birthDate/birthTime is missing/invalid, matchResult is null.
    val matchResult = remember(partnerA, partnerB) {
        AstrologyCalculator.validateAndCalculateMatch(partnerA, partnerB)
    }

    val savedProfiles = if (isAuthenticated) user.savedProfiles else emptyList()

    fun triggerExportPdf(openPreview: Boolean = true) {
        val result = matchResult ?: return
        if (!canExportAndShareMatchPdf) {
            onNavigateTab(NavTab.SUBSCRIPTION)
            return
        }
        val file = KundliMatchPdfGenerator.generateKundliMatchPdf(
            context = context,
            partnerA = partnerA,
            partnerB = partnerB,
            chartA = chartA,
            chartB = chartB,
            matchResult = result
        )
        lastGeneratedPdfFile = file
        pdfStatusBanner = "Generated ${file.name} (${file.length() / 1024} KB)"
        if (openPreview) {
            showPdfPreviewDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("kundli_matching_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Page Header (Compact top alignment with wrapped controls so nothing squeezes or leaves empty space)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrideRose.copy(alpha = 0.12f))
                        .border(1.dp, BrideRose.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = BrideRose,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = appT("matching.badge"),
                        color = BrideRose,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Quick Preset / Empty State Toggle for testing & user convenience
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF131418))
                            .border(1.dp, AstroBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                partnerB = partnerB.copy(name = "", birthDate = "")
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("clear_partner_b_button")
                    ) {
                        Text(
                            text = appT("matching.clear_form"),
                            color = AstroTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF131418))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable {
                                if (BuildConfig.DEBUG) {
                                    onTogglePremiumPreview(!user.isPremium)
                                } else if (!user.isPremium) {
                                    onNavigateTab(NavTab.SUBSCRIPTION)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("toggle_matching_premium_button")
                    ) {
                        Text(
                            text = if (user.isPremium) appT("common.pro_active") else appT("common.free_tier"),
                            color = if (user.isPremium) MysticGold else AstroTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Text(
                text = appT("matching.title"),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontSerif,
                lineHeight = 29.sp
            )
            Text(
                text = appT("matching.subtitle"),
                color = AstroTextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        // 2. Free Plan Upgrade Gate Banner
        if (!canExportAndShareMatchPdf) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MysticGold.copy(alpha = 0.14f),
                                AstroPrimary.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(1.5.dp, MysticGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(18.dp)
                    .testTag("matching_premium_gate_banner"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MysticGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appT("matching.gate_title"),
                            color = MysticGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = appT("matching.gate_desc"),
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MysticGold, AstroPrimary)
                                )
                            )
                            .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .testTag("matching_upgrade_now_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appT("common.upgrade_now"),
                            color = Color(0xFF0C0D10),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 3. Partner 1 & Partner 2 Birth-Detail Forms (lines 12880-13447)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        PartnerBirthFormCard(
                            partnerTag = "partner_a",
                            headerTitle = appT("matching.groom_title"),
                            accentColor = GroomBlue,
                            loadProfilePlaceholder = "Load Groom Profile (${savedProfiles.size} saved)",
                            allowProfilePersistence = isAuthenticated,
                            partner = partnerA,
                            onPartnerChange = { partnerA = it },
                            savedProfiles = savedProfiles,
                            selectedProfileId = selectedProfileA,
                            showProfileDropdown = showProfileDropdownA,
                            onToggleProfileDropdown = { showProfileDropdownA = it },
                            onSelectSavedProfile = { chosen ->
                                selectedProfileA = chosen.id
                                confirmDeleteA = false
                                partnerA = chosen.copy()
                                showProfileDropdownA = false
                            },
                            savedFeedback = savedFeedbackA,
                            onSaveProfile = {
                                if (isAuthenticated && partnerA.name.isNotBlank()) {
                                    val created = onAddProfile(
                                        partnerA.name,
                                        "Partner",
                                        partnerA.birthDate,
                                        partnerA.birthTime,
                                        partnerA.birthPlace,
                                        partnerA.latitude,
                                        partnerA.longitude,
                                        partnerA.timezone
                                    )
                                    selectedProfileA = created.id
                                    savedFeedbackA = true
                                }
                            },
                            confirmDelete = confirmDeleteA,
                            onDeleteClick = {
                                if (isAuthenticated && selectedProfileA.isNotBlank()) {
                                    if (!confirmDeleteA) {
                                        confirmDeleteA = true
                                    } else {
                                        onDeleteProfile(selectedProfileA)
                                        selectedProfileA = ""
                                        confirmDeleteA = false
                                    }
                                }
                            },
                            showCitySuggestions = showCitySuggestionsA,
                            onToggleCitySuggestions = { showCitySuggestionsA = it },
                            lagnaSign = chartA.ascendant.sign,
                            moonSign = moonA?.sign ?: "Virgo",
                            nakshatraName = moonA?.nakshatra?.name ?: "Hasta",
                            isManglik = isManglikA
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PartnerBirthFormCard(
                            partnerTag = "partner_b",
                            headerTitle = appT("matching.bride_title"),
                            accentColor = BrideRose,
                            loadProfilePlaceholder = "Load Bride Profile (${savedProfiles.size} saved)",
                            allowProfilePersistence = isAuthenticated,
                            partner = partnerB,
                            onPartnerChange = { partnerB = it },
                            savedProfiles = savedProfiles,
                            selectedProfileId = selectedProfileB,
                            showProfileDropdown = showProfileDropdownB,
                            onToggleProfileDropdown = { showProfileDropdownB = it },
                            onSelectSavedProfile = { chosen ->
                                selectedProfileB = chosen.id
                                confirmDeleteB = false
                                partnerB = chosen.copy()
                                showProfileDropdownB = false
                            },
                            savedFeedback = savedFeedbackB,
                            onSaveProfile = {
                                if (isAuthenticated && partnerB.name.isNotBlank()) {
                                    val created = onAddProfile(
                                        partnerB.name,
                                        "Partner",
                                        partnerB.birthDate,
                                        partnerB.birthTime,
                                        partnerB.birthPlace,
                                        partnerB.latitude,
                                        partnerB.longitude,
                                        partnerB.timezone
                                    )
                                    selectedProfileB = created.id
                                    savedFeedbackB = true
                                }
                            },
                            confirmDelete = confirmDeleteB,
                            onDeleteClick = {
                                if (isAuthenticated && selectedProfileB.isNotBlank()) {
                                    if (!confirmDeleteB) {
                                        confirmDeleteB = true
                                    } else {
                                        onDeleteProfile(selectedProfileB)
                                        selectedProfileB = ""
                                        confirmDeleteB = false
                                    }
                                }
                            },
                            showCitySuggestions = showCitySuggestionsB,
                            onToggleCitySuggestions = { showCitySuggestionsB = it },
                            lagnaSign = chartB.ascendant.sign,
                            moonSign = moonB?.sign ?: "Scorpio",
                            nakshatraName = moonB?.nakshatra?.name ?: "Anuradha",
                            isManglik = isManglikB
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PartnerBirthFormCard(
                        partnerTag = "partner_a",
                        headerTitle = appT("matching.groom_title"),
                        accentColor = GroomBlue,
                        loadProfilePlaceholder = "Load Groom Profile (${savedProfiles.size} saved)",
                        allowProfilePersistence = isAuthenticated,
                        partner = partnerA,
                        onPartnerChange = { partnerA = it },
                        savedProfiles = savedProfiles,
                        selectedProfileId = selectedProfileA,
                        showProfileDropdown = showProfileDropdownA,
                        onToggleProfileDropdown = { showProfileDropdownA = it },
                        onSelectSavedProfile = { chosen ->
                            selectedProfileA = chosen.id
                            confirmDeleteA = false
                            partnerA = chosen.copy()
                            showProfileDropdownA = false
                        },
                        savedFeedback = savedFeedbackA,
                        onSaveProfile = {
                            if (isAuthenticated && partnerA.name.isNotBlank()) {
                                val created = onAddProfile(
                                    partnerA.name,
                                    "Partner",
                                    partnerA.birthDate,
                                    partnerA.birthTime,
                                    partnerA.birthPlace,
                                    partnerA.latitude,
                                    partnerA.longitude,
                                    partnerA.timezone
                                )
                                selectedProfileA = created.id
                                savedFeedbackA = true
                            }
                        },
                        confirmDelete = confirmDeleteA,
                        onDeleteClick = {
                            if (isAuthenticated && selectedProfileA.isNotBlank()) {
                                if (!confirmDeleteA) {
                                    confirmDeleteA = true
                                } else {
                                    onDeleteProfile(selectedProfileA)
                                    selectedProfileA = ""
                                    confirmDeleteA = false
                                }
                            }
                        },
                        showCitySuggestions = showCitySuggestionsA,
                        onToggleCitySuggestions = { showCitySuggestionsA = it },
                        lagnaSign = chartA.ascendant.sign,
                        moonSign = moonA?.sign ?: "Virgo",
                        nakshatraName = moonA?.nakshatra?.name ?: "Hasta",
                        isManglik = isManglikA
                    )

                    PartnerBirthFormCard(
                        partnerTag = "partner_b",
                        headerTitle = appT("matching.bride_title"),
                        accentColor = BrideRose,
                        loadProfilePlaceholder = "Load Bride Profile (${savedProfiles.size} saved)",
                        allowProfilePersistence = isAuthenticated,
                        partner = partnerB,
                        onPartnerChange = { partnerB = it },
                        savedProfiles = savedProfiles,
                        selectedProfileId = selectedProfileB,
                        showProfileDropdown = showProfileDropdownB,
                        onToggleProfileDropdown = { showProfileDropdownB = it },
                        onSelectSavedProfile = { chosen ->
                            selectedProfileB = chosen.id
                            confirmDeleteB = false
                            partnerB = chosen.copy()
                            showProfileDropdownB = false
                        },
                        savedFeedback = savedFeedbackB,
                        onSaveProfile = {
                            if (isAuthenticated && partnerB.name.isNotBlank()) {
                                val created = onAddProfile(
                                    partnerB.name,
                                    "Partner",
                                    partnerB.birthDate,
                                    partnerB.birthTime,
                                    partnerB.birthPlace,
                                    partnerB.latitude,
                                    partnerB.longitude,
                                    partnerB.timezone
                                )
                                selectedProfileB = created.id
                                savedFeedbackB = true
                            }
                        },
                        confirmDelete = confirmDeleteB,
                        onDeleteClick = {
                            if (isAuthenticated && selectedProfileB.isNotBlank()) {
                                if (!confirmDeleteB) {
                                    confirmDeleteB = true
                                } else {
                                    onDeleteProfile(selectedProfileB)
                                    selectedProfileB = ""
                                    confirmDeleteB = false
                                }
                            }
                        },
                        showCitySuggestions = showCitySuggestionsB,
                        onToggleCitySuggestions = { showCitySuggestionsB = it },
                        lagnaSign = chartB.ascendant.sign,
                        moonSign = moonB?.sign ?: "Scorpio",
                        nakshatraName = moonB?.nakshatra?.name ?: "Anuradha",
                        isManglik = isManglikB
                    )
                }
            }
        }

        // 4. Empty State vs Match Results (lines 13449-13769)
        if (matchResult == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 36.dp)
                    .testTag("matching_empty_state_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = BrideRose,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "Enter Groom & Bride Details to Match Kundlis",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Fill in the Full Name and Date of Birth for both partners above to calculate their 36-Guna Ashtakoot score, North Indian Kundli comparison, and Dosha analysis.",
                    color = AstroTextSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                if (isAuthenticated) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstroPrimary.copy(alpha = 0.16f))
                            .border(1.dp, AstroPrimary, RoundedCornerShape(10.dp))
                            .clickable {
                                partnerA = partnerA.copy(
                                    name = partnerA.name.ifBlank { "Aarav Mehta" },
                                    birthDate = "1994-08-15",
                                    birthTime = "10:15"
                                )
                                partnerB = partnerB.copy(
                                    name = partnerB.name.ifBlank { "Ananya Verma" },
                                    birthDate = "1996-11-22",
                                    birthTime = "16:45"
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("restore_partner_details_button")
                    ) {
                        Text(
                            text = "Load Default Groom & Bride Sample Details",
                            color = AstroPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // 4A. Compatibility Score Banner (Responsive for narrow phones vs tablets)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF131418),
                                Color(0xFF1E1B24)
                            )
                        )
                    )
                    .border(1.dp, AstroPrimary.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
                    .testTag("matching_score_banner")
            ) {
                val isWideScoreBanner = maxWidth >= 420.dp

                @Composable
                fun ScoreGaugeCircle() {
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .testTag("ashtakoot_score_circle"),
                        contentAlignment = Alignment.Center
                    ) {
                        val sweepAngle = ((matchResult.totalScore / 36.0) * 360.0).toFloat().coerceIn(0f, 360f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 10.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.08f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color(0xFFFF6A00),
                                startAngle = -90f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0C0D10)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${matchResult.totalScore}",
                                    color = Color.White,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.testTag("ashtakoot_total_score_value")
                                )
                                Text(
                                    text = "/ 36 Gunas",
                                    color = AstroTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                @Composable
                fun ScoreSummaryColumn(
                    modifier: Modifier = Modifier,
                    centered: Boolean = false
                ) {
                    val badgeBg = when {
                        matchResult.totalScore >= 28.0 -> AstroSuccess.copy(alpha = 0.15f)
                        matchResult.totalScore >= 18.0 -> MysticGold.copy(alpha = 0.15f)
                        else -> AstroDanger.copy(alpha = 0.15f)
                    }
                    val badgeColor = when {
                        matchResult.totalScore >= 28.0 -> AstroSuccess
                        matchResult.totalScore >= 18.0 -> MysticGold
                        else -> Color(0xFFF87171)
                    }
                    val badgeLabel = when {
                        matchResult.totalScore >= 28.0 -> "Uttama (Exceptional)"
                        matchResult.totalScore >= 18.0 -> "Madhyama (Auspicious)"
                        else -> "Adhama (Low Score)"
                    }
                    Column(
                        modifier = modifier,
                        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${matchResult.percentage}% Overall Compatibility",
                            color = Color.White,
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = if (centered) TextAlign.Center else TextAlign.Start
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(badgeBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                color = badgeColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = matchResult.traditionalCompatibilityVerdict,
                            color = Color(0xFFCBD5E1),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = if (centered) TextAlign.Center else TextAlign.Start
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isWideScoreBanner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            ScoreGaugeCircle()
                            ScoreSummaryColumn(modifier = Modifier.weight(1f), centered = false)
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ScoreGaugeCircle()
                            ScoreSummaryColumn(modifier = Modifier.fillMaxWidth(), centered = true)
                        }
                    }

                    // PDF Export, Preview, Share & AI Analysis Action Buttons
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(AstroPrimary, Color(0xFFEA580C))
                                    )
                                )
                                .clickable { triggerExportPdf(openPreview = true) }
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .testTag("download_match_dossier_pdf_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (canExportAndShareMatchPdf) Icons.Default.Download else Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (canExportAndShareMatchPdf) appT("matching.download_pdf_unlocked") else appT("matching.download_pdf"),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0C0D10))
                                    .border(1.dp, AstroPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (!canExportAndShareMatchPdf) {
                                            onNavigateTab(NavTab.SUBSCRIPTION)
                                            return@clickable
                                        }
                                        val file = lastGeneratedPdfFile ?: KundliMatchPdfGenerator.generateKundliMatchPdf(
                                            context = context,
                                            partnerA = partnerA,
                                            partnerB = partnerB,
                                            chartA = chartA,
                                            chartB = chartB,
                                            matchResult = matchResult
                                        ).also { lastGeneratedPdfFile = it }
                                        KundliMatchPdfGenerator.shareKundliMatchPdf(
                                            context = context,
                                            pdfFile = file,
                                            partnerAName = partnerA.name,
                                            partnerBName = partnerB.name
                                        )
                                        pdfStatusBanner = "Shared ${file.name} via Android Share Sheet"
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("share_match_dossier_pdf_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (canExportAndShareMatchPdf) Icons.Default.Share else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = AstroPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (canExportAndShareMatchPdf) appT("matching.share_pdf") else appT("common.premium_only"),
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MysticViolet.copy(alpha = 0.18f))
                                    .border(1.dp, MysticViolet, RoundedCornerShape(12.dp))
                                    .clickable {
                                        val prompt = "Analyze Vedic Kundli Matching synastry for ${partnerA.name} (${chartA.ascendant.sign} Lagna, Moon in ${moonA?.sign} / ${moonA?.nakshatra?.name} Pada ${moonA?.nakshatra?.pada}) and ${partnerB.name} (${chartB.ascendant.sign} Lagna, Moon in ${moonB?.sign} / ${moonB?.nakshatra?.name} Pada ${moonB?.nakshatra?.pada}). Total Ashtakoot score: ${matchResult.totalScore}/36 (${matchResult.percentage}%). Nadi Dosha: ${matchResult.doshaChecks.nadiDosha}, Bhakoot Dosha: ${matchResult.doshaChecks.bhakootDosha}."
                                        onAskAI(prompt)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("matching_ask_ai_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MysticVioletSoft, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = appT("matching.ask_ai"),
                                    color = MysticVioletSoft,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                if (pdfStatusBanner != null) {
                    Text(
                        text = "✓ $pdfStatusBanner",
                        color = AstroSuccess,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("matching_pdf_status_banner")
                    )
                }
                }
            }

            // 4B. Dual North Indian Charts Side-by-Side / Stacked (lines 13588-13629)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
                    .testTag("dual_natal_kundli_comparison_card"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Dual Natal Kundli Comparison (Lagna Charts)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val sideBySide = maxWidth >= 640.dp
                    if (sideBySide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                PartnerKundliPreviewBox(
                                    name = partnerA.name,
                                    accentColor = GroomBlue,
                                    chart = chartA,
                                    moon = moonA,
                                    tag = "partner_a_north_chart"
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                PartnerKundliPreviewBox(
                                    name = partnerB.name,
                                    accentColor = BrideRose,
                                    chart = chartB,
                                    moon = moonB,
                                    tag = "partner_b_north_chart"
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            PartnerKundliPreviewBox(
                                name = partnerA.name,
                                accentColor = GroomBlue,
                                chart = chartA,
                                moon = moonA,
                                tag = "partner_a_north_chart"
                            )
                            PartnerKundliPreviewBox(
                                name = partnerB.name,
                                accentColor = BrideRose,
                                chart = chartB,
                                moon = moonB,
                                tag = "partner_b_north_chart"
                            )
                        }
                    }
                }
            }

            // 4C. Ashtakoot 8-Fold Compatibility Grid & Progress Breakdown (lines 13631-13692)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
                    .testTag("ashtakoot_8_koota_grid_card"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Ashtakoot 8-Fold Compatibility Grid",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Individual 8 Koota Progress Cards (responsive for narrow mobile screens)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    matchResult.kootas.forEach { k ->
                        val ratio = (k.score.toFloat() / k.maxScore.toFloat()).coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0C0D10))
                                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                                .testTag("koota_row_${k.koota.lowercase().replace(" ", "_")}"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = k.koota,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${k.score} / ${k.maxScore}",
                                        color = AstroPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (k.isFavourable) AstroSuccess.copy(alpha = 0.15f)
                                                else AstroDanger.copy(alpha = 0.15f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (k.isFavourable) "Favourable" else "Attention",
                                            color = if (k.isFavourable) AstroSuccess else Color(0xFFF87171),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            if (k.isFavourable) AstroSuccess else AstroPrimary
                                        )
                                )
                            }

                            Text(
                                text = "Area: ${k.area}",
                                color = AstroTextSecondary,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = k.details,
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // 4D. Dosha Analysis & Mitigations (lines 13694-13767)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Manglik Comparison Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131418))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                        .testTag("mangal_dosha_comparison_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MysticGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Mangal Dosha (Kuja Dosha) Assessment",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Mars placement in 1st, 4th, 7th, 8th, or 12th house governs temperamental assertiveness in matrimony.",
                        color = AstroTextSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${partnerA.name}:",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = if (isManglikA) "Manglik (Mars in H${marsA?.house})" else "Non-Manglik",
                            color = if (isManglikA) BrideRose else AstroSuccess,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                    }
                    if (mangalDetailA.cancellations.isNotEmpty()) {
                        Text(
                            text = "${partnerA.name} Mitigation: ${mangalDetailA.cancellations.first()}",
                            color = AstroTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${partnerB.name}:",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = if (isManglikB) "Manglik (Mars in H${marsB?.house})" else "Non-Manglik",
                            color = if (isManglikB) BrideRose else AstroSuccess,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                    }
                    if (mangalDetailB.cancellations.isNotEmpty()) {
                        Text(
                            text = "${partnerB.name} Mitigation: ${mangalDetailB.cancellations.first()}",
                            color = AstroTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }

                    Text(
                        text = if (isManglikA == isManglikB) {
                            "✓ Balanced Mars Energies: Both partners match in vitality."
                        } else {
                            "✦ Asymmetric Mangal status: Simple Vedic remedies neutralize differences."
                        },
                        color = MysticGold,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Nadi & Bhakoot Genetic Health Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131418))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                        .testTag("nadi_bhakoot_dosha_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AstroSuccess, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Nadi & Bhakoot Genetic Health",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Nadi evaluates physiological health and vital longevity, while Bhakoot examines emotional compounding.",
                        color = AstroTextSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nadi Dosha:",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = if (matchResult.doshaChecks.nadiDosha) "Identified (Mitigation Advised)" else "Absent (Flawless Harmony)",
                            color = if (matchResult.doshaChecks.nadiDosha) BrideRose else AstroSuccess,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bhakoot Dosha:",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = if (matchResult.doshaChecks.bhakootDosha) "Identified (Open Budgeting Advised)" else "Absent (Harmonious Bond)",
                            color = if (matchResult.doshaChecks.bhakootDosha) BrideRose else AstroSuccess,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "✓ ${matchResult.traditionalCompatibilityVerdict}",
                        color = AstroSuccess,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Relationship Strengths, Cautions & Vedic Harmonization Remedies Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131418))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                        .testTag("matching_strengths_remedies_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Core Relationship Pillars, Cautions & Shastric Remedies",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    matchResult.relationshipStrengths.forEach { s ->
                        Text(
                            text = "✓ Strength: $s",
                            color = AstroSuccess,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                    matchResult.relationshipCautions.forEach { c ->
                        Text(
                            text = "✦ Caution: $c",
                            color = MysticGold,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                    matchResult.doshaChecks.mitigationNotes.forEach { m ->
                        Text(
                            text = "• Shastric Guidance: $m",
                            color = AstroTextSecondary,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        InlineAdaptiveBanner(
            isAdFreeOrPremium = isAdFreeOrPremium,
            screenId = "matching",
            testTag = "matching_ad_banner"
        )
    }

    // In-App Match Dossier PDF Preview Modal
    if (showPdfPreviewDialog && matchResult != null) {
        val bitmap = remember(partnerA, partnerB, matchResult) {
            KundliMatchPdfGenerator.renderMatchDossierBitmap(
                partnerA = partnerA,
                partnerB = partnerB,
                chartA = chartA,
                chartB = chartB,
                matchResult = matchResult
            )
        }
        Dialog(
            onDismissRequest = { showPdfPreviewDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, AstroPrimary, RoundedCornerShape(20.dp))
                    .padding(16.dp)
                    .testTag("match_pdf_preview_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "AstroNex Kundli Match Dossier (PDF)",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = lastGeneratedPdfFile?.name ?: KundliMatchPdfGenerator.defaultFileName(partnerA.name, partnerB.name),
                            color = AstroPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontMono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .clickable { showPdfPreviewDialog = false }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("close_match_pdf_preview_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕ Close", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Rendered Kundli Match Dossier A4 Page",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartnerBirthFormCard(
    partnerTag: String,
    headerTitle: String,
    accentColor: Color,
    loadProfilePlaceholder: String,
    allowProfilePersistence: Boolean = false,
    partner: BirthProfile,
    onPartnerChange: (BirthProfile) -> Unit,
    savedProfiles: List<BirthProfile>,
    selectedProfileId: String,
    showProfileDropdown: Boolean,
    onToggleProfileDropdown: (Boolean) -> Unit,
    onSelectSavedProfile: (BirthProfile) -> Unit,
    savedFeedback: Boolean,
    onSaveProfile: () -> Unit,
    confirmDelete: Boolean,
    onDeleteClick: () -> Unit,
    showCitySuggestions: Boolean,
    onToggleCitySuggestions: (Boolean) -> Unit,
    lagnaSign: String,
    moonSign: String,
    nakshatraName: String,
    isManglik: Boolean
) {
    val cityMatches = remember(partner.birthPlace) {
        AstrologyCalculator.searchCities(partner.birthPlace)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131418))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
            .padding(18.dp)
            .testTag("${partnerTag}_form_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card Header & Save Profile button (Save Profile only for authenticated users)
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
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = headerTitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (allowProfilePersistence) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (savedFeedback) AstroSuccess.copy(alpha = 0.2f) else accentColor.copy(alpha = 0.15f))
                        .border(
                            1.dp,
                            if (savedFeedback) AstroSuccess.copy(alpha = 0.5f) else accentColor.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onSaveProfile)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("${partnerTag}_save_profile_button")
                ) {
                    Text(
                        text = if (savedFeedback) "✓ Saved!" else "💾 Save Profile",
                        color = if (savedFeedback) AstroSuccess else accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Saved Profile Selector Dropdown + Remove button (Authenticated only)
        if (allowProfilePersistence) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .clickable { onToggleProfileDropdown(!showProfileDropdown) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("${partnerTag}_profile_dropdown_button"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val selectedProfile = savedProfiles.find { it.id == selectedProfileId }
                        Text(
                            text = if (selectedProfile != null) {
                                "${selectedProfile.name} (${selectedProfile.relation}) — ${selectedProfile.birthPlace}"
                            } else {
                                loadProfilePlaceholder
                            },
                            color = if (selectedProfile != null) Color.White else accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (selectedProfileId.isNotBlank() && savedProfiles.size > 1) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (confirmDelete) Color(0xFFEF4444) else Color(0xFFEF4444).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable(onClick = onDeleteClick)
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                                .testTag("${partnerTag}_delete_profile_button")
                        ) {
                            Text(
                                text = if (confirmDelete) "Confirm?" else "Remove",
                                color = if (confirmDelete) Color.White else Color(0xFFF87171),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (showProfileDropdown) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(6.dp)
                            .testTag("${partnerTag}_profile_dropdown_menu"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        savedProfiles.forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (p.id == selectedProfileId) accentColor.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable { onSelectSavedProfile(p) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("${partnerTag}_select_profile_${p.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${p.name} (${p.relation})",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = "${p.birthDate} • ${p.birthPlace}",
                                    color = AstroTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.widthIn(max = 150.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full Name Input
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(appT("matching.full_name"), color = AstroTextSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            BasicTextField(
                value = partner.name,
                onValueChange = { onPartnerChange(partner.copy(name = it)) },
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontSans),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("${partnerTag}_name_input")
            )
        }

        // Date of Birth & Time of Birth Inputs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "DOB (YYYY-MM-DD)",
                    color = AstroTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BasicTextField(
                    value = partner.birthDate,
                    onValueChange = { onPartnerChange(partner.copy(birthDate = it)) },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontMono),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${partnerTag}_date_input")
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "BIRTH TIME (HH:MM)",
                    color = AstroTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BasicTextField(
                    value = partner.birthTime,
                    onValueChange = { onPartnerChange(partner.copy(birthTime = it)) },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontMono),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${partnerTag}_time_input")
                )
            }
        }

        // Birth City / Location Input with Autocomplete & Geocoding Coordinates
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "BIRTH CITY / LOCATION",
                    color = AstroTextSecondary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "${String.format(java.util.Locale.US, "%.2f°N, %.2f°E", partner.latitude, partner.longitude)} • ${partner.timezone}",
                    color = accentColor,
                    fontSize = 10.sp,
                    fontFamily = FontMono
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = partner.birthPlace,
                    onValueChange = {
                        val matched = AstrologyCalculator.resolveCityFromPlaceName(it)
                        onPartnerChange(
                            partner.copy(
                                birthPlace = it,
                                latitude = matched.latitude,
                                longitude = matched.longitude,
                                timezone = matched.timezone
                            )
                        )
                        onToggleCitySuggestions(true)
                    },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontSans),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${partnerTag}_place_input")
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { onToggleCitySuggestions(!showCitySuggestions) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("${partnerTag}_city_suggestions_toggle")
                ) {
                    Text(
                        text = "Cities ▾",
                        color = accentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (showCitySuggestions && cityMatches.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(6.dp)
                        .testTag("${partnerTag}_city_autocomplete_list"),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cityMatches.take(6).forEach { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onPartnerChange(
                                        partner.copy(
                                            birthPlace = "${city.name}, ${city.country}",
                                            latitude = city.latitude,
                                            longitude = city.longitude,
                                            timezone = city.timezone
                                        )
                                    )
                                    onToggleCitySuggestions(false)
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("${partnerTag}_city_option_${city.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${city.name}, ${city.stateOrRegion} (${city.country})",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = city.timezone,
                                color = accentColor,
                                fontSize = 10.5.sp,
                                fontFamily = FontMono,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Quick Chart Info Footer (Lagna, Moon, Manglik) wrapped safely with FlowRow
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Lagna: $lagnaSign",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 10.dp)
            )
            Text(
                text = "Moon: $moonSign ($nakshatraName)",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 10.dp)
            )
            Text(
                text = "Manglik: ${if (isManglik) "Yes" else "No"}",
                color = if (isManglik) BrideRose else AstroSuccess,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun PartnerKundliPreviewBox(
    name: String,
    accentColor: Color,
    chart: NatalChart,
    moon: PlanetPosition?,
    tag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
            .padding(16.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$name's Chart (D1)",
            color = accentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Lagna: ${chart.ascendant.sign} | Moon: ${moon?.sign} (${moon?.nakshatra?.name})",
            color = AstroTextSecondary,
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center
        )
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            NorthIndianChart(
                chart = chart,
                size = minOf(maxWidth, 280.dp)
            )
        }
    }
}
