package com.astronex.app.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroTextMuted
import com.astronex.app.ui.theme.FontInter

private data class SouthGridCell(
    val sign: String,
    val row: Int,
    val col: Int
)

private val SOUTH_GRID_SIGNS = listOf(
    SouthGridCell("Pisces", 0, 0),
    SouthGridCell("Aries", 0, 1),
    SouthGridCell("Taurus", 0, 2),
    SouthGridCell("Gemini", 0, 3),
    SouthGridCell("Cancer", 1, 3),
    SouthGridCell("Leo", 2, 3),
    SouthGridCell("Virgo", 3, 3),
    SouthGridCell("Libra", 3, 2),
    SouthGridCell("Scorpio", 3, 1),
    SouthGridCell("Sagittarius", 3, 0),
    SouthGridCell("Capricorn", 2, 0),
    SouthGridCell("Aquarius", 1, 0)
)

@Composable
fun SouthIndianChart(
    chart: NatalChart,
    size: Dp = 320.dp,
    selectedPlanets: List<String> = emptyList(),
    onSelectPlacement: ((PlanetPosition) -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    val goldBorder = Color(0xFFD8C58A).copy(alpha = 0.45f)
    val cellGap = 2.dp
    val cellSize = (size - cellGap * 3) / 4

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag("south_indian_chart")
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFD8C58A).copy(alpha = 0.25f))
                .border(2.dp, goldBorder, RoundedCornerShape(16.dp))
                .padding(2.dp)
        ) {
            SOUTH_GRID_SIGNS.forEach { cell ->
                val isAscendant = chart.ascendant.sign == cell.sign
                val occupants = chart.planets.filter { it.sign == cell.sign }
                val offsetX = (cellSize + cellGap) * cell.col
                val offsetY = (cellSize + cellGap) * cell.row
                val localizedSign = LocaleUtils.translateSign(cell.sign, lang)
                val shortSign = if (lang == LanguageCode.EN) {
                    cell.sign.take(3).uppercase()
                } else {
                    localizedSign.substringBefore(" ").take(4)
                }

                Column(
                    modifier = Modifier
                        .offset(x = offsetX, y = offsetY)
                        .size(cellSize)
                        .background(
                            if (isAscendant) Color(0xFF28121E).copy(alpha = 0.92f)
                            else Color(0xFF151519).copy(alpha = 0.94f)
                        )
                        .padding(4.dp)
                        .testTag("south_cell_${cell.sign.lowercase()}"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = shortSign,
                            color = AstroPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        if (isAscendant) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFFC24E78))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (lang == LanguageCode.EN) "ASC" else LocaleUtils.translatePlanet("Ascendant", lang).take(4),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        occupants.chunked(2).forEach { rowPlanets ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                rowPlanets.forEach { p ->
                                    val isSelected = selectedPlanets.contains(p.name)
                                    val pShort = LocaleUtils.translatePlanet(p.name, lang).substringBefore(" ").take(2)
                                    val degStr = LocaleUtils.formatInt(p.degree, lang)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when {
                                                    isSelected -> Color(0xFFF97316).copy(alpha = 0.3f)
                                                    else -> Color.White.copy(alpha = 0.08f)
                                                }
                                            )
                                            .clickable { onSelectPlacement?.invoke(p) }
                                            .padding(horizontal = 3.dp, vertical = 1.dp)
                                            .testTag("south_planet_${p.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = "$pShort${if (p.isRetrograde) "®" else ""} $degStr°",
                                            color = when {
                                                isSelected -> Color(0xFFF97316)
                                                p.isRetrograde -> Color(0xFFFB7185)
                                                else -> Color.White
                                            },
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val centerOffset = cellSize + cellGap
            val centerSpanSize = cellSize * 2 + cellGap
            Column(
                modifier = Modifier
                    .offset(x = centerOffset, y = centerOffset)
                    .size(centerSpanSize)
                    .background(Color(0xFF0E0E11).copy(alpha = 0.96f))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ASTRORASHI",
                    color = AstroPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontInter,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = ChartsUiTranslations.southTitle(lang),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(3.dp))
                val lagnaLabel = LocaleUtils.translatePlanet("Ascendant", lang)
                val ascSignLoc = LocaleUtils.translateSign(chart.ascendant.sign, lang)
                Text(
                    text = "$lagnaLabel: $ascSignLoc",
                    color = AstroTextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ChartsUiTranslations.southFooter(lang),
            color = AstroTextMuted,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontInter,
            textAlign = TextAlign.Center
        )
    }
}
