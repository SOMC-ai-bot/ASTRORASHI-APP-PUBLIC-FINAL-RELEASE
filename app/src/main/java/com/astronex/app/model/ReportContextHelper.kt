package com.astronex.app.model

import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.VedicCalculators
import java.time.LocalDate
import java.util.Locale

object ReportContextHelper {

    fun buildContext(profile: BirthProfile): ReportChartContext {
        val todayIso = try {
            LocalDate.now().toString()
        } catch (_: Exception) {
            "2026-12-11"
        }
        val currentYear = try {
            LocalDate.now().year
        } catch (_: Exception) {
            2026
        }
        val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")
        val d9Chart = AstrologyCalculator.transformSubChart(chart, "navamsa")
        val d9Result = AstrologyCalculator.calculateNavamsaChart(chart)
        val d10 = VedicCalculators.computeDasamsaD10(chart)
        val moon = chart.planets.find { it.name == "Moon" }
        val dasha = AstrologyCalculator.calculateVimshottariDasha(profile.birthDate, moon?.fullDegree ?: 45.0)
        val yogas = AstrologyCalculator.detectChartYogas(chart)
        val mangal = AstrologyCalculator.calculateMangalDosha(chart)
        val kaalSarp = AstrologyCalculator.calculateKaalSarpDosha(chart)
        val sadeSati = AstrologyCalculator.calculateSadeSati(chart)
        val pitra = AstrologyCalculator.calculatePitraDosha(chart)
        val shadbala = AstrologyCalculator.calculateShadbala(chart)
        val ashtakavarga = AstrologyCalculator.calculateAshtakavarga(chart)
        val bhavaChalit = AstrologyCalculator.calculateBhavaChalit(chart)
        val karakas = AstrologyCalculator.calculateCharaKarakas(chart)
        val ishta = AstrologyCalculator.calculateIshtaDevata(chart)
        val kpSubLords = AstrologyCalculator.calculateKpNatalSubLords(chart)
        val transits = AstrologyCalculator.calculatePersonalTransits(chart)
        val gemstone = VedicCalculators.computeGemstone(chart)
        val rudraksha = VedicCalculators.computeRudraksha(chart)
        val numerology = VedicCalculators.computeNumerology(
            profile.name,
            profile.birthDate,
            profile.gender ?: "Other"
        )
        val varshphala = VedicCalculators.computeVarshphala(profile, chart, currentYear)
        val taraChandra = VedicCalculators.computeTaraAndChandraBala(
            chart,
            todayIso,
            profile.latitude,
            profile.longitude,
            profile.timezone
        )
        val (al, ul) = VedicCalculators.computeUpapadaAndArudha(chart)

        return ReportChartContext(
            profile = profile,
            generatedDate = todayIso,
            chart = chart,
            d9Chart = d9Chart,
            d9Result = d9Result,
            d10Placements = d10,
            dasha = dasha,
            yogas = yogas,
            mangal = mangal,
            kaalSarp = kaalSarp,
            sadeSati = sadeSati,
            pitra = pitra,
            shadbala = shadbala,
            ashtakavarga = ashtakavarga,
            bhavaChalit = bhavaChalit,
            karakas = karakas,
            ishta = ishta,
            kpSubLords = kpSubLords,
            transits = transits,
            gemstone = gemstone,
            rudraksha = rudraksha,
            numerology = numerology,
            varshphala = varshphala,
            taraChandra = taraChandra,
            arudhaLagna = al,
            upapadaLagna = ul
        )
    }

    fun formatDegMin(deg: Int, min: Int): String =
        "${deg}° ${min.toString().padStart(2, '0')}'"

    fun birthDetailsLine(ctx: ReportChartContext): String =
        "Born ${ctx.profile.birthDate} at ${ctx.profile.birthTime} • ${ctx.profile.birthPlace}"

    fun coordinatesLine(ctx: ReportChartContext): String =
        String.format(
            Locale.US,
            "Lat %.4f°, Lon %.4f° (%s) • Lahiri Ayanamsa %.2f°",
            ctx.profile.latitude,
            ctx.profile.longitude,
            ctx.profile.timezone,
            ctx.chart.ayanamsa
        )

