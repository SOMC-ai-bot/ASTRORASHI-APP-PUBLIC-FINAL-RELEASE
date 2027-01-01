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
import com.astronex.app.i18n.BeginnerExplainerTranslations
import com.astronex.app.i18n.ChartsPanelTranslations
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.theme.*
import com.astronex.app.utils.BirthChartPdfGenerator
import java.io.File

private val OrangeAccent = Color(0xFFF97316)
private val EmeraldGreen = Color(0xFF10B981)
private val RoseBadge = Color(0xFFFB7185)
private val DarkCardBg = Color(0xFF0C0D12)
private val PanelBorder = Color(0xFF1E2230)

@Composable
private fun BeginnerGuideBanner(
    title: String,
    whatItIs: String,
    whyItMatters: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF121521))
            .border(1.dp, AstroPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "💡 $title",
            color = AstroPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = whatItIs,
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = whyItMatters,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SimpleMeaningBlock(
    lang: LanguageCode,
    technicalResult: String,
    simpleMeaning: String,
    whyItMatters: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF12151E))
            .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "${BeginnerExplainerTranslations.technicalResultLabel(lang)} $technicalResult",
            color = AstroPrimary,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${BeginnerExplainerTranslations.simpleMeaningLabel(lang)} $simpleMeaning",
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${BeginnerExplainerTranslations.whyItMattersLabel(lang)} $whyItMatters",
            color = AstroTextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun plainHouseArea(house: Int): String = when (house) {
    1 -> "your personality, appearance, and how you approach life"
    2 -> "money, savings, family values, and communication"
    3 -> "everyday communication, courage, skills, and siblings"
    4 -> "home, family life, comfort, and emotional security"
    5 -> "creativity, education, hobbies, joy, and children"
    6 -> "work routines, health habits, service, and daily challenges"
    7 -> "marriage, close relationships, and partnerships"
    8 -> "major life changes, shared finances, and personal transformation"
    9 -> "higher learning, beliefs, long journeys, and personal growth"
    10 -> "career, professional life, and public reputation"
    11 -> "friends, social circles, achievements, and long-term goals"
    12 -> "rest, privacy, expenses, reflection, and foreign connections"
    else -> "this traditional area of life"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlacementCardsPanel(
    chart: NatalChart,
    selectedPlanet: String?,
    onSelectPlanet: (String) -> Unit,
    onAskAI: (String) -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("placement_cards_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BeginnerGuideBanner(
            title = "How to Read Planet Placements",
            whatItIs = "Each card shows where a planet sits in your birth chart by sign (style), house (life area), and Nakshatra (Moon's star group, divided into 4 quarters called Pada). 'Rx' (Retrograde) means the planet appears to move backward from Earth; 'Combust' means it sits close to the Sun.",
            whyItMatters = "Traditional interpretations reflect themes for self-reflection, not guaranteed events. Tap any planet to highlight it."
        )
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
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = LocaleUtils.translatePlanet(planet.name, lang),
                                    color = Color.White,
                                    fontSize = 16.sp,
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
                                            text = "Rx ${appT("dignity.retrograde")}",
                                            color = RoseBadge,
                                            fontSize = 14.sp,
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
                                            text = appT("dignity.combust"),
                                            color = OrangeAccent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${planet.signSymbol} ${LocaleUtils.translateSign(planet.sign, lang)} • ${LocaleUtils.formatInt(planet.degree, lang)}° ${LocaleUtils.formatInt(planet.minute, lang)}' • ${appT("charts.house")} ${LocaleUtils.formatInt(planet.house, lang)}",
                                color = AstroPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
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
                            text = LocaleUtils.translateDignity(planet.dignity, lang),
                            color = dignityColor,
                            fontSize = 14.sp,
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
                        Text("${appT("charts.nakshatra")} & ${appT("charts.pada")}".uppercase(), color = AstroTextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (nak != null) "${LocaleUtils.translateNakshatra(nak.name, lang)} (${nak.sanskritName}) • ${appT("charts.pada")} ${LocaleUtils.formatInt(nak.pada, lang)}" else "—",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text(ChartsPanelTranslations.starLordDeityLabel(lang), color = AstroTextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (nak != null) "${LocaleUtils.translatePlanet(nak.lord, lang)} • ${nak.deity}" else LocaleUtils.translatePlanet(planet.ruler, lang),
                            color = Color(0xFFE6D3A7),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text(ChartsPanelTranslations.speedLabel(lang), color = AstroTextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${LocaleUtils.formatDecimal(planet.speed, 2, lang)}°/d",
                            color = if (planet.speed < 0) RoseBadge else EmeraldGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontMono
                        )
                    }
                }

                SimpleMeaningBlock(
                    lang = lang,
                    technicalResult = "${planet.name} in ${planet.sign}, House ${planet.house} (${planet.dignity})${if (planet.isRetrograde) ", Retrograde (Rx)" else ""}${if (planet.isCombust) ", Combust" else ""}.",
                    simpleMeaning = planet.interpretation.ifBlank {
                        "In traditional astrology, this links ${planet.name}'s themes with ${plainHouseArea(planet.house)}."
                    },
                    whyItMatters = "House ${planet.house} traditionally relates to ${plainHouseArea(planet.house)}."
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${LocaleUtils.translateElement(planet.element, lang)} • ${LocaleUtils.translateModality(planet.modality, lang)} • ${appT("charts.lord")}: ${LocaleUtils.translatePlanet(planet.ruler, lang)}",
                        color = AstroTextMuted,
                        fontSize = 14.sp,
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
                            text = "✦ ${appT("tools.ask_ai")}",
                            color = AstroPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VimshottariDashaDrilldownPanel(
    birthDate: String,
    chart: NatalChart
) {
    val lang = LocalAppLanguage.current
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
        BeginnerGuideBanner(
            title = "Understanding Life Periods (Vimshottari Dasha)",
            whatItIs = "Think of your life like a book of chapters: Mahadasha is the major chapter (years long), Antardasha is a sub-chapter (months to a few years), and Pratyantardasha is a short phase (weeks to months).",
            whyItMatters = "Knowing which chapter is highlighted helps you notice the broad life themes people traditionally reflect on during that time. Tap any period below to explore."
        )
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
                    text = ChartsUiTranslations.dashaActiveCycle(lang),
                    color = OrangeAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "${LocaleUtils.translatePlanet(dashaData.currentMahadasha, lang)} • ${LocaleUtils.translatePlanet(dashaData.currentAntardasha, lang)} • ${LocaleUtils.translatePlanet(dashaData.currentPratyantardasha, lang)}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ChartsPanelTranslations.dashaSummarySubtitle(
                        nak = dashaData.birthNakshatra,
                        lord = dashaData.birthNakshatraLord,
                        yrs = dashaData.balanceYearsAtBirth,
                        lang = lang
                    ),
                    color = AstroTextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Text(
            text = ChartsPanelTranslations.level1Maha(lang),
            color = AstroPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            dashaData.mahadashas.forEach { maha ->
                val isSelected = maha.lord == activeMaha.lord
                FlowRow(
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "${LocaleUtils.translatePlanet(maha.lord, lang)} ${appT("charts.mahadasha")}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(${LocaleUtils.formatDecimal(maha.durationYears.toDouble(), 0, lang)} ${appT("common.yrs")})",
                            color = AstroTextMuted,
                            fontSize = 14.sp
                        )
                        if (maha.isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EmeraldGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(ChartsPanelTranslations.currentLabel(lang), color = EmeraldGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                    Text(
                        text = "${LocaleUtils.formatDate(maha.startDate, lang)} → ${LocaleUtils.formatDate(maha.endDate, lang)}",
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        fontFamily = FontMono,
                        maxLines = 1
                    )
                }
            }
        }

        HorizontalDivider(color = PanelBorder)

        Text(
            text = ChartsPanelTranslations.level2Antar(activeMaha.lord, lang),
            color = OrangeAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            activeMaha.antardashas.forEach { antar ->
                val isSelected = antar.lord == activeAntar.lord
                FlowRow(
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "${LocaleUtils.translatePlanet(activeMaha.lord, lang)} / ${LocaleUtils.translatePlanet(antar.lord, lang)}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (antar.isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(OrangeAccent.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(appT("common.active"), color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                    Text(
                        text = "${LocaleUtils.formatDate(antar.startDate, lang)} → ${LocaleUtils.formatDate(antar.endDate, lang)}",
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        fontFamily = FontMono
                    )
                }
            }
        }

        HorizontalDivider(color = PanelBorder)

        Text(
            text = ChartsPanelTranslations.level3Praty(activeMaha.lord, activeAntar.lord, lang),
            color = EmeraldGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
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
                        text = "${LocaleUtils.translatePlanet(activeMaha.lord, lang)} • ${LocaleUtils.translatePlanet(activeAntar.lord, lang)} • ${LocaleUtils.translatePlanet(praty.lord, lang)}",
                        color = if (praty.isCurrent) EmeraldGreen else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${LocaleUtils.formatDate(praty.startDate, lang)} → ${LocaleUtils.formatDate(praty.endDate, lang)}",
                        color = AstroTextMuted,
                        fontSize = 14.sp,
                        fontFamily = FontMono
                    )
                }
            }
        }
    }
}

