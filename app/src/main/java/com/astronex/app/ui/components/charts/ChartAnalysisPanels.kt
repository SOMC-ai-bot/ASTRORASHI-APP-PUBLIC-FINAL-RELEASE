package com.astronex.app.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.*
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.BirthChartPdfGenerator
import java.io.File

private val OrangeAccent = Color(0xFFF97316)
private val EmeraldGreen = Color(0xFF10B981)
private val RoseBadge = Color(0xFFFB7185)
private val DarkCardBg = Color(0xFF0C0D12)
private val PanelBorder = Color(0xFF1E2230)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlacementCardsPanel(
    chart: NatalChart,
    selectedPlanet: String?,
    onSelectPlanet: (String) -> Unit,
    onAskAI: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("placement_cards_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        chart.planets.forEach { planet ->
            val isSelected = selectedPlanet == planet.name
            val dignityColor = when (planet.dignity) {
                "Domicile", "Exalted" -> EmeraldGreen
                "Debilitated" -> RoseBadge
                else -> AstroTextMuted
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) Color(0xFF18141E) else DarkCardBg)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) OrangeAccent else PanelBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectPlanet(planet.name) }
                    .padding(16.dp)
                    .testTag("placement_card_${planet.name.lowercase()}"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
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
                                .background(Color(0xFF141824))
                                .border(1.dp, Color(0xFFD8C58A).copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = planet.symbol,
                                color = AstroPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = planet.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (planet.isRetrograde) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(RoseBadge.copy(alpha = 0.15f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "Rx Retrograde",
                                            color = RoseBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (planet.isCombust) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(OrangeAccent.copy(alpha = 0.18f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "Combust",
                                            color = OrangeAccent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${planet.signSymbol} ${planet.sign} • ${planet.degree}° ${planet.minute}' • House ${planet.house}",
                                color = AstroPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(dignityColor.copy(alpha = 0.14f))
                            .border(1.dp, dignityColor.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = planet.dignity,
                            color = dignityColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val nak = planet.nakshatra
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF12141D))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text("NAKSHATRA & PADA", color = AstroTextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (nak != null) "${nak.name} (${nak.sanskritName}) • Pada ${nak.pada}" else "—",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text("STAR LORD & DEITY", color = AstroTextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (nak != null) "${nak.lord} • ${nak.deity}" else planet.ruler,
                            color = Color(0xFFE6D3A7),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text("SPEED (°/DAY)", color = AstroTextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${planet.speed}°/d",
                            color = if (planet.speed < 0) RoseBadge else EmeraldGreen,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontMono
                        )
                    }
                }

                Text(
                    text = planet.interpretation,
                    color = AstroTextSecondary,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${planet.element} • ${planet.modality} • Ruled by ${planet.ruler}",
                        color = AstroTextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1D1829))
                            .border(1.dp, Color(0xFFC24E78).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable {
                                onAskAI("What does having ${planet.name} in ${planet.sign} in the ${planet.house}th house (${nak?.name ?: ""} Nakshatra, Pada ${nak?.pada ?: 1}) mean for my life and personality?")
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("ask_ai_placement_${planet.name.lowercase()}")
                    ) {
                        Text(
                            text = "✦ Ask AI",
                            color = AstroPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VimshottariDashaDrilldownPanel(
    birthDate: String,
    chart: NatalChart
) {
    val moon = chart.planets.find { it.name == "Moon" }
    val dashaData = remember(birthDate, moon?.fullDegree) {
        AstrologyCalculator.calculateVimshottariDasha(
            birthDateStr = birthDate,
            moonLongitude = moon?.fullDegree ?: 120.0
        )
    }

    var selectedMahaLord by remember(dashaData) {
        mutableStateOf(dashaData.mahadashas.find { it.isCurrent }?.lord ?: dashaData.mahadashas.first().lord)
    }
    val activeMaha = dashaData.mahadashas.find { it.lord == selectedMahaLord } ?: dashaData.mahadashas.first()

    var selectedAntarLord by remember(activeMaha) {
        mutableStateOf(activeMaha.antardashas.find { it.isCurrent }?.lord ?: activeMaha.antardashas.first().lord)
    }
    val activeAntar = activeMaha.antardashas.find { it.lord == selectedAntarLord } ?: activeMaha.antardashas.first()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCardBg)
            .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .testTag("vimshottari_dasha_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF141722))
                .border(1.dp, OrangeAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "ACTIVE VIMSHOTTARI CYCLE (120-YEAR SYSTEM)",
                    color = OrangeAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "${dashaData.currentMahadasha} MD • ${dashaData.currentAntardasha} AD • ${dashaData.currentPratyantardasha} PD",
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Birth Star: ${dashaData.birthNakshatra} (Lord: ${dashaData.birthNakshatraLord}) • Balance at Birth: ${dashaData.balanceYearsAtBirth} yrs",
                    color = AstroTextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Text(
            text = "LEVEL 1: MAHADASHA (MAJOR PERIODS — TAP TO DRILL DOWN)",
            color = AstroPrimary,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            dashaData.mahadashas.forEach { maha ->
                val isSelected = maha.lord == activeMaha.lord
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isSelected -> OrangeAccent.copy(alpha = 0.16f)
                                maha.isCurrent -> Color(0xFF151E2E)
                                else -> Color(0xFF12131A)
                            }
                        )
                        .border(
                            1.dp,
                            if (isSelected) OrangeAccent else if (maha.isCurrent) AstroPrimary.copy(alpha = 0.5f) else PanelBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedMahaLord = maha.lord }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("mahadasha_row_${maha.lord.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${maha.lord} Mahadasha",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(${maha.durationYears} yrs)",
                            color = AstroTextMuted,
                            fontSize = 11.sp
                        )
                        if (maha.isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EmeraldGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("CURRENT", color = EmeraldGreen, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Text(
                        text = "${maha.startDate} → ${maha.endDate}",
                        color = AstroTextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontMono
                    )
                }
            }
        }

        HorizontalDivider(color = PanelBorder)

        Text(
            text = "LEVEL 2: ${activeMaha.lord.uppercase()} MAHADASHA → ANTARDASHA SUB-PERIODS",
            color = OrangeAccent,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            activeMaha.antardashas.forEach { antar ->
                val isSelected = antar.lord == activeAntar.lord
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) AstroPrimary.copy(alpha = 0.16f) else Color(0xFF12131A))
                        .border(
                            1.dp,
                            if (isSelected) AstroPrimary else PanelBorder,
                            RoundedCornerShape(9.dp)
                        )
                        .clickable { selectedAntarLord = antar.lord }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("antardasha_row_${antar.lord.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${activeMaha.lord} / ${antar.lord}",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (antar.isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(OrangeAccent.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("ACTIVE AD", color = OrangeAccent, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Text(
                        text = "${antar.startDate} → ${antar.endDate}",
                        color = AstroTextSecondary,
                        fontSize = 10.5.sp,
                        fontFamily = FontMono
                    )
                }
            }
        }

        HorizontalDivider(color = PanelBorder)

        Text(
            text = "LEVEL 3: ${activeMaha.lord.uppercase()} / ${activeAntar.lord.uppercase()} → PRATYANTARDASHA MICRO-PERIODS",
            color = EmeraldGreen,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Column(
            modifier = Modifier.testTag("pratyantardasha_list"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            activeAntar.pratyantardashas.forEach { praty ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (praty.isCurrent) EmeraldGreen.copy(alpha = 0.14f) else Color(0xFF101218))
                        .border(
                            1.dp,
                            if (praty.isCurrent) EmeraldGreen else PanelBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("pratyantardasha_row_${praty.lord.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${activeMaha.lord} • ${activeAntar.lord} • ${praty.lord}",
                        color = if (praty.isCurrent) EmeraldGreen else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${praty.startDate} → ${praty.endDate}",
                        color = AstroTextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontMono
                    )
                }
            }
        }
    }
}

@Composable
fun YogasAndDoshasPanel(chart: NatalChart) {
    val yogas = remember(chart) { AstrologyCalculator.detectChartYogas(chart) }
    val mangal = remember(chart) { AstrologyCalculator.calculateMangalDosha(chart) }
    val kaalSarp = remember(chart) { AstrologyCalculator.calculateKaalSarpDosha(chart) }
    val sadeSati = remember(chart) { AstrologyCalculator.calculateSadeSati(chart) }
    val pitra = remember(chart) { AstrologyCalculator.calculatePitraDosha(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yogas_and_doshas_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "✦ CLASSICAL PARASHARI YOGAS (${yogas.size} DETECTED)",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )

            if (yogas.isEmpty()) {
                Text(
                    text = "Balanced Parashari Configuration — Planets form steady elemental support without extreme volatility.",
                    color = AstroTextSecondary,
                    fontSize = 12.5.sp
                )
            } else {
                yogas.forEach { yoga ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF13151F))
                            .border(1.dp, Color(0xFFD8C58A).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = yoga.name,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${yoga.sanskritName} • ${yoga.planetsInvolved.joinToString(" + ")} (Houses: ${yoga.housesInvolved.joinToString(", ")})",
                                    color = AstroPrimary,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldGreen.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = yoga.strength.uppercase(),
                                    color = EmeraldGreen,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text(text = yoga.description, color = AstroTextSecondary, fontSize = 12.sp)
                        Text(text = "Life Impact: ${yoga.lifeImpact}", color = Color(0xFFE6D3A7), fontSize = 11.5.sp)
                    }
                }
            }
        }

        DoshaSummaryCard(
            title = "Mangal Dosha (Kuja Dosha)",
            badge = mangal.severity.uppercase(),
            isClear = !mangal.isManglik,
            summary = mangal.verdict,
            details = mangal.cancellations.ifEmpty { mangal.remedies.take(2) }
        )

        DoshaSummaryCard(
            title = "Kaal Sarp Dosha (${kaalSarp.typeName})",
            badge = kaalSarp.severity.uppercase(),
            isClear = !kaalSarp.isPresent,
            summary = kaalSarp.description,
            details = kaalSarp.remedies.take(2)
        )

        DoshaSummaryCard(
            title = "Shani Sade Sati (${sadeSati.natalMoonSign} Moon)",
            badge = if (sadeSati.isActive) sadeSati.intensity.uppercase() else "INACTIVE",
            isClear = !sadeSati.isActive,
            summary = sadeSati.summary,
            details = sadeSati.phases.map { "${it.phase}: ${it.sign} (${it.status.uppercase()})" }
        )

        DoshaSummaryCard(
            title = "Pitra Dosha (Ancestral Karma Audit)",
            badge = pitra.severity.uppercase(),
            isClear = !pitra.isPresent,
            summary = pitra.description,
            details = pitra.triggers.ifEmpty { pitra.remedies.take(2) }
        )
    }
}

@Composable
private fun DoshaSummaryCard(
    title: String,
    badge: String,
    isClear: Boolean,
    summary: String,
    details: List<String>
) {
    val accent = if (isClear) EmeraldGreen else OrangeAccent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkCardBg)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text = badge, color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
        Text(text = summary, color = AstroTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        details.forEach { d ->
            Text(text = "• $d", color = AstroTextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
fun JaiminiAndKpPanel(chart: NatalChart) {
    val karakas = remember(chart) { AstrologyCalculator.calculateCharaKarakas(chart) }
    val ishta = remember(chart) { AstrologyCalculator.calculateIshtaDevata(chart) }
    val kpSubLords = remember(chart) { AstrologyCalculator.calculateKpNatalSubLords(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jaimini_and_kp_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF14121D))
                .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ JAIMINI KARAKAMSA & ISHTA DEVATA",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = ishta.primaryDeity,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontDisplay
            )
            Text(
                text = "Atmakaraka (AK): ${ishta.atmakaraka} • Karakamsa (D9): ${ishta.karakamsaSign} • 12th from Karakamsa: ${ishta.twelfthFromKarakamsaSign} (${ishta.guidingPlanet})",
                color = AstroPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Mantra: ${ishta.mantra}",
                color = Color(0xFFE6D3A7),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ishta.spiritualPath,
                color = AstroTextSecondary,
                fontSize = 12.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ 8 JAIMINI CHARA KARAKAS (SOUL SIGNIFICATORS)",
                color = AstroPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            karakas.forEach { k ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF13151E))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${k.code} • ${k.sanskritName} (${k.title})",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = k.signification,
                            color = AstroTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${k.planet} in ${k.sign}",
                            color = EmeraldGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${k.formattedDegree} • H${k.house}",
                            color = OrangeAccent,
                            fontSize = 11.sp,
                            fontFamily = FontMono
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ KRISHNAMURTI PADHDHATI (KP) NATAL SUB-LORDS",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            kpSubLords.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF12141C))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = item.body, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${item.degreeFormatted} • ${item.nakshatra}", color = AstroTextMuted, fontSize = 10.5.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        KpPill("RL: ${item.signLord}", AstroTextSecondary)
                        KpPill("NL: ${item.starLord}", AstroPrimary)
                        KpPill("SL: ${item.subLord}", OrangeAccent)
                    }
                }
            }
        }

        // KP Horary 1-249 Table Lookup & Live KP Ruling Planets (RP)
        var selectedHoraryNumber by remember { mutableIntStateOf(108) }
        val horaryResult = remember(selectedHoraryNumber) {
            AstrologyCalculator.calculateKpHorary(selectedHoraryNumber)
        }
        val rulingPlanets = remember(chart) {
            AstrologyCalculator.calculateKpRulingPlanetsNow()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .testTag("kp_horary_249_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "✦ KP HORARY 1–249 SUB-LORD TABLE",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(1, 27, 108, 144, 249).forEach { preset ->
                    val active = selectedHoraryNumber == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) OrangeAccent else Color(0xFF181B26))
                            .clickable { selectedHoraryNumber = preset }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("kp_horary_preset_$preset")
                    ) {
                        Text(
                            text = "#$preset",
                            color = if (active) Color.White else AstroTextSecondary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF181B26))
                        .clickable {
                            selectedHoraryNumber = if (selectedHoraryNumber > 1) selectedHoraryNumber - 1 else 249
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("kp_horary_prev_btn")
                ) {
                    Text("− Prev", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(
                    text = "Horary #${horaryResult.horaryNumber}/249 • ${horaryResult.startingDegree}° (${horaryResult.sign})",
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontMono,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF181B26))
                        .clickable {
                            selectedHoraryNumber = if (selectedHoraryNumber < 249) selectedHoraryNumber + 1 else 1
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("kp_horary_next_btn")
                ) {
                    Text("Next +", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF12141C))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${horaryResult.nakshatra} Constellation",
                        color = EmeraldGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sign: ${horaryResult.sign} (${horaryResult.signLord})",
                        color = AstroTextMuted,
                        fontSize = 10.5.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KpPill("RL: ${horaryResult.signLord}", AstroTextSecondary)
                    KpPill("NL: ${horaryResult.starLord}", AstroPrimary)
                    KpPill("SL: ${horaryResult.subLord}", OrangeAccent)
                }
            }

            Text(
                text = horaryResult.guidance,
                color = AstroTextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )

            HorizontalDivider(color = PanelBorder)

            Text(
                text = "✦ KP RULING PLANETS (RP AT ${rulingPlanets.calculatedAt} UTC)",
                color = AstroPrimary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KpPill("Day: ${rulingPlanets.dayLord}", EmeraldGreen)
                KpPill("Moon NL/SL: ${rulingPlanets.moonStarLord}/${rulingPlanets.moonSubLord}", AstroPrimary)
                KpPill("Lagna NL/SL: ${rulingPlanets.ascendantStarLord}/${rulingPlanets.ascendantSubLord}", OrangeAccent)
            }
        }
    }
}

