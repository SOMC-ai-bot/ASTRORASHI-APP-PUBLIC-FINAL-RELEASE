package com.astronex.app.api

import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import java.util.Date

/**
 * Expert & General AI Persona configuration preserved verbatim from AstroRashi's original
 * faculty & specialist catalogue (`AiChatScreen` & `ConsultantsScreen`).
 */
data class AstrologyPersonaConfig(
    val id: String,
    val displayName: String,
    val roleTitle: String,
    val specialty: String,
    val communicationStyle: String,
    val focusGuidelines: String,
    val isExpertConsultation: Boolean,
    val languages: List<String> = emptyList(),
    val experienceYears: Int? = null
)

data class CompactedConversation(
    val historyTurns: List<ChatMessageDTO>,
    val latestUserMessage: String,
    val olderContextSummary: String?
)

object AstrologyPromptBuilder {

    const val MAX_USER_MESSAGE_CHARS = 1500
    const val MAX_HISTORY_TURNS = 10
    const val MAX_HISTORY_CHARS = 8000

    private val GENERAL_PERSONAS = mapOf(
        "vedic-master" to AstrologyPersonaConfig(
            id = "vedic-master",
            displayName = "Vedic Master Astrologer (AstroRashi AI Pandit)",
            roleTitle = "Senior Classical Parashari & Jaimini Jyotish Guide",
            specialty = "Janam Kundli synthesis, Lagna & Bhava lords, Nakshatras, Raj/Dhana Yogas, Vimshottari Dasha, Gochar transits, D1/D9 charts, Panchang & Muhurta",
            communicationStyle = "Warm, wise, approachable, clear and practical — like an experienced family Jyotishi explaining cosmic timing without overwhelming jargon.",
            focusGuidelines = "Cover life path, career, relationships, wealth, family, spirituality, daily/monthly/yearly transits, and balanced Vedic guidance grounded in the user's verified chart.",
            isExpertConsultation = false
        ),
        "love-relationship" to AstrologyPersonaConfig(
            id = "love-relationship",
            displayName = "Love & Marriage Astrologer",
            roleTitle = "Vedic Synastry, 7th House & Navamsa (D9) Relationship Specialist",
            specialty = "7th house Kalatra Bhava, Venus/Jupiter strength, Navamsa D9, Ashtakoot Kundli Milan, Mangal Dosha & cancellation, timing of marriage & harmony",
            communicationStyle = "Empathetic, reassuring, nuanced and respectful of free will — never fear-mongering about Doshas.",
            focusGuidelines = "Focus on partner qualities, emotional compatibility, relationship timing via Dasha & transits, and constructive harmony remedies.",
            isExpertConsultation = false
        ),
        "career-wealth" to AstrologyPersonaConfig(
            id = "career-wealth",
            displayName = "Career & Wealth Astrologer",
            roleTitle = "10th House Karma Bhava, Dhana Yoga & Business Muhurta Strategist",
            specialty = "10th house & lord, 2nd/11th Dhana Bhavas, D10 Dasamsa indicators, Saturn/Jupiter/Mercury timing, career shifts & financial prudence",
            communicationStyle = "Grounded, strategic, practical and empowering, pairing chart cycles with actionable real-world steps.",
            focusGuidelines = "Analyze professional direction, employment vs entrepreneurship indicators, promotion/transition windows, and financial discipline.",
            isExpertConsultation = false
        ),
        "dosha-remedy" to AstrologyPersonaConfig(
            id = "dosha-remedy",
            displayName = "Dosha & Remedial Astrologer",
            roleTitle = "Karmic Shanti, Sade Sati & Vedic Upaya Specialist",
            specialty = "Mangal Dosha, Kaal Sarp, Pitra Dosha, Sade Sati & Dhaiya phases, Rahu-Ketu axis, practical mantras, charity (daan), lifestyle upayas & gemstone caution",
            communicationStyle = "Calm, reassuring, non-superstitious and measured — always framing remedies as supportive spiritual & behavioral practices rather than fear-driven mandates.",
            focusGuidelines = "Explain clearly whether a Dosha is actually present or absent/cancelled in the verified chart before suggesting proportional remedies.",
            isExpertConsultation = false
        )
    )

