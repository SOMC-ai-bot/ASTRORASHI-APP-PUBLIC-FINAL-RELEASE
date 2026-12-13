package com.astronex.app.api

import android.util.Log
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart
import com.google.firebase.Firebase
import com.google.firebase.app
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * Production Gemini AI service powered by Firebase AI Logic (`Firebase.ai`) + App Check.
 * Serves both General AI Astrology Chat (`AiChatScreen`) and 1-on-1 Expert Persona Chats (`ConsultantsScreen`).
 *
 * Model policy:
 * - Primary: `gemini-4-hydrogen` with `ThinkingLevel.LOW` (or `ThinkingLevel.MEDIUM` when Deep Think is enabled)
 * - Automatic failover: `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`
 *   on TimeoutCancellationException, RequestTimeoutException, QuotaExceededException (429), or transient 503/504 ServerException.
 */
object GeminiAstrologyService {

    private const val TAG = "GeminiAstrologyService"
    const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
    const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L
    private const val MIN_REQUEST_INTERVAL_MS = 650L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    @Volatile
    private var lastRequestTimestampMs: Long = 0L

    fun isFirebaseAiAvailable(): Boolean {
        return try {
            Firebase.app
            true
        } catch (_: Throwable) {
            false
        }
    }

    internal fun isTransientServerMessage(rawMessage: String): Boolean {
        val message = rawMessage.lowercase()
        if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }

    internal fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            return isTransientServerMessage(e.message.orEmpty())
        }
        return false
    }

    internal fun buildFriendlyErrorMessage(e: Throwable): String {
        val msg = e.message.orEmpty().lowercase()
        return when {
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "The astrologer oracle took too long to respond. Please tap Retry."
            e is QuotaExceededException || "429" in msg || "quota" in msg ->
                "High cosmic traffic right now. Please wait a moment and tap Retry."
            "app check" in msg || "403" in msg ->
                "App verification could not be completed on this device build. Please check network and Firebase App Check configuration."
            "network" in msg || "unable to resolve host" in msg || "connect" in msg ->
                "Unable to reach Gemini AI. Check your internet connection and tap Retry."
            else ->
                "Unable to complete your astrology reading right now. Please tap Retry."
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                temperature = 0.7f
                maxOutputTokens = 4096
            },
            systemInstruction = content { text(systemInstructionText) }
        )
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) hit transient error; failing over to $FALLBACK_MODEL_NAME", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Streams a real Gemini response using Firebase AI Logic (`Firebase.ai`), preserving
     * multi-turn context, deterministic AstrologyCalculator chart data, multilingual continuity,
     * and split-timeout failover.
     *
     * Throws on validation failure, cancellation, timeout, or API error so callers never display
     * fake successful responses when Gemini is unreachable.
     */
    suspend fun streamChat(
        request: AICompletionRequest,
        verifiedProfile: BirthProfile? = null,
        verifiedChart: NatalChart? = null,
        onToken: suspend (String) -> Unit
    ): AICompletionResponse {
        val compacted = AstrologyPromptBuilder.compactConversation(request.messages)
        val userPrompt = compacted.latestUserMessage.trim()
        require(userPrompt.isNotEmpty()) { "Please enter a question for the astrologer." }

        val now = System.currentTimeMillis()
        if (now - lastRequestTimestampMs < MIN_REQUEST_INTERVAL_MS) {
            throw IllegalStateException("Please wait a moment before sending another question.")
        }
        lastRequestTimestampMs = now

        if (!isFirebaseAiAvailable()) {
            throw IllegalStateException("Firebase AI Logic is not initialized in this runtime.")
        }

        val chartContext = if (verifiedProfile != null && verifiedChart != null) {
            AstrologyPromptBuilder.buildVerifiedChartContext(verifiedProfile, verifiedChart)
        } else {
            AstrologyPromptBuilder.buildVerifiedChartContextFromDtos(
                request.activeProfile,
                request.natalChart
            )
        }

        val systemPrompt = AstrologyPromptBuilder.buildSystemPrompt(
            request = request,
            verifiedChartBlock = chartContext,
            olderContextSummary = compacted.olderContextSummary
        )

        val primaryThinkingLevel = if (request.highThinkingEnabled) {
            ThinkingLevel.MEDIUM
        } else {
            ThinkingLevel.LOW
        }

        // Lazy evaluation of Firebase.ai models with mirrored systemInstruction & config
        val primaryModel by lazy {
            createModel(
                modelName = PRIMARY_MODEL_NAME,
                level = primaryThinkingLevel,
                systemInstructionText = systemPrompt
            )
        }
        val fallbackModel by lazy {
            createModel(
                modelName = FALLBACK_MODEL_NAME,
                level = ThinkingLevel.MINIMAL,
                systemInstructionText = systemPrompt
            )
        }

        val sdkHistory: List<Content> = compacted.historyTurns.map { turn ->
            content(role = if (turn.role == "user") "user" else "model") {
                text(turn.content)
            }
        }

        return try {
            val fullText = runWithFallback(primaryModel, fallbackModel) { model ->
                val chat = model.startChat(history = sdkHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        withContext(Dispatchers.Main) {
                            onToken(delta)
                        }
                    }
                }
                accumulated.toString()
            }

            if (fullText.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }

            AICompletionResponse(
                message = fullText,
                intent = request.intent
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini astrology chat failed", e)
            throw IllegalStateException(buildFriendlyErrorMessage(e), e)
        }
    }
}
