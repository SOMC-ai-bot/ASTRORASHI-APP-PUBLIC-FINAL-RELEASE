package com.astronex.app.model

import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.VedicCalculators

internal object TimelineRemediesSpecializedBuilders {

    fun buildVimshottariTimeline(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val moon = ctx.planet("Moon")
        val activeMaha = ctx.dasha.mahadashas.find { it.isCurrent } ?: ctx.dasha.mahadashas.first()
        val mahaPlanet = ctx.planet(ctx.dasha.currentMahadasha)
        val antarPlanet = ctx.planet(ctx.dasha.currentAntardasha)
        val activeAntarObj = activeMaha.antardashas.find { it.isCurrent }
        val pratyantarRows = (activeAntarObj?.pratyantardashas ?: emptyList()).map { pr ->
            listOf(
                "${activeMaha.lord} / ${activeAntarObj?.lord ?: ctx.dasha.currentAntardasha} / ${pr.lord}${if (pr.isCurrent) " [NOW]" else ""}",
                "${pr.startDate} to ${pr.endDate}",
                "Micro-cycle ruled by ${pr.lord} in House ${ctx.planet(pr.lord)?.house ?: 1}."
            )
        }

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Birth Nakshatra Anchor & 120-Year Dasha Clock",
                subtitle = "${ctx.dasha.birthNakshatra} (${ctx.dasha.birthNakshatraLord}) • Opening balance ${ctx.dasha.balanceYearsAtBirth} yrs",
                executiveSummary = "Your 120-year Vimshottari clock begins in ${ctx.dasha.birthNakshatra} Nakshatra (Pada ${moon?.nakshatra?.pada ?: 1}, Lord ${ctx.dasha.birthNakshatraLord}), leaving ${ctx.dasha.balanceYearsAtBirth} years in your first Mahadasha at birth.",
                contentParagraphs = listOf(
                    "The Vimshottari Dasha framework is Jyotish's premier chronological engine, mapping 120 years across nine planetary rulers in fixed sequence: Ketu (7y), Venus (20y), Sun (6y), Moon (10y), Mars (7y), Rahu (18y), Jupiter (16y), Saturn (19y), and Mercury (17y).",
                    "Because ${profile.name}'s Moon occupies ${ctx.dasha.birthNakshatra} at ${ReportContextHelper.formatDegMin(moon?.degree ?: 0, moon?.minute ?: 0)} in ${moon?.sign ?: "Leo"}, the exact fraction elapsed inside that 13°20' lunar mansion leaves ${ctx.dasha.balanceYearsAtBirth} years remaining in ${ctx.dasha.birthNakshatraLord} Mahadasha from ${profile.birthDate}.",
                    "From that birth anchor forward, every major life transition can be timed precisely across Mahadashas, Antardashas, and Pratyantardashas."
                ),
                tables = listOf(ReportContextHelper.dashaTimelineTable(ctx)),
                traditionalInsights = listOf(
                    "Exact birth minute accuracy refines Moon longitude and sharpens Dasha boundary dates.",
                    "A planet delivers results blending its natural archetype, house occupancy, and house rulership."
                ),
                practicalGuidance = listOf(
                    "Bookmark major Mahadasha shift years as natural inflection points for study, relocation, or career pivots.",
                    "Evaluate each period relative to both Ascendant (${ctx.chart.ascendant.sign}) and Moon (${moon?.sign})."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.DASHA_TIMELINE_BAR,
                    title = "Full 120-Year Vimshottari Mahadasha Bar",
                    caption = "Proportional planetary seasons highlighting current ${ctx.dasha.currentMahadasha} epoch.",
                    chart = ctx.chart,
                    dasha = ctx.dasha
                ),
                chapterConclusion = "Anchored cleanly at ${ctx.dasha.birthNakshatra}, your Vimshottari timeline organizes a lifetime into clear, purposeful planetary chapters."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Active Mahadasha Deep Dive: ${ctx.dasha.currentMahadasha}",
                subtitle = "${activeMaha.startDate} to ${activeMaha.endDate} • House ${mahaPlanet?.house ?: 1} (${mahaPlanet?.sign ?: "Chart"})",
                executiveSummary = "${ctx.dasha.currentMahadasha} currently governs your overarching life climate (${activeMaha.startDate} to ${activeMaha.endDate}), activating House ${mahaPlanet?.house ?: 1} (${mahaPlanet?.sign ?: "chart"}) and the houses ruled by ${ctx.dasha.currentMahadasha}.",
                contentParagraphs = listOf(
                    "Every Mahadasha functions like an overarching multi-year season. During ${ctx.dasha.currentMahadasha} Mahadasha, ${ctx.dasha.currentMahadasha}'s natal dignity (${mahaPlanet?.dignity ?: "Balanced"}), Shadbala score, and house rulerships define where energy concentrates most visibly.",
                    "Stationed in ${mahaPlanet?.sign ?: "chart"} in House ${mahaPlanet?.house ?: 1}, ${ctx.dasha.currentMahadasha} highlights themes of ${ctx.house(mahaPlanet?.house ?: 1)?.theme?.substringAfter("— ") ?: "personal growth"}. Leaning willingly into those house priorities helps the period feel empowering rather than restrictive."
                ),
                tables = listOf(ReportContextHelper.shadbalaTable(ctx)),
                traditionalInsights = listOf(
                    "Mahadasha lords placed in Kendra (1,4,7,10) or Trikona (1,5,9) yield clearer visibility and constructive growth.",
                    "Honoring the positive traits of the Mahadasha lord steadies daily decision-making."
                ),
                practicalGuidance = listOf(
                    "Align annual career and learning targets directly with House ${mahaPlanet?.house ?: 1} responsibilities.",
                    "Keep patient perspective during temporary slow months within an otherwise productive Mahadasha."
                ),
                chapterConclusion = "Engaging consciously with ${ctx.dasha.currentMahadasha}'s house portfolio unlocks the deepest constructive potential of this epoch."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Active Antardasha & Sub-Period Schedule",
                subtitle = "Current sub-lord ${ctx.dasha.currentAntardasha} in House ${antarPlanet?.house ?: 1} (${antarPlanet?.sign ?: "Chart"})",
                executiveSummary = "Inside ${ctx.dasha.currentMahadasha} Mahadasha, nine Antardashas pace quarterly and annual shifts. Presently active: ${ctx.dasha.currentAntardasha} Antardasha (${activeAntarObj?.startDate ?: ""} to ${activeAntarObj?.endDate ?: ""}).",
                contentParagraphs = listOf(
                    "While the Mahadasha sets the multi-year climate, each Antardasha (Bhukti) introduces its sub-lord's immediate priorities. ${ctx.dasha.currentAntardasha} stands in House ${antarPlanet?.house ?: 1} (${antarPlanet?.sign ?: "chart"}, ${antarPlanet?.dignity ?: "Balanced"}), bringing House ${antarPlanet?.house ?: 1} conversations into sharper daily focus.",
                    "Inspecting the complete nine-Antardasha table below clarifies which upcoming months support career acceleration, relationship warmth, study, or quiet financial consolidation."
                ),
                tables = listOf(ReportContextHelper.activeAntardashaTable(ctx)),
                traditionalInsights = listOf(
                    "The relationship between the Mahadasha lord and Antardasha lord (friend, neutral, or tension) shapes whether months feel effortless or instructional.",
                    "Dasha Pravesh—the opening weeks of a new Antardasha—often signals incoming themes through subtle invitations."
                ),
                practicalGuidance = listOf(
                    "Plan launches or major proposals during Antardashas whose lords sit strongly in D1 and D9.",
                    "Use demanding sub-periods for systematic cleanups, debt reduction, and skill building."
                ),
                chapterConclusion = "Tracking Antardashas turns abstract long-term cycles into actionable seasonal planning."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Pratyantardasha Micro-Timing & Live Gochar Sync",
                subtitle = "Fine-grained monthly windows inside ${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha}",
                executiveSummary = "Pratyantardasha divides the active ${ctx.dasha.currentAntardasha} Antardasha into multi-week windows, synchronizing internal Dasha timing with current sidereal Gochar transits.",
                contentParagraphs = listOf(
                    "Classical practitioners combine Mahadasha, Antardasha, and Pratyantardasha with current sky transits (Gochar) before choosing dates for milestone decisions. When both the micro-dasha lord and transiting Jupiter or Saturn illuminate a natal house, results materialize swiftly.",
                    "Review the Pratyantardasha sub-windows below alongside current planetary transits to pace decisions deliberately across the coming months."
                ),
                tables = if (pratyantarRows.isNotEmpty()) {
                    listOf(
                        ReportTable(
                            title = "Pratyantardasha Sub-Windows (${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha})",
                            headers = listOf("Maha / Antar / Pratyantar", "Start & End Dates", "Focus"),
                            rows = pratyantarRows,
                            columnWeights = listOf(1.25f, 1.15f, 1.6f)
                        )
                    )
                } else emptyList(),
                traditionalInsights = listOf(
                    "Dasha opens the door; Gochar (transits) walks through it when both point toward the same house.",
                    "Combining Tara Bala checks with Pratyantardasha periods refines weekly scheduling."
                ),
                practicalGuidance = listOf(
                    "Cross-check key contracts against high-support Pratyantardasha weeks and Abhijit Muhurat.",
                    "Avoid overcommitting schedules during tight Dasha transition boundaries."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.TRANSIT_MATRIX,
                    title = "Present Transit Overlay Against Active Dasha",
                    caption = "Live sidereal Gochar planets interacting with natal houses.",
                    chart = ctx.chart,
                    transits = ctx.transits
                ),
                chapterConclusion = "Pratyantardasha timing equips you with realistic, week-by-week rhythm."
            ),
            GeneratedReportChapter(
                chapterNumber = 5,
                title = "Dasha Sandhi Transitions & Harmonizing Practices",
                subtitle = "Navigating planetary handoffs gracefully with steady routines",
                executiveSummary = "At every Dasha Sandhi (transition between Mahadashas or major Antardashas), decluttering old obligations and nurturing daily reflection keeps change constructive.",
                contentParagraphs = listOf(
                    "Periods near the final 5% of any Mahadasha and opening 5% of the next are termed Dasha Sandhi—natural bridges where old commitments conclude and new priorities emerge.",
                    "Rather than resisting transitions, approach Dasha Sandhi as seasonal pruning: complete pending paperwork, simplify schedules, prioritize sleep, and cultivate quiet mantra or gratitude practices suited to the incoming lord."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Major life shifts frequently cluster within six months before or after a Mahadasha transition.",
                    "Sincere ethical steadiness anchors smooth adaptation regardless of planetary shift."
                ),
                practicalGuidance = listOf(
                    "Conduct a quarterly review of open commitments ahead of each Antardasha shift.",
                    "Use quiet morning contemplation (\"${ctx.ishta.mantra}\") to stay centered through transitions."
                ),
                chapterConclusion = "Respecting the cadence of your 120-year Vimshottari clock replaces impatience with calm, strategic timing."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Complete 9-Mahadasha Calendar, Active Antardasha & Pratyantardasha Timing Roadmap",
            badgeText = "Chitra Paksha Sidereal • ${ctx.dasha.birthNakshatra} Anchor",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic 120-Year Vimshottari Dasha Calculation • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Vimshottari Timeline dossier calculates ${profile.name}'s complete 120-year sequence of Mahadashas, active Antardashas, and Pratyantardashas from Moon's exact sidereal longitude in ${ctx.dasha.birthNakshatra}.",
                "Use these chronological tables to align career launches, financial commitments, and personal renewal with natural planetary seasons."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "Presently operating in ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha, steady focus aligned with your schedule tables unlocks smooth progression.",
                "Consult the Antardasha and Pratyantardasha timelines quarterly when setting milestone goals."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildGemstonesMantras(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val asc = ctx.chart.ascendant
        val gem = ctx.gemstone
        val rud = ctx.rudraksha

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Ratna Shastra: Trikona Gemstone Guidance & Safety Rules",
                subtitle = "Life Stone (${gem.lifeStonePlanet}), Bhagya Stone (${gem.bhagyaStonePlanet}) & Contraindications",
                executiveSummary = "Based on ${asc.sign} Lagna, traditional Trikona gemstones align with Lagna Lord ${gem.lifeStonePlanet} (${gem.lifeStone}) and 9th Lord ${gem.bhagyaStonePlanet} (${gem.bhagyaStone}), while avoiding incompatible stones (${gem.avoidStones}).",
                contentParagraphs = listOf(
                    "Classical Ratna Shastra approaches gemstones cautiously: a stone symbolically amplifies its ruling planet's qualities, which means functional benefics—specifically the Lords of Trinal houses 1, 5, and 9—are traditionally favored over challenging 6th, 8th, or 12th house rulers.",
                    "For ${profile.name} (${asc.sign} Lagna), your primary Life Stone relates to Lagna Lord ${gem.lifeStonePlanet}: ${gem.lifeStone} (${gem.caratMin}, traditionally set in ${gem.metal} on the ${gem.finger}). Your Bhagya (9th Lord ${gem.bhagyaStonePlanet}) companion stone is ${gem.bhagyaStone}, and your 5th-Lord Vidya stone is ${gem.vidyaStone}.",
                    "Equally critical is knowing what to avoid: ${gem.avoidStones} are traditionally contraindicated without individualized review. Gemstones are symbolic spiritual and cultural practices—never guarantees of wealth, health cures, or automatic luck—and blue sapphire (Neelam) or cat's eye in particular should only be trialed cautiously after knowledgeable consultation."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Traditional Ratna Shastra Reference Matrix",
                        headers = listOf("Category", "Stone & Planet", "Traditional Spec & Caution"),
                        rows = listOf(
                            listOf("Life Stone (1st Lord)", "${gem.lifeStone} (${gem.lifeStonePlanet})", "${gem.caratMin} • Metal: ${gem.metal} • ${gem.finger}."),
                            listOf("Bhagya Stone (9th Lord)", "${gem.bhagyaStone} (${gem.bhagyaStonePlanet})", "Supports dharmic focus and steady learning."),
                            listOf("Vidya Stone (5th Lord)", gem.vidyaStone, "Associated with creativity, study, and discernment."),
                            listOf("Avoid Without Review", gem.avoidStones, "Traditionally incompatible with ${asc.sign} Lagna lordship balance.")
                        ),
                        columnWeights = listOf(1.05f, 1.3f, 1.65f)
                    )
                ),
                traditionalInsights = listOf(
                    "A gemstone never replaces disciplined action, ethical work, or medical expertise.",
                    "Only functional benefics (1st, 5th, 9th lords) are traditionally considered for everyday wearing."
                ),
                practicalGuidance = listOf(
                    "Verify natural, unheated authenticity via recognized gemological labs before purchasing any stone.",
                    "Conduct a calm trial period and discontinue immediately if you experience discomfort or restlessness."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Trikona House Lords (Houses 1, 5 & 9)",
                    caption = "Anchoring safe traditional Ratna selection on ${asc.sign} Lagna.",
                    chart = ctx.chart
                ),
                chapterConclusion = "Grounded in ${asc.sign} Trikona rulership, traditional gemstone guidance stays safe, conservative, and free of exaggerated claims."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Sacred Rudraksha & Mindful Contemplation",
                subtitle = "${rud.primaryMukhi} (${rud.rulingDeity}) & companion ${rud.secondaryMukhi}",
                executiveSummary = "Unlike gemstones that carry strict house-lord exclusions, Rudraksha beads are universally respected meditative aids. Your chart aligns with ${rud.primaryMukhi} (${rud.rulingDeity}) and companion ${rud.secondaryMukhi}.",
                contentParagraphs = listOf(
                    "Authentic Elaeocarpus ganitrus (Rudraksha) seeds have served contemplative practitioners across South Asia for centuries as tactile focus anchors during prayer and breathwork.",
                    "For ${profile.name}, ${rud.primaryMukhi} (linked to ${rud.rulingDeity}) offers gentle centering around ${rud.weakPlanetAddressed}, supported by ${rud.secondaryMukhi}. Traditional preparation notes: ${rud.wearingMethod}.",
                    "Consistent mindfulness while wearing or holding a mala settles anxious mental habits far more meaningfully than any decorative ornament."
                ),
                tables = listOf(ReportContextHelper.shadbalaTable(ctx)),
                traditionalInsights = listOf(
                    "5 Mukhi Panchmukhi Rudraksha is considered universally safe and calming for contemplative daily wear.",
                    "Rudraksha beads require simple cleanliness, natural oil conditioning, and respectful care."
                ),
                practicalGuidance = listOf(
                    "Source genuine, unglued Nepalese or Indonesian Rudraksha beads from trusted suppliers.",
                    "Hold the bead or mala quietly during morning pranayama rather than treating it as passive magic."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.SHADBALA_BAR,
                    title = "Planetary Reserve Context for Remedial Focus",
                    caption = "Identifying which planets benefit most from patient daily sadhana.",
                    chart = ctx.chart,
                    shadbala = ctx.shadbala
                ),
                chapterConclusion = "Paired with quiet breathwork, Rudraksha practice nurtures steady emotional clarity."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Energized Beej & Ishta Devata Mantra Sadhana",
                subtitle = "Sound-based centering with \"${ctx.ishta.mantra}\" & ${rud.beejMantra}",
                executiveSummary = "Your Jaimini Ishta Devata guides contemplation toward ${ctx.ishta.primaryDeity} with \"${ctx.ishta.mantra}\", complemented by planetary Beej mantras for ${gem.lifeStonePlanet}.",
                contentParagraphs = listOf(
                    "In Sanskrit philosophy, Mantra means 'that which protects and stabilizes the mind through steady repetition.' Unlike physical objects, mantra practice costs nothing, carries zero side effects, and strengthens concentration from within.",
                    "Daily sadhana anchors around your Ishta Devata (${ctx.ishta.primaryDeity}): chanting \"${ctx.ishta.mantra}\" clearly at sunrise, alongside ${gem.dayAndMantra} and Rudraksha Beej mantra ${rud.beejMantra} (108 repetitions on a mala or 11 calm minutes).",
                    "Focus on unhurried pronunciation and slow exhalations—letting sound settle the nervous system before daily work begins."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Personal Mantra & Weekday Schedule",
                        headers = listOf("Practice", "Mantra / Text", "Suggested Cadence"),
                        rows = listOf(
                            listOf("Ishta Devata (${ctx.ishta.primaryDeity})", ctx.ishta.mantra, "Daily morning 27 or 108 repetitions with slow breathing."),
                            listOf("Lagna Lord (${gem.lifeStonePlanet})", gem.dayAndMantra.substringAfter("• ").trim(), gem.dayAndMantra.substringBefore("•").trim()),
                            listOf("Rudraksha Beej", rud.beejMantra, "During morning meditation or Mondays."),
                            listOf("Active Dasha (${ctx.dasha.currentMahadasha})", "Respectful contemplation of ${ctx.dasha.currentMahadasha} virtues", "Weekly charity & patient self-discipline.")
                        ),
                        columnWeights = listOf(1.1f, 1.55f, 1.35f)
                    )
                ),
                traditionalInsights = listOf(
                    "Gentle mental or whispered chanting steadies attention without vocal strain.",
                    "Pair mantra discipline with compassionate speech toward family and colleagues."
                ),
                practicalGuidance = listOf(
                    "Begin with just 5 minutes daily at the same morning hour to make consistency effortless.",
                    "Keep a small journal noting mental calm and focus after 40 days of steady practice."
                ),
                chapterConclusion = "Consistent mantra reflection brings immediate inward clarity at zero risk."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Ethical Seva, Charity & Practical Safeguards",
                subtitle = "Integrating outer generosity with realistic expectations",
                executiveSummary = "Classical texts affirm that Dana (quiet generosity) and ethical conduct remain the most transformative remedies across all planets and Dashas.",
                contentParagraphs = listOf(
                    "No gemstone or mantra substitutes for honesty, punctual promises, and kindness toward those around you. Classical Jyotish places Seva (selfless service) and Dana (charitable giving) at the pinnacle of remedial philosophy because generosity softens egoic fear.",
                    "Align weekly acts of goodwill with your chart—supporting education or libraries on Thursdays, offering wholesome food on Saturdays, and maintaining respectful gratitude toward elders and mentors."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Quiet charity given without publicity purifies mental restlessness across demanding Dashas.",
                    "Remedies complement—never replace—medical care, financial planning, and steady effort."
                ),
                practicalGuidance = listOf(
                    "Choose one charitable cause you genuinely care about and contribute consistently.",
                    "Treat all astrological prescriptions as reflective tools supporting balanced living."
                ),
                chapterConclusion = "Combining mindful mantras, optional traditional tokens, and generous daily character creates lasting inner and outer harmony."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Safe Trikona Gemstone Reference, Sacred Rudraksha & Personal Mantra Sadhana Guide",
            badgeText = "Chitra Paksha Sidereal • Traditional Upaya Reference",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Traditional Ratna, Rudraksha & Mantra Reference • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This remedial reference guide calculates traditional Trikona gemstones, Rudraksha pairings, and personal Ishta Devata mantras specifically from ${profile.name}'s ${asc.sign} Lagna and Atmakaraka ${ctx.ishta.atmakaraka}.",
                "All recommendations emphasize safety, clarity, and non-dogmatic mindfulness without exaggerated claims."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx),
            overallConclusion = listOf(
                "Whether practicing daily mantra meditation or exploring a traditional Trikona gem after personal review, let calm consistency be your compass.",
                "Grounded character and steady habits reinforce every house in your chart."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildVarshphala(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val varsh = ctx.varshphala
        val munthaHouseSav = ctx.ashtakavarga.savTotals[
            AstrologyCalculator.ZODIAC_SIGNS.indexOf(varsh.munthaSign).coerceAtLeast(0)
        ]

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Tajika Solar Return (${varsh.targetYear}) & Muntha Progression",
                subtitle = "Completed Age ${varsh.completedAge} • Muntha in ${varsh.munthaSign} (House ${varsh.munthaHouse})",
                executiveSummary = "For solar year ${varsh.targetYear} (Completed Age ${varsh.completedAge}), your Annual Muntha advances to ${varsh.munthaSign} in House ${varsh.munthaHouse} from natal Lagna, ruled by ${varsh.munthaLord} (${munthaHouseSav} SAV bindus).",
                contentParagraphs = listOf(
                    "Varshphala—the classical Tajika system of annual horoscopy—evaluates each birthday-to-birthday year as a self-contained twelve-month cycle anchored to your exact solar return. Rather than waiting solely on multi-year Dashas, Tajika zooms into what stands prominently in front of you during ${varsh.targetYear}.",
                    "Central to Varshphala is Muntha: advancing one zodiac sign per completed year of life from your ${ctx.chart.ascendant.sign} natal Ascendant. At completed age ${varsh.completedAge}, Muntha rests in ${varsh.munthaSign}, activating your House ${varsh.munthaHouse} (${ctx.house(varsh.munthaHouse)?.theme?.substringAfter("— ") ?: "annual themes"}), governed by ${varsh.munthaLord}.",
                    "Annual Assessment: ${varsh.verdict}. Because ${varsh.munthaSign} carries $munthaHouseSav Sarvashtakavarga bindus in your natal chart, check how smoothly opportunities arrive in House ${varsh.munthaHouse} affairs this year."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Tajika Varshphala (${varsh.targetYear}) Core Parameters",
                        headers = listOf("Tajika Factor", "Calculated Result", "Annual Meaning"),
                        rows = listOf(
                            listOf("Target Solar Year", "${varsh.targetYear} (Age ${varsh.completedAge})", "Annual cycle running from birthday to birthday."),
                            listOf("Annual Muntha", "${varsh.munthaSign} (House ${varsh.munthaHouse})", "Focuses yearly momentum into House ${varsh.munthaHouse} priorities."),
                            listOf("Muntha Lord", varsh.munthaLord, "Placement of ${varsh.munthaLord} (H${ctx.planet(varsh.munthaLord)?.house ?: 1}) steers annual results."),
                            listOf("Varshesha (Year Lord)", varsh.yearLord, "Chief executive planet overseeing ${varsh.targetYear} initiatives."),
                            listOf("Active Mahadasha Sync", "${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha}", "Annual Varshphala always works inside your active Vimshottari tide.")
                        ),
                        columnWeights = listOf(1.1f, 1.3f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "Muntha occupying Houses 1, 2, 3, 5, 9, 10, or 11 generally supports visible progress and confident expansion.",
                    "When Muntha crosses Houses 4, 6, 8, or 12, prioritizing rest, thorough due diligence, and clean budgets protects momentum."
                ),
                practicalGuidance = listOf(
                    "Set your top three ${varsh.targetYear} goals directly around House ${varsh.munthaHouse} priorities.",
                    "Maintain calm pace around birthday-month transitions when the solar cycle resets."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Natal D1 Reference Highlighting Muntha House ${varsh.munthaHouse}",
                    caption = "Tracking ${varsh.munthaSign} (H${varsh.munthaHouse}) relative to ${ctx.chart.ascendant.sign} Lagna.",
                    chart = ctx.chart
                ),
                chapterConclusion = "With Muntha in ${varsh.munthaSign} (H${varsh.munthaHouse}), ${varsh.targetYear} asks for clear attention toward ${ctx.house(varsh.munthaHouse)?.theme?.substringAfter("— ") ?: "annual priorities"}."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Varshesha (Lord of the Year): ${varsh.yearLord}",
                subtitle = "Collaborating with ${ctx.dasha.currentMahadasha} Mahadasha and ${varsh.munthaLord}",
                executiveSummary = "As Lord of the Year (${varsh.targetYear}), ${varsh.yearLord} governs annual enterprise, health rhythm, and resource decisions alongside your active ${ctx.dasha.currentMahadasha} Mahadasha.",
                contentParagraphs = listOf(
                    "In Tajika doctrine, the Varshesha (Lord of the Year) acts as the chief executive of the twelve-month cycle. Your ${varsh.targetYear} Varshesha is ${varsh.yearLord}, stationed natally in ${ctx.planet(varsh.yearLord)?.sign ?: "chart"} (House ${ctx.planet(varsh.yearLord)?.house ?: 1}, ${ctx.planet(varsh.yearLord)?.dignity ?: "Balanced"}).",
                    "Evaluating how ${varsh.yearLord} cooperates with Muntha Lord ${varsh.munthaLord} and current Mahadasha Lord ${ctx.dasha.currentMahadasha} illuminates whether the year favors bold expansion, strategic partnerships, or patient restructuring."
                ),
                tables = listOf(ReportContextHelper.shadbalaTable(ctx)),
                traditionalInsights = listOf(
                    "Strong Shadbala backing the Varshesha helps annual plans hold firm despite shifting market noise.",
                    "Friendship between Varshesha and active Mahadasha lord eases workload and collaboration."
                ),
                practicalGuidance = listOf(
                    "Reserve the weekday ruled by ${varsh.yearLord} for strategic planning and decisive outreach.",
                    "Align budget reserves early in the solar year rather than improvising mid-year."
                ),
                chapterConclusion = "Collaborating with ${varsh.yearLord}'s strengths makes your ${varsh.targetYear} strategy cohesive and realistic."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Quarterly Strategy & Ashtakavarga Support",
                subtitle = "Balancing ambition across favorable and sensitive sectors",
                executiveSummary = "Mapping ${varsh.targetYear} transits against your 337-bindu Sarvashtakavarga profile guides when to launch initiatives versus consolidate gains.",
                contentParagraphs = listOf(
                    "A productive annual plan breaks twelve months into clear quarters rather than pushing full throttle every week. Comparing how transiting Sun, Jupiter, and Mars pass through your high-SAV signs (${ctx.ashtakavarga.strongestSign}) versus lower-SAV signs (${ctx.ashtakavarga.weakestSign}) creates natural cadence.",
                    "Whenever ${varsh.yearLord} and ${varsh.munthaLord} receive benefic transit support, accelerate launches and negotiations; during quieter quarters, audit contracts and safeguard recovery."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Tajika Yogic aspects (Itthasala and Ishrafa) emphasize timely action before opportunities pass.",
                    "Combining annual SAV awareness with Muhurat selection boosts execution quality."
                ),
                practicalGuidance = listOf(
                    "Schedule quarterly personal audits every 90 days counting from your birth date.",
                    "Pair high-effort quarters with intentional rest blocks."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.ASHTAKAVARGA_BAR,
                    title = "Annual SAV Bindu Reference Across 12 Signs",
                    caption = "Guiding ${varsh.targetYear} launches toward high-support signs (${ctx.ashtakavarga.strongestSign}).",
                    chart = ctx.chart,
                    ashtakavarga = ctx.ashtakavarga
                ),
                chapterConclusion = "Quarterly alignment with SAV bindus keeps your ${varsh.targetYear} trajectory balanced and focused."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Annual Safeguards & Mindful Practices",
                subtitle = "Simple Tajika habits for steady progress through ${varsh.targetYear}",
                executiveSummary = "Grounded weekly habits supporting ${varsh.yearLord} and ${varsh.munthaLord} ensure smooth adaptation throughout the ${varsh.targetYear} solar cycle.",
                contentParagraphs = listOf(
                    "Small daily habits outperform occasional grand resolutions across every solar return. Supporting ${varsh.yearLord} through punctuality, structured calendars, and quiet weekday gratitude keeps annual stress manageable.",
                    "Revisit your birth-month goals halfway through ${varsh.targetYear} to celebrate progress and recalibrate priorities calmly."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Every completed birthday offers a fresh reset for intentions and practical habits.",
                    "Gratitude and ethical speech steady the annual chart."
                ),
                practicalGuidance = listOf(
                    "Honor ${varsh.yearLord}'s weekday with focused service or mentoring.",
                    "Review upcoming Antardasha transitions alongside this annual plan."
                ),
                chapterConclusion = "Stewarding Muntha in ${varsh.munthaSign} and Varshesha ${varsh.yearLord} empowers a purposeful, resilient ${varsh.targetYear}."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Annual ${varsh.targetYear} Solar Return: Muntha (${varsh.munthaSign}), Varshesha (${varsh.yearLord}) & Quarterly Strategy",
            badgeText = "Tajika Varshphala • Solar Year ${varsh.targetYear}",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Tajika Annual Progression & SAV Synthesis • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Varshphala report computes ${profile.name}'s ${varsh.targetYear} annual solar cycle—Muntha progression, Varshesha (Lord of the Year), and quarterly Ashtakavarga alignment.",
                "Use it as a practical yearly planner aligned with both your natal chart and active ${ctx.dasha.currentMahadasha} Mahadasha."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "With Muntha activating House ${varsh.munthaHouse} (${varsh.munthaSign}) under ${varsh.yearLord}'s stewardship, ${varsh.targetYear} rewards steady planning and realistic pacing.",
                "Pair this annual outlook with live Gochar transit updates each quarter."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildTransits(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val moon = ctx.planet("Moon")
        val tara = ctx.taraChandra

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Live Sidereal Gochar Overview (From Lagna & Moon)",
                subtitle = "Present-day planetary transits calculated deterministically for ${ctx.generatedDate}",
                executiveSummary = "Live ephemeris evaluation tracks present transiting planets relative to your ${ctx.chart.ascendant.sign} Lagna and ${moon?.sign ?: "Leo"} Moon, highlighting high-impact alignments across ${ctx.transits.take(3).joinToString(", ") { "${it.transitPlanet} in ${it.transitSign}" }}.",
                contentParagraphs = listOf(
                    "Gochar (planetary transit analysis) evaluates the real-time positions of planets in the sky against your permanent natal blueprint. Because slow planets—Jupiter (~1 year per sign), Rahu/Ketu (~1.5 years per sign), and Saturn (~2.5 years per sign)—remain in one house for extended periods, their transits define the multi-quarter seasons you live through right now.",
                    "In Jyotish, Gochar is traditionally weighed primarily from Janma Rashi (${moon?.sign ?: "Leo"} Moon) for emotional experience and secondarily from ${ctx.chart.ascendant.sign} Lagna for concrete worldly events. Cross-referencing both reference frames reveals where external conditions support acceleration versus patience.",
                    "Evaluated deterministically for ${ctx.generatedDate}, ${ctx.transits.size} primary transit alignments stand out in your sky chart right now, detailed in the Gochar table and visual matrix below."
                ),
                tables = listOf(ReportContextHelper.transitAndDoshaTable(ctx)),
                traditionalInsights = listOf(
                    "Transits activate natal promises only when corroborated by your active Vimshottari Mahadasha or Antardasha.",
                    "Benefic transits through high-SAV signs amplify constructive breakthroughs."
                ),
                practicalGuidance = listOf(
                    "Focus new initiatives during supportive Jupiter transit houses while honoring Saturnine precision.",
                    "Avoid reacting impulsively to short-lived Mars or Moon fluctuations."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.TRANSIT_MATRIX,
                    title = "Current Sidereal Gochar Transit Matrix",
                    caption = "Calculated planetary transits and aspect geometry as of ${ctx.generatedDate}.",
                    chart = ctx.chart,
                    transits = ctx.transits
                ),
                chapterConclusion = "Seeing live sky movements mapped cleanly to your natal Lagna and Moon equips you for proactive timing."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Jupiter & Saturn Slow-Cycle Shifts",
                subtitle = "Expansion versus structural consolidation across your houses",
                executiveSummary = "Transiting Saturn in ${ctx.sadeSati.currentSaturnSign} sets structural tests while Jupiter guides growth, mentorship, and perspective across your chart.",
                contentParagraphs = listOf(
                    "Jupiter and Saturn act as the two master timekeepers of Gochar. Jupiter bestows optimism, teaching, financial headroom, and ethical support across whichever house it occupies and aspects (5th, 7th, and 9th houses from itself). Saturn demands accountability, clean systems, and realism.",
                    "With Saturn transiting ${ctx.sadeSati.currentSaturnSign}, Sade Sati status stands at ${if (ctx.sadeSati.isActive) ctx.sadeSati.currentPhase else "Not Active"}. Reviewing both planets' transit rows in your Gochar table highlights exactly which life arena deserves expansion versus steady maintenance."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "When Jupiter and Saturn jointly aspect a natal house or lord ('Double Transit'), major life milestones crystallize.",
                    "Saturn rewards steady preparation long before rewards become public."
                ),
                practicalGuidance = listOf(
                    "Double down on study, mentoring, and ethical outreach where Jupiter transits.",
                    "Keep commitments punctual and finances conservative wherever Saturn tests discipline."
                ),
                chapterConclusion = "Balancing Jupiter's vision with Saturn's discipline keeps multi-year growth resilient."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Rahu–Ketu Nodal Transits & Karmic Pivots",
                subtitle = "18-month evolutionary shifts across opposite house sectors",
                executiveSummary = "Transiting Rahu and Ketu always move backward through opposite signs, stirring curiosity and detachment across paired houses.",
                contentParagraphs = listOf(
                    "Every ~18 months, the lunar nodes Rahu and Ketu shift signs, redirecting attention toward new skills, unconventional ideas, or spiritual letting go. Rahu highlights hunger for growth and innovation; Ketu asks you to simplify clutter and release outdated attachments.",
                    "Notice the house axis currently activated by transiting Rahu and Ketu in your Gochar summary: innovate consciously on the Rahu side while keeping humility and boundaries firm."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Nodal transits across Houses 3, 6, 10, and 11 frequently spark entrepreneurial experimentation.",
                    "Nodal transits across angular 1/7 or 4/10 axes invite healthy renegotiation of work-life balance."
                ),
                practicalGuidance = listOf(
                    "Verify facts twice during Rahu transits before embracing unfamiliar financial pitches.",
                    "Respect quiet reflection and decluttering where Ketu transits."
                ),
                chapterConclusion = "Grounded awareness turns nodal restlessness into thoughtful innovation."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Daily Tara Bala & Chandra Bala Synchronization",
                subtitle = "Today's Moon in ${tara.todayMoonSign} (${tara.todayNakshatra}) • Tara #${tara.taraNumber} ${tara.taraName}",
                executiveSummary = "Today's sidereal Moon transits ${tara.todayMoonSign} in ${tara.todayNakshatra}, placing it in House ${tara.transitHouseFromMoon} from your ${tara.natalMoonSign} Moon (Tara #${tara.taraNumber}: ${tara.taraName}).",
                contentParagraphs = listOf(
                    "Beyond multi-year transits, classical Muhurat relies on Tara Bala (star-strength from birth Nakshatra to today's Nakshatra modulo 9) and Chandra Bala (lunar house from Janma Rashi) to judge day-to-day mental flow.",
                    "For ${ctx.generatedDate}, transit Moon sits in ${tara.todayMoonSign} (${tara.todayNakshatra})—House ${tara.transitHouseFromMoon} from your ${tara.natalMoonSign} Moon. Tara #${tara.taraNumber} (${tara.taraName}) status: ${if (tara.isTaraAuspicious) "Favorable" else "Mindful/Cautious"}. Guidance: ${tara.overallGuidance}"
                ),
                tables = listOf(
                    ReportTable(
                        title = "Daily Tara & Chandra Bala Snapshot (${ctx.generatedDate})",
                        headers = listOf("Lunar Indicator", "Computed Value", "Daily Practical Note"),
                        rows = listOf(
                            listOf("Natal / Today Nakshatra", "${tara.natalNakshatra} → ${tara.todayNakshatra}", "Measures mental resonance across the 27-star cycle."),
                            listOf("Tara Bala Result", "#${tara.taraNumber} ${tara.taraName}", if (tara.isTaraAuspicious) "Supportive star alignment for outreach." else "Good day for routine focus over high-stakes risk."),
                            listOf("Chandra Bala (House)", "H${tara.transitHouseFromMoon} (${tara.todayMoonSign} vs ${tara.natalMoonSign})", if (tara.isChandraBalaFavourable) "Emotional rhythm feels supported." else "Protect rest and calm pacing today.")
                        ),
                        columnWeights = listOf(1.1f, 1.3f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "Tara numbers 2 (Sampat), 4 (Kshema), 6 (Sadhana), 8 (Mitra), and 9 (Parama Mitra) are classically supportive.",
                    "Chandrashtama (Moon in 8th from natal Moon) favors quiet completion rather than confrontation."
                ),
                practicalGuidance = listOf(
                    "Check Daily Panchang and Tara Bala before locking non-urgent travel or negotiations.",
                    "Let gentle mindfulness smooth transient low-Chandra days."
                ),
                chapterConclusion = "Aligning big weeks with positive Tara and Chandra rhythm brings smoother daily execution."
            ),
            GeneratedReportChapter(
                chapterNumber = 5,
                title = "Ashtakavarga Receptivity & Strategic Transit Calendar",
                subtitle = "Using 337-bindu SAV scores to forecast smooth vs cautious months",
                executiveSummary = "Transits passing through ${ctx.ashtakavarga.strongestSign} enjoy peak environmental support, whereas ${ctx.ashtakavarga.weakestSign} benefits from measured preparation and conservative buffers.",
                contentParagraphs = listOf(
                    "No transit interpretation is complete without checking Sarvashtakavarga (SAV) bindu counts for the sign being visited. A traditionally heavy transit feels noticeably lighter across a 30+ bindu sign, while an average transit demands tighter discipline across a lower-bindu sign.",
                    "Keep the SAV chart below alongside your Gochar matrix when planning major career moves, relocations, or family milestones across the next 12 to 24 months."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "SAV scores quantify environmental readiness before a planet even enters a sign.",
                    "Combining Gochar, SAV, and Dasha prevents false alarms and reveals genuine green lights."
                ),
                practicalGuidance = listOf(
                    "Prioritize big launches when slow benefics cross ${ctx.ashtakavarga.strongestSign} or adjacent high-bindu houses.",
                    "Revisit the Live Panchang tab for Abhijit Muhurat and Hora timing on important days."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.ASHTAKAVARGA_BAR,
                    title = "12-Sign SAV Transit Filter",
                    caption = "Comparing bindu support across all 12 signs (Peak: ${ctx.ashtakavarga.strongestSign}).",
                    chart = ctx.chart,
                    ashtakavarga = ctx.ashtakavarga
                ),
                chapterConclusion = "Synthesizing Gochar, Tara Bala, and Sarvashtakavarga gives you a disciplined cosmic weather guide."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Real-Time Sidereal Gochar, Saturn/Jupiter Shifts, Tara Bala & SAV Transit Filter",
            badgeText = "Live Sidereal Ephemeris • ${ctx.generatedDate}",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Live Sidereal Gochar & Ashtakavarga Forecast • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Planetary Transits (Gochar) report calculates present-day sidereal sky positions as of ${ctx.generatedDate} directly against ${profile.name}'s ${ctx.chart.ascendant.sign} Ascendant and ${moon?.sign ?: "Leo"} Moon.",
                "By uniting slow planetary transits, Sade Sati screening, daily Tara/Chandra Bala, and 337-bindu Sarvashtakavarga scores, you gain practical clarity for upcoming quarters."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "Current transits operate inside your ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha—use high-SAV windows for initiative and quieter sectors for preparation.",
                "Check Panchang and Transit updates monthly to stay attuned to shifting planetary momentum."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildAshtakootMatching(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val moon = ctx.planet("Moon")
        val partnerBaseline = BirthProfile(
            id = "reference-baseline",
            name = "Reference Partner Baseline",
            relation = "Reference Match",
            birthDate = profile.birthDate,
            birthTime = "18:00",
            birthPlace = profile.birthPlace,
            latitude = profile.latitude,
            longitude = profile.longitude,
            timezone = profile.timezone
        )
        val partnerChart = AstrologyCalculator.calculateNatalChart(partnerBaseline, "sidereal")
        val partnerMoonLon = partnerChart.planets.find { it.name == "Moon" }?.fullDegree ?: 210.0
        val sampleMatch = AstrologyCalculator.calculateAshtakootMatching(
            moonLonA = moon?.fullDegree ?: 120.0,
            moonLonB = partnerMoonLon,
            nameA = profile.name,
            nameB = partnerBaseline.name
        )

        val kootaRows = sampleMatch.kootas.map { k ->
            listOf(k.koota, "${k.score} / ${k.maxScore}", k.area, "${k.meaning} (${k.details})")
        }

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Native Janma Nakshatra & 36-Guna Ashtakoot Framework",
                subtitle = "${moon?.sign ?: "Leo"} Rashi • ${moon?.nakshatra?.name ?: "Magha"} Pada ${moon?.nakshatra?.pada ?: 1}",
                executiveSummary = "For ${profile.name}, Ashtakoot compatibility anchors on ${moon?.sign ?: "Leo"} Moon in ${moon?.nakshatra?.name ?: "Magha"} (Pada ${moon?.nakshatra?.pada ?: 1}): Nadi ${moon?.nakshatra?.nadi ?: "Madhya"}, Gana ${moon?.nakshatra?.gana ?: "Manushya"}, Yoni ${moon?.nakshatra?.yoni ?: "Standard"}.",
                contentParagraphs = listOf(
                    "Ashtakoot Milan (literally 'eight-fold matching' totaling 36 points or Gunas) is classical Jyotish's structured framework for evaluating temperament, mental wavelength, communication, financial rhythm, and biological vitality between two partners based on their Moon longitudes.",
                    "Because this single-profile report evaluates ${profile.name} alongside a clearly labeled Reference Partner Baseline (${sampleMatch.personB.moonSign} / ${sampleMatch.personB.nakshatra}, scoring ${sampleMatch.totalScore}/36 Gunas = ${sampleMatch.percentage}%), it both profiles your own permanent lunar attributes and demonstrates how all 8 Kootas are scored in practice.",
                    "To compare against a specific person's exact birth date, time, and city, enter both birth profiles inside the interactive Kundli Matchmaking screen."
                ),
                tables = listOf(
                    ReportTable(
                        title = "${profile.name}'s Core Synastry Attributes (From Janma Nakshatra)",
                        headers = listOf("Synastry Parameter", "Calculated Value", "Compatibility Meaning"),
                        rows = listOf(
                            listOf("Janma Rashi (Moon)", "${moon?.sign} (${ReportContextHelper.formatDegMin(moon?.degree ?: 0, moon?.minute ?: 0)})", "Anchors Varna, Vashya, Graha Maitri, and Bhakoot."),
                            listOf("Janma Nakshatra & Pada", "${moon?.nakshatra?.name ?: "Magha"} (Pada ${moon?.nakshatra?.pada ?: 1})", "Determines Tara compatibility and mental rhythm."),
                            listOf("Gana (Temperament)", moon?.nakshatra?.gana?.ifBlank { "Manushya" } ?: "Manushya", "Deva, Manushya, or Rakshasa social/instinctive pacing."),
                            listOf("Nadi (Constitution)", moon?.nakshatra?.nadi?.ifBlank { "Madhya" } ?: "Madhya", "Adi, Madhya, or Antya — distinct Nadis preferred in pairing."),
                            listOf("Yoni (Intimacy Style)", moon?.nakshatra?.yoni?.ifBlank { "Standard" } ?: "Standard", "Measures instinctive emotional and affectionate attunement.")
                        ),
                        columnWeights = listOf(1.1f, 1.3f, 1.6f)
                    )
                ),
                traditionalInsights = listOf(
                    "18/36 Gunas is the traditional minimum threshold, while 24+ indicates smoother natural rapport.",
                    "Nadi, Bhakoot, and Graha Maitri carry 20 of the 36 total points and weigh heaviest in compatibility."
                ),
                practicalGuidance = listOf(
                    "Use the live Kundli Matchmaking screen with your partner's exact birth details for real two-chart scoring.",
                    "Treat Ashtakoot as a conversation starter around communication styles rather than a rigid veto."
                ),
                chapterConclusion = "Knowing your own ${moon?.nakshatra?.name ?: "Magha"} lunar parameters gives crystal-clear orientation before running any partner match."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Complete 8-Koota Breakdown (Reference Match Demonstration)",
                subtitle = "Demonstrating ${sampleMatch.totalScore}/36 Gunas (${sampleMatch.percentage}%) across Varna through Nadi",
                executiveSummary = "Walking through all 8 Kootas against the Reference Baseline (${sampleMatch.personB.moonSign} / ${sampleMatch.personB.nakshatra}) illustrates how each domain contributes to 36-point synastry.",
                contentParagraphs = listOf(
                    "Each of the eight Kootas examines a distinct layer of partnership life: Varna (1 pt — value harmony), Vashya (2 pts — mutual magnetism), Tara (3 pts — health and auspicious timing), Yoni (4 pts — instinctive chemistry), Graha Maitri (5 pts — Moon-lord friendship), Gana (6 pts — daily temperament), Bhakoot (7 pts — family and prosperity flow), and Nadi (8 pts — energetic polarity).",
                    "Reviewing the 8-row comparison matrix and bar chart below clarifies how high Graha Maitri and complementary Nadi balance mild differences elsewhere."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Reference 8-Koota Compatibility Breakdown (${sampleMatch.totalScore}/${sampleMatch.maxScore})",
                        headers = listOf("Koota", "Score", "Life Domain", "Evaluation & Details"),
                        rows = kootaRows,
                        columnWeights = listOf(0.85f, 0.7f, 1.0f, 1.85f)
                    )
                ),
                traditionalInsights = listOf(
                    "Graha Maitri (mental friendship between Moon sign lords) often bridges apparent gaps in lower-point Kootas.",
                    "Bhakoot measures 12-house sign geometry between both partners' Moons."
                ),
                practicalGuidance = listOf(
                    "Notice where your strongest and lowest Kootas fall when running a real partner match.",
                    "Address communication gaps proactively through honest shared agreements."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.ASHTAKOOT_COMPARISON,
                    title = "Ashtakoot 8-Koota Visual Score Comparison",
                    caption = "Reference demonstration (${sampleMatch.totalScore}/36 Gunas) vs max possible per Koota.",
                    chart = ctx.chart,
                    matchResult = sampleMatch
                ),
                chapterConclusion = "Understanding what each of the 8 Kootas actually measures turns a single total number into nuanced relational insight."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Nadi, Bhakoot & Mangal Dosha Thresholds",
                subtitle = "Essential classical safeguards and cancellation rules",
                executiveSummary = "Your personal Mangal status is ${ctx.mangal.verdict}. When auditing any prospective match, check Nadi polarity, Bhakoot exceptions, and mutual Mars parity together.",
                contentParagraphs = listOf(
                    "Three classic red flags dominate matrimonial questions: Nadi Dosha (identical Nadi), Bhakoot Dosha (2/12, 5/9, or 6/8 Moon distances), and Mangal Dosha (Mars placement asymmetry). Classical treatises, however, provide explicit exceptions (Parihara)—such as friendly Moon sign lords neutralizing Bhakoot or bilateral Mars canceling Mangal inequality.",
                    "Your chart registers ${ctx.mangal.verdict}. Combining 8-Koota scoring with Mars parity and Navamsa D9 cross-checks ensures thorough, fear-free evaluation."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Nadi Dosha cancellation occurs under specific same-Rashi/different-Nakshatra or different-Rashi/same-Nakshatra rules.",
                    "Two charts with strong Navamsa D9 Venus and 7th Lords frequently thrive beyond raw Koota totals."
                ),
                practicalGuidance = listOf(
                    "Check both Moon Rashi and Lagna 7th House before drawing conclusions from any single Dosha check.",
                    "Use open dialogue on finances, lifestyle, and family boundaries alongside chart matching."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NAVAMSA_D9,
                    title = "Navamsa (D9) Matrimonial Depth Overlay",
                    caption = "Inspecting D9 Venus, Moon, and ${ctx.d9Result.ascendantD9Sign} D9 Lagna for long-term harmony.",
                    chart = ctx.d9Chart
                ),
                chapterConclusion = "Evaluating Kootas, cancellations, and Navamsa together yields balanced, mature synastry guidance."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Upapada Lagna & Partner Harmonization",
                subtitle = "Upapada in ${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second}) and practical stewardship",
                executiveSummary = "Upapada Lagna stands in ${ctx.upapadaLagna.first} (House ${ctx.upapadaLagna.second}), highlighting shared ethics, gentle speech, and mutual respect as cornerstones of marital durability.",
                contentParagraphs = listOf(
                    "Beyond Ashtakoot numbers, Jaimini Upapada Lagna (${ctx.upapadaLagna.first}, House ${ctx.upapadaLagna.second}) reminds couples that marriage is a daily practice of patience, generosity, and clear boundaries with extended family.",
                    "Whenever comparing two charts in AstroRashi's dedicated Kundli Matchmaking tab, export the PDF Match Report to inspect side-by-side strengths and cautions."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Upapada Lagna reflects how partners treat each other once public wedding festivities conclude.",
                    "Mutual kindness and gratitude preserve Venusian warmth across busy life decades."
                ),
                practicalGuidance = listOf(
                    "Open the Matchmaking tab to calculate exact 36-point scores with a partner's real birth data.",
                    "Prioritize emotional maturity, honesty, and shared life values above any isolated score."
                ),
                chapterConclusion = "Paired with real two-chart comparison, Ashtakoot wisdom supports thoughtful, harmonious partnership choices."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Janma Nakshatra Synastry Attributes, 8-Koota Matrix & Reference Match Demonstration",
            badgeText = "Chitra Paksha Sidereal • 36-Guna Ashtakoot Engine",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Ashtakoot 36-Point & Mangal Parity Framework • Lahiri (${ctx.chart.ayanamsa}°)",
            introductionParagraphs = listOf(
                "This Ashtakoot Compatibility dossier profiles ${profile.name}'s Janma Nakshatra attributes across Varna, Vashya, Tara, Yoni, Graha Maitri, Gana, Bhakoot, and Nadi, accompanied by a labeled Reference Partner Baseline comparison.",
                "Use this dossier to understand every Koota weight and safeguard before comparing two specific charts in Kundli Matchmaking."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "With ${moon?.sign ?: "Leo"} Moon in ${moon?.nakshatra?.name ?: "Magha"} (Nadi ${moon?.nakshatra?.nadi ?: "Madhya"}, Gana ${moon?.nakshatra?.gana ?: "Manushya"}), you enter partnership evaluation with clear self-knowledge.",
                "Always combine exact two-chart Kundli matching with Navamsa D9 review and honest personal communication."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }

    fun buildNumerologyGrid(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val num = ctx.numerology

        val loShuRows = listOf(
            listOf("Top Mental Plane (4-9-2)", "4:${num.loShuCounts[4] ?: 0} | 9:${num.loShuCounts[9] ?: 0} | 2:${num.loShuCounts[2] ?: 0}", "Analytical thought, humanitarian vision, and intuitive diplomacy."),
            listOf("Middle Emotional Plane (3-5-7)", "3:${num.loShuCounts[3] ?: 0} | 5:${num.loShuCounts[5] ?: 0} | 7:${num.loShuCounts[7] ?: 0}", "Imagination, balanced center, and spiritual inquiry."),
            listOf("Bottom Practical Plane (8-1-6)", "8:${num.loShuCounts[8] ?: 0} | 1:${num.loShuCounts[1] ?: 0} | 6:${num.loShuCounts[6] ?: 0}", "Material structure, independent voice, and household harmony.")
        )

        val chapters = listOf(
            GeneratedReportChapter(
                chapterNumber = 1,
                title = "Mulank (Birth), Bhagyank (Destiny), Kua & Chaldean Vibration",
                subtitle = "Core numeric signatures calculated from ${profile.birthDate} and \"${profile.name}\"",
                executiveSummary = "Your core numbers compute to Mulank (Root) = ${num.mulank}, Bhagyank (Destiny) = ${num.bhagyank}, Kua Number = ${num.kuaNumber}, and Chaldean Name Vibration = ${num.chaldeanNameNumber}.",
                contentParagraphs = listOf(
                    "Vedic and Chaldean numerology distill birth date patterns and name letter acoustics into nine archetypal vibrations (1 Sun through 9 Mars). While Mulank (Psychic/Birth Number from day-of-month) describes innate instinct and working style, Bhagyank (Destiny Number from full YYYY-MM-DD sum) reveals overarching career direction and life lessons.",
                    "For ${profile.name} (born ${profile.birthDate}), Mulank = ${num.mulank} and Bhagyank = ${num.bhagyank}, complemented by Feng Shui / Vastu Kua Number ${num.kuaNumber} and Chaldean Name Vibration ${num.chaldeanNameNumber}. Synthesis insight: ${num.insight}",
                    "When Mulank, Bhagyank, and Chaldean Name Number sit in mutual friendliness, personal effort translates cleanly into steady visibility without unnecessary friction."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Core Numerological Profile",
                        headers = listOf("Number Metric", "Computed Value", "Archetype & Influence"),
                        rows = listOf(
                            listOf("Mulank (Birth Number)", "${num.mulank}", "Innate personality rhythm, daily habits, and instinctive expression."),
                            listOf("Bhagyank (Destiny Number)", "${num.bhagyank}", "Long-term career trajectory, opportunities, and life theme."),
                            listOf("Kua Spatial Number", "${num.kuaNumber}", "Traditional directional harmony for desk orientation and workspace."),
                            listOf("Chaldean Name Number", "${num.chaldeanNameNumber}", "Acoustic resonance of \"${profile.name}\" in public introductions."),
                            listOf("Harmonious Numbers", num.luckyNumbers.joinToString(", "), "Supportive date and numbering affinities.")
                        ),
                        columnWeights = listOf(1.1f, 0.9f, 2.0f)
                    )
                ),
                traditionalInsights = listOf(
                    "Chaldean numerology omits number 9 from raw letter assignments, reserving 9 as sacred completion.",
                    "Cross-checking Mulank with your natal Lagna Lord clarifies how numbers echo planetary archetypes."
                ),
                practicalGuidance = listOf(
                    "Select calm, memorable dates aligned with ${num.luckyNumbers.joinToString(" or ")} when scheduling discretionary launches.",
                    "Keep your workspace organized facing a direction resonant with Kua ${num.kuaNumber}."
                ),
                chapterConclusion = "Mulank ${num.mulank} and Bhagyank ${num.bhagyank} summarize your core numeric signature cleanly."
            ),
            GeneratedReportChapter(
                chapterNumber = 2,
                title = "Lo Shu 3×3 Square & Planes of Expression",
                subtitle = "Mapping digit frequencies across Mental, Emotional, Practical, Will & Action axes",
                executiveSummary = "Your Lo Shu 3×3 matrix activates ${num.activePlanes.joinToString("; ").ifBlank { "balanced individual digits" }}, while missing digits (${if (num.missingDigits.isEmpty()) "None" else num.missingDigits.joinToString(", ")}) indicate skills developed consciously with maturity.",
                contentParagraphs = listOf(
                    "The classical Lo Shu magic square arranges digits 1 through 9 in a 3×3 matrix (4-9-2 / 3-5-7 / 8-1-6) where every row, column, and diagonal sums to 15. Placing the digits present in your full birth date into this grid illuminates natural clusters (Active Planes) alongside absent digits (Missing Numbers).",
                    "In ${profile.name}'s grid, active alignments include: ${num.activePlanes.joinToString("; ")}. Missing digits: ${if (num.missingDigits.isEmpty()) "None — every digit 1–9 appears naturally!" else num.missingDigits.joinToString(", ")}. Missing digits never indicate failure; rather, they describe habits—such as routine patience, delegation, or quiet reflection—that we cultivate deliberately."
                ),
                tables = listOf(
                    ReportTable(
                        title = "Lo Shu 3×3 Horizontal Planes & Frequencies",
                        headers = listOf("Plane", "Row Frequencies", "Behavioral Expression"),
                        rows = loShuRows,
                        columnWeights = listOf(1.1f, 1.15f, 1.75f)
                    )
                ),
                traditionalInsights = listOf(
                    "Center 5 bridges thought, emotion, and action; even without 5 in birth digits, balanced routines anchor steadiness.",
                    "Repeated digits amplify focus in that trait while asking for moderation so strengths stay flexible."
                ),
                practicalGuidance = listOf(
                    "Notice which Lo Shu row holds your highest counts and lean on that cognitive strength daily.",
                    "Develop gentle habits addressing missing digits (${if (num.missingDigits.isEmpty()) "none" else num.missingDigits.joinToString(", ")}) through structured routines."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.LO_SHU_GRID,
                    title = "Calculated Lo Shu 3×3 Magic Square Matrix",
                    caption = "Exact birth-date digit counts mapped to classic 4-9-2 / 3-5-7 / 8-1-6 layout.",
                    chart = ctx.chart,
                    numerology = num
                ),
                chapterConclusion = "Your Lo Shu 3×3 map offers a clear visual snapshot of instinctive strengths and conscious growth opportunities."
            ),
            GeneratedReportChapter(
                chapterNumber = 3,
                title = "Planetary Correlation With Natal Kundli",
                subtitle = "Bridging numeric archetypes with ${ctx.chart.ascendant.sign} Lagna and planetary rulers",
                executiveSummary = "In Vedic tradition, every single digit 1–9 corresponds to a classical Graha (1 Sun, 2 Moon, 3 Jupiter, 4 Rahu, 5 Mercury, 6 Venus, 7 Ketu, 8 Saturn, 9 Mars), unifying numerology with your natal D1 chart.",
                contentParagraphs = listOf(
                    "Numerology becomes far richer when read alongside your sidereal horoscope rather than in isolation. Mulank ${num.mulank} and Bhagyank ${num.bhagyank} highlight corresponding planetary rulers in your natal D1 Kundli, letting us verify whether those planets occupy supportive houses and strong Shadbala.",
                    "Viewing the North Indian D1 chart beside your Lo Shu square reveals how numeric inclinations express concretely across your twelve houses."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Number–planet synthesis prevents contradicting advice between name numerology and natal Lagna lordship.",
                    "Lucky numbers reflect friendly planetary harmonies rather than fixed destiny."
                ),
                practicalGuidance = listOf(
                    "Always harmonize public branding or name variations gently rather than forcing awkward spellings.",
                    "Align creative launches with both numeric rhythm and active Dasha seasons."
                ),
                chapterDiagram = ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Natal D1 Kundli Planetary Reference",
                    caption = "Cross-referencing planetary rulers behind Mulank ${num.mulank} and Bhagyank ${num.bhagyank}.",
                    chart = ctx.chart
                ),
                chapterConclusion = "Uniting Lo Shu geometry with sidereal planetary rulers keeps numerology grounded and holistic."
            ),
            GeneratedReportChapter(
                chapterNumber = 4,
                title = "Environmental & Habit Remedies for Missing Numbers",
                subtitle = "Elemental desk balance, natural materials, and daily mindfulness",
                executiveSummary = "Simple elemental touches—warm wood, clean northeast lighting, calm metallic accents, and structured checklists—harmonize missing Lo Shu digits (${if (num.missingDigits.isEmpty()) "None" else num.missingDigits.joinToString(", ")}) without superstition.",
                contentParagraphs = listOf(
                    "Traditional Vastu and Lo Shu remedies use natural elements—Wood (3, 4), Fire (9), Earth (2, 5, 8), Metal (6, 7), and Water (1)—to balance spaces where you read, plan, and rest. Keeping clutter cleared from your work desk restores focus immediately.",
                    "Pair spatial clarity with practical character habits addressing your missing digits: written schedules for 4/8, steady communication for 3/5, and quiet reflection for 7."
                ),
                tables = emptyList(),
                traditionalInsights = listOf(
                    "Clean, well-lit workspaces strengthen mental concentration across all numeric planes.",
                    "Conscious behavioral habits outweigh symbolic desk charms every time."
                ),
                practicalGuidance = listOf(
                    "Declutter your workspace weekly and incorporate natural wood or indoor greenery.",
                    "Use numbers ${num.luckyNumbers.joinToString(", ")} calmly as personal preferences when picking dates or PIN aesthetics."
                ),
                chapterConclusion = "With Mulank ${num.mulank}, Bhagyank ${num.bhagyank}, and clear Lo Shu insight, your numeric blueprint supports balanced daily clarity."
            )
        )

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Mulank ${num.mulank}, Bhagyank ${num.bhagyank}, Chaldean Vibration & Lo Shu 3×3 Matrix",
            badgeText = "Vedic + Chaldean + Lo Shu Synthesis",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Vedic Numerology, Chaldean Name & Lo Shu 3×3 Calculation",
            introductionParagraphs = listOf(
                "This Numerology & Lo Shu Blueprint calculates ${profile.name}'s Mulank, Bhagyank, Kua Number, Chaldean Name Number, and 3×3 Lo Shu Planes directly from ${profile.birthDate} and full name letters.",
                "Combined with your sidereal natal Kundli, these numeric patterns illuminate natural strengths, missing-digit growth areas, and harmonious spatial habits."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx).take(3),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx).take(3),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx).take(3),
            overallConclusion = listOf(
                "Anchored by Mulank ${num.mulank} and Bhagyank ${num.bhagyank} (${num.activePlanes.firstOrNull() ?: "balanced planes"}), intentional workspace order and steady habits refine every Lo Shu axis.",
                "Revisit your lucky numbers and Kua orientation whenever organizing new study or work environments."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }
}
