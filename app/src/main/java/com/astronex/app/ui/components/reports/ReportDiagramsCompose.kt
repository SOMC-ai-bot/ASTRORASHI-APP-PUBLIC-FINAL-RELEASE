package com.astronex.app.ui.components.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.model.*
import com.astronex.app.ui.components.charts.EastIndianChart
import com.astronex.app.ui.components.charts.NorthIndianChart
import com.astronex.app.ui.components.charts.SouthIndianChart
import com.astronex.app.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun ReportDiagramCard(
    spec: ReportDiagramSpec,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0B0F))
            .border(1.dp, MysticGold.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = spec.title,
                color = MysticGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = spec.caption,
                color = AstroTextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }

        when (spec.type) {
            ReportDiagramType.NORTH_INDIAN_D1,
            ReportDiagramType.NAVAMSA_D9 -> {
                NorthIndianChart(chart = spec.chart, size = 250.dp)
            }
            ReportDiagramType.SOUTH_INDIAN_D1 -> {
                SouthIndianChart(chart = spec.chart, size = 260.dp)
            }
            ReportDiagramType.EAST_INDIAN_D1 -> {
                EastIndianChart(chart = spec.chart, size = 260.dp)
            }
            ReportDiagramType.SHADBALA_BAR -> {
                ShadbalaBarDiagram(rows = spec.shadbala)
            }
            ReportDiagramType.ASHTAKAVARGA_BAR -> {
                spec.ashtakavarga?.let { AshtakavargaBarDiagram(av = it) }
            }
            ReportDiagramType.DASHA_TIMELINE_BAR -> {
                spec.dasha?.let { DashaTimelineBarDiagram(dasha = it) }
            }
            ReportDiagramType.TRANSIT_MATRIX -> {
                TransitMatrixDiagram(transits = spec.transits)
            }
            ReportDiagramType.ASHTAKOOT_COMPARISON -> {
                spec.matchResult?.let { AshtakootComparisonDiagram(match = it) }
            }
            ReportDiagramType.LO_SHU_GRID -> {
                spec.numerology?.let { LoShuGridDiagram(num = it) }
            }
        }
    }
}

