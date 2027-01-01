package com.astronex.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.BuildConfig
import com.astronex.app.ads.AdsManager
import com.astronex.app.ads.InlineAdaptiveBanner
import com.astronex.app.api.AICompletionRequest
import com.astronex.app.api.ApiClient
import com.astronex.app.api.AstrologyPromptBuilder
import com.astronex.app.api.ChatMessageDTO
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.common.AstroMarkdownText
import com.astronex.app.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val timestamp: String,
    val isUser: Boolean,
    val suggestions: List<String> = emptyList()
)

data class StoredChatSession(
    val id: String,
    val title: String,
    val specialistId: String,
    val updatedAt: String,
    val messages: List<ChatMessage>
)

data class AstrologerMode(
    val id: String,
    val name: String,
    val title: String,
    val accentColor: Color,
    val systemPrompt: String,
    val quickPrompts: List<String>
)

val ASTROLOGER_MODES = listOf(
    AstrologerMode(
        id = "vedic-master",
        name = "Vedic Master Astrologer",
        title = "Comprehensive Janam Kundli, Life Purpose & Planetary Yogas",
        accentColor = Color(0xFF11A8EB),
        systemPrompt = "You are a master Vedic Astrologer trained in classical Parashari Jyotish. Analyze Janam Kundli, Lagna lord, Moon sign, and Vimshottari Mahadashas.",
        quickPrompts = listOf(
            "What are the strongest Dhana & Raj Yogas in my Janam Kundli?",
            "How does my current Mahadasha impact my upcoming 2-year timeline?",
            "What is my soul purpose based on my Atmakaraka and Lagna lord?"
        )
    ),
    AstrologerMode(
        id = "love-relationship",
        name = "Love & Marriage Astrologer",
        title = "Kundli Milan, 7th House Dynamics, Soulmate Timing & Doshas",
        accentColor = Color(0xFFEC4899),
        systemPrompt = "You are a relationship and synastry specialist. Analyze 7th house, Venus, Navamsha D9, and matrimonial compatibility.",
        quickPrompts = listOf(
            "When is my favorable marriage timing according to Venus & Jupiter transits?",
            "How do Mangal Dosha or 7th house aspects affect my compatibility?",
            "What qualities will my future spouse have based on Navamsa (D9)?"
        )
    ),
    AstrologerMode(
        id = "career-wealth",
        name = "Career & Wealth Astrologer",
        title = "10th House Karma, Business Venture Muhurats & Financial Growth",
        accentColor = Color(0xFFFBBF24),
        systemPrompt = "You are a career and financial astrology strategist. Analyze 10th house, Dasamsa D10, Dhana yogas, and business muhurats.",
        quickPrompts = listOf(
            "Should I pursue employment or independent business according to my 10th house?",
            "When is the optimal period for job change or financial investments?",
            "Which planetary periods trigger highest wealth accumulation?"
        )
    ),
    AstrologerMode(
        id = "dosha-remedy",
        name = "Dosha & Remedial Astrologer",
        title = "Sade Sati, Kaal Sarp Neutralization, Gemstones & Sacred Mantras",
        accentColor = Color(0xFF3B82F6),
        systemPrompt = "You are a Vedic remedial expert. Analyze Sade Sati, Manglik, Kaal Sarp, and prescribe gemstones, yantras, and mantras.",
        quickPrompts = listOf(
            "What specific remedies alleviate my current Saturn / Sade Sati phase?",
            "Which certified gemstone and sacred Beej mantra will fortify my Lagna lord?",
            "How can I harmonize Rahu-Ketu nodal karmic influences in my chart?"
        )
    )
)

