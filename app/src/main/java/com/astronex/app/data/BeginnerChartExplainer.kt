package com.astronex.app.data

import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition

data class BeginnerHouseInsight(
    val houseNumber: Int,
    val title: String,
    val sign: String,
    val occupants: List<String>,
    val everydayMeaning: String,
    val chartSpecificNote: String
)

data class BeginnerPlanetInsight(
    val planetName: String,
    val symbol: String,
    val technicalSummary: String,
    val traditionalMeaning: String,
    val simpleExplanation: String,
    val whyItMatters: String,
    val badge: String?,
    val isSupportive: Boolean
)

data class BeginnerObservationItem(
    val title: String,
    val technicalValue: String,
    val simpleMeaning: String,
    val accentType: String // "primary" | "positive" | "caution"
)

data class BeginnerTakeaway(
    val category: String,
    val summary: String
)

data class BeginnerChartExplanation(
    val isAvailable: Boolean,
    val unavailableMessage: String?,
    val overallSummary: String,
    val corePatternBullets: List<String>,
    val houseInsights: List<BeginnerHouseInsight>,
    val planetInsights: List<BeginnerPlanetInsight>,
    val observations: List<BeginnerObservationItem>,
    val strengths: List<String>,
    val attentionAreas: List<String>,
    val takeaways: List<BeginnerTakeaway>
)

/**
 * Pure Kotlin generator for beginner-friendly, plain-language birth chart explanations.
 * All outputs are strictly computed from the user's actual calculated [NatalChart] data.
 * Never fabricates placements or predictions.
 */
object BeginnerChartExplainer {

    private val HOUSE_EVERYDAY_MEANINGS = mapOf(
        1 to ("Self & Personality" to "Your personality, appearance, first impressions, and how you approach new situations in life."),
        2 to ("Money, Savings & Voice" to "Your personal finances, savings habits, family values, and the way you speak."),
        3 to ("Communication & Courage" to "Everyday communication, short trips, writing, hands-on skills, courage, and siblings."),
        4 to ("Home & Emotional Security" to "Your home environment, mother or nurturing figures, inner peace, comfort, and property."),
        5 to ("Creativity, Learning & Joy" to "Creativity, hobbies, romance, formal education, self-expression, and children."),
        6 to ("Work Routine & Health" to "Daily routines, service, job responsibilities, problem-solving, and health habits."),
        7 to ("Marriage & Partnerships" to "Committed relationships, marriage, business partnerships, and how you deal with others one-on-one."),
        8 to ("Change & Shared Resources" to "Major life transitions, resilience, shared money or inheritance, research, and deep personal growth."),
        9 to ("Growth, Travel & Beliefs" to "Higher education, long journeys, mentors, philosophy, ethics, and your broader worldview."),
        10 to ("Career & Reputation" to "Your career path, long-term ambitions, leadership, achievements, and public reputation."),
        11 to ("Friends & Financial Gains" to "Friendships, community networks, teamwork, hopes, and gains earned through your efforts."),
        12 to ("Rest, Privacy & Spirituality" to "Rest, private time, spirituality, expenses, letting go, and connections to distant places.")
    )

    private val PLANET_SIMPLE_ROLE = mapOf(
        "Sun" to "represents your core identity, vitality, confidence, and desire to shine",
        "Moon" to "represents your emotions, daily habits, inner comfort, and how you react from the heart",
        "Mercury" to "represents how you think, learn, speak, write, and solve everyday problems",
        "Venus" to "represents love, harmony, beauty, comfort, art, and how you connect socially",
        "Mars" to "represents your drive, energy, courage, ambition, and how you handle conflict",
        "Jupiter" to "represents wisdom, optimism, learning, generosity, and areas where you seek growth",
        "Saturn" to "represents discipline, patience, responsibility, structure, and long-term lessons",
        "Rahu" to "represents strong curiosity, ambition, unconventional paths, and areas where you push boundaries",
        "Ketu" to "represents intuition, detachment, past habits, quiet reflection, and letting go of excess"
    )

