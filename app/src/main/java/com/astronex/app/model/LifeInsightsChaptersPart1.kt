package com.astronex.app.model

import com.astronex.app.data.AstrologyCalculator
import java.util.Locale

internal object LifeInsightsChaptersPart1 {

    fun buildChapters1To5(ctx: ReportChartContext): List<GeneratedReportChapter> {
        val asc = ctx.chart.ascendant
        val sun = ctx.planet("Sun")
        val moon = ctx.planet("Moon")
        val mars = ctx.planet("Mars")
        val mercury = ctx.planet("Mercury")
        val jupiter = ctx.planet("Jupiter")
        val venus = ctx.planet("Venus")
        val saturn = ctx.planet("Saturn")
        val lagnaLordPos = ctx.planet(asc.ruler)
        val deg = ReportContextHelper.formatDegMin(asc.degree, asc.minute)

        val ch1 = GeneratedReportChapter(
            chapterNumber = 1,
            title = "Ascendant (Lagna), Physical Vitality & Core Identity Matrix",
            subtitle = "The rising horizon of ${asc.sign}, Lagna Lord ${asc.ruler}, and your outer interface with life",
            executiveSummary = "At birth, ${asc.sign} rose on the eastern horizon at $deg, placing ${asc.ruler} in ${lagnaLordPos?.sign ?: asc.sign} (House ${lagnaLordPos?.house ?: 1}, ${lagnaLordPos?.dignity ?: "Balanced"}). Together with your ${ctx.chart.dominantElement} elemental emphasis, this establishes how you initiate action, sustain vitality, and project natural authority.",
            contentParagraphs = listOf(
                "In classical Parashari Jyotish, the Ascendant (Lagna) represents Tanu Bhava—the physical vessel, constitutional vitality, instinctual temperament, and the primary lens through which your consciousness engages the external world. While the Sun illuminates inner purpose and the Moon registers emotional memory, the Lagna establishes the entire architecture of the twelve houses. Every house theme, planetary friendship, and functional benefic or malefic assignment in ${ctx.profile.name}'s horoscope is calculated relative to ${asc.sign} rising at $deg.",
                "With ${asc.sign} (${asc.element} element, ruled by ${asc.ruler}) anchoring the 1st House, your foundational approach to life reflects ${asc.element.lowercase()} intelligence: you tend to respond to new circumstances with ${elementBehavioralPhrase(asc.element)}. Physically and psychologically, the 1st House acts as the helm of the chart; when your daily routines respect your constitutional rhythm, challenges in other houses remain manageable and constructive.",
                "Because the strength of the 1st House depends heavily on the condition of its ruler, Lagna Lord ${asc.ruler} is one of the most decisive placements in your horoscope. In your sidereal chart, ${asc.ruler} is stationed in ${lagnaLordPos?.sign ?: asc.sign} within House ${lagnaLordPos?.house ?: 1} at ${ReportContextHelper.formatDegMin(lagnaLordPos?.degree ?: 0, lagnaLordPos?.minute ?: 0)}, carrying ${lagnaLordPos?.dignity ?: "Neutral"} dignity${if (lagnaLordPos?.isRetrograde == true) " in retrograde motion" else ""}${if (lagnaLordPos?.isCombust == true) " and solar proximity (combust)" else ""}. Placing the Lagna Lord in House ${lagnaLordPos?.house ?: 1} naturally channels your core identity, personal motivation, and visible life effort into the affairs of ${ctx.house(lagnaLordPos?.house ?: 1)?.theme?.substringAfter("— ") ?: "personal growth"}.",
                "Equally revealing is the planetary population of the 1st House itself. ${firstHouseOccupancyNarrative(ctx)} Your overall elemental distribution measures Fire ${ctx.chart.elementBalance.fire}%, Earth ${ctx.chart.elementBalance.earth}%, Air ${ctx.chart.elementBalance.air}%, and Water ${ctx.chart.elementBalance.water}%, with ${ctx.chart.dominantModality} modality leading at ${dominantModalityPercent(ctx)}%. In practical terms, this blend describes a temperament that relies predominantly on ${ctx.chart.dominantElement.lowercase()} motivation while mobilizing ${ctx.chart.dominantModality.lowercase()} pacing when pursuing long-term commitments.",
                "During planetary periods (Dashas) or transits that activate ${asc.ruler} or transit across ${asc.sign}, questions of personal direction, posture, reputation, and physical stamina take center stage. Supporting your 1st House does not require dramatic gestures; consistent sleep hygiene, steady nutrition suited to your constitution, and clear alignment between personal values and outward commitments reinforce the entire twelve-house structure."
            ),
            tables = listOf(
                ReportTable(
                    title = "Primal Identity & Constitutional Factors",
                    headers = listOf("Astrological Factor", "Calculated Result", "Interpretation"),
                    rows = listOf(
                        listOf("Ascendant (Lagna)", "${asc.sign} ($deg)", "Defines 1st House posture, temperament, and outward charisma."),
                        listOf("Lagna Lord Placement", "${asc.ruler} in ${lagnaLordPos?.sign ?: asc.sign} (H${lagnaLordPos?.house ?: 1})", "${lagnaLordPos?.dignity ?: "Balanced"} dignity channels core energy into House ${lagnaLordPos?.house ?: 1} affairs."),
                        listOf("Elemental Balance", "F ${ctx.chart.elementBalance.fire}% | E ${ctx.chart.elementBalance.earth}% | A ${ctx.chart.elementBalance.air}% | W ${ctx.chart.elementBalance.water}%", "${ctx.chart.dominantElement} leads instinctive response and daily energy output."),
                        listOf("Modality Emphasis", "Card ${ctx.chart.modalityBalance.cardinal}% | Fix ${ctx.chart.modalityBalance.fixed}% | Mut ${ctx.chart.modalityBalance.mutable}%", "${ctx.chart.dominantModality} rhythm governs how goals are initiated or sustained."),
                        listOf("Midheaven (MC)", "${ctx.chart.midheaven.sign} ${ReportContextHelper.formatDegMin(ctx.chart.midheaven.degree, ctx.chart.midheaven.minute)}", "Marks the meridian zenith shaping public standing and visibility.")
                    ),
                    columnWeights = listOf(1.1f, 1.35f, 1.65f)
                )
            ),
            traditionalInsights = listOf(
                "Classical Jyotish assigns supreme importance to the Lagna and Lagna Lord: a dignified Lagna Lord stabilizes the chart even when secondary obstacles arise.",
                "The Sanskrit term Tanu Bhava links physical vitality directly to mental resolve, teaching that consistent daily habits strengthen every house downstream.",
                "Planets positioned in or aspecting the 1st House visibly color first impressions, speech tone, and leadership presence."
            ),
            practicalGuidance = listOf(
                "Anchor your mornings with 10 minutes of mindful breathing and physical stretching to keep ${asc.element.lowercase()} vitality balanced.",
                "Evaluate major life commitments against the priorities of House ${lagnaLordPos?.house ?: 1}, where your Lagna Lord ${asc.ruler} naturally seeks fulfillment.",
                "When feeling scattered, return to simple structural routines before taking on new obligations."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.NORTH_INDIAN_D1,
                title = "North Indian Diamond Kundli (D1 Lagna Chart)",
                caption = "Sidereal Whole-Sign house layout anchored by ${asc.sign} in House 1 (top diamond).",
                chart = ctx.chart
            ),
            chapterConclusion = "Your ${asc.sign} Lagna and ${asc.ruler} in House ${lagnaLordPos?.house ?: 1} establish an authentic, resilient foundation. Honoring both your dominant ${ctx.chart.dominantElement.lowercase()} drive and disciplined daily cadence enables clear leadership across all subsequent areas of the chart."
        )

        val moonNak = moon?.nakshatra
        val ch2 = GeneratedReportChapter(
            chapterNumber = 2,
            title = "Natal Moon (Chandra Rashi), Nakshatra Pada & Emotional Psyche",
            subtitle = "Manas, subconscious memory, and lunar nourishment in ${moon?.sign ?: "Leo"}",
            executiveSummary = "Your Natal Moon resides in ${moon?.sign ?: "Leo"} (House ${moon?.house ?: 1}) at ${ReportContextHelper.formatDegMin(moon?.degree ?: 0, moon?.minute ?: 0)}, inside ${moonNak?.name ?: "Magha"} Nakshatra (Pada ${moonNak?.pada ?: 1}), ruled by ${moonNak?.lord ?: "Ketu"}. This lunar placement governs emotional processing, intuition, maternal comfort, and your birth Vimshottari clock.",
            contentParagraphs = listOf(
                "In Vedic astrology, the Moon (Chandra) holds co-equal significance with the Ascendant because it rules Manas—the sensory, feeling, and habit-forming mind. While intellect analyzes data, the Moon determines what feels safe, inspiring, or emotionally depleting. For ${ctx.profile.name}, the Moon is stationed in ${moon?.sign ?: "Leo"} in House ${moon?.house ?: 1} (${moon?.dignity ?: "Balanced"} dignity), coloring your inner emotional sanctuary with ${signEmotionalQuality(moon?.sign ?: "Leo")}.",
                "Even finer psychological nuance comes from the 27 Nakshatras (lunar mansions). Your Moon occupies ${moonNak?.name ?: "Magha"} Nakshatra (${moonNak?.sanskritName ?: ""}), Pada ${moonNak?.pada ?: 1}, spanning degrees ruled by ${moonNak?.lord ?: "Ketu"} and presided over by ${moonNak?.deity ?: "Pitris"}. Symbolized by ${moonNak?.symbol ?: "Sacred Symbol"} and carrying a ${moonNak?.quality ?: "distinctive"} quality, this star imprints your instinctive reactions, creative imagination, and unspoken relational needs.",
                "The house placement of the Moon—House ${moon?.house ?: 1} (${ctx.house(moon?.house ?: 1)?.theme?.substringAfter("— ") ?: "personal life"})—shows where your heart continually seeks belonging and renewal. Additionally, rotating the entire horoscope with the Moon as House 1 (Chandra Lagna) acts as a parallel psychological chart: any planet forming Kendra (1, 4, 7, 10) or Trikona (1, 5, 9) angles from your ${moon?.sign ?: "Leo"} Moon strongly shapes how opportunities feel subjectively.",
                "Let us examine how other planets converse with your Moon. ${lunarSupportNarrative(ctx)} Meanwhile, your Janma Nakshatra determines your starting Vimshottari Mahadasha lord (${ctx.dasha.birthNakshatraLord}) with ${ctx.dasha.balanceYearsAtBirth} years remaining at birth, linking your emotional nature directly to the unfolding sequence of life chapters.",
                "Because the Moon waxes and wanes rapidly across the twelve signs every 27.3 days, lunar mindfulness provides immediate practical leverage. Noticing how emotional clarity shifts around Full Moon (Purnima) and New Moon (Amavasya), and honoring quiet evenings when the transit Moon crosses your 8th house from Natal Moon (Chandrashtama), prevents unnecessary reactivity."
            ),
            tables = listOf(
                ReportTable(
                    title = "Chandra Rashi & Janma Nakshatra Attributes",
                    headers = listOf("Lunar Parameter", "Calculated Value", "Psychological & Traditional Meaning"),
                    rows = listOf(
                        listOf("Janma Rashi (Moon Sign)", "${moon?.sign ?: "Leo"} • ${ReportContextHelper.formatDegMin(moon?.degree ?: 0, moon?.minute ?: 0)}", "House ${moon?.house ?: 1} placement (${moon?.dignity ?: "Balanced"}); governs emotional comfort."),
                        listOf("Janma Nakshatra & Pada", "${moonNak?.name ?: "Magha"} — Pada ${moonNak?.pada ?: 1}", "Star Lord: ${moonNak?.lord ?: "Ketu"} • Presiding Deity: ${moonNak?.deity ?: "Pitris"}."),
                        listOf("Temperament Metadata", "Gana: ${moonNak?.gana ?: "Manushya"} | Nadi: ${moonNak?.nadi ?: "Madhya"}", "Yoni: ${moonNak?.yoni ?: "Standard"} • Syllable: ${moonNak?.syllableRoman ?: "Va"} (${moonNak?.syllableDevanagari ?: "व"})."),
                        listOf("Birth Dasha Seed", "${ctx.dasha.birthNakshatraLord} (${ctx.dasha.balanceYearsAtBirth} yrs)", "Remaining planetary balance active from birth date ${ctx.profile.birthDate}."),
                        listOf("Lunar House From Lagna", "House ${moon?.house ?: 1}", ctx.house(moon?.house ?: 1)?.theme ?: "Emotional foundation.")
                    ),
                    columnWeights = listOf(1.1f, 1.3f, 1.7f)
                )
            ),
            traditionalInsights = listOf(
                "Chandra Lagna (reading houses from the Moon sign) reveals the internal emotional script behind external accomplishments.",
                "Jupiter in angular Kendra (1, 4, 7, 10) from the Moon creates Gaja Kesari resonance, cushioning difficult periods with wisdom and goodwill.",
                "The deity of your birth Nakshatra (${moonNak?.deity ?: "Pitris"}) symbolizes qualities of grace and strength that nourish the mind during meditation."
            ),
            practicalGuidance = listOf(
                "Protect uninterrupted sleep and hydration, as lunar steadiness underpins focus and emotional warmth.",
                "Journal major decisions during calm daytime hours rather than late at night when Manas fluctuates.",
                "Observe simple gratitude on Mondays or Purnima evenings to settle nervous tension."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.SOUTH_INDIAN_D1,
                title = "South Indian Fixed-Sign Kundli (D1)",
                caption = "Fixed zodiac sign grid highlighting ${asc.sign} Lagna and ${moon?.sign ?: "Leo"} Moon.",
                chart = ctx.chart
            ),
            chapterConclusion = "Anchored in ${moon?.sign ?: "Leo"} and ${moonNak?.name ?: "Magha"} Nakshatra, your emotional landscape thrives on sincerity, quiet reflection, and constructive intuition."
        )

        val sunNak = sun?.nakshatra
        val strongPlanet = ctx.shadbala.maxByOrNull { it.percentage }
        val modPlanet = ctx.shadbala.minByOrNull { it.percentage }
        val ch3 = GeneratedReportChapter(
            chapterNumber = 3,
            title = "Solar Atman, Planetary Dignities & Sixfold Shadbala Strength",
            subtitle = "Evaluating Surya's vitality alongside Shadbala Rupas across all classical Grahas",
            executiveSummary = "The Sun illuminates ${sun?.sign ?: "Virgo"} in House ${sun?.house ?: 1} (${sun?.dignity ?: "Balanced"}), while sixfold Shadbala analysis identifies ${strongPlanet?.planet ?: "Jupiter"} (${strongPlanet?.totalRupas ?: 7.0} Rupas / ${strongPlanet?.percentage ?: 85}%) as your strongest planetary pillar and ${modPlanet?.planet ?: "Saturn"} (${modPlanet?.totalRupas ?: 5.0} Rupas / ${modPlanet?.percentage ?: 65}%) as an area built through steady persistence.",
            contentParagraphs = listOf(
                "If the Moon governs fluctuating feelings, Surya (the Sun) represents Atman—steady conscious purpose, moral integrity, willpower, and creative leadership. In your sidereal chart, the Sun occupies ${sun?.sign ?: "Virgo"} at ${ReportContextHelper.formatDegMin(sun?.degree ?: 0, sun?.minute ?: 0)} in House ${sun?.house ?: 1} within ${sunNak?.name ?: "Uttara Phalguni"} Nakshatra (Pada ${sunNak?.pada ?: 1}). Here, Surya carries ${sun?.dignity ?: "Neutral"} dignity, shaping how effortlessly you claim visibility, uphold ethical standards, and take initiative in House ${sun?.house ?: 1} arenas.",
                "Beyond sign placement alone, Maharishi Parashara formulated Shadbala (Sixfold Strength) to measure how powerfully each of the seven classical planets can manifest its promises in lived experience. Shadbala integrates Sthana Bala (positional dignity such as exaltation or own sign), Dig Bala (directional strength across East/1st, South/10th, West/7th, North/4th angles), Kala Bala (temporal power), Cheshta Bala (motional vitality including retrograde brilliance), Naisargika Bala (natural luminosity), and Drik Bala (planetary aspects).",
                "In your chart, ${strongPlanet?.planet ?: "Jupiter"} achieves the highest Shadbala score at ${strongPlanet?.totalRupas ?: 7.2} Rupas (${strongPlanet?.percentage ?: 90}% benchmark), signifying that matters ruled by ${strongPlanet?.planet ?: "Jupiter"} and House ${ctx.planet(strongPlanet?.planet ?: "Jupiter")?.house ?: 1} receive dependable energetic backing. Conversely, ${modPlanet?.planet ?: "Saturn"} registers ${modPlanet?.totalRupas ?: 5.1} Rupas (${modPlanet?.percentage ?: 64}%), which does not denote misfortune—rather, it marks a domain where skill, patience, and deliberate habits compound results over time instead of arriving effortlessly.",
                "We also audit planetary combustion (Asta) and retrogression (Vakri). ${retroAndCombustNarrative(ctx)} Additionally, the full planetary ephemeris table below maps every Graha's exact sidereal degree, house, Nakshatra, and dignity so you can trace every interpretation directly back to astronomical coordinates."
            ),
            tables = listOf(
                ReportContextHelper.planetaryPositionsTable(ctx),
                ReportContextHelper.shadbalaTable(ctx)
            ),
            traditionalInsights = listOf(
                "High Shadbala equips a planet to sustain its significations under pressure, while moderate Shadbala rewards conscious training and consistency.",
                "Directional strength (Dig Bala) peaks when Jupiter or Mercury occupy House 1, Sun or Mars occupy House 10, Moon or Venus occupy House 4, and Saturn occupies House 7.",
                "Retrograde planets exhibit elevated Cheshta Bala, turning energy inward into deep reflection, revision, and unconventional mastery."
            ),
            practicalGuidance = listOf(
                "Rely on your top Shadbala strengths (${ctx.shadbala.sortedByDescending { it.percentage }.take(2).joinToString(" & ") { it.planet }}) when initiating ambitious initiatives.",
                "For any retrograde or combust planet in your table, allow extra review time before signing irreversible commitments.",
                "Greet early morning sunlight outdoors for 5–10 minutes to attune daily energy with solar clarity."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.SHADBALA_BAR,
                title = "Shadbala Sixfold Planetary Strength Profile",
                caption = "Calculated total Rupas and percentage capacity across Sun through Saturn.",
                chart = ctx.chart,
                shadbala = ctx.shadbala
            ),
            chapterConclusion = "Understanding planetary dignity alongside Shadbala prevents one-dimensional reading: you can lean naturally on your strongest Grahas while patiently cultivating steadier structure where reserves are moderate."
        )

        val ch4 = GeneratedReportChapter(
            chapterNumber = 4,
            title = "Complete 12-House Bhava & Purushartha Quadrant Architecture",
            subtitle = "Mapping Dharma, Artha, Kama, and Moksha across all twelve houses and Bhava Chalit cusps",
            executiveSummary = "Your ${asc.sign} Lagna organizes all twelve life arenas into four classic Purushartha triads: Dharma (1, 5, 9), Artha (2, 6, 10), Kama (3, 7, 11), and Moksha (4, 8, 12). Sripati Bhava Chalit comparison reveals ${bhavaShiftSummary(ctx)}.",
            contentParagraphs = listOf(
                "A birth chart divides the 360-degree ecliptic into twelve Bhavas (houses), each symbolizing a concrete arena of human experience—from health and wealth to partnerships, career legacy, and inner peace. Vedic tradition organizes these twelve houses into four harmonious quests (Purusharthas): Dharma (purpose and ethics in Houses 1, 5, 9), Artha (resources, service, and livelihood in Houses 2, 6, 10), Kama (effort, alliance, and fulfillment in Houses 3, 7, 11), and Moksha (emotional sanctuary, transformation, and liberation in Houses 4, 8, 12).",
                "Your Dharma Trikona (Houses 1, 5, 9) spans ${ctx.house(1)?.sign}, ${ctx.house(5)?.sign}, and ${ctx.house(9)?.sign}, governed by ${ctx.lordOfHouse(1)}, ${ctx.lordOfHouse(5)}, and ${ctx.lordOfHouse(9)}. ${trikonaNarrative(ctx, listOf(1, 5, 9), "Dharma")} When Trinal lords exchange signs, conjoin, or aspect one another, personal integrity directly attracts fortunate timing and supportive mentors.",
                "Your Artha Trikona (Houses 2, 6, 10) occupies ${ctx.house(2)?.sign}, ${ctx.house(6)?.sign}, and ${ctx.house(10)?.sign}, ruled by ${ctx.lordOfHouse(2)}, ${ctx.lordOfHouse(6)}, and ${ctx.lordOfHouse(10)}. These houses connect speech and savings (House 2), daily work ethic and problem-solving (House 6), and public standing (House 10). Similarly, your Kama Trikona (Houses 3, 7, 11) in ${ctx.house(3)?.sign}, ${ctx.house(7)?.sign}, and ${ctx.house(11)?.sign} links courageous communication (3rd), committed partnership (7th), and collective networks or gains (11th).",
                "Your Moksha Trikona (Houses 4, 8, 12) spans ${ctx.house(4)?.sign}, ${ctx.house(8)?.sign}, and ${ctx.house(12)?.sign}, governed by ${ctx.lordOfHouse(4)}, ${ctx.lordOfHouse(8)}, and ${ctx.lordOfHouse(12)}. These inward-facing houses cultivate domestic contentment, psychological resilience through change, restorative sleep, and spiritual detachment. Meanwhile, checking Sripati Bhava Chalit mid-cusps shows whether any planet sits near a sign edge and shifts into an adjacent house cusp—${bhavaShiftSummary(ctx)}."
            ),
            tables = listOf(
                ReportContextHelper.twelveHousesTable(ctx)
            ),
            traditionalInsights = listOf(
                "Angular Kendra houses (1, 4, 7, 10) provide action power and visibility; Trinal Trikona houses (1, 5, 9) bestow wisdom and dharmic grace.",
                "Upachaya houses (3, 6, 10, 11) grow steadily stronger with age and persistent effort, turning early friction into mature competence.",
                "Comparing Whole-Sign Rashi with Sripati Bhava Chalit explains why planets near 0°–5° or 25°–29° sometimes express results across neighboring houses."
            ),
            practicalGuidance = listOf(
                "Balance outer Artha ambition (Houses 2, 6, 10) with restorative 4th and 12th house downtime to avoid burnout.",
                "Notice which houses hold multiple planets in your chart table—those areas attract recurring life focus and turning points.",
                "Keep domestic spaces peaceful and well-lit to support the 4th House emotional anchor."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.EAST_INDIAN_D1,
                title = "East Indian Fixed-Sign Kundli (D1)",
                caption = "Classical East Indian layout displaying sign distribution from ${asc.sign} Lagna.",
                chart = ctx.chart
            ),
            chapterConclusion = "Every one of your twelve Bhavas contributes an essential note to the whole symphony. Seeing how house lords connect Dharma, Artha, Kama, and Moksha reveals both where effort flows easily and where patience builds lasting mastery."
        )

        val d9Asc = ctx.d9Result.ascendantD9Sign
        val vargottama = ctx.d9Result.placements.filter { it.isVargottama }.map { it.planet }
        val seventhHouse = ctx.house(7)
        val seventhLordPos = ctx.lordPlacement(7)
        val ch5 = GeneratedReportChapter(
            chapterNumber = 5,
            title = "Navamsa (D9) Harmonic Depth, Vargottama & Relational Synthesis",
            subtitle = "The 9th-harmonic soul chart ($d9Asc D9 Lagna), Venus, and 7th House partnership dynamics",
            executiveSummary = "Your Navamsa (D9) Ascendant rises in $d9Asc, refining the outer promise of your ${asc.sign} D1 Lagna. ${if (vargottama.isNotEmpty()) "${vargottama.joinToString(", ")} attain Vargottama status (identical sign in D1 and D9), reinforcing enduring stability." else "Your D9 placements show how planetary strengths evolve over maturity and committed partnership."} In D1, the 7th House falls in ${seventhHouse?.sign} (Lord ${seventhHouse?.ruler} in House ${seventhLordPos?.house ?: 1}), while Venus sits in ${venus?.sign} (House ${venus?.house ?: 1}).",
            contentParagraphs = listOf(
                "In classical Vedic tradition, the D1 Rashi chart is compared to a tree, while the Navamsa (D9—each sign divided into nine 3°20' segments) reveals the fruit that ripens over time, especially in committed partnership, ethical depth, and the second half of life. A planet that appears average in D1 but rises into exaltation, own sign, or Vargottama in D9 matures dramatically with age; conversely, a brilliant D1 planet that weakens in D9 teaches humility and refinement in its results.",
                "For ${ctx.profile.name}, the Navamsa Lagna stands in $d9Asc (ruled by ${AstrologyCalculator.SIGN_RULERS[d9Asc] ?: "Mercury"}). Tracing key planets from D1 to D9: Sun moves from ${sun?.sign} to ${ctx.d9Result.placements.find { it.planet == "Sun" }?.d9Sign ?: sun?.sign}; Moon shifts from ${moon?.sign} to ${ctx.d9Result.placements.find { it.planet == "Moon" }?.d9Sign ?: moon?.sign}; and Venus transitions from ${venus?.sign} to ${ctx.d9Result.placements.find { it.planet == "Venus" }?.d9Sign ?: venus?.sign}. ${if (vargottama.isNotEmpty()) "Notably, ${vargottama.joinToString(", ")} remain Vargottama, anchoring extraordinary consistency between inner intention and outer results." else "Each shift between D1 and D9 illustrates how initial youthful expectations mature into nuanced relational wisdom."}",
                "Turning to Kalatra Bhava (the 7th House of marriage, public alliances, and reciprocal contracts), your 7th cusp falls in ${seventhHouse?.sign}, ruled by ${seventhHouse?.ruler}, which is placed in ${seventhLordPos?.sign} (House ${seventhLordPos?.house ?: 1}, ${seventhLordPos?.dignity ?: "Balanced"}). ${seventhHouseNarrative(ctx)} Upapada Lagna (UL)—the Jaimini Arudha of the 12th House associated with long-term marriage commitment—occupies ${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second}), adding insight into shared household values.",
                "Healthy partnership in your chart thrives when emotional vulnerability (Moon), affectionate appreciation (Venus in ${venus?.sign}), and mutual respect (Jupiter in ${jupiter?.sign}) remain balanced. Whether single or partnered, cultivating transparent financial agreements and unhurried dialogue honors both your D1 7th House and D9 Navamsa symmetry."
            ),
            tables = listOf(
                ReportContextHelper.navamsaTable(ctx)
            ),
            traditionalInsights = listOf(
                "Vargottama planets occupy the same zodiac sign in both D1 and D9, strengthening their durability across changing life seasons.",
                "Inspecting the 7th Lord in both D1 and D9 reveals not only initial attraction, but how companionship deepens over decades.",
                "Venus illuminates aesthetics and warmth, while Jupiter in a relationship chart sustains patience, ethical loyalty, and shared values."
            ),
            practicalGuidance = listOf(
                "Prioritize mutual listening and clear expectations around shared finances and domestic responsibilities.",
                "Nurture creative beauty and shared quiet rituals on Fridays to harmonize Venusian expression.",
                "Allow relationships room to evolve gradually; D9 qualities ripen through patience rather than haste."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.NAVAMSA_D9,
                title = "Navamsa (D9) Harmonic Soul & Partnership Chart",
                caption = "9th-divisional North Indian chart rising in $d9Asc D9 Lagna.",
                chart = ctx.d9Chart
            ),
            chapterConclusion = "With $d9Asc rising in Navamsa and ${seventhHouse?.ruler ?: "Venus"} governing your 7th House, your relational blueprint matures toward steadiness, mutual respect, and enduring companionship."
        )

        return listOf(ch1, ch2, ch3, ch4, ch5)
    }

