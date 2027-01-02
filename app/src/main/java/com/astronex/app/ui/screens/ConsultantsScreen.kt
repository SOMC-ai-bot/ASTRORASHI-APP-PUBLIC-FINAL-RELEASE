package com.astronex.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.api.AICompletionRequest
import com.astronex.app.api.ApiClient
import com.astronex.app.api.AstrologyPromptBuilder
import com.astronex.app.api.ChatMessageDTO
import com.astronex.app.billing.PlayBillingManager
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.common.AstroMarkdownText
import com.astronex.app.ui.components.common.M3BirthDateField
import com.astronex.app.ui.components.common.M3BirthTimeField
import com.astronex.app.ui.components.common.isFutureIsoDate
import com.astronex.app.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private val BrideRose = Color(0xFFF43F5E)

data class ExpertAstrologer(
    val id: String,
    val name: String,
    val title: String,
    val experienceYears: Int,
    val languages: List<String>,
    val rating: Double,
    val consultationsCount: Int,
    val specialties: List<String>,
    val iconType: String,
    val pricingPerSession: Int,
    val availableTimings: String,
    val availableStartHour: Int, // 24-hr format
    val availableEndHour: Int,   // 24-hr format
    val bio: String,
    val avatarColor: Color,
    val fallbackSpecialtyId: String
)

private val EXPERT_ASTROLOGERS = listOf(
    ExpertAstrologer(
        id = "exp-radhakant",
        name = "Pt. Radhakant Shastri",
        title = "Senior Jyotishacharya & Vedic Faculty",
        experienceYears = 28,
        languages = listOf("Hindi", "English", "Sanskrit"),
        rating = 4.98,
        consultationsCount = 14200,
        specialties = listOf("Janam Kundli Synthesis", "Raj Yoga Analysis", "Pitra Dosha Remedies"),
        iconType = "shastri",
        pricingPerSession = 289,
        availableTimings = "9:00 AM to 8:00 PM (Daily)",
        availableStartHour = 9,
        availableEndHour = 20,
        bio = "Gold Medalist from Sampurnanand Sanskrit Vishwavidyalaya, Varanasi. Renowned across India for accurate Dasha timing and sacred Vedic remedies.",
        avatarColor = AstroPrimary,
        fallbackSpecialtyId = "general-kundli"
    ),
    ExpertAstrologer(
        id = "exp-meenakshi",
        name = "Dr. Meenakshi Sundaram",
        title = "KP & Ashtakoot Marriage Specialist",
        experienceYears = 19,
        languages = listOf("English", "Tamil", "Hindi"),
        rating = 4.95,
        consultationsCount = 9800,
        specialties = listOf("Love Compatibility", "Mangal Dosha Cancellation", "Divorce Prevention"),
        iconType = "sundaram",
        pricingPerSession = 199,
        availableTimings = "11:00 AM to 6:00 PM (Daily)",
        availableStartHour = 11,
        availableEndHour = 18,
        bio = "Pioneered Krishnamurti Paddhati (KP) sub-lord algorithms for precise marriage timing and career transition periods.",
        avatarColor = BrideRose,
        fallbackSpecialtyId = "love-relationship"
    ),
    ExpertAstrologer(
        id = "exp-somnath",
        name = "Acharya Somnath Joshi",
        title = "Financial & Business Astrologer",
        experienceYears = 22,
        languages = listOf("Hindi", "Gujarati", "English"),
        rating = 4.92,
        consultationsCount = 11300,
        specialties = listOf("Dhana Yogas", "Business Incorporation Muhurat", "Stock & Wealth Timing"),
        iconType = "joshi",
        pricingPerSession = 399,
        availableTimings = "10:00 AM to 8:00 PM (Daily)",
        availableStartHour = 10,
        availableEndHour = 20,
        bio = "Consultant to top corporate enterprises and high-net-worth investors across Mumbai and Ahmedabad on planetary wealth alignment.",
        avatarColor = MysticGold,
        fallbackSpecialtyId = "career-wealth"
    ),
    ExpertAstrologer(
        id = "exp-devendra",
        name = "Guru Devendra Nath",
        title = "Karmic & Sade Sati Shanti Master",
        experienceYears = 31,
        languages = listOf("Hindi", "Bengali", "English"),
        rating = 4.97,
        consultationsCount = 16500,
        specialties = listOf("Saturn Transit Shanti", "Kaal Sarp Dosha", "Rudraksha & Gemstone Prescription"),
        iconType = "devendra",
        pricingPerSession = 499,
        availableTimings = "1:00 PM to 9:00 PM (Daily)",
        availableStartHour = 13,
        availableEndHour = 21,
        bio = "Specialist in resolving stubborn planetary afflictions through Vedic yantras, gemstone calibrations, and customized mantra sadhanas.",
        avatarColor = MysticViolet,
        fallbackSpecialtyId = "dosha-remedy"
    )
)

data class BookingData(
    val fullName: String,
    val phoneNumber: String,
    val birthDate: String,
    val birthTime: String,
    val gender: String
)

