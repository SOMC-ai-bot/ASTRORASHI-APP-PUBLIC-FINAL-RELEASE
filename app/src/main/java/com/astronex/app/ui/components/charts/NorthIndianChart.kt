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
import com.astronex.app.ui.theme.FontInter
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
            // Diamond houses (1, 4, 7, 10)
            NorthHouseCoord(1, 200f, 52f, 200f, 112f),
            NorthHouseCoord(4, 52f, 200f, 118f, 200f),
            NorthHouseCoord(7, 200f, 348f, 200f, 288f),
            NorthHouseCoord(10, 348f, 200f, 282f, 200f),
            // Corner triangle houses (true wide-zone centroids so planets stay clear of diagonals & sign labels)
            NorthHouseCoord(2, 105f, 30f, 105f, 58f),
            NorthHouseCoord(3, 27f, 105f, 67f, 105f),
            NorthHouseCoord(5, 27f, 295f, 67f, 295f),
            NorthHouseCoord(6, 105f, 370f, 105f, 342f),
            NorthHouseCoord(8, 295f, 370f, 295f, 342f),
            NorthHouseCoord(9, 374f, 295f, 329f, 295f),
            NorthHouseCoord(11, 374f, 105f, 329f, 105f),
            NorthHouseCoord(12, 295f, 30f, 295f, 58f)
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
                                val totalPlanetHeight = (occupants.size - 1) * 13f
                                val startY = tapped.planetY - totalPlanetHeight / 2f
                                val tappedPlanet = occupants.minByOrNull { p ->
                                    val idx = occupants.indexOf(p)
                                    val py = (startY + idx * 13f) * scale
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
                        textSize = s(14f)
                    }
                    val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = s(11.2f)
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

                        val totalPlanetHeight = (occupants.size - 1) * 13f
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
                                s(startY + idx * 13f + 4f),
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
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            fontFamily = FontInter
        )
    }
}