@Composable
private fun KpPill(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(text = label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun AshtakavargaPanel(chart: NatalChart) {
    val ashtakavarga = remember(chart) { AstrologyCalculator.calculateAshtakavarga(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ashtakavarga_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✦ SARVASHTAKAVARGA (SAV) — 12 SIGN BINDU STRENGTH",
                        color = OrangeAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Strongest: ${ashtakavarga.strongestSign} • Weakest: ${ashtakavarga.weakestSign}",
                        color = AstroTextSecondary,
                        fontSize = 11.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${ashtakavarga.totalBindus} Total Bindus",
                        color = EmeraldGreen,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            ashtakavarga.signs.forEachIndexed { idx, sign ->
                val bindus = ashtakavarga.savTotals[idx]
                val fraction = (bindus / 45f).coerceIn(0.1f, 1f)
                val barColor = when {
                    bindus >= 30 -> EmeraldGreen
                    bindus >= 25 -> AstroPrimary
                    else -> OrangeAccent
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = sign.take(3).uppercase(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF181B26))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor)
                        )
                    }
                    Text(
                        text = "$bindus",
                        color = barColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontMono,
                        modifier = Modifier.width(26.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ BHINNASHTAKAVARGA (BAV) — INDIVIDUAL GRAHA BINDUS",
                color = AstroPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("GRAHA", color = AstroTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp))
                        ashtakavarga.signs.forEach { s ->
                            Text(s.take(2).uppercase(), color = OrangeAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        }
                    }
                    ashtakavarga.bavMatrix.forEach { (planetName, rowBindus) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(planetName, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(64.dp))
                            rowBindus.forEach { b ->
                                Text(
                                    text = b.toString(),
                                    color = if (b >= 5) EmeraldGreen else AstroTextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontMono,
                                    modifier = Modifier.width(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BhavaChalitAspectsTransitsPanel(
    chart: NatalChart,
    transits: List<TransitEvent>,
    onAskAI: (String) -> Unit
) {
    val bhavaHouses = remember(chart) { AstrologyCalculator.calculateBhavaChalit(chart) }
    val shadbalaRows = remember(chart) { AstrologyCalculator.calculateShadbala(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bhava_aspects_transits_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Shadbala Six-Fold Planetary Strength Table & Rupas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .testTag("shadbala_panel"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ SHADBALA — SIX-FOLD PLANETARY STRENGTH (RUPAS)",
                color = EmeraldGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            shadbalaRows.forEach { row ->
                val isStrong = row.totalRupas >= row.requiredRupas
                val barColor = if (isStrong) EmeraldGreen else OrangeAccent
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF12141C))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${row.planet} (${row.totalRupas} / ${row.requiredRupas} Rupas)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${row.percentage}% • Sthana ${row.sthanaBala} | Dig ${row.digBala} | Kala ${row.kalaBala}",
                            color = barColor,
                            fontSize = 10.5.sp,
                            fontFamily = FontMono,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF181B26))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((row.percentage / 100f).coerceIn(0.1f, 1f))
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }

        // 2. Sudarshana Chakra (Triple Reference Ring: Lagna, Chandra/Moon, Surya/Sun)
        val moonSign = chart.planets.find { it.name == "Moon" }?.sign ?: chart.ascendant.sign
        val sunSign = chart.planets.find { it.name == "Sun" }?.sign ?: chart.ascendant.sign
        val allSigns = listOf(
            "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
            "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
        )
        val lagnaStart = allSigns.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val chandraStart = allSigns.indexOf(moonSign).coerceAtLeast(0)
        val suryaStart = allSigns.indexOf(sunSign).coerceAtLeast(0)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .testTag("sudarshana_chakra_panel"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ SUDARSHANA CHAKRA (TRIPLE LAGNA • CHANDRA • SURYA WHEEL)",
                color = AstroPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Inner Ring: Lagna (${chart.ascendant.sign}) • Middle Ring: Chandra ($moonSign) • Outer Ring: Surya ($sunSign)",
                color = AstroTextSecondary,
                fontSize = 11.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (0 until 12).forEach { hIdx ->
                    val houseNum = hIdx + 1
                    val lagnaSign = allSigns[(lagnaStart + hIdx) % 12]
                    val chandraSign = allSigns[(chandraStart + hIdx) % 12]
                    val suryaSign = allSigns[(suryaStart + hIdx) % 12]
                    Column(
                        modifier = Modifier
                            .width(92.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF12141C))
                            .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "BHAVA $houseNum",
                            color = OrangeAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Lagna: ${lagnaSign.take(3)}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Moon: ${chandraSign.take(3)}",
                            color = AstroPrimary,
                            fontSize = 10.5.sp
                        )
                        Text(
                            text = "Sun: ${suryaSign.take(3)}",
                            color = EmeraldGreen,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ BHAVA CHALIT CUSP & PLANET SHIFT TABLE",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            bhavaHouses.forEach { bh ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF12141C))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Bhava ${bh.house} • ${bh.signSymbol} ${bh.sign}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Span: ${bh.startDegree}° → ${bh.endDegree}° (Mid: ${bh.cuspMidDegree}°)",
                            color = AstroTextMuted,
                            fontSize = 10.5.sp,
                            fontFamily = FontMono
                        )
                    }
                    Text(
                        text = bh.bhavaPlanets.joinToString(", ").ifEmpty { "—" },
                        color = if (bh.shiftedPlanets.isNotEmpty()) OrangeAccent else EmeraldGreen,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ PLANETARY ASPECTS (DRISHTI & GEOMETRIC ANGLES)",
                color = AstroPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            chart.aspects.forEach { aspect ->
                val badgeColor = if (aspect.isHarmonious) AstroPrimary else Color(0xFFC24E78)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF12141C))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${aspect.planet1} ${aspect.symbol} ${aspect.type} ${aspect.planet2}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Orb ${aspect.orb}° • ${if (aspect.isHarmonious) "Harmonious" else "Dynamic"}",
                            color = badgeColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = aspect.description, color = AstroTextSecondary, fontSize = 11.5.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCardBg)
                .border(1.dp, PanelBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ ACTIVE PLANETARY TRANSITS (GOCHAR)",
                color = EmeraldGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            transits.forEach { tr ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF12141C))
                        .clickable {
                            onAskAI("Tell me more about the transit of ${tr.transitPlanet} ${tr.aspectType} my ${tr.natalTarget} (${tr.title}) and how to navigate it.")
                        }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = tr.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = tr.peakDate, color = OrangeAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Transit ${tr.transitPlanet} in ${tr.transitSign} • ${tr.aspectType} • ${tr.natalTarget}",
                        color = AstroPrimary,
                        fontSize = 11.sp
                    )
                    Text(text = tr.summary, color = AstroTextSecondary, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
fun BirthChartDownloadModal(
    isOpen: Boolean,
    onClose: () -> Unit,
    profile: BirthProfile,
    chart: NatalChart,
    isFreePlan: Boolean,
    onNavigateUpgrade: () -> Unit,
    onPdfGenerated: ((File) -> Unit)? = null
) {
    if (!isOpen) return
    val context = LocalContext.current
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF120E1A))
                .border(1.5.dp, Color(0xFFD8C58A).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(20.dp)
                .testTag("birth_chart_download_modal"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MASTER KUNDLI DOSSIER EXPORT",
                        color = OrangeAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${profile.name}'s 4-Page Birth Chart PDF",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onClose)
                        .testTag("close_birth_chart_modal_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1524))
                    .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "File: your_birth_chart.pdf • 4 Pages (A4 Print-Ready)",
                    color = AstroPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontMono
                )
                Text(
                    text = "• Page 1: Cover, Native Birth Metadata, Sacred Triad, Vector D1 & D9 Kundli\n• Page 2: Complete Planetary Ephemeris Table & Ashtakavarga SAV Matrix\n• Page 3: Synthesis of 12 Bhavas & 120-Year Vimshottari Mahadasha Timeline\n• Page 4: Classical Yogas, Dosha Audit, Jaimini Karakas & Remedies",
                    color = AstroTextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp
                )
            }

            if (isFreePlan) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OrangeAccent.copy(alpha = 0.12f))
                        .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Premium Membership Required",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Birth Chart PDF Export & Share is available exclusively for signed-in Premium users.",
                            color = AstroTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (statusMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .border(1.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .testTag("pdf_export_status_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = statusMessage ?: "",
                        color = EmeraldGreen,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF97316), Color(0xFFEA580C))
                            )
                        )
                        .clickable {
                            if (isFreePlan) {
                                onClose()
                                onNavigateUpgrade()
                                return@clickable
                            }
                            val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                context = context,
                                profile = profile,
                                chart = chart,
                                fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME
                            )
                            exportedFile = file
                            statusMessage = "Saved ${file.name} (${file.length() / 1024} KB)"
                            onPdfGenerated?.invoke(file)
                        }
                        .padding(vertical = 12.dp)
                        .testTag("confirm_generate_pdf_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isFreePlan) Icons.Default.Lock else Icons.Default.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFreePlan) "Unlock PDF" else "Download PDF",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1B2234))
                        .border(1.dp, AstroPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (isFreePlan) {
                                onClose()
                                onNavigateUpgrade()
                                return@clickable
                            }
                            val file = exportedFile ?: BirthChartPdfGenerator.generateFullBirthChartPdf(
                                context = context,
                                profile = profile,
                                chart = chart,
                                fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME
                            ).also {
                                exportedFile = it
                                onPdfGenerated?.invoke(it)
                            }
                            statusMessage = "Shared ${file.name} via Android Share Sheet"
                            BirthChartPdfGenerator.shareBirthChartPdf(context, file, profile.name)
                        }
                        .padding(vertical = 12.dp)
                        .testTag("share_birth_chart_pdf_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isFreePlan) Icons.Default.Lock else Icons.Default.Share,
                        contentDescription = null,
                        tint = AstroPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFreePlan) "Unlock Share" else "Share Dossier",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isFreePlan) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable {
                            onClose()
                            onNavigateUpgrade()
                        }
                        .padding(vertical = 10.dp)
                        .testTag("modal_upgrade_plan_button"),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "View Store & Upgrade Membership →",
                        color = Color(0xFFE6D3A7),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