    private fun elementBehavioralPhrase(element: String): String = when (element) {
        "Fire" -> "direct initiative, warm enthusiasm, and courageous momentum"
        "Earth" -> "pragmatic consistency, sensory realism, and methodical building"
        "Air" -> "analytical curiosity, articulate dialogue, and adaptable synthesis"
        else -> "intuitive depth, emotional sensitivity, and reflective empathy"
    }

    private fun dominantModalityPercent(ctx: ReportChartContext): Int = when (ctx.chart.dominantModality) {
        "Cardinal" -> ctx.chart.modalityBalance.cardinal
        "Fixed" -> ctx.chart.modalityBalance.fixed
        else -> ctx.chart.modalityBalance.mutable
    }

    private fun firstHouseOccupancyNarrative(ctx: ReportChartContext): String {
        val firstOcc = ctx.houseOccupants(1)
        return if (firstOcc.isEmpty()) {
            "House 1 holds no natal planets, which keeps ${ctx.chart.ascendant.sign} relatively uncluttered and concentrates self-expression directly through Lagna Lord ${ctx.chart.ascendant.ruler} in House ${ctx.planet(ctx.chart.ascendant.ruler)?.house ?: 1}."
        } else {
            val names = firstOcc.joinToString(" and ") { "${it.name} (${it.degree}° ${it.dignity})" }
            "House 1 directly hosts $names, amplifying their qualities in your physical presence, personal voice, and immediate decision-making instincts."
        }
    }

