package com.astronex.app.data

import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart
import com.astronex.app.model.PlanetPosition
import kotlin.math.abs

data class GemstonePrescription(
    val lifeStone: String,
    val lifeStonePlanet: String,
    val bhagyaStone: String,
    val bhagyaStonePlanet: String,
    val vidyaStone: String,
    val metal: String,
    val finger: String,
    val caratMin: String,
    val dayAndMantra: String,
    val avoidStones: String
)

data class RudrakshaPrescription(
    val primaryMukhi: String,
    val secondaryMukhi: String,
    val rulingDeity: String,
    val weakPlanetAddressed: String,
    val beejMantra: String,
    val wearingMethod: String
)

data class NumerologyResult(
    val mulank: Int,
    val bhagyank: Int,
    val kuaNumber: Int,
    val chaldeanNameNumber: Int,
    val loShuCounts: Map<Int, Int>,
    val missingDigits: List<Int>,
    val activePlanes: List<String>,
    val luckyNumbers: List<Int>,
    val insight: String
)

data class BabyNameSuggestion(
    val nakshatra: String,
    val pada: Int,
    val rashi: String,
    val syllables: List<String>,
    val boyNames: List<String>,
    val girlNames: List<String>
)

data class VarshphalaResult(
    val targetYear: Int,
    val completedAge: Int,
    val munthaSign: String,
    val munthaHouse: Int,
    val munthaLord: String,
    val yearLord: String,
    val verdict: String
)

data class TaraChandraResult(
    val natalNakshatra: String,
    val todayNakshatra: String,
    val taraNumber: Int,
    val taraName: String,
    val isTaraAuspicious: Boolean,
    val natalMoonSign: String,
    val todayMoonSign: String,
    val transitHouseFromMoon: Int,
    val isChandraBalaFavourable: Boolean,
    val overallGuidance: String
)

data class ToolOutputSection(
    val headline: String,
    val statusColorKey: String = "gold", // "green" | "red" | "gold" | "cyan"
    val metrics: List<Pair<String, String>>,
    val findings: List<String>,
    val remedies: List<String> = emptyList()
)

object VedicCalculators {

    private val SIGN_LORDS = mapOf(
        "Aries" to "Mars", "Taurus" to "Venus", "Gemini" to "Mercury",
        "Cancer" to "Moon", "Leo" to "Sun", "Virgo" to "Mercury",
        "Libra" to "Venus", "Scorpio" to "Mars", "Sagittarius" to "Jupiter",
        "Capricorn" to "Saturn", "Aquarius" to "Saturn", "Pisces" to "Jupiter"
    )

    private data class GemSpec(
        val stone: String,
        val metal: String,
        val finger: String,
        val day: String,
        val mantra: String,
        val enemyGroup: String
    )

    private val PLANET_GEMSTONES = mapOf(
        "Sun" to GemSpec("Ruby (Manik)", "Gold / Copper", "Ring Finger", "Sunday Sunrise", "Om Hram Hreem Hraum Sah Suryaya Namah", "Blue Sapphire, Hessonite"),
        "Moon" to GemSpec("Natural Pearl (Moti)", "Silver", "Little Finger", "Monday Morning", "Om Shram Shreem Shraum Sah Chandraya Namah", "Cat's Eye, Blue Sapphire"),
        "Mars" to GemSpec("Red Coral (Moonga)", "Gold / Copper", "Ring Finger", "Tuesday Sunrise", "Om Kram Kreem Kraum Sah Bhaumaya Namah", "Emerald, Diamond"),
        "Mercury" to GemSpec("Emerald (Panna)", "Gold / Silver", "Little Finger", "Wednesday Sunrise", "Om Bram Breem Braum Sah Budhaya Namah", "Red Coral, Pearl"),
        "Jupiter" to GemSpec("Yellow Sapphire (Pukhraj)", "Gold", "Index Finger", "Thursday Sunrise", "Om Gram Greem Graum Sah Gurave Namah", "Diamond, Emerald"),
        "Venus" to GemSpec("Diamond / White Sapphire (Heera)", "Platinum / Silver", "Ring / Middle Finger", "Friday Sunrise", "Om Dram Dreem Draum Sah Shukraya Namah", "Ruby, Pearl"),
        "Saturn" to GemSpec("Blue Sapphire (Neelam — trial 72h)", "Silver / Panchdhatu", "Middle Finger", "Saturday Dusk", "Om Pram Preem Praum Sah Shanaischaraya Namah", "Ruby, Red Coral")
    )

    fun computeGemstone(chart: NatalChart): GemstonePrescription {
        val ascSign = chart.ascendant.sign
        val signs = AstrologyCalculator.ZODIAC_SIGNS
        val ascIdx = signs.indexOf(ascSign).coerceAtLeast(0)
        val fifthSign = signs[(ascIdx + 4) % 12]
        val ninthSign = signs[(ascIdx + 8) % 12]

        val lagnaLord = SIGN_LORDS[ascSign] ?: "Sun"
        val fifthLord = SIGN_LORDS[fifthSign] ?: "Jupiter"
        val ninthLord = SIGN_LORDS[ninthSign] ?: "Jupiter"

        val lifeSpec = PLANET_GEMSTONES[lagnaLord] ?: PLANET_GEMSTONES.getValue("Sun")
        val fifthSpec = PLANET_GEMSTONES[fifthLord] ?: lifeSpec
        val ninthSpec = PLANET_GEMSTONES[ninthLord] ?: lifeSpec

        return GemstonePrescription(
            lifeStone = lifeSpec.stone,
            lifeStonePlanet = lagnaLord,
            bhagyaStone = ninthSpec.stone,
            bhagyaStonePlanet = ninthLord,
            vidyaStone = "${fifthSpec.stone} ($fifthLord — 5th Lord)",
            metal = lifeSpec.metal,
            finger = lifeSpec.finger,
            caratMin = "5.25 – 7.25 Ratti (Natural Unheated)",
            dayAndMantra = "${lifeSpec.day} • ${lifeSpec.mantra}",
            avoidStones = lifeSpec.enemyGroup
        )
    }

