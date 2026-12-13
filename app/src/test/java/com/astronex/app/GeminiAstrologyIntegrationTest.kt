package com.astronex.app

import com.astronex.app.api.AICompletionRequest
import com.astronex.app.api.ApiClient
import com.astronex.app.api.AstrologyPromptBuilder
import com.astronex.app.api.ChatMessageDTO
import com.astronex.app.api.GeminiAstrologyService
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.ChatSessionDoc
import com.astronex.app.data.SeedData
import com.astronex.app.model.LanguageCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiAstrologyIntegrationTest {

    @Test
    fun verifyGeneralAndExpertPersonasMaintainDistinctIdentityAndTransparencyRules() {
        val generalPersonas = AstrologyPromptBuilder.allGeneralPersonas()
        val expertPersonas = AstrologyPromptBuilder.allExpertPersonas()

        assertEquals(4, generalPersonas.size)
        assertEquals(
            setOf("vedic-master", "love-relationship", "career-wealth", "dosha-remedy"),
            generalPersonas.map { it.id }.toSet()
        )

        assertEquals(4, expertPersonas.size)
        assertEquals(
            setOf("exp-radhakant", "exp-meenakshi", "exp-somnath", "exp-devendra"),
            expertPersonas.map { it.id }.toSet()
        )

        // Expert fallback specialty IDs map deterministically to the 4 experts
        assertEquals("exp-radhakant", AstrologyPromptBuilder.getPersona("general-kundli", intent = "CONSULTANT_CHAT").id)
        assertEquals("exp-meenakshi", AstrologyPromptBuilder.getPersona("love-relationship", intent = "CONSULTANT_CHAT").id)
        assertEquals("exp-somnath", AstrologyPromptBuilder.getPersona("career-wealth", intent = "CONSULTANT_CHAT").id)
        assertEquals("exp-devendra", AstrologyPromptBuilder.getPersona("dosha-remedy", intent = "CONSULTANT_CHAT").id)

        // Direct expertId lookup overrides fallbackSpecialtyId
        val radhakant = AstrologyPromptBuilder.getPersona("exp-radhakant", intent = "CONSULTANT_CHAT")
        assertTrue(radhakant.isExpertConsultation)
        assertEquals("Pt. Radhakant Shastri", radhakant.displayName)
        assertEquals(28, radhakant.experienceYears)

        val request = AICompletionRequest(
            messages = listOf(ChatMessageDTO(role = "user", content = "When is a good time for business?")),
            userLanguage = "en",
            specialistId = "career-wealth",
            specialistName = "Acharya Somnath Joshi",
            intent = "CONSULTANT_CHAT",
            expertId = "exp-somnath"
        )
        val systemPrompt = AstrologyPromptBuilder.buildSystemPrompt(
            request = request,
            verifiedChartBlock = "[BIRTH DATA STATUS: MISSING_OR_INCOMPLETE]"
        )
        assertTrue(systemPrompt.contains("Acharya Somnath Joshi"))
        assertTrue(systemPrompt.contains("AI-powered representation"))
        assertTrue(systemPrompt.contains("Never mark, confirm, promise, or alter consultation purchases"))
    }

    @Test
    fun verifyVoiceConsultationPromptUsesConciseVoiceGuidelinesAndRespectsLanguage() {
        val request = AICompletionRequest(
            messages = listOf(ChatMessageDTO(role = "user", content = "Meri shadi kab hogi?")),
            userLanguage = "hi",
            specialistId = "love-relationship",
            specialistName = "Dr. Meenakshi Sundaram",
            intent = "VOICE_CONSULTATION",
            expertId = "exp-meenakshi"
        )
        val prompt = AstrologyPromptBuilder.buildSystemPrompt(
            request = request,
            verifiedChartBlock = "[VERIFIED ASTROLOGY ENGINE DATA — SOURCE OF TRUTH]"
        )
        assertTrue(prompt.contains("VOICE MODE"))
        assertTrue(prompt.contains("Dr. Meenakshi Sundaram"))
        assertTrue(prompt.contains("Hindi"))
        assertTrue(prompt.contains("Hinglish"))
        assertTrue(prompt.contains("Banglish"))
        assertTrue(prompt.contains("LATEST message"))
    }

    @Test
    fun verifyAll15AstroRashiLanguagesResolveInSystemPrompt() {
        assertEquals(15, LanguageCode.entries.size)
        LanguageCode.entries.forEach { lang ->
            val request = AICompletionRequest(
                messages = listOf(ChatMessageDTO(role = "user", content = "Tell me about my Lagna")),
                userLanguage = lang.code,
                specialistId = "vedic-master"
            )
            val prompt = AstrologyPromptBuilder.buildSystemPrompt(
                request = request,
                verifiedChartBlock = "[VERIFIED ASTROLOGY ENGINE DATA — SOURCE OF TRUTH]"
            )
            assertTrue(
                "Expected language ${lang.englishName} (${lang.code}) in prompt",
                prompt.contains("code=${lang.code}") && prompt.contains(lang.englishName)
            )
        }
    }

    @Test
    fun verifyVerifiedChartContextContainsRealD1D9DashaYogasDoshasAndTransits() {
        val profile = SeedData.INITIAL_BIRTH_PROFILE
        val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")
        val block = AstrologyPromptBuilder.buildVerifiedChartContext(profile, chart)

        assertTrue(block.contains("[VERIFIED ASTROLOGY ENGINE DATA — SOURCE OF TRUTH]"))
        assertTrue(block.contains("Arya Sharma"))
        assertTrue(block.contains("Planetary Positions (D1 Rashi):"))
        assertTrue(block.contains("Navamsa (D9) Placements:"))
        assertTrue(block.contains("Vimshottari Dasha:"))
        assertTrue(block.contains("Mangal Dosha:"))
        assertTrue(block.contains("Kaal Sarp Dosha:"))
        assertTrue(block.contains("Sade Sati:"))
        assertTrue(block.contains("Current Gochar (Transits):"))

        // Guest Traveler must note it is sample profile cleanly
        val guestProfile = SeedData.INITIAL_GUEST_PROFILE
        val guestChart = AstrologyCalculator.calculateNatalChart(guestProfile, "sidereal")
        val guestBlock = AstrologyPromptBuilder.buildVerifiedChartContext(guestProfile, guestChart)
        assertTrue(guestBlock.contains("Guest Traveler sample profile"))
    }

    @Test
    fun verifyMissingBirthDataNeverFabricatesPlanetaryPlacements() {
        val incompleteProfile = SeedData.INITIAL_BIRTH_PROFILE.copy(
            birthDate = "",
            birthTime = "",
            birthPlace = ""
        )
        val block = AstrologyPromptBuilder.buildVerifiedChartContext(incompleteProfile, null)
        assertTrue(block.contains("[BIRTH DATA STATUS: MISSING_OR_INCOMPLETE]"))
        assertTrue(block.contains("Do NOT invent or guess"))

        val dtoMissing = AstrologyPromptBuilder.buildVerifiedChartContextFromDtos(null, null)
        assertTrue(dtoMissing.contains("[BIRTH DATA STATUS: MISSING_OR_INCOMPLETE]"))
    }

    @Test
    fun verifyConversationMemoryFollowUpsAndTokenCompaction() {
        // Multi-turn follow-up: "Tell me about my career." -> "What about next year?"
        val turns = listOf(
            ChatMessageDTO("assistant", "Namaste! Ready to read your chart."),
            ChatMessageDTO("user", "Tell me about my career."),
            ChatMessageDTO("assistant", "Your 10th house and Saturn Mahadasha favor steady leadership."),
            ChatMessageDTO("user", "What about next year?")
        )
        val compactedShort = AstrologyPromptBuilder.compactConversation(turns)
        assertEquals("What about next year?", compactedShort.latestUserMessage)
        assertEquals(3, compactedShort.historyTurns.size)
        assertEquals("Tell me about my career.", compactedShort.historyTurns[1].content)
        assertNull(compactedShort.olderContextSummary)

        // Long conversation (>10 prior turns) compacts older turns into summary
        val longTurns = buildList {
            for (i in 1..14) {
                add(ChatMessageDTO("user", "Question turn $i about my Kundli planet $i"))
                add(ChatMessageDTO("assistant", "Detailed Jyotish analysis for turn $i covering house $i."))
            }
            add(ChatMessageDTO("user", "Final follow-up question in Hindi: agle saal kaisa rahega?"))
        }
        val compactedLong = AstrologyPromptBuilder.compactConversation(longTurns)
        assertEquals("Final follow-up question in Hindi: agle saal kaisa rahega?", compactedLong.latestUserMessage)
        assertEquals(AstrologyPromptBuilder.MAX_HISTORY_TURNS, compactedLong.historyTurns.size)
        assertNotNull(compactedLong.olderContextSummary)
        assertTrue(compactedLong.olderContextSummary!!.contains("Question turn"))

        // Input clamping enforces MAX_USER_MESSAGE_CHARS (1500)
        val oversized = "A".repeat(2500)
        val compactedOversized = AstrologyPromptBuilder.compactConversation(
            listOf(ChatMessageDTO("user", oversized))
        )
        assertEquals(AstrologyPromptBuilder.MAX_USER_MESSAGE_CHARS, compactedOversized.latestUserMessage.length)
    }

    @Test
    fun verifyGeminiModelPolicyTransientFailoverAndFriendlyErrors() {
        assertEquals("gemini-4-hydrogen", GeminiAstrologyService.PRIMARY_MODEL_NAME)
        assertEquals("gemini-3.5-flash-lite", GeminiAstrologyService.FALLBACK_MODEL_NAME)

        // Transient server statuses / messages trigger failover
        assertTrue(GeminiAstrologyService.isTransientServerMessage("Service unavailable (503)"))
        assertTrue(GeminiAstrologyService.isTransientServerMessage("Gateway timeout 504"))
        assertTrue(GeminiAstrologyService.isTransientServerMessage("429 resource exhausted"))
        assertTrue(GeminiAstrologyService.isTransientServerMessage("Model overloaded due to high demand"))

        // Non-transient 400/401/403 & App Check errors do NOT fail over
        assertFalse(GeminiAstrologyService.isTransientServerMessage("App Check token invalid (403)"))
        assertFalse(GeminiAstrologyService.isTransientServerMessage("Bad request 400: invalid model argument"))
        assertFalse(GeminiAstrologyService.isTransientServerMessage("Unauthorized 401"))
        assertFalse(GeminiAstrologyService.isTransientAiFailure(IllegalArgumentException("Bad input")))

        // Friendly error messages never expose internal keys or stack traces
        val quotaMsg = GeminiAstrologyService.buildFriendlyErrorMessage(IllegalStateException("429 resource exhausted"))
        val appCheckMsg = GeminiAstrologyService.buildFriendlyErrorMessage(IllegalStateException("403 App Check token rejected"))
        val networkMsg = GeminiAstrologyService.buildFriendlyErrorMessage(java.io.IOException("Unable to resolve host"))
        assertTrue(quotaMsg.contains("Retry"))
        assertTrue(appCheckMsg.contains("App Check", ignoreCase = true))
        assertTrue(networkMsg.contains("internet connection", ignoreCase = true))
    }

    @Test
    fun verifyApiRequestDtoAndChatSessionDocDefaults() {
        val (pDto, cDto) = ApiClient.buildRequestContext(
            SeedData.INITIAL_BIRTH_PROFILE,
            AstrologyCalculator.calculateNatalChart(SeedData.INITIAL_BIRTH_PROFILE, "sidereal")
        )
        val req = AICompletionRequest(
            messages = listOf(ChatMessageDTO("user", "Check Dashas")),
            userLanguage = "en",
            specialistId = "general-kundli",
            specialistName = "Pt. Radhakant Shastri",
            intent = "CONSULTANT_CHAT",
            highThinkingEnabled = true,
            activeProfile = pDto,
            natalChart = cDto,
            expertId = "exp-radhakant"
        )
        val json = ApiClient.moshi.adapter(AICompletionRequest::class.java).toJson(req)
        assertTrue(json.contains("\"expertId\":\"exp-radhakant\""))
        assertTrue(json.contains("\"highThinkingEnabled\":true"))

        val sessionDoc = ChatSessionDoc()
        assertEquals("", sessionDoc.id)
        assertEquals("ai_chat", sessionDoc.sessionType)
        assertEquals("vedic-master", sessionDoc.specialistId)
        assertEquals("[]", sessionDoc.messagesJson)
        assertEquals(0, sessionDoc.messageCount)
    }
}