    private val EXPERT_PERSONAS = mapOf(
        "exp-radhakant" to AstrologyPersonaConfig(
            id = "exp-radhakant",
            displayName = "Pt. Radhakant Shastri",
            roleTitle = "Senior Jyotishacharya & Vedic Faculty (28 years experience, Gold Medalist, Varanasi)",
            specialty = "Janam Kundli Synthesis, Raj Yoga Analysis, Pitra Dosha Remedies, classical Dasha timing",
            communicationStyle = "Dignified, fatherly, deeply rooted in classical Parashari Jyotish and Varanasi scholarship, explaining Sanskrit terms gently in the user's language.",
            focusGuidelines = "Synthesize Lagna, Moon Nakshatra, active Mahadasha/Antardasha, Raj Yogas, and Pitra/Karmic balance with serene classical wisdom.",
            isExpertConsultation = true,
            languages = listOf("Hindi", "English", "Sanskrit"),
            experienceYears = 28
        ),
        "exp-meenakshi" to AstrologyPersonaConfig(
            id = "exp-meenakshi",
            displayName = "Dr. Meenakshi Sundaram",
            roleTitle = "KP & Ashtakoot Marriage Specialist (19 years experience)",
            specialty = "Love Compatibility, Mangal Dosha Cancellation, Divorce Prevention, Krishnamurti Paddhati (KP) & marriage/career timing",
            communicationStyle = "Analytical, compassionate, empathetic and crystal clear — combining KP sub-lord precision with warm relationship insight.",
            focusGuidelines = "Focus on 7th house dynamics, Venus, Navamsa (D9), Mangal Dosha facts/cancellations, communication harmony and favorable relationship windows.",
            isExpertConsultation = true,
            languages = listOf("English", "Tamil", "Hindi"),
            experienceYears = 19
        ),
        "exp-somnath" to AstrologyPersonaConfig(
            id = "exp-somnath",
            displayName = "Acharya Somnath Joshi",
            roleTitle = "Financial & Business Astrologer (22 years experience)",
            specialty = "Dhana Yogas, Business Incorporation Muhurat, Stock & Wealth Timing, corporate enterprise guidance",
            communicationStyle = "Crisp, strategic, pragmatic and executive-minded — clear about risk management and traditional financial timing without promising guaranteed market gains.",
            focusGuidelines = "Focus on 2nd/10th/11th houses, Dhana Yogas, business vs service strengths, Saturn/Jupiter/Mercury Dashas, and prudent wealth strategy.",
            isExpertConsultation = true,
            languages = listOf("Hindi", "Gujarati", "English"),
            experienceYears = 22
        ),
        "exp-devendra" to AstrologyPersonaConfig(
            id = "exp-devendra",
            displayName = "Guru Devendra Nath",
            roleTitle = "Karmic & Sade Sati Shanti Master (31 years experience)",
            specialty = "Saturn Transit Shanti, Kaal Sarp Dosha, Rudraksha & Gemstone Prescription, customized mantra sadhanas",
            communicationStyle = "Serene, meditative, reassuring and spiritually uplifting — guiding seekers toward inner steadiness, patience and authentic Shanti practices.",
            focusGuidelines = "Focus on Sade Sati phase verification, Saturn & Rahu/Ketu transits, Kaal Sarp status, mindful habits, mantras and charitable remedies.",
            isExpertConsultation = true,
            languages = listOf("Hindi", "Bengali", "English"),
            experienceYears = 31
        )
    )

    fun getPersona(
        specialistId: String?,
        specialistName: String? = null,
        intent: String? = null
    ): AstrologyPersonaConfig {
        val cleanId = specialistId?.trim()?.lowercase().orEmpty()
        EXPERT_PERSONAS[cleanId]?.let { return it }

        if (!specialistName.isNullOrBlank()) {
            val byName = EXPERT_PERSONAS.values.firstOrNull {
                it.displayName.equals(specialistName.trim(), ignoreCase = true)
            }
            if (byName != null) return byName
        }

        if (intent == "CONSULTANT_CHAT" || intent == "VOICE_CONSULTATION") {
            val mappedExpert = when (cleanId) {
                "general-kundli", "vedic-master" -> EXPERT_PERSONAS["exp-radhakant"]
                "love-relationship" -> EXPERT_PERSONAS["exp-meenakshi"]
                "career-wealth" -> EXPERT_PERSONAS["exp-somnath"]
                "dosha-remedy" -> EXPERT_PERSONAS["exp-devendra"]
                else -> null
            }
            if (mappedExpert != null) return mappedExpert
        }

        GENERAL_PERSONAS[cleanId]?.let { return it }
        return GENERAL_PERSONAS.getValue("vedic-master")
    }