data class ConsultantChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val timestamp: String,
    val isUser: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConsultantsScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    isAuthenticated: Boolean = false,
    onNavigateTab: (NavTab) -> Unit,
    onAskAI: (prompt: String) -> Unit,
    onChatSaved: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val billingManager = remember { PlayBillingManager.getInstance(context) }
    val purchasedConsultants by billingManager.purchasedConsultants.collectAsState()

    val natalChart = remember(activeProfile) {
        AstrologyCalculator.calculateNatalChart(activeProfile, "sidereal")
    }
    val sun = remember(natalChart) { natalChart.planets.find { it.name.equals("Sun", ignoreCase = true) } }
    val moon = remember(natalChart) { natalChart.planets.find { it.name.equals("Moon", ignoreCase = true) } }
    val asc = natalChart.ascendant

    // Consultation bookings + expiry timestamps (in-memory only for Guests; scoped to UID when authenticated)
    val prefs = remember { context.getSharedPreferences(AstroRashiViewModel.PREFS_NAME, Context.MODE_PRIVATE) }
    val bookingScopeKey = remember(isAuthenticated, user.id) {
        if (isAuthenticated && user.id.isNotBlank()) "astronex_consultant_bookings_v1_${user.id}" else ""
    }
    var bookingExpert by remember { mutableStateOf<ExpertAstrologer?>(null) }
    var activeFullChatExpert by remember { mutableStateOf<ExpertAstrologer?>(null) }
    var activeBookingData by remember { mutableStateOf<BookingData?>(null) }
    val bookedSessions = remember(bookingScopeKey, isAuthenticated) {
        mutableStateMapOf<String, BookingData>().apply {
            if (isAuthenticated && bookingScopeKey.isNotEmpty()) {
                val raw = prefs.getString(bookingScopeKey, null)
                if (!raw.isNullOrBlank()) {
                    try {
                        val obj = JSONObject(raw)
                        val now = System.currentTimeMillis()
                        obj.keys().forEach { key ->
                            val item = obj.optJSONObject(key) ?: return@forEach
                            val expiresAt = item.optLong("expiresAt", 0L)
                            if (expiresAt > now) {
                                this[key] = BookingData(
                                    fullName = item.optString("fullName", ""),
                                    phoneNumber = item.optString("phoneNumber", ""),
                                    birthDate = item.optString("birthDate", ""),
                                    birthTime = item.optString("birthTime", ""),
                                    gender = item.optString("gender", "")
                                )
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
    val sessionExpiries = remember(bookingScopeKey, isAuthenticated) {
        mutableStateMapOf<String, Long>().apply {
            if (isAuthenticated && bookingScopeKey.isNotEmpty()) {
                val raw = prefs.getString(bookingScopeKey, null)
                if (!raw.isNullOrBlank()) {
                    try {
                        val obj = JSONObject(raw)
                        val now = System.currentTimeMillis()
                        obj.keys().forEach { key ->
                            val item = obj.optJSONObject(key) ?: return@forEach
                            val expiresAt = item.optLong("expiresAt", 0L)
                            if (expiresAt > now) {
                                this[key] = expiresAt
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    fun persistBookings() {
        // Strict Guest Privacy: Guests never write bookings to SharedPreferences
        if (!isAuthenticated || bookingScopeKey.isEmpty()) return
        val root = JSONObject()
        val now = System.currentTimeMillis()
        bookedSessions.forEach { (expId, data) ->
            val expTime = sessionExpiries[expId] ?: (now + 900_000L)
            if (expTime > now) {
                val entry = JSONObject().apply {
                    put("fullName", data.fullName)
                    put("phoneNumber", data.phoneNumber)
                    put("birthDate", data.birthDate)
                    put("birthTime", data.birthTime)
                    put("gender", data.gender)
                    put("expiresAt", expTime)
                }
                root.put(expId, entry)
            }
        }
        prefs.edit().putString(bookingScopeKey, root.toString()).apply()
    }

    val currentLanguage = LocalAppLanguage.current

    // Universal booking form inputs — always start strictly blank with zero auto-population
    var formName by remember { mutableStateOf("") }
    var formPhone by remember { mutableStateOf("") }
    var formDob by remember { mutableStateOf("") }
    var formTime by remember { mutableStateOf("") }
    var formGender by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var dobError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isProcessingBilling by remember { mutableStateOf(false) }

    LaunchedEffect(user.isPremium, bookingExpert?.id) {
        if (user.isPremium) {
            isProcessingBilling = false
            formError = null
        }
    }

    // Check scheduled IST consultation hours (honest operating window indicator)
    val currentHour = remember { Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata")).get(Calendar.HOUR_OF_DAY) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("consultants_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header & Specialist Disclosure Banner
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF101722))
                .border(1.dp, Color(0xFF41454D), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            val isWideBanner = maxWidth >= 600.dp

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                @Composable
                fun HeaderIntroBlock(modifier: Modifier = Modifier) {
                    Column(
                        modifier = modifier,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF101722))
                                    .border(1.dp, Color(0xFF41454D), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = appT("experts.faculty_badge"),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = appT("experts.verified_scholars"),
                                color = Color(0xFF94A3B8),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }

                        Text(
                            text = appT("experts.title"),
                            color = Color.White,
                            fontSize = 24.sp,
                            lineHeight = 31.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontSerif
                        )

                        Text(
                            text = appT("experts.subtitle"),
                            color = Color(0xFF94A3B8),
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )
                    }
                }

                @Composable
                fun ActiveChartContextCard(modifier: Modifier = Modifier) {
                    Column(
                        modifier = modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0C121C))
                            .border(1.dp, Color(0xFF2D3542), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "ACTIVE CHART CONTEXT",
                            color = Color(0xFF64748B),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = activeProfile.name,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "☉ ${sun?.sign ?: "Aries"} • ☽ ${moon?.sign ?: "Taurus"} • AC ${asc.sign}",
                            color = AstroPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isWideBanner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        HeaderIntroBlock(modifier = Modifier.weight(1f))
                        if (isAuthenticated) {
                            ActiveChartContextCard()
                        }
                    }
                } else {
                    HeaderIntroBlock(modifier = Modifier.fillMaxWidth())
                    if (isAuthenticated) {
                        ActiveChartContextCard(modifier = Modifier.fillMaxWidth())
                    }
                }

                // VIP / Pricing Status Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (user.isPremium) Color(0xFF10B981).copy(alpha = 0.12f)
                            else Color.White.copy(alpha = 0.03f)
                        )
                        .border(
                            1.dp,
                            if (user.isPremium) Color(0xFF10B981).copy(alpha = 0.35f) else Color(0xFF41454D),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (user.isPremium) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (user.isPremium) Color(0xFF10B981) else AstroPrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(17.dp)
                        )
                        Text(
                            text = if (user.isPremium) {
                                "VIP Member Active: All 1-on-1 expert consultation chat interfaces are 100% unlocked and free."
                            } else {
                                "Free Account: Expert consultation chat is locked and unlocks upon booking your 15-minute dedicated session. VIP members access all experts freely."
                            },
                            color = Color(0xFFE2E8F0),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 22.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!user.isPremium) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, AstroPrimary, RoundedCornerShape(8.dp))
                                .clickable { onNavigateTab(NavTab.SUBSCRIPTION) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("vip_upgrade_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Get Free VIP Access",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. Expert Astrologers Directory Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EXPERT_ASTROLOGERS.forEach { expert ->
                val hasBooked = bookedSessions.containsKey(expert.id) || purchasedConsultants.contains(expert.id)
                val isCurrentlyActive = currentHour in expert.availableStartHour until expert.availableEndHour
                val formattedConsults = remember(expert.consultationsCount) {
                    NumberFormat.getNumberInstance(Locale.US).format(expert.consultationsCount)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF181B22))
                        .border(
                            1.dp,
                            if (isCurrentlyActive) Color(0xFF41454D) else Color(0xFFEF4444).copy(alpha = 0.25f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(20.dp)
                        .testTag("consultant_card_${expert.id}"),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Card Top: Avatar, Badges, Name, Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF101722))
                                .border(1.5.dp, expert.avatarColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconVector: ImageVector = when (expert.iconType) {
                                "shastri" -> Icons.Default.MilitaryTech
                                "sundaram" -> Icons.Default.Favorite
                                "joshi" -> Icons.Default.BusinessCenter
                                else -> Icons.Default.AutoAwesome
                            }
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null,
                                tint = expert.avatarColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = null,
                                            tint = AstroSuccess,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "Verified",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = AstroSuccess,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${expert.rating}",
                                        color = AstroSuccess,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = expert.name.uppercase(Locale.getDefault()),
                                color = Color.White,
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontSerif
                            )

                            Text(
                                text = expert.title,
                                color = Color(0xFF94A3B8),
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bio
                    Text(
                        text = expert.bio,
                        color = Color(0xFFCBD5E1),
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )

                    // Experience, Languages, Consultations count (FlowRow prevents overflow/clipping)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF101722))
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "⏳ ${expert.experienceYears}+ Years Exp",
                                color = Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF101722))
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "🗣 ${expert.languages.joinToString(", ")}",
                                color = Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF101722))
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "👥 $formattedConsults+ Consults",
                                color = Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Specialties (FlowRow prevents overflow/clipping)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "AREAS OF EXPERTISE",
                            color = Color(0xFF64748B),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            expert.specialties.forEach { spec ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.03f))
                                        .border(1.dp, Color(0xFF41454D), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = spec,
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    // Bottom: Fee & Available Timings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Consultation Fee",
                                color = Color(0xFF64748B),
                                fontSize = 14.sp
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                if (user.isPremium) {
                                    Text(
                                        text = "FREE",
                                        color = AstroSuccess,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "₹${expert.pricingPerSession}",
                                        color = Color(0xFF64748B),
                                        fontSize = 16.sp,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                } else {
                                    Text(
                                        text = "₹${expert.pricingPerSession}",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = " / 15 min session",
                                    color = Color(0xFF64748B),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Available Timings",
                                color = Color(0xFF64748B),
                                fontSize = 14.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = if (isCurrentlyActive) AstroSuccess else Color(0xFFF59E0B),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = expert.availableTimings,
                                    color = if (isCurrentlyActive) AstroSuccess else Color(0xFFF59E0B),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End
                                )
                            }
                            Text(
                                text = if (isCurrentlyActive) "● Available for Consultation Now" else "○ Currently Offline (Chat Locked)",
                                color = if (isCurrentlyActive) Color(0xFF34D399) else Color(0xFFEF4444),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    // Primary Action Button
                    val canOpenOrBook = hasBooked || user.isPremium || isCurrentlyActive
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    hasBooked -> AstroSuccess
                                    user.isPremium -> AstroPrimary
                                    isCurrentlyActive -> AstroPrimary
                                    else -> Color.White.copy(alpha = 0.04f)
                                }
                            )
                            .then(
                                if (!canOpenOrBook) {
                                    Modifier.border(1.dp, Color(0xFF41454D), RoundedCornerShape(12.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(enabled = canOpenOrBook) {
                                if (hasBooked) {
                                    activeFullChatExpert = expert
                                    activeBookingData = bookedSessions[expert.id] ?: BookingData(
                                        fullName = "",
                                        phoneNumber = "",
                                        birthDate = "",
                                        birthTime = "",
                                        gender = ""
                                    )
                                } else {
                                    formName = ""
                                    formPhone = ""
                                    formDob = ""
                                    formTime = ""
                                    formGender = null
                                    nameError = null
                                    dobError = null
                                    timeError = null
                                    genderError = null
                                    formError = null
                                    bookingExpert = expert
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("book_consultant_${expert.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    hasBooked -> Icons.Default.ChatBubbleOutline
                                    !canOpenOrBook || !user.isPremium -> Icons.Default.Lock
                                    else -> Icons.Default.CalendarToday
                                },
                                contentDescription = null,
                                tint = if (canOpenOrBook) Color.White else Color(0xFF94A3B8),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    hasBooked -> "Open Active Consultation"
                                    user.isPremium -> "Book 1-on-1 Consultation (Free VIP)"
                                    isCurrentlyActive -> "Unlock & Book (₹${expert.pricingPerSession})"
                                    else -> "Chat Locked (Available ${expert.availableTimings})"
                                },
                                color = if (canOpenOrBook) Color.White else Color(0xFF94A3B8),
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        InlineAdaptiveBanner(
            isAdFreeOrPremium = user.isAdFree || user.isPremium,
            screenId = "consultants",
            testTag = "consultants_ad_banner"
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    // 3. BOOKING MODAL (Full Name, Phone, DOB, Time, Gender)
    if (bookingExpert != null) {
        val expert = bookingExpert!!
        Dialog(
            onDismissRequest = { bookingExpert = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF101722))
                        .border(1.dp, Color(0xFF41454D), RoundedCornerShape(20.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp)
                        .testTag("booking_consultation_modal"),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Book 1-on-1 Consultation",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontSerif
                            )
                            Text(
                                text = "with ${expert.name}",
                                color = Color(0xFF94A3B8),
                                fontSize = 16.sp
                            )
                        }

                        IconButton(
                            onClick = { bookingExpert = null },
                            modifier = Modifier.testTag("close_booking_modal_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                        }
                    }

                    // Fee & Window summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .border(1.dp, Color(0xFF41454D), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Consultation Window", color = Color(0xFF64748B), fontSize = 14.sp)
                                Text("15 Minutes Dedicated Chat", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Session Fee", color = Color(0xFF64748B), fontSize = 14.sp)
                                Text(
                                    text = if (user.isPremium) "FREE (VIP)" else "₹${expert.pricingPerSession}",
                                    color = if (user.isPremium) AstroSuccess else Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (formError != null) {
                        Text(
                            text = formError!!,
                            color = Color(0xFFFCA5A5),
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // Form Inputs (Universal blank start + interactive calendar/clock pickers)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = formName,
                                onValueChange = {
                                    formName = it
                                    if (it.isNotBlank()) nameError = null
                                    formError = null
                                },
                                label = { Text("Full Name *") },
                                placeholder = { Text("Enter your full name", color = Color(0xFF64748B)) },
                                isError = nameError != null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("booking_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = AstroPrimary,
                                    unfocusedBorderColor = Color(0xFF41454D),
                                    errorBorderColor = AstroDanger
                                )
                            )
                            if (nameError != null) {
                                Text(
                                    text = nameError!!,
                                    color = AstroDanger,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("booking_name_error")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = formPhone,
                            onValueChange = { formPhone = it },
                            label = { Text("Mobile Number (Optional)") },
                            placeholder = { Text("Optional", color = Color(0xFF64748B)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = AstroPrimary,
                                unfocusedBorderColor = Color(0xFF41454D)
                            )
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val sideBySidePickers = maxWidth >= 520.dp
                            if (sideBySidePickers) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        M3BirthDateField(
                                            label = "Date of Birth *",
                                            isoDate = formDob,
                                            onDateSelected = {
                                                formDob = it
                                                dobError = null
                                                formError = null
                                            },
                                            accentColor = AstroPrimary,
                                            errorMessage = dobError,
                                            testTag = "booking_dob_input",
                                            placeholder = "Select Date of Birth"
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        M3BirthTimeField(
                                            label = "Birth Time *",
                                            hhMm = formTime,
                                            onTimeSelected = {
                                                formTime = it
                                                timeError = null
                                                formError = null
                                            },
                                            accentColor = AstroPrimary,
                                            errorMessage = timeError,
                                            testTag = "booking_time_input",
                                            placeholder = "Select Birth Time"
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    M3BirthDateField(
                                        label = "Date of Birth *",
                                        isoDate = formDob,
                                        onDateSelected = {
                                            formDob = it
                                            dobError = null
                                            formError = null
                                        },
                                        accentColor = AstroPrimary,
                                        errorMessage = dobError,
                                        testTag = "booking_dob_input",
                                        placeholder = "Select Date of Birth"
                                    )
                                    M3BirthTimeField(
                                        label = "Birth Time *",
                                        hhMm = formTime,
                                        onTimeSelected = {
                                            formTime = it
                                            timeError = null
                                            formError = null
                                        },
                                        accentColor = AstroPrimary,
                                        errorMessage = timeError,
                                        testTag = "booking_time_input",
                                        placeholder = "Select Birth Time"
                                    )
                                }
                            }
                        }

                        // Gender Selection (unselected by default, explicit choice required)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Gender *",
                                color = AstroTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Male", "Female", "Other").forEach { g ->
                                    val selected = formGender?.equals(g, ignoreCase = true) == true
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) AstroPrimary else Color(0xFF1E212D))
                                            .border(
                                                1.dp,
                                                when {
                                                    selected -> AstroPrimary
                                                    genderError != null -> AstroDanger
                                                    else -> Color(0xFF41454D)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                formGender = g
                                                genderError = null
                                                formError = null
                                            }
                                            .padding(vertical = 10.dp)
                                            .testTag("booking_gender_${g.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = g,
                                            color = if (selected) Color.White else Color(0xFF94A3B8),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (genderError != null) {
                                Text(
                                    text = genderError!!,
                                    color = AstroDanger,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("booking_gender_error")
                                )
                            }
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { bookingExpert = null },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cancel_booking_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFCBD5E1)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF41454D))
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val cleanName = formName.trim()
                                val cleanDob = formDob.trim()
                                val cleanTime = formTime.trim()
                                val selectedGender = formGender?.trim()?.takeIf { it.isNotEmpty() }

                                val nextNameErr = if (cleanName.isBlank()) "Please enter your full name." else null
                                val nextDobErr = when {
                                    cleanDob.isBlank() -> "Please select your date of birth."
                                    isFutureIsoDate(cleanDob) -> "Date of birth cannot be in the future."
                                    else -> null
                                }
                                val nextTimeErr = if (cleanTime.isBlank()) "Please select your birth time." else null
                                val nextGenderErr = if (selectedGender == null) "Please select an option." else null

                                nameError = nextNameErr
                                dobError = nextDobErr
                                timeError = nextTimeErr
                                genderError = nextGenderErr

                                if (nextNameErr != null || nextDobErr != null || nextTimeErr != null || nextGenderErr != null) {
                                    formError = "Please complete all required consultation details."
                                    return@Button
                                }
                                formError = null

                                val booking = BookingData(
                                    fullName = cleanName,
                                    phoneNumber = formPhone.trim(),
                                    birthDate = cleanDob,
                                    birthTime = cleanTime,
                                    gender = selectedGender!!
                                )

                                if (user.isPremium || purchasedConsultants.contains(expert.id)) {
                                    bookedSessions[expert.id] = booking
                                    if (!sessionExpiries.containsKey(expert.id) || (sessionExpiries[expert.id] ?: 0L) <= System.currentTimeMillis()) {
                                        sessionExpiries[expert.id] = System.currentTimeMillis() + 900_000L
                                    }
                                    persistBookings()
                                    bookingExpert = null
                                    activeBookingData = booking
                                    activeFullChatExpert = expert
                                } else {
                                    if (activity != null) {
                                        isProcessingBilling = true
                                        billingManager.launchConsultantPurchase(activity, expert.id) { success, msg ->
                                            isProcessingBilling = false
                                            if (success) {
                                                bookedSessions[expert.id] = booking
                                                sessionExpiries[expert.id] = System.currentTimeMillis() + 900_000L
                                                persistBookings()
                                                bookingExpert = null
                                                activeBookingData = booking
                                                activeFullChatExpert = expert
                                            } else {
                                                formError = msg
                                            }
                                        }
                                    } else {
                                        formError = "Google Play Billing requires an active Android Activity to complete checkout."
                                    }
                                }
                            },
                            enabled = !isProcessingBilling,
                            modifier = Modifier
                                .weight(1.5f)
                                .heightIn(min = 48.dp)
                                .testTag("confirm_booking_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary)
                        ) {
                            if (isProcessingBilling) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Connecting Play Store...")
                            } else {
                                Text(
                                    if (user.isPremium) "Start Consultation (Free)"
                                    else "Confirm & Pay ₹${expert.pricingPerSession}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. DEDICATED 15-MINUTE CONSULTATION ROOM DIALOG
    if (activeFullChatExpert != null && activeBookingData != null) {
        val expert = activeFullChatExpert!!
        val booking = activeBookingData!!

        val initialRemaining = remember(expert.id) {
            val exp = sessionExpiries[expert.id]
            if (exp != null && exp > System.currentTimeMillis()) {
                ((exp - System.currentTimeMillis()) / 1000L).toInt().coerceIn(1, 900)
            } else {
                sessionExpiries[expert.id] = System.currentTimeMillis() + 900_000L
                persistBookings()
                900
            }
        }

        Dialog(
            onDismissRequest = {
                activeFullChatExpert = null
                activeBookingData = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val roomScope = rememberCoroutineScope()
            var remainingSeconds by remember(expert.id) { mutableIntStateOf(initialRemaining) }
            var isTimerRunning by remember { mutableStateOf(true) }
            var showVoiceModal by remember { mutableStateOf(false) }

            // Countdown timer synchronized with persisted expiry
            LaunchedEffect(isTimerRunning, expert.id) {
                while (isTimerRunning && remainingSeconds > 0) {
                    delay(1000L)
                    remainingSeconds -= 1
                }
            }

            val formattedTimer = remember(remainingSeconds) {
                val m = remainingSeconds / 60
                val s = remainingSeconds % 60
                String.format(Locale.US, "%02d:%02d", m, s)
            }

            val storageScopeId = remember(isAuthenticated, user.id) {
                if (isAuthenticated && user.id.isNotBlank()) user.id else "guest_ephemeral"
            }
            val transcriptKey = remember(storageScopeId, expert.id) {
                "astronex_consult_chat_${storageScopeId}_${expert.id}"
            }
            val cloudSessionId = remember(expert.id) { "consult_${expert.id}" }

            fun parseConsultMessages(rawChat: String?): List<ConsultantChatMessage> {
                if (rawChat.isNullOrBlank()) return emptyList()
                return try {
                    val arr = JSONArray(rawChat)
                    buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            add(
                                ConsultantChatMessage(
                                    id = o.optString("id", "m_$i"),
                                    sender = o.optString("sender", expert.name),
                                    text = o.optString("text", ""),
                                    timestamp = o.optString("timestamp", "Earlier"),
                                    isUser = o.optBoolean("isUser", false)
                                )
                            )
                        }
                    }
                } catch (_: Exception) {
                    emptyList()
                }
            }

            fun serializeConsultMessages(list: List<ConsultantChatMessage>): String {
                val arr = JSONArray()
                list.takeLast(40).forEach { m ->
                    arr.put(JSONObject().apply {
                        put("id", m.id)
                        put("sender", m.sender)
                        put("text", m.text)
                        put("timestamp", m.timestamp)
                        put("isUser", m.isUser)
                    })
                }
                return arr.toString()
            }

            val messages = remember(expert.id, storageScopeId, isAuthenticated) {
                val list = mutableStateListOf<ConsultantChatMessage>()
                if (isAuthenticated) {
                    list.addAll(parseConsultMessages(prefs.getString(transcriptKey, null)))
                }
                if (list.isEmpty()) {
                    list.add(
                        ConsultantChatMessage(
                            id = "welcome",
                            sender = expert.name,
                            text = "Namaste ${booking.fullName}. I have analyzed your birth chart (Lagna: ${asc.sign}, Moon: ${moon?.sign ?: "Taurus"}). I am ready to guide you on your personal queries. What would you like to explore today?",
                            timestamp = "Just now",
                            isUser = false
                        )
                    )
                }
                list
            }

            var currentInput by remember { mutableStateOf("") }
            var isGenerating by remember { mutableStateOf(false) }
            var activeConsultJob by remember(expert.id) { mutableStateOf<Job?>(null) }
            var consultError by remember(expert.id) { mutableStateOf<String?>(null) }
            var lastFailedQuery by remember(expert.id) { mutableStateOf<String?>(null) }

            DisposableEffect(expert.id) {
                onDispose {
                    activeConsultJob?.cancel()
                }
            }

            LaunchedEffect(expert.id, user.id, isAuthenticated) {
                if (!isAuthenticated) return@LaunchedEffect
                val signedInUid = FirebaseRepository.currentSignedInUidOrNull(context)
                if (signedInUid != null && signedInUid == user.id) {
                    val docs = FirebaseRepository.loadChatSessions(context, sessionType = "consultant_chat")
                        .getOrNull().orEmpty()
                    val matching = docs.firstOrNull { it.id == cloudSessionId || it.specialistId == expert.id }
                    val cloudList = parseConsultMessages(matching?.messagesJson)
                    if (cloudList.size > messages.size && activeConsultJob?.isActive != true) {
                        messages.clear()
                        messages.addAll(cloudList)
                        prefs.edit().putString(transcriptKey, serializeConsultMessages(cloudList)).apply()
                    }
                }
            }

            fun saveTranscript() {
                if (!isAuthenticated) return
                val payload = serializeConsultMessages(messages)
                prefs.edit().putString(transcriptKey, payload).apply()
                val signedInUid = FirebaseRepository.currentSignedInUidOrNull(context)
                if (signedInUid != null && signedInUid == user.id && messages.any { it.isUser }) {
                    val count = messages.size
                    roomScope.launch {
                        FirebaseRepository.saveChatSession(
                            context = context,
                            sessionId = cloudSessionId,
                            sessionType = "consultant_chat",
                            specialistId = expert.id,
                            title = "Consultation with ${expert.name}",
                            messagesJson = payload,
                            messageCount = count
                        )
                        onChatSaved?.invoke()
                    }
                }
            }

            fun stopConsultGeneration() {
                activeConsultJob?.cancel()
                activeConsultJob = null
                isGenerating = false
                val last = messages.lastOrNull()
                if (last != null && !last.isUser && last.text.isBlank()) {
                    messages.removeAt(messages.lastIndex)
                }
                saveTranscript()
            }

            fun sendConsultQuery(rawQuery: String, appendUserMessage: Boolean = true) {
                if (isGenerating || activeConsultJob?.isActive == true) return
                val q = rawQuery.trim()
                if (q.isEmpty()) return
                if (q.length > AstrologyPromptBuilder.MAX_USER_MESSAGE_CHARS) {
                    consultError = "Please keep each question under ${AstrologyPromptBuilder.MAX_USER_MESSAGE_CHARS} characters."
                    return
                }

                if (appendUserMessage) {
                    currentInput = ""
                    messages.add(
                        ConsultantChatMessage(
                            id = "user-${System.currentTimeMillis()}",
                            sender = booking.fullName,
                            text = q,
                            timestamp = "Just now",
                            isUser = true
                        )
                    )
                }
                consultError = null
                lastFailedQuery = null
                isGenerating = true
                saveTranscript()

                val assistantMsgId = "expert-${System.currentTimeMillis()}"
                activeConsultJob = roomScope.launch {
                    try {
                        val (profileDto, chartDto) = ApiClient.buildRequestContext(activeProfile, natalChart)
                        val history = messages.takeLast(14).map { m ->
                            ChatMessageDTO(
                                role = if (m.isUser) "user" else "assistant",
                                content = m.text
                            )
                        }
                        val request = AICompletionRequest(
                            messages = history,
                            userLanguage = currentLanguage.code,
                            useAstrologyContext = true,
                            specialistId = expert.fallbackSpecialtyId,
                            specialistName = expert.name,
                            specialistSystemPrompt = "You are ${expert.name}, ${expert.title}. ${expert.bio}",
                            intent = "CONSULTANT_CHAT",
                            highThinkingEnabled = true,
                            activeProfile = profileDto,
                            natalChart = chartDto,
                            expertId = expert.id
                        )

                        var streamedLive = false
                        val streamBuffer = StringBuilder()
                        val apiResp = ApiClient.streamAIChat(
                            request = request,
                            verifiedProfile = activeProfile,
                            verifiedChart = natalChart
                        ) { token ->
                            if (!streamedLive) {
                                streamedLive = true
                                isGenerating = false
                                messages.add(
                                    ConsultantChatMessage(
                                        id = assistantMsgId,
                                        sender = expert.name,
                                        text = token,
                                        timestamp = "Just now",
                                        isUser = false
                                    )
                                )
                            }
                            streamBuffer.append(token)
                            val idx = messages.indexOfFirst { it.id == assistantMsgId }
                            if (idx != -1) {
                                messages[idx] = messages[idx].copy(text = streamBuffer.toString())
                            }
                        }

                        if (!streamedLive) {
                            val reply = apiResp?.message?.takeIf { it.isNotBlank() }
                                ?: throw IllegalStateException("No response received from Gemini AI.")
                            isGenerating = false
                            messages.add(
                                ConsultantChatMessage(
                                    id = assistantMsgId,
                                    sender = expert.name,
                                    text = reply,
                                    timestamp = "Just now",
                                    isUser = false
                                )
                            )
                        }
                        saveTranscript()
                    } catch (e: CancellationException) {
                        val emptyIdx = messages.indexOfFirst { it.id == assistantMsgId && it.text.isBlank() }
                        if (emptyIdx != -1) {
                            messages.removeAt(emptyIdx)
                        }
                        throw e
                    } catch (e: Exception) {
                        val emptyIdx = messages.indexOfFirst { it.id == assistantMsgId && it.text.isBlank() }
                        if (emptyIdx != -1) {
                            messages.removeAt(emptyIdx)
                        }
                        lastFailedQuery = q
                        consultError = e.message?.takeIf { it.isNotBlank() }
                            ?: "Unable to reach ${expert.name}. Tap Retry."
                    } finally {
                        isGenerating = false
                        activeConsultJob = null
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090A0F))
                    .padding(horizontal = 12.dp, vertical = 18.dp)
                    .testTag("consultation_room_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131418))
                        .border(1.dp, Color(0xFF41454D), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Room Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(expert.avatarColor.copy(alpha = 0.2f))
                                    .border(1.5.dp, expert.avatarColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = expert.name.take(2).uppercase(),
                                    color = expert.avatarColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = expert.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AstroSuccess)
                                    )
                                    Text(
                                        text = "1-on-1 Session",
                                        color = AstroSuccess,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Voice Call, Timer Badge & End Call Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AstroPrimary.copy(alpha = 0.16f))
                                    .border(1.dp, AstroPrimary, RoundedCornerShape(8.dp))
                                    .clickable { showVoiceModal = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("start_voice_call_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = AstroPrimary, modifier = Modifier.size(13.dp))
                                    Text("Voice", color = AstroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E212D))
                                    .border(1.dp, if (remainingSeconds < 120) Color(0xFFEF4444) else AstroPrimary, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 6.dp)
                                    .testTag("consultation_timer_badge")
                            ) {
                                Text(
                                    text = formattedTimer,
                                    color = if (remainingSeconds < 120) Color(0xFFEF4444) else Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                    .clickable {
                                        activeFullChatExpert = null
                                        activeBookingData = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("close_consultation_room_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("End", color = Color(0xFFEF4444), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    // Quick suggestion topics
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Career timing", "Kundli doshas", "Gemstone guidance", "Marriage prospects").forEach { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF1E212D))
                                    .clickable { currentInput = prompt }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(prompt, color = Color(0xFFCBD5E1), fontSize = 14.sp, maxLines = 1)
                            }
                        }
                    }

                    // Message Transcript Area
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        messages.forEach { msg ->
                            val isUser = msg.isUser
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isUser) AstroPrimary.copy(alpha = 0.2f) else Color(0xFF101722))
                                        .border(
                                            1.dp,
                                            if (isUser) AstroPrimary.copy(alpha = 0.4f) else Color(0xFF41454D),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = msg.sender,
                                            color = if (isUser) AstroPrimary else expert.avatarColor,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isUser) {
                                            Text(
                                                text = msg.text,
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                lineHeight = 22.sp
                                            )
                                        } else {
                                            AstroMarkdownText(
                                                text = msg.text,
                                                accentColor = expert.avatarColor,
                                                bodyFontSize = 12.5.sp,
                                                bodyLineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isGenerating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(color = expert.avatarColor, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                Text("${expert.name} is consulting your chart...", color = Color(0xFF94A3B8), fontSize = 14.sp)
                            }
                        }
                    }

                    if (consultError != null || lastFailedQuery != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x26EF4444))
                                .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                                .testTag("consult_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = consultError ?: "Delivery interrupted. Tap Retry.",
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                if (lastFailedQuery != null) {
                                    Button(
                                        onClick = {
                                            lastFailedQuery?.let { failed ->
                                                val alreadyLast = messages.lastOrNull()?.let { it.isUser && it.text == failed } == true
                                                sendConsultQuery(failed, appendUserMessage = !alreadyLast)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.testTag("consult_retry_button")
                                    ) {
                                        Text("Retry", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Transition to AI follow up button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E212D))
                            .clickable {
                                onAskAI("Consultation follow-up with ${expert.name} for ${booking.fullName}")
                                activeFullChatExpert = null
                                activeBookingData = null
                                onNavigateTab(NavTab.AI)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Transition to AI Follow-up",
                            color = AstroPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Input Box
                    val isBusy = isGenerating || activeConsultJob?.isActive == true
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = currentInput,
                            onValueChange = {
                                currentInput = it
                                if (consultError != null && lastFailedQuery == null) {
                                    consultError = null
                                }
                            },
                            placeholder = { Text("Ask ${expert.name} a question...", color = Color(0xFF64748B), fontSize = 16.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("consultation_message_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = expert.avatarColor,
                                unfocusedBorderColor = Color(0xFF41454D)
                            ),
                            maxLines = 2
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isBusy -> Color(0xFFEF4444)
                                        currentInput.isNotBlank() -> AstroPrimary
                                        else -> Color(0xFF1E212D)
                                    }
                                )
                                .clickable(enabled = isBusy || currentInput.isNotBlank()) {
                                    if (isBusy) {
                                        stopConsultGeneration()
                                    } else {
                                        sendConsultQuery(currentInput)
                                    }
                                }
                                .padding(12.dp)
                                .testTag("consultation_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBusy) Icons.Default.Stop else Icons.Default.Send,
                                contentDescription = if (isBusy) "Stop" else "Send",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (showVoiceModal) {
                    VoiceCallModal(
                        expert = expert,
                        booking = booking,
                        activeProfile = activeProfile,
                        natalChart = natalChart,
                        userLanguage = currentLanguage,
                        formattedTimer = formattedTimer,
                        isPaused = !isTimerRunning,
                        onTogglePause = { isTimerRunning = !isTimerRunning },
                        onTranscriptTurn = { userSpeech, expertReply ->
                            messages.add(
                                ConsultantChatMessage(
                                    id = "voice-user-${System.currentTimeMillis()}",
                                    sender = booking.fullName,
                                    text = userSpeech,
                                    timestamp = "Voice",
                                    isUser = true
                                )
                            )
                            messages.add(
                                ConsultantChatMessage(
                                    id = "voice-expert-${System.currentTimeMillis()}",
                                    sender = expert.name,
                                    text = expertReply,
                                    timestamp = "Voice",
                                    isUser = false
                                )
                            )
                            saveTranscript()
                        },
                        onEndCall = { showVoiceModal = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceCallModal(
    expert: ExpertAstrologer,
    booking: BookingData,
    activeProfile: BirthProfile,
    natalChart: NatalChart,
    userLanguage: LanguageCode = LanguageCode.EN,
    formattedTimer: String,
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    onTranscriptTurn: (String, String) -> Unit,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(true) }
    var isListening by remember { mutableStateOf(false) }
    var lastSpokenText by remember { mutableStateOf("Tap microphone to speak your question to ${expert.name}.") }
    var voiceStatus by remember { mutableStateOf("Ready for Vedic Voice Consultation") }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    var textToSpeech by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val tts = try {
            TextToSpeech(context) { status ->
                isTtsReady = (status == TextToSpeech.SUCCESS)
            }
        } catch (_: Throwable) {
            null
        }
        textToSpeech = tts
        onDispose {
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (_: Throwable) {
            }
        }
    }

    val voiceScope = rememberCoroutineScope()
    var activeVoiceJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            activeVoiceJob?.cancel()
        }
    }

    fun speakOut(rawText: String) {
        if (!isSpeakerOn || !isTtsReady) return
        val clean = rawText
            .replace(Regex("[#*`_~]"), "")
            .replace(Regex("\\s+"), " ")
            .take(500)
        try {
            val ttsLocale = when (userLanguage) {
                LanguageCode.EN, LanguageCode.HINGLISH -> Locale("en", "IN")
                else -> Locale(userLanguage.code, "IN")
            }
            textToSpeech?.language = ttsLocale
            textToSpeech?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "astro_voice_${System.currentTimeMillis()}")
        } catch (_: Throwable) {
        }
    }

    fun handleSpokenQuery(spoken: String) {
        val cleanSpoken = spoken.trim()
        if (cleanSpoken.isEmpty()) return
        activeVoiceJob?.cancel()
        lastSpokenText = cleanSpoken
        voiceStatus = "Consulting ${expert.name}..."
        activeVoiceJob = voiceScope.launch {
            try {
                val (profileDto, chartDto) = ApiClient.buildRequestContext(activeProfile, natalChart)
                val streamBuffer = StringBuilder()
                val request = AICompletionRequest(
                    messages = listOf(ChatMessageDTO(role = "user", content = cleanSpoken)),
                    userLanguage = userLanguage.code,
                    useAstrologyContext = true,
                    specialistId = expert.fallbackSpecialtyId,
                    specialistName = expert.name,
                    specialistSystemPrompt = "You are ${expert.name}, ${expert.title}. Respond concisely for voice playback.",
                    intent = "VOICE_CONSULTATION",
                    activeProfile = profileDto,
                    natalChart = chartDto,
                    expertId = expert.id
                )
                val apiResp = ApiClient.streamAIChat(
                    request = request,
                    verifiedProfile = activeProfile,
                    verifiedChart = natalChart
                ) { token ->
                    streamBuffer.append(token)
                    lastSpokenText = streamBuffer.toString()
                }
                val reply = streamBuffer.toString().takeIf { it.isNotBlank() }
                    ?: apiResp?.message?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("No response received from Gemini AI.")
                lastSpokenText = reply
                onTranscriptTurn(cleanSpoken, reply)
                voiceStatus = "${expert.name} Speaking..."
                speakOut(reply)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                voiceStatus = e.message?.takeIf { it.isNotBlank() }
                    ?: "Connection interrupted. Tap mic or topic to retry."
            } finally {
                activeVoiceJob = null
            }
        }
    }

    val speechRecognizer = remember(context) {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else null
        } catch (_: Throwable) {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            try {
                speechRecognizer?.destroy()
            } catch (_: Throwable) {
            }
        }
    }

    fun startListeningInternal() {
        if (isMuted || isPaused) return
        if (speechRecognizer == null) {
            voiceStatus = "Device SpeechRecognizer unavailable — ask a quick voice topic below"
            return
        }
        try {
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    voiceStatus = "Listening..."
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }
                override fun onError(error: Int) {
                    isListening = false
                    voiceStatus = "Tap mic to speak again (code $error)"
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        handleSpokenQuery(spoken)
                    } else {
                        voiceStatus = "No speech detected. Please try again."
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        lastSpokenText = partial
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            }
            speechRecognizer.startListening(intent)
        } catch (_: Throwable) {
            isListening = false
            voiceStatus = "Microphone engine unavailable"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            startListeningInternal()
        } else {
            voiceStatus = "Microphone permission denied. Enable mic in Settings or tap a topic below."
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_amp"
    )

    Dialog(
        onDismissRequest = onEndCall,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB070910))
                .padding(18.dp)
                .testTag("voice_call_modal"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF101722))
                    .border(1.5.dp, expert.avatarColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VOICE CONSULTATION",
                        color = expert.avatarColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "⏱ $formattedTimer",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(expert.avatarColor.copy(alpha = 0.2f))
                        .border(2.dp, expert.avatarColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = expert.name.take(2).uppercase(),
                        color = expert.avatarColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(expert.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(voiceStatus, color = AstroTextSecondary, fontSize = 16.sp)
                }

                // Animated Acoustic Waveform
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A0E16))
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val multipliers = listOf(0.4f, 0.7f, 1.0f, 0.55f, 0.9f, 0.65f, 1.0f, 0.5f, 0.8f, 0.45f)
                    multipliers.forEach { base ->
                        val activeFactor = if (isListening && !isMuted && !isPaused) wavePhase else 0.25f
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height((34f * base * activeFactor).coerceAtLeast(6f).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isMuted) Color(0xFF475569) else expert.avatarColor)
                        )
                    }
                }

                Text(
                    text = lastSpokenText,
                    color = Color(0xFFE2E8F0),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )

                // Voice Quick Topic Triggers (especially useful if SpeechRecognizer isn't present)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Career Dasha", "Marriage Outlook").forEach { topic ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E212D))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .clickable {
                                    handleSpokenQuery("Guide ${booking.fullName} on $topic")
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(topic, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Controls: Mic, Mute, Speaker, Pause, End
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            isMuted = !isMuted
                            if (isMuted) {
                                try {
                                    speechRecognizer?.stopListening()
                                } catch (_: Throwable) {
                                }
                                isListening = false
                                voiceStatus = "Microphone Muted"
                            } else {
                                voiceStatus = "Microphone Unmuted"
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isMuted) Color(0x33EF4444) else Color(0xFF1E212D))
                            .testTag("voice_mute_button")
                    ) {
                        Icon(
                            if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mute",
                            tint = if (isMuted) Color(0xFFF87171) else Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            if (!hasMicPermission) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else if (isListening) {
                                try {
                                    speechRecognizer?.stopListening()
                                } catch (_: Throwable) {
                                }
                                isListening = false
                            } else {
                                startListeningInternal()
                            }
                        },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (isListening) Color(0xFF10B981) else AstroPrimary)
                            .testTag("voice_speak_button")
                    ) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = "Speak Question",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            isSpeakerOn = !isSpeakerOn
                            if (!isSpeakerOn) {
                                try {
                                    textToSpeech?.stop()
                                } catch (_: Throwable) {
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isSpeakerOn) Color(0xFF1E212D) else Color(0x33F59E0B))
                            .testTag("voice_speaker_button")
                    ) {
                        Icon(
                            if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Speaker",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E212D))
                            .testTag("voice_pause_button")
                    ) {
                        Icon(
                            if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = "Pause/Resume",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onEndCall,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .testTag("end_voice_call_button")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White)
                    }
                }
            }
        }
    }
}
