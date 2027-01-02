package com.astronex.app.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.PlaceAutocompleteService
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.model.CityLocation
import com.astronex.app.ui.theme.AstroBorder
import com.astronex.app.ui.theme.AstroDanger
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroSuccess
import com.astronex.app.ui.theme.AstroSurface
import com.astronex.app.ui.theme.AstroTextMuted
import com.astronex.app.ui.theme.AstroTextSecondary
import com.astronex.app.ui.theme.MysticGold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.delay

/**
 * Shared optional gender selector supporting toggle-off back to `null`.
 * Only offers Male / Female / Other; tapping the currently active option clears it.
 */
@Composable
fun OptionalGenderSelector(
    selectedGender: String?,
    onGenderChange: (String?) -> Unit,
    accentColor: Color = AstroPrimary,
    testTagPrefix: String = "gender_chip"
) {
    val options = listOf(
        "male" to appT("gender.male"),
        "female" to appT("gender.female"),
        "other" to appT("gender.other")
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = appT("gender.optional"),
                color = AstroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!selectedGender.isNullOrBlank()) {
                Text(
                    text = appT("common.close"),
                    color = AstroTextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onGenderChange(null) }
                        .testTag("${testTagPrefix}_clear")
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (canonical, label) ->
                val isSelected = selectedGender?.equals(canonical, ignoreCase = true) == true
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF0C0D10))
                        .border(
                            1.dp,
                            if (isSelected) accentColor else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            onGenderChange(if (isSelected) null else canonical)
                        }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("${testTagPrefix}_$canonical"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else AstroTextSecondary,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Material 3 DatePickerDialog-backed Birth Date field.
 * Blocks future dates via SelectableDates and stores/emits canonical ISO YYYY-MM-DD while displaying localized dates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3BirthDateField(
    label: String,
    isoDate: String,
    onDateSelected: (String) -> Unit,
    accentColor: Color = AstroPrimary,
    errorMessage: String? = null,
    testTag: String = "birth_date_picker_field",
    placeholder: String? = null
) {
    val language = LocalAppLanguage.current
    var showDialog by remember { mutableStateOf(false) }

    val formattedValue = remember(isoDate, language) {
        if (isoDate.isBlank()) "" else LocaleUtils.formatDate(isoDate, language)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0C0D10))
                .border(
                    1.dp,
                    if (errorMessage != null) AstroDanger else accentColor.copy(alpha = 0.35f),
                    RoundedCornerShape(10.dp)
                )
                .clickable { showDialog = true }
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formattedValue.ifBlank { placeholder ?: appT("common.select_date") },
                color = if (formattedValue.isBlank()) Color(0xFF64748B) else Color.White,
                fontSize = 16.sp,
                fontWeight = if (formattedValue.isBlank()) FontWeight.Medium else FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = appT("common.select_date"),
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = AstroDanger,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (showDialog) {
        val initialMillis = remember(isoDate) { parseIsoDateToUtcMillis(isoDate) }
        val todayEndMillis = remember {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayEndMillis
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            onDateSelected(formatUtcMillisToIso(selectedMillis))
                        }
                        showDialog = false
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTag}_confirm")
                ) {
                    Text(appT("common.ok"), color = accentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTag}_cancel")
                ) {
                    Text(appT("common.cancel"), color = AstroTextSecondary)
                }
            },
            modifier = Modifier.testTag("${testTag}_dialog")
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Material 3 TimePicker-backed Birth Time field.
 * Emits canonical 24h HH:mm while displaying localized time format.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3BirthTimeField(
    label: String,
    hhMm: String,
    onTimeSelected: (String) -> Unit,
    accentColor: Color = AstroPrimary,
    errorMessage: String? = null,
    testTag: String = "birth_time_picker_field",
    placeholder: String? = null
) {
    val language = LocalAppLanguage.current
    var showDialog by remember { mutableStateOf(false) }

    val formattedValue = remember(hhMm, language) {
        if (hhMm.isBlank()) "" else LocaleUtils.formatTime(hhMm, language)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = AstroTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0C0D10))
                .border(
                    1.dp,
                    if (errorMessage != null) AstroDanger else accentColor.copy(alpha = 0.35f),
                    RoundedCornerShape(10.dp)
                )
                .clickable { showDialog = true }
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formattedValue.ifBlank { placeholder ?: appT("common.select_time") },
                color = if (formattedValue.isBlank()) Color(0xFF64748B) else Color.White,
                fontSize = 16.sp,
                fontWeight = if (formattedValue.isBlank()) FontWeight.Medium else FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = appT("common.select_time"),
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = AstroDanger,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (showDialog) {
        val (initHour, initMin) = remember(hhMm) {
            val parts = hhMm.split(":").mapNotNull { it.toIntOrNull() }
            (parts.getOrElse(0) { 12 }.coerceIn(0, 23)) to (parts.getOrElse(1) { 0 }.coerceIn(0, 59))
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = false
        )
        var useKeyboardInput by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AstroSurface)
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
                    .testTag("${testTag}_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = appT("common.select_time"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { useKeyboardInput = !useKeyboardInput },
                        modifier = Modifier.testTag("${testTag}_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (useKeyboardInput) Icons.Default.Schedule else Icons.Default.Keyboard,
                            contentDescription = if (useKeyboardInput) "Switch to clock dial" else "Switch to keyboard time input",
                            tint = accentColor
                        )
                    }
                }
                if (useKeyboardInput) {
                    TimeInput(state = timePickerState)
                } else {
                    TimePicker(state = timePickerState)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showDialog = false },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTag}_cancel")
                    ) {
                        Text(appT("common.cancel"), color = AstroTextSecondary)
                    }
                    TextButton(
                        onClick = {
                            onTimeSelected(
                                String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                            )
                            showDialog = false
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTag}_confirm")
                    ) {
                        Text(appT("common.ok"), color = accentColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Debounced Place-of-Birth autocomplete backed by PlaceAutocompleteService (Android Geocoder + Nominatim + local catalog).
 */
@Composable
fun VerifiedPlaceAutocompleteField(
    label: String,
    placeText: String,
    isVerified: Boolean,
    accentColor: Color = AstroPrimary,
    errorMessage: String? = null,
    onPlaceTextChange: (String) -> Unit,
    onCitySelected: (CityLocation) -> Unit,
    inputTestTag: String = "place_autocomplete_input",
    toggleTestTag: String = "place_suggestions_toggle",
    listTestTag: String = "place_autocomplete_list",
    optionTagPrefix: String = "place_option",
    placeholder: String? = null
) {
    val context = LocalContext.current
    var showSuggestions by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var isOffline by remember { mutableStateOf(true) }
    var suggestions by remember { mutableStateOf(AstrologyCalculator.searchCities(placeText)) }

    LaunchedEffect(placeText, showSuggestions) {
        if (!showSuggestions && placeText.trim().length < 2) {
            suggestions = AstrologyCalculator.POPULAR_CITIES.take(8)
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(220L)
        val outcome = PlaceAutocompleteService.searchPlaces(context, placeText)
        suggestions = outcome.results
        isOffline = outcome.isOfflineFallback
        isSearching = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = label,
                    color = AstroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (isVerified && placeText.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = appT("common.verified"),
                        tint = AstroSuccess,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = if (showSuggestions) appT("common.close") else appT("common.search"),
                color = accentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { showSuggestions = !showSuggestions }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag(toggleTestTag)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0C0D10))
                .border(
                    1.dp,
                    if (errorMessage != null) AstroDanger else accentColor.copy(alpha = 0.35f),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (placeText.isEmpty()) {
                    Text(
                        text = placeholder ?: appT("common.location_search_hint"),
                        color = Color(0xFF64748B),
                        fontSize = 16.sp
                    )
                }
                BasicTextField(
                    value = placeText,
                    onValueChange = {
                        onPlaceTextChange(it)
                        showSuggestions = true
                    },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(inputTestTag)
                )
            }
            if (placeText.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onPlaceTextChange("")
                        showSuggestions = true
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = appT("common.close"),
                        tint = AstroTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = AstroDanger,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (showSuggestions) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B0D14))
                    .border(1.dp, AstroBorder, RoundedCornerShape(10.dp))
                    .padding(8.dp)
                    .testTag(listTestTag),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSearching) appT("common.location_searching") else appT("common.location_select_prompt"),
                        color = MysticGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isOffline && !isSearching) {
                        Text(
                            text = appT("common.location_offline_badge"),
                            color = AstroTextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
                suggestions.take(8).forEach { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .clickable {
                                onCitySelected(city)
                                showSuggestions = false
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("${optionTagPrefix}_${city.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = city.displayLabel,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.2f", city.latitude)}°, ${String.format(Locale.US, "%.2f", city.longitude)}° • ${city.timezone}",
                                color = AstroTextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

fun isFutureIsoDate(isoDate: String): Boolean {
    val parsedMillis = parseIsoDateToUtcMillis(isoDate) ?: return false
    val todayEndMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    return parsedMillis > todayEndMillis
}

private fun parseIsoDateToUtcMillis(isoDate: String): Long? {
    return try {
        val clean = isoDate.trim()
        if (clean.isBlank()) return null
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(clean)?.time
    } catch (_: Throwable) {
        null
    }
}

private fun formatUtcMillisToIso(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(java.util.Date(millis))
}