    fun methodologyTable(ctx: ReportChartContext): ReportTable = ReportTable(
        title = "Astronomical & Vedic Calculation Parameters",
        headers = listOf("Calculation Parameter", "Computed Configuration", "Analytical Purpose"),
        rows = listOf(
            listOf("Zodiac & Ayanamsa", "Sidereal • Chitra Paksha Lahiri (${ctx.chart.ayanamsa}°)", "Anchors planetary longitudes to fixed sidereal constellations."),
            listOf("House Division", "Whole-Sign Rashi + Sripati Bhava Chalit", "Maps sign rulership alongside exact cusp midpoints from Lagna."),
            listOf("Birth Ascendant (Lagna)", "${ctx.chart.ascendant.sign} ${formatDegMin(ctx.chart.ascendant.degree, ctx.chart.ascendant.minute)} (Lord: ${ctx.chart.ascendant.ruler})", "Sets the 12-house framework and primary Lagna Lord."),
            listOf("Janma Rashi & Nakshatra", "${ctx.planet("Moon")?.sign ?: "Leo"} • ${ctx.dasha.birthNakshatra} (Pada ${ctx.planet("Moon")?.nakshatra?.pada ?: 1})", "Determines emotional baseline and starting Vimshottari Dasha balance."),
            listOf("Timing Clock", "120-Year Vimshottari (${ctx.dasha.currentMahadasha} / ${ctx.dasha.currentAntardasha})", "Chronological planetary seasons unfolding from birth longitude."),
            listOf("Strength & Synastry", "Shadbala (7 Grahas), Ashtakavarga (337 Bindus), Navamsa D9", "Quantifies planetary capacity, transit receptivity, and harmonic maturity.")
        ),
        columnWeights = listOf(1.1f, 1.4f, 1.8f)
    )

    fun planetaryPositionsTable(ctx: ReportChartContext): ReportTable {
        val coreNames = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu")
        val rows = mutableListOf(
            listOf(
                "Ascendant (Lagna)",
                "${ctx.chart.ascendant.sign} ${formatDegMin(ctx.chart.ascendant.degree, ctx.chart.ascendant.minute)} (H1)",
                "${AstrologyCalculator.getNakshatraFromLongitude((AstrologyCalculator.ZODIAC_SIGNS.indexOf(ctx.chart.ascendant.sign).coerceAtLeast(0)) * 30.0 + ctx.chart.ascendant.degree + ctx.chart.ascendant.minute / 60.0).let { "${it.name} P${it.pada}" }}",
                "Rising degree anchoring vitality, temperament, and 1st-house persona."
            )
        )
        coreNames.forEach { name ->
            val p = ctx.planet(name) ?: return@forEach
            val motionTag = buildString {
                if (p.isRetrograde) append(" [R]")
                if (p.isCombust) append(" [Combust]")
            }
            val nakStr = p.nakshatra?.let { "${it.name} (P${it.pada}, ${it.lord})" } ?: "—"
            val meaning = "${p.dignity} in ${p.sign} (H${p.house}); ruler ${p.ruler} channels ${p.element.lowercase()} expression."
            rows.add(
                listOf(
                    "${p.name}$motionTag",
                    "${p.sign} ${formatDegMin(p.degree, p.minute)} (H${p.house})",
                    "$nakStr • ${p.dignity}",
                    meaning
                )
            )
        }
        return ReportTable(
            title = "Sidereal Planetary Positions & Dignities (D1 Rashi)",
            headers = listOf("Planet", "Sign, Degree & House", "Nakshatra & Dignity", "Meaning"),
            rows = rows,
            columnWeights = listOf(0.95f, 1.2f, 1.25f, 1.6f)
        )
    }

    fun twelveHousesTable(ctx: ReportChartContext): ReportTable {
        val rows = ctx.chart.houses.map { h ->
            val occ = ctx.houseOccupants(h.house)
            val occLabel = if (occ.isEmpty()) "Unoccupied" else occ.joinToString(", ") { "${it.name} (${it.degree}°)" }
            val lordPos = ctx.planet(h.ruler)
            val lordDesc = "${h.ruler} in ${lordPos?.sign ?: h.sign} (H${lordPos?.house ?: h.house}, ${lordPos?.dignity ?: "Balanced"})"
            val shortTheme = h.theme.substringAfter("— ").ifBlank { h.theme }
            listOf(
                "H${h.house} (${h.sign})",
                lordDesc,
                "$occLabel • Governs $shortTheme."
            )
        }
        return ReportTable(
            title = "Complete 12-House Bhava & Lordship Mapping",
            headers = listOf("House & Sign", "House Lord & Placement", "Occupants & Life Meaning"),
            rows = rows,
            columnWeights = listOf(1.0f, 1.35f, 1.65f)
        )
    }

