package com.astronex.app.model

internal object LifeInsightsReportBuilder {

    fun build(profile: BirthProfile, item: ReportCatalogueItem): GeneratedLifeReport {
        val ctx = ReportContextHelper.buildContext(profile)
        val asc = ctx.chart.ascendant
        val sun = ctx.planet("Sun")
        val moon = ctx.planet("Moon")
        val chapters = LifeInsightsChaptersPart1.buildChapters1To5(ctx) +
            LifeInsightsChaptersPart2.buildChapters6To10(ctx)

        return GeneratedLifeReport(
            reportId = item.id,
            title = item.title,
            subtitle = "Comprehensive Ten-Chapter Vedic Natal Synthesis, Divisional Analysis & 120-Year Dasha Roadmap",
            badgeText = "Chitra Paksha (Lahiri) Sidereal • ${ctx.chart.ayanamsa}° Ayanamsa",
            profileName = profile.name,
            birthDetailsSummary = ReportContextHelper.birthDetailsLine(ctx),
            coordinatesSummary = ReportContextHelper.coordinatesLine(ctx),
            generatedDate = ctx.generatedDate,
            systemNote = "Deterministic Sidereal Calculations • Chitra Paksha Lahiri (${ctx.chart.ayanamsa}°) • Parashari, Jaimini, KP & Tajika Synthesis",
            introductionParagraphs = listOf(
                "This comprehensive Life Insights dossier presents an integrated Vedic astronomical and astrological portrait for ${profile.name}, anchored on birth coordinates in ${profile.birthPlace} (${profile.birthDate} at ${profile.birthTime}). Every planet degree, house boundary, divisional sign, Shadbala strength figure, Ashtakavarga score, and Vimshottari period in these pages is calculated deterministically from Chitra Paksha (Lahiri) sidereal ephemeris geometry rather than generic sun-sign templates.",
                "Across ten structured chapters, this dossier bridges classical theory with everyday decision-making. Chapters 1 through 5 establish your core constitution: the ${asc.sign} Ascendant and Lagna Lord ${asc.ruler}, the emotional cadence of ${moon?.sign ?: "Leo"} Moon in ${ctx.dasha.birthNakshatra}, Solar integrity and sixfold Shadbala power, complete 12-house Bhava architecture, and Navamsa (D9) harmonic maturity.",
                "Chapters 6 through 10 expand outward into livelihood and wealth channels (D10 Dasamsa and Houses 2, 10, 11), Classical Yogas alongside 337-bindu Sarvashtakavarga and KP Sub-Lords, the full 120-year Vimshottari Dasha calendar highlighting your active ${ctx.dasha.currentMahadasha}–${ctx.dasha.currentAntardasha} chapter, live Gochar transits and transparent Dosha verification, and finally Jaimini Chara Karakas with personalized traditional remedies.",
                "Rather than viewing a birth chart as rigid fate, classical Jyotish treats it as a weather and terrain map: planetary placements highlight natural talents, timing cycles reveal seasons for action versus consolidation, and conscious stewardship elevates every outcome."
            ),
            methodologyTable = ReportContextHelper.methodologyTable(ctx),
            keyStrengths = ReportContextHelper.keyStrengths(ctx),
            keyGrowthAreas = ReportContextHelper.keyGrowthAreas(ctx),
            primaryDiagrams = listOf(
                ReportDiagramSpec(
                    type = ReportDiagramType.NORTH_INDIAN_D1,
                    title = "Primary D1 Rashi Lagna Kundli",
                    caption = "North Indian diamond chart anchored by ${asc.sign} Lagna (${ReportContextHelper.formatDegMin(asc.degree, asc.minute)}).",
                    chart = ctx.chart
                ),
                ReportDiagramSpec(
                    type = ReportDiagramType.NAVAMSA_D9,
                    title = "Primary D9 Navamsa Chart",
                    caption = "Harmonic soul & partnership chart rising in ${ctx.d9Result.ascendantD9Sign}.",
                    chart = ctx.d9Chart
                )
            ),
            chapters = chapters,
            masterRemedies = ReportContextHelper.masterRemedies(ctx),
            overallConclusion = listOf(
                "Taken together, ${profile.name}'s sidereal blueprint blends a ${asc.sign} Ascendant (${asc.element}), a ${moon?.sign ?: "Leo"} Moon in ${ctx.dasha.birthNakshatra}, and a ${sun?.sign ?: "Virgo"} Sun in House ${sun?.house ?: 1}. With ${ctx.yogas.size} detected classical Yoga(s), peak Sarvashtakavarga density in ${ctx.ashtakavarga.strongestSign}, and ${ctx.ishta.atmakaraka} guiding your soul compass in ${ctx.ishta.karakamsaSign} Karakamsa, your chart demonstrates clear capacity for steady personal evolution.",
                "In your active ${ctx.dasha.currentMahadasha} Mahadasha and ${ctx.dasha.currentAntardasha} Antardasha, prioritize steady routines, documented financial planning, attentive communication in close partnerships, and periodic review of transits across ${ctx.ashtakavarga.strongestSign} and ${ctx.ashtakavarga.weakestSign}.",
                "Use this report as a lasting reference manual—revisiting upcoming Antardasha transitions and annual solar cycles to align effort, patience, and purposeful service across the years ahead."
            ),
            disclaimer = ReportContextHelper.DISCLAIMER
        )
    }
}