    private fun signEmotionalQuality(sign: String): String = when (sign) {
        "Aries", "Leo", "Sagittarius" -> "spirited warmth, proud integrity, and honest expressive clarity"
        "Taurus", "Virgo", "Capricorn" -> "grounded loyalty, discerning observation, and steady dependability"
        "Gemini", "Libra", "Aquarius" -> "thoughtful dialogue, pattern recognition, and fair-minded social awareness"
        else -> "deep intuitive resonance, protective care, and imaginative sensitivity"
    }

    private fun lunarSupportNarrative(ctx: ReportChartContext): String {
        val moon = ctx.planet("Moon") ?: return "Your Moon expresses steadily through House 1."
        val jupiter = ctx.planet("Jupiter")
        val sameHousePlanets = ctx.chart.planets.filter { it.house == moon.house && it.name != "Moon" }.map { it.name }
        val parts = mutableListOf<String>()
        if (sameHousePlanets.isNotEmpty()) {
            parts.add("Sharing House ${moon.house} with ${sameHousePlanets.joinToString(", ")} blends emotional instinct directly with those planetary archetypes.")
        }
        if (jupiter != null) {
            val dist = ((jupiter.house - moon.house + 12) % 12) + 1
            if (dist in setOf(1, 4, 7, 10)) {
                parts.add("Because Jupiter sits $dist houses from your Moon, Gaja Kesari resonance buffers emotional stress with optimism and moral clarity.")
            } else {
                parts.add("Jupiter placed $dist houses from your Moon encourages balancing optimism with practical grounding.")
            }
        }
        return parts.joinToString(" ").ifBlank { "Your Moon operates cleanly without heavy overcrowding in House ${moon.house}." }
    }