    private val SIGN_SIMPLE_STYLE = mapOf(
        "Aries" to "direct, energetic, and ready to take initiative",
        "Taurus" to "steady, practical, and appreciative of comfort and security",
        "Gemini" to "curious, adaptable, and focused on ideas and communication",
        "Cancer" to "caring, protective, and guided by emotion and home ties",
        "Leo" to "warm, expressive, and drawn to creativity and leadership",
        "Virgo" to "organized, thoughtful, and attentive to useful details",
        "Libra" to "balanced, diplomatic, and focused on fairness and harmony",
        "Scorpio" to "intense, private, perceptive, and emotionally resilient",
        "Sagittarius" to "optimistic, open-minded, and eager to explore big ideas",
        "Capricorn" to "ambitious, patient, realistic, and focused on steady results",
        "Aquarius" to "independent, inventive, and interested in community and new thinking",
        "Pisces" to "imaginative, compassionate, intuitive, and reflective"
    )

    private val ELEMENT_SIMPLE_STYLE = mapOf(
        "Fire" to "enthusiastic, proactive, and motivated by action and inspiration",
        "Earth" to "grounded, practical, and focused on building steady, real-world results",
        "Air" to "communicative, curious, and focused on ideas, learning, and people",
        "Water" to "empathetic, intuitive, and guided by feelings and inner reflection"
    )

    private val MODALITY_SIMPLE_STYLE = mapOf(
        "Cardinal" to "preferring to start new projects and take the lead",
        "Fixed" to "preferring stability, loyalty, and seeing things through steadily",
        "Mutable" to "preferring flexibility, learning, and adapting when plans change"
    )

    fun simpleHouseMeaning(houseNumber: Int): String {
        return HOUSE_EVERYDAY_MEANINGS[houseNumber]?.second
            ?: "An important area of life shown in your chart."
    }

    fun simpleHouseTitle(houseNumber: Int): String {
        return HOUSE_EVERYDAY_MEANINGS[houseNumber]?.first ?: "Life Area"
    }

    fun simpleDignityNote(dignity: String): String = when (dignity) {
        "Exalted" -> "Very strong here — traditionally flows easily and supports positive effort"
        "Domicile" -> "At home here — traditionally comfortable, steady, and natural"
        "Debilitated" -> "More sensitive here — traditionally asks for patience, practice, and conscious care"
        else -> "Balanced here — its expression depends largely on your choices and surrounding placements"
    }

