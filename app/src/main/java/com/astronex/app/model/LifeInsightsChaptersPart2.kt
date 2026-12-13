package com.astronex.app.model

import java.util.Locale

internal object LifeInsightsChaptersPart2 {

    fun buildChapters6To10(ctx: ReportChartContext): List<GeneratedReportChapter> {
        val tenthHouse = ctx.house(10)
        val secondHouse = ctx.house(2)
        val eleventhHouse = ctx.house(11)
        val tenthLordPos = ctx.lordPlacement(10)
        val secondLordPos = ctx.lordPlacement(2)
        val eleventhLordPos = ctx.lordPlacement(11)
        val jupiter = ctx.planet("Jupiter")
        val saturn = ctx.planet("Saturn")
        val mercury = ctx.planet("Mercury")
        val d10Rows = ctx.d10Placements.map { (planet, sign, house) ->
            val role = when (planet) {
                "Ascendant" -> "Vocational Horizon & Professional Demeanor"
                "Sun" -> "Executive Authority & Public Recognition"
                "Moon" -> "Workforce Rapport & Adaptability"
                "Mars" -> "Operational Drive & Engineering Grit"
                "Mercury" -> "Analysis, Contracts & Trade Communication"
                "Jupiter" -> "Advisory Counsel & Strategic Growth"
                "Venus" -> "Design, Hospitality & Brand Value"
                else -> "Institutional Endurance & Long-Term Stewardship"
            }
            listOf(planet, "$sign (D10 House $house)", role)
        }

        val ch6 = GeneratedReportChapter(
            chapterNumber = 6,
            title = "Career Calling (D10 Dasamsa), Karma Bhava & Wealth Channels",
            subtitle = "Evaluating Houses 2, 6, 10, and 11 alongside D10 vocational stature",
            executiveSummary = "Your 10th House (Karma Bhava) sits in ${tenthHouse?.sign ?: "Taurus"} ruled by ${tenthHouse?.ruler ?: "Venus"} in House ${tenthLordPos?.house ?: 1}, anchoring public enterprise. In the Dasamsa (D10) divisional chart, the career horizon rises in ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}, collaborating with your 2nd Lord (${secondHouse?.ruler}) and 11th Lord (${eleventhHouse?.ruler}) to shape steady revenue and long-term asset building.",
            contentParagraphs = listOf(
                "Vedic astrology assesses career and financial abundance through a triad of complementary houses rather than a single isolated indicator: House 10 (Karma Bhava) governs public vocation, responsibility, and professional mastery; House 6 (Seva and Shrama) describes daily execution, problem-solving, and workplace resilience; House 2 (Dhana Bhava) reflects liquid savings, speech, and family capital; and House 11 (Labha Bhava) measures recurring gains, institutional reach, and collaborative networks.",
                "For ${ctx.profile.name}, House 10 spans ${tenthHouse?.sign}, placing 10th Lord ${tenthHouse?.ruler} in ${tenthLordPos?.sign ?: tenthHouse?.sign} within House ${tenthLordPos?.house ?: 10} (${tenthLordPos?.dignity ?: "Balanced"} dignity). ${tenthHouseOccupancyNarrative(ctx)} When the 10th Lord links with Dharma houses (1, 5, 9) or Artha houses (2, 11), career progress tends to align both ethical reputation and tangible compensation over time.",
                "To inspect vocational stature with higher resolution, Jyotish turns to the Dasamsa (D10) chart, which subdivides each zodiac sign into ten 3° slices. Your D10 Ascendant falls in ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}, while Saturn (${saturn?.sign} in D1, H${saturn?.house}) and Mercury (${mercury?.sign} in D1, H${mercury?.house}) calibrate whether growth arrives fastest through structured leadership, specialist advisory roles, independent consulting, or scalable enterprise.",
                "Financial stewardship centers on House 2 in ${secondHouse?.sign} (Lord ${secondHouse?.ruler} in House ${secondLordPos?.house ?: 2}) and House 11 in ${eleventhHouse?.sign} (Lord ${eleventhHouse?.ruler} in House ${eleventhLordPos?.house ?: 11}), supported by Jupiter (natural significator of wisdom and resource expansion) in ${jupiter?.sign ?: "Sagittarius"} (House ${jupiter?.house ?: 5}). Steady wealth accumulation favors disciplined budgeting, written agreements, and skill compounding rather than impulsive speculation.",
                "Over multi-year horizons, notice how career acceleration naturally peaks during Dashas connected with your 10th Lord (${tenthHouse?.ruler}), 11th Lord (${eleventhHouse?.ruler}), or planets occupying Houses 1, 10, and 11. Aligning professional roles with analytical precision and dependable delivery transforms ambition into lasting institutional trust."
            ),
            tables = listOf(
                ReportTable(
                    title = "Dasamsa (D10) Vocational & Financial Structure",
                    headers = listOf("Planet / Indicator", "D10 Sign & House", "Vocational & Wealth Role"),
                    rows = d10Rows + listOf(
                        listOf("D1 2nd House (Wealth)", "${secondHouse?.sign} • Lord ${secondHouse?.ruler} in H${secondLordPos?.house ?: 2}", "Liquid savings, family values, and persuasive speech."),
                        listOf("D1 10th House (Karma)", "${tenthHouse?.sign} • Lord ${tenthHouse?.ruler} in H${tenthLordPos?.house ?: 10}", "Career direction, standing, and executive contribution."),
                        listOf("D1 11th House (Labha)", "${eleventhHouse?.sign} • Lord ${eleventhHouse?.ruler} in H${eleventhLordPos?.house ?: 11}", "Recurring income streams, alliances, and goal realization.")
                    ),
                    columnWeights = listOf(1.1f, 1.35f, 1.65f)
                )
            ),
            traditionalInsights = listOf(
                "Karma Bhava (10th) shows public action; Dasamsa (D10) reveals professional environment, mentorship, and endurance.",
                "Dhana Yogas form when Lords of 2 and 11 connect harmoniously with Trikona (1, 5, 9) or Kendra (1, 4, 7, 10) Lords.",
                "Jupiter's house and dignity strongly influence financial judgment, mentoring access, and sustainable expansion."
            ),
            practicalGuidance = listOf(
                "Document financial budgets quarterly and separate core reserves from experimental investments.",
                "Invest in deep specialization around themes ruled by ${tenthHouse?.ruler ?: "Saturn"} and House ${tenthLordPos?.house ?: 10}.",
                "Cultivate trustworthy peer networks aligned with your 11th House in ${eleventhHouse?.sign}; collaborative alliances multiply opportunities."
            ),
            chapterConclusion = "Your D1 Artha axis and D10 Dasamsa point toward sustainable prosperity when focused skill mastery is paired with patient, transparent financial stewardship."
        )

        val peakSavSign = ctx.ashtakavarga.strongestSign
        val lowSavSign = ctx.ashtakavarga.weakestSign
        val yogaRows = if (ctx.yogas.isNotEmpty()) {
            ctx.yogas.map { y ->
                listOf("${y.name} (${y.sanskritName})", "${y.category} • ${y.strength}", "${y.description} (${y.lifeImpact})")
            }
        } else {
            listOf(
                listOf("Balanced Planetary Distribution", "Equilibrium • Steady", "Planets spread cleanly across houses without extreme concentration, encouraging gradual all-round growth.")
            )
        }
        val kpRows = ctx.kpSubLords.take(8).map { kp ->
            listOf(kp.body, "${kp.sign} (${kp.degreeFormatted})", "NL: ${kp.starLord} | SL: ${kp.subLord}", "Sub-lord ${kp.subLord} governs final timing nuance.")
        }

        val ch7 = GeneratedReportChapter(
            chapterNumber = 7,
            title = "Classical Yogas, Sarvashtakavarga (337 Bindus) & KP Sub-Lords",
            subtitle = "Quantifying auspicious alignments, sign-by-sign bindu scores, and Krishnamurti Paddhati sub-lords",
            executiveSummary = "Across 337 total Sarvashtakavarga bindus, ${peakSavSign} registers your highest transit receptivity while ${lowSavSign} carries the lowest count. Classical screening identifies ${ctx.yogas.size} notable Yogas (${ctx.yogas.take(2).joinToString(", ") { it.name }.ifEmpty { "Balanced Distribution" }}), further refined through KP Star Lords and Sub-Lords.",
            contentParagraphs = listOf(
                "While individual planets describe distinct drives, classical Jyotish evaluates combinations (Yogas) where planets reinforce one another by conjunction, mutual aspect, or exchange across angular (Kendra) and trinal (Trikona) houses. Your sidereal chart exhibits ${ctx.yogas.size} distinct Yoga signature(s), each modifying how opportunities surface during matching Dasha periods.",
                "To prevent subjective exaggeration, Sarvashtakavarga (SAV) assigns exact numerical points—always summing to 337 across the twelve signs—to measure how robustly each sign absorbs transiting planets. Signs holding 28 or more bindus generally deliver smoother, more supportive results whenever Saturn, Jupiter, or the Sun pass through them; signs below 25 ask for careful preparation, measured pacing, and realistic timelines.",
                "In your chart, $peakSavSign leads with ${ctx.ashtakavarga.savTotals[ctx.ashtakavarga.signs.indexOf(peakSavSign).coerceAtLeast(0)]} bindus, marking a natural powerhouse for expansion, alliances, and confident launches whenever transits activate that sector. Conversely, $lowSavSign holds ${ctx.ashtakavarga.savTotals[ctx.ashtakavarga.signs.indexOf(lowSavSign).coerceAtLeast(0)]} bindus, signaling an arena where steady discipline outperforms shortcuts.",
                "Krishnamurti Paddhati (KP) adds razor-sharp granularity by dividing every 13°20' Nakshatra into nine unequal Sub-Lord segments matching Vimshottari ratios. While a planet's sign and house show broad terrain, its Star Lord (Nakshatra ruler) defines the primary narrative and its Sub-Lord passes final judgment on manifestation. Reviewing the KP Sub-Lord table alongside SAV scores gives a transparent, multi-system check on any major plan."
            ),
            tables = listOf(
                ReportTable(
                    title = "Detected Classical Yogas & Planetary Combinations",
                    headers = listOf("Yoga Name", "Category & Strength", "Astrological Mechanism & Impact"),
                    rows = yogaRows,
                    columnWeights = listOf(1.15f, 1.0f, 1.85f)
                ),
                ReportTable(
                    title = "KP Significator & Sub-Lord Matrix",
                    headers = listOf("Planet / Cusp", "Sign & Degree", "Nakshatra & Sub-Lord", "Analytical Note"),
                    rows = kpRows,
                    columnWeights = listOf(0.9f, 1.1f, 1.15f, 1.35f)
                )
            ),
            traditionalInsights = listOf(
                "Classical Yogas blossom primarily during the Mahadasha or Antardasha of the participating planets rather than all at once.",
                "Sarvashtakavarga scores above 30 bindus signify strong environmental support during planetary transits through that sign.",
                "In KP methodology, the Sub-Lord refines whether a house promise manifests swiftly, gradually, or with adjustments."
            ),
            practicalGuidance = listOf(
                "Schedule important launches or relocations when benefics like Jupiter cross your high-bindu signs ($peakSavSign).",
                "Treat transits through $lowSavSign as periods for consolidation, conservative cash flow, and careful documentation.",
                "Combine KP Sub-Lord awareness with patient Dasha timing before changing careers or signing multi-year leases."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.ASHTAKAVARGA_BAR,
                title = "Sarvashtakavarga (SAV) 12-Sign Bindu Distribution",
                caption = "Exact bindu totals across all 12 signs (Total = ${ctx.ashtakavarga.totalBindus} bindus; peak in $peakSavSign).",
                chart = ctx.chart,
                ashtakavarga = ctx.ashtakavarga
            ),
            chapterConclusion = "Synthesizing Classical Yogas, 337-bindu Sarvashtakavarga, and KP Sub-Lords turns qualitative astrology into verifiable, actionable structure."
        )

        val activeMaha = ctx.dasha.mahadashas.find { it.isCurrent } ?: ctx.dasha.mahadashas.first()
        val ch8 = GeneratedReportChapter(
            chapterNumber = 8,
            title = "120-Year Vimshottari Dasha Timeline & Active Sub-Periods",
            subtitle = "Tracing planetary seasons from ${ctx.dasha.birthNakshatra} through ${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha}",
            executiveSummary = "Starting with ${ctx.dasha.balanceYearsAtBirth} years of ${ctx.dasha.birthNakshatraLord} Mahadasha at birth, you are presently navigating ${ctx.dasha.currentMahadasha} Mahadasha (${activeMaha.startDate} to ${activeMaha.endDate}), nested inside ${ctx.dasha.currentAntardasha} Antardasha and ${ctx.dasha.currentPratyantardasha.ifBlank { ctx.dasha.currentAntardasha }} Pratyantardasha.",
            contentParagraphs = listOf(
                "If the natal chart is a blueprint of lifelong potential, the Vimshottari Dasha system is the clock that tells us when each room in that blueprint lights up. Anchored precisely to the Moon's exact longitude in ${ctx.dasha.birthNakshatra} Nakshatra (ruled by ${ctx.dasha.birthNakshatraLord}), the 120-year sequence unfolds across Ketu (7y), Venus (20y), Sun (6y), Moon (10y), Mars (7y), Rahu (18y), Jupiter (16y), Saturn (19y), and Mercury (17y).",
                "At the moment of birth (${ctx.profile.birthDate}), ${ctx.dasha.balanceYearsAtBirth} years remained in your opening ${ctx.dasha.birthNakshatraLord} Mahadasha before seamlessly advancing into subsequent epochs. Each Mahadasha sets the overarching climate—foregrounding the houses occupied and ruled by that planet—while nine internal Antardashas and deeper Pratyantardashas act as seasonal shifts within that multi-year climate.",
                "Right now, ${ctx.profile.name} stands in the ${ctx.dasha.currentMahadasha} Mahadasha (${activeMaha.startDate} through ${activeMaha.endDate}). Because ${ctx.dasha.currentMahadasha} occupies ${ctx.planet(ctx.dasha.currentMahadasha)?.sign ?: "its natal sign"} in House ${ctx.planet(ctx.dasha.currentMahadasha)?.house ?: 1} (${ctx.planet(ctx.dasha.currentMahadasha)?.dignity ?: "Balanced"}), themes of House ${ctx.planet(ctx.dasha.currentMahadasha)?.house ?: 1} and the houses governed by ${ctx.dasha.currentMahadasha} occupy front-of-mind priority during this chapter.",
                "Simultaneously, the active ${ctx.dasha.currentAntardasha} Antardasha tints daily decision-making with ${ctx.dasha.currentAntardasha}'s House ${ctx.planet(ctx.dasha.currentAntardasha)?.house ?: 1} (${ctx.planet(ctx.dasha.currentAntardasha)?.sign ?: "chart"}) concerns. Comparing the natal relationship between ${ctx.dasha.currentMahadasha} and ${ctx.dasha.currentAntardasha} clarifies whether the current sub-period rewards bold expansion, quiet consolidation, or skill upgrading.",
                "Notice also the Dasha Sandhi junctions—the final three to six months of one Mahadasha and opening months of the next. Those transition windows frequently accompany changes in role, home rhythm, or priorities; keeping routines steady and commitments flexible during Sandhi ensures graceful adaptation."
            ),
            tables = listOf(
                ReportContextHelper.dashaTimelineTable(ctx),
                ReportContextHelper.activeAntardashaTable(ctx)
            ),
            traditionalInsights = listOf(
                "A planet's Dasha manifests both its house rulerships and its natal house placement, modulated by Shadbala strength.",
                "Antardashas of friendly or angular/trinal lords relative to the Mahadasha lord typically support momentum and clarity.",
                "Dasha Sandhi (junction periods) call for decluttering unfinished obligations before starting fresh cycles."
            ),
            practicalGuidance = listOf(
                "Align major yearly milestones with upcoming supportive Antardashas listed in your sub-period table.",
                "Use periods ruled by austere planets like Saturn or Ketu for research, system-building, and long-term mastery.",
                "Review personal budgets and health checkups calmly ahead of each major Mahadasha shift."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.DASHA_TIMELINE_BAR,
                title = "120-Year Vimshottari Mahadasha Sequence",
                caption = "Chronological planetary seasons highlighting active ${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha} window.",
                chart = ctx.chart,
                dasha = ctx.dasha
            ),
            chapterConclusion = "Understanding your ${ctx.dasha.currentMahadasha}–${ctx.dasha.currentAntardasha} season enables you to move in harmony with time—pressing forward when winds favor action and refining foundations when periods call for patience."
        )

        val ch9 = GeneratedReportChapter(
            chapterNumber = 9,
            title = "Live Planetary Transits (Gochar), Sade Sati & Dosha Verification",
            subtitle = "Real-time ephemeris alignments alongside Mangal, Kaal Sarp, Sade Sati, and Pitra audits",
            executiveSummary = "Sidereal Gochar calculation tracks live Saturn (${ctx.sadeSati.currentSaturnSign}), Jupiter, Rahu, and Ketu across your natal Lagna and Moon. Objective Dosha checks confirm: Mangal (${ctx.mangal.verdict}), Kaal Sarp (${ctx.kaalSarp.typeName}), Sade Sati (${if (ctx.sadeSati.isActive) ctx.sadeSati.currentPhase else "Inactive"}), and Pitra (${if (ctx.pitra.isPresent) ctx.pitra.severity else "Clear"}).",
            contentParagraphs = listOf(
                "While Vimshottari Dasha measures internal timing from birth, Gochar (planetary transits) monitors where slow-moving planets stand in the sky right now relative to both your ${ctx.chart.ascendant.sign} Ascendant and your ${ctx.planet("Moon")?.sign ?: "Leo"} Moon. Classical tradition reads Dasha as the seed and Gochar as the weather that waters or tests that seed during any given quarter.",
                "Evaluating your present transits deterministically: ${transitNarrative(ctx)} Alongside the slow outer cycles, your daily Tara Bala rests at #${ctx.taraChandra.taraNumber} (${ctx.taraChandra.taraName}) with the transit Moon positioned in House ${ctx.taraChandra.transitHouseFromMoon} from your natal Moon.",
                "Equally important is transparent, fear-free Dosha verification. Many seekers encounter misleading generalizations about classical Doshas, whereas genuine Jyotish checks exact house geometry and cancellation rules (Bhanga). Your Mangal Dosha status (${ctx.mangal.verdict}) reflects Mars in House ${ctx.mangal.marsHouseFromLagna} from Lagna and House ${ctx.mangal.marsHouseFromMoon} from Moon${if (ctx.mangal.cancellations.isNotEmpty()) ", moderated by classical cancellation factors (${ctx.mangal.cancellations.first()})" else ""}.",
                "Similarly, Kaal Sarp screening evaluates whether all seven classical planets sit strictly inside one arc between Rahu (House ${ctx.kaalSarp.rahuHouse}) and Ketu (House ${ctx.kaalSarp.ketuHouse}): your status is ${ctx.kaalSarp.typeName}. Shani Sade Sati checks whether transiting Saturn occupies the 12th, 1st, or 2nd sign from your ${ctx.sadeSati.natalMoonSign} Moon (${if (ctx.sadeSati.isActive) "currently ${ctx.sadeSati.currentPhase}" else "currently outside the 7.5-year window, with Saturn in ${ctx.sadeSati.currentSaturnSign}"}). Finally, Pitra Dosha audit reads ${if (ctx.pitra.isPresent) "${ctx.pitra.severity} (${ctx.pitra.triggers.firstOrNull() ?: "ancestral reflection indicator"})" else "Clear"}."
            ),
            tables = listOf(
                ReportContextHelper.transitAndDoshaTable(ctx)
            ),
            traditionalInsights = listOf(
                "Transits produce strongest visible shifts when the transiting planet also connects with your active Dasha or Antardasha lord.",
                "Most apparent Doshas carry classical exceptions (Bhanga) or constructive expressions when understood calmly without superstition.",
                "Sade Sati is fundamentally a 7.5-year curriculum in maturity, realism, humility, and durable infrastructure."
            ),
            practicalGuidance = listOf(
                "Use constructive Jupiter transits across Kendra/Trikona houses for study, mentoring, and strategic expansion.",
                "Maintain steady work ethics, punctual commitments, and patient communication during intense Saturn or Mars transits.",
                "Practice gratitude toward elders and simple seasonal charity rather than reactive fear-driven rituals."
            ),
            chapterDiagram = ReportDiagramSpec(
                type = ReportDiagramType.TRANSIT_MATRIX,
                title = "Live Sidereal Gochar (Transit) Matrix",
                caption = "Calculated present-day transit placements and house aspects relative to natal chart.",
                chart = ctx.chart,
                transits = ctx.transits
            ),
            chapterConclusion = "Viewing live Gochar transits and Dosha checks through clear astronomical criteria replaces anxiety with grounded timing and thoughtful preparation."
        )

        val ch10 = GeneratedReportChapter(
            chapterNumber = 10,
            title = "Jaimini Chara Karakas, Soul Purpose & Personalized Remedies",
            subtitle = "Atmakaraka ${ctx.ishta.atmakaraka}, Karakamsa ${ctx.ishta.karakamsaSign}, and daily sadhana integration",
            executiveSummary = "In the Jaimini framework, ${ctx.ishta.atmakaraka} holds the highest longitude among planets and serves as your Atmakaraka (soul significator), placing Karakamsa in ${ctx.ishta.karakamsaSign} and guiding spiritual affinity toward ${ctx.ishta.primaryDeity}. Integrating traditional remedies keeps your entire twelve-house journey balanced and purposeful.",
            contentParagraphs = listOf(
                "Beyond standard Parashari house rulership, Maharishi Jaimini introduced Chara Karakas (variable significators ranked strictly by planetary degree within signs from 0° to 30°). The planet carrying the highest degree becomes Atmakaraka (AK—the soul's central curriculum), followed by Amatyakaraka (AmK—career and advisors), Bhratrukaraka (BK—courage and mentors), Matrukaraka (MK—home and mother), Putrakaraka (PK—creativity and lineage), Gnatikaraka (GK—challenges and service), and Darakaraka (DK—spouse and partners).",
                "For ${ctx.profile.name}, Atmakaraka is ${ctx.ishta.atmakaraka}, anchoring your Navamsa Karakamsa in ${ctx.ishta.karakamsaSign}. Looking to the 12th sign from Karakamsa (${ctx.ishta.twelfthFromKarakamsaSign}) identifies ${ctx.ishta.guidingPlanet} and ${ctx.ishta.primaryDeity} as your Ishta Devata—a traditional meditative symbol reflecting qualities of ${ctx.ishta.spiritualPath.lowercase()} that bring deepest inner peace.",
                "Amatyakaraka (${ctx.karakas.getOrNull(1)?.planet ?: "Mercury"} in ${ctx.karakas.getOrNull(1)?.sign ?: "chart"}) complements Atmakaraka by indicating the practical craft and counsel through which soul purpose turns into constructive worldly service. Similarly, Darakaraka (${ctx.karakas.getOrNull(6)?.planet ?: "Venus"}) offers a subtle mirror of the qualities you seek and cultivate in close partnerships.",
                "Traditional Jyotish remedies (Upayas) work best not as magical shortcuts, but as mindful daily practices that train attention, patience, and generosity. Whether engaging mantra contemplation (\"${ctx.ishta.mantra}\"), wearing symbolic Ratna or Rudraksha beads safely only after qualified personal consultation, or offering quiet seva (service) on days ruled by sensitive planets, consistency matters far more than expense.",
                "Brought together, all ten chapters of your dossier illuminate one cohesive truth: your horoscope is a living map of strengths to steward and lessons to master with self-awareness, disciplined effort, and compassion."
            ),
            tables = listOf(
                ReportContextHelper.charaKarakaTable(ctx)
            ),
            traditionalInsights = listOf(
                "Atmakaraka (highest degree planet) reveals the core spiritual virtue your character is here to refine over a lifetime.",
                "Karakamsa (the Navamsa sign of Atmakaraka) and its 12th sign point toward contemplative paths that naturally settle the mind.",
                "Charitable service, truthful speech, and gratitude toward parents and teachers are universally praised remedies across classical texts."
            ),
            practicalGuidance = listOf(
                "Devote 10 quiet minutes daily to breathing and repeating \"${ctx.ishta.mantra}\" for mental steadiness.",
                "Engage your Amatyakaraka (${ctx.karakas.getOrNull(1)?.planet ?: "Mercury"}) strengths through disciplined craftsmanship and honest counsel.",
                "Revisit this dossier quarterly as Dashas and Gochar transits unfold rather than trying to apply every suggestion simultaneously."
            ),
            chapterConclusion = "Guided by Atmakaraka ${ctx.ishta.atmakaraka} and practical self-stewardship, every cycle in your chart offers a meaningful path toward wisdom, clarity, and constructive service."
        )

        return listOf(ch6, ch7, ch8, ch9, ch10)
    }

    private fun tenthHouseOccupancyNarrative(ctx: ReportChartContext): String {
        val occ = ctx.houseOccupants(10)
        return if (occ.isEmpty()) {
            "House 10 has no direct planetary occupants, so career expression operates cleanly through 10th Lord ${ctx.lordOfHouse(10)} in House ${ctx.lordPlacement(10)?.house ?: 10}."
        } else {
            "House 10 directly contains ${occ.joinToString(", ") { "${it.name} (${it.dignity})" }}, infusing public work with their combined drive and visibility."
        }
    }

    private fun transitNarrative(ctx: ReportChartContext): String {
        if (ctx.transits.isEmpty()) {
            return "Slow-moving planets maintain measured aspects to your natal configuration."
        }
        return ctx.transits.take(4).joinToString(" ") { tr ->
            "${tr.transitPlanet} currently transits ${tr.transitSign} (${tr.aspectType} — ${tr.intensity}): ${tr.summary}"
        }
    }
}
