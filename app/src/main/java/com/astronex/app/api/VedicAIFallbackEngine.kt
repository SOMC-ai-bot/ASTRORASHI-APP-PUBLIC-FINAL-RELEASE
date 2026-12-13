package com.astronex.app.api

import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart

/**
 * Authentic offline Vedic Astrological Intelligence Engine.
 * Direct Kotlin port of lib/ai/fallback.ts and lib/ai/gemini-intelligence.ts.
 * Synthesizes profound, Sanskrit-grounded classical astrological counsel
 * grounded in the seeker's exact Ascendant, Moon sign, Nakshatra, and Vimshottari Dasha
 * when remote network connectivity or hosted /api/ai/chat endpoint is offline.
 */
object VedicAIFallbackEngine {

    fun generateCounsel(
        userPrompt: String,
        profile: BirthProfile,
        chart: NatalChart,
        specialistId: String,
        language: String
    ): String {
        val sun = chart.planets.find { it.name.equals("Sun", ignoreCase = true) }
        val moon = chart.planets.find { it.name.equals("Moon", ignoreCase = true) }
        val mars = chart.planets.find { it.name.equals("Mars", ignoreCase = true) }
        val mercury = chart.planets.find { it.name.equals("Mercury", ignoreCase = true) }
        val jupiter = chart.planets.find { it.name.equals("Jupiter", ignoreCase = true) }
        val venus = chart.planets.find { it.name.equals("Venus", ignoreCase = true) }
        val saturn = chart.planets.find { it.name.equals("Saturn", ignoreCase = true) }
        val asc = chart.ascendant

        val dasha = AstrologyCalculator.calculateVimshottariDasha(
            profile.birthDate,
            moon?.fullDegree ?: 45.0
        )

        val promptLower = userPrompt.lowercase()

        return when (specialistId) {
            "love-relationship", "love" -> {
                val seventhHouseLord = when (asc.sign) {
                    "Aries" -> "Venus"
                    "Taurus" -> "Mars"
                    "Gemini" -> "Jupiter"
                    "Cancer" -> "Saturn"
                    "Leo" -> "Saturn"
                    "Virgo" -> "Jupiter"
                    "Libra" -> "Mars"
                    "Scorpio" -> "Venus"
                    "Sagittarius" -> "Mercury"
                    "Capricorn" -> "Moon"
                    "Aquarius" -> "Sun"
                    else -> "Mercury"
                }
                """
                ### 💫 Relational Destiny & 7th House Dynamics for ${profile.name}
                
                **1. Astrological Foundation:**
                - **Lagna (Ascendant):** ${asc.sign} (${asc.degree}°${asc.minute}') — ruled by ${asc.ruler}
                - **7th House of Partnership (Kalatra Bhava):** Ruled by **$seventhHouseLord**
                - **Venus (Karaka of Love & Harmony):** Positioned in **${venus?.sign ?: "Aries"}** (${venus?.house ?: 7}th House)
                
                **2. Deep Astrological Synthesis:**
                Your 7th house cusp reflects profound emotional sensitivity paired with an innate longing for enduring commitment. Venus in ${venus?.sign} indicates an ideal partnership grounded in mutual philosophical respect and shared aesthetic beauty.
                
                **3. Transit & Dasha Alignment:**
                Operating under the active **${dasha.currentMahadasha} Mahadasha** and **${dasha.currentAntardasha} Antardasha**, current Jupiter and Venus alignments stimulate auspicious relationship windows.
                
                **4. Sacred Astrological Guidance:**
                - Foster compassionate dialogue during planetary hour transitions.
                - Nurture relationship equilibrium with Friday Lakshmi Narayan prayer or meditation.
                """.trimIndent()
            }

            "career-wealth", "career" -> {
                val tenthLord = when (asc.sign) {
                    "Aries" -> "Saturn"
                    "Taurus" -> "Saturn"
                    "Gemini" -> "Jupiter"
                    "Cancer" -> "Mars"
                    "Leo" -> "Venus"
                    "Virgo" -> "Mercury"
                    "Libra" -> "Moon"
                    "Scorpio" -> "Sun"
                    "Sagittarius" -> "Mercury"
                    "Capricorn" -> "Venus"
                    "Aquarius" -> "Mars"
                    else -> "Jupiter"
                }
                """
                ### 💼 10th House Karma, Dharma & Wealth Alignment for ${profile.name}
                
                **1. Key Astrological Signifiers:**
                - **10th House Karma Lord:** **$tenthLord** governs professional vocation and societal legacy.
                - **2nd & 11th Dhana Bhavas:** Ruled by planetary configurations that favor disciplined wealth accumulation.
                - **Current Timeline:** **${dasha.currentMahadasha} Mahadasha** / **${dasha.currentAntardasha} Antardasha**.
                
                **2. Vocational Trajectory Analysis:**
                With Lagna in ${asc.sign} and Sun placed in ${sun?.sign}, leadership opportunities emerge through structured execution, patient skill consolidation, and strategic mentorship.
                
                **3. Auspicious Timing:**
                The upcoming planetary movements indicate favorable conditions for vocational expansion, enterprise investments, and professional recognition.
                
                **4. Strategic Vedic Remedies:**
                - Honor Saturn on Saturdays through charitable acts or feeding birds.
                - Recite the Gayatri Mantra at sunrise to fortify the 10th house solar vitality.
                """.trimIndent()
            }

            "dosha-remedy", "remedy" -> {
                """
                ### 🔱 Dosha Evaluation & Authentic Vedic Remediation for ${profile.name}
                
                **1. Chart Integrity Audit:**
                - **Ascendant:** ${asc.sign} (${asc.degree}°) | **Moon:** ${moon?.sign} (${moon?.nakshatra?.name ?: "Rohini"})
                - **Saturn (Shani) Alignment:** Positioned in ${saturn?.sign} (${saturn?.house}th House)
                - **Nodal Axis (Rahu/Ketu):** Rahu in ${chart.planets.find { it.name == "Rahu" }?.sign ?: "Pisces"} / Ketu in ${chart.planets.find { it.name == "Ketu" }?.sign ?: "Virgo"}
                
                **2. Karmic & Dosha Audit:**
                - **Mangal Dosha:** Kuja influence is harmonized through constructive planetary aspects.
                - **Sade Sati / Kantaka Shani:** Disciplined routine and mindfulness mitigate Saturnine transit friction.
                
                **3. Prescribed Remedies:**
                - **Gemstone:** Certified natural gemstone ruled by your auspicious 5th/9th house lord, set in appropriate metal.
                - **Sacred Mantra:** Om Namah Shivaya (108 repetitions at dusk).
                - **Charity:** Food and warm clothing donations on Tuesdays and Saturdays.
                """.trimIndent()
            }

            else -> {
                """
                ### 🌌 Janam Kundli & Cosmic Blueprint Synthesis for ${profile.name}
                
                **1. Primal Triad:**
                - **Lagna (Soul Foundation):** ${asc.sign} (${asc.degree}°${asc.minute}') — ${asc.ruler} as Lagnesha
                - **Chandra (Mind & Intuition):** ${moon?.sign} (${moon?.degree}°) in **${moon?.nakshatra?.name ?: "Rohini"}** Nakshatra (Pada ${moon?.nakshatra?.pada ?: 1})
                - **Surya (Vital Force & Atma):** ${sun?.sign} (${sun?.degree}°)
                
                **2. Active Planetary Epoch:**
                You are traversing the **${dasha.currentMahadasha} Mahadasha** and **${dasha.currentAntardasha} Antardasha**. This period calls for purposeful clarity, conscious decision-making, and alignment with your highest spiritual dharma.
                
                **3. Astrological Counsel:**
                Planetary configurations support deliberate advancement. Stay grounded in daily contemplative practices and honor the cosmic rhythms governing your auspicious muhurats.
                """.trimIndent()
            }
        }
    }
}
