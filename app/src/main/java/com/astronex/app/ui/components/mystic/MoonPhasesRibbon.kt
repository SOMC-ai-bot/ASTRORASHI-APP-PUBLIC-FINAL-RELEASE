package com.astronex.app.ui.components.mystic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.MysticUiTranslations
import com.astronex.app.i18n.appT
import com.astronex.app.i18n.localizedMeaning
import com.astronex.app.i18n.localizedName
import com.astronex.app.i18n.localizedSanskrit
import com.astronex.app.i18n.localizedSpiritualAction
import com.astronex.app.model.LanguageCode
import com.astronex.app.ui.theme.*
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt

data class MoonPhaseInfo(
    val index: Int,
    val name: String,
    val sanskrit: String,
    val meaning: String,
    val spiritualAction: String
)

data class LiveLunarData(
    val phaseIndex: Int,
    val moonAgeDays: Double,
    val illuminationPercent: Int,
    val currentTithi: String
)

/**
 * Exact native Jetpack Compose implementation of components/mystic/MoonPhasesRibbon.tsx
 * Preserves the exact synodic lunar math from reference New Moon epoch 2024-01-11T11:57:00Z,
 * the centered "✦ REAL-TIME EPHEMERIS LUNAR CYCLE" / "Psychic Readings & Lunar Calendar" header,
 * all 8 interactive lunar phase SVGs, live Tithi & illumination badges, and the detail drawer.
 */
object LunarPhaseEngine {
    val MOON_PHASES = listOf(
        MoonPhaseInfo(
            0,
            "New Moon",
            "Amavasya",
            "Deep introspection, ancestral reverence, and planting sacred intentions.",
            "Ideal for meditation, silence, and releasing old karmic cycles."
        ),
        MoonPhaseInfo(
            1,
            "Waxing Crescent",
            "Shukla Pratipada–Chaturthi",
            "Emergence of Soma (lunar nectar); courage to initiate new paths.",
            "Set clear sankalpa (vows) and begin creative or educational ventures."
        ),
        MoonPhaseInfo(
            2,
            "First Quarter",
            "Shukla Saptami–Ashtami",
            "Dynamic action, overcoming obstacles, and decisive momentum.",
            "Take bold professional steps and commit energy to core goals."
        ),
        MoonPhaseInfo(
            3,
            "Waxing Gibbous",
            "Shukla Ekadashi–Trayodashi",
            "Refinement, devotion, and magnetic expansion of mental clarity.",
            "Auspicious for fasting (Ekadashi), mantra sadhana, and high-level planning."
        ),
        MoonPhaseInfo(
            4,
            "Full Moon",
            "Purnima",
            "Peak illumination, emotional fulfillment, and divine abundance.",
            "Perform gratitude rituals, charity (Dana), and connect with community."
        ),
        MoonPhaseInfo(
            5,
            "Waning Gibbous",
            "Krishna Pratipada–Panchami",
            "Sharing wisdom, harvesting results, and grounded reflection.",
            "Teach, mentor others, and organize financial or domestic affairs."
        ),
        MoonPhaseInfo(
            6,
            "Third Quarter",
            "Krishna Saptami–Navami",
            "Release, forgiveness, and clearing mental or physical clutter.",
            "Resolve pending debts, declutter spaces, and sever draining habits."
        ),
        MoonPhaseInfo(
            7,
            "Waning Crescent",
            "Krishna Ekadashi–Chaturdashi",
            "Surrender, Shiva consciousness (Pradosham/Shivaratri), and deep rest.",
            "Prioritize spiritual retreat, pranayama, and physical rejuvenation."
        )
    )

    private val TITHI_NAMES = listOf(
        "Shukla Pratipada", "Shukla Dwitiya", "Shukla Tritiya", "Shukla Chaturthi", "Shukla Panchami",
        "Shukla Shashthi", "Shukla Saptami", "Shukla Ashtami", "Shukla Navami", "Shukla Dashami",
        "Shukla Ekadashi", "Shukla Dwadashi", "Shukla Trayodashi", "Shukla Chaturdashi", "Purnima (Full Moon)",
        "Krishna Pratipada", "Krishna Dwitiya", "Krishna Tritiya", "Krishna Chaturthi", "Krishna Panchami",
        "Krishna Shashthi", "Krishna Saptami", "Krishna Ashtami", "Krishna Navami", "Krishna Dashami",
        "Krishna Ekadashi", "Krishna Dwadashi", "Krishna Trayodashi", "Krishna Chaturdashi", "Amavasya (New Moon)"
    )