    fun computeRudraksha(chart: NatalChart): RudrakshaPrescription {
        val lagnaLord = chart.ascendant.ruler
        val moon = chart.planets.find { it.name == "Moon" }
        val isDepleted = chart.planets.firstOrNull { it.dignity.contains("Debilitated", true) }?.name

        val (mukhi, deity, mantra) = when (lagnaLord) {
            "Sun" -> Triple("1 Mukhi or 12 Mukhi", "Lord Surya / Shiva", "Om Hreem Namah")
            "Moon" -> Triple("2 Mukhi", "Ardhanarishvara", "Om Namah")
            "Mars" -> Triple("3 Mukhi", "Lord Agni", "Om Kleem Namah")
            "Mercury" -> Triple("4 Mukhi", "Lord Brahma", "Om Hreem Namah")
            "Jupiter" -> Triple("5 Mukhi (Panchmukhi)", "Kalagni Rudra", "Om Hreem Namah")
            "Venus" -> Triple("6 Mukhi", "Lord Kartikeya", "Om Hreem Hum Namah")
            else -> Triple("7 Mukhi or 14 Mukhi", "Mahalakshmi / Hanuman", "Om Hum Namah")
        }

        val secondary = when (moon?.nakshatra?.lord ?: "Saturn") {
            "Saturn" -> "7 Mukhi (Saturn pacification & wealth steadiness)"
            "Rahu" -> "8 Mukhi (Lord Ganesha — dissolves Rahu illusions)"
            "Ketu" -> "9 Mukhi (Goddess Durga — Ketu spiritual clarity)"
            else -> "5 Mukhi (Daily heart & prana equilibrium)"
        }

        return RudrakshaPrescription(
            primaryMukhi = mukhi,
            secondaryMukhi = secondary,
            rulingDeity = deity,
            weakPlanetAddressed = isDepleted ?: "$lagnaLord (Lagnesha reinforcement)",
            beejMantra = mantra,
            wearingMethod = "Cleanse with Ganga jal & raw milk on Monday morning; wear in red/yellow silk thread or silver cap."
        )
    }

    private val CHALDEAN_MAP = mapOf(
        'A' to 1, 'I' to 1, 'J' to 1, 'Q' to 1, 'Y' to 1,
        'B' to 2, 'K' to 2, 'R' to 2,
        'C' to 3, 'G' to 3, 'L' to 3, 'S' to 3,
        'D' to 4, 'M' to 4, 'T' to 4,
        'E' to 5, 'H' to 5, 'N' to 5, 'X' to 5,
        'U' to 6, 'V' to 6, 'W' to 6,
        'O' to 7, 'Z' to 7,
        'F' to 8, 'P' to 8
    )

    private fun reduceToSingleDigit(value: Int): Int {
        var n = abs(value)
        while (n > 9) {
            var sum = 0
            while (n > 0) {
                sum += n % 10
                n /= 10
            }
            n = sum
        }
        return if (n == 0) 9 else n
    }

    fun computeNumerology(name: String, birthDate: String, gender: String = "Male"): NumerologyResult {
        val parts = birthDate.trim().split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 1996
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 9
        val day = parts.getOrNull(2)?.toIntOrNull() ?: 12

        val mulank = reduceToSingleDigit(day)
        val allDigits = birthDate.filter { it.isDigit() }.map { it.digitToInt() }
        val bhagyank = reduceToSingleDigit(allDigits.sum().coerceAtLeast(day + month + year))

        val yearSum = reduceToSingleDigit(year)
        val kuaRaw = if (gender.equals("Female", ignoreCase = true)) {
            reduceToSingleDigit(yearSum + 4)
        } else {
            reduceToSingleDigit((11 - yearSum).let { if (it <= 0) it + 9 else it })
        }

        val nameSum = name.uppercase().filter { it in CHALDEAN_MAP }.sumOf { CHALDEAN_MAP[it] ?: 0 }
        val chaldean = reduceToSingleDigit(nameSum.coerceAtLeast(1))

        val counts = (1..9).associateWith { d -> allDigits.count { it == d } }.toMutableMap()
        counts[mulank] = (counts[mulank] ?: 0) + 1
        counts[bhagyank] = (counts[bhagyank] ?: 0) + 1

        val missing = (1..9).filter { (counts[it] ?: 0) == 0 }
        val planes = buildList {
            if ((counts[4] ?: 0) > 0 && (counts[9] ?: 0) > 0 && (counts[2] ?: 0) > 0) add("Mental Plane (4-9-2): Strong memory & intellect")
            if ((counts[3] ?: 0) > 0 && (counts[5] ?: 0) > 0 && (counts[7] ?: 0) > 0) add("Emotional Plane (3-5-7): Golden intuition & empathy")
            if ((counts[8] ?: 0) > 0 && (counts[1] ?: 0) > 0 && (counts[6] ?: 0) > 0) add("Practical Plane (8-1-6): Financial & worldly execution")
            if ((counts[4] ?: 0) > 0 && (counts[3] ?: 0) > 0 && (counts[8] ?: 0) > 0) add("Thought Plane (4-3-8): Visionary planning")
            if ((counts[9] ?: 0) > 0 && (counts[5] ?: 0) > 0 && (counts[1] ?: 0) > 0) add("Willpower Plane (9-5-1): Unstoppable determination")
            if ((counts[2] ?: 0) > 0 && (counts[7] ?: 0) > 0 && (counts[6] ?: 0) > 0) add("Action Plane (2-7-6): Swift execution of goals")
        }.ifEmpty {
            listOf("Hybrid Lo Shu Balance: Cultivate missing number ${missing.firstOrNull() ?: 5} remedies")
        }

        val lucky = listOf(mulank, bhagyank, reduceToSingleDigit(mulank + bhagyank)).distinct()
        val planetMap = mapOf(
            1 to "Sun", 2 to "Moon", 3 to "Jupiter", 4 to "Rahu",
            5 to "Mercury", 6 to "Venus", 7 to "Ketu", 8 to "Saturn", 9 to "Mars"
        )
        val insight = "Psychic No. $mulank (${planetMap[mulank]}) paired with Destiny No. $bhagyank (${planetMap[bhagyank]}) emphasizes leadership, balanced speech, and purposeful growth."

        return NumerologyResult(
            mulank = mulank,
            bhagyank = bhagyank,
            kuaNumber = kuaRaw,
            chaldeanNameNumber = chaldean,
            loShuCounts = counts,
            missingDigits = missing,
            activePlanes = planes,
            luckyNumbers = lucky,
            insight = insight
        )
    }