@Composable
private fun ShadbalaBarDiagram(rows: List<ShadbalaRow>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            val pct = row.percentage.coerceIn(0, 140)
            val fillFraction = (pct / 120f).coerceIn(0.08f, 1f)
            val barColor = when {
                pct >= 90 -> AstroSuccess
                pct >= 75 -> AstroPrimary
                else -> MysticGold
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.planet,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${row.totalRupas} / ${row.requiredRupas} Rupas (${row.percentage}%)",
                        color = barColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fillFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun AshtakavargaBarDiagram(av: AshtakavargaResult) {
    val maxVal = (av.savTotals.maxOrNull() ?: 40).coerceAtLeast(36)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(top = 8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val thresholdY = size.height * (1f - (28f / maxVal))
                drawLine(
                    color = Color(0xFFF59E0B).copy(alpha = 0.55f),
                    start = Offset(0f, thresholdY),
                    end = Offset(size.width, thresholdY),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            }
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                av.signs.forEachIndexed { idx, sign ->
                    val score = av.savTotals.getOrElse(idx) { 28 }
                    val frac = (score.toFloat() / maxVal.toFloat()).coerceIn(0.1f, 1f)
                    val barColor = when (sign) {
                        av.strongestSign -> AstroSuccess
                        av.weakestSign -> Color(0xFFF97316)
                        else -> if (score >= 28) AstroPrimary else MysticGold.copy(alpha = 0.75f)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = score.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .fillMaxHeight(frac * 0.72f)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = sign.take(2),
                            color = AstroTextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        Text(
            text = "Dashed line = 28-bindu neutral threshold • Peak: ${av.strongestSign} • Caution: ${av.weakestSign} (Total ${av.totalBindus})",
            color = AstroTextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun DashaTimelineBarDiagram(dasha: VimshottariDashaData) {
    val palette = mapOf(
        "Ketu" to Color(0xFF94A3B8),
        "Venus" to Color(0xFFF472B6),
        "Sun" to Color(0xFFF59E0B),
        "Moon" to Color(0xFF38BDF8),
        "Mars" to Color(0xFFEF4444),
        "Rahu" to Color(0xFF8B5CF6),
        "Jupiter" to Color(0xFFEAB308),
        "Saturn" to Color(0xFF6366F1),
        "Mercury" to Color(0xFF10B981)
    )
    val totalYears = dasha.mahadashas.sumOf { it.durationYears }.coerceAtLeast(1.0)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
        ) {
            dasha.mahadashas.forEach { m ->
                val weight = (m.durationYears / totalYears).toFloat().coerceAtLeast(0.03f)
                val baseColor = palette[m.lord] ?: AstroPrimary
                Box(
                    modifier = Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .background(if (m.isCurrent) baseColor else baseColor.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (weight >= 0.08f) {
                        Text(
                            text = m.lord.take(2),
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            dasha.mahadashas.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { m ->
                        val c = palette[m.lord] ?: AstroPrimary
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (m.isCurrent) c.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f))
                                .border(
                                    1.dp,
                                    if (m.isCurrent) c else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(c)
                            )
                            Text(
                                text = "${m.lord.take(3)} ${m.durationYears.roundToInt()}y${if (m.isCurrent) "*" else ""}",
                                color = if (m.isCurrent) Color.White else AstroTextSecondary,
                                fontSize = 9.5.sp,
                                fontWeight = if (m.isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TransitMatrixDiagram(transits: List<TransitEvent>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (transits.isEmpty()) {
            Text(
                text = "Slow outer transits maintain balanced neutral angles today.",
                color = AstroTextSecondary,
                fontSize = 11.sp
            )
            return@Column
        }
        transits.take(6).forEach { tr ->
            val pillColor = when {
                tr.intensity.contains("High", true) || tr.intensity.contains("Peak", true) -> MysticGold
                tr.category.contains("Support", true) || tr.category.contains("Expansion", true) -> AstroSuccess
                else -> AstroPrimary
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tr.transitPlanet} in ${tr.transitSign}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr.intensity,
                        color = pillColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${tr.aspectType} • ${tr.summary}",
                    color = AstroTextSecondary,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun AshtakootComparisonDiagram(match: KundliMatchResult) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(AstroPrimary.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${match.personA.name} (${match.personA.moonSign}) vs ${match.personB.name}",
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${match.totalScore}/${match.maxScore} (${match.percentage}%)",
                color = MysticGold,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        match.kootas.forEach { k ->
            val frac = if (k.maxScore > 0) (k.score / k.maxScore.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
            val barColor = if (k.isFavourable) AstroSuccess else Color(0xFFF97316)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${k.koota} (${k.area})",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${k.score}/${k.maxScore}",
                        color = barColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    if (frac > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoShuGridDiagram(num: com.astronex.app.data.NumerologyResult) {
    val rows = listOf(
        listOf(4, 9, 2),
        listOf(3, 5, 7),
        listOf(8, 1, 6)
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { rowDigits ->
            Row(
                modifier = Modifier.widthIn(max = 240.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowDigits.forEach { digit ->
                    val count = num.loShuCounts[digit] ?: 0
                    val isPresent = count > 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.15f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPresent) AstroPrimary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.03f))
                            .border(
                                1.dp,
                                if (isPresent) MysticGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isPresent) digit.toString().repeat(count) else "—",
                            color = if (isPresent) MysticGold else AstroTextMuted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Pos $digit ($count)",
                            color = AstroTextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Text(
            text = "Active Planes: ${num.activePlanes.joinToString(" • ").ifBlank { "Individual digits" }}",
            color = AstroTextSecondary,
            fontSize = 10.5.sp,
            textAlign = TextAlign.Center
        )
    }
}
