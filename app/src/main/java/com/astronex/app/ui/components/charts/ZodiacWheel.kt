package com.astronex.app.ui.components.charts

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.AppI18n
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val ZODIAC_GLYPHS = listOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓")
private val ZODIAC_COLORS = listOf(
    "#F43F5E", "#10B981", "#F59E0B", "#38BDF8",
    "#F43F5E", "#10B981", "#F59E0B", "#38BDF8",
    "#F43F5E", "#10B981", "#F59E0B", "#38BDF8"
)

@Composable
fun ZodiacWheel(
    chart: NatalChart,
    size: Dp = 320.dp,
    selectedPlanet: String? = null,
    selectedPlanets: List<String> = emptyList(),
    onSelectPlanet: ((PlanetPosition) -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    val ascSignIndex = AstrologyCalculator.ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
    val ascDegree = ascSignIndex * 30.0 + chart.ascendant.degree
    val rotationOffset = 180.0 - ascDegree

    fun degToPoint(deg: Double, radiusPx: Float, centerPx: Float): Offset {
        val rad = ((deg + rotationOffset) * PI) / 180.0
        return Offset(
            x = (centerPx + radiusPx * cos(rad)).toFloat(),
            y = (centerPx - radiusPx * sin(rad)).toFloat()
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag("zodiac_wheel_chart")
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .pointerInput(chart, rotationOffset) {
                    detectTapGestures { tapOffset ->
                        val minDim = minOf(this.size.width, this.size.height).toFloat()
                        val centerPx = minDim / 2f
                        val rPlanets = minDim * 0.29f
                        val hitRadius = minDim * 0.06f
                        val tapped = chart.planets.minByOrNull { p ->
                            val pt = degToPoint(p.fullDegree, rPlanets, centerPx)
                            hypot(tapOffset.x - pt.x, tapOffset.y - pt.y)
                        }
                        if (tapped != null) {
                            val pt = degToPoint(tapped.fullDegree, rPlanets, centerPx)
                            if (hypot(tapOffset.x - pt.x, tapOffset.y - pt.y) <= hitRadius * 1.5f) {
                                onSelectPlanet?.invoke(tapped)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dim = this.size.minDimension
                val centerPx = dim / 2f
                val rOuter = dim * 0.45f
                val rZodiacInner = dim * 0.35f
                val rPlanets = dim * 0.29f
                val rHousesInner = dim * 0.22f
                val rCenter = dim * 0.14f

                val warmGold = Color(0xFFD8C58A)
                val primaryCyan = AstroPrimary
                val roseAccent = Color(0xFFC24E78)

                drawCircle(
                    color = Color(0xFF131316).copy(alpha = 0.85f),
                    radius = rOuter + 6f,
                    center = Offset(centerPx, centerPx)
                )
                drawCircle(
                    color = warmGold.copy(alpha = 0.3f),
                    radius = rOuter + 6f,
                    center = Offset(centerPx, centerPx),
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = warmGold.copy(alpha = 0.45f),
                    radius = rOuter,
                    center = Offset(centerPx, centerPx),
                    style = Stroke(width = 1.8f)
                )
                drawCircle(
                    color = warmGold.copy(alpha = 0.35f),
                    radius = rZodiacInner,
                    center = Offset(centerPx, centerPx),
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = warmGold.copy(alpha = 0.22f),
                    radius = rHousesInner,
                    center = Offset(centerPx, centerPx),
                    style = Stroke(
                        width = 1.2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                )
                drawCircle(
                    color = Color(0xFF121216).copy(alpha = 0.94f),
                    radius = rCenter,
                    center = Offset(centerPx, centerPx)
                )
                drawCircle(
                    color = warmGold.copy(alpha = 0.4f),
                    radius = rCenter,
                    center = Offset(centerPx, centerPx),
                    style = Stroke(width = 1.5f)
                )

                drawIntoCanvas { canvas ->
                    val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = dim * 0.042f
                    }
                    val housePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.argb(130, 216, 197, 138)
                        textSize = dim * 0.026f
                    }

                    for (i in 0 until 12) {
                        val startDeg = i * 30.0
                        val midDeg = startDeg + 15.0
                        val p1 = degToPoint(startDeg, rZodiacInner, centerPx)
                        val p2 = degToPoint(startDeg, rOuter, centerPx)
                        val glyphPos = degToPoint(midDeg, (rOuter + rZodiacInner) / 2f, centerPx)

                        drawLine(
                            color = warmGold.copy(alpha = 0.3f),
                            start = p1,
                            end = p2,
                            strokeWidth = 1.2f
                        )

                        glyphPaint.color = android.graphics.Color.parseColor(ZODIAC_COLORS[i])
                        canvas.nativeCanvas.drawText(
                            ZODIAC_GLYPHS[i],
                            glyphPos.x,
                            glyphPos.y + glyphPaint.textSize * 0.35f,
                            glyphPaint
                        )
                    }

                    chart.houses.forEachIndexed { i, h ->
                        val houseDeg = ascDegree + i * 30.0
                        val p1 = degToPoint(houseDeg, rCenter, centerPx)
                        val p2 = degToPoint(houseDeg, rZodiacInner, centerPx)
                        val labelPos = degToPoint(houseDeg + 15.0, (rCenter + rHousesInner) / 2f, centerPx)
                        val isAxis = i == 0 || i == 9

                        drawLine(
                            color = if (isAxis) roseAccent else warmGold.copy(alpha = 0.22f),
                            start = p1,
                            end = p2,
                            strokeWidth = if (isAxis) 2.5f else 1.1f
                        )
                        canvas.nativeCanvas.drawText(
                            LocaleUtils.formatInt(h.house, lang),
                            labelPos.x,
                            labelPos.y + housePaint.textSize * 0.35f,
                            housePaint
                        )
                    }
                }

                chart.aspects.take(14).forEach { aspect ->
                    val p1 = chart.planets.find { it.name == aspect.planet1 }
                    val p2 = chart.planets.find { it.name == aspect.planet2 }
                    if (p1 != null && p2 != null) {
                        val pos1 = degToPoint(p1.fullDegree, rHousesInner, centerPx)
                        val pos2 = degToPoint(p2.fullDegree, rHousesInner, centerPx)
                        drawLine(
                            color = if (aspect.isHarmonious) primaryCyan.copy(alpha = 0.45f)
                            else roseAccent.copy(alpha = 0.55f),
                            start = pos1,
                            end = pos2,
                            strokeWidth = 1.4f,
                            pathEffect = if (aspect.isHarmonious) null
                            else PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                        )
                    }
                }

                drawIntoCanvas { canvas ->
                    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = dim * 0.040f
                    }

                    chart.planets.forEach { planet ->
                        val pos = degToPoint(planet.fullDegree, rPlanets, centerPx)
                        val isSelected = selectedPlanet == planet.name || selectedPlanets.contains(planet.name)
                        val nodeRadius = if (isSelected) dim * 0.036f else dim * 0.03f

                        if (isSelected) {
                            drawCircle(
                                color = roseAccent.copy(alpha = 0.35f),
                                radius = nodeRadius + 5f,
                                center = pos
                            )
                        }

                        drawCircle(
                            color = if (isSelected) roseAccent else Color(0xFF141418).copy(alpha = 0.95f),
                            radius = nodeRadius,
                            center = pos
                        )
                        drawCircle(
                            color = if (isSelected) Color.White else primaryCyan,
                            radius = nodeRadius,
                            center = pos,
                            style = Stroke(width = 1.8f)
                        )

                        symbolPaint.color = if (isSelected) {
                            android.graphics.Color.WHITE
                        } else {
                            android.graphics.Color.parseColor("#E6D3A7")
                        }
                        canvas.nativeCanvas.drawText(
                            planet.symbol,
                            pos.x,
                            pos.y + symbolPaint.textSize * 0.36f,
                            symbolPaint
                        )
                    }

                    val sysPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#11A8EB")
                        textSize = dim * 0.030f
                    }
                    val zodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#CBD5E1")
                        textSize = dim * 0.026f
                    }
                    val sysLabel = if (lang == LanguageCode.EN) {
                        chart.system.uppercase()
                    } else if (chart.system.equals("tropical", ignoreCase = true)) {
                        AppI18n.t(lang, "charts.western_tropical").substringBefore(" ")
                    } else {
                        AppI18n.t(lang, "charts.vedic_sidereal").substringBefore(" ")
                    }
                    canvas.nativeCanvas.drawText(
                        sysLabel,
                        centerPx,
                        centerPx - 3f,
                        sysPaint
                    )
                    canvas.nativeCanvas.drawText(
                        if (lang == LanguageCode.EN) "ZODIAC" else AppI18n.t(lang, "charts.sign"),
                        centerPx,
                        centerPx + dim * 0.028f,
                        zodPaint
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(12.dp, 3.dp).background(AstroPrimary))
                Text(
                    ChartsUiTranslations.wheelLegendHarmonious(lang),
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(12.dp, 3.dp).background(Color(0xFFC24E78)))
                Text(
                    ChartsUiTranslations.wheelLegendChallenging(lang),
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFC24E78)))
                Text(
                    ChartsUiTranslations.wheelLegendAxis(lang),
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                )
            }
        }
    }
}