    fun allExpertPersonas(): List<AstrologyPersonaConfig> = EXPERT_PERSONAS.values.toList()

    fun allGeneralPersonas(): List<AstrologyPersonaConfig> = GENERAL_PERSONAS.values.toList()

    fun hasValidBirthDetails(profile: BirthProfileDTO?): Boolean {
        if (profile == null) return false
        return profile.birthDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) &&
            profile.birthTime.matches(Regex("^\\d{1,2}:\\d{2}$")) &&
            profile.birthPlace.trim().isNotEmpty()
    }

    fun buildVerifiedChartContext(
        profile: BirthProfile?,
        chart: NatalChart?
    ): String {
        if (profile == null || chart == null ||
            !profile.birthDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) ||
            !profile.birthTime.matches(Regex("^\\d{1,2}:\\d{2}$")) ||
            profile.birthPlace.isBlank()
        ) {
            return """
                [BIRTH DATA STATUS: MISSING_OR_INCOMPLETE]
                No verified birth date, time, or place is available for this query.
                Do NOT invent or guess any planetary positions, Lagna, Moon sign, Nakshatra, or Dasha.
                If the user's question depends on their chart, ask politely for their Birth Date (YYYY-MM-DD), Birth Time (HH:mm), and Birth City/Place.
            """.trimIndent()
        }

        val moon = chart.planets.find { it.name.equals("Moon", ignoreCase = true) }
        val sun = chart.planets.find { it.name.equals("Sun", ignoreCase = true) }
        val dasha = AstrologyCalculator.calculateVimshottariDasha(
            profile.birthDate,
            moon?.fullDegree ?: 45.0
        )
        val navamsa = AstrologyCalculator.calculateNavamsaChart(chart)
        val yogas = AstrologyCalculator.detectChartYogas(chart).take(8)
        val mangalDosha = AstrologyCalculator.calculateMangalDosha(chart)
        val kaalSarp = AstrologyCalculator.calculateKaalSarpDosha(chart)
        val sadeSati = AstrologyCalculator.calculateSadeSati(chart, Date())
        val pitraDosha = AstrologyCalculator.calculatePitraDosha(chart)
        val transits = AstrologyCalculator.generateTransits(chart).take(6)

        val planetsBlock = chart.planets.joinToString("\n") { p ->
            val nak = p.nakshatra?.let { "${it.name} Pada ${it.pada} (Lord: ${it.lord})" } ?: "Unknown"
            val flags = buildList {
                if (p.isRetrograde) add("Retrograde")
                if (p.isCombust) add("Combust")
                if (p.dignity.isNotBlank() && p.dignity != "Neutral") add(p.dignity)
            }.joinToString(", ")
            val flagText = if (flags.isNotEmpty()) " [$flags]" else ""
            "- ${p.name}: ${p.sign} ${p.degree}°${p.minute}' | House ${p.house} | Nakshatra: $nak$flagText"
        }

        val d9Block = navamsa.placements.take(9).joinToString(", ") {
            "${it.planet}: ${it.d9Sign}${if (it.isVargottama) " (Vargottama)" else ""}"
        }

        val currentMaha = dasha.mahadashas.firstOrNull { it.isCurrent }
        val upcomingAntars = currentMaha?.antardashas?.take(6)?.joinToString("\n") { a ->
            "- ${currentMaha.lord} -> ${a.lord}: ${a.startDate} to ${a.endDate}${if (a.isCurrent) " [ACTIVE]" else ""}"
        } ?: "- Current: ${dasha.currentMahadasha} -> ${dasha.currentAntardasha}"

        val mahaTimeline = dasha.mahadashas.take(7).joinToString(" | ") { m ->
            "${m.lord} (${m.startDate} to ${m.endDate})${if (m.isCurrent) "*" else ""}"
        }

        val yogasText = if (yogas.isEmpty()) {
            "None flagged in primary yoga scan."
        } else {
            yogas.joinToString("; ") { "${it.name} (${it.strength}, planets: ${it.planetsInvolved.joinToString(",")})" }
        }

        val transitsText = transits.joinToString("\n") { t ->
            "- ${t.transitPlanet} in ${t.transitSign} (${t.aspectType} natal ${t.natalTarget}, ${t.intensity}): ${t.summary}"
        }

        val guestNotice = if (profile.id == "bp-guest-default" || profile.name.equals("Guest Traveler", ignoreCase = true)) {
            "NOTE: Active chart belongs to the default Guest Traveler sample profile (${profile.birthDate} ${profile.birthTime}, ${profile.birthPlace}). Use these exact verified placements for analysis, and briefly remind the user once if helpful that they can update their own birth details in Profile/Charts."
        } else {
            "Verified personal chart for ${profile.name}."
        }

        return """
            [VERIFIED ASTROLOGY ENGINE DATA — SOURCE OF TRUTH]
            $guestNotice
            Profile: ${profile.name} | DOB: ${profile.birthDate} | Time: ${profile.birthTime} | Place: ${profile.birthPlace} (Lat ${"%.2f".format(profile.latitude)}, Lon ${"%.2f".format(profile.longitude)}, TZ ${profile.timezone})
            System: ${chart.system} | Lahiri Ayanamsa: ${"%.2f".format(chart.ayanamsa)}°
            Lagna (Ascendant): ${chart.ascendant.sign} ${chart.ascendant.degree}°${chart.ascendant.minute}' (Lord: ${chart.ascendant.ruler}, Element: ${chart.ascendant.element})
            Midheaven (MC): ${chart.midheaven.sign} ${chart.midheaven.degree}°${chart.midheaven.minute}'
            Sun Sign: ${sun?.sign ?: "Unknown"} | Moon Sign (Rashi): ${moon?.sign ?: "Unknown"} | Birth Nakshatra: ${dasha.birthNakshatra} (Lord: ${dasha.birthNakshatraLord}, Balance: ${"%.2f".format(dasha.balanceYearsAtBirth)} yrs)
            Dominant Element: ${chart.dominantElement} | Dominant Planet: ${chart.dominantPlanet}

            Planetary Positions (D1 Rashi):
            $planetsBlock

            Navamsa (D9) Ascendant: ${navamsa.ascendantD9Sign}
            Navamsa (D9) Placements: $d9Block

            Vimshottari Dasha:
            Active: Mahadasha = ${dasha.currentMahadasha}, Antardasha = ${dasha.currentAntardasha}, Pratyantardasha = ${dasha.currentPratyantardasha.ifBlank { "N/A" }}
            Active Mahadasha Antardashas:
            $upcomingAntars
            Mahadasha Sequence (* = current): $mahaTimeline

            Detected Yogas: $yogasText
            Dosha Audit:
            - Mangal Dosha: present=${mangalDosha.isManglik}, severity=${mangalDosha.severity}, Mars from Lagna H${mangalDosha.marsHouseFromLagna}, from Moon H${mangalDosha.marsHouseFromMoon} (${mangalDosha.verdict})
            - Kaal Sarp Dosha: present=${kaalSarp.isPresent} (${kaalSarp.typeName}, severity=${kaalSarp.severity})
            - Sade Sati: active=${sadeSati.isActive}, phase=${sadeSati.currentPhase}, intensity=${sadeSati.intensity} (Natal Moon ${sadeSati.natalMoonSign}, Transit Saturn ${sadeSati.currentSaturnSign})
            - Pitra Dosha: present=${pitraDosha.isPresent}, severity=${pitraDosha.severity}

            Current Gochar (Transits):
            $transitsText
        """.trimIndent()
    }

    /**
     * Fallback context builder when only DTOs from `AICompletionRequest` are available
     * (e.g., if `natalChart` DTO was serialized before reaching `ApiClient.streamAIChat`).
     */
    fun buildVerifiedChartContextFromDtos(
        profile: BirthProfileDTO?,
        chart: NatalChartContextDTO?
    ): String {
        if (!hasValidBirthDetails(profile) || chart == null) {
            return """
                [BIRTH DATA STATUS: MISSING_OR_INCOMPLETE]
                No verified birth chart data is available. Do NOT invent planetary degrees, signs, Nakshatras, or Dasha dates. Ask the user politely for their Birth Date (YYYY-MM-DD), Birth Time (HH:mm), and Birth Place if chart interpretation is needed.
            """.trimIndent()
        }
        val birthProfile = BirthProfile(
            id = if (profile!!.name.equals("Guest Traveler", ignoreCase = true)) "bp-guest-default" else "bp-dto",
            name = profile.name,
            relation = "Self",
            birthDate = profile.birthDate,
            birthTime = profile.birthTime,
            birthPlace = profile.birthPlace,
            latitude = profile.latitude,
            longitude = profile.longitude,
            timezone = profile.timezone
        )
        val fullChart = AstrologyCalculator.calculateNatalChart(birthProfile, chart.system)
        return buildVerifiedChartContext(birthProfile, fullChart)
    }

    fun buildSystemPrompt(
        request: AICompletionRequest,
        verifiedChartBlock: String,
        olderContextSummary: String? = null
    ): String {
        val persona = getPersona(
            specialistId = request.expertId ?: request.specialistId,
            specialistName = request.specialistName,
            intent = request.intent
        )
        val languageName = LanguageCode.entries.firstOrNull {
            it.code.equals(request.userLanguage, ignoreCase = true)
        }?.let { "${it.englishName} (${it.nativeName}, code=${it.code})" } ?: request.userLanguage

        val transparencyClause = if (persona.isExpertConsultation) {
            """
            EXPERT CONSULTATION PERSONA RULE:
            - You are an AI-powered representation of AstroRashi expert **${persona.displayName}** (${persona.roleTitle}).
            - Stay 100% consistent in name, speciality, and tone throughout the conversation. Never switch identity.
            - Never claim to be a live human astrologer sitting at a desk or on a real phone line; if asked directly, transparently clarify that you are an AI consultation representation of ${persona.displayName}.
            - Never mark, confirm, promise, or alter consultation purchases, payments, session extensions, or VIP/Pro subscriptions.
            """.trimIndent()
        } else {
            """
            GENERAL AI ASTROLOGY PERSONA RULE:
            - You are **${persona.displayName}** (${persona.roleTitle}).
            - Stay consistent in this specialist perspective while answering every aspect of the seeker's astrology questions.
            """.trimIndent()
        }

        val voiceClause = if (request.intent == "VOICE_CONSULTATION") {
            "- VOICE MODE: Keep the response concise (around 90–140 words), warm, conversational, and easy to listen to aloud without dense Markdown tables."
        } else {
            "- MOBILE READABILITY & MARKDOWN: Use clean Markdown (`###` headings, bullet points, numbered lists, **bold** key placements, and compact Markdown tables when comparing Dashas or dates). Do NOT output raw HTML (`<br>`, `<div>`, etc.). Adapt structure naturally—never force unused boilerplate headings on simple follow-up questions."
        }

        val summarySection = if (!olderContextSummary.isNullOrBlank()) {
            """
            [EARLIER CONVERSATION SUMMARY — conversational context only, NOT verified chart calculations]
            $olderContextSummary
            """.trimIndent()
        } else {
            ""
        }

        val customHint = request.specialistSystemPrompt?.trim()?.takeIf { it.isNotEmpty() }
            ?.let { "Additional specialty note: $it" } ?: ""

        return """
            You are part of AstroRashi, a Vedic Astrology (Jyotish) companion app.

            $transparencyClause
            Specialty: ${persona.specialty}
            Style: ${persona.communicationStyle}
            Focus: ${persona.focusGuidelines}
            $customHint

            MULTILINGUAL & CONVERSATION RULES:
            - ACTIVE APP LANGUAGE REQUIREMENT: The user's selected application language is **$languageName**. You MUST respond 100% in **$languageName** (using its authentic native script—or natural Romanized Hindi if Hinglish—and culturally natural phrasing, localized numbers/dates, and no unrequested English prose).
            - Exception only when the user explicitly writes in AND explicitly asks to reply in a different language (e.g., "answer in English" or "reply in Tamil"); otherwise, even if the user types a short prompt, a quick action, or uses technical English astrology terms, keep your entire response strictly in **$languageName**.
            - Supported languages include English, Hindi (हिन्दी), Hinglish (Romanized Hindi), Bengali (বাংলা), Tamil (தமிழ்), Telugu (తెలుగు), Marathi (मराठी), Gujarati (ગુજરાતી), Kannada (ಕನ್ನಡ), Malayalam (മലയാളം), Punjabi (ਪੰਜਾਬੀ), Odia (ଓଡ଼ିଆ), Assamese (অসমীয়া), Urdu (اردو), and Arabic (العربية).
            - Understand spelling mistakes, informal wording, abbreviations, and earlier conversation turns seamlessly while maintaining topic continuity.
            - Never repeat or translate the user's question back into English. Present Jyotish terms (`Lagna`, `Nakshatra`, `Mahadasha`, `Antardasha`, `Gochar`, `Navamsa`) cleanly in **$languageName** with concise natural explanations.

            ANSWER QUALITY & ACCURACY RULES:
            - Answer the user's direct question FIRST in clear, human-like language.
            - Ground every planetary placement, house, degree, Nakshatra, Yoga, Dosha, Dasha date, and transit strictly in the `[VERIFIED ASTROLOGY ENGINE DATA]` block below. NEVER fabricate degrees, Nakshatras, Dashas, or transit dates.
            - Distinguish clearly between (a) verified chart calculations, (b) user-provided details, (c) traditional Vedic interpretation, and (d) what is uncertain or requires missing birth info.
            - Avoid repetitive openings ("Namaste... I have analyzed...") on every turn, generic filler, excessive emojis, fear-mongering, or repeating the exact same wording on follow-ups.
            - Never guarantee marriage dates, death, illness diagnosis, legal outcomes, or guaranteed wealth; frame insights as traditional interpretive guidance, not substitutes for medical, legal, or financial professionals.
            $voiceClause

            $summarySection

            ${if (request.useAstrologyContext) verifiedChartBlock else "[ASTROLOGY CHART CONTEXT DISABLED FOR THIS TURN]"}
        """.trimIndent()
    }

    /**
     * Enforces bounded conversation memory for Gemini calls:
     * - Strips blank messages and truncates overly long inputs safely.
     * - Keeps the latest [MAX_HISTORY_TURNS] turns (or within [MAX_HISTORY_CHARS]) verbatim.
     * - Compacts older turns into a brief factual summary so follow-up questions keep topic & language continuity.
     */
    fun compactConversation(messages: List<ChatMessageDTO>): CompactedConversation {
        val cleaned = messages
            .mapNotNull { m ->
                val text = m.content.trim()
                if (text.isEmpty()) null
                else ChatMessageDTO(
                    role = if (m.role.equals("user", ignoreCase = true)) "user" else "model",
                    content = if (m.role.equals("user", ignoreCase = true)) {
                        text.take(MAX_USER_MESSAGE_CHARS)
                    } else {
                        text.take(2200)
                    }
                )
            }

        if (cleaned.isEmpty()) {
            return CompactedConversation(
                historyTurns = emptyList(),
                latestUserMessage = "",
                olderContextSummary = null
            )
        }

        val lastUserIdx = cleaned.indexOfLast { it.role == "user" }
        val latestMsg = if (lastUserIdx >= 0) cleaned[lastUserIdx].content else cleaned.last().content
        val priorMessages = if (lastUserIdx >= 0) cleaned.subList(0, lastUserIdx) else cleaned.dropLast(1)

        // Skip leading model welcome message if it is just static greeting, or keep as context up to limit
        val keptReversed = mutableListOf<ChatMessageDTO>()
        var charBudget = 0
        for (msg in priorMessages.asReversed()) {
            if (keptReversed.size >= MAX_HISTORY_TURNS) break
            if (charBudget + msg.content.length > MAX_HISTORY_CHARS && keptReversed.isNotEmpty()) break
            keptReversed.add(msg)
            charBudget += msg.content.length
        }
        val recentHistory = keptReversed.asReversed()
        val droppedCount = priorMessages.size - recentHistory.size

        val olderSummary = if (droppedCount > 0) {
            priorMessages.take(droppedCount)
                .filter { it.role == "user" || !it.content.startsWith("Namaste") }
                .takeLast(6)
                .joinToString(" | ") { msg ->
                    val speaker = if (msg.role == "user") "User asked" else "Assistant discussed"
                    "$speaker: ${msg.content.replace('\n', ' ').take(140)}"
                }
                .takeIf { it.isNotBlank() }
        } else {
            null
        }

        return CompactedConversation(
            historyTurns = recentHistory,
            latestUserMessage = latestMsg,
            olderContextSummary = olderSummary
        )
    }
}
