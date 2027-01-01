package com.astronex.app.ui.components.charts

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.i18n.AppI18n
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroTextMuted
import com.astronex.app.ui.theme.FontInter
import kotlin.math.abs
import kotlin.math.hypot

private data class EastSignCoord(
    val sign: String,
    val labelX: Float,
    val labelY: Float,
    val planetX: Float,
    val planetY: Float
)

private val EAST_SIGNS = listOf(
    EastSignCoord("Aries", 200f, 35f, 200f, 75f),
    EastSignCoord("Taurus", 95f, 30f, 95f, 62f),
    EastSignCoord("Gemini", 35f, 95f, 65f, 120f),
    EastSignCoord("Cancer", 45f, 200f, 95f, 200f),
    EastSignCoord("Leo", 35f, 305f, 65f, 280f),
    EastSignCoord("Virgo", 95f, 370f, 95f, 338f),
    EastSignCoord("Libra", 200f, 365f, 200f, 325f),
    EastSignCoord("Scorpio", 305f, 370f, 305f, 338f),
    EastSignCoord("Sagittarius", 365f, 305f, 335f, 280f),
    EastSignCoord("Capricorn", 355f, 200f, 305f, 200f),
    EastSignCoord("Aquarius", 365f, 95f, 335f, 120f),
    EastSignCoord("Pisces", 305f, 30f, 305f, 62f)
)