@Composable
fun YogasAndDoshasPanel(chart: NatalChart) {
    val lang = LocalAppLanguage.current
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
        BeginnerGuideBanner(
            title = "What Are Yogas & Doshas?",
            whatItIs = "Yogas are special combinations of planets that traditionally highlight strengths or recurring life patterns. Doshas are traditional caution areas or imbalances — they are NOT curses or permanent bad luck.",
            whyItMatters = "Seeing a balanced summary helps you understand traditional strengths alongside areas that may benefit from extra patience and mindful effort."
        )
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
                text = ChartsUiTranslations.panelYogasHeader(yogas.size, lang),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )

            if (yogas.isEmpty()) {
                Text(
                    text = ChartsPanelTranslations.noYogasText(lang),
                    color = AstroTextSecondary,
                    fontSize = 16.sp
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
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val locPlanets = yoga.planetsInvolved.joinToString(" + ") { LocaleUtils.translatePlanet(it, lang) }
                                val locHouses = yoga.housesInvolved.joinToString(", ") { LocaleUtils.formatInt(it, lang) }
                                Text(
                                    text = "${yoga.sanskritName} • $locPlanets (${appT("charts.house")}: $locHouses)",
                                    color = AstroPrimary,
                                    fontSize = 14.sp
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
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(text = yoga.description, color = AstroTextSecondary, fontSize = 16.sp)
                        Text(text = yoga.lifeImpact, color = Color(0xFFE6D3A7), fontSize = 14.sp)
                    }
                }
            }
        }

        DoshaSummaryCard(
            title = "Mangal Dosha (${LocaleUtils.translatePlanet("Mars", lang)})",
            badge = LocaleUtils.translateDoshaSeverity(mangal.severity, lang).uppercase(),
            isClear = !mangal.isManglik,
            summary = mangal.verdict,
            details = mangal.cancellations.ifEmpty { mangal.remedies.take(2) }
        )

        DoshaSummaryCard(
            title = "Kaal Sarp Dosha (${kaalSarp.typeName})",
            badge = LocaleUtils.translateDoshaSeverity(kaalSarp.severity, lang).uppercase(),
            isClear = !kaalSarp.isPresent,
            summary = kaalSarp.description,
            details = kaalSarp.remedies.take(2)
        )

        DoshaSummaryCard(
            title = "Shani Sade Sati (${LocaleUtils.translateSign(sadeSati.natalMoonSign, lang)})",
            badge = if (sadeSati.isActive) LocaleUtils.translateDoshaSeverity(sadeSati.intensity, lang).uppercase() else appT("dosha.status.inactive").uppercase(),
            isClear = !sadeSati.isActive,
            summary = sadeSati.summary,
            details = sadeSati.phases.map { "${it.phase}: ${LocaleUtils.translateSign(it.sign, lang)} (${LocaleUtils.translateDoshaSeverity(it.status, lang)})" }
        )

        DoshaSummaryCard(
            title = "Pitra Dosha",
            badge = LocaleUtils.translateDoshaSeverity(pitra.severity, lang).uppercase(),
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
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text = badge, color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Text(text = summary, color = AstroTextSecondary, fontSize = 16.sp, lineHeight = 22.sp)
        details.forEach { d ->
            Text(text = "• $d", color = AstroTextMuted, fontSize = 14.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JaiminiAndKpPanel(chart: NatalChart) {
    val lang = LocalAppLanguage.current
    val karakas = remember(chart) { AstrologyCalculator.calculateCharaKarakas(chart) }
    val ishta = remember(chart) { AstrologyCalculator.calculateIshtaDevata(chart) }
    val kpSubLords = remember(chart) { AstrologyCalculator.calculateKpNatalSubLords(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jaimini_and_kp_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BeginnerGuideBanner(
            title = "Jaimini & KP Systems Explained Simply",
            whatItIs = "Jaimini highlights your Atmakaraka (the planet with the highest degree, linked with personal purpose), Chara Karakas (life-role planets), and Ishta Devata (traditional guiding focus). KP (Krishnamurti Paddhati) refines timing with three planet layers: RL = Sign Lord (Rashi Lord), NL = Star Lord (Nakshatra Lord), SL = Sub Lord, and KP Horary (#1–249) for question-based checks.",
            whyItMatters = "These are traditional alternative lenses to cross-check themes in your chart."
        )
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
                text = ChartsUiTranslations.panelJaiminiHeader(lang),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ishta.primaryDeity,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontDisplay
            )
            Text(
                text = "${appT("charts.atmakaraka")}: ${LocaleUtils.translatePlanet(ishta.atmakaraka, lang)} • ${LocaleUtils.translateSign(ishta.karakamsaSign, lang)} • XII: ${LocaleUtils.translateSign(ishta.twelfthFromKarakamsaSign, lang)} (${LocaleUtils.translatePlanet(ishta.guidingPlanet, lang)})",
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ishta.mantra,
                color = Color(0xFFE6D3A7),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ishta.spiritualPath,
                color = AstroTextSecondary,
                fontSize = 16.sp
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
                text = ChartsPanelTranslations.charaKarakasHeader(lang),
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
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
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = k.signification,
                            color = AstroTextMuted,
                            fontSize = 14.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${LocaleUtils.translatePlanet(k.planet, lang)} • ${LocaleUtils.translateSign(k.sign, lang)}",
                            color = EmeraldGreen,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${k.formattedDegree} • ${appT("charts.house")} ${LocaleUtils.formatInt(k.house, lang)}",
                            color = OrangeAccent,
                            fontSize = 14.sp,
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
                text = ChartsPanelTranslations.kpSubLordsHeader(lang),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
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
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = LocaleUtils.translatePlanet(item.body, lang), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 8.dp))
                        Text(text = "${item.degreeFormatted} • ${LocaleUtils.translateNakshatra(item.nakshatra, lang)}", color = AstroTextMuted, fontSize = 14.sp)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KpPill("RL: ${LocaleUtils.translatePlanet(item.signLord, lang)}", AstroTextSecondary)
                        KpPill("NL: ${LocaleUtils.translatePlanet(item.starLord, lang)}", AstroPrimary)
                        KpPill("SL: ${LocaleUtils.translatePlanet(item.subLord, lang)}", OrangeAccent)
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
                text = ChartsPanelTranslations.kpHoraryHeader(lang),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            text = "#${LocaleUtils.formatInt(preset, lang)}",
                            color = if (active) Color.White else AstroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                    Text("− ${appT("common.back")}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(
                    text = "#${LocaleUtils.formatInt(horaryResult.horaryNumber, lang)}/249 • ${horaryResult.startingDegree}° (${LocaleUtils.translateSign(horaryResult.sign, lang)})",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontMono,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f)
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
                    Text("${appT("common.next")} +", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
                        text = LocaleUtils.translateNakshatra(horaryResult.nakshatra, lang),
                        color = EmeraldGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${appT("charts.sign")}: ${LocaleUtils.translateSign(horaryResult.sign, lang)} (${LocaleUtils.translatePlanet(horaryResult.signLord, lang)})",
                        color = AstroTextMuted,
                        fontSize = 14.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KpPill("Sign Lord (RL): ${LocaleUtils.translatePlanet(horaryResult.signLord, lang)}", AstroTextSecondary)
                    KpPill("Star Lord (NL): ${LocaleUtils.translatePlanet(horaryResult.starLord, lang)}", AstroPrimary)
                    KpPill("Sub Lord (SL): ${LocaleUtils.translatePlanet(horaryResult.subLord, lang)}", OrangeAccent)
                }
            }

            Text(
                text = horaryResult.guidance,
                color = AstroTextSecondary,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )

            HorizontalDivider(color = PanelBorder)

            Text(
                text = "✦ KP Current Ruling Planets (RP • ${rulingPlanets.calculatedAt} UTC)",
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Planets traditionally associated with the current moment (Star Lord = NL, Sub Lord = SL).",
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KpPill("${appT("common.day")}: ${LocaleUtils.translatePlanet(rulingPlanets.dayLord, lang)}", EmeraldGreen)
                KpPill("${LocaleUtils.translatePlanet("Moon", lang)} Star/Sub: ${LocaleUtils.translatePlanet(rulingPlanets.moonStarLord, lang)}/${LocaleUtils.translatePlanet(rulingPlanets.moonSubLord, lang)}", AstroPrimary)
                KpPill("Ascendant Star/Sub: ${LocaleUtils.translatePlanet(rulingPlanets.ascendantStarLord, lang)}/${LocaleUtils.translatePlanet(rulingPlanets.ascendantSubLord, lang)}", OrangeAccent)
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
        Text(text = label, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun AshtakavargaPanel(chart: NatalChart) {
    val lang = LocalAppLanguage.current
    val ashtakavarga = remember(chart) { AstrologyCalculator.calculateAshtakavarga(chart) }
    val (savSummary, savTotal) = remember(ashtakavarga, lang) {
        ChartsPanelTranslations.strongestWeakestBindus(
            ashtakavarga.strongestSign,
            ashtakavarga.weakestSign,
            ashtakavarga.totalBindus,
            lang
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ashtakavarga_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BeginnerGuideBanner(
            title = "Understanding Ashtakavarga & Bindus",
            whatItIs = "Ashtakavarga is a traditional point-scoring table. Bindus are support points (from 0 to 8 per planet, combined into a sign total called SAV — Sarvashtakavarga). As a quick rule of thumb: 28+ points in a sign is traditionally strong, 30+ is very supportive, and under 25 means slower progress requiring steady effort.",
            whyItMatters = "BAV (Bhinnashtakavarga) breaks the points down planet by planet so you can see which signs feel naturally easier."
        )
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
                        text = ChartsUiTranslations.panelSavHeader(lang),
                        color = OrangeAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = savSummary,
                        color = AstroTextSecondary,
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = savTotal,
                        color = EmeraldGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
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
                        text = LocaleUtils.translateSign(sign, lang).take(3).uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.widthIn(min = 44.dp)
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
                        text = LocaleUtils.formatInt(bindus, lang),
                        color = barColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontMono,
                        modifier = Modifier.widthIn(min = 32.dp)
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
                text = ChartsPanelTranslations.bavHeader(lang),
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(appT("charts.planet").uppercase(), color = AstroTextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.widthIn(min = 84.dp))
                        ashtakavarga.signs.forEach { s ->
                            Text(LocaleUtils.translateSign(s, lang).take(2).uppercase(), color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.widthIn(min = 34.dp))
                        }
                    }
                    ashtakavarga.bavMatrix.forEach { (planetName, rowBindus) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(LocaleUtils.translatePlanet(planetName, lang), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.widthIn(min = 84.dp))
                            rowBindus.forEach { b ->
                                Text(
                                    text = LocaleUtils.formatInt(b, lang),
                                    color = if (b >= 5) EmeraldGreen else AstroTextSecondary,
                                    fontSize = 14.sp,
                                    fontFamily = FontMono,
                                    maxLines = 1,
                                    modifier = Modifier.widthIn(min = 34.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BhavaChalitAspectsTransitsPanel(
    chart: NatalChart,
    transits: List<TransitEvent>,
    onAskAI: (String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val bhavaHouses = remember(chart) { AstrologyCalculator.calculateBhavaChalit(chart) }
    val shadbalaRows = remember(chart) { AstrologyCalculator.calculateShadbala(chart) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bhava_aspects_transits_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BeginnerGuideBanner(
            title = "Strengths, Angles & Today's Sky Explained",
            whatItIs = "This tab groups 5 classic tools: Shadbala (planet strength score in Rupas; S = Position, D = Direction, K = Time strength), Sudarshana Chakra (3-view summary from Ascendant, Moon, and Sun), Bhava Chalit (exact house boundary check), Aspects (angles between planets), and Transits (where planets are today compared to your birth chart).",
            whyItMatters = "Together, they show which planets feel stronger in traditional calculations and how current sky movements compare with your birth chart."
        )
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
                text = ChartsUiTranslations.shadbalaHeader(lang),
                color = EmeraldGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Score shown in Rupas (strength units vs required minimum). S = Position, D = Direction, K = Time strength.",
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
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
                            text = "${LocaleUtils.translatePlanet(row.planet, lang)} (${row.totalRupas} / ${row.requiredRupas})",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${LocaleUtils.formatPercent(row.percentage, lang)} • S ${row.sthanaBala} | D ${row.digBala} | K ${row.kalaBala}",
                            color = barColor,
                            fontSize = 14.sp,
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
                text = ChartsUiTranslations.sudarshanaHeader(lang),
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${LocaleUtils.translatePlanet("Ascendant", lang)} (${LocaleUtils.translateSign(chart.ascendant.sign, lang)}) • ${LocaleUtils.translatePlanet("Moon", lang)} (${LocaleUtils.translateSign(moonSign, lang)}) • ${LocaleUtils.translatePlanet("Sun", lang)} (${LocaleUtils.translateSign(sunSign, lang)})",
                color = AstroTextSecondary,
                fontSize = 14.sp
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
                            .widthIn(min = 116.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF12141C))
                            .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${appT("charts.house").uppercase()} ${LocaleUtils.formatInt(houseNum, lang)}",
                            color = OrangeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${LocaleUtils.translatePlanet("Ascendant", lang)}: ${LocaleUtils.translateSign(lagnaSign, lang).take(3)}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${LocaleUtils.translatePlanet("Moon", lang)}: ${LocaleUtils.translateSign(chandraSign, lang).take(3)}",
                            color = AstroPrimary,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${LocaleUtils.translatePlanet("Sun", lang)}: ${LocaleUtils.translateSign(suryaSign, lang).take(3)}",
                            color = EmeraldGreen,
                            fontSize = 14.sp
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
                text = ChartsUiTranslations.panelBhavaHeader(lang),
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Checks each house's exact degree boundaries. If a planet sits near a border, it can shift houses here compared with the main chart.",
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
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
                            text = "${appT("charts.house")} ${LocaleUtils.formatInt(bh.house, lang)} • ${bh.signSymbol} ${LocaleUtils.translateSign(bh.sign, lang)}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${bh.startDegree}° → ${bh.endDegree}° (${bh.cuspMidDegree}°)",
                            color = AstroTextMuted,
                            fontSize = 14.sp,
                            fontFamily = FontMono
                        )
                    }
                    Text(
                        text = bh.bhavaPlanets.joinToString(", ") { LocaleUtils.translatePlanet(it, lang) }.ifEmpty { "—" },
                        color = if (bh.shiftedPlanets.isNotEmpty()) OrangeAccent else EmeraldGreen,
                        fontSize = 14.sp,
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
                text = ChartsUiTranslations.aspectsHeader(lang),
                color = AstroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Angles between two planets at birth. Smaller orb (degree gap) means the angle is closer and traditionally felt more strongly.",
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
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
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${LocaleUtils.translatePlanet(aspect.planet1, lang)} ${aspect.symbol} ${aspect.type} ${LocaleUtils.translatePlanet(aspect.planet2, lang)}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "${aspect.orb}° • ${if (aspect.isHarmonious) ChartsUiTranslations.wheelLegendHarmonious(lang) else ChartsUiTranslations.wheelLegendChallenging(lang)}",
                            color = badgeColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Text(text = aspect.description, color = AstroTextSecondary, fontSize = 14.sp)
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
                text = ChartsUiTranslations.transitsHeader(lang),
                color = EmeraldGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Current sky planets compared with your birth chart. Tap any transit to ask the AI astrologer about it.",
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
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
                        Text(text = tr.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = tr.peakDate, color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "${LocaleUtils.translatePlanet(tr.transitPlanet, lang)} (${LocaleUtils.translateSign(tr.transitSign, lang)}) • ${tr.aspectType} • ${tr.natalTarget}",
                        color = AstroPrimary,
                        fontSize = 14.sp
                    )
                    Text(text = tr.summary, color = AstroTextSecondary, fontSize = 14.sp)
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
    isAuthenticated: Boolean,
    ownerUid: String?,
    onOpenSignIn: () -> Unit,
    onOpenCreateAccount: () -> Unit,
    onPdfGenerated: ((File) -> Unit)? = null
) {
    if (!isOpen) return
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    var exportedFile by remember(ownerUid, profile.id) { mutableStateOf<File?>(null) }
    var statusMessage by remember(ownerUid, profile.id) { mutableStateOf<String?>(null) }
    var errorMessage by remember(ownerUid, profile.id) { mutableStateOf<String?>(null) }
    val shareText = appT("common.share")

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
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = ChartsPanelTranslations.pdfModalEyebrow(lang),
                        color = OrangeAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = ChartsPanelTranslations.pdfModalTitle(profile.name, lang),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onClose)
                        .testTag("close_birth_chart_modal_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = appT("common.close"), tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            if (!isAuthenticated) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OrangeAccent.copy(alpha = 0.12f))
                        .border(1.dp, OrangeAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(22.dp))
                        Text(
                            text = "Sign in to unlock your Birth Chart PDF.",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Birth Chart PDF generation is available free with any registered AstroRashi account.",
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))))
                            .clickable {
                                onClose()
                                onOpenSignIn()
                            }
                            .padding(vertical = 12.dp)
                            .testTag("modal_sign_in_pdf_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sign In", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1B2234))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable {
                                onClose()
                                onOpenCreateAccount()
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                            .testTag("modal_create_account_pdf_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Create Free Account", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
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
                        text = "${BirthChartPdfGenerator.DEFAULT_FILE_NAME} • A4 (4)",
                        color = AstroPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontMono
                    )
                    Text(
                        text = ChartsPanelTranslations.pdfModalOutline(lang),
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = RoseBadge,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                            fontSize = 14.sp,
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
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFF97316), Color(0xFFEA580C))
                                )
                            )
                            .clickable {
                                try {
                                    errorMessage = null
                                    val file = BirthChartPdfGenerator.generateFullBirthChartPdf(
                                        context = context,
                                        profile = profile,
                                        chart = chart,
                                        fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME,
                                        ownerUid = ownerUid,
                                        isAuthenticated = true
                                    )
                                    exportedFile = file
                                    statusMessage = "${file.name} (${(file.length() / 1024).coerceAtLeast(1)} KB)"
                                    onPdfGenerated?.invoke(file)
                                } catch (sec: SecurityException) {
                                    errorMessage = sec.message ?: "Authentication required."
                                }
                            }
                            .padding(vertical = 12.dp)
                            .testTag("confirm_generate_pdf_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = appT("charts.download_pdf_unlocked"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1B2234))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                try {
                                    errorMessage = null
                                    val file = exportedFile ?: BirthChartPdfGenerator.generateFullBirthChartPdf(
                                        context = context,
                                        profile = profile,
                                        chart = chart,
                                        fileName = BirthChartPdfGenerator.DEFAULT_FILE_NAME,
                                        ownerUid = ownerUid,
                                        isAuthenticated = true
                                    ).also {
                                        exportedFile = it
                                        onPdfGenerated?.invoke(it)
                                    }
                                    statusMessage = "$shareText: ${file.name}"
                                    BirthChartPdfGenerator.shareBirthChartPdf(
                                        context = context,
                                        pdfFile = file,
                                        profileName = profile.name,
                                        ownerUid = ownerUid,
                                        isAuthenticated = true
                                    )
                                } catch (sec: SecurityException) {
                                    errorMessage = sec.message ?: "Authentication required."
                                }
                            }
                            .padding(vertical = 12.dp)
                            .testTag("share_birth_chart_pdf_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = AstroPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = appT("charts.share_pdf"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
