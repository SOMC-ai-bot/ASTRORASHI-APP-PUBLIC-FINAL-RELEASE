package com.astronex.app.ui.components.charts

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.i18n.AppI18n
import com.astronex.app.i18n.ChartsUiTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.ui.theme.*
import kotlin.math.hypot

data class HouseCenterCoord(
    val house: Int,
    val x: Float,
    val y: Float,
    val sanskritName: String,
    val englishTitle: String
)

/**
 * Exact native Jetpack Compose implementation of components/charts/AnimatedKundliChart.tsx
 * Preserves:
 * - 12 House Centers in 500x500 coordinate space
 * - D1 Lagna / D9 Navamsa mode toggle
 * - Rotating outer celestial ring + golden diamond geometry + 9 glowing vertex nodes
 * - Interactive house tap/selection + house selector pills + "Consult on House" AI CTA
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimatedKundliChart(
    natalChart: NatalChart,
    activeProfile: BirthProfile,
    userName: String,
    onAskAI: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    var chartMode by remember { mutableStateOf("d1") }
    var selectedHouse by remember { mutableStateOf<Int?>(null) }

    val houseCenters = remember {
        listOf(
            HouseCenterCoord(1, 250f, 155f, "तनु (Lagna)", "1st House • Self & Vitality"),
            HouseCenterCoord(2, 135f, 80f, "धन (Dhana)", "2nd House • Wealth & Speech"),
            HouseCenterCoord(3, 75f, 140f, "सहज (Sahaja)", "3rd House • Siblings & Courage"),
            HouseCenterCoord(4, 155f, 250f, "सुख (Sukha)", "4th House • Mother, Home & Peace"),
            HouseCenterCoord(5, 75f, 360f, "पुत्र (Putra)", "5th House • Intellect & Children"),
            HouseCenterCoord(6, 135f, 420f, "अरि (Ari)", "6th House • Enemies & Health"),
            HouseCenterCoord(7, 250f, 345f, "युवति (Yuvati)", "7th House • Marriage & Partnership"),
            HouseCenterCoord(8, 365f, 420f, "रन्ध्र (Randhra)", "8th House • Longevity & Mysteries"),
            HouseCenterCoord(9, 425f, 360f, "धर्म (Dharma)", "9th House • Fortune & Higher Truth"),
            HouseCenterCoord(10, 345f, 250f, "कर्म (Karma)", "10th House • Career & Legacy"),
            HouseCenterCoord(11, 425f, 140f, "लाभ (Labha)", "11th House • Gains & Aspirations"),
            HouseCenterCoord(12, 365f, 80f, "व्यय (Vyaya)", "12th House • Moksha & Foreign Travel")
        )
    }

    val zodiacSymbols = remember {
        listOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓")
    }
    val planetSymbols = remember(lang) {
        mapOf(
            "Sun" to "☉ ${LocaleUtils.translatePlanet("Sun", lang).substringBefore(" ").take(2)}",
            "Moon" to "☽ ${LocaleUtils.translatePlanet("Moon", lang).substringBefore(" ").take(2)}",
            "Mars" to "♂ ${LocaleUtils.translatePlanet("Mars", lang).substringBefore(" ").take(2)}",
            "Mercury" to "☿ ${LocaleUtils.translatePlanet("Mercury", lang).substringBefore(" ").take(2)}",
            "Jupiter" to "♃ ${LocaleUtils.translatePlanet("Jupiter", lang).substringBefore(" ").take(2)}",
            "Venus" to "♀ ${LocaleUtils.translatePlanet("Venus", lang).substringBefore(" ").take(2)}",
            "Saturn" to "♄ ${LocaleUtils.translatePlanet("Saturn", lang).substringBefore(" ").take(2)}",
            "Rahu" to "☊ ${LocaleUtils.translatePlanet("Rahu", lang).substringBefore(" ").take(2)}",
            "Ketu" to "☋ ${LocaleUtils.translatePlanet("Ketu", lang).substringBefore(" ").take(2)}"
        )
    }

    val navamsa = remember(natalChart) {
        AstrologyCalculator.calculateNavamsaChart(natalChart.planets, natalChart.ascendant)
    }

    val housePlanets = remember(natalChart, navamsa, chartMode, planetSymbols) {
        val map = (1..12).associateWith { mutableListOf<String>() }
        if (chartMode == "d1") {
            natalChart.planets.forEach { p ->
                val h = p.house.coerceIn(1, 12)
                map[h]?.add(planetSymbols[p.name] ?: p.name.take(2))
            }
        } else {
            navamsa.placements.forEach { np ->
                val signIdx = AstrologyCalculator.ZODIAC_SIGNS.indexOf(np.d9Sign)
                val h = if (signIdx >= 0) (signIdx % 12) + 1 else 1
                map[h]?.add(planetSymbols[np.planet] ?: np.planet.take(2))
            }
        }
        map
    }

    val ascSignIndex = AstrologyCalculator.ZODIAC_SIGNS.indexOf(natalChart.ascendant.sign).coerceAtLeast(0)

    val infiniteTransition = rememberInfiniteTransition(label = "kundli_ring")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(80000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kundli_outer_ring"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7C3AED).copy(alpha = 0.2f),
                        Color(0xFF0D0819).copy(alpha = 0.98f)
                    )
                )
            )
            .border(1.dp, MysticViolet.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(20.dp)
            .testTag("animated_kundli_chart"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header & D1 / D9 Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MysticGoldAmber.copy(alpha = 0.14f))
                            .border(1.dp, MysticGoldAmber.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        val safeChartOwner = userName.takeIf {
                            it.isNotBlank() && !it.equals("Guest Traveler", ignoreCase = true)
                        } ?: activeProfile.name.takeIf {
                            it.isNotBlank() && !it.equals("Guest Traveler", ignoreCase = true)
                        }
                        Text(
                            text = ChartsUiTranslations.animatedBannerTitle(lang, safeChartOwner),
                            color = MysticGoldAmber,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            fontFamily = FontSans
                        )
                    }
                    Text(
                        text = ChartsUiTranslations.liveEphemeris(lang),
                        color = MysticEmerald,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontSans,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = ChartsUiTranslations.animatedSubtitle(lang, chartMode == "d1"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSacred
                )
            }
        }

        // Mode Toggle Pills (D1 Lagna / D9 Navamsa)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "d1" to ChartsUiTranslations.subTabLagna(lang),
                "d9" to AppI18n.t(lang, "charts.tab_d9")
            ).forEach { (mode, label) ->
                val isCurrent = chartMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isCurrent) {
                                Brush.linearGradient(listOf(MysticGoldAmber, MysticGoldDark))
                            } else {
                                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.06f)))
                            }
                        )
                        .border(
                            1.dp,
                            if (isCurrent) MysticGoldAmber else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(999.dp)
                        )
                        .clickable { chartMode = mode }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("kundli_mode_$mode")
                ) {
                    Text(
                        text = label,
                        color = if (isCurrent) Color.Black else AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontSans,
                        maxLines = 1
                    )
                }
            }
        }

        // Main Animated SVG Chart Drawing (500x500 space)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .widthIn(max = 460.dp)
                .align(Alignment.CenterHorizontally)
                .pointerInput(houseCenters) {
                    detectTapGestures { tapOffset ->
                        val scale = size.width / 500f
                        val tapped = houseCenters.minByOrNull { hc ->
                            hypot(tapOffset.x - hc.x * scale, tapOffset.y - hc.y * scale)
                        }
                        if (tapped != null) {
                            selectedHouse = if (selectedHouse == tapped.house) null else tapped.house
                        }
                    }
                }
                .testTag("kundli_diamond_canvas"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scale = this.size.minDimension / 500f
                fun s(v: Float) = v * scale
                fun pt(x: Float, y: Float) = Offset(x * scale, y * scale)
                val center = Offset(s(250f), s(250f))

                // Rotating Outer Celestial Dashed Ring
                rotate(degrees = ringRotation, pivot = center) {
                    drawCircle(
                        color = MysticGoldAmber.copy(alpha = 0.25f),
                        radius = s(244f),
                        center = center,
                        style = Stroke(
                            width = s(1.2f),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(s(8f), s(6f)), 0f)
                        )
                    )
                }

                val goldBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFFD97706)),
                    start = Offset.Zero,
                    end = Offset(this.size.width, this.size.height)
                )

                // 1. Outer Square Frame (x=20, y=20, w=460, h=460, rx=12)
                drawRoundRect(
                    color = Color(0xD90F0E19),
                    topLeft = pt(20f, 20f),
                    size = Size(s(460f), s(460f)),
                    cornerRadius = CornerRadius(s(12f), s(12f))
                )
                drawRoundRect(
                    brush = goldBrush,
                    topLeft = pt(20f, 20f),
                    size = Size(s(460f), s(460f)),
                    cornerRadius = CornerRadius(s(12f), s(12f)),
                    style = Stroke(width = s(2.5f))
                )

                // 2. Primary Diagonals (20,20 -> 480,480) & (480,20 -> 20,480)
                drawLine(
                    brush = goldBrush,
                    start = pt(20f, 20f),
                    end = pt(480f, 480f),
                    strokeWidth = s(1.8f),
                    alpha = 0.9f
                )
                drawLine(
                    brush = goldBrush,
                    start = pt(480f, 20f),
                    end = pt(20f, 480f),
                    strokeWidth = s(1.8f),
                    alpha = 0.9f
                )

                // 3. Central Diamond (250,20 -> 480,250 -> 250,480 -> 20,250)
                val diamond = Path().apply {
                    moveTo(s(250f), s(20f))
                    lineTo(s(480f), s(250f))
                    lineTo(s(250f), s(480f))
                    lineTo(s(20f), s(250f))
                    close()
                }
                drawPath(
                    path = diamond,
                    brush = goldBrush,
                    style = Stroke(width = s(2.2f))
                )

                // 4. 9 Glowing Corner & Midpoint Nodes
                val nodes = listOf(
                    20f to 20f, 480f to 20f, 20f to 480f, 480f to 480f,
                    250f to 20f, 480f to 250f, 250f to 480f, 20f to 250f,
                    250f to 250f
                )
                nodes.forEach { (nx, ny) ->
                    drawCircle(
                        color = Color(0xFFFDE047),
                        radius = s(4.5f),
                        center = pt(nx, ny)
                    )
                    drawCircle(
                        color = Color(0xFFD97706),
                        radius = s(4.5f),
                        center = pt(nx, ny),
                        style = Stroke(width = s(1.5f))
                    )
                }

                // 5. House Numbers, Rashi Symbols, Sanskrit Titles & Occupant Planets
                drawIntoCanvas { canvas ->
                    val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val sanskritPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    }
                    val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        color = android.graphics.Color.parseColor("#38BDF8")
                    }

                    houseCenters.forEach { coord ->
                        val h = coord.house
                        val isSelected = selectedHouse == h
                        val signIdx = (ascSignIndex + (h - 1)) % 12
                        val rashiNum = signIdx + 1
                        val planetsInHouse = housePlanets[h].orEmpty()

                        if (isSelected) {
                            drawCircle(
                                color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                                radius = s(36f),
                                center = pt(coord.x, coord.y)
                            )
                        }

                        hPaint.textSize = s(12.5f)
                        hPaint.color = if (isSelected) {
                            android.graphics.Color.parseColor("#FDE047")
                        } else {
                            android.graphics.Color.parseColor("#F59E0B")
                        }
                        val hPrefix = if (lang == LanguageCode.EN) "H$h" else "${AppI18n.t(lang, "charts.house").take(1)}${LocaleUtils.formatInt(h, lang)}"
                        canvas.nativeCanvas.drawText(
                            "$hPrefix • ${zodiacSymbols[signIdx]} ${LocaleUtils.formatInt(rashiNum, lang)}",
                            s(coord.x),
                            s(coord.y - 12f),
                            hPaint
                        )

                        sanskritPaint.textSize = s(10f)
                        sanskritPaint.color = if (isSelected) {
                            android.graphics.Color.WHITE
                        } else {
                            android.graphics.Color.argb(190, 255, 255, 255)
                        }
                        canvas.nativeCanvas.drawText(
                            coord.sanskritName.substringBefore(" "),
                            s(coord.x),
                            s(coord.y + 4f),
                            sanskritPaint
                        )

                        if (planetsInHouse.isNotEmpty()) {
                            planetPaint.textSize = s(11.5f)
                            canvas.nativeCanvas.drawText(
                                planetsInHouse.joinToString(" "),
                                s(coord.x),
                                s(coord.y + 20f),
                                planetPaint
                            )
                        }
                    }
                }
            }
        }

        // Quick House Inspector Selector Row (H1..H12) for one-tap accessibility
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..12).forEach { h ->
                val isSelected = selectedHouse == h
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MysticGoldAmber.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            1.dp,
                            if (isSelected) MysticGoldAmber else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedHouse = if (selectedHouse == h) null else h }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("kundli_house_pill_$h")
                ) {
                    Text(
                        text = if (lang == LanguageCode.EN) "H$h" else "${appT("charts.house").take(1)}${LocaleUtils.formatInt(h, lang)}",
                        color = if (isSelected) Color(0xFFFDE047) else AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Interactive Tooltip & House Explanatory Capsule
        val activeHouseCoord = houseCenters.find { it.house == selectedHouse }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xE6141221))
                .border(1.dp, MysticGoldAmber.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MysticGoldAmber.copy(alpha = 0.15f))
                        .border(1.dp, MysticGoldAmber.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = MysticGoldAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (activeHouseCoord != null) {
                            val themeLoc = LocaleUtils.translateHouseTheme(activeHouseCoord.house, lang)
                            if (lang == LanguageCode.EN) {
                                "${activeHouseCoord.sanskritName}: ${activeHouseCoord.englishTitle}"
                            } else {
                                "${activeHouseCoord.sanskritName} • ${appT("charts.house")} ${LocaleUtils.formatInt(activeHouseCoord.house, lang)}: $themeLoc"
                            }
                        } else {
                            val lagnaSignLoc = LocaleUtils.translateSign(natalChart.ascendant.sign, lang)
                            "${appT("dashboard.ascendant")}: $lagnaSignLoc (${LocaleUtils.formatInt(natalChart.ascendant.degree, lang)}°)"
                        },
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontSans
                    )

                    val activeHouseNum = activeHouseCoord?.house
                    Text(
                        text = if (activeHouseNum != null) {
                            val signCanonical = AstrologyCalculator.ZODIAC_SIGNS[(ascSignIndex + (activeHouseNum - 1)) % 12]
                            val signName = LocaleUtils.translateSign(signCanonical, lang)
                            val occ = housePlanets[activeHouseNum]?.takeIf { it.isNotEmpty() }?.joinToString(", ")
                                ?: ChartsUiTranslations.animatedNoPlanets(lang)
                            "${appT("charts.sign")}: $signName • $occ"
                        } else {
                            ChartsUiTranslations.animatedHint(lang)
                        },
                        color = AstroTextMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontSans
                    )
                }
            }

            if (onAskAI != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(MysticGoldAmber, MysticGoldDark)))
                        .clickable {
                            val prompt = if (activeHouseCoord != null) {
                                val themeLoc = LocaleUtils.translateHouseTheme(activeHouseCoord.house, lang)
                                "Explain House ${activeHouseCoord.house} ($themeLoc) in my birth chart."
                            } else {
                                "Synthesize my overall Vedic birth chart blueprint and dominant yogas."
                            }
                            onAskAI(prompt)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("kundli_consult_house_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = appT("charts.consult_house"),
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontSans,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