    private val SYLLABLE_NAMES = mapOf(
        "chu" to ("Chudamani" to "Chunni"), "che" to ("Chetan" to "Chetana"), "cho" to ("Cholan" to "Choti"), "la" to ("Lakshman" to "Lavanya"),
        "li" to ("Likhit" to "Lipika"), "lu" to ("Luv" to "Lubdha"), "le" to ("Lekhan" to "Lekha"), "lo" to ("Lokesh" to "Lopa"),
        "a" to ("Aarav" to "Aadhya"), "e" to ("Eshan" to "Eshani"), "u" to ("Uday" to "Urvashi"), "va" to ("Vivaan" to "Vanya"),
        "vi" to ("Vihaan" to "Vidya"), "vu" to ("Vrishabh" to "Vrinda"), "ve" to ("Vedant" to "Veda"), "vo" to ("Vyas" to "Vinita"),
        "o" to ("Omkar" to "Ojaswi"), "ka" to ("Kabir" to "Kavya"), "ki" to ("Kirtan" to "Kriti"), "ku" to ("Kushal" to "Kumud"),
        "ha" to ("Harsh" to "Hansika"), "hi" to ("Hitesh" to "Himani"), "hu" to ("Hridhaan" to "Hema"), "he" to ("Hemant" to "Hetal"),
        "ho" to ("Hosh" to "Haimavati"), "da" to ("Darshan" to "Damini"), "ma" to ("Madhav" to "Meera"), "mi" to ("Mihir" to "Mithila"),
        "mu" to ("Mukund" to "Mukta"), "me" to ("Megh" to "Meenakshi"), "mo" to ("Mohit" to "Mohini"), "ta" to ("Tanmay" to "Tara"),
        "ti" to ("Tejas" to "Tripti"), "tu" to ("Tushar" to "Tulsi"), "te" to ("Tejesh" to "Tejaswini"), "to" to ("Toshan" to "Toshani"),
        "pa" to ("Pranav" to "Pranjal"), "pi" to ("Piyush" to "Priya"), "pu" to ("Puneet" to "Purva"), "sha" to ("Shashank" to "Shambhavi"),
        "na" to ("Naksh" to "Nandini"), "ra" to ("Raghav" to "Radhika"), "ri" to ("Rishabh" to "Ritu"), "ru" to ("Rudra" to "Ruchika"),
        "re" to ("Reyansh" to "Revati"), "ro" to ("Rohan" to "Rohini"), "bha" to ("Bhaskar" to "Bhavya"), "ja" to ("Jayesh" to "Jhanvi"),
        "ga" to ("Gautam" to "Gayatri"), "sa" to ("Samarth" to "Saanvi"), "si" to ("Siddharth" to "Siya"), "su" to ("Surya" to "Suhani"),
        "ya" to ("Yash" to "Yamini"), "de" to ("Devansh" to "Devika"), "kha" to ("Khagesh" to "Khyati")
    )

    fun computeBabyNames(chart: NatalChart): BabyNameSuggestion {
        val moon = chart.planets.find { it.name == "Moon" }
        val nak = moon?.nakshatra
        val primarySyl = nak?.syllableRoman?.takeIf { it.isNotBlank() } ?: "Va"
        val padaVariants = listOf(primarySyl, primarySyl.take(1) + "a", primarySyl.take(1) + "i", primarySyl.take(1) + "u").distinct()
        val boys = padaVariants.map { s ->
            val clean = s.lowercase().replace(Regex("[^a-z]"), "")
            SYLLABLE_NAMES[clean]?.first ?: "${s.replaceFirstChar { it.uppercase() }}ansh"
        }
        val girls = padaVariants.map { s ->
            val clean = s.lowercase().replace(Regex("[^a-z]"), "")
            SYLLABLE_NAMES[clean]?.second ?: "${s.replaceFirstChar { it.uppercase() }}ani"
        }
        return BabyNameSuggestion(
            nakshatra = nak?.name ?: "Rohini",
            pada = nak?.pada ?: 1,
            rashi = moon?.sign ?: "Taurus",
            syllables = padaVariants,
            boyNames = boys.distinct(),
            girlNames = girls.distinct()
        )
    }

    fun computeVarshphala(profile: BirthProfile, chart: NatalChart, targetYear: Int = 2026): VarshphalaResult {
        val birthYear = profile.birthDate.take(4).toIntOrNull() ?: 1996
        val completedAge = (targetYear - birthYear).coerceAtLeast(0)
        val signs = AstrologyCalculator.ZODIAC_SIGNS
        val ascIdx = signs.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val munthaIdx = (ascIdx + completedAge) % 12
        val munthaSign = signs[munthaIdx]
        val munthaHouse = (completedAge % 12) + 1
        val munthaLord = SIGN_LORDS[munthaSign] ?: "Jupiter"
        val solarReturnWeekdayLords = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")
        val yearLord = solarReturnWeekdayLords[(targetYear + birthYear + completedAge) % 7]
        val status = when (munthaHouse) {
            1, 2, 3, 5, 9, 10, 11 -> "Auspicious ($munthaHouse H): Supports recognition, growth, and enterprise momentum."
            4, 7 -> "Moderately Favourable ($munthaHouse H): Focus on domestic equilibrium and strategic alliances."
            else -> "Reflective House ($munthaHouse H): Prioritize health discipline, steady budgeting, and mantra protection."
        }
        return VarshphalaResult(
            targetYear = targetYear,
            completedAge = completedAge,
            munthaSign = munthaSign,
            munthaHouse = munthaHouse,
            munthaLord = munthaLord,
            yearLord = yearLord,
            verdict = status
        )
    }