private const val KEY_AI_SESSIONS = "astronex_ai_sessions_v1"
private const val KEY_AI_ACTIVE_SESSION = "astronex_ai_active_session_v1"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiChatScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    viewModel: AstroRashiViewModel,
    initialPrompt: String = ""
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val prefs = remember { context.getSharedPreferences(AstroRashiViewModel.PREFS_NAME, Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    val storageScopeId = remember(isAuthenticated, user.id) {
        if (isAuthenticated && user.id.isNotBlank()) user.id else "guest_ephemeral"
    }
    val sessionsPrefsKey = remember(storageScopeId) { "${KEY_AI_SESSIONS}_$storageScopeId" }
    val activeSessionPrefsKey = remember(storageScopeId) { "${KEY_AI_ACTIVE_SESSION}_$storageScopeId" }

    var queryText by remember { mutableStateOf(initialPrompt) }
    var selectedModeIndex by remember { mutableIntStateOf(0) }
    var highThinkingEnabled by remember { mutableStateOf(true) }
    var isThinking by remember { mutableStateOf(false) }
    var activeStreamJob by remember { mutableStateOf<Job?>(null) }
    var showHistoryDrawer by remember { mutableStateOf(false) }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }
    var lastErrorMessage by remember { mutableStateOf<String?>(null) }
    var copiedMsgId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val activeMode = ASTROLOGER_MODES[selectedModeIndex]

    val chart = remember(activeProfile) {
        AstrologyCalculator.calculateNatalChart(activeProfile, "sidereal")
    }
    val moon = remember(chart) { chart.planets.find { it.name.equals("Moon", ignoreCase = true) } }
    val dasha = remember(activeProfile, moon) {
        AstrologyCalculator.calculateVimshottariDasha(activeProfile.birthDate, moon?.fullDegree ?: 45.0)
    }

    // 15-minute consultation countdown timer for free / non-VIP users (persistent & active-usage only)
    val isFreeUser = !user.isPremium
    val isAdFreeOrPremium = user.isAdFree || user.isPremium
    val keyboardController = LocalSoftwareKeyboardController.current
    val timerSeconds by viewModel.aiChatTimerSeconds.collectAsState()
    val timerFormatted = remember(timerSeconds) {
        val m = timerSeconds / 60
        val s = timerSeconds % 60
        String.format(Locale.US, "%02d:%02d", m, s)
    }

    var showTimerExpiredDialog by remember { mutableStateOf(false) }
    var showSendInterstitialFallback by remember { mutableStateOf(false) }

    LaunchedEffect(isAdFreeOrPremium) {
        if (!isAdFreeOrPremium) {
            AdsManager.loadAiChatInterstitial(context)
        }
    }

    LaunchedEffect(isFreeUser) {
        if (isFreeUser && timerSeconds > 0) {
            viewModel.startAiChatTimer()
        }
    }

    DisposableEffect(Unit) {
        if (isFreeUser && timerSeconds > 0) {
            viewModel.startAiChatTimer()
        }
        onDispose {
            activeStreamJob?.cancel()
            viewModel.pauseAiChatTimer()
        }
    }

    val liveLanguage by viewModel.language.collectAsState()

    fun defaultWelcomeMessage(): ChatMessage {
        val greetingTarget = if (isAuthenticated && activeProfile.name.isNotBlank() && !activeProfile.name.equals("Guest Traveler", ignoreCase = true)) {
            " ${activeProfile.name}"
        } else {
            ""
        }
        return ChatMessage(
            id = "init_${System.currentTimeMillis()}",
            sender = "AstroRashi Oracle",
            text = "Namaste$greetingTarget. I am your AstroRashi Vedic Intelligence oracle, grounded in your **${chart.ascendant.sign} Ascendant**, **${moon?.sign} Moon sign**, and active **${dasha.currentMahadasha} Mahadasha**. How may I assist your journey today?",
            timestamp = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
            isUser = false
        )
    }

    fun deserializeMessagesJson(raw: String): List<ChatMessage> {
        return try {
            val msgArr = JSONArray(raw)
            val msgs = mutableListOf<ChatMessage>()
            for (j in 0 until msgArr.length()) {
                val m = msgArr.getJSONObject(j)
                val sugs = mutableListOf<String>()
                m.optJSONArray("suggestions")?.let { sa ->
                    for (k in 0 until sa.length()) sugs.add(sa.optString(k))
                }
                msgs.add(
                    ChatMessage(
                        id = m.optString("id"),
                        sender = m.optString("sender"),
                        text = m.optString("text"),
                        timestamp = m.optString("timestamp"),
                        isUser = m.optBoolean("isUser"),
                        suggestions = sugs.filter { it.isNotBlank() }
                    )
                )
            }
            msgs
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeMessagesJson(msgs: List<ChatMessage>): String {
        val msgArr = JSONArray()
        msgs.takeLast(50).forEach { msg ->
            msgArr.put(JSONObject().apply {
                put("id", msg.id)
                put("sender", msg.sender)
                put("text", msg.text)
                put("timestamp", msg.timestamp)
                put("isUser", msg.isUser)
                put("suggestions", JSONArray(msg.suggestions))
            })
        }
        return msgArr.toString()
    }

    fun loadStoredSessionsForScope(key: String): MutableList<StoredChatSession> {
        if (!isAuthenticated) return mutableListOf()
        val raw = prefs.getString(key, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<StoredChatSession>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val msgs = deserializeMessagesJson(obj.optJSONArray("messages")?.toString() ?: "[]")
                result.add(
                    StoredChatSession(
                        id = obj.optString("id"),
                        title = obj.optString("title", "Vedic Reading"),
                        specialistId = obj.optString("specialistId", "vedic-master"),
                        updatedAt = obj.optString("updatedAt", "Today"),
                        messages = msgs
                    )
                )
            }
            result
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    val storedSessions = remember(sessionsPrefsKey, isAuthenticated) {
        mutableStateListOf<StoredChatSession>().apply {
            if (isAuthenticated) {
                addAll(loadStoredSessionsForScope(sessionsPrefsKey))
            }
        }
    }

    var currentSessionId by remember(activeSessionPrefsKey, isAuthenticated) {
        mutableStateOf(
            if (isAuthenticated) {
                prefs.getString(activeSessionPrefsKey, null)
                    ?: "session_${System.currentTimeMillis()}"
            } else {
                "session_${System.currentTimeMillis()}"
            }
        )
    }

    val messages = remember(storageScopeId) {
        mutableStateListOf<ChatMessage>().apply {
            val existing = if (isAuthenticated) {
                storedSessions.find { it.id == currentSessionId }?.messages
            } else null
            if (!existing.isNullOrEmpty()) {
                addAll(existing)
            } else {
                add(defaultWelcomeMessage())
            }
        }
    }

    fun writeSessionsToLocalPrefs() {
        // Strict Guest Privacy: Never persist Guest chat history to SharedPreferences
        if (!isAuthenticated) return
        val root = JSONArray()
        storedSessions.forEach { session ->
            val msgArr = JSONArray(serializeMessagesJson(session.messages))
            root.put(JSONObject().apply {
                put("id", session.id)
                put("title", session.title)
                put("specialistId", session.specialistId)
                put("updatedAt", session.updatedAt)
                put("messages", msgArr)
            })
        }
        prefs.edit()
            .putString(sessionsPrefsKey, root.toString())
            .putString(activeSessionPrefsKey, currentSessionId)
            .apply()
    }

    fun persistCurrentSession(syncToCloud: Boolean = true) {
        val firstUserQuery = messages.firstOrNull { it.isUser }?.text
        val title = firstUserQuery?.take(44)?.ifBlank { null }
            ?: "${activeMode.name} Session"
        val updatedSession = StoredChatSession(
            id = currentSessionId,
            title = title,
            specialistId = activeMode.id,
            updatedAt = SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date()),
            messages = messages.toList()
        )
        val idx = storedSessions.indexOfFirst { it.id == currentSessionId }
        if (idx >= 0) {
            storedSessions[idx] = updatedSession
        } else {
            storedSessions.add(0, updatedSession)
        }
        if (storedSessions.size > 20) {
            while (storedSessions.size > 20) storedSessions.removeAt(storedSessions.lastIndex)
        }
        if (!isAuthenticated) return
        writeSessionsToLocalPrefs()

        val signedInUid = FirebaseRepository.currentSignedInUidOrNull(context)
        if (syncToCloud && signedInUid != null && signedInUid == user.id && messages.any { it.isUser }) {
            val payloadJson = serializeMessagesJson(updatedSession.messages)
            val count = updatedSession.messages.size
            coroutineScope.launch {
                FirebaseRepository.saveChatSession(
                    context = context,
                    sessionId = updatedSession.id,
                    sessionType = "ai_chat",
                    specialistId = updatedSession.specialistId,
                    title = updatedSession.title,
                    messagesJson = payloadJson,
                    messageCount = count
                )
                viewModel.refreshChatSessionsHistory(context)
            }
        }
    }

    // Hydrate saved AI chat sessions from Firestore only when authenticated
    LaunchedEffect(isAuthenticated, user.id) {
        if (!isAuthenticated) return@LaunchedEffect
        val signedInUid = FirebaseRepository.currentSignedInUidOrNull(context)
        if (signedInUid != null && signedInUid == user.id) {
            val cloudResult = FirebaseRepository.loadChatSessions(context, sessionType = "ai_chat")
            val cloudDocs = cloudResult.getOrNull().orEmpty()
            if (cloudDocs.isNotEmpty()) {
                val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
                var merged = false
                cloudDocs.forEach { doc ->
                    val parsedMsgs = deserializeMessagesJson(doc.messagesJson)
                    if (parsedMsgs.isNotEmpty()) {
                        val docId = doc.id.ifBlank { "session_${doc.updatedAt?.seconds ?: System.currentTimeMillis()}" }
                        val existingIdx = storedSessions.indexOfFirst { it.id == docId }
                        val cloudSession = StoredChatSession(
                            id = docId,
                            title = doc.title.ifBlank { "Vedic Reading" },
                            specialistId = doc.specialistId.ifBlank { "vedic-master" },
                            updatedAt = doc.updatedAt?.toDate()?.let { fmt.format(it) } ?: "Synced",
                            messages = parsedMsgs
                        )
                        if (existingIdx == -1) {
                            storedSessions.add(cloudSession)
                            merged = true
                        } else if (parsedMsgs.size > storedSessions[existingIdx].messages.size) {
                            storedSessions[existingIdx] = cloudSession
                            if (docId == currentSessionId && activeStreamJob?.isActive != true) {
                                messages.clear()
                                messages.addAll(parsedMsgs)
                            }
                            merged = true
                        }
                    }
                }
                if (merged) {
                    writeSessionsToLocalPrefs()
                }
            }
        }
    }

    fun startNewSession() {
        activeStreamJob?.cancel()
        activeStreamJob = null
        isThinking = false
        lastFailedPrompt = null
        lastErrorMessage = null
        currentSessionId = "session_${System.currentTimeMillis()}"
        messages.clear()
        messages.add(defaultWelcomeMessage())
        persistCurrentSession(syncToCloud = false)
    }

    fun stopGeneration() {
        activeStreamJob?.cancel()
        activeStreamJob = null
        isThinking = false
        val last = messages.lastOrNull()
        if (last != null && !last.isUser && last.text.isBlank()) {
            messages.removeAt(messages.lastIndex)
        }
        persistCurrentSession()
    }

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank() && queryText.isBlank()) {
            queryText = initialPrompt
        }
    }

    fun handleSend(
        textToSend: String,
        appendUserMessage: Boolean = true,
        replaceLastAssistant: Boolean = false,
        triggerSendInterstitial: Boolean = false
    ) {
        if (isFreeUser && timerSeconds <= 0) {
            showTimerExpiredDialog = true
            return
        }
        if (isThinking || activeStreamJob?.isActive == true) return
        val promptToSend = textToSend.trim()
        if (promptToSend.isEmpty()) return

        if (promptToSend.length > AstrologyPromptBuilder.MAX_USER_MESSAGE_CHARS) {
            lastErrorMessage = "Please keep your question under ${AstrologyPromptBuilder.MAX_USER_MESSAGE_CHARS} characters."
            return
        }

        if (replaceLastAssistant) {
            val lastIdx = messages.lastIndex
            if (lastIdx >= 0 && !messages[lastIdx].isUser) {
                messages.removeAt(lastIdx)
            }
        }

        if (appendUserMessage && !replaceLastAssistant) {
            val nowTime = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            val userMsg = ChatMessage(
                id = "msg_user_${System.currentTimeMillis()}",
                sender = "You",
                text = promptToSend,
                timestamp = nowTime,
                isUser = true
            )
            messages.add(userMsg)
            queryText = ""
        }

        lastFailedPrompt = null
        lastErrorMessage = null
        isThinking = true
        persistCurrentSession()

        if (triggerSendInterstitial && (!isAuthenticated || !user.isPremium) && !isAdFreeOrPremium) {
            keyboardController?.hide()
            AdsManager.showAiChatSendInterstitial(
                context = context,
                isAdFreeOrPremium = isAdFreeOrPremium,
                screenId = "ai",
                onShowFallbackOverlay = { showSendInterstitialFallback = true }
            )
        }

        val assistantMsgId = "msg_ai_${System.currentTimeMillis()}"
        activeStreamJob = coroutineScope.launch {
            try {
                val historyDTOs = messages.map { m ->
                    ChatMessageDTO(
                        role = if (m.isUser) "user" else "assistant",
                        content = m.text
                    )
                }
                val (profileDto, chartDto) = ApiClient.buildRequestContext(activeProfile, chart)

                val request = AICompletionRequest(
                    messages = historyDTOs,
                    userLanguage = liveLanguage.code,
                    useAstrologyContext = true,
                    specialistId = activeMode.id,
                    specialistName = activeMode.name,
                    specialistSystemPrompt = activeMode.systemPrompt,
                    intent = "SPECIALIST_CHAT",
                    highThinkingEnabled = highThinkingEnabled,
                    activeProfile = profileDto,
                    natalChart = chartDto
                )

                var streamedLive = false
                val streamBuffer = StringBuilder()
                val apiResponse = ApiClient.streamAIChat(
                    request = request,
                    verifiedProfile = activeProfile,
                    verifiedChart = chart
                ) { token ->
                    if (!streamedLive) {
                        streamedLive = true
                        isThinking = false
                        messages.add(
                            ChatMessage(
                                id = assistantMsgId,
                                sender = activeMode.name,
                                text = token,
                                timestamp = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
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

                val responseText = apiResponse?.message
                val suggestionsList = apiResponse?.suggestions ?: emptyList()

                if (streamedLive) {
                    val idx = messages.indexOfFirst { it.id == assistantMsgId }
                    if (idx != -1 && suggestionsList.isNotEmpty()) {
                        messages[idx] = messages[idx].copy(suggestions = suggestionsList)
                    }
                    persistCurrentSession()
                } else if (!responseText.isNullOrBlank()) {
                    isThinking = false
                    messages.add(
                        ChatMessage(
                            id = assistantMsgId,
                            sender = activeMode.name,
                            text = responseText,
                            timestamp = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
                            isUser = false,
                            suggestions = suggestionsList
                        )
                    )
                    persistCurrentSession()
                } else {
                    throw IllegalStateException("No response received from Gemini AI.")
                }
            } catch (e: CancellationException) {
                val emptyPlaceholderIdx = messages.indexOfFirst { it.id == assistantMsgId && it.text.isBlank() }
                if (emptyPlaceholderIdx != -1) {
                    messages.removeAt(emptyPlaceholderIdx)
                }
                throw e
            } catch (e: Exception) {
                val partialIdx = messages.indexOfFirst { it.id == assistantMsgId }
                if (partialIdx != -1 && messages[partialIdx].text.isBlank()) {
                    messages.removeAt(partialIdx)
                }
                lastFailedPrompt = promptToSend
                lastErrorMessage = e.message?.takeIf { it.isNotBlank() }
                    ?: "Delivery interrupted. Tap Retry to ask again."
            } finally {
                isThinking = false
                activeStreamJob = null
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("ai_chat_screen")
    ) {
        val isKeyboardTight = maxHeight < 360.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Header: History Button, Specialist Mode, High-Thinking Toggle & Session Timer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0F1018))
                    .border(1.dp, activeMode.accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = if (isKeyboardTight) 6.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (isKeyboardTight) 4.dp else 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(activeMode.accentColor.copy(alpha = 0.2f))
                            .border(1.dp, activeMode.accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = activeMode.accentColor, modifier = Modifier.size(14.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeMode.name.uppercase(),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontSerif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isKeyboardTight) {
                            Text(
                                text = activeMode.title,
                                color = AstroTextSecondary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isFreeUser) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x33F97316))
                                .border(1.dp, Color(0xFFF97316), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(11.dp))
                                Text(timerFormatted, color = Color(0xFFF97316), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MysticGold.copy(alpha = 0.2f))
                                .border(1.dp, MysticGold, RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text("VIP", color = MysticGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!isKeyboardTight) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E202E))
                                .clickable { showHistoryDrawer = true }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("ai_history_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.History, contentDescription = "History", tint = AstroTextSecondary, modifier = Modifier.size(13.dp))
                                Text(appT("ai.history"), color = AstroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (highThinkingEnabled) MysticViolet.copy(alpha = 0.25f) else Color(0xFF1E202E))
                                .border(
                                    1.dp,
                                    if (highThinkingEnabled) MysticViolet else Color.White.copy(alpha = 0.12f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { highThinkingEnabled = !highThinkingEnabled }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("high_thinking_toggle")
                        ) {
                            Text(
                                text = if (highThinkingEnabled) appT("ai.deep_think_on") else appT("ai.deep_think_off"),
                                color = if (highThinkingEnabled) Color(0xFFD8B4FE) else AstroTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Specialist Mode Selector Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ASTROLOGER_MODES.forEachIndexed { index, mode ->
                            val isSelected = selectedModeIndex == index
                            val isLocked = isFreeUser && index > 0
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isSelected) mode.accentColor.copy(alpha = 0.2f) else Color(0xFF131418))
                                    .border(
                                        1.dp,
                                        if (isSelected) mode.accentColor else Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable {
                                        if (isLocked) {
                                            viewModel.setActiveTab(NavTab.SUBSCRIPTION)
                                        } else {
                                            selectedModeIndex = index
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("specialist_mode_${mode.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (isLocked) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold, modifier = Modifier.size(11.dp))
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = mode.accentColor, modifier = Modifier.size(11.dp))
                                    }
                                    Text(
                                        text = mode.name,
                                        color = if (isSelected) Color.White else AstroTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (isFreeUser) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF141926))
                                .border(1.dp, Color(0xFF1E3A5F), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "15m free consultation limit ($timerFormatted left)",
                                color = Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                            )
                            Button(
                                onClick = { viewModel.setActiveTab(NavTab.SUBSCRIPTION) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 34.dp)
                            ) {
                                Text(appT("header.GoPro"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Conversation Message Stream (includes Quick Prompt Chips at top so composer never clips)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0C0D12))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "quick_prompts_${activeMode.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeMode.quickPrompts.forEach { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF131418))
                                    .border(1.dp, activeMode.accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .clickable { handleSend(prompt) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("quick_prompt_${prompt.take(6)}")
                            ) {
                                Text(text = prompt, color = Color(0xFFE2E8F0), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            items(messages, key = { it.id }) { msg ->
                val isLastAssistant = !msg.isUser && msg.id == messages.lastOrNull { !it.isUser }?.id
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = "${msg.sender} • ${msg.timestamp}",
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp, end = 4.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (msg.isUser) Color(0xFFF97316) else Color(0xFF171922))
                            .border(
                                1.dp,
                                if (msg.isUser) Color(0xFFEA580C) else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .widthIn(max = 320.dp)
                    ) {
                        if (msg.isUser) {
                            Text(
                                text = msg.text,
                                color = Color.White,
                                fontSize = 16.sp,
                                lineHeight = 22.sp
                            )
                        } else {
                            AstroMarkdownText(
                                text = msg.text,
                                accentColor = activeMode.accentColor
                            )
                        }
                    }

                    // Copy & Regenerate actions on assistant messages
                    if (!msg.isUser && msg.text.isNotBlank()) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable {
                                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(msg.text))
                                        copiedMsgId = msg.id
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = AstroTextSecondary, modifier = Modifier.size(12.dp))
                                Text(
                                    text = if (copiedMsgId == msg.id) appT("ai.copied") else appT("ai.copy"),
                                    color = if (copiedMsgId == msg.id) AstroSuccess else AstroTextSecondary,
                                    fontSize = 14.sp
                                )
                            }

                            if (isLastAssistant && messages.any { it.isUser } && !isThinking && activeStreamJob?.isActive != true) {
                                val lastUserQuestion = messages.lastOrNull { it.isUser }?.text
                                if (!lastUserQuestion.isNullOrBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .clickable {
                                                handleSend(
                                                    textToSend = lastUserQuestion,
                                                    appendUserMessage = false,
                                                    replaceLastAssistant = true
                                                )
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = appT("ai.regenerate"), tint = AstroTextSecondary, modifier = Modifier.size(12.dp))
                                        Text(appT("ai.regenerate"), color = AstroTextSecondary, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (msg.suggestions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            msg.suggestions.forEach { sug ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1E202E))
                                        .clickable { handleSend(sug) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(sug, color = activeMode.accentColor, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(color = activeMode.accentColor, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(
                            text = if (highThinkingEnabled) "Deep Jyotish Reasoning over your Dasha & Ephemeris..." else "AstroRashi Oracle is consulting your chart...",
                            color = AstroTextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

        }

            if (lastFailedPrompt != null || lastErrorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x26EF4444))
                        .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("ai_error_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastErrorMessage ?: "Delivery interrupted. Tap to retry.",
                            color = Color(0xFFFCA5A5),
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        if (lastFailedPrompt != null) {
                            Button(
                                onClick = {
                                    lastFailedPrompt?.let { failed ->
                                        val alreadyLastUser = messages.lastOrNull()?.let { it.isUser && it.text == failed } == true
                                        handleSend(failed, appendUserMessage = !alreadyLastUser)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_retry_button")
                            ) {
                                Text("Retry", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (!isKeyboardTight) {
                Spacer(modifier = Modifier.height(4.dp))

                InlineAdaptiveBanner(
                    isAdFreeOrPremium = user.isAdFree || user.isPremium,
                    screenId = "ai",
                    testTag = "ai_ad_banner"
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 4. Persistent Bottom Message Composer with Multiline, IME & Stop Generation handling
            val isStreamingOrThinking = isThinking || activeStreamJob?.isActive == true
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, activeMode.accentColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("ai_chat_composer"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BasicTextField(
                    value = queryText,
                    onValueChange = {
                        queryText = it
                        if (lastErrorMessage != null && lastFailedPrompt == null) {
                            lastErrorMessage = null
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input"),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    minLines = 1,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (queryText.isNotBlank() && !isStreamingOrThinking) {
                                handleSend(queryText, triggerSendInterstitial = true)
                            }
                        }
                    ),
                    decorationBox = { innerTextField ->
                        if (queryText.isEmpty()) {
                            Text(
                                text = appT("ai.ask_placeholder"),
                                color = AstroTextSecondary,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isStreamingOrThinking -> Color(0xFFEF4444)
                                queryText.isNotBlank() -> activeMode.accentColor
                                else -> Color(0xFF262626)
                            }
                        )
                        .clickable(enabled = isStreamingOrThinking || queryText.isNotBlank()) {
                            if (isStreamingOrThinking) {
                                stopGeneration()
                            } else {
                                handleSend(queryText, triggerSendInterstitial = true)
                            }
                        }
                        .testTag("ai_chat_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isStreamingOrThinking) {
                        Icon(
                            Icons.Default.Stop,
                            contentDescription = "Stop generating",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (queryText.isNotBlank()) Color.White else Color(0xFF666666),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // 5. History Drawer / Modal
    if (showHistoryDrawer) {
        Dialog(
            onDismissRequest = { showHistoryDrawer = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f))
                    .clickable { showHistoryDrawer = false }
                    .testTag("ai_history_modal"),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.85f)
                        .widthIn(max = 360.dp)
                        .background(Color(0xFF0E1017))
                        .border(1.dp, AstroBorder)
                        .clickable(enabled = false) {}
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Consultation History", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontSerif)
                            Text("${storedSessions.size} saved sessions", color = AstroTextSecondary, fontSize = 14.sp)
                        }
                        IconButton(
                            onClick = { showHistoryDrawer = false },
                            modifier = Modifier.testTag("close_ai_history_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close History", tint = Color.White)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstroPrimary)
                            .clickable {
                                startNewSession()
                                showHistoryDrawer = false
                            }
                            .padding(vertical = 10.dp)
                            .testTag("ai_new_chat_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("New Consultation Thread", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (storedSessions.isEmpty()) {
                            Text(
                                text = if (isAuthenticated) {
                                    "No past sessions yet. Start asking your Vedic Astrologer."
                                } else {
                                    "Guest conversations stay temporary and are not saved after your session ends. Sign in to save chat history."
                                },
                                color = AstroTextSecondary,
                                fontSize = 16.sp
                            )
                        } else {
                            storedSessions.forEach { session ->
                                val isCurrent = session.id == currentSessionId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCurrent) AstroPrimary.copy(alpha = 0.16f) else Color(0xFF141722))
                                        .border(
                                            1.dp,
                                            if (isCurrent) AstroPrimary else Color.White.copy(alpha = 0.07f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            currentSessionId = session.id
                                            val modeIdx = ASTROLOGER_MODES.indexOfFirst { it.id == session.specialistId }
                                            if (modeIdx >= 0) selectedModeIndex = modeIdx
                                            messages.clear()
                                            messages.addAll(session.messages)
                                            if (isAuthenticated) {
                                                prefs.edit().putString(activeSessionPrefsKey, session.id).apply()
                                            }
                                            showHistoryDrawer = false
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${session.messages.size} messages • ${session.updatedAt}",
                                            color = AstroTextSecondary,
                                            fontSize = 14.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            storedSessions.removeAll { it.id == session.id }
                                            val signedInUid = FirebaseRepository.currentSignedInUidOrNull(context)
                                            if (isAuthenticated && signedInUid != null && signedInUid == user.id) {
                                                coroutineScope.launch {
                                                    FirebaseRepository.deleteChatSession(context, session.id)
                                                    viewModel.refreshChatSessionsHistory(context)
                                                }
                                            }
                                            if (session.id == currentSessionId) {
                                                startNewSession()
                                            } else {
                                                writeSessionsToLocalPrefs()
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Session", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimerExpiredDialog) {
        AlertDialog(
            onDismissRequest = { showTimerExpiredDialog = false },
            containerColor = AstroSurface,
            title = {
                Text(
                    text = "Consultation Time Limit Reached",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your free 15-minute consultation session has ended. Please upgrade to VIP/Premium to continue unlimited AI astrological consultations.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTimerExpiredDialog = false
                        viewModel.setActiveTab(NavTab.SUBSCRIPTION)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary)
                ) {
                    Text("Upgrade to VIP Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimerExpiredDialog = false }) {
                    Text("Close", color = AstroTextSecondary)
                }
            }
        )
    }

    if (showSendInterstitialFallback && !isAdFreeOrPremium) {
        Dialog(
            onDismissRequest = { showSendInterstitialFallback = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF07080D))
                    .padding(20.dp)
                    .testTag("ai_send_interstitial_dialog")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (BuildConfig.DEBUG) "TEST AD • INTERSTITIAL" else "SPONSORED",
                            color = Color(0xFFFDE68A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = { showSendInterstitialFallback = false },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .testTag("close_ai_interstitial_ad_button")
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close Ad",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131520))
                        .border(1.dp, MysticGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AstroPrimary.copy(alpha = 0.18f))
                            .border(1.dp, AstroPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AstroPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "AdMob Interstitial Placement",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontSerif,
                        textAlign = TextAlign.Center
                    )

                    if (BuildConfig.DEBUG) {
                        Text(
                            text = "Ad Unit: ${AdsManager.INTERSTITIAL_AD_UNIT_ID}",
                            color = AstroTextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = "Your AI Vedic consultation prompt is being processed. Upgrade to AstroRashi VIP to enjoy uninterrupted consultations without interstitial ads.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            showSendInterstitialFallback = false
                            viewModel.setActiveTab(NavTab.SUBSCRIPTION)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("interstitial_upgrade_vip_button")
                    ) {
                        Text("Upgrade to VIP • Remove Ads", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showSendInterstitialFallback = false },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dismiss_ai_interstitial_ad_button")
                    ) {
                        Text("Continue to AI Response", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