    fun shadbalaTable(ctx: ReportChartContext): ReportTable {
        val rows = ctx.shadbala.map { s ->
            val verdict = when {
                s.percentage >= 90 -> "High Reserve — readily delivers house promises"
                s.percentage >= 75 -> "Balanced Strength — steady results with focus"
                else -> "Moderate Reserve — matures through conscious discipline"
            }
            listOf(
                s.planet,
                "Sthana ${s.sthanaBala} | Dig ${s.digBala} | Kala ${s.kalaBala}",
                "${s.totalRupas} / ${s.requiredRupas} Rupas (${s.percentage}%)",
                verdict
            )
        }
        return ReportTable(
            title = "Shadbala Planetary Strength Assessment",
            headers = listOf("Planet", "Primary Components", "Total Strength", "Interpretation"),
            rows = rows,
            columnWeights = listOf(0.8f, 1.45f, 1.05f, 1.7f)
        )
    }

    fun navamsaTable(ctx: ReportChartContext): ReportTable {
        val rows = ctx.d9Result.placements.take(9).map { d ->
            val d9House = ctx.d9Chart.planets.find { it.name == d.planet }?.house ?: 1
            val d9Dignity = AstrologyCalculator.getPlanetaryDignity(d.planet, d.d9Sign)
            val status = if (d.isVargottama) "Vargottama (Same sign D1 & D9 — reinforced strength)" else "$d9Dignity in D9 House $d9House"
            listOf(
                d.planet,
                "${d.d1Sign} → ${d.d9Sign} (D9 H$d9House)",
                status
            )
        }
        return ReportTable(
            title = "D1 Rashi to D9 Navamsa Harmonic Comparison",
            headers = listOf("Planet", "D1 → D9 Sign & House", "Navamsa Dignity & Meaning"),
            rows = rows,
            columnWeights = listOf(0.85f, 1.35f, 1.8f)
        )
    }

    fun dashaTimelineTable(ctx: ReportChartContext): ReportTable {
        val rows = ctx.dasha.mahadashas.map { m ->
            val p = ctx.planet(m.lord)
            val tag = if (m.isCurrent) " [ACTIVE NOW]" else ""
            val focus = if (p != null) {
                "Activates ${m.lord} in ${p.sign} (House ${p.house}, ${p.dignity}) and houses ruled by ${m.lord}."
            } else {
                "Activates natal themes of ${m.lord}."
            }
            listOf(
                "${m.lord}$tag",
                "${m.startDate} to ${m.endDate}",
                "${m.durationYears} yrs",
                focus
            )
        }
        return ReportTable(
            title = "120-Year Vimshottari Mahadasha Schedule",
            headers = listOf("Dasha Lord", "Start & End Dates", "Span", "Period Interpretation"),
            rows = rows,
            columnWeights = listOf(1.0f, 1.25f, 0.65f, 1.8f)
        )
    }

    fun activeAntardashaTable(ctx: ReportChartContext): ReportTable {
        val activeMaha = ctx.dasha.mahadashas.find { it.isCurrent } ?: ctx.dasha.mahadashas.first()
        val rows = activeMaha.antardashas.map { a ->
            val p = ctx.planet(a.lord)
            val tag = if (a.isCurrent) " [CURRENT]" else ""
            val interp = "Sub-lord ${a.lord} in ${p?.sign ?: "chart"} (H${p?.house ?: 1}, ${p?.dignity ?: "Balanced"}) flavors daily decisions under ${activeMaha.lord}."
            listOf(
                "${activeMaha.lord} / ${a.lord}$tag",
                "${a.startDate} to ${a.endDate}",
                interp
            )
        }
        return ReportTable(
            title = "Antardasha Sub-Periods Inside Active ${activeMaha.lord} Mahadasha",
            headers = listOf("Dasha / Antardasha", "Start & End Dates", "Period Interpretation"),
            rows = rows,
            columnWeights = listOf(1.1f, 1.2f, 1.7f)
        )
    }