    fun computeTaraAndChandraBala(chart: NatalChart, dateStr: String, lat: Double, lon: Double, tz: String): TaraChandraResult {
        val panchang = AstrologyCalculator.calculateDailyPanchang(dateStr, lat, lon, "Selected City", tz)
        val natalMoon = chart.planets.find { it.name == "Moon" }
        val natalNakNum = natalNakNumber(natalMoon?.nakshatra?.name ?: "Ashwini")
        val todayNakNum = panchang.nakshatra.number

        val taraIndex = (((todayNakNum - natalNakNum + 27) % 27) % 9) + 1
        val taraNames = listOf(
            "Janma Tara (Birth — Caution)",
            "Sampat Tara (Wealth — Very Auspicious)",
            "Vipat Tara (Obstacle — Avoid Risk)",
            "Kshema Tara (Well-being — Auspicious)",
            "Pratyak Tara (Friction — Patience)",
            "Sadhaka Tara (Achievement — Very Auspicious)",
            "Naidhana Tara (Critical — Postpone Major Decisions)",
            "Mitra Tara (Friendly — Auspicious)",
            "Ati-Mitra Tara (Most Favourable — Highly Auspicious)"
        )
        val taraAuspicious = taraIndex in listOf(2, 4, 6, 8, 9)

        val signs = AstrologyCalculator.ZODIAC_SIGNS
        val natalMoonIdx = signs.indexOf(natalMoon?.sign ?: "Aries").coerceAtLeast(0)
        val transitChart = AstrologyCalculator.calculateNatalChart(
            BirthProfile("t", "Transit", "Now", dateStr, "12:00", "Ref", lat, lon, tz),
            "sidereal"
        )
        val todayMoonSign = transitChart.planets.find { it.name == "Moon" }?.sign ?: "Aries"
        val todayMoonIdx = signs.indexOf(todayMoonSign).coerceAtLeast(0)
        val houseFromMoon = ((todayMoonIdx - natalMoonIdx + 12) % 12) + 1
        val chandraFavourable = houseFromMoon in listOf(1, 3, 6, 7, 10, 11)

        val guidance = when {
            taraAuspicious && chandraFavourable -> "Prime Muhurat Alignment: Both Tara Bala and Chandra Bala favor bold initiatives, travel, and agreements."
            !taraAuspicious && !chandraFavourable -> "Mindful Window: Honor routine work and mantra contemplation; postpone high-stakes contracts."
            else -> "Balanced Energy: Proceed steadily with measured planning during Abhijit or Shubh Hora."
        }

        return TaraChandraResult(
            natalNakshatra = natalMoon?.nakshatra?.name ?: "Ashwini",
            todayNakshatra = panchang.nakshatra.name,
            taraNumber = taraIndex,
            taraName = taraNames[taraIndex - 1],
            isTaraAuspicious = taraAuspicious,
            natalMoonSign = natalMoon?.sign ?: "Aries",
            todayMoonSign = todayMoonSign,
            transitHouseFromMoon = houseFromMoon,
            isChandraBalaFavourable = chandraFavourable,
            overallGuidance = guidance
        )
    }

    private fun natalNakNumber(name: String): Int {
        val idx = AstrologyCalculator.NAKSHATRAS.indexOfFirst { it.name.equals(name, ignoreCase = true) }
        return if (idx >= 0) idx + 1 else 1
    }

