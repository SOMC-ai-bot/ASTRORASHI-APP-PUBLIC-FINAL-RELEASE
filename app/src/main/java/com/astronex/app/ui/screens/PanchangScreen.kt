package com.astronex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.BeginnerPanchangExplainer
import com.astronex.app.data.SeedData
import com.astronex.app.i18n.BeginnerExplainerTranslations
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.theme.*
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val WEEKDAY_HEADERS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanchangScreen(
    activeProfile: BirthProfile,
    user: UserProfile = SeedData.INITIAL_GUEST_USER
) {
    // Default location: Varanasi (25.3176°N, 82.9739°E, Asia/Kolkata) matching PanchangCalendarScreen.tsx:13803-13804
    val defaultCity = remember {
        AstrologyCalculator.POPULAR_CITIES.find { it.id == "in-vns" }
            ?: AstrologyCalculator.POPULAR_CITIES.first()
    }
    var selectedCity by remember { mutableStateOf(defaultCity) }
    var showCityMenu by remember { mutableStateOf(false) }

    val initialCal = remember {
        Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
    }
    val todayYear = remember { initialCal.get(Calendar.YEAR) }
    val todayMonth = remember { initialCal.get(Calendar.MONTH) } // 0..11
    val todayDay = remember { initialCal.get(Calendar.DAY_OF_MONTH) }

    var currentYear by remember { mutableIntStateOf(todayYear) }
    var currentMonth by remember { mutableIntStateOf(todayMonth) } // 0..11
    var selectedDay by remember { mutableIntStateOf(todayDay) }
    var categoryFilter by remember { mutableStateOf("All") } // "All" | "Festivals" | "Special Yogas"
    var activeTimingSection by remember { mutableStateOf("choghadiya") } // "choghadiya" | "gowri" | "hora"

    var showMonthDropdown by remember { mutableStateOf(false) }
    var showYearDropdown by remember { mutableStateOf(false) }
    var showMoreTimings by remember { mutableStateOf(false) }

    val daysInMonth = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(currentYear, currentMonth, 1)
        }
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOfWeek = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(currentYear, currentMonth, 1)
        }
        (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    }

    val safeSelectedDay = selectedDay.coerceIn(1, daysInMonth)
    val selectedDateStr = remember(currentYear, currentMonth, safeSelectedDay) {
        String.format(Locale.US, "%04d-%02d-%02d", currentYear, currentMonth + 1, safeSelectedDay)
    }

    // Build Monthly Calendar Cells (exact port of PanchangCalendarScreen.tsx:13830-13877)
    val calendarDays = remember(currentYear, currentMonth, selectedCity) {
        (1..daysInMonth).map { d ->
            val mStr = String.format(Locale.US, "%02d", currentMonth + 1)
            val dStr = String.format(Locale.US, "%02d", d)
            val dateStr = "$currentYear-$mStr-$dStr"
            val p = AstrologyCalculator.calculateDailyPanchang(
                dateStr = dateStr,
                latitude = selectedCity.latitude,
                longitude = selectedCity.longitude,
                locationName = "${selectedCity.name}, ${selectedCity.country}",
                timezoneId = selectedCity.timezone
            )
            var specialYoga: String? = null
            if (p.nakshatra.name in listOf("Rohini", "Pushya", "Shravana", "Revati")) {
                specialYoga = "Sarvartha Siddhi Yoga"
            } else if (p.nakshatra.name == "Ashwini" && p.vara.dayOfWeek.contains("Tuesday")) {
                specialYoga = "Amrit Siddhi Yoga"
            } else if (p.tithi.number == 11 || p.tithi.number == 26) {
                specialYoga = "Ekadashi Vrat"
            } else if (p.tithi.number == 13 || p.tithi.number == 28) {
                specialYoga = "Pradosh Vrat"
            } else if (p.tithi.number == 15) {
                specialYoga = "Purnima Vrat"
            } else if (p.tithi.number == 30) {
                specialYoga = "Amavasya Pitru Tarpan"
            }

            PanchangCalendarCell(
                date = d,
                dateStr = dateStr,
                panchang = p,
                festival = p.festivalOrSpecialDay,
                specialYoga = specialYoga
            )
        }
    }

    val selectedDayData = remember(calendarDays, safeSelectedDay) {
        calendarDays.find { it.date == safeSelectedDay } ?: calendarDays.first()
    }
    val selectedPanchang = selectedDayData.panchang
    val lang = LocalAppLanguage.current
    val selectedDateDisplay = "${MONTH_NAMES[currentMonth]} $safeSelectedDay, $currentYear"
    val panchangExplanation = remember(selectedPanchang, selectedDateDisplay, selectedCity) {
        BeginnerPanchangExplainer.explain(
            p = selectedPanchang,
            dateLabel = selectedDateDisplay,
            cityLabel = selectedCity.name
        )
    }

    val choghadiyaData = remember(selectedDateStr, selectedCity) {
        AstrologyCalculator.calculateChoghadiya(
            dateStr = selectedDateStr,
            latitude = selectedCity.latitude,
            longitude = selectedCity.longitude,
            timezoneId = selectedCity.timezone
        )
    }

    val gowriData = remember(selectedDateStr, selectedCity) {
        AstrologyCalculator.calculateGowriPanchangam(
            dateStr = selectedDateStr,
            latitude = selectedCity.latitude,
            longitude = selectedCity.longitude,
            timezoneId = selectedCity.timezone
        )
    }

    val horaData = remember(selectedDateStr, selectedCity) {
        AstrologyCalculator.calculatePlanetaryHora(
            dateStr = selectedDateStr,
            latitude = selectedCity.latitude,
            longitude = selectedCity.longitude,
            timezoneId = selectedCity.timezone
        )
    }

    fun handlePrevMonth() {
        if (currentMonth == 0) {
            currentMonth = 11
            currentYear -= 1
        } else {
            currentMonth -= 1
        }
        selectedDay = 1
    }

    fun handleNextMonth() {
        if (currentMonth == 11) {
            currentMonth = 0
            currentYear += 1
        } else {
            currentMonth += 1
        }
        selectedDay = 1
    }

    fun handleGoToToday() {
        currentYear = todayYear
        currentMonth = todayMonth
        selectedDay = todayDay
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("panchang_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 0. Beginner-Friendly Daily Panchang Header & Today's Daily Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.5.dp, AstroPrimary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(18.dp)
                .testTag("panchang_beginner_daily_summary"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = BeginnerExplainerTranslations.panchangTitle(lang),
                color = Color.White,
                fontSize = 20.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif
            )
            Text(
                text = "$selectedDateDisplay • ${selectedPanchang.vara.dayOfWeek} • ${selectedCity.name}",
                color = AstroPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolarLunarMiniBox(Modifier.weight(1f), "Sunrise", selectedPanchang.sunrise, MysticGold)
                SolarLunarMiniBox(Modifier.weight(1f), "Sunset", selectedPanchang.sunset, AstroPrimary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolarLunarMiniBox(Modifier.weight(1f), "Moonrise", selectedPanchang.moonrise, Color(0xFF38BDF8))
                SolarLunarMiniBox(Modifier.weight(1f), "Moonset", selectedPanchang.moonset, MysticVioletSoft)
            }
            Text(
                text = panchangExplanation.dailyOverview,
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = BeginnerExplainerTranslations.traditionalDisclaimer(lang),
                color = AstroTextSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // 1. Top Status Widgets: Rahu Kaal Window, Abhijit Muhurat, Tithi & Moon Phase (Matches Reference Screenshot)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("panchang_top_status_widgets"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Rahu Kaal Window
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("rahu_kaal_top_widget"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MysticOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = appT("panchang.rahu_kaal"),
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = "${selectedPanchang.rahuKaal.start} - ${selectedPanchang.rahuKaal.end}",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Avoid new starts; routine work is fine",
                    color = AstroSuccess,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Card 2: Abhijit Muhurat
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("abhijit_muhurat_top_widget"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = MysticGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = appT("panchang.abhijit_muhurat"),
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = "${selectedPanchang.abhijitMuhurta.start} - ${selectedPanchang.abhijitMuhurta.end}",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Best midday window for important work",
                    color = MysticGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Card 3: Tithi & Moon Phase
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131418))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("tithi_moon_phase_top_widget"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (selectedPanchang.tithi.paksha == "Shukla") Icons.Default.WbSunny else Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = MysticVioletSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = appT("panchang.tithi_moon"),
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = "${selectedPanchang.tithi.name} (${selectedPanchang.tithi.paksha})",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Moon Star: ${selectedPanchang.nakshatra.name}",
                    color = MysticVioletSoft,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 4. Monthly Hindu Festival & Special-Yoga Calendar Grid + Selected Day Detail Card (lines 13947-14548)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .padding(16.dp)
                .testTag("panchang_monthly_calendar_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Month/Year Navigation Controls (Single clean row matching screenshot)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { handlePrevMonth() }
                        .testTag("panchang_prev_month_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { showMonthDropdown = !showMonthDropdown }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("panchang_month_selector"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MONTH_NAMES[currentMonth],
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { showYearDropdown = !showYearDropdown }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("panchang_year_selector"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$currentYear",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0D10))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { handleNextMonth() }
                        .testTag("panchang_next_month_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (showMonthDropdown) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MONTH_NAMES.forEachIndexed { idx, mName ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (idx == currentMonth) MysticOrange else Color(0xFF0C0D10))
                                .clickable {
                                    currentMonth = idx
                                    selectedDay = 1
                                    showMonthDropdown = false
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("panchang_month_option_$idx")
                        ) {
                            Text(mName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (showYearDropdown) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2024, 2025, 2026, 2027, 2028).forEach { yVal ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (yVal == currentYear) MysticOrange else Color(0xFF0C0D10))
                                .clickable {
                                    currentYear = yVal
                                    selectedDay = 1
                                    showYearDropdown = false
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("panchang_year_option_$yVal")
                        ) {
                            Text("$yVal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Current Month + Category Filter Pills in FlowRow (Never wraps mid-word!)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A1D26))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { handleGoToToday() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("panchang_current_month_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appT("panchang.current_month"),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                listOf(
                    "All" to appT("panchang.all"),
                    "Festivals" to appT("panchang.festivals"),
                    "Special Yogas" to appT("panchang.special_yogas")
                ).forEach { (cat, catLabel) ->
                    val active = categoryFilter == cat
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) MysticOrange.copy(alpha = 0.18f) else Color(0xFF1A1D26))
                            .border(
                                1.dp,
                                if (active) MysticOrange else Color.White.copy(alpha = 0.14f),
                                RoundedCornerShape(999.dp)
                            )
                            .clickable { categoryFilter = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("panchang_filter_${cat.lowercase().replace(" ", "_")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = catLabel,
                            color = if (active) Color(0xFFFED7AA) else AstroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 7-Column Weekday Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WEEKDAY_HEADERS.forEachIndexed { i, dayLabel ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayLabel.uppercase(),
                            color = if (i == 0) MysticOrange else AstroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Calendar Grid Rows
            val totalCells = firstDayOfWeek + daysInMonth
            val rowsCount = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (r in 0 until rowsCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val cellIdx = r * 7 + c
                            val dayNum = cellIdx - firstDayOfWeek + 1
                            if (dayNum !in 1..daysInMonth) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 82.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.015f))
                                )
                            } else {
                                val item = calendarDays[dayNum - 1]
                                val isSelected = item.date == safeSelectedDay
                                val isToday = currentYear == todayYear && currentMonth == todayMonth && item.date == todayDay
                                val dimmed = (categoryFilter == "Festivals" && item.festival == null) ||
                                    (categoryFilter == "Special Yogas" && item.specialYoga == null)

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 82.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isSelected -> MysticOrange.copy(alpha = 0.16f)
                                                isToday -> AstroPrimary.copy(alpha = 0.12f)
                                                else -> Color(0xFF181A20).copy(alpha = if (dimmed) 0.4f else 1f)
                                            }
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isSelected -> MysticOrange
                                                isToday -> AstroPrimary.copy(alpha = 0.55f)
                                                else -> Color.White.copy(alpha = 0.06f)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedDay = item.date }
                                        .padding(4.dp)
                                        .testTag("panchang_calendar_day_${item.date}"),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.date}",
                                        color = if (isSelected) MysticOrange else if (dimmed) AstroTextMuted else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = item.panchang.tithi.name,
                                            color = if (dimmed) AstroTextMuted else Color(0xFFF1F5F9),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.panchang.nakshatra.name,
                                            color = AstroTextSecondary.copy(alpha = if (dimmed) 0.45f else 0.9f),
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    val badgeLabel = item.festival ?: item.specialYoga
                                    if (badgeLabel != null) {
                                        val isFest = item.festival != null
                                        val (pillBg, pillFg) = when {
                                            isFest -> Color(0xFF4C1D24) to Color(0xFFFCA5A5)
                                            badgeLabel.contains("Amrit", ignoreCase = true) -> Color(0xFF3B1D5E) to Color(0xFFD8B4FE)
                                            badgeLabel.contains("Purnima", ignoreCase = true) -> Color(0xFF0C3B5E) to Color(0xFF7DD3FC)
                                            badgeLabel.contains("Ekadashi", ignoreCase = true) -> Color(0xFF4C1D24) to Color(0xFFFCA5A5)
                                            badgeLabel.contains("Sarvartha", ignoreCase = true) -> Color(0xFF422D0B) to Color(0xFFFBBF24)
                                            else -> Color(0xFF143628) to Color(0xFF6EE7B7)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(pillBg)
                                                .padding(horizontal = 3.dp, vertical = 1.5.dp)
                                        ) {
                                            Text(
                                                text = badgeLabel,
                                                color = pillFg,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Selected Day Panchang Details Card (Matches Reference Screenshot Card Layout)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.dp, MysticOrange.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                .padding(18.dp)
                .testTag("panchang_selected_day_detail_card"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2B180B))
                        .border(1.dp, MysticOrange.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$safeSelectedDay",
                        color = MysticOrange,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${MONTH_NAMES[currentMonth].uppercase()} $safeSelectedDay, $currentYear • ${appT("panchang.daily_details")}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontSerif,
                        lineHeight = 23.sp
                    )
                    Text(
                        text = "${selectedPanchang.tithi.name} (${selectedPanchang.tithi.paksha}) • ${selectedPanchang.nakshatra.name} Nakshatra",
                        color = AstroTextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            if (selectedDayData.festival != null || selectedDayData.specialYoga != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedDayData.festival?.let { fest ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF3F161D))
                                .border(1.dp, Color(0xFFFB7185).copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "✦ $fest",
                                color = Color(0xFFFDA4AF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    selectedDayData.specialYoga?.let { yogaLabel ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF122C21))
                                .border(1.dp, AstroSuccess.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "✦ $yogaLabel",
                                color = Color(0xFF6EE7B7),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4 Stacked Detail Sub-Cards matching screenshot
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectedDayMetricTile(
                    label = "Auspicious Muhurat",
                    value = "${selectedPanchang.abhijitMuhurta.start} - ${selectedPanchang.abhijitMuhurta.end}",
                    valueColor = AstroSuccess
                )
                SelectedDayMetricTile(
                    label = "Inauspicious Rahu Kaal",
                    value = "${selectedPanchang.rahuKaal.start} - ${selectedPanchang.rahuKaal.end}",
                    valueColor = Color(0xFFF87171)
                )
                SelectedDayMetricTile(
                    label = "Lunar Tithi Transition",
                    value = "${selectedPanchang.tithi.progressPercent}% elapsed • Sunrise ${selectedPanchang.sunrise}",
                    valueColor = MysticGold
                )
                SelectedDayMetricTile(
                    label = "Ephemeris Samvat & Vara",
                    value = "Vikram ${selectedPanchang.vikramSamvat} • ${selectedPanchang.vara.dayOfWeek}",
                    valueColor = AstroPrimary
                )
            }

            Text(
                text = "✓ Recommended Today: ${selectedPanchang.auspiciousActivities.joinToString(" • ")}",
                color = AstroSuccess,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
            Text(
                text = "⚠ Cautions Today: ${selectedPanchang.avoidActivities.joinToString(" • ")}",
                color = Color(0xFFF87171),
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
        }

        // Ad Banner directly below Selected Day Details (matches screenshot placement)
        InlineAdaptiveBanner(
            isAdFreeOrPremium = user.isAdFree || user.isPremium,
            screenId = "panchang",
            testTag = "panchang_ad_banner"
        )

        // 4. City Location Selector & Complete Daily Panchang 5-Limbs Calculation Cards
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .padding(16.dp)
                .testTag("daily_panchang_calculation_cards")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${appT("panchang.complete_daily")} — $selectedDateStr",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Vikram ${selectedPanchang.vikramSamvat}",
                        color = MysticGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // City Selector
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable { showCityMenu = !showCityMenu }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("panchang_city_selector_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MysticGold, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.2f°N, %.2f°E", selectedCity.latitude, selectedCity.longitude)} (${selectedCity.name})",
                            color = MysticGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MysticGold, modifier = Modifier.size(16.dp))
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("panchang_selected_date_badge")
                    ) {
                        Text(
                            text = "$selectedDateStr • ${selectedCity.timezone}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = FontMono,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (showCityMenu) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(8.dp)
                            .testTag("panchang_city_dropdown_menu"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AstrologyCalculator.POPULAR_CITIES.forEach { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (city.id == selectedCity.id) AstroPrimary.copy(alpha = 0.18f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        selectedCity = city
                                        showCityMenu = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("panchang_city_option_${city.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${city.name}, ${city.stateOrRegion} (${city.country})",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.2f, %.2f", city.latitude, city.longitude)} • ${city.timezone}",
                                    color = MysticGold,
                                    fontSize = 14.sp,
                                    fontFamily = FontMono,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.widthIn(max = 165.dp)
                                )
                            }
                        }
                    }
                }

                // 5 Limbs of Panchang — Short, Beginner-Friendly Summary
                val pakshaSimpleLabel = if (selectedPanchang.tithi.paksha.equals("Shukla", ignoreCase = true)) {
                    "Waxing Moon"
                } else {
                    "Waning Moon"
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PanchangExplainedLimbCard(
                        label = "Tithi (Lunar Day)",
                        value = "${selectedPanchang.tithi.name} • $pakshaSimpleLabel",
                        explanation = panchangExplanation.tithiMeaning
                    )
                    PanchangExplainedLimbCard(
                        label = "Nakshatra (Moon Star)",
                        value = selectedPanchang.nakshatra.name,
                        explanation = panchangExplanation.nakshatraMeaning
                    )
                    PanchangExplainedLimbCard(
                        label = "Yoga (Daily Pattern)",
                        value = selectedPanchang.yoga.name,
                        explanation = panchangExplanation.yogaMeaning
                    )
                    PanchangExplainedLimbCard(
                        label = "Karana (Half Day)",
                        value = selectedPanchang.karana.name,
                        explanation = panchangExplanation.karanaMeaning
                    )
                    PanchangExplainedLimbCard(
                        label = "Vara (Weekday)",
                        value = "${selectedPanchang.vara.dayOfWeek} • ${selectedPanchang.vara.planetLord}",
                        explanation = panchangExplanation.varaMeaning
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Text(
                    text = "IMPORTANT TIMES TODAY",
                    color = MysticGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                val visibleTimings = if (showMoreTimings) {
                    panchangExplanation.timings
                } else {
                    panchangExplanation.timings.take(2)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    visibleTimings.forEach { timing ->
                        val accent = when {
                            timing.isQuietReflection -> Color(0xFF93C5FD)
                            timing.isFavourable -> AstroSuccess
                            else -> Color(0xFFF87171)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.08f))
                                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = timing.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(accent.copy(alpha = 0.2f))
                                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = timing.badge,
                                        color = accent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = timing.window,
                                color = accent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontMono
                            )
                            Text(
                                text = timing.shortExplanation,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (panchangExplanation.timings.size > 2) {
                        TextButton(
                            onClick = { showMoreTimings = !showMoreTimings },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("panchang_toggle_more_timings")
                        ) {
                            Text(
                                text = if (showMoreTimings) {
                                    "Hide extra timings"
                                } else {
                                    "Show more timings (${panchangExplanation.timings.size - 2})"
                                },
                                color = AstroPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4b. "WHAT DOES TODAY'S PANCHANG MEAN?" Plain-Language Summary Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.dp, AstroSuccess.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(18.dp)
                .testTag("panchang_meaning_today_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = BeginnerExplainerTranslations.panchangMeaningTitle(lang),
                color = AstroSuccess,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSerif
            )
            panchangExplanation.meaningOfTodayPoints.forEach { point ->
                Text(
                    text = "• $point",
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 5. Choghadiya (Day & Night 8+8 periods), Gowri Panchangam (8+8 periods) & 24-Hour Planetary Hora Tables
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF131418))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .padding(16.dp)
                .testTag("panchang_choghadiya_hora_section"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "GOOD AND AVOID TIMES",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontSerif
                )
                Text(
                    text = "Daily time windows for $selectedDateStr (${selectedCity.name})",
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                )
            }

            // Section Selector Tabs (Prioritizes selected section right below tabs while keeping all 3 accessible)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "choghadiya" to "Day & Night Slots",
                    "gowri" to "Gowri Timings",
                    "hora" to "Hourly Windows"
                ).forEach { (id, label) ->
                    val active = activeTimingSection == id
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MysticOrange else Color(0xFF0C0D10))
                            .border(
                                1.dp,
                                if (active) MysticOrange else Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { activeTimingSection = id }
                            .padding(vertical = 8.dp, horizontal = 14.dp)
                            .testTag("panchang_tab_$id"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            val orderedTimingSections = remember(activeTimingSection) {
                val all = listOf("choghadiya", "gowri", "hora")
                listOf(activeTimingSection) + all.filter { it != activeTimingSection }
            }

            orderedTimingSections.forEachIndexed { sectionIndex, sectionId ->
                if (sectionIndex > 0) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                }

                when (sectionId) {
                    "choghadiya" -> {
                        // A. Daytime Choghadiya (8 Periods) & Night-time Choghadiya (8 Periods)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("choghadiya_tables_container"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "☀ Daytime Choghadiya (8 Periods)",
                                    color = MysticGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sunrise ${selectedPanchang.sunrise}–${selectedPanchang.sunset} • Rated Good, Neutral, or Avoid.",
                                    color = AstroTextSecondary,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            choghadiyaData.dayPeriods.forEachIndexed { idx, period ->
                                ChoghadiyaPeriodRow(idx = idx + 1, period = period, prefix = "day")
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "☾ Night-time Choghadiya (8 Periods)",
                                    color = Color(0xFF93C5FD),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sunset ${selectedPanchang.sunset} to Next Sunrise",
                                    color = AstroTextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                            choghadiyaData.nightPeriods.forEachIndexed { idx, period ->
                                ChoghadiyaPeriodRow(idx = idx + 1, period = period, prefix = "night")
                            }
                        }
                    }

                    "gowri" -> {
                        // B. Gowri Panchangam Table (8 Day + 8 Night Periods)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gowri_panchangam_container")
                        ) {
                            val isWideGowri = maxWidth >= 640.dp
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "✦ Gowri Timings",
                                        color = AstroSuccess,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "8 day & 8 night slots showing good vs cautious times.",
                                        color = AstroTextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (isWideGowri) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("☀ Day Gowri (8 Periods)", color = MysticGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            gowriData.dayPeriods.forEachIndexed { idx, g ->
                                                GowriCompactRow(idx = idx + 1, period = g)
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("☾ Night Gowri (8 Periods)", color = Color(0xFF93C5FD), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            gowriData.nightPeriods.forEachIndexed { idx, g ->
                                                GowriCompactRow(idx = idx + 1, period = g)
                                            }
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("☀ Day Gowri (8 Periods)", color = MysticGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        gowriData.dayPeriods.forEachIndexed { idx, g ->
                                            GowriCompactRow(idx = idx + 1, period = g)
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("☾ Night Gowri (8 Periods)", color = Color(0xFF93C5FD), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        gowriData.nightPeriods.forEachIndexed { idx, g ->
                                            GowriCompactRow(idx = idx + 1, period = g)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "hora" -> {
                        // C. 24-Hour Planetary Hora Table (12 Day Horas + 12 Night Horas)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("planetary_hora_table_container"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🪐 24-Hour Planetary Hora Table",
                                    color = MysticVioletSoft,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MysticGold.copy(alpha = 0.14f))
                                        .border(1.dp, MysticGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Day Lord: ${horaData.dayLord}",
                                        color = MysticGold,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = "Each hour from sunrise to next sunrise is guided by one planet.",
                                color = AstroTextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "☀ Daytime Horas (1–12)",
                                color = MysticGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            horaData.dayHoras.forEach { h ->
                                HoraPeriodRow(hora = h)
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "☾ Night-time Horas (13–24)",
                                color = Color(0xFF93C5FD),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            horaData.nightHoras.forEach { h ->
                                HoraPeriodRow(hora = h)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayMetricTile(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1C23))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = AstroTextSecondary,
            fontSize = 14.sp
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SolarLunarMiniBox(
    modifier: Modifier,
    label: String,
    value: String,
    accent: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = AstroTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            color = accent,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontMono
        )
    }
}

@Composable
private fun PanchangMetricCard(
    modifier: Modifier,
    label: String,
    primary: String,
    secondary: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = MysticGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = primary,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = secondary,
            color = AstroTextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TimingWindowChip(
    modifier: Modifier,
    label: String,
    window: String,
    isAuspicious: Boolean
) {
    val accent = if (isAuspicious) AstroSuccess else Color(0xFFF87171)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.08f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = window,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontMono
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoghadiyaPeriodRow(
    idx: Int,
    period: ChoghadiyaPeriod,
    prefix: String
) {
    val badgeColor = when (period.nature) {
        "Good" -> AstroSuccess
        "Neutral" -> MysticGold
        else -> Color(0xFFF87171)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, badgeColor.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("choghadiya_${prefix}_row_$idx"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "#$idx ${period.name} (${period.rulingPlanet})",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${period.startTime} - ${period.endTime}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontMono,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = period.nature,
                        color = badgeColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = period.sanskritMeaning,
            color = badgeColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = period.recommendation,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GowriCompactRow(
    idx: Int,
    period: GowriPeriod
) {
    val isGood = period.nature == "Auspicious"
    val color = if (isGood) AstroSuccess else Color(0xFFF87171)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$idx. ${period.name}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${period.startTime} - ${period.endTime}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontMono,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(color.copy(alpha = 0.16f))
                        .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = period.nature,
                        color = color,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Text(
            text = period.bestFor,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HoraPeriodRow(
    hora: HoraPeriod
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("hora_row_${hora.index}"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Hora #${hora.index} • ${hora.planet}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF181A20))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${hora.startTime} - ${hora.endTime}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontMono,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = hora.traditionalTheme,
            color = MysticGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = hora.recommendedActivities,
            color = AstroTextSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PanchangExplainedLimbCard(
    label: String,
    value: String,
    explanation: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            color = MysticGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = explanation,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
