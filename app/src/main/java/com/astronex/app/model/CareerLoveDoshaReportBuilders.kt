package com.astronex.app.model

import com.astronex.app.data.AstrologyCalculator

internal object CareerLoveDoshaReportBuilders {

    fun buildLoveMarriage(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val seventh = ctx.house(7)
        val seventhLordPos = ctx.lordPlacement(7)
        val fifth = ctx.house(5)
        val fifthLordPos = ctx.lordPlacement(5)
        val venus = ctx.planet("Venus")
        val jupiter = ctx.planet("Jupiter")
        val moon = ctx.planet("Moon")
        val mars = ctx.planet("Mars")
        val occ7 = ctx.houseOccupants(7)
        val occ7Str = if (occ7.isEmpty()) "None (expression flows via 7th Lord ${seventh?.ruler})" else occ7.joinToString(", ") { "${it.name} (${it.degree}°)" }

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "7th House (Kalatra Bhava), 7th Lord & Partnership Archetype",
                subtitle = "Committed marriage house, ${seventh?.sign ?: "Aquarius"} cusp & Upapada Lagna ${ctx.upapadaLagna.first}",
                executiveSummary = "Your 7th House falls in ${seventh?.sign ?: "Aquarius"}, placing 7th Lord ${seventh?.ruler ?: "Saturn"} in ${seventhLordPos?.sign ?: "chart"} (House ${seventhLordPos?.house ?: 1}, ${seventhLordPos?.dignity ?: "Balanced"}). Upapada Lagna stands in ${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second}), clarifying long-term partner values and shared household rhythm.",
                contentParagraphs = listOf(
                    "In Vedic synastry and natal analysis, House 7 (Kalatra Bhava) represents equal partnership, marriage vows, mutual agreements, and how you balance individuality with lifelong companionship. For ${profile.name} with ${ctx.chart.ascendant.sign} rising, the 7th House sits in ${seventh?.sign}, ruled by ${seventh?.ruler}. Occupants in House 7: $occ7Str.",
                    "Tracing 7th Lord ${seventh?.ruler} to House ${seventhLordPos?.house ?: 1} in ${seventhLordPos?.sign ?: seventh?.sign} (${seventhLordPos?.dignity ?: "Balanced"} dignity) shows the primary arena through which committed alliances naturally unfold. Whether partnerships begin through professional respect, shared intellect, family introductions, or mutual creative projects is strongly colored by House ${seventhLordPos?.house ?: 1}.",
                    "Complementing the 7th House is the Jaimini Upapada Lagna (UL—the Arudha Pada of the 12th House), calculated here in ${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second}). Classical texts examine Upapada to read the tone of married domestic life, mutual tolerance, and how partners sustain trust through changing financial and family seasons."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Partnership & Matrimonial Structural Indicators",
                        headers = listOf("Factor", "Calculated Placement", "Relational Interpretation"),
                        rows = listOf(
                            listOf("7th House (Kalatra)", "${seventh?.sign} • Occupants: $occ7Str", "Defines expectations of loyalty, fairness, and reciprocity in commitment."),
                            listOf("7th Lord Placement", "${seventh?.ruler} in ${seventhLordPos?.sign} (H${seventhLordPos?.house ?: 1})", "${seventhLordPos?.dignity ?: "Balanced"} state; channels partnership energy into House ${seventhLordPos?.house ?: 1} themes."),
                            listOf("5th House (Romance)", "${fifth?.sign} • Lord ${fifth?.ruler} in H${fifthLordPos?.house ?: 5}", "Shows courtship warmth, playful affection, and creative compatibility."),
                            listOf("Upapada Lagna (UL)", "${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second})", "Traditional Jaimini marker of marriage stability and shared family ethos.")
                        ),
                        columnWeights = listOf(1.05f, 1.35f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "When the 7th Lord connects positively with Kendra or Trikona lords, commitment deepens naturally after marriage.",
                    "Planets in House 7 do not deny harmony; they highlight qualities you must communicate explicitly with a spouse."
                ),
                practicalGuidance = listOf(
                    "Articulate expectations around shared living standards, privacy, and family roles early in serious courtship.",
                    "Balance assertiveness with active listening when decisions involve both partners' timelines."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Natal D1 Relational Axis (Houses 1, 5 & 7)",
                    caption = "${ctx.chart.ascendant.sign} Lagna opposite ${seventh?.sign} 7th House.",
                    chart = ctx.chart
                ),
                chapterConclusion = "With ${seventh?.sign} on the 7th cusp and ${seventh?.ruler} guiding relationship evolution, genuine equality and transparent respect form the bedrock of partnership."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Venus (Shukra), Moon & Relational Chemistry",
                subtitle = "Emotional tenderness, shared aesthetics, and sustaining long-term affection",
                executiveSummary = "Venus occupies ${venus?.sign ?: "Aries"} in House ${venus?.house ?: 9} (${venus?.dignity ?: "Balanced"}), while your ${moon?.sign ?: "Leo"} Moon in ${ctx.dasha.birthNakshatra} shapes emotional safety. Jupiter in House ${jupiter?.house ?: 5} (${jupiter?.sign}) governs ethical loyalty and goodwill.",
                contentParagraphs = listOf(
                    "Venus (Shukra) is the universal natural karaka (significator) of romantic harmony, beauty, warmth, and shared pleasure. In ${profile.name}'s chart, Venus occupies ${venus?.sign} at ${ReportContextHelper.formatDegMin(venus?.degree ?: 0, venus?.minute ?: 0)} in House ${venus?.house ?: 1} (${venus?.dignity ?: "Balanced"}${if (venus?.isRetrograde == true) ", retrograde" else ""}${if (venus?.isCombust == true) ", near Sun" else ""}).",
                    "While Venus colors romance, the Moon in ${moon?.sign ?: "Leo"} (${ctx.dasha.birthNakshatra}, Pada ${moon?.nakshatra?.pada ?: 1}) determines how daily emotional vulnerability and domestic comfort feel once novelty settles into routine. Understanding each other's lunar rhythms prevents silent misunderstandings.",
                    "Meanwhile, Darakaraka (${ctx.karakas.lastOrNull()?.planet ?: "Saturn"}—the planet with the lowest degree in Jaimini Chara Karakas) mirrors complementary traits that balance your own temperament inside close companionship."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Natural Relational Significators (Karaka Audit)",
                        headers = listOf("Graha / Role", "Sign, Degree & House", "Nakshatra & Dignity", "Relational Influence"),
                        rows = listOf(
                            listOf("Venus (Affection)", "${venus?.sign} ${ReportContextHelper.formatDegMin(venus?.degree ?: 0, venus?.minute ?: 0)} (H${venus?.house ?: 1})", "${venus?.nakshatra?.name ?: "—"} • ${venus?.dignity}", "Governs romantic expression, grace, and shared comfort."),
                            listOf("Moon (Emotional Mind)", "${moon?.sign} ${ReportContextHelper.formatDegMin(moon?.degree ?: 0, moon?.minute ?: 0)} (H${moon?.house ?: 1})", "${moon?.nakshatra?.name ?: "—"} • ${moon?.dignity}", "Shapes empathy, attachment security, and nurturing style."),
                            listOf("Jupiter (Wisdom & Grace)", "${jupiter?.sign} ${ReportContextHelper.formatDegMin(jupiter?.degree ?: 0, jupiter?.minute ?: 0)} (H${jupiter?.house ?: 1})", "${jupiter?.nakshatra?.name ?: "—"} • ${jupiter?.dignity}", "Supports shared values, forgiveness, and long-horizon stability."),
                            listOf("Darakaraka (${ctx.karakas.lastOrNull()?.planet ?: "—"})", "${ctx.karakas.lastOrNull()?.sign ?: "—"} (H${ctx.karakas.lastOrNull()?.house ?: 1})", ctx.karakas.lastOrNull()?.formattedDegree ?: "—", "Jaimini partner indicator symbolizing complementary balance.")
                        ),
                        columnWeights = listOf(1.0f, 1.25f, 1.15f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "Strong Venus and Moon cooperation ensures emotional warmth survives stressful career seasons.",
                    "Jupiterian aspect or support brings respect, humor, and shared purpose during challenging transits."
                ),
                practicalGuidance = listOf(
                    "Create an unhurried weekly ritual—shared meal, walk, or conversation free of devices—to nourish Venusian connection.",
                    "Name emotional needs calmly when the Moon feels strained rather than expecting unspoken mind-reading."
                ),
                chapterConclusion = "Balancing Venusian warmth in ${venus?.sign} with ${moon?.sign ?: "Leo"} lunar steadiness builds relationships rooted in both affection and emotional reliability."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Navamsa (D9) Soul Chart & Post-Marriage Evolution",
                subtitle = "Ninth-harmonic maturity rising in ${ctx.d9Result.ascendantD9Sign} D9 Lagna",
                executiveSummary = "Your Navamsa Ascendant rises in ${ctx.d9Result.ascendantD9Sign}, testing whether D1 romantic chemistry deepens into enduring partnership. Planets maintaining Vargottama or dignified D9 placement bring remarkable resilience over decades.",
                contentParagraphs = listOf(
                    "Classical Jyotish insists that no relationship reading is complete without inspecting the Navamsa (D9) harmonic chart. While D1 illustrates outward attraction and initial milestones, D9 reveals how marriage matures over five, fifteen, and thirty years—exposing hidden compatibility or areas needing patience.",
                    "In your D9 chart, the Lagna stands in ${ctx.d9Result.ascendantD9Sign}. Comparing D1 to D9 shifts for Venus (${venus?.sign} → ${ctx.d9Result.placements.find { it.planet == "Venus" }?.d9Sign ?: venus?.sign}), Moon (${moon?.sign} → ${ctx.d9Result.placements.find { it.planet == "Moon" }?.d9Sign ?: moon?.sign}), and 7th Lord ${seventh?.ruler} (${seventhLordPos?.sign} → ${ctx.d9Result.placements.find { it.planet == seventh?.ruler }?.d9Sign ?: seventhLordPos?.sign}) clarifies how partnership expectations refine with experience.",
                    "Wherever D9 strengthens a planet's dignity, relational trust grows richer over time; where D9 introduces sharper tension, deliberate communication and mutual respect prevent minor habits from hardening into distance."
                ),
                tables = listOf(ReportContextHelper.navamsaTable(ctx)),
                traditionalInsights = listOf(
                    "Vargottama placements hold steady across both D1 and D9, giving trustworthy consistency in relationship commitments.",
                    "Comparing the 7th Lord's D1 and D9 condition shows how partner maturity evolves after wedding milestones."
                ),
                practicalGuidance = listOf(
                    "Allow relationship roles to evolve gradually instead of freezing partners into rigid early expectations.",
                    "Use Kundli Matching tools alongside D9 inspection when evaluating formal matrimonial proposals."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NAVAMSA_D9,
                    title = "Navamsa (D9) Harmonic Marriage & Partnership Chart",
                    caption = "9th-harmonic chart anchored by ${ctx.d9Result.ascendantD9Sign} D9 Lagna.",
                    chart = ctx.d9Chart
                ),
                chapterConclusion = "Navamsa ${ctx.d9Result.ascendantD9Sign} shows that patience, ethical steadiness, and shared growth turn early affection into durable lifelong companionship."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Mangal Dosha Audit & Temperamental Equilibrium",
                subtitle = "Mars in House ${ctx.mangal.marsHouseFromLagna} (Lagna) & House ${ctx.mangal.marsHouseFromMoon} (Moon) — ${ctx.mangal.verdict}",
                executiveSummary = "Mars occupies ${mars?.sign ?: "Gemini"} in House ${ctx.mangal.marsHouseFromLagna} from Lagna and House ${ctx.mangal.marsHouseFromMoon} from Moon. Calculated Mangal Dosha status: ${ctx.mangal.verdict}. Classical Bhanga (cancellation) rules are checked transparently without fear-based exaggeration.",
                contentParagraphs = listOf(
                    "Mangal (Kuja) Dosha is among the most widely discussed—and most frequently misunderstood—indicators in Vedic compatibility. Mars governs passion, boundaries, physical energy, and protective drive. When stationed in Houses 1, 2, 4, 7, 8, or 12 from the Ascendant or Moon without balancing factors, Martian intensity can manifest as impatience or bluntness inside domestic life.",
                    "In ${profile.name}'s chart, Mars sits in ${mars?.sign} at ${ReportContextHelper.formatDegMin(mars?.degree ?: 0, mars?.minute ?: 0)}, placing it in House ${ctx.mangal.marsHouseFromLagna} from Lagna and House ${ctx.mangal.marsHouseFromMoon} from Moon. Our deterministic audit reads: ${ctx.mangal.verdict} (Severity: ${ctx.mangal.severity}).",
                    if (ctx.mangal.cancellations.isNotEmpty()) {
                        "Important classical cancellation rules (Mangal Bhanga) apply here: ${ctx.mangal.cancellations.joinToString("; ")}. Even where mild Martian heat remains, constructive physical outlets, honest boundaries, and matching partner temperament harmonize it completely."
                    } else {
                        "Channeling Martian vitality into shared goals, active fitness, and calm conflict-resolution pauses keeps passion warm without becoming combative during stressful weeks."
                    }
                ),
                tables = listOf(
                    ReportTable(
                        title = "Mangal Dosha & Temperament Verification",
                        headers = listOf("Check Criterion", "Calculated Finding", "Guidance"),
                        rows = listOf(
                            listOf("Mars from Lagna", "House ${ctx.mangal.marsHouseFromLagna} (${mars?.sign})", if (ctx.mangal.isManglik) "Active Mangal sector; evaluate partner symmetry." else "Non-Manglik Lagna house placement."),
                            listOf("Mars from Moon", "House ${ctx.mangal.marsHouseFromMoon}", "Measures emotional reactivity and domestic pacing."),
                            listOf("Bhanga / Cancellations", ctx.mangal.cancellations.joinToString("; ").ifBlank { "No special exceptions triggered" }, ctx.mangal.verdict),
                            listOf("Practical Approach", "Direct, respectful conflict habits", ctx.mangal.remedies.firstOrNull() ?: "Pause before responding in heated moments.")
                        ),
                        columnWeights = listOf(1.05f, 1.3f, 1.65f)
                    )
                ),
                traditionalInsights = listOf(
                    "Mangal Dosha never forbids happiness; classical texts emphasize mutual comparison of both charts and Jupiter's grace.",
                    "Mars in its own sign, exaltation, or aspected by strong benefics softens abrasive friction significantly."
                ),
                practicalGuidance = listOf(
                    "Agree on a 15-minute cooling-off pause whenever disagreements escalate emotionally.",
                    "Channel excess Mars energy into brisk morning movement or shared household projects."
                ),
                chapterConclusion = "Understanding Mars placement in House ${ctx.mangal.marsHouseFromLagna} empowers calm communication and balanced partner selection."
            ),
            GeneratedReportChapter(
                chapterNumber = 5,
                title = "Relationship Timing Windows (Dasha) & Harmony Rituals",
                subtitle = "Navigating ${ctx.dasha.currentMahadasha}–${ctx.dasha.currentAntardasha} and supportive sub-periods",
                executiveSummary = "Operating inside ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha, relational milestones respond strongly to periods ruled by Venus, Jupiter, Moon, and your 7th Lord ${seventh?.ruler ?: "Saturn"}.",
                contentParagraphs = listOf(
                    "Astrology evaluates relationship timing by checking when Vimshottari Mahadasha and Antardasha lords activate your 7th House (${seventh?.sign}), 7th Lord (${seventh?.ruler}), Venus (${venus?.sign}), or 5th/11th alliance houses, corroborated by Jupiter and Saturn transits.",
                    "Currently in ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha, review the Antardasha table below to identify upcoming sub-periods aligned with Venus, Jupiter, Moon, or ${seventh?.ruler}. Those windows naturally open social warmth, engagement discussions, or deeper renewal in established marriages.",
                    "Traditional relational stewardship emphasizes sincerity over superstition: honoring Fridays with gratitude, keeping shared financial records transparent, and avoiding sharp criticism during late-night fatigue protect partnership harmony across every Dasha."
                ),
                tables = listOf(ReportContextHelper.activeAntardashaTable(ctx)),
                traditionalInsights = listOf(
                    "Supportive Venus, Jupiter, or 7th-Lord Antardashas frequently coincide with courtship breakthroughs and relational healing.",
                    "Double transit of Jupiter and Saturn influencing the 1/7 axis often marks enduring formal commitments."
                ),
                practicalGuidance = listOf(
                    "Schedule important relationship conversations or introductions during constructive Antardasha months.",
                    "Practice weekly gratitude expressions and transparent budget reviews with your partner."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.DASHA_TIMELINE_BAR,
                    title = "Vimshottari Partnership Timing Sequence",
                    caption = "Highlighting active ${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha} relational season.",
                    chart = ctx.chart,
                    dasha = ctx.dasha
                ),
                chapterConclusion = "Aligning mindful communication with favorable Dasha sub-periods helps your relationships mature with warmth, trust, and clarity."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "In-Depth Relationship, Navamsa (D9), Mangal Dosha & Marital Timing Synthesis",
            badgeText = "Chitra Paksha Sidereal • D1 + D9 Synastry Lens",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Parashari & Jaimini Relational Analysis • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This relational dossier examines ${profile.name}'s complete marriage and partnership blueprint across the D1 Rashi chart, D9 Navamsa soul division, Jaimini Upapada Lagna, Mangal Dosha symmetry rules, and Vimshottari timing cycles.",
                "Every finding anchors directly on calculated sidereal degrees for your ${ctx.chart.ascendant.sign} Ascendant, ${seventh?.sign} 7th House, Venus in ${venus?.sign}, and ${moon?.sign} Moon."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(4),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "Your relational chart thrives when emotional transparency (${moon?.sign} Moon), mutual respect (7th Lord ${seventh?.ruler}), and D9 maturation work together.",
                "Use upcoming supportive Antardasha windows alongside the Kundli Matching tool whenever evaluating formal long-term compatibility."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildCareerWealth(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val tenth = ctx.house(10)
        val tenthLordPos = ctx.lordPlacement(10)
        val second = ctx.house(2)
        val secondLordPos = ctx.lordPlacement(2)
        val sixth = ctx.house(6)
        val eleventh = ctx.house(11)
        val eleventhLordPos = ctx.lordPlacement(11)
        val jupiter = ctx.planet("Jupiter")
        val mercury = ctx.planet("Mercury")
        val saturn = ctx.planet("Saturn")
        val sun = ctx.planet("Sun")
        val tenthSignIdx = AstrologyCalculator.ZODIAC_SIGNS.indexOf(tenth?.sign ?: "Taurus").coerceAtLeast(0)
        val eleventhSignIdx = AstrologyCalculator.ZODIAC_SIGNS.indexOf(eleventh?.sign ?: "Gemini").coerceAtLeast(0)

        val d10Rows = ctx.d10Placements.map { (planet, sign, house) ->
            listOf(planet, "$sign (D10 H$house)", if (planet == "Ascendant") "Sets work style and public demeanor" else "Channels $planet skill into D10 House $house")
        }

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "10th House (Karma Bhava) & Vocational Authority",
                subtitle = "${tenth?.sign ?: "Taurus"} Karma Bhava, 10th Lord ${tenth?.ruler ?: "Venus"} & career focus",
                executiveSummary = "Karma Bhava sits in ${tenth?.sign} ruled by ${tenth?.ruler} in House ${tenthLordPos?.house ?: 10} (${tenthLordPos?.dignity ?: "Balanced"}), shaping public contribution, role authority, and professional identity.",
                contentParagraphs = listOf(
                    "In Jyotish, House 10 (Karma Bhava) marks the meridian zenith of the horoscope—representing career reputation, institutional responsibility, and measurable output in society. For ${profile.name} (${ctx.chart.ascendant.sign} Lagna), House 10 falls in ${tenth?.sign}, governed by ${tenth?.ruler}.",
                    "Because ${tenth?.ruler} resides in ${tenthLordPos?.sign ?: tenth?.sign} within House ${tenthLordPos?.house ?: 10} (${tenthLordPos?.dignity ?: "Balanced"}), your professional path naturally expresses through the affairs of House ${tenthLordPos?.house ?: 10}. Planets occupying or aspecting House 10 further color daily work roles.",
                    "Meanwhile, House 6 in ${sixth?.sign} (Lord ${sixth?.ruler}) measures operational execution, resilience under deadlines, and service orientation—essential complements to high-level 10th-house ambition."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Artha & Karma Core House Mapping",
                        headers = listOf("House", "Sign & Lord", "Lord Placement & Career Role"),
                        rows = listOf(
                            listOf("10th (Karma Bhava)", "${tenth?.sign} (${tenth?.ruler})", "${tenth?.ruler} in ${tenthLordPos?.sign} (H${tenthLordPos?.house ?: 10}, ${tenthLordPos?.dignity}) — core career stature."),
                            listOf("6th (Shrama & Seva)", "${sixth?.sign} (${sixth?.ruler})", "Daily discipline, technical execution, and competitive problem-solving."),
                            listOf("2nd (Dhana Bhava)", "${second?.sign} (${second?.ruler})", "${second?.ruler} in ${secondLordPos?.sign} (H${secondLordPos?.house ?: 2}) — capital retention & speech."),
                            listOf("11th (Labha Bhava)", "${eleventh?.sign} (${eleventh?.ruler})", "${eleventh?.ruler} in ${eleventhLordPos?.sign} (H${eleventhLordPos?.house ?: 11}) — income flow & peer networks.")
                        ),
                        columnWeights = listOf(1.0f, 1.15f, 1.85f)
                    )
                ),
                traditionalInsights = listOf(
                    "A strong connection between the Lagna Lord (${ctx.chart.ascendant.ruler}) and 10th Lord (${tenth?.ruler}) produces self-made upward mobility.",
                    "Upachaya houses (3, 6, 10, 11) strengthen steadily with experience, patience, and compound skill."
                ),
                practicalGuidance = listOf(
                    "Seek roles where ${tenth?.ruler}'s natural strengths in House ${tenthLordPos?.house ?: 10} solve concrete client or organizational needs.",
                    "Review your 6th-house daily systems quarterly to prevent operational bottlenecks."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Natal D1 Karma & Artha Axis (2, 6, 10, 11)",
                    caption = "North Indian Kundli showing ${tenth?.sign} 10th House and ${eleventh?.sign} 11th House.",
                    chart = ctx.chart
                ),
                chapterConclusion = "Your ${tenth?.sign} Karma Bhava rewards consistent craftsmanship and strategic alignment with House ${tenthLordPos?.house ?: 10} themes."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Dasamsa (D10) Divisional Chart & Enterprise Potential",
                subtitle = "Micro-chart of career advancement, D10 Lagna ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}",
                executiveSummary = "Dividing each sign into ten 3° harmonics, D10 reveals your workplace environment and promotion potential. D10 Lagna rises in ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}, clarifying leadership versus specialist advisory strengths.",
                contentParagraphs = listOf(
                    "Two individuals with identical D1 10th houses often follow completely different careers because of their Dasamsa (D10) tenth-harmonic chart. D10 isolates professional stature, mentorship quality, and whether fulfillment arrives faster via corporate leadership, specialist practice, or independent enterprise.",
                    "Your D10 Ascendant rises in ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}, establishing the cultural climate you thrive in professionally. Inspecting Sun, Mercury, Jupiter, and Saturn inside D10 clarifies whether analytical strategy, management command, advisory counsel, or technical architecture yields maximum leverage.",
                    "Entrepreneurship thrives when Houses 3, 7, 10, and 11 collaborate smoothly and Dasha supports risk tolerance; executive leadership thrives when Sun, Saturn, and 10th Lord carry steady dignity."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Dasamsa (D10) Planetary Positions",
                        headers = listOf("Indicator", "D10 Sign & House", "Vocational Significance"),
                        rows = d10Rows,
                        columnWeights = listOf(0.95f, 1.3f, 1.75f)
                    )
                ),
                traditionalInsights = listOf(
                    "Planets in D10 angles (Houses 1, 4, 7, 10) manifest visibly through public accomplishments.",
                    "Saturn's D10 placement shows endurance; Mercury's D10 placement illuminates negotiation and analytics."
                ),
                practicalGuidance = listOf(
                    "Evaluate independent ventures carefully via written unit-economics before leaving stable income.",
                    "Build mentors whose experience complements your D10 Sun and Jupiter domains."
                ),
                chapterConclusion = "Integrating D10 Dasamsa geometry with D1 shows where steady execution translates cleanly into durable recognition."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Dhana & Labha Bhavas: Wealth Accumulation & SAV Support",
                subtitle = "House 2 savings, House 11 gains & Sarvashtakavarga bindu capacity",
                executiveSummary = "House 10 scores ${ctx.ashtakavarga.savTotals[tenthSignIdx]} SAV bindus and House 11 scores ${ctx.ashtakavarga.savTotals[eleventhSignIdx]} SAV bindus, while Jupiter in ${jupiter?.sign} (House ${jupiter?.house ?: 5}) oversees financial judgment and prudent wealth retention.",
                contentParagraphs = listOf(
                    "Earning power (House 11 Labha) and net-worth retention (House 2 Dhana) require distinct habits. House 11 in ${eleventh?.sign} (ruled by ${eleventh?.ruler}) governs recurring inflows, team collaborations, and market reach; House 2 in ${second?.sign} (ruled by ${second?.ruler}) governs disciplined saving, pricing confidence, and prudent speech.",
                    "Sarvashtakavarga quantitatively scores House 10 (${tenth?.sign}) at ${ctx.ashtakavarga.savTotals[tenthSignIdx]} bindus and House 11 (${eleventh?.sign}) at ${ctx.ashtakavarga.savTotals[eleventhSignIdx]} bindus out of 337 total bindus. Higher bindu counts in ${ctx.ashtakavarga.strongestSign} highlight signs where transiting benefics unlock smoother financial momentum.",
                    "Jupiter (${jupiter?.sign}, H${jupiter?.house}) adds strategic ethics: durable prosperity favors compounding, skill scarcity, and transparent contracts rather than reactive speculation."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Ashtakavarga Wealth & Career Sign Strength",
                        headers = listOf("Sign / Sector", "SAV Bindus", "Commercial & Transit Note"),
                        rows = listOf(
                            listOf("10th Sign (${tenth?.sign})", "${ctx.ashtakavarga.savTotals[tenthSignIdx]} bindus", "Indicates baseline institutional support in career pursuits."),
                            listOf("11th Sign (${eleventh?.sign})", "${ctx.ashtakavarga.savTotals[eleventhSignIdx]} bindus", "Measures recurring revenue receptivity and network leverage."),
                            listOf("Peak SAV Sign (${ctx.ashtakavarga.strongestSign})", "${ctx.ashtakavarga.savTotals.maxOrNull() ?: 30} bindus", "Strongest overall sector for constructive transit launches."),
                            listOf("Caution SAV Sign (${ctx.ashtakavarga.weakestSign})", "${ctx.ashtakavarga.savTotals.minOrNull() ?: 22} bindus", "Keep budgets conservative when slow planets cross this sign.")
                        ),
                        columnWeights = listOf(1.15f, 0.9f, 1.95f)
                    )
                ),
                traditionalInsights = listOf(
                    "When 11th House bindus equal or exceed 12th House bindus, earnings comfortably outpace unavoidable expenses.",
                    "Jupiter in dignity protects against impulsive over-leverage during buoyant markets."
                ),
                practicalGuidance = listOf(
                    "Automate savings transfers before discretionary spending to honor House 2 retention.",
                    "Expand professional alliances during Jupiter transits across your peak SAV signs."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.ASHTAKAVARGA_BAR,
                    title = "12-Sign Sarvashtakavarga (SAV) Capacity Profile",
                    caption = "Bindu totals guiding favorable financial and career transit timing.",
                    chart = ctx.chart,
                    ashtakavarga = ctx.ashtakavarga
                ),
                chapterConclusion = "Pairing ${second?.sign} fiscal discipline with ${eleventh?.sign} network leverage converts periodic gains into resilient long-term assets."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Shadbala Endurance: Sun, Mercury, Jupiter & Saturn",
                subtitle = "Sixfold planetary reserves sustaining execution and executive leadership",
                executiveSummary = "Evaluating Shadbala across Sun (${sun?.sign}), Mercury (${mercury?.sign}), Jupiter (${jupiter?.sign}), and Saturn (${saturn?.sign}) shows which professional pillars deliver immediate momentum and which compound through patient systemization.",
                contentParagraphs = listOf(
                    "Career longevity relies on four planetary pillars: the Sun (command and vision), Mercury (analytics, commerce, and communication), Jupiter (judgment, ethics, and advisory trust), and Saturn (discipline, systems, and endurance under pressure).",
                    "In your Shadbala breakdown, ${ctx.shadbala.maxByOrNull { it.percentage }?.planet ?: "Jupiter"} leads with ${ctx.shadbala.maxByOrNull { it.percentage }?.percentage ?: 90}% strength, supplying natural resilience when deadlines intensify. Meanwhile, planets showing moderate Rupas respond powerfully to structured habits, checklists, and clear mentorship.",
                    "Inspecting all seven Grahas together lets you build teams and roles intentionally—doubling down on natural strengths while systematizing areas that ask for extra discipline."
                ),
                tables = listOf(ReportContextHelper.shadbalaTable(ctx)),
                traditionalInsights = listOf(
                    "High Shadbala Saturn sustains long-horizon institutional projects without burnout.",
                    "Strong Mercury sharpens contract negotiation, data fluency, and clear stakeholder writing."
                ),
                practicalGuidance = listOf(
                    "Design daily workflows around deep-work blocks matching your strongest Shadbala planets.",
                    "Document repeatable processes rather than relying solely on willpower."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.SHADBALA_BAR,
                    title = "Shadbala Planetary Capacity Across Career Pillars",
                    caption = "Calculated Rupas and percentage strength from Sun through Saturn.",
                    chart = ctx.chart,
                    shadbala = ctx.shadbala
                ),
                chapterConclusion = "Leveraging high-Shadbala planets while building calm structure around moderate pillars supports lasting vocational excellence."
            ),
            GeneratedReportChapter(
                chapterNumber = 5,
                title = "Career Timing Windows (Dasha) & Ethical Prosperity",
                subtitle = "Navigating ${ctx.dasha.currentMahadasha}–${ctx.dasha.currentAntardasha} for promotions and enterprise",
                executiveSummary = "Your current ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha frame immediate career priorities, with sub-period transitions signaling strategic windows for role changes, upskilling, or capital allocation.",
                contentParagraphs = listOf(
                    "Promotions, career pivots, and business milestones rarely happen randomly; they cluster during Antardashas tied to the 10th Lord (${tenth?.ruler}), 11th Lord (${eleventh?.ruler}), Lagna Lord (${ctx.chart.ascendant.ruler}), or planets sitting inside D10 angles.",
                    "In ${profile.name}'s active ${ctx.dasha.currentMahadasha}–${ctx.dasha.currentAntardasha} sub-period, examine how ${ctx.dasha.currentAntardasha} interacts with House 10 and House 11. Supportive Antardashas invite visible launches and compensation negotiation; reflective sub-periods favor skill depth, audits, and strategic preparation.",
                    "Sustained career fulfillment honors dharma alongside artha: ethical contracts, punctual follow-through, and generous mentorship create enduring goodwill across every planetary cycle."
                ),
                tables = listOf(ReportContextHelper.activeAntardashaTable(ctx)),
                traditionalInsights = listOf(
                    "Upachaya Dashas often begin modestly and climb strongly in their second half.",
                    "Transparent financial integrity protects 2nd and 9th house fortune across changing cycles."
                ),
                practicalGuidance = listOf(
                    "Prepare promotion or launch portfolios ahead of favorable Antardasha transitions listed above.",
                    "Dedicate Thursday mornings to strategic long-term learning and mentorship."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.DASHA_TIMELINE_BAR,
                    title = "Vimshottari Career & Financial Timing Map",
                    caption = "Active ${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha} period on the 120-year timeline.",
                    chart = ctx.chart,
                    dasha = ctx.dasha
                ),
                chapterConclusion = "Pairing Dasha awareness with D10 precision equips you to act boldly in expansion windows and prepare wisely during consolidation cycles."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Vedic Career Calling (D10), Dhana/Labha Wealth Architecture & Shadbala Roadmap",
            badgeText = "Chitra Paksha Sidereal • D1 + D10 Career Lens",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Parashari, D10 Dasamsa & Ashtakavarga Career Analysis • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Career & Financial Abundance dossier synthesizes ${profile.name}'s 10th House Karma Bhava, Dasamsa (D10) divisional chart, Houses 2 and 11 wealth channels, sixfold Shadbala strength, Sarvashtakavarga bindus, and active Vimshottari timing cycles.",
                "Every interpretation is derived deterministically from your sidereal birth coordinates to offer practical, non-speculative clarity on vocational positioning and fiscal stewardship."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(4),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "With 10th Lord ${tenth?.ruler} in House ${tenthLordPos?.house ?: 10} and D10 Lagna in ${ctx.d10Placements.firstOrNull()?.second ?: "Capricorn"}, steady specialization paired with transparent financial discipline unlocks long-term abundance.",
                "Revisit your Antardasha schedule ahead of major career negotiations or enterprise launches."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildDoshaRemedial(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val moon = ctx.planet("Moon")
        val mars = ctx.planet("Mars")
        val rahu = ctx.planet("Rahu")
        val ketu = ctx.planet("Ketu")

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Kaal Sarp Yoga Audit & Nodal Axis Synthesis",
                subtitle = "Rahu in House ${ctx.kaalSarp.rahuHouse} (${rahu?.sign}) & Ketu in House ${ctx.kaalSarp.ketuHouse} (${ketu?.sign})",
                executiveSummary = "Kaal Sarp screening evaluates whether all seven visible planets sit inside one arc between Rahu and Ketu: ${ctx.kaalSarp.typeName} (${if (ctx.kaalSarp.isPresent) "Present — ${ctx.kaalSarp.severity}" else "Clear"}).",
                contentParagraphs = listOf(
                    "Kaal Sarp Yoga is said to occur when all seven classical planets (Sun through Saturn) fall inside a single semicircle bounded by Rahu and Ketu. Even when present, classical commentators distinguish full encirclement from partial exceptions where one or more planets sit outside the nodal axis or break encirclement through angular conjunctions.",
                    "In ${profile.name}'s sidereal chart, Rahu stands in House ${ctx.kaalSarp.rahuHouse} (${rahu?.sign}) and Ketu opposes in House ${ctx.kaalSarp.ketuHouse} (${ketu?.sign}). Calculation result: ${ctx.kaalSarp.typeName}. ${ctx.kaalSarp.description}",
                    if (ctx.kaalSarp.planetsOutsideAxis.isNotEmpty()) {
                        "Because ${ctx.kaalSarp.planetsOutsideAxis.joinToString(", ")} fall outside the Rahu–Ketu hemisphere, strict encirclement is broken—allowing independent initiative and calm clarity."
                    } else {
                        "Mindful grounding practices—honest planning, avoiding rushed shortcuts, and daily breathwork—transform nodal intensity into focused determination."
                    }
                ),
                tables = listOf(
                    ReportTable(
                        title = "Nodal Axis & Kaal Sarp Verification",
                        headers = listOf("Check Item", "Calculated Data", "Meaning"),
                        rows = listOf(
                            listOf("Rahu & Ketu Axis", "Rahu H${ctx.kaalSarp.rahuHouse} (${rahu?.sign}) / Ketu H${ctx.kaalSarp.ketuHouse} (${ketu?.sign})", "Marks areas of intense ambition vs intuitive detachment."),
                            listOf("Planets Outside Arc", ctx.kaalSarp.planetsOutsideAxis.joinToString(", ").ifBlank { "All 7 classical Grahas within arc" }, if (ctx.kaalSarp.isPresent) "Requires steady ethical grounding." else "No full Kaal Sarp encirclement."),
                            listOf("Kaal Sarp Verdict", "${ctx.kaalSarp.typeName} (${ctx.kaalSarp.severity})", ctx.kaalSarp.description)
                        ),
                        columnWeights = listOf(1.0f, 1.35f, 1.65f)
                    )
                ),
                traditionalInsights = listOf(
                    "Modern Jyotish treats nodal concentration as a call for disciplined focus rather than fatalistic fear.",
                    "Humility, truthfulness, and respectful service pacify Rahu and Ketu naturally."
                ),
                practicalGuidance = listOf(
                    "Break long-term ambitions into measurable milestones rather than seeking instant leaps.",
                    "Keep sleep routines steady and spend quiet time outdoors each morning."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Natal Nodal Axis & House Placement (D1)",
                    caption = "Showing Rahu in House ${ctx.kaalSarp.rahuHouse} and Ketu in House ${ctx.kaalSarp.ketuHouse}.",
                    chart = ctx.chart
                ),
                chapterConclusion = "Evaluated objectively, your Rahu–Ketu axis becomes a compass for purposeful discipline rather than anxiety."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Shani Sade Sati 7.5-Year Transit Audit",
                subtitle = "Current Saturn in ${ctx.sadeSati.currentSaturnSign} relative to ${ctx.sadeSati.natalMoonSign} Natal Moon",
                executiveSummary = "Sade Sati status: ${if (ctx.sadeSati.isActive) "Active — ${ctx.sadeSati.currentPhase} (${ctx.sadeSati.intensity})" else "Outside Sade Sati"} with transiting Saturn currently in ${ctx.sadeSati.currentSaturnSign} against your ${moon?.sign ?: "Leo"} Moon.",
                contentParagraphs = listOf(
                    "Shani Sade Sati spans approximately 7.5 years as slow-moving Saturn crosses the 12th, 1st, and 2nd zodiac signs relative to your natal Moon sign (Rising, Peak, and Setting phases). Far from being purely punitive, classical tradition views Sade Sati as Saturn's apprenticeship in realism, patience, and durable foundations.",
                    "For ${profile.name} (Janma Rashi ${ctx.sadeSati.natalMoonSign}), transiting Saturn occupies ${ctx.sadeSati.currentSaturnSign}, placing Sade Sati status at: ${if (ctx.sadeSati.isActive) ctx.sadeSati.currentPhase else "Not Active"}. ${ctx.sadeSati.summary}",
                    "Evaluating Saturn alongside your Moon's Ashtakavarga bindus shows how comfortably you handle Saturnine responsibility: disciplined scheduling, humble persistence, and fair treatment of coworkers always yield Saturn's strongest protection."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Three-Phase Sade Sati Cycle Overview",
                        headers = listOf("Phase", "Sign Relative to Moon", "Status & Theme"),
                        rows = ctx.sadeSati.phases.map { ph ->
                            listOf(ph.phase, "${ph.sign} (${ph.approxPeriod})", "${ph.status} — ${ph.focus}")
                        },
                        columnWeights = listOf(1.1f, 1.25f, 1.65f)
                    )
                ),
                traditionalInsights = listOf(
                    "Saturn rewards humility, punctuality, and honest labor during all three phases of Sade Sati.",
                    "Charts with strong Shadbala Saturn or high SAV bindus in Moon signs navigate Saturn transits with resilient composure."
                ),
                practicalGuidance = listOf(
                    "Avoid impulsive debt or shortcuts during Saturn transits; build clean financial buffers.",
                    "Offer sincere kindness to elderly relatives and support staff on Saturdays."
                ),
                chapterConclusion = "Understanding Saturn's exact sign relative to your ${ctx.sadeSati.natalMoonSign} Moon turns Saturnine seasons into pillars of lasting maturity."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Mangal Dosha & Relational Vitality Verification",
                subtitle = "Mars in House ${ctx.mangal.marsHouseFromLagna} (Lagna) & House ${ctx.mangal.marsHouseFromMoon} (Moon)",
                executiveSummary = "Mars stands in ${mars?.sign} (H${ctx.mangal.marsHouseFromLagna} from Lagna, H${ctx.mangal.marsHouseFromMoon} from Moon). Verdict: ${ctx.mangal.verdict}.",
                contentParagraphs = listOf(
                    "Objective Mangal Dosha verification examines Mars across both Ascendant and Moon reference frames alongside all classical Bhanga (cancellation) clauses—such as Mars in own/exalted sign, benefic conjunctions, or mutual symmetry.",
                    "Your chart yields: ${ctx.mangal.verdict}. ${if (ctx.mangal.cancellations.isNotEmpty()) "Cancellation rules satisfied: ${ctx.mangal.cancellations.joinToString("; ")}." else "Mindful communication and balanced emotional pacing ensure Martian drive energizes rather than strains relationships."}",
                    "When matching charts in marriage or business partnerships, always examine the full 36-point Ashtakoot matrix alongside Mars house parity rather than relying on isolated fear."
                ),
                tables = listOf(ReportContextHelper.transitAndDoshaTable(ctx)),
                traditionalInsights = listOf(
                    "Classical exceptions (Mangal Bhanga) dissolve perceived friction in a majority of charts when properly audited.",
                    "Physical exercise and honest communication keep Mars constructive and protective."
                ),
                practicalGuidance = listOf(
                    "Channel assertive energy into decisive focus at work rather than domestic impatience.",
                    "Run full two-person Ashtakoot comparison whenever formalizing marriage plans."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.SOUTH_INDIAN_D1,
                    title = "South Indian Sign Verification (Mars & Saturn)",
                    caption = "Fixed sign grid confirming exact sign rulership and aspects.",
                    chart = ctx.chart
                ),
                chapterConclusion = "Transparent Mangal verification clears unnecessary worry and guides constructive communication."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Pitra Dosha, Retrograde Gravity & Constitutional Balance",
                subtitle = "Ancestral reverence check (${if (ctx.pitra.isPresent) ctx.pitra.severity else "Clear"}) and energetic equilibrium",
                executiveSummary = "Pitra Dosha status: ${if (ctx.pitra.isPresent) "${ctx.pitra.severity} (${ctx.pitra.triggers.joinToString("; ")})" else "Clear"}. Combining Pitra audit with Ashtakavarga bindu pacing supports emotional poise and vital daily balance.",
                contentParagraphs = listOf(
                    "Pitra Dosha in Vedic tradition symbolizes unresolved ancestral responsibilities or Solar/9th-house tests—classically checked via Sun, Moon, 9th House/Lord, and Rahu/Ketu/Saturn intersections. In ${profile.name}'s chart, Pitra audit reads: ${if (ctx.pitra.isPresent) ctx.pitra.severity else "Clear"}. ${ctx.pitra.description}",
                    "Rather than superstitious anxiety, Pitra awareness encourages gratitude toward parents, elders, mentors, and lineage—remembering family roots with dignity while resolving unfinished duties gracefully.",
                    "Alongside ancestral mindfulness, balancing elemental energy across Fire (${ctx.chart.elementBalance.fire}%), Earth (${ctx.chart.elementBalance.earth}%), Air (${ctx.chart.elementBalance.air}%), and Water (${ctx.chart.elementBalance.water}%) through steady sleep, nourishing food, and quiet breathing sustains holistic vitality without replacing professional healthcare."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Pitra Audit & Elemental Equilibrium",
                        headers = listOf("Diagnostic Lens", "Calculated State", "Supportive Action"),
                        rows = listOf(
                            listOf("Pitra Dosha Screening", if (ctx.pitra.isPresent) ctx.pitra.severity else "Clear", ctx.pitra.description),
                            listOf("9th House (Dharma/Ancestors)", "${ctx.house(9)?.sign} • Lord ${ctx.lordOfHouse(9)}", "Honor parents, teachers, and ethical commitments."),
                            listOf("Dominant Element", "${ctx.chart.dominantElement} (F ${ctx.chart.elementBalance.fire}% / E ${ctx.chart.elementBalance.earth}% / A ${ctx.chart.elementBalance.air}% / W ${ctx.chart.elementBalance.water}%)", "Cultivate rest and grounding habits that balance ${ctx.chart.dominantElement.lowercase()} tempo."),
                            listOf("Peak / Caution SAV Sign", "Peak: ${ctx.ashtakavarga.strongestSign} | Caution: ${ctx.ashtakavarga.weakestSign}", "Pace heavy exertion calmly when slow transits cross ${ctx.ashtakavarga.weakestSign}.")
                        ),
                        columnWeights = listOf(1.1f, 1.3f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "Charitable food offerings on Amavasya and sincere respect toward elders align 9th-house solar harmony.",
                    "Balanced rest and mindfulness keep sensitive transits constructive rather than exhausting."
                ),
                practicalGuidance = listOf(
                    "Share wholesome meals or educational support quietly on new-moon (Amavasya) days.",
                    "Consult qualified medical professionals for any physical health concern; use Jyotish solely for reflective self-care."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.ASHTAKAVARGA_BAR,
                    title = "Ashtakavarga Resilience Across All 12 Signs",
                    caption = "Identifying supportive and sensitive sign sectors for steady pacing.",
                    chart = ctx.chart,
                    ashtakavarga = ctx.ashtakavarga
                ),
                chapterConclusion = "Respecting lineage, grounding daily vitality, and acting cleanly under sensitive transits dissolves Pitra and planetary friction naturally."
            ),
            GeneratedReportChapter(
                chapterNumber = 5,
                title = "Integrated Remedial Calendar & Sadhana Protocol",
                subtitle = "Non-dogmatic mantra, charitable service, and mindful self-stewardship",
                executiveSummary = "Bringing together Ishta Devata (${ctx.ishta.primaryDeity}), weekday charity, and breathwork offers calm, practical alignment tailored to your ${ctx.dasha.currentMahadasha} Mahadasha without costly or fear-driven rituals.",
                contentParagraphs = listOf(
                    "Across all authentic Sanskrit traditions, the highest Upaya (remedy) is refined conduct: truthful speech, kindness toward vulnerable beings, steady work ethic, and quiet gratitude. Ritual symbols such as mantras, Rudraksha beads, or gemstones act strictly as supportive reminders for consistent attention.",
                    "Based on ${profile.name}'s chart, focus daily mindfulness around your Ishta Devata (${ctx.ishta.primaryDeity}) with \"${ctx.ishta.mantra}\", complemented by practical weekly service aligned with Saturday Saturn balance and Tuesday Mars composure.",
                    "Select one or two sustainable habits from the remedy schedule below and practice them calmly for 90 days rather than scattering focus across dozens of complex rules."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Simplicity and sincerity practiced daily outweigh elaborate occasional rituals.",
                    "Mantra recitation calms Manas (Moon) and sharpens ethical discernment across every Dasha."
                ),
                practicalGuidance = listOf(
                    "Recite \"${ctx.ishta.mantra}\" softly for 5–10 minutes each morning before checking messages.",
                    "Pair inner contemplation with quiet charitable giving suited to your means."
                ),
                chapterConclusion = "Calm, sincere practice turns every Dosha audit into an invitation for deeper resilience, wisdom, and peace."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Objective Verification of Kaal Sarp, Sade Sati, Mangal & Pitra Doshas with Practical Upayas",
            badgeText = "Chitra Paksha Sidereal • Fear-Free Verification",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Dosha Screening & Traditional Remedial Audit • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Dosha & Remedial Audit provides a calm, mathematically transparent verification of Kaal Sarp Yoga, Shani Sade Sati, Mangal Dosha, and Pitra Dosha for ${profile.name}.",
                "Each result lists exact planetary houses, signs, and classical cancellation checks alongside grounded, ethical remedies."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(4),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx),
            overallConclusion = listOf(
                "With transparent Dosha verification complete, focus daily effort on consistent habits, mindful breathwork, and constructive service rather than superstition.",
                "Revisit Sade Sati and transit sections annually as slow planets shift signs."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }
}