    fun charaKarakaTable(ctx: ReportChartContext): ReportTable {
        val rows = ctx.karakas.map { k ->
            listOf(
                "${k.code} — ${k.sanskritName}",
                "${k.planet} in ${k.sign} (H${k.house}, ${k.formattedDegree})",
                "${k.title}: ${k.signification}"
            )
        }
        return ReportTable(
            title = "Jaimini Chara Karakas (8 Variable Significators)",
            headers = listOf("Karaka Role", "Planet, Sign & Effective Degree", "Soul & Life Signification"),
            rows = rows,
            columnWeights = listOf(1.15f, 1.35f, 1.5f)
        )
    }

    fun transitAndDoshaTable(ctx: ReportChartContext): ReportTable {
        val rows = mutableListOf<List<String>>()
        rows.add(listOf("Mangal Dosha Audit", ctx.mangal.verdict, if (ctx.mangal.cancellations.isNotEmpty()) ctx.mangal.cancellations.first() else "Channel Martian drive constructively in speech and partnership patience."))
        rows.add(listOf("Kaal Sarp Yoga", "${ctx.kaalSarp.typeName} (${ctx.kaalSarp.severity})", ctx.kaalSarp.description))
        rows.add(listOf("Shani Sade Sati", if (ctx.sadeSati.isActive) "Active — ${ctx.sadeSati.currentPhase}" else "Outside Sade Sati (Saturn in ${ctx.sadeSati.currentSaturnSign})", ctx.sadeSati.summary))
        rows.add(listOf("Pitra Dosha Audit", if (ctx.pitra.isPresent) "Present (${ctx.pitra.severity})" else "Clear", ctx.pitra.description))
        ctx.transits.take(4).forEach { tr ->
            rows.add(listOf("Gochar: ${tr.transitPlanet}", "${tr.transitSign} (${tr.aspectType})", tr.advice))
        }
        return ReportTable(
            title = "Dosha Verification & Current Transit (Gochar) Summary",
            headers = listOf("Astrological Factor", "Calculated Result", "Interpretation & Stewardship"),
            rows = rows,
            columnWeights = listOf(1.05f, 1.3f, 1.65f)
        )
    }

    fun keyStrengths(ctx: ReportChartContext): List<String> {
        val sun = ctx.planet("Sun")
        val moon = ctx.planet("Moon")
        val lagnaLord = ctx.planet(ctx.chart.ascendant.ruler)
        val topShadbala = ctx.shadbala.maxByOrNull { it.percentage }
        val vargottama = ctx.d9Result.placements.filter { it.isVargottama }.map { it.planet }
        return buildList {
            add("Ascendant Anchor: ${ctx.chart.ascendant.sign} Lagna (${formatDegMin(ctx.chart.ascendant.degree, ctx.chart.ascendant.minute)}) guided by ${ctx.chart.ascendant.ruler} in ${lagnaLord?.sign ?: ctx.chart.ascendant.sign} (House ${lagnaLord?.house ?: 1}, ${lagnaLord?.dignity ?: "Balanced"}).")
            add("Emotional Intelligence: Moon in ${moon?.sign ?: "Leo"} within ${ctx.dasha.birthNakshatra} Nakshatra (Pada ${moon?.nakshatra?.pada ?: 1}, deity ${moon?.nakshatra?.deity ?: "Pitris"}) nurtures intuitive perception.")
            add("Solar Purpose: Sun in ${sun?.sign ?: "Virgo"} (House ${sun?.house ?: 1}, ${sun?.dignity ?: "Balanced"}) anchors ethical leadership and steady creative vitality.")
            if (ctx.yogas.isNotEmpty()) {
                add("Active Classical Yogas (${ctx.yogas.size}): ${ctx.yogas.take(3).joinToString(", ") { "${it.name} (${it.strength})" }}.")
            }
            if (topShadbala != null) {
                add("Peak Planetary Reserve: ${topShadbala.planet} leads Shadbala at ${topShadbala.totalRupas} Rupas (${topShadbala.percentage}%), alongside peak SAV bindus in ${ctx.ashtakavarga.strongestSign}.")
            }
            if (vargottama.isNotEmpty()) {
                add("Vargottama Consistency: ${vargottama.joinToString(", ")} hold identical signs in D1 and D9, stabilizing long-term outcomes.")
            } else {
                add("Soul Compass: Atmakaraka ${ctx.ishta.atmakaraka} in ${ctx.ishta.karakamsaSign} Karakamsa aligns personal ambition with ${ctx.ishta.primaryDeity} guidance.")
            }
        }
    }

