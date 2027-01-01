package com.astronex.app.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.BeginnerChartExplainer
import com.astronex.app.i18n.BeginnerExplainerTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.model.NatalChart
import com.astronex.app.ui.theme.*

private val CardBg = Color(0xFF0C0D12)
private val InnerBg = Color(0xFF131620)
private val CardBorder = Color(0xFF23283A)
private val AccentOrange = Color(0xFFF97316)
private val AccentGreen = Color(0xFF10B981)
private val AccentRose = Color(0xFFFB7185)

/**
 * Beginner-friendly "YOUR BIRTH CHART EXPLAINED" section placed directly below
 * the generated birth chart. Available to guest users without sign-in.
 */
@Composable
fun BirthChartExplainedSection(
    chart: NatalChart,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val explanation = remember(chart, lang) {
        BeginnerChartExplainer.explain(chart, lang)
    }

    var expandHouses by remember { mutableStateOf(true) }
    var expandPlanets by remember { mutableStateOf(true) }
    var expandObservations by remember { mutableStateOf(true) }
    var expandTakeaways by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .border(1.5.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(18.dp)
            .testTag("birth_chart_explained_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = BeginnerExplainerTranslations.chartExplainedTitle(lang),
                color = Color.White,
                fontSize = 20.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif
            )
            Text(
                text = BeginnerExplainerTranslations.chartExplainedSubtitle(lang),
                color = AstroPrimary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = BeginnerExplainerTranslations.traditionalDisclaimer(lang),
                color = AstroTextSecondary,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (!explanation.isAvailable) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InnerBg)
                    .border(1.dp, AccentOrange.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = explanation.unavailableMessage ?: "Chart data is unavailable right now.",
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            return@Column
        }

        // A. Overall Birth Chart Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(InnerBg)
                .border(1.dp, AstroPrimary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .padding(14.dp)
                .testTag("chart_explained_summary"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = BeginnerExplainerTranslations.sectionSummaryTitle(lang),
                color = MysticGold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = explanation.overallSummary,
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(color = CardBorder)
            explanation.corePatternBullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    color = Color(0xFFE2E8F0),
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // B. Understanding Your Houses (Only occupied/relevant houses)
        CollapsibleExplainedCard(
            title = BeginnerExplainerTranslations.sectionHousesTitle(lang),
            accent = AccentOrange,
            expanded = expandHouses,
            onToggle = { expandHouses = !expandHouses },
            testTag = "chart_explained_houses_toggle"
        ) {
            explanation.houseInsights.forEach { h ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "House ${h.houseNumber}: ${h.title}",
                        color = AccentOrange,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.technicalResultLabel(lang)} Sign ${h.sign}" +
                            if (h.occupants.isNotEmpty()) " • Planets: ${h.occupants.joinToString(", ")}" else " • Ascendant House",
                        color = AstroPrimary,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.simpleMeaningLabel(lang)} ${h.everydayMeaning}",
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.whyItMattersLabel(lang)} ${h.chartSpecificNote}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // C. Planetary Placement Interpretation
        CollapsibleExplainedCard(
            title = BeginnerExplainerTranslations.sectionPlanetsTitle(lang),
            accent = AstroPrimary,
            expanded = expandPlanets,
            onToggle = { expandPlanets = !expandPlanets },
            testTag = "chart_explained_planets_toggle"
        ) {
            explanation.planetInsights.forEach { p ->
                val accent = if (p.isSupportive) AccentGreen else AccentRose
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${p.symbol} ${p.technicalSummary}",
                        color = Color.White,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (p.badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.16f))
                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = p.badge,
                                color = accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "${BeginnerExplainerTranslations.technicalResultLabel(lang)} ${p.traditionalMeaning}",
                        color = MysticGold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.simpleMeaningLabel(lang)} ${p.simpleExplanation}",
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.whyItMattersLabel(lang)} ${p.whyItMatters}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // D. Important Chart Observations
        CollapsibleExplainedCard(
            title = BeginnerExplainerTranslations.sectionObservationsTitle(lang),
            accent = MysticGold,
            expanded = expandObservations,
            onToggle = { expandObservations = !expandObservations },
            testTag = "chart_explained_observations_toggle"
        ) {
            explanation.observations.forEach { obs ->
                val obsColor = when (obs.accentType) {
                    "positive" -> AccentGreen
                    "caution" -> AccentRose
                    else -> AstroPrimary
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, obsColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = obs.title,
                        color = obsColor,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.technicalResultLabel(lang)} ${obs.technicalValue}",
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BeginnerExplainerTranslations.simpleMeaningLabel(lang)} ${obs.simpleMeaning}",
                        color = Color(0xFFE2E8F0),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (explanation.strengths.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentGreen.copy(alpha = 0.1f))
                        .border(1.dp, AccentGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Key Strengths",
                        color = AccentGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    explanation.strengths.forEach { s ->
                        Text("✓ $s", color = Color.White, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (explanation.attentionAreas.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentOrange.copy(alpha = 0.1f))
                        .border(1.dp, AccentOrange.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Areas Needing Patience & Care",
                        color = AccentOrange,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    explanation.attentionAreas.forEach { a ->
                        Text("• $a", color = Color.White, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // E. Simple Key Takeaways
        CollapsibleExplainedCard(
            title = BeginnerExplainerTranslations.sectionTakeawaysTitle(lang),
            accent = AccentGreen,
            expanded = expandTakeaways,
            onToggle = { expandTakeaways = !expandTakeaways },
            testTag = "chart_explained_takeaways_toggle"
        ) {
            explanation.takeaways.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardBg)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.category,
                        color = AccentGreen,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.summary,
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CollapsibleExplainedCard(
    title: String,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(InnerBg)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag(testTag),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = accent,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse section" else "Expand section",
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}