    // Reference New Moon Epoch: Jan 11, 2024 11:57 UTC = 1704974220000L
    private const val KNOWN_NEW_MOON_MS = 1704974220000L
    private const val SYNODIC_MONTH_DAYS = 29.53058867

    fun calculateLiveMoonPhase(nowMs: Long = System.currentTimeMillis()): LiveLunarData {
        val elapsedDays = (nowMs - KNOWN_NEW_MOON_MS) / (1000.0 * 60.0 * 60.0 * 24.0)
        val rawCycle = (elapsedDays % SYNODIC_MONTH_DAYS) / SYNODIC_MONTH_DAYS
        val normalizedCycle = if (rawCycle < 0) rawCycle + 1.0 else rawCycle

        val moonAgeDays = (normalizedCycle * SYNODIC_MONTH_DAYS * 10.0).roundToInt() / 10.0
        val illuminationPercent = (((1.0 - cos(normalizedCycle * 2.0 * Math.PI)) / 2.0) * 100.0).roundToInt()
        val phaseIndex = (((normalizedCycle * 8.0).roundToInt()) % 8).coerceIn(0, 7)
        val tithiIndex = floor(normalizedCycle * 30.0).toInt().coerceIn(0, 29)

        return LiveLunarData(
            phaseIndex = phaseIndex,
            moonAgeDays = moonAgeDays,
            illuminationPercent = illuminationPercent,
            currentTithi = TITHI_NAMES[tithiIndex]
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoonPhasesRibbon(
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val lunarData = remember { LunarPhaseEngine.calculateLiveMoonPhase() }
    var selectedPhaseIdx by remember { mutableStateOf<Int?>(null) }

    val activePhaseIdx = lunarData.phaseIndex
    val currentPhase = LunarPhaseEngine.MOON_PHASES[activePhaseIdx]
    val displayedPhase = LunarPhaseEngine.MOON_PHASES[selectedPhaseIdx ?: activePhaseIdx]
    val isSelectedCurrent = (selectedPhaseIdx == null || selectedPhaseIdx == activePhaseIdx)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1A1030).copy(alpha = 0.85f),
                        Color(0xFF0C0716).copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.dp, MysticViolet.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(20.dp)
            .testTag("moon_phases_ribbon"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Centered Section Title from MoonPhasesRibbon.tsx lines 2784-2810
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = appT("home.lunar_badge"),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MysticVioletLight,
                letterSpacing = 1.6.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontSans
            )
            Text(
                text = MysticUiTranslations.lunarHeaderTitle(language),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = FontDisplay
            )
        }

        // Live Badges FlowRow (keeps both Live Now and Tithi pills fully visible without right-edge clipping)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MysticEmerald.copy(alpha = 0.14f))
                    .border(1.dp, MysticEmerald.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MysticEmerald)
                )
                Text(
                    text = "${appT("home.lunar_live_now")}: ${currentPhase.localizedName(language)} (${LocaleUtils.formatPercent(lunarData.illuminationPercent, language)} ${appT("home.lunar_illumination")})",
                    color = MysticEmeraldLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSans,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MysticViolet.copy(alpha = 0.15f))
                    .border(1.dp, MysticViolet.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                val localizedTithi = LocaleUtils.translateTithi(lunarData.currentTithi, language)
                val formattedAge = LocaleUtils.formatDecimal(lunarData.moonAgeDays, 1, language)
                Text(
                    text = if (language == LanguageCode.EN) {
                        "Tithi: $localizedTithi • Age: $formattedAge days"
                    } else {
                        "${appT("panchang.tithi_moon")}: $localizedTithi • $formattedAge ${appT("common.day")}"
                    },
                    color = MysticVioletSoft,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontSans,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Moon Phases Horizontal Ribbon (8 phases)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LunarPhaseEngine.MOON_PHASES.forEachIndexed { idx, phase ->
                val isLiveNow = idx == activePhaseIdx
                val isSelected = selectedPhaseIdx == idx || (selectedPhaseIdx == null && isLiveNow)

                Column(
                    modifier = Modifier
                        .widthIn(min = 96.dp, max = 136.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MysticViolet.copy(alpha = 0.18f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MysticVioletLight.copy(alpha = 0.45f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedPhaseIdx = idx }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("moon_phase_item_$idx"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isLiveNow) MysticViolet.copy(alpha = 0.3f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        MoonPhaseSvgIcon(phaseIndex = idx, isActive = isLiveNow)
                    }

                    Text(
                        text = phase.localizedName(language),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) Color.White else MysticMutedViolet,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontSans
                    )

                    Text(
                        text = if (isLiveNow) appT("home.lunar_active_today") else phase.localizedSanskrit(language),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLiveNow) Color(0xFFFBBF24) else MysticVioletLight,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontSans
                    )
                }
            }
        }

        // Detail Drawer for Selected / Live Lunar Energy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xBF080512))
                .border(1.dp, MysticViolet.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${displayedPhase.localizedName(language)} (${displayedPhase.localizedSanskrit(language)})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontSans
                    )
                    if (isSelectedCurrent) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MysticEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = appT("home.lunar_current_sky"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MysticEmeraldLight,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = displayedPhase.localizedMeaning(language),
                    fontSize = 14.sp,
                    color = MysticVioletSoft,
                    lineHeight = 19.sp,
                    fontFamily = FontSans
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MysticViolet.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = appT("home.lunar_sadhana_title"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBBF24),
                    fontFamily = FontSans
                )
                Text(
                    text = displayedPhase.localizedSpiritualAction(language),
                    fontSize = 14.sp,
                    color = MysticMutedViolet,
                    lineHeight = 19.sp,
                    fontFamily = FontSans
                )
            }
        }
    }
}

