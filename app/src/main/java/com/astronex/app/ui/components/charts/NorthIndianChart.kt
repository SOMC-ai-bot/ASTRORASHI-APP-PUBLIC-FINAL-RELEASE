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
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroTextMuted
import com.astronex.app.ui.theme.FontSans
import kotlin.math.abs
import kotlin.math.hypot

private data class NorthHouseCoord(
    val houseNumber: Int,
    val labelX: Float,
    val labelY: Float,
    val planetX: Float,
    val planetY: Float
)

@Composable
fun NorthIndianChart(
    chart: NatalChart,
    size: Dp = 280.dp,
    selectedPlanets: List<String> = emptyList(),
    onSelectPlacement: ((PlanetPosition) -> Unit)? = null,
    onSelectHouse: ((Int) -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    val ascIndex = AstrologyCalculator.ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)

    val houseCoords = remember {
        listOf(
            NorthHouseCoord(1, 200f, 55f, 200f, 115f),
            NorthHouseCoord(2, 105f, 35f, 105f, 72f),
            NorthHouseCoord(3, 35f, 105f, 70f, 140f),
            NorthHouseCoord(4, 55f, 200f, 120f, 200f),
            NorthHouseCoord(5, 35f, 295f, 70f, 260f),
            NorthHouseCoord(6, 105f, 365f, 105f, 328f),
            NorthHouseCoord(7, 200f, 345f, 200f, 285f),
            NorthHouseCoord(8, 295f, 365f, 295f, 328f),
            NorthHouseCoord(9, 365f, 295f, 330f, 260f),
            NorthHouseCoord(10, 345f, 200f, 280f, 200f),
            NorthHouseCoord(11, 365f, 105f, 330f, 140f),
            NorthHouseCoord(12, 295f, 35f, 295f, 72f)
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag("north_indian_chart")
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xD917171A))
                .border(1.5.dp, Color(0xFFD8C58A).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .pointerInput(houseCoords, chart) {
                    detectTapGestures { offset ->
                        val scale = this.size.width / 400f
                        val tapped = houseCoords.minByOrNull { hc ->
                            hypot(offset.x - hc.planetX * scale, offset.y - hc.planetY * scale)
                        }
                        if (tapped != null) {
                            onSelectHouse?.invoke(tapped.houseNumber)
                            val occupants = chart.planets.filter { it.house == tapped.houseNumber }
                            if (occupants.isNotEmpty()) {
                                val totalPlanetHeight = (occupants.size - 1) * 14f
                                val startY = tapped.planetY - totalPlanetHeight / 2f
                                val tappedPlanet = occupants.minByOrNull { p ->
                                    val idx = occupants.indexOf(p)
                                    val py = (startY + idx * 14f) * scale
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

                drawLine(
                    color = warmGold.copy(alpha = 0.5f),
                    start = Offset(s(10f), s(10f)),
                    end = Offset(s(390f), s(390f)),
                    strokeWidth = s(1.5f)
                )
                drawLine(
                    color = warmGold.copy(alpha = 0.5f),
                    start = Offset(s(390f), s(10f)),
                    end = Offset(s(10f), s(390f)),
                    strokeWidth = s(1.5f)
                )

                val diamond = Path().apply {
                    moveTo(s(200f), s(10f))
                    lineTo(s(390f), s(200f))
                    lineTo(s(200f), s(390f))
                    lineTo(s(10f), s(200f))
                    close()
                }
                drawPath(
                    path = diamond,
                    color = Color(0xFFC24E78).copy(alpha = 0.05f)
                )
                drawPath(
                    path = diamond,
                    color = primaryCyan.copy(alpha = 0.9f),
                    style = Stroke(width = s(2f))
                )

                drawIntoCanvas { canvas ->
                    val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#11A8EB")
                        textSize = s(12f)
                    }
                    val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = s(10.5f)
                    }

                    houseCoords.forEach { hc ->
                        val signNumber = ((ascIndex + (hc.houseNumber - 1)) % 12) + 1
                        val occupants = chart.planets.filter { it.house == hc.houseNumber }

                        canvas.nativeCanvas.drawText(
                            LocaleUtils.formatInt(signNumber, lang),
                            s(hc.labelX),
                            s(hc.labelY + 4f),
                            signPaint
                        )

                        val totalPlanetHeight = (occupants.size - 1) * 14f
                        val startY = hc.planetY - totalPlanetHeight / 2f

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
                                s(hc.planetX),
                                s(startY + idx * 14f + 4f),
                                planetPaint
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ChartsUiTranslations.northFooter(lang),
            color = AstroTextMuted,
            fontSize = 11.sp,
            fontFamily = FontSans
        )
    }
}