    fun explain(chart: NatalChart, lang: LanguageCode = LanguageCode.EN): BeginnerChartExplanation {
        if (chart.planets.isEmpty()) {
            return BeginnerChartExplanation(
                isAvailable = false,
                unavailableMessage = "Birth chart details are not available yet. Please enter your birth date, time, and place to see a personalized beginner explanation.",
                overallSummary = "",
                corePatternBullets = emptyList(),
                houseInsights = emptyList(),
                planetInsights = emptyList(),
                observations = emptyList(),
                strengths = emptyList(),
                attentionAreas = emptyList(),
                takeaways = emptyList()
            )
        }

        val sun = chart.planets.find { it.name == "Sun" }
        val moon = chart.planets.find { it.name == "Moon" }
        val mercury = chart.planets.find { it.name == "Mercury" }
        val venus = chart.planets.find { it.name == "Venus" }
        val mars = chart.planets.find { it.name == "Mars" }
        val jupiter = chart.planets.find { it.name == "Jupiter" }
        val saturn = chart.planets.find { it.name == "Saturn" }

        val ascSign = chart.ascendant.sign
        val ascSignLoc = LocaleUtils.translateSign(ascSign, lang)
        val moonSignLoc = moon?.let { LocaleUtils.translateSign(it.sign, lang) } ?: ""
        val sunSignLoc = sun?.let { LocaleUtils.translateSign(it.sign, lang) } ?: ""
        val domPlanetLoc = LocaleUtils.translatePlanet(chart.dominantPlanet, lang)
        val domElementStyle = ELEMENT_SIMPLE_STYLE[chart.dominantElement] ?: "balanced across different energies"
        val domModalityStyle = MODALITY_SIMPLE_STYLE[chart.dominantModality] ?: "adapting as life unfolds"

        val houseGroups = chart.planets.groupBy { it.house }.toSortedMap()
        val busiestHouseEntry = houseGroups.maxByOrNull { it.value.size }
        val retrogradePlanets = chart.planets.filter { it.isRetrograde }
        val combustPlanets = chart.planets.filter { it.isCombust }
        val strongPlanets = chart.planets.filter { it.dignity == "Exalted" || it.dignity == "Domicile" }
        val sensitivePlanets = chart.planets.filter { it.dignity == "Debilitated" }

        // A. Overall Summary
        val systemLabel = if (chart.system.equals("tropical", ignoreCase = true)) {
            "Western (Tropical)"
        } else {
            "Vedic (Sidereal)"
        }
        val overallSummary = buildString {
            append("Your $systemLabel birth chart is a traditional snapshot of where the sky's planets appeared at the moment you were born. ")
            append("It starts with $ascSignLoc rising on the horizon (your Ascendant — how you naturally meet the world)")
            if (moon != null) {
                append(", your Moon in $moonSignLoc in House ${moon.house} (your emotional side)")
            }
            if (sun != null) {
                append(", and your Sun in $sunSignLoc in House ${sun.house} (your core self)")
            }
            append(". Overall, your chart leans toward ${chart.dominantElement} energy ($domElementStyle) and a ${chart.dominantModality} approach ($domModalityStyle).")
        }

        val corePatternBullets = buildList {
            add("Leading energy: $domPlanetLoc is your dominant planet, shaping the overall tone of your chart.")
            if (busiestHouseEntry != null && busiestHouseEntry.value.size >= 2) {
                val hNum = busiestHouseEntry.key
                val names = busiestHouseEntry.value.joinToString(", ") { LocaleUtils.translatePlanet(it.name, lang) }
                add("Main focus area: ${busiestHouseEntry.value.size} planets ($names) gather in House $hNum (${simpleHouseTitle(hNum)}), placing extra life emphasis there.")
            } else {
                add("Balanced spread: Your planets are spread across different houses, pointing to varied interests across many life areas.")
            }
            if (strongPlanets.isNotEmpty()) {
                val names = strongPlanets.joinToString(", ") { LocaleUtils.translatePlanet(it.name, lang) }
                add("Natural strengths: $names sit in signs where they traditionally feel comfortable or strong.")
            }
            if (retrogradePlanets.isNotEmpty()) {
                val names = retrogradePlanets.joinToString(", ") { LocaleUtils.translatePlanet(it.name, lang) }
                add("Inward reflection: $names appear retrograde (moving backward from Earth's view), traditionally pointing to thoughtful, self-paced growth.")
            }
        }

        // B. Understanding Your Houses (ONLY actually occupied houses + Ascendant 1st house)
        val relevantHouseNumbers = (houseGroups.keys + setOf(1)).toSortedSet()
        val houseInsights = relevantHouseNumbers.map { hNum ->
            val houseCusp = chart.houses.find { it.house == hNum }
            val occupants = houseGroups[hNum].orEmpty()
            val signName = houseCusp?.sign ?: if (hNum == 1) ascSign else ""
            val occupantNames = occupants.map { LocaleUtils.translatePlanet(it.name, lang) }
            val note = when {
                hNum == 1 && occupants.isEmpty() ->
                    "Your chart begins here with ${LocaleUtils.translateSign(signName, lang)}. No planets sit directly in House 1, so its ruler (${LocaleUtils.translatePlanet(chart.ascendant.ruler, lang)}) helps describe your natural style."
                occupants.size == 1 -> {
                    val p = occupants.first()
                    "${LocaleUtils.translatePlanet(p.name, lang)} sits in this house in ${LocaleUtils.translateSign(p.sign, lang)}, bringing extra focus to ${simpleHouseTitle(hNum).lowercase()}."
                }
                else ->
                    "${occupants.size} planets (${occupantNames.joinToString(", ")}) share this house, making ${simpleHouseTitle(hNum).lowercase()} a major theme in your chart."
            }
            BeginnerHouseInsight(
                houseNumber = hNum,
                title = simpleHouseTitle(hNum),
                sign = LocaleUtils.translateSign(signName, lang),
                occupants = occupantNames,
                everydayMeaning = simpleHouseMeaning(hNum),
                chartSpecificNote = note
            )
        }

        // C. Planetary Placement Interpretation (for every planet actually in the chart)
        val planetInsights = chart.planets.map { p ->
            val pLoc = LocaleUtils.translatePlanet(p.name, lang)
            val sLoc = LocaleUtils.translateSign(p.sign, lang)
            val role = PLANET_SIMPLE_ROLE[p.name] ?: "adds its own traditional influence"
            val signStyle = SIGN_SIMPLE_STYLE[p.sign] ?: "expressive in its own style"
            val houseArea = simpleHouseMeaning(p.house)
            val digNote = simpleDignityNote(p.dignity)
            val badge = buildList {
                if (p.dignity == "Exalted" || p.dignity == "Domicile") add(LocaleUtils.translateDignity(p.dignity, lang))
                if (p.dignity == "Debilitated") add("Needs Care")
                if (p.isRetrograde) add("Retrograde (Inward)")
                if (p.isCombust) add("Close to Sun")
            }.joinToString(" • ").ifEmpty { null }

            val simpleExp = buildString {
                append("$pLoc $role. Because it sits in $sLoc, it tends to act in a way that is $signStyle. ")
                append("Placed in House ${p.house}, this energy mainly shows up in: $houseArea")
                if (p.isRetrograde) {
                    append(" Because it is retrograde (appears to move backward from Earth), this theme often develops through reflection and second tries.")
                }
                if (p.isCombust) {
                    append(" Because it sits very close to the Sun (combust), its qualities can feel strongly tied to your sense of purpose or pride.")
                }
            }

            BeginnerPlanetInsight(
                planetName = pLoc,
                symbol = p.symbol,
                technicalSummary = "$pLoc in $sLoc (${p.degree}° ${p.minute}') • House ${p.house}",
                traditionalMeaning = digNote,
                simpleExplanation = simpleExp,
                whyItMatters = "Look to this placement whenever you reflect on how you handle ${simpleHouseTitle(p.house).lowercase()}.",
                badge = badge,
                isSupportive = p.dignity != "Debilitated"
            )
        }

        // D. Important Chart Observations (Ascendant, Moon, Sun, Yogas, Aspects)
        val yogas = try { AstrologyCalculator.detectChartYogas(chart) } catch (_: Exception) { emptyList() }
        val harmoniousAspects = chart.aspects.filter { it.isHarmonious }.take(3)
        val challengingAspects = chart.aspects.filter { !it.isHarmonious }.take(3)

        val observations = buildList {
            add(
                BeginnerObservationItem(
                    title = "Ascendant (Rising Sign)",
                    technicalValue = "$ascSignLoc (${chart.ascendant.degree}° ${chart.ascendant.minute}') • Ruled by ${LocaleUtils.translatePlanet(chart.ascendant.ruler, lang)}",
                    simpleMeaning = "This is the sign on the eastern horizon at your birth. It acts like your front door — describing your first impression and approach to life: ${SIGN_SIMPLE_STYLE[ascSign] ?: "distinct and personal"}.",
                    accentType = "primary"
                )
            )
            if (moon != null) {
                val nakText = moon.nakshatra?.let { " in ${LocaleUtils.translateNakshatra(it.name, lang)} star group (Pada ${it.pada})" } ?: ""
                add(
                    BeginnerObservationItem(
                        title = "Moon Placement (Mind & Feelings)",
                        technicalValue = "$moonSignLoc • House ${moon.house}$nakText",
                        simpleMeaning = "In Vedic astrology, the Moon reflects your everyday mood, emotional comfort, and instincts. Here your emotional style leans toward being ${SIGN_SIMPLE_STYLE[moon.sign] ?: "thoughtful"}, focused on ${simpleHouseTitle(moon.house).lowercase()}.",
                        accentType = "primary"
                    )
                )
            }
            if (sun != null) {
                add(
                    BeginnerObservationItem(
                        title = "Sun Placement (Core Identity)",
                        technicalValue = "$sunSignLoc • House ${sun.house}",
                        simpleMeaning = "The Sun highlights where you seek confidence, respect, and vitality. With the Sun in $sunSignLoc in House ${sun.house}, your core drive centers on ${simpleHouseTitle(sun.house).lowercase()}.",
                        accentType = "primary"
                    )
                )
            }
            if (yogas.isNotEmpty()) {
                yogas.take(3).forEach { y ->
                    add(
                        BeginnerObservationItem(
                            title = "Special Combination: ${y.name}",
                            technicalValue = y.planetsInvolved.joinToString(" + ") { LocaleUtils.translatePlanet(it, lang) } +
                                " (House ${y.housesInvolved.joinToString(", ")})",
                            simpleMeaning = "In traditional astrology, this planetary pattern (Yoga) points to: ${y.lifeImpact}",
                            accentType = "positive"
                        )
                    )
                }
            }
            if (harmoniousAspects.isNotEmpty()) {
                val a = harmoniousAspects.first()
                add(
                    BeginnerObservationItem(
                        title = "Supportive Aspect Pattern",
                        technicalValue = "${LocaleUtils.translatePlanet(a.planet1, lang)} & ${LocaleUtils.translatePlanet(a.planet2, lang)} (${a.type}, ${a.orb}° gap)",
                        simpleMeaning = "These two planets work together smoothly in your chart, making their combined themes easier to balance.",
                        accentType = "positive"
                    )
                )
            }
            if (challengingAspects.isNotEmpty()) {
                val a = challengingAspects.first()
                add(
                    BeginnerObservationItem(
                        title = "Growth Aspect Pattern",
                        technicalValue = "${LocaleUtils.translatePlanet(a.planet1, lang)} & ${LocaleUtils.translatePlanet(a.planet2, lang)} (${a.type}, ${a.orb}° gap)",
                        simpleMeaning = "These planets pull in slightly different directions, which traditionally encourages learning balance and patience over time.",
                        accentType = "caution"
                    )
                )
            }
        }

        val strengths = buildList {
            add("Your ${chart.dominantElement} element focus supports being $domElementStyle.")
            if (strongPlanets.isNotEmpty()) {
                strongPlanets.forEach { p ->
                    add("${LocaleUtils.translatePlanet(p.name, lang)} in ${LocaleUtils.translateSign(p.sign, lang)} (House ${p.house}) is traditionally strong for ${simpleHouseTitle(p.house).lowercase()}.")
                }
            }
            if (yogas.isNotEmpty()) {
                add("${yogas.size} traditional supportive combination(s) detected (${yogas.take(2).joinToString(", ") { it.name }}).")
            }
            if (harmoniousAspects.isNotEmpty()) {
                add("${chart.aspects.count { it.isHarmonious }} harmonious planet angle(s) help different parts of life cooperate.")
            }
        }

        val attentionAreas = buildList {
            sensitivePlanets.forEach { p ->
                add("${LocaleUtils.translatePlanet(p.name, lang)} in ${LocaleUtils.translateSign(p.sign, lang)} (House ${p.house}) asks for steady patience in ${simpleHouseTitle(p.house).lowercase()}.")
            }
            if (retrogradePlanets.isNotEmpty()) {
                add("${retrogradePlanets.size} retrograde planet(s) (${retrogradePlanets.joinToString(", ") { LocaleUtils.translatePlanet(it.name, lang) }}) may take longer to feel clear — patience and review help.")
            }
            if (combustPlanets.isNotEmpty()) {
                add("${combustPlanets.joinToString(", ") { LocaleUtils.translatePlanet(it.name, lang) }} sits close to the Sun; avoid letting pride overshadow calm judgment.")
            }
            if (challengingAspects.isNotEmpty()) {
                add("Some planet angles create healthy tension that rewards clear communication and balance.")
            }
            if (isEmpty()) {
                add("No major tension flags stand out in the main planetary dignities — keeping steady daily habits helps you make the most of your chart.")
            }
        }

        // E. Simple Key Takeaways (computed dynamically from the actual chart houses/planets)
        fun houseSummaryLine(targetHouses: List<Int>, fallbackPlanet: PlanetPosition?, label: String): String {
            val found = chart.planets.filter { it.house in targetHouses }
            return if (found.isNotEmpty()) {
                val desc = found.joinToString(" and ") { p ->
                    "${LocaleUtils.translatePlanet(p.name, lang)} in ${LocaleUtils.translateSign(p.sign, lang)} (House ${p.house})"
                }
                "Focus here comes from $desc, suggesting a style that is ${SIGN_SIMPLE_STYLE[found.first().sign] ?: "thoughtful"} in $label."
            } else if (fallbackPlanet != null) {
                "Your $label tone connects with ${LocaleUtils.translatePlanet(fallbackPlanet.name, lang)} in ${LocaleUtils.translateSign(fallbackPlanet.sign, lang)} (House ${fallbackPlanet.house}), favoring steady progress."
            } else {
                "This area is governed quietly by your chart's rising sign ($ascSignLoc), supporting gradual growth."
            }
        }

        val takeaways = listOf(
            BeginnerTakeaway(
                category = "Personality & Nature",
                summary = "$ascSignLoc rising with a ${moon?.let { LocaleUtils.translateSign(it.sign, lang) } ?: ascSignLoc} Moon gives you a ${SIGN_SIMPLE_STYLE[ascSign] ?: "distinct"} outer style and a ${moon?.let { SIGN_SIMPLE_STYLE[it.sign] } ?: "calm"} inner emotional side."
            ),
            BeginnerTakeaway(
                category = "Career & Work",
                summary = houseSummaryLine(listOf(10, 6), saturn ?: sun, "career and daily work")
            ),
            BeginnerTakeaway(
                category = "Relationships",
                summary = houseSummaryLine(listOf(7, 5), venus ?: moon, "relationships and partnerships")
            ),
            BeginnerTakeaway(
                category = "Money & Finances",
                summary = houseSummaryLine(listOf(2, 11), jupiter ?: venus, "money, savings, and gains")
            ),
            BeginnerTakeaway(
                category = "Education & Personal Growth",
                summary = houseSummaryLine(listOf(5, 9, 4), mercury ?: jupiter, "learning and personal growth")
            ),
            BeginnerTakeaway(
                category = "General Life Themes",
                summary = if (busiestHouseEntry != null && busiestHouseEntry.value.size >= 2) {
                    "Your busiest life area is House ${busiestHouseEntry.key} (${simpleHouseTitle(busiestHouseEntry.key)}), balanced by your $domPlanetLoc-led, ${chart.dominantElement}-element energy."
                } else {
                    "Your chart blends ${chart.dominantElement} energy (${domElementStyle}) with a $domModalityStyle rhythm across many balanced life areas."
                }
            )
        )

        return BeginnerChartExplanation(
            isAvailable = true,
            unavailableMessage = null,
            overallSummary = overallSummary,
            corePatternBullets = corePatternBullets,
            houseInsights = houseInsights,
            planetInsights = planetInsights,
            observations = observations,
            strengths = strengths,
            attentionAreas = attentionAreas,
            takeaways = takeaways
        )
    }
}