@Composable
private fun MoonPhaseSvgIcon(
    phaseIndex: Int,
    isActive: Boolean
) {
    Canvas(modifier = Modifier.size(36.dp)) {
        val s = size.minDimension / 40f
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = 16f * s
        val litColor = if (isActive) Color(0xFFFDE047) else Color(0xFFF97316)
        val baseFill = Color(0xFF1A1030)

        // Base disc
        drawCircle(
            color = if (phaseIndex == 4) litColor else baseFill,
            radius = r,
            center = center
        )
        drawCircle(
            color = if (isActive) Color(0xFFF97316) else Color(0xFFC084FC).copy(alpha = 0.5f),
            radius = r,
            center = center,
            style = Stroke(width = (if (isActive) 2f else 1.5f) * s)
        )

        when (phaseIndex) {
            1 -> { // Waxing Crescent
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(30f * s, 8f * s, 30f * s, 32f * s, 20f * s, 36f * s)
                    cubicTo(25f * s, 30f * s, 25f * s, 10f * s, 20f * s, 4f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
            2 -> { // First Quarter (Right half lit)
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(31f * s, 4f * s, 36f * s, 11f * s, 36f * s, 20f * s)
                    cubicTo(36f * s, 29f * s, 31f * s, 36f * s, 20f * s, 36f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
            3 -> { // Waxing Gibbous
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(31f * s, 4f * s, 36f * s, 11f * s, 36f * s, 20f * s)
                    cubicTo(36f * s, 29f * s, 31f * s, 36f * s, 20f * s, 36f * s)
                    cubicTo(11f * s, 31f * s, 11f * s, 9f * s, 20f * s, 4f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
            4 -> { // Full Moon
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = 12f * s,
                    center = center
                )
            }
            5 -> { // Waning Gibbous
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(9f * s, 4f * s, 4f * s, 11f * s, 4f * s, 20f * s)
                    cubicTo(4f * s, 29f * s, 9f * s, 36f * s, 20f * s, 36f * s)
                    cubicTo(29f * s, 31f * s, 29f * s, 9f * s, 20f * s, 4f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
            6 -> { // Third Quarter (Left half lit)
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(9f * s, 4f * s, 4f * s, 11f * s, 4f * s, 20f * s)
                    cubicTo(4f * s, 29f * s, 9f * s, 36f * s, 20f * s, 36f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
            7 -> { // Waning Crescent
                val p = Path().apply {
                    moveTo(20f * s, 4f * s)
                    cubicTo(10f * s, 8f * s, 10f * s, 32f * s, 20f * s, 36f * s)
                    cubicTo(15f * s, 30f * s, 15f * s, 10f * s, 20f * s, 4f * s)
                    close()
                }
                drawPath(p, color = litColor)
            }
        }
    }
}