    fun keyGrowthAreas(ctx: ReportChartContext): List<String> {
        val lowShadbala = ctx.shadbala.minByOrNull { it.percentage }
        val retroPlanets = ctx.chart.planets.filter { it.isRetrograde && it.name !in listOf("Rahu", "Ketu", "Uranus", "Neptune", "Pluto") }.map { it.name }
        val weakSign = ctx.ashtakavarga.weakestSign
        return buildList {
            add("Pacing & Rest: Protect consistent sleep and quiet reflection when balancing high mental velocity across House ${ctx.planet("Mercury")?.house ?: 1} and Moon responsibilities.")
            if (lowShadbala != null) {
                add("Strengthening ${lowShadbala.planet}: With ${lowShadbala.planet} at ${lowShadbala.totalRupas} Rupas (${lowShadbala.percentage}%), steady patient habits unlock its best House ${ctx.planet(lowShadbala.planet)?.house ?: 1} results.")
            }
            if (retroPlanets.isNotEmpty()) {
                add("Retrograde Internalization (${retroPlanets.joinToString(", ")}): Revisit agreements and long-term plans carefully before locking final commitments.")
            }
            add("Transiting Through $weakSign: During periods when slow transits cross $weakSign, keep budgets conservative and commitments well documented.")
            add("Nodal Equanimity: Balance ${ctx.planet("Rahu")?.sign ?: "Virgo"} (House ${ctx.planet("Rahu")?.house ?: 2}) ambition with ${ctx.planet("Ketu")?.sign ?: "Pisces"} (House ${ctx.planet("Ketu")?.house ?: 8}) discernment.")
        }
    }

    fun masterRemedies(ctx: ReportChartContext): List<ReportRemedialItem> {
        val activeMaha = ctx.dasha.currentMahadasha
        val ninthLord = ctx.lordOfHouse(9)
        return listOf(
            ReportRemedialItem(
                category = "Ratna Shastra (Gemstone)",
                title = "${ctx.gemstone.lifeStone} (Lagna Lord ${ctx.gemstone.lifeStonePlanet}) or ${ctx.gemstone.bhagyaStone} (9th Lord $ninthLord)",
                guidance = "Traditionally worn in ${ctx.gemstone.metal} on the ${ctx.gemstone.finger} (${ctx.gemstone.caratMin}) after knowledgeable verification. Avoid ${ctx.gemstone.avoidStones} without individual review; gemstones are symbolic aids and carry no guaranteed material outcomes.",
                timing = ctx.gemstone.dayAndMantra
            ),
            ReportRemedialItem(
                category = "Sacred Rudraksha",
                title = "${ctx.rudraksha.primaryMukhi} (Companion: ${ctx.rudraksha.secondaryMukhi})",
                guidance = "Associated with ${ctx.rudraksha.rulingDeity} and mindful contemplation for ${ctx.rudraksha.weakPlanetAddressed}. ${ctx.rudraksha.wearingMethod} Intended strictly for spiritual focus and calm reflection.",
                timing = "Mantra: ${ctx.rudraksha.beejMantra} (108 repetitions)"
            ),
            ReportRemedialItem(
                category = "Mantra & Breathwork",
                title = "Ishta Devata Sadhana (${ctx.ishta.primaryDeity})",
                guidance = "Chant \"${ctx.ishta.mantra}\" alongside 5 minutes of slow nasal pranayama to cultivate mental clarity and steadiness during the $activeMaha Mahadasha.",
                timing = "Daily at sunrise or Brahma Muhurat"
            ),
            ReportRemedialItem(
                category = "Seva & Ethical Conduct",
                title = "Charitable Service & Planetary Stewardship",
                guidance = "Offer wholesome food, study materials, or warm clothing to students and elders without seeking recognition. Consistent ethical speech and integrity anchor all twelve houses.",
                timing = "Thursdays (Jupiter) & Saturdays (Saturn)"
            )
        )
    }

    val DISCLAIMER = "Astrological Interpretation Notice: All planetary longitudes, houses, Dashas, and divisional charts in this dossier are calculated deterministically using Chitra Paksha (Lahiri) sidereal ephemeris formulas and classical Jyotish frameworks (Parashari, Jaimini, KP, and Tajika). Interpretations describe traditional symbolic patterns for self-reflection and planning and do not substitute for medical, legal, financial, or psychological professional advice."
}