    private fun retroAndCombustNarrative(ctx: ReportChartContext): String {
        val retro = ctx.chart.planets.filter { it.isRetrograde && it.name !in listOf("Rahu", "Ketu", "Uranus", "Neptune", "Pluto") }.map { it.name }
        val combust = ctx.chart.planets.filter { it.isCombust }.map { it.name }
        val rText = if (retro.isEmpty()) {
            "None of the five classical visible planets (Mars through Saturn) are retrograde, lending straightforward outward pacing to action and planning."
        } else {
            "${retro.joinToString(", ")} are retrograde (Vakri), indicating strong internal processing and thoughtful reassessment before taking outer action."
        }
        val cText = if (combust.isEmpty()) {
            "No planets are combust the Sun, allowing each Graha to express its independent voice clearly."
        } else {
            "${combust.joinToString(", ")} sit within solar combustion orb, folding their outward expression closely into solar identity and demanding mindful patience."
        }
        return "$rText $cText"
    }

    private fun bhavaShiftSummary(ctx: ReportChartContext): String {
        val shifted = ctx.bhavaChalit.flatMap { h -> h.shiftedPlanets.map { p -> "$p (House ${h.house} cusp)" } }
        return if (shifted.isEmpty()) {
            "all planets stay inside the same Whole-Sign and Sripati Bhava boundaries, giving crisp alignment between sign rulership and house expression"
        } else {
            "${shifted.joinToString(", ")} lie near a house boundary and carry secondary influence into the adjacent Bhava cusp"
        }
    }

    private fun trikonaNarrative(ctx: ReportChartContext, houses: List<Int>, label: String): String {
        val occ = houses.flatMap { h -> ctx.houseOccupants(h).map { "${it.name} in H$h" } }
        return if (occ.isEmpty()) {
            "Although no planets occupy the $label houses directly, their house lords carry your $label energy into active life arenas."
        } else {
            "Direct planetary activity from ${occ.joinToString(", ")} energizes your $label axis noticeably across major life milestones."
        }
    }

    private fun seventhHouseNarrative(ctx: ReportChartContext): String {
        val occ = ctx.houseOccupants(7)
        return if (occ.isEmpty()) {
            "Because House 7 is unoccupied, relationship quality is governed principally by ${ctx.lordOfHouse(7)} and Venus."
        } else {
            "With ${occ.joinToString(", ")} inhabiting House 7, partnership themes carry heightened visibility, dialogue, and personal growth."
        }
    }
}