@Composable
fun EastIndianChart(
    chart: NatalChart,
    size: Dp = 320.dp,
    selectedPlanets: List<String> = emptyList(),
    onSelectPlacement: ((PlanetPosition) -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    val eastSigns = remember { EAST_SIGNS }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag("east_indian_chart")
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xD917171A))
                .border(1.5.dp, Color(0xFFD8C58A).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .pointerInput(eastSigns, chart) {
                    detectTapGestures { offset ->
                        val scale = this.size.width / 400f
                        val tapped = eastSigns.minByOrNull { cell ->
                            hypot(offset.x - cell.planetX * scale, offset.y - cell.planetY * scale)
                        }
                        if (tapped != null) {
                            val occupants = chart.planets.filter { it.sign == tapped.sign }
                            if (occupants.isNotEmpty()) {
                                val startY = tapped.planetY - ((occupants.size - 1) * 12f) / 2f
                                val tappedPlanet = occupants.minByOrNull { p ->
                                    val idx = occupants.indexOf(p)
                                    val py = (startY + idx * 12f) * scale
                                    abs(offset.y - py)
                                } ?: occupants.first()
                                onSelectPlacement?.invoke(tappedPlanet)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scale = this.size.minDimension / 400f
                fun s(v: Float) = v * scale
                val warmGold = Color(0xFFD8C58A)
                val primaryCyan = AstroPrimary

                drawRect(
                    color = primaryCyan.copy(alpha = 0.85f),
                    topLeft = Offset(s(10f), s(10f)),
                    size = Size(s(380f), s(380f)),
                    style = Stroke(width = s(2f))
                )

                val gridStroke = s(1.3f)
                val gridColor = warmGold.copy(alpha = 0.45f)
                drawLine(gridColor, Offset(s(135f), s(10f)), Offset(s(135f), s(390f)), gridStroke)
                drawLine(gridColor, Offset(s(265f), s(10f)), Offset(s(265f), s(390f)), gridStroke)
                drawLine(gridColor, Offset(s(10f), s(135f)), Offset(s(390f), s(135f)), gridStroke)
                drawLine(gridColor, Offset(s(10f), s(265f)), Offset(s(390f), s(265f)), gridStroke)

                val diagStroke = s(1.4f)
                val diagColor = warmGold.copy(alpha = 0.6f)
                drawLine(diagColor, Offset(s(10f), s(10f)), Offset(s(135f), s(135f)), diagStroke)
                drawLine(diagColor, Offset(s(390f), s(10f)), Offset(s(265f), s(135f)), diagStroke)
                drawLine(diagColor, Offset(s(10f), s(390f)), Offset(s(135f), s(265f)), diagStroke)
                drawLine(diagColor, Offset(s(390f), s(390f)), Offset(s(265f), s(265f)), diagStroke)

                val diamond = Path().apply {
                    moveTo(s(200f), s(10f))
                    lineTo(s(390f), s(200f))
                    lineTo(s(200f), s(390f))
                    lineTo(s(10f), s(200f))
                    close()
                }
                drawPath(
                    path = diamond,
                    color = primaryCyan.copy(alpha = 0.5f),
                    style = Stroke(width = s(1.2f))
                )

                drawRect(
                    color = Color(0xEB0E0E12),
                    topLeft = Offset(s(135f), s(135f)),
                    size = Size(s(130f), s(130f))
                )
                drawRect(
                    color = warmGold.copy(alpha = 0.55f),
                    topLeft = Offset(s(135f), s(135f)),
                    size = Size(s(130f), s(130f)),
                    style = Stroke(width = s(1.5f))
                )

                drawIntoCanvas { canvas ->
                    val centerTopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#11A8EB")
                        textSize = s(12.5f)
                    }
                    val centerMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.WHITE
                        textSize = s(13.5f)
                    }
                    val centerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#CBD5E1")
                        textSize = s(11f)
                    }

                    val centerTopText = if (lang == LanguageCode.EN) "EAST INDIAN" else AppI18n.t(lang, "charts.east")
                    val centerMainText = if (lang == LanguageCode.EN) "KUNDLI" else AppI18n.t(lang, "nav.kundli_short")
                    val lagnaLabel = LocaleUtils.translatePlanet("Ascendant", lang)
                    val ascSignLoc = LocaleUtils.translateSign(chart.ascendant.sign, lang)
                    canvas.nativeCanvas.drawText(centerTopText, s(200f), s(186f), centerTopPaint)
                    canvas.nativeCanvas.drawText(centerMainText, s(200f), s(205f), centerMainPaint)
                    canvas.nativeCanvas.drawText("$lagnaLabel: $ascSignLoc", s(200f), s(224f), centerSubPaint)

                    val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = s(11.5f)
                    }
                    val lagnaBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#FB7185")
                        textSize = s(10f)
                    }
                    val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = s(11f)
                    }

                    eastSigns.forEach { cell ->
                        val isAsc = chart.ascendant.sign == cell.sign
                        val occupants = chart.planets.filter { it.sign == cell.sign }
                        val startY = cell.planetY - ((occupants.size - 1) * 12f) / 2f

                        signPaint.color = if (isAsc) {
                            android.graphics.Color.parseColor("#FB7185")
                        } else {
                            android.graphics.Color.parseColor("#11A8EB")
                        }

                        val signShort = if (lang == LanguageCode.EN) {
                            cell.sign.take(3).uppercase()
                        } else {
                            LocaleUtils.translateSign(cell.sign, lang).substringBefore(" ").take(4)
                        }
                        canvas.nativeCanvas.drawText(
                            signShort,
                            s(cell.labelX),
                            s(cell.labelY + 3f),
                            signPaint
                        )

                        if (isAsc) {
                            canvas.nativeCanvas.drawText(
                                "✦ $lagnaLabel",
                                s(cell.labelX),
                                s(cell.labelY + 14f),
                                lagnaBadgePaint
                            )
                        }

                        occupants.forEachIndexed { idx, p ->
                            val isSelected = selectedPlanets.contains(p.name)
                            planetPaint.color = when {
                                isSelected -> android.graphics.Color.parseColor("#F97316")
                                p.isRetrograde -> android.graphics.Color.parseColor("#FB7185")
                                else -> android.graphics.Color.WHITE
                            }
                            val pShort = LocaleUtils.translatePlanet(p.name, lang).substringBefore(" ").take(2)
                            val degStr = LocaleUtils.formatInt(p.degree, lang)
                            val label = "$pShort${if (p.isRetrograde) "®" else ""} $degStr°"
                            canvas.nativeCanvas.drawText(
                                label,
                                s(cell.planetX),
                                s(startY + idx * 12f + 3f),
                                planetPaint
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ChartsUiTranslations.eastFooter(lang),
            color = AstroTextMuted,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            fontFamily = FontInter
        )
    }
}