    fun computeDasamsaD10(chart: NatalChart): List<Triple<String, String, Int>> {
        val signs = AstrologyCalculator.ZODIAC_SIGNS
        val ascFullDegree =
            (signs.indexOf(chart.ascendant.sign).coerceAtLeast(0) * 30.0) +
                chart.ascendant.degree +
                (chart.ascendant.minute / 60.0)
        val core = listOf("Ascendant" to ascFullDegree) +
            chart.planets.filter { it.name in listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn") }
                .map { it.name to it.fullDegree }

        val d10AscDeg = core.first().second
        val ascSignIdx = ((d10AscDeg / 30.0).toInt()) % 12
        val ascPart = ((d10AscDeg % 30.0) / 3.0).toInt().coerceIn(0, 9)
        val ascStartOffset = if (ascSignIdx % 2 == 0) ascSignIdx else (ascSignIdx + 8) % 12
        val d10LagnaIdx = (ascStartOffset + ascPart) % 12

        return core.map { (name, deg) ->
            val sIdx = ((deg / 30.0).toInt()) % 12
            val part = ((deg % 30.0) / 3.0).toInt().coerceIn(0, 9)
            val startOff = if (sIdx % 2 == 0) sIdx else (sIdx + 8) % 12
            val d10SignIdx = (startOff + part) % 12
            val house = ((d10SignIdx - d10LagnaIdx + 12) % 12) + 1
            Triple(name, signs[d10SignIdx], house)
        }
    }

    fun computeUpapadaAndArudha(chart: NatalChart): Pair<Pair<String, Int>, Pair<String, Int>> {
        val signs = AstrologyCalculator.ZODIAC_SIGNS
        val ascIdx = signs.indexOf(chart.ascendant.sign).coerceAtLeast(0)

        // Arudha Lagna (AL): distance from Lagna to Lagna Lord, projected forward from Lagna Lord
        val lagnaLord = chart.ascendant.ruler
        val lagnaLordHouse = chart.planets.find { it.name == lagnaLord }?.house ?: 1
        var alHouse = ((lagnaLordHouse - 1) * 2) % 12 + 1
        if (alHouse == 1 || alHouse == 7) alHouse = (alHouse + 9) % 12 + 1
        val alSign = signs[(ascIdx + alHouse - 1) % 12]

        // Upapada Lagna (UL = Arudha Pada of 12th House)
        val twelfthSign = signs[(ascIdx + 11) % 12]
        val twelfthLord = SIGN_LORDS[twelfthSign] ?: "Jupiter"
        val twelfthLordHouse = chart.planets.find { it.name == twelfthLord }?.house ?: 1
        val stepsFrom12 = ((twelfthLordHouse - 12 + 12) % 12)
        var ulHouse = ((twelfthLordHouse + stepsFrom12 - 1) % 12) + 1
        if (ulHouse == 12 || ulHouse == 6) ulHouse = ((ulHouse + 9) % 12) + 1
        val ulSign = signs[(ascIdx + ulHouse - 1) % 12]

        return (alSign to alHouse) to (ulSign to ulHouse)
    }

    fun evaluateGenericTool(
        toolId: String,
        profile: BirthProfile,
        chart: NatalChart
    ): ToolOutputSection {
        val moon = chart.planets.find { it.name == "Moon" }
        val sun = chart.planets.find { it.name == "Sun" }
        val lagna = chart.ascendant

        return when (toolId) {
            "manglik" -> {
                val res = AstrologyCalculator.calculateMangalDosha(chart)
                val isCancelled = res.cancellations.isNotEmpty()
                ToolOutputSection(
                    headline = if (res.isManglik) "Mangal Dosha Active (${res.severity})" else "Manglik Dosha Balanced / Cancelled",
                    statusColorKey = if (res.isManglik && !isCancelled) "red" else "green",
                    metrics = listOf(
                        "Mars from Lagna" to "House ${res.marsHouseFromLagna}",
                        "Mars from Moon" to "House ${res.marsHouseFromMoon}",
                        "Cancellation" to if (isCancelled) "Cancelled" else "Standard"
                    ),
                    findings = listOf(res.verdict) + res.cancellations,
                    remedies = listOf(
                        "Recite Hanuman Chalisa on Tuesdays.",
                        "Practice open emotional temperament & Kumbh Vivah if strictly asymmetric."
                    )
                )
            }
            "pitradosha" -> {
                val res = AstrologyCalculator.calculatePitraDosha(chart)
                ToolOutputSection(
                    headline = if (res.isPresent) "Pitra Dosha Indicators Detected (${res.severity})" else "No Major Pitra Dosha Affliction",
                    statusColorKey = if (res.isPresent) "red" else "green",
                    metrics = listOf(
                        "Sun House" to "House ${sun?.house ?: 1}",
                        "9th House Sign" to (chart.houses.getOrNull(8)?.sign ?: "Sagittarius"),
                        "Triggers" to "${res.triggers.size} Found"
                    ),
                    findings = listOf(res.description) + res.triggers,
                    remedies = res.remedies
                )
            }
            "gemstone" -> {
                val gem = computeGemstone(chart)
                ToolOutputSection(
                    headline = "Primary Life Stone: ${gem.lifeStone}",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Lagnesha" to gem.lifeStonePlanet,
                        "Bhagya Stone" to gem.bhagyaStone,
                        "Metal & Finger" to "${gem.metal} • ${gem.finger}",
                        "Ratti Weight" to gem.caratMin
                    ),
                    findings = listOf(
                        "Vidya / 5th House Enhancer: ${gem.vidyaStone}",
                        "Energizing Window: ${gem.dayAndMantra}",
                        "Stones to Avoid: ${gem.avoidStones}"
                    ),
                    remedies = listOf("Wear only natural unheated lab-certified Ratna touching skin after Prana Pratishtha.")
                )
            }
            "rudraksha" -> {
                val rud = computeRudraksha(chart)
                ToolOutputSection(
                    headline = "Primary Bead: ${rud.primaryMukhi}",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Deity" to rud.rulingDeity,
                        "Planetary Focus" to rud.weakPlanetAddressed,
                        "Beej Mantra" to rud.beejMantra
                    ),
                    findings = listOf(
                        "Recommended Companion Bead: ${rud.secondaryMukhi}",
                        "Energization Ritual: ${rud.wearingMethod}"
                    )
                )
            }
            "kp" -> {
                val cusps = AstrologyCalculator.calculateKpNatalSubLords(chart)
                val rulings = AstrologyCalculator.calculateKpRulingPlanetsNow(profile.latitude, profile.longitude)
                ToolOutputSection(
                    headline = "KP Nirayana Sub-Lord Cusps (${cusps.size} Bodies)",
                    statusColorKey = "cyan",
                    metrics = listOf(
                        "KP Lagna Sub-Lord" to (cusps.firstOrNull()?.subLord ?: "Ketu"),
                        "Ruling Day Lord" to rulings.dayLord,
                        "Ruling Moon Star" to rulings.moonStarLord
                    ),
                    findings = cusps.take(9).map {
                        "${it.body}: ${it.sign} • Star: ${it.starLord} • Sub: ${it.subLord}"
                    }
                )
            }
            "jaimini" -> {
                val karakas = AstrologyCalculator.calculateCharaKarakas(chart)
                val ishta = AstrologyCalculator.calculateIshtaDevata(chart)
                val (al, ul) = computeUpapadaAndArudha(chart)
                ToolOutputSection(
                    headline = "Atmakaraka: ${ishta.atmakaraka} • Ishta: ${ishta.primaryDeity}",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Karakamsa" to ishta.karakamsaSign,
                        "Arudha Lagna (AL)" to "${al.first} (H${al.second})",
                        "Upapada (UL)" to "${ul.first} (H${ul.second})"
                    ),
                    findings = karakas.map { "${it.code} (${it.sanskritName}): ${it.planet} in ${it.sign} (${it.formattedDegree})" },
                    remedies = listOf("Ishta Sadhana Mantra: ${ishta.mantra}")
                )
            }
            "ashtakavarga" -> {
                val av = AstrologyCalculator.calculateAshtakavarga(chart)
                val strongestIdx = av.savTotals.indices.maxByOrNull { av.savTotals[it] } ?: 0
                val weakestIdx = av.savTotals.indices.minByOrNull { av.savTotals[it] } ?: 0
                ToolOutputSection(
                    headline = "Total Bindus: ${av.totalBindus} (Classical Benchmark 337)",
                    statusColorKey = "cyan",
                    metrics = listOf(
                        "Peak Sign" to "${av.signs[strongestIdx]} (${av.savTotals[strongestIdx]})",
                        "Low Sign" to "${av.signs[weakestIdx]} (${av.savTotals[weakestIdx]})",
                        "Ascendant Bindus" to "${av.savTotals[AstrologyCalculator.ZODIAC_SIGNS.indexOf(lagna.sign).coerceAtLeast(0)]}"
                    ),
                    findings = av.signs.mapIndexed { i, sign -> "$sign: ${av.savTotals[i]} Bindus ${if (av.savTotals[i] >= 28) "★ Strong" else ""}" }
                )
            }
            "shadbala" -> {
                val rows = AstrologyCalculator.calculateShadbala(chart)
                val strongest = rows.maxByOrNull { it.percentage }
                ToolOutputSection(
                    headline = "Strongest Graha: ${strongest?.planet ?: "Jupiter"} (${strongest?.percentage ?: 100}%)",
                    statusColorKey = "cyan",
                    metrics = rows.take(4).map { it.planet to "${it.totalRupas} Rupas (${it.percentage}%)" },
                    findings = rows.map {
                        val status = if (it.percentage >= 100) "Strong" else "Moderate"
                        "${it.planet}: ${it.totalRupas}/${it.requiredRupas} Rupas ($status) [Sthana ${it.sthanaBala}, Dig ${it.digBala}, Kala ${it.kalaBala}]"
                    }
                )
            }
            "navamsa" -> {
                val d9 = AstrologyCalculator.calculateNavamsaChart(chart)
                val vargottama = d9.placements.filter { it.isVargottama }.map { it.planet }
                ToolOutputSection(
                    headline = "Navamsa (D9) Ascendant: ${d9.ascendantD9Sign}",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "D9 Lagna" to d9.ascendantD9Sign,
                        "D1 vs D9 Vargottama" to (vargottama.joinToString(", ").ifEmpty { "Balanced" })
                    ),
                    findings = d9.placements.map { "${it.planet}: D1 ${it.d1Sign} → D9 ${it.d9Sign}${if (it.isVargottama) " ★ Vargottama" else ""}" }
                )
            }
            "dasamsa" -> {
                val d10 = computeDasamsaD10(chart)
                ToolOutputSection(
                    headline = "Dasamsa (D10) Career & Authority Matrix",
                    statusColorKey = "cyan",
                    metrics = listOf(
                        "D10 Lagna" to (d10.firstOrNull()?.second ?: "Capricorn"),
                        "10th House Sign" to (chart.houses.getOrNull(9)?.sign ?: "Taurus")
                    ),
                    findings = d10.map { (name, sign, house) -> "$name -> D10 $sign (House $house)" }
                )
            }
            "bhavachalit" -> {
                val chalit = AstrologyCalculator.calculateBhavaChalit(chart)
                ToolOutputSection(
                    headline = "Sripati Bhava Chalit Mid-Cusp Matrix",
                    statusColorKey = "cyan",
                    metrics = listOf(
                        "Lagna Degree" to "${lagna.degree}°${lagna.minute}'",
                        "Midheaven (MC)" to "${chart.midheaven.sign} ${chart.midheaven.degree}°"
                    ),
                    findings = chalit.map {
                        val range = "${String.format(java.util.Locale.US, "%.1f", it.startDegree)}°–${String.format(java.util.Locale.US, "%.1f", it.endDegree)}°"
                        "House ${it.house}: ${it.sign} ($range) • Bhava Planets: ${it.bhavaPlanets.joinToString(", ").ifEmpty { "None" }}"
                    }
                )
            }
            "yogas" -> {
                val yogas = AstrologyCalculator.detectChartYogas(chart)
                ToolOutputSection(
                    headline = "${yogas.size} Classical Parashari Yogas Detected",
                    statusColorKey = if (yogas.isNotEmpty()) "green" else "gold",
                    metrics = listOf(
                        "Lagna" to lagna.sign,
                        "Moon" to (moon?.sign ?: "Leo"),
                        "Dignities" to "${chart.planets.count { it.dignity.contains("Exalted", true) || it.dignity.contains("Own", true) }} Strong"
                    ),
                    findings = if (yogas.isEmpty()) listOf("Harmonious chart free of severe Kemadruma or Sakata distortions.")
                    else yogas.map { "${it.name} (${it.sanskritName}) [${it.strength}]: ${it.description}" }
                )
            }
            "choghadiya" -> {
                val todayStr = try { java.time.LocalDate.now().toString() } catch (_: Exception) { "2026-04-06" }
                val chog = AstrologyCalculator.calculateChoghadiya(todayStr, profile.latitude, profile.longitude, profile.timezone)
                ToolOutputSection(
                    headline = "Today's Choghadiya Muhurat (${profile.birthPlace})",
                    statusColorKey = "green",
                    metrics = listOf(
                        "Best Daytime" to chog.dayPeriods.filter { it.nature == "Good" }.joinToString(", ") { it.name }.take(28),
                        "Periods" to "8 Day + 8 Night"
                    ),
                    findings = chog.dayPeriods.map { "${it.name} (${it.rulingPlanet}): ${it.startTime}–${it.endTime} [${it.nature}]" }
                )
            }
            "hora" -> {
                val todayStr = try { java.time.LocalDate.now().toString() } catch (_: Exception) { "2026-04-06" }
                val hora = AstrologyCalculator.calculatePlanetaryHora(todayStr, profile.latitude, profile.longitude, profile.timezone)
                ToolOutputSection(
                    headline = "Planetary Hora Table (Day Lord: ${hora.dayLord})",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Day Lord" to hora.dayLord,
                        "Current Hora" to hora.currentHoraLord,
                        "Day Horas" to "12 Slots"
                    ),
                    findings = hora.dayHoras.map { "Hora ${it.index}: ${it.planet} (${it.startTime}–${it.endTime}) — ${it.recommendedActivities}" }
                )
            }
            "gowri" -> {
                val todayStr = try { java.time.LocalDate.now().toString() } catch (_: Exception) { "2026-04-06" }
                val gowri = AstrologyCalculator.calculateGowriPanchangam(todayStr, profile.latitude, profile.longitude, profile.timezone)
                ToolOutputSection(
                    headline = "Gowri Calendar Timings (${gowri.dayPeriods.count { it.nature == "Auspicious" }} Good Daytime Windows)",
                    statusColorKey = "green",
                    metrics = listOf("Day Windows" to "8 Slots", "Night Windows" to "8 Slots"),
                    findings = gowri.dayPeriods.map { "${it.name}: ${it.startTime}–${it.endTime} (${it.nature} — ${it.bestFor})" }
                )
            }
            "nakshatrapada" -> {
                val nak = moon?.nakshatra
                ToolOutputSection(
                    headline = "${nak?.name ?: "Rohini"} Nakshatra (Pada ${nak?.pada ?: 1})",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Star Lord" to (nak?.lord ?: "Moon"),
                        "Deity" to (nak?.deity ?: "Prajapati"),
                        "Gana / Nadi" to "${nak?.gana ?: "Manushya"} • ${nak?.nadi ?: "Madhya"}",
                        "Yoni" to (nak?.yoni ?: "Serpent")
                    ),
                    findings = listOf(
                        "Symbol: ${nak?.symbol ?: "Sacred Chariot"} | Quality: ${nak?.quality ?: "Sattvic"}",
                        "Naming Syllable: ${nak?.syllableRoman ?: "Va"} (${nak?.syllableDevanagari ?: "व"})",
                        "Varna & Spirit: ${nak?.varna ?: "Vaishya"} • ${nak?.sanskritName ?: ""}"
                    )
                )
            }
            "tarabala" -> {
                val tb = computeTaraAndChandraBala(chart, java.time.LocalDate.now().toString(), profile.latitude, profile.longitude, profile.timezone)
                ToolOutputSection(
                    headline = "Today's Tara: #${tb.taraNumber} ${tb.taraName}",
                    statusColorKey = if (tb.isTaraAuspicious) "green" else "red",
                    metrics = listOf(
                        "Janma Nakshatra" to tb.natalNakshatra,
                        "Today's Nakshatra" to tb.todayNakshatra,
                        "Status" to if (tb.isTaraAuspicious) "Auspicious" else "Mindful"
                    ),
                    findings = listOf(tb.overallGuidance)
                )
            }
            "chandrabala" -> {
                val cb = computeTaraAndChandraBala(chart, java.time.LocalDate.now().toString(), profile.latitude, profile.longitude, profile.timezone)
                ToolOutputSection(
                    headline = "Transit Moon in House ${cb.transitHouseFromMoon} from Natal Moon",
                    statusColorKey = if (cb.isChandraBalaFavourable) "green" else "red",
                    metrics = listOf(
                        "Natal Moon" to cb.natalMoonSign,
                        "Today's Moon" to cb.todayMoonSign,
                        "Chandrashtama?" to if (cb.transitHouseFromMoon == 8) "Yes (Caution)" else "No"
                    ),
                    findings = listOf(cb.overallGuidance)
                )
            }
            "ishta_kashta" -> {
                val rows = chart.planets.filter { it.name in listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn") }.map { p ->
                    val score = when {
                        p.dignity.contains("Exalted", true) -> "Ishta 52 / Kashta 8 (Benefic)"
                        p.dignity.contains("Own", true) -> "Ishta 45 / Kashta 15 (Supportive)"
                        p.dignity.contains("Debilitated", true) -> "Ishta 18 / Kashta 42 (Needs Remedy)"
                        else -> "Ishta 34 / Kashta 26 (Neutral)"
                    }
                    "${p.name} (${p.sign}, H${p.house}): $score"
                }
                ToolOutputSection(
                    headline = "Ishta & Kashta Phala Planetary Yield",
                    statusColorKey = "cyan",
                    metrics = listOf("Planets Evaluated" to "${rows.size}", "Lagna" to lagna.sign),
                    findings = rows
                )
            }
            "panchamahapurusha" -> {
                val specs = listOf(
                    Triple("Mars", "Ruchaka Yoga", listOf("Aries", "Scorpio", "Capricorn")),
                    Triple("Mercury", "Bhadra Yoga", listOf("Gemini", "Virgo")),
                    Triple("Jupiter", "Hamsa Yoga", listOf("Sagittarius", "Pisces", "Cancer")),
                    Triple("Venus", "Malavya Yoga", listOf("Taurus", "Libra", "Pisces")),
                    Triple("Saturn", "Sasa Yoga", listOf("Capricorn", "Aquarius", "Libra"))
                )
                val findings = specs.map { (planet, yogaName, strongSigns) ->
                    val p = chart.planets.find { it.name == planet }
                    val isKendra = (p?.house ?: 0) in listOf(1, 4, 7, 10)
                    val isStrongSign = p?.sign in strongSigns
                    if (isKendra && isStrongSign) "✦ ACTIVE $yogaName: $planet in ${p?.sign} (House ${p?.house})"
                    else "○ $yogaName: $planet in ${p?.sign} (House ${p?.house}) — partial Kendra/sign potency"
                }
                ToolOutputSection(
                    headline = "Pancha Mahapurusha Kendra Yoga Audit",
                    statusColorKey = if (findings.any { it.startsWith("✦ ACTIVE") }) "green" else "gold",
                    metrics = listOf("Kendra Houses" to "1, 4, 7, 10", "Active" to "${findings.count { it.startsWith("✦ ACTIVE") }} / 5"),
                    findings = findings
                )
            }
            "gajakesari" -> {
                val jup = chart.planets.find { it.name == "Jupiter" }
                val mars = chart.planets.find { it.name == "Mars" }
                val mHouse = moon?.house ?: 1
                val jHouse = jup?.house ?: 1
                val diff = ((jHouse - mHouse + 12) % 12) + 1
                val hasGajakesari = diff in listOf(1, 4, 7, 10)
                val hasChandraMangala = mars?.house == mHouse || ((mars?.house ?: 0) - mHouse + 12) % 12 == 6
                ToolOutputSection(
                    headline = if (hasGajakesari) "Gajakesari Yoga ACTIVE (Jupiter $diff H from Moon)" else "Lunar Prosperity Alignment",
                    statusColorKey = if (hasGajakesari) "green" else "cyan",
                    metrics = listOf(
                        "Gajakesari" to if (hasGajakesari) "Present" else "Not Angular",
                        "Chandra-Mangala" to if (hasChandraMangala) "Present" else "Separated",
                        "Jupiter House" to "House $jHouse (${jup?.sign})"
                    ),
                    findings = listOf(
                        if (hasGajakesari) "Jupiter in Kendra ($diff houses) from Moon bestows eloquence, dharma, and public goodwill."
                        else "Jupiter & Moon nourish gradual wisdom during Jupiter/Moon Antardashas."
                    )
                )
            }
            "grahan_shrapit" -> {
                val rahu = chart.planets.find { it.name == "Rahu" }
                val ketu = chart.planets.find { it.name == "Ketu" }
                val saturn = chart.planets.find { it.name == "Saturn" }
                val sunGrahan = sun?.house == rahu?.house || sun?.house == ketu?.house
                val moonGrahan = moon?.house == rahu?.house || moon?.house == ketu?.house
                val shrapit = saturn?.house == rahu?.house
                ToolOutputSection(
                    headline = if (sunGrahan || moonGrahan || shrapit) "Nodal / Karmic Conjunction Detected" else "Chart Clear of Grahan & Shrapit Dosha",
                    statusColorKey = if (sunGrahan || moonGrahan || shrapit) "red" else "green",
                    metrics = listOf(
                        "Surya Grahan" to if (sunGrahan) "Present" else "Absent",
                        "Chandra Grahan" to if (moonGrahan) "Present" else "Absent",
                        "Shrapit (Sat+Rahu)" to if (shrapit) "Present" else "Absent"
                    ),
                    findings = listOf(
                        "Rahu sits in House ${rahu?.house ?: 1} (${rahu?.sign}) and Ketu in House ${ketu?.house ?: 7} (${ketu?.sign}).",
                        if (sunGrahan || moonGrahan) "Solar/lunar nodal proximity sharpens intuition once channelled through disciplined mantra sadhana."
                        else "Lights (Sun & Moon) shine independently of nodal eclipses."
                    ),
                    remedies = listOf("Perform Abhishekam on Mondays and recite Aditya Hridaya Stotram at sunrise.")
                )
            }
            "upapada" -> {
                val (al, ul) = computeUpapadaAndArudha(chart)
                ToolOutputSection(
                    headline = "Upapada Lagna (UL): ${ul.first} (House ${ul.second})",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Arudha Lagna (AL)" to "${al.first} (H${al.second})",
                        "Upapada Lagna (UL)" to "${ul.first} (H${ul.second})",
                        "UL Ruler" to (SIGN_LORDS[ul.first] ?: "Venus")
                    ),
                    findings = listOf(
                        "Upapada Lagna reflects the outward manifestation of marriage, spouse family lineage, and long-term bonding.",
                        "Fasting or offering satvik charity on the weekday of UL lord (${SIGN_LORDS[ul.first] ?: "Venus"}) strengthens domestic harmony."
                    )
                )
            }
            "kalsarpa_mantra" -> {
                val dasha = AstrologyCalculator.calculateVimshottariDasha(profile.birthDate, moon?.fullDegree ?: 45.0)
                ToolOutputSection(
                    headline = "Active Dasha Sadhana: ${dasha.currentMahadasha} — ${dasha.currentAntardasha}",
                    statusColorKey = "gold",
                    metrics = listOf(
                        "Mahadasha Lord" to dasha.currentMahadasha,
                        "Antardasha Lord" to dasha.currentAntardasha,
                        "Daily Jaap Count" to "108 Repetitions"
                    ),
                    findings = listOf(
                        "Lagna Lord (${lagna.ruler}) benefits from morning Gayatri Mantra chanting.",
                        "Active ${dasha.currentMahadasha} period harmonizes best with Charity & Seva aligned to ${dasha.currentMahadasha}'s weekday."
                    ),
                    remedies = listOf(
                        "Keep a copper vessel of water near your altar and meditate for 12 minutes at Brahma Muhurat."
                    )
                )
            }
            "transit_gochar" -> {
                val transits = AstrologyCalculator.calculatePersonalTransits(chart)
                ToolOutputSection(
                    headline = "${transits.size} Active Planetary Transits (Gochar)",
                    statusColorKey = "cyan",
                    metrics = transits.take(3).map { it.transitPlanet to "${it.aspectType} (${it.intensity})" },
                    findings = transits.map { "${it.transitPlanet} in ${it.transitSign} (${it.natalTarget}): ${it.summary}" }
                )
            }
            else -> {
                ToolOutputSection(
                    headline = "Deterministic Jyotish Calculation — ${profile.name}",
                    statusColorKey = "cyan",
                    metrics = listOf("Lagna" to lagna.sign, "Moon" to (moon?.sign ?: "Leo")),
                    findings = listOf("Calculated directly from Chitra Paksha Lahiri Sidereal Ephemeris.")
                )
            }
        }
    }
}
