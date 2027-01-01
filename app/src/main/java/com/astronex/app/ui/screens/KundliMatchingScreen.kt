package com.astronex.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ads.AdsManager
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.NorthIndianChart
import com.astronex.app.ui.components.common.M3BirthDateField
import com.astronex.app.ui.components.common.M3BirthTimeField
import com.astronex.app.ui.components.common.OptionalGenderSelector
import com.astronex.app.ui.components.common.VerifiedPlaceAutocompleteField
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.KundliMatchPdfGenerator
import java.io.File

private val PartnerBlue = Color(0xFF38BDF8)
private val PartnerRose = Color(0xFFF43F5E)

@Composable
fun KundliMatchingScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    isAuthenticated: Boolean = false,
    authenticatedOwnerUid: String? = null,
    onAddProfile: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, latitude: Double, longitude: Double, timezone: String) -> BirthProfile,
    onDeleteProfile: (profileId: String) -> Unit,
    onAskAI: (prompt: String) -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    onOpenSignIn: () -> Unit = {},
    onOpenCreateAccount: () -> Unit = {},
    onTogglePremiumPreview: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val isPermanentUser = isAuthenticated &&
        !authenticatedOwnerUid.isNullOrBlank() &&
        !authenticatedOwnerUid.startsWith("guest", ignoreCase = true) &&
        !authenticatedOwnerUid.equals("unauthenticated", ignoreCase = true)
    val isAdFreeOrPremium = isPermanentUser && (user.isAdFree || user.isPremium)
    val canAccessMatchPdf = FeatureAccessPolicy.canAccessMatchPdf(isPermanentUser)
    val canExportAndShareMatchPdf = FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isPermanentUser, user.isPremium)

    var partnerA by remember(isAuthenticated, activeProfile.id) {
        mutableStateOf(
            if (isAuthenticated) {
                BirthProfile(
                    id = activeProfile.id.ifBlank { "match-a" },
                    name = activeProfile.name.takeUnless { it.equals("Guest Traveler", ignoreCase = true) } ?: "",
                    relation = "Partner 1",
                    birthDate = activeProfile.birthDate.ifBlank { "1994-08-15" },
                    birthTime = activeProfile.birthTime.ifBlank { "10:15" },
                    birthPlace = activeProfile.birthPlace.ifBlank { "New Delhi, India" },
                    latitude = activeProfile.latitude,
                    longitude = activeProfile.longitude,
                    timezone = activeProfile.timezone.ifBlank { "Asia/Kolkata" },
                    gender = activeProfile.gender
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
                    timezone = "Asia/Kolkata",
                    gender = "male"
                )
            }
        )
    }

    var partnerB by remember(isAuthenticated) {
        mutableStateOf(
            BirthProfile(
                id = "match-b",
                name = if (isAuthenticated) "Ananya Verma" else "",
                relation = "Partner 2",
                birthDate = if (isAuthenticated) "1996-11-22" else "",
                birthTime = if (isAuthenticated) "16:45" else "",
                birthPlace = if (isAuthenticated) "Mumbai, India" else "",
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "Asia/Kolkata",
                gender = "female"
            )
        )
    }

    var selectedProfileA by remember { mutableStateOf("") }
    var selectedProfileB by remember { mutableStateOf("") }
    var showProfileDropdownA by remember { mutableStateOf(false) }
    var showProfileDropdownB by remember { mutableStateOf(false) }

    // Explicit submission state & staging snapshot
    var submittedSnapshot by remember { mutableStateOf<Pair<BirthProfile, BirthProfile>?>(null) }
    var showUpgradeDialog by remember { mutableStateOf(false) }

    val savedProfiles = if (isAuthenticated) user.savedProfiles else emptyList()

    val chartA = remember(partnerA) { AstrologyCalculator.calculateNatalChart(partnerA, "sidereal") }
    val chartB = remember(partnerB) { AstrologyCalculator.calculateNatalChart(partnerB, "sidereal") }
    val moonA = remember(chartA) { chartA.planets.find { it.name == "Moon" } }
    val moonB = remember(chartB) { chartB.planets.find { it.name == "Moon" } }
    val marsA = remember(chartA) { chartA.planets.find { it.name == "Mars" } }
    val marsB = remember(chartB) { chartB.planets.find { it.name == "Mars" } }
    val isManglikA = remember(marsA) { (marsA?.house ?: 0) in listOf(1, 4, 7, 8, 12) }
    val isManglikB = remember(marsB) { (marsB?.house ?: 0) in listOf(1, 4, 7, 8, 12) }

    val liveMatchResult = remember(submittedSnapshot) {
        val snap = submittedSnapshot ?: return@remember null
        AstrologyCalculator.validateAndCalculateMatch(snap.first, snap.second)
    }

    var lastGeneratedPdfFile by remember { mutableStateOf<File?>(null) }
    var showPdfPreviewDialog by remember { mutableStateOf(false) }
    var pdfStatusBanner by remember { mutableStateOf<String?>(null) }

    fun handleMatchSubmit() {
        if (!user.isPremium) {
            if (activity != null && !isAdFreeOrPremium) {
                AdsManager.showInterstitialIfAllowed(activity, isAdFreeOrPremium, "matching")
            }
            showUpgradeDialog = true
            return
        }
        submittedSnapshot = partnerA.copy() to partnerB.copy()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("kundli_matching_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(PartnerBlue.copy(alpha = 0.15f), PartnerRose.copy(alpha = 0.1f))
                    )
                )
                .border(1.dp, PartnerBlue.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = PartnerRose, modifier = Modifier.size(18.dp))
                Text(
                    text = "KUNDLI MATCHING & SYNASTRY",
                    color = PartnerRose,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "Ashtakoot 36-Guna Compatibility & Relationship Synastry",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif
            )
            Text(
                text = "Compare Partner 1 and Partner 2 sidereal ephemeris, nodal placements, Mangal Dosha, and 8-Koota harmony.",
                color = AstroTextSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }

        // 2. Partner Form Inputs (Side-by-side on wide screens, stacked on mobile)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        PartnerFormCard(
                            title = "Partner 1 Details",
                            accentColor = PartnerBlue,
                            partner = partnerA,
                            onPartnerChange = { partnerA = it },
                            savedProfiles = savedProfiles,
                            isAuthenticated = isAuthenticated,
                            selectedProfileId = selectedProfileA,
                            showDropdown = showProfileDropdownA,
                            onToggleDropdown = { showProfileDropdownA = it },
                            onSelectProfile = {
                                selectedProfileA = it.id
                                partnerA = it.copy()
                                showProfileDropdownA = false
                            }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PartnerFormCard(
                            title = "Partner 2 Details",
                            accentColor = PartnerRose,
                            partner = partnerB,
                            onPartnerChange = { partnerB = it },
                            savedProfiles = savedProfiles,
                            isAuthenticated = isAuthenticated,
                            selectedProfileId = selectedProfileB,
                            showDropdown = showProfileDropdownB,
                            onToggleDropdown = { showProfileDropdownB = it },
                            onSelectProfile = {
                                selectedProfileB = it.id
                                partnerB = it.copy()
                                showProfileDropdownB = false
                            }
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PartnerFormCard(
                        title = "Partner 1 Details",
                        accentColor = PartnerBlue,
                        partner = partnerA,
                        onPartnerChange = { partnerA = it },
                        savedProfiles = savedProfiles,
                        isAuthenticated = isAuthenticated,
                        selectedProfileId = selectedProfileA,
                        showDropdown = showProfileDropdownA,
                        onToggleDropdown = { showProfileDropdownA = it },
                        onSelectProfile = {
                            selectedProfileA = it.id
                            partnerA = it.copy()
                            showProfileDropdownA = false
                        }
                    )
                    PartnerFormCard(
                        title = "Partner 2 Details",
                        accentColor = PartnerRose,
                        partner = partnerB,
                        onPartnerChange = { partnerB = it },
                        savedProfiles = savedProfiles,
                        isAuthenticated = isAuthenticated,
                        selectedProfileId = selectedProfileB,
                        showDropdown = showProfileDropdownB,
                        onToggleDropdown = { showProfileDropdownB = it },
                        onSelectProfile = {
                            selectedProfileB = it.id
                            partnerB = it.copy()
                            showProfileDropdownB = false
                        }
                    )
                }
            }
        }

        // 3. Action Buttons: Swap Partners, Clear Form, and Explicit Match Kundli Submit CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    val temp = partnerA
                    partnerA = partnerB
                    partnerB = temp
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("swap_partners_button")
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Swap Partners", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    partnerA = partnerA.copy(name = "", birthDate = "", birthTime = "", birthPlace = "")
                    partnerB = partnerB.copy(name = "", birthDate = "", birthTime = "", birthPlace = "")
                    submittedSnapshot = null
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("clear_matching_form_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = AstroTextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear Form", color = AstroTextSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = { handleMatchSubmit() },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MysticOrange),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("match_kundli_submit_button")
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (user.isPremium) "Match Kundli & Analyze Synastry" else "Match Kundli (Unlock Pro/VIP)",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 4. Results Section (Only rendered if submitted AND user is premium)
        if (liveMatchResult != null && user.isPremium) {
            // 36-Guna Score Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matching_score_banner"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131418),
                border = BorderStroke(1.dp, MysticOrange.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ashtakoot Compatibility Score",
                                color = AstroTextSecondary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${liveMatchResult.totalScore} / 36 Gunas",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontSerif,
                                modifier = Modifier.testTag("ashtakoot_total_score_value")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(AstroSuccess.copy(alpha = 0.18f))
                                .border(1.dp, AstroSuccess, RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${liveMatchResult.percentage}% Match",
                                color = AstroSuccess,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = liveMatchResult.traditionalCompatibilityVerdict,
                        color = Color(0xFFE2E8F0),
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )

                    // PDF export CTA (strictly gated behind registered account)
                    Button(
                        onClick = {
                            if (!canAccessMatchPdf) {
                                onOpenSignIn()
                                return@Button
                            }
                            val file = KundliMatchPdfGenerator.generateKundliMatchPdf(
                                context = context,
                                partnerA = partnerA,
                                partnerB = partnerB,
                                chartA = chartA,
                                chartB = chartB,
                                matchResult = liveMatchResult,
                                ownerUid = authenticatedOwnerUid,
                                isAuthenticated = isPermanentUser
                            )
                            lastGeneratedPdfFile = file
                            pdfStatusBanner = "Generated ${file.name} (${file.length() / 1024} KB)"
                            showPdfPreviewDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAccessMatchPdf) AstroPrimary else Color(0xFF1E293B)
                        ),
                        border = if (canAccessMatchPdf) null else BorderStroke(1.dp, MysticGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("download_match_dossier_pdf_button")
                    ) {
                        Icon(
                            if (canAccessMatchPdf) Icons.Default.PictureAsPdf else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (canAccessMatchPdf) Color.White else MysticGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (canAccessMatchPdf) "Export Match Dossier PDF" else "Sign In to Export Match PDF",
                            color = if (canAccessMatchPdf) Color.White else MysticGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Dual Lagna Preview Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PartnerPreviewBox(partnerA.name.ifBlank { "Partner 1" }, PartnerBlue, chartA, moonA)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PartnerPreviewBox(partnerB.name.ifBlank { "Partner 2" }, PartnerRose, chartB, moonB)
                }
            }

            // 8-Koota Grid Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ashtakoot_8_koota_grid_card"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131418),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Ashtakoot 8-Fold Compatibility Grid", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    liveMatchResult.kootas.forEach { k ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0C0D10))
                                .padding(12.dp)
                                .testTag("koota_row_${k.koota.lowercase().replace(" ", "_")}"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(k.koota, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("${k.score} / ${k.maxScore}", color = AstroPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(k.details, color = AstroTextSecondary, fontSize = 16.sp)
                        }
                    }
                }
            }

            // Dosha & Synastry Notes
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nadi_bhakoot_dosha_card"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131418),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Dosha & Synastry Analysis", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("• Mangal Status: Partner 1 (${if (isManglikA) "Manglik" else "Non-Manglik"}) vs Partner 2 (${if (isManglikB) "Manglik" else "Non-Manglik"})", color = Color(0xFFCBD5E1), fontSize = 16.sp)
                    Text("• Nadi Dosha: ${if (liveMatchResult.doshaChecks.nadiDosha) "Identified (Mitigation Advised)" else "Absent (Flawless Harmony)"}", color = if (liveMatchResult.doshaChecks.nadiDosha) PartnerRose else AstroSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("• Bhakoot Dosha: ${if (liveMatchResult.doshaChecks.bhakootDosha) "Identified" else "Absent"}", color = Color.White, fontSize = 16.sp)
                    liveMatchResult.relationshipStrengths.forEach { s ->
                        Text("✓ $s", color = AstroSuccess, fontSize = 16.sp)
                    }
                }
            }
        }

        InlineAdaptiveBanner(isAdFreeOrPremium = isAdFreeOrPremium, screenId = "matching")
    }

    // Upgrade Dialog for Free/Guest users trying to match
    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            containerColor = AstroSurface,
            title = { Text("Premium Matching Feature", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Ashtakoot 36-Guna compatibility scoring, Synastry analysis, and PDF dossiers are reserved for AstroRashi Premium and VIP members.", color = AstroTextSecondary, fontSize = 16.sp, lineHeight = 22.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showUpgradeDialog = false
                        onNavigateTab(NavTab.SUBSCRIPTION)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                    modifier = Modifier.testTag("matching_premium_upgrade_dialog_confirm")
                ) {
                    Text("Upgrade to Premium", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpgradeDialog = false }) {
                    Text("Cancel", color = AstroTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PartnerFormCard(
    title: String,
    accentColor: Color,
    partner: BirthProfile,
    onPartnerChange: (BirthProfile) -> Unit,
    savedProfiles: List<BirthProfile>,
    isAuthenticated: Boolean,
    selectedProfileId: String,
    showDropdown: Boolean,
    onToggleDropdown: (Boolean) -> Unit,
    onSelectProfile: (BirthProfile) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF131418),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isAuthenticated && savedProfiles.isNotEmpty()) {
                    Box {
                        TextButton(
                            onClick = { onToggleDropdown(!showDropdown) },
                            modifier = Modifier.testTag("load_${title.lowercase().replace(" ", "_")}_profile_btn")
                        ) {
                            Text("Load Profile ▾", color = AstroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { onToggleDropdown(false) },
                            modifier = Modifier.background(AstroSurface)
                        ) {
                            savedProfiles.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.relation})", color = Color.White, fontSize = 16.sp) },
                                    onClick = { onSelectProfile(p) }
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = partner.name,
                onValueChange = { onPartnerChange(partner.copy(name = it)) },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("${title.lowercase().replace(" ", "_")}_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = AstroBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OptionalGenderSelector(
                selectedGender = partner.gender,
                onGenderChange = { onPartnerChange(partner.copy(gender = it ?: "male")) },
                accentColor = accentColor
            )

            M3BirthDateField(
                label = "Birth Date",
                isoDate = partner.birthDate,
                onDateSelected = { onPartnerChange(partner.copy(birthDate = it)) },
                accentColor = accentColor,
                testTag = "${title.lowercase().replace(" ", "_")}_date_picker"
            )

            M3BirthTimeField(
                label = "Birth Time (24h)",
                hhMm = partner.birthTime,
                onTimeSelected = { onPartnerChange(partner.copy(birthTime = it)) },
                accentColor = accentColor,
                testTag = "${title.lowercase().replace(" ", "_")}_time_picker"
            )

            VerifiedPlaceAutocompleteField(
                label = "Place of Birth",
                placeText = partner.birthPlace,
                isVerified = partner.latitude != 0.0,
                accentColor = accentColor,
                onPlaceTextChange = { onPartnerChange(partner.copy(birthPlace = it)) },
                onCitySelected = { city ->
                    onPartnerChange(
                        partner.copy(
                            birthPlace = city.displayLabel,
                            latitude = city.latitude,
                            longitude = city.longitude,
                            timezone = city.timezone
                        )
                    )
                },
                inputTestTag = "${title.lowercase().replace(" ", "_")}_place_input"
            )
        }
    }
}

@Composable
private fun PartnerPreviewBox(
    name: String,
    accentColor: Color,
    chart: NatalChart,
    moon: PlanetPosition?
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131418),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = name.ifBlank { "Partner" },
                color = accentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            NorthIndianChart(chart = chart, size = 180.dp)
            Text(
                text = "Lagna: ${chart.ascendant.sign} • Moon: ${moon?.sign ?: "N/A"}",
                color = AstroTextSecondary,
                fontSize = 14.sp
            )
        }
    }
}
