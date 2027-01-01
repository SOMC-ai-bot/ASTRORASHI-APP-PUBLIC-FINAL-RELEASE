package com.astronex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ads.AdsManager
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.LockedInsightsAuthPrompt
import com.astronex.app.ui.components.reports.ReportDiagramCard
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.LifeReportDocGenerator
import com.astronex.app.utils.LifeReportPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReportsScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    isAuthenticated: Boolean = false,
    authenticatedOwnerUid: String? = null,
    onNavigateTab: (NavTab) -> Unit,
    onAskAI: (prompt: String) -> Unit,
    onOpenSignIn: () -> Unit = {},
    onOpenCreateAccount: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isPermanentUser = isAuthenticated &&
        !authenticatedOwnerUid.isNullOrBlank() &&
        !authenticatedOwnerUid.startsWith("guest", ignoreCase = true) &&
        !authenticatedOwnerUid.equals("unauthenticated", ignoreCase = true)
    val canAccessReports = FeatureAccessPolicy.canAccessReports(isPermanentUser)
    val isAdFreeOrPremium = isPermanentUser && (user.isAdFree || user.isPremium)
    val canExportAndShare = FeatureAccessPolicy.canExportOrShareLifeInsightsPdf(isPermanentUser, user.isPremium)

    var selectedCategory by remember { mutableStateOf("All 10 Reports") }
    var viewingReportItem by remember { mutableStateOf<ReportCatalogueItem?>(null) }
    var generatedReport by remember { mutableStateOf<GeneratedLifeReport?>(null) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    LaunchedEffect(canAccessReports, authenticatedOwnerUid) {
        if (!canAccessReports) {
            viewingReportItem = null
            generatedReport = null
            exportStatusMessage = null
        }
    }

    val categories = listOf("All 10 Reports", "Core Blueprints", "Love & Marriage", "Timelines & Transits", "Doshas & Remedies")

    val filteredCatalogue = remember(selectedCategory) {
        if (selectedCategory == "All 10 Reports") {
            ReportsEngine.CATALOGUE
        } else {
            ReportsEngine.CATALOGUE.filter { it.category == selectedCategory }
        }
    }

    fun openReport(item: ReportCatalogueItem) {
        if (!canAccessReports) {
            onOpenSignIn()
            return
        }
        if (!item.isFree && !user.isPremium) {
            onNavigateTab(NavTab.SUBSCRIPTION)
            return
        }
        AdsManager.showInterstitialIfAllowed(context, isAdFreeOrPremium = isAdFreeOrPremium, screenId = "reports")
        exportStatusMessage = null
        viewingReportItem = item
        generatedReport = ReportsEngine.generateFullReport(activeProfile, item.id)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("reports_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MysticGold.copy(alpha = 0.15f),
                            AstroPrimary.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MysticGold, modifier = Modifier.size(22.dp))
                Text(
                    text = appT("reports.title"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSerif
                )
            }
            val safeProfileSuffix = if (isAuthenticated && activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)) {
                " (${activeProfile.name})"
            } else ""
            Text(
                text = appT("reports.subtitle") + safeProfileSuffix,
                color = AstroTextSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            if (canAccessReports) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, MysticGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("unlock_all_reports_banner_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (user.isPremium) "✓ All 10 Reports Unlocked (${appT("common.pro_active")})" else appT("reports.unlock_all"),
                        color = MysticGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!canAccessReports) {
            LockedInsightsAuthPrompt(
                onSignIn = onOpenSignIn,
                onCreateAccount = onOpenCreateAccount
            )
            InlineAdaptiveBanner(
                isAdFreeOrPremium = false,
                screenId = "reports",
                testTag = "reports_ad_banner"
            )
            return@Column
        }

        // 2. Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("report_cat_${cat.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = cat,
                        color = if (active) Color.White else AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 3. Report Catalogue Cards (10 Reports)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            filteredCatalogue.forEach { item ->
                val isUnlocked = item.isFree || user.isPremium
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF131418))
                        .border(
                            width = 1.dp,
                            color = if (isUnlocked) Color.White.copy(alpha = 0.12f) else MysticGold.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { openReport(item) }
                        .padding(18.dp)
                        .testTag("report_card_${item.id}"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isUnlocked) AstroPrimary.copy(alpha = 0.16f) else MysticGold.copy(alpha = 0.16f))
                                .border(1.dp, if (isUnlocked) AstroPrimary.copy(alpha = 0.35f) else MysticGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (item.id) {
                                    "love-marriage", "ashtakoot-matching" -> Icons.Default.Favorite
                                    "career-wealth" -> Icons.Default.Work
                                    "dosha-remedial" -> Icons.Default.Security
                                    "vimshottari-timeline" -> Icons.Default.Schedule
                                    "gemstones-mantras" -> Icons.Default.Diamond
                                    "varshphala" -> Icons.Default.CalendarMonth
                                    "transits" -> Icons.Default.Layers
                                    "numerology-grid" -> Icons.Default.GridOn
                                    else -> Icons.Default.AutoAwesome
                                },
                                contentDescription = null,
                                tint = if (isUnlocked) AstroPrimary else MysticGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isUnlocked) AstroSuccess.copy(alpha = 0.15f) else MysticGold.copy(alpha = 0.15f))
                                .border(1.dp, if (isUnlocked) AstroSuccess.copy(alpha = 0.35f) else MysticGold.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isUnlocked) (if (item.isFree) "Free Report" else "✓ Unlocked") else item.priceLabel,
                                color = if (isUnlocked) AstroSuccess else MysticGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = item.description,
                        color = Color(0xFFCBD5E1),
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = MysticGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${item.chapterCount} In-Depth Structured Chapters • Tables & Charts",
                            color = MysticGold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isUnlocked) AstroPrimary else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isUnlocked) AstroPrimary else MysticGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable { openReport(item) }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!isUnlocked) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = if (isUnlocked) appT("reports.generate_view") else "Unlock with Premium (₹59)",
                                color = if (isUnlocked) Color.White else MysticGold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        InlineAdaptiveBanner(
            isAdFreeOrPremium = isAdFreeOrPremium,
            screenId = "reports",
            testTag = "reports_ad_banner"
        )
    }

    // Rich Structured Dossier Viewer Dialog (strictly registered users only)
    if (canAccessReports && viewingReportItem != null && generatedReport != null) {
        val item = viewingReportItem!!
        val rep = generatedReport!!
        val listState = rememberLazyListState()

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { viewingReportItem = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.92f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, AstroPrimary, RoundedCornerShape(20.dp))
                    .padding(16.dp)
                    .testTag("report_viewer_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dialog Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rep.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val reportOwnerPrefix = if (isAuthenticated && rep.profileName.isNotBlank() && !rep.profileName.equals("Guest Traveler", ignoreCase = true)) {
                            "${rep.profileName} • "
                        } else ""
                        Text(
                            text = "${reportOwnerPrefix}${rep.chapters.size} Chapters • ~${rep.totalWordCount()} words",
                            color = AstroPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .clickable { viewingReportItem = null }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("close_report_viewer_button")
                    ) {
                        Text("✕ Close", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Quick Jump Bar
                val hasOverviewBlock = rep.introductionParagraphs.isNotEmpty() || rep.methodologyTable != null
                val hasHighlightsBlock = rep.keyStrengths.isNotEmpty() || rep.keyGrowthAreas.isNotEmpty()
                val chapterOffset = 1 + (if (hasOverviewBlock) 1 else 0) + (if (hasHighlightsBlock) 1 else 0) + rep.primaryDiagrams.size

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        JumpChip("Overview") {
                            coroutineScope.launch { listState.animateScrollToItem(0) }
                        }
                    }
                    items(rep.chapters.size) { idx ->
                        val ch = rep.chapters[idx]
                        JumpChip("Ch ${ch.chapterNumber}") {
                            coroutineScope.launch { listState.animateScrollToItem(chapterOffset + idx) }
                        }
                    }
                    if (rep.masterRemedies.isNotEmpty()) {
                        item {
                            JumpChip("Remedies") {
                                coroutineScope.launch { listState.animateScrollToItem(chapterOffset + rep.chapters.size) }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Smooth Virtualized Dossier Reader
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Item 0: Dossier Cover Card
                    item {
                        DossierCoverCard(rep)
                    }

                    // Overview + Methodology
                    if (hasOverviewBlock) {
                        item {
                            DossierOverviewSection(rep)
                        }
                    }

                    // Key Strengths & Growth Areas
                    if (hasHighlightsBlock) {
                        item {
                            DossierHighlightsSection(rep)
                        }
                    }

                    // Primary Diagrams
                    items(rep.primaryDiagrams) { diagram ->
                        ReportDiagramCard(spec = diagram)
                    }

                    // Detailed Chapters
                    items(rep.chapters, key = { it.chapterNumber }) { chapter ->
                        DossierChapterCard(chapter)
                    }

                    // Master Remedies
                    if (rep.masterRemedies.isNotEmpty()) {
                        item {
                            DossierRemediesSection(rep.masterRemedies)
                        }
                    }

                    // Conclusion & Disclaimer
                    if (rep.overallConclusion.isNotEmpty() || rep.disclaimer.isNotBlank()) {
                        item {
                            DossierConclusionSection(rep)
                        }
                    }

                    // Ask AI Follow-up link
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AstroPrimary.copy(alpha = 0.1f))
                                .border(1.dp, AstroPrimary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewingReportItem = null
                                    val forName = if (isAuthenticated && activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)) {
                                        " for ${activeProfile.name}"
                                    } else ""
                                    onAskAI("Please elaborate on my ${rep.title} report${forName} and answer my follow-up question.")
                                }
                                .padding(12.dp)
                                .testTag("ask_ai_about_report_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Discuss This Report with AstroRashi AI →",
                                color = AstroPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (exportStatusMessage != null) {
                    Text(
                        text = exportStatusMessage!!,
                        color = if (exportStatusMessage!!.startsWith("⚠")) AstroDanger else AstroSuccess,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("export_status_banner")
                    )
                }

                if (!canExportAndShare) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MysticGold.copy(alpha = 0.12f))
                            .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                            .testTag("report_pdf_locked_notice"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = appT("reports.pdf_locked_msg"),
                            color = MysticGold,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Export Actions Row (Download PDF, Download Word .doc - Premium only)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    !canExportAndShare -> Color(0xFF1E293B)
                                    isExporting -> AstroPrimary.copy(alpha = 0.6f)
                                    else -> AstroPrimary
                                }
                            )
                            .border(
                                1.dp,
                                if (canExportAndShare) Color.Transparent else MysticGold.copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = !isExporting) {
                                if (!canExportAndShare) {
                                    viewingReportItem = null
                                    onNavigateTab(NavTab.SUBSCRIPTION)
                                    return@clickable
                                }
                                isExporting = true
                                coroutineScope.launch {
                                    try {
                                        val pdfFile = withContext(Dispatchers.IO) {
                                            LifeReportPdfGenerator.generateLifeReportPdf(
                                                context = context,
                                                profile = activeProfile,
                                                reportId = item.id,
                                                ownerUid = authenticatedOwnerUid,
                                                isAuthenticated = isPermanentUser
                                            )
                                        }
                                        val sizeKb = (pdfFile.length() / 1024).coerceAtLeast(1)
                                        exportStatusMessage = "✓ Generated PDF: ${pdfFile.name} ($sizeKb KB)"
                                        LifeReportPdfGenerator.shareLifeReportPdf(context, pdfFile, rep.title)
                                    } catch (e: Exception) {
                                        exportStatusMessage = "⚠ Export failed: ${e.message ?: "Storage error"}"
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 11.dp)
                            .testTag("download_report_pdf_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!canExportAndShare) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = when {
                                isExporting -> "Generating..."
                                !canExportAndShare -> appT("common.premium_only")
                                else -> appT("reports.export_pdf")
                            },
                            color = if (canExportAndShare) Color.White else MysticGold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(
                                1.dp,
                                if (canExportAndShare) AstroPrimary.copy(alpha = 0.4f) else MysticGold.copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = !isExporting) {
                                if (!canExportAndShare) {
                                    viewingReportItem = null
                                    onNavigateTab(NavTab.SUBSCRIPTION)
                                    return@clickable
                                }
                                isExporting = true
                                coroutineScope.launch {
                                    try {
                                        val docFile = withContext(Dispatchers.IO) {
                                            LifeReportDocGenerator.generateLifeReportDoc(
                                                context = context,
                                                profile = activeProfile,
                                                reportId = item.id,
                                                ownerUid = authenticatedOwnerUid,
                                                isAuthenticated = isPermanentUser
                                            )
                                        }
                                        val sizeKb = (docFile.length() / 1024).coerceAtLeast(1)
                                        exportStatusMessage = "✓ Generated Word .doc: ${docFile.name} ($sizeKb KB)"
                                        LifeReportDocGenerator.shareLifeReportDoc(context, docFile, rep.title)
                                    } catch (e: Exception) {
                                        exportStatusMessage = "⚠ Export failed: ${e.message ?: "Storage error"}"
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 11.dp)
                            .testTag("download_report_doc_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!canExportAndShare) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = if (canExportAndShare) appT("reports.export_doc") else appT("common.upgrade_now"),
                            color = if (canExportAndShare) Color.White else MysticGold,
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

@Composable
private fun JumpChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, MysticGold.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = MysticGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DossierCoverCard(rep: GeneratedLifeReport) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1A1510), Color(0xFF0C0E14))
                )
            )
            .border(1.dp, MysticGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(MysticGold.copy(alpha = 0.16f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = rep.badgeText,
                color = MysticGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (rep.subtitle.isNotBlank()) {
            Text(
                text = rep.subtitle,
                color = Color(0xFFE2E8F0),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp
            )
        }
        if (rep.birthDetailsSummary.isNotBlank()) {
            Text(
                text = rep.birthDetailsSummary,
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (rep.coordinatesSummary.isNotBlank()) {
            Text(
                text = rep.coordinatesSummary,
                color = AstroTextMuted,
                fontSize = 14.sp
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBadge("${rep.chapters.size} Chapters", Modifier.weight(1f))
            StatBadge("${rep.totalTableCount()} Tables", Modifier.weight(1f))
            StatBadge("${rep.totalDiagramCount()} Charts", Modifier.weight(1f))
            StatBadge("${rep.totalWordCount()} Words", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatBadge(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun DossierOverviewSection(rep: GeneratedLifeReport) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Introduction & Astronomical Methodology",
            color = MysticGold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        rep.introductionParagraphs.forEach { p ->
            Text(
                text = p,
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }
        rep.methodologyTable?.let { tbl ->
            ReportTableCard(table = tbl)
        }
    }
}

@Composable
private fun DossierHighlightsSection(rep: GeneratedLifeReport) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (rep.keyStrengths.isNotEmpty()) {
            BulletHighlightCard(
                title = "Key Identified Chart Strengths",
                accent = AstroSuccess,
                items = rep.keyStrengths
            )
        }
        if (rep.keyGrowthAreas.isNotEmpty()) {
            BulletHighlightCard(
                title = "Key Growth & Focus Areas",
                accent = MysticGold,
                items = rep.keyGrowthAreas
            )
        }
    }
}

@Composable
private fun BulletHighlightCard(
    title: String,
    accent: Color,
    items: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = accent,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        items.forEach { bullet ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("•", color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = bullet,
                    color = Color(0xFFCBD5E1),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
private fun DossierChapterCard(chapter: GeneratedReportChapter) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "CHAPTER ${chapter.chapterNumber}",
            color = AstroPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = chapter.title,
            color = MysticGold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp
        )
        Text(
            text = chapter.subtitle,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        if (chapter.executiveSummary.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MysticGold.copy(alpha = 0.09f))
                    .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Executive Summary",
                    color = MysticGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = chapter.executiveSummary,
                    color = Color(0xFFF8FAFC),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }
        }

        chapter.contentParagraphs.forEach { para ->
            Text(
                text = para,
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }

        chapter.tables.forEach { tbl ->
            ReportTableCard(table = tbl)
        }

        chapter.chapterDiagram?.let { diag ->
            ReportDiagramCard(spec = diag)
        }

        if (chapter.traditionalInsights.isNotEmpty()) {
            BulletHighlightCard(
                title = "Classical Jyotish Principles",
                accent = AstroPrimary,
                items = chapter.traditionalInsights
            )
        }

        if (chapter.practicalGuidance.isNotEmpty()) {
            BulletHighlightCard(
                title = "Practical Action Guidance",
                accent = AstroSuccess,
                items = chapter.practicalGuidance
            )
        }

        if (chapter.chapterConclusion.isNotBlank()) {
            Text(
                text = "Synthesis: ${chapter.chapterConclusion}",
                color = Color(0xFFE2E8F0),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun ReportTableCard(table: ReportTable) {
    val weights = if (table.columnWeights.size == table.headers.size) {
        table.columnWeights
    } else {
        List(table.headers.size) { 1f }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF07080B))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
    ) {
        Text(
            text = table.title,
            color = MysticGold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AstroPrimary.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            table.headers.forEachIndexed { idx, h ->
                Text(
                    text = h,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(weights.getOrElse(idx) { 1f })
                )
            }
        }
        // Data rows
        table.rows.forEachIndexed { rIdx, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (rIdx % 2 == 0) Color.Transparent else Color.White.copy(alpha = 0.03f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEachIndexed { cIdx, cell ->
                    Text(
                        text = cell,
                        color = if (cIdx == 0) Color.White else Color(0xFFCBD5E1),
                        fontSize = 14.sp,
                        fontWeight = if (cIdx == 0) FontWeight.Bold else FontWeight.Bold,
                        lineHeight = 19.sp,
                        modifier = Modifier.weight(weights.getOrElse(cIdx) { 1f })
                    )
                }
            }
        }
    }
}

@Composable
private fun DossierRemediesSection(remedies: List<ReportRemedialItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Traditional Remedies & Mindful Guidance",
            color = MysticGold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        remedies.forEach { rem ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${rem.category.uppercase()} • ${rem.title}",
                    color = AstroPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rem.guidance,
                    color = Color(0xFFCBD5E1),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
                Text(
                    text = "Timing: ${rem.timing}",
                    color = MysticGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DossierConclusionSection(rep: GeneratedLifeReport) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, AstroPrimary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Overall Dossier Conclusion",
            color = AstroPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        rep.overallConclusion.forEach { p ->
            Text(
                text = p,
                color = Color(0xFFCBD5E1),
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }
        if (rep.disclaimer.isNotBlank()) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Text(
                text = rep.disclaimer,
                color = AstroTextMuted,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
        }
    }
}
