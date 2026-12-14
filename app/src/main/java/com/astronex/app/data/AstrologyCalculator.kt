package com.astronex.app.data

import com.astronex.app.model.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

/**
 * Exact 100% Native Kotlin Port of BOTH Original AstroRashi Astrology Calculation Engines:
 * 1. `lib/astrology-engine/` (`ayanamsa.ts`, `planetary.ts`, `houses.ts`, `navamsa.ts`, `nakshatra.ts`,
 *    `chart.ts`, `dasha.ts`, `yogas.ts`, `doshas.ts`, `jaimini.ts`, `kp.ts`)
 * 2. `lib/astrology/calculator.ts` & `lib/astrology/interpretation.ts`
 */
object AstrologyCalculator {

    val ZODIAC_SIGNS = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
        "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )

    val ZODIAC_SANSKRIT = mapOf(
        "Aries" to "Mesha", "Taurus" to "Vrishabha", "Gemini" to "Mithuna",
        "Cancer" to "Karka", "Leo" to "Simha", "Virgo" to "Kanya",
        "Libra" to "Tula", "Scorpio" to "Vrishchika", "Sagittarius" to "Dhanu",
        "Capricorn" to "Makara", "Aquarius" to "Kumbha", "Pisces" to "Meena"
    )

    val SIGN_SYMBOLS = mapOf(
        "Aries" to "♈", "Taurus" to "♉", "Gemini" to "♊", "Cancer" to "♋",
        "Leo" to "♌", "Virgo" to "♍", "Libra" to "♎", "Scorpio" to "♏",
        "Sagittarius" to "♐", "Capricorn" to "♑", "Aquarius" to "♒", "Pisces" to "♓"
    )

    val SIGN_ELEMENTS = mapOf(
        "Aries" to "Fire", "Leo" to "Fire", "Sagittarius" to "Fire",
        "Taurus" to "Earth", "Virgo" to "Earth", "Capricorn" to "Earth",
        "Gemini" to "Air", "Libra" to "Air", "Aquarius" to "Air",
        "Cancer" to "Water", "Scorpio" to "Water", "Pisces" to "Water"
    )

    val SIGN_MODALITIES = mapOf(
        "Aries" to "Cardinal", "Cancer" to "Cardinal", "Libra" to "Cardinal", "Capricorn" to "Cardinal",
        "Taurus" to "Fixed", "Leo" to "Fixed", "Scorpio" to "Fixed", "Aquarius" to "Fixed",
        "Gemini" to "Mutable", "Virgo" to "Mutable", "Sagittarius" to "Mutable", "Pisces" to "Mutable"
    )

    val SIGN_RULERS = mapOf(
        "Aries" to "Mars", "Taurus" to "Venus", "Gemini" to "Mercury", "Cancer" to "Moon",
        "Leo" to "Sun", "Virgo" to "Mercury", "Libra" to "Venus", "Scorpio" to "Mars",
        "Sagittarius" to "Jupiter", "Capricorn" to "Saturn", "Aquarius" to "Saturn", "Pisces" to "Jupiter"
    )

    val HOUSE_THEMES = listOf(
        "Tanu Bhava — Self, Physique, Vitality & Persona",
        "Dhana Bhava — Wealth, Family Lineage, Speech & Assets",
        "Sahaja Bhava — Courage, Siblings, Communication & Initiative",
        "Sukha Bhava — Mother, Home, Inner Peace, Land & Vehicles",
        "Putra Bhava — Intelligence, Creativity, Progeny & Past-Life Punyas",
        "Ripu Bhava — Service, Daily Discipline, Healing & Obstacles",
        "Kalatra Bhava — Marriage, Business Partnerships & Public Contracts",
        "Ayur Bhava — Longevity, Occult Transformation & Shared Resources",
        "Dharma Bhava — Higher Wisdom, Guru, Fortune & Long Journeys",
        "Karma Bhava — Career, Authority, Public Reputation & Life Mission",
        "Labha Bhava — Gains, Ambitions, Social Networks & Elder Siblings",
        "Vyaya Bhava — Moksha, Spiritual Liberation, Foreign Lands & Subconscious"
    )

    data class NakshatraCatalogEntry(
        val number: Int,
        val name: String,
        val sanskritName: String,
        val lord: String,
        val deity: String,
        val symbol: String,
        val quality: String,
        val gana: String,
        val nadi: String,
        val yoni: String,
        val varna: String,
        val syllablesRoman: List<String>,
        val syllablesDevanagari: List<String>
    )

    // Exact 27 Nakshatras from lib/astrology-engine/nakshatra.ts
    val NAKSHATRAS = listOf(
        NakshatraCatalogEntry(1, "Ashwini", "अश्विनी", "Ketu", "Ashwini Kumaras", "Horse's Head", "Swift & Healing (Kshipra)", "Deva", "Adi", "Horse", "Vaishya", listOf("Chu", "Che", "Cho", "La"), listOf("चू", "चे", "चो", "ला")),
        NakshatraCatalogEntry(2, "Bharani", "भरणी", "Venus", "Yama", "Yoni (Organ of Creation)", "Fierce & Restraining (Ugra)", "Manushya", "Madhya", "Elephant", "Mleccha", listOf("Li", "Lu", "Le", "Lo"), listOf("ली", "लू", "ले", "लो")),
        NakshatraCatalogEntry(3, "Krittika", "कृत्तिका", "Sun", "Agni", "Razor / Flame", "Mixed & Purifying (Mishra)", "Rakshasa", "Antya", "Sheep", "Brahmin", listOf("A", "I", "U", "E"), listOf("अ", "इ", "उ", "ए")),
        NakshatraCatalogEntry(4, "Rohini", "रोहिणी", "Moon", "Brahma", "Chariot / Ox Cart", "Fixed & Fertile (Dhruva)", "Manushya", "Antya", "Serpent", "Shudra", listOf("O", "Va", "Vi", "Vu"), listOf("ओ", "वा", "वी", "वू")),
        NakshatraCatalogEntry(5, "Mrigashira", "मृगशिरा", "Mars", "Soma", "Deer's Head", "Soft & Searching (Mridu)", "Deva", "Madhya", "Serpent", "Servant", listOf("Ve", "Vo", "Ka", "Ki"), listOf("वे", "वो", "का", "की")),
        NakshatraCatalogEntry(6, "Ardra", "आर्द्रा", "Rahu", "Rudra", "Teardrop / Diamond", "Sharp & Transformative (Tikshna)", "Manushya", "Adi", "Dog", "Butcher", listOf("Ku", "Gha", "Ng", "Chha"), listOf("कू", "घ", "ङ", "छ")),
        NakshatraCatalogEntry(7, "Punarvasu", "पुनर्वसु", "Jupiter", "Aditi", "Quiver of Arrows", "Movable & Renewing (Chara)", "Deva", "Adi", "Cat", "Vaishya", listOf("Ke", "Ko", "Ha", "Hi"), listOf("के", "को", "हा", "ही")),
        NakshatraCatalogEntry(8, "Pushya", "पुष्य", "Saturn", "Brihaspati", "Cow's Udder / Lotus", "Light & Nourishing (Kshipra)", "Deva", "Madhya", "Sheep", "Kshatriya", listOf("Hu", "He", "Ho", "Da"), listOf("हू", "हे", "हो", "डा")),
        NakshatraCatalogEntry(9, "Ashlesha", "आश्लेषा", "Mercury", "Nagas", "Coiled Serpent", "Sharp & Penetrating (Tikshna)", "Rakshasa", "Antya", "Cat", "Mleccha", listOf("Di", "Du", "De", "Do"), listOf("डी", "डू", "डे", "डो")),
        NakshatraCatalogEntry(10, "Magha", "मघा", "Ketu", "Pitris (Ancestors)", "Royal Throne", "Fierce & Sovereign (Ugra)", "Rakshasa", "Antya", "Rat", "Shudra", listOf("Ma", "Mi", "Mu", "Me"), listOf("मा", "मी", "मू", "मे")),
        NakshatraCatalogEntry(11, "Purva Phalguni", "पूर्वाफाल्गुनी", "Venus", "Bhaga", "Front Legs of Couch", "Creative & Delightful (Ugra)", "Manushya", "Madhya", "Rat", "Brahmin", listOf("Mo", "Ta", "Ti", "Tu"), listOf("मो", "टा", "टी", "टू")),
        NakshatraCatalogEntry(12, "Uttara Phalguni", "उत्तराफाल्गुनी", "Sun", "Aryaman", "Back Legs of Bed", "Fixed & Patronage (Dhruva)", "Manushya", "Adi", "Cow", "Kshatriya", listOf("Te", "To", "Pa", "Pi"), listOf("टे", "टो", "पा", "पी")),
        NakshatraCatalogEntry(13, "Hasta", "हस्त", "Moon", "Savitar", "Open Hand / Palm", "Light & Skillful (Kshipra)", "Deva", "Adi", "Buffalo", "Vaishya", listOf("Pu", "Sha", "Na", "Tha"), listOf("पू", "ष", "ण", "ठ")),
        NakshatraCatalogEntry(14, "Chitra", "चित्रा", "Mars", "Vishwakarma", "Shining Jewel", "Soft & Artistic (Mridu)", "Rakshasa", "Madhya", "Tiger", "Servant", listOf("Pe", "Po", "Ra", "Ri"), listOf("पे", "पो", "रा", "री")),
        NakshatraCatalogEntry(15, "Swati", "स्वाति", "Rahu", "Vayu", "Young Sprout / Coral", "Movable & Independent (Chara)", "Deva", "Antya", "Buffalo", "Butcher", listOf("Ru", "Re", "Ro", "Ta"), listOf("रू", "रे", "रो", "ता")),
        NakshatraCatalogEntry(16, "Vishakha", "विशाखा", "Jupiter", "Indra & Agni", "Triumphal Archway", "Mixed & Goal-Focused (Mishra)", "Rakshasa", "Antya", "Tiger", "Mleccha", listOf("Ti", "Tu", "Te", "To"), listOf("ती", "तू", "ते", "तो")),
        NakshatraCatalogEntry(17, "Anuradha", "अनुराधा", "Saturn", "Mitra", "Lotus Flower", "Soft & Devoted (Mridu)", "Deva", "Madhya", "Deer", "Shudra", listOf("Na", "Ni", "Nu", "Ne"), listOf("ना", "नी", "नू", "ने")),
        NakshatraCatalogEntry(18, "Jyeshtha", "ज्येष्ठा", "Mercury", "Indra", "Protective Talismans", "Sharp & Senior (Tikshna)", "Rakshasa", "Adi", "Deer", "Servant", listOf("No", "Ya", "Yi", "Yu"), listOf("नो", "या", "यी", "यू")),
        NakshatraCatalogEntry(19, "Mula", "मूल", "Ketu", "Nirriti", "Tied Bunch of Roots", "Sharp & Uprooting (Tikshna)", "Rakshasa", "Adi", "Dog", "Butcher", listOf("Ye", "Yo", "Bha", "Bhi"), listOf("ये", "यो", "भा", "भी")),
        NakshatraCatalogEntry(20, "Purva Ashadha", "पूर्वाषाढ़ा", "Venus", "Apah (Cosmic Waters)", "Winnowing Fan / Tusk", "Fierce & Invincible (Ugra)", "Manushya", "Madhya", "Monkey", "Brahmin", listOf("Bhu", "Dha", "Pha", "Dha"), listOf("भू", "धा", "फा", "ढा")),
        NakshatraCatalogEntry(21, "Uttara Ashadha", "उत्तराषाढ़ा", "Sun", "Vishvadevas", "Elephant Tusk", "Fixed & Victorious (Dhruva)", "Manushya", "Antya", "Mongoose", "Kshatriya", listOf("Bhe", "Bho", "Ja", "Ji"), listOf("भे", "भो", "जा", "जी")),
        NakshatraCatalogEntry(22, "Shravana", "श्रवण", "Moon", "Vishnu", "Ear / Three Footprints", "Movable & Listening (Chara)", "Deva", "Antya", "Monkey", "Mleccha", listOf("Ju", "Je", "Jo", "Gha"), listOf("खी", "खू", "खे", "खो")),
        NakshatraCatalogEntry(23, "Dhanishta", "धनिष्ठा", "Mars", "Eight Vasus", "Musical Drum (Mridanga)", "Movable & Abundant (Chara)", "Rakshasa", "Madhya", "Lion", "Servant", listOf("Ga", "Gi", "Gu", "Ge"), listOf("गा", "गी", "गू", "गे")),
        NakshatraCatalogEntry(24, "Shatabhisha", "शतभिषा", "Rahu", "Varuna", "Empty Circle / 100 Healers", "Movable & Mystical (Chara)", "Rakshasa", "Adi", "Horse", "Butcher", listOf("Go", "Sa", "Si", "Su"), listOf("गो", "सा", "सी", "सू")),
        NakshatraCatalogEntry(25, "Purva Bhadrapada", "पूर्वाभाद्रपद", "Jupiter", "Aja Ekapada", "Two-Faced Man / Sword", "Fierce & Ascetic (Ugra)", "Manushya", "Adi", "Lion", "Brahmin", listOf("Se", "So", "Da", "Di"), listOf("से", "सो", "दा", "दी")),
        NakshatraCatalogEntry(26, "Uttara Bhadrapada", "उत्तराभाद्रपद", "Saturn", "Ahirbudhnya", "Back Legs of Funeral Cot", "Fixed & Deep Wisdom (Dhruva)", "Manushya", "Madhya", "Cow", "Kshatriya", listOf("Du", "Tha", "Jha", "Na"), listOf("दू", "थ", "झ", "ञ")),
        NakshatraCatalogEntry(27, "Revati", "रेवती", "Mercury", "Pushan", "Pair of Fish / Drum", "Soft & Nourishing (Mridu)", "Deva", "Antya", "Elephant", "Shudra", listOf("De", "Do", "Cha", "Chi"), listOf("दे", "दो", "चा", "ची"))
    )

    private val EXALTATION = mapOf(
        "Sun" to "Aries", "Moon" to "Taurus", "Mercury" to "Virgo",
        "Venus" to "Pisces", "Mars" to "Capricorn", "Jupiter" to "Cancer",
        "Saturn" to "Libra", "Rahu" to "Taurus", "Ketu" to "Scorpio"
    )

    private val DEBILITATION = mapOf(
        "Sun" to "Libra", "Moon" to "Scorpio", "Mercury" to "Pisces",
        "Venus" to "Virgo", "Mars" to "Cancer", "Jupiter" to "Capricorn",
        "Saturn" to "Aries", "Rahu" to "Scorpio", "Ketu" to "Taurus"
    )

    private val OWN_SIGNS = mapOf(
        "Sun" to listOf("Leo"),
        "Moon" to listOf("Cancer"),
        "Mercury" to listOf("Gemini", "Virgo"),
        "Venus" to listOf("Taurus", "Libra"),
        "Mars" to listOf("Aries", "Scorpio"),
        "Jupiter" to listOf("Sagittarius", "Pisces"),
        "Saturn" to listOf("Capricorn", "Aquarius"),
        "Rahu" to listOf("Aquarius"),
        "Ketu" to listOf("Scorpio")
    )

    private val COMBUSTION_ORBS = mapOf(
        "Moon" to 12.0,
        "Mars" to 17.0,
        "Mercury" to 14.0,
        "Jupiter" to 11.0,
        "Venus" to 10.0,
        "Saturn" to 15.0
    )

    val VIMSHOTTARI_ORDER = listOf(
        "Ketu" to 7,
        "Venus" to 20,
        "Sun" to 6,
        "Moon" to 10,
        "Mars" to 7,
        "Rahu" to 18,
        "Jupiter" to 16,
        "Saturn" to 19,
        "Mercury" to 17
    )

    fun normDeg(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0
    private fun toRad(deg: Double): Double = deg * PI / 180.0
    private fun toDeg(rad: Double): Double = rad * 180.0 / PI

    fun getJulianDay(dateString: String, timeString: String): Double {
        val dateParts = dateString.split("-").map { it.toIntOrNull() ?: 1 }
        val year = dateParts.getOrElse(0) { 2000 }
        val month = dateParts.getOrElse(1) { 1 }
        val day = dateParts.getOrElse(2) { 1 }

        val timeParts = timeString.split(":").map { it.toIntOrNull() ?: 0 }
        val hour = timeParts.getOrElse(0) { 12 }
        val minute = timeParts.getOrElse(1) { 0 }

        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis / 86400000.0 + 2440587.5
    }

    fun getLahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.85307 + 1.396971 * t + 0.000309 * t * t
    }

    fun getLegacyLahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.8566 + 1.3968 * t
    }

    fun calculateRawPlanetaryCoordinates(jd: Double, system: String = "sidereal"): List<RawPlanetCoordinate> {
        val d = jd - 2451545.0
        val t = d / 36525.0
        val ayanamsa = if (system == "sidereal") getLahiriAyanamsa(jd) else 0.0

        val lSun = normDeg(280.46646 + 36000.76983 * t)
        val mSun = normDeg(357.52911 + 35999.05029 * t)
        val cSun = (1.914602 - 0.004817 * t) * sin(toRad(mSun)) +
                (0.019993 - 0.000101 * t) * sin(toRad(2.0 * mSun)) +
                0.000289 * sin(toRad(3.0 * mSun))
        val sunLon = normDeg(lSun + cSun - ayanamsa)
        val sunSpeed = 0.9856 + 0.033 * cos(toRad(mSun))

        val lMoon = normDeg(218.3165 + 481267.8813 * t)
        val mMoon = normDeg(134.9634 + 477198.8676 * t)
        val dMoon = normDeg(297.8502 + 445267.1115 * t)
        val moonLonCorrection = 6.289 * sin(toRad(mMoon)) -
                1.274 * sin(toRad(mMoon - 2.0 * dMoon)) +
                0.658 * sin(toRad(2.0 * dMoon)) -
                0.186 * sin(toRad(mSun))
        val moonLon = normDeg(lMoon + moonLonCorrection - ayanamsa)
        val moonSpeed = 13.176 + 1.25 * cos(toRad(mMoon))

        val lMercury = normDeg(252.2509 + 149474.0722 * t)
        val mMercury = normDeg(174.7948 + 149472.6746 * t)
        val mercuryLon = normDeg(lMercury + 6.3 * sin(toRad(mMercury)) - ayanamsa)
        val mercuryRetro = sin(toRad(mMercury)) < -0.65
        val mercurySpeed = if (mercuryRetro) -0.82 else 1.32

        val lVenus = normDeg(181.9798 + 58519.213 * t)
        val mVenus = normDeg(50.1166 + 58517.8156 * t)
        val venusLon = normDeg(lVenus + 0.77 * sin(toRad(mVenus)) - ayanamsa)
        val venusRetro = sin(toRad(lVenus - lSun)) < -0.85
        val venusSpeed = if (venusRetro) -0.54 else 1.21

        val lMars = normDeg(355.433 + 19141.6964 * t)
        val mMars = normDeg(19.373 + 19140.299 * t)
        val marsLon = normDeg(lMars + 10.69 * sin(toRad(mMars)) - ayanamsa)
        val marsDiff = abs(normDeg(marsLon - sunLon))
        val marsRetro = marsDiff > 140.0 && marsDiff < 220.0
        val marsSpeed = if (marsRetro) -0.35 else 0.52

        val lJup = normDeg(34.3515 + 3036.3027 * t)
        val mJup = normDeg(20.0202 + 3034.9057 * t)
        val jupiterLon = normDeg(lJup + 5.55 * sin(toRad(mJup)) - ayanamsa)
        val jupDiff = abs(normDeg(jupiterLon - sunLon))
        val jupRetro = jupDiff > 120.0 && jupDiff < 240.0
        val jupSpeed = if (jupRetro) -0.11 else 0.083

        val lSat = normDeg(50.0774 + 1223.511 * t)
        val mSat = normDeg(317.0207 + 1222.114 * t)
        val saturnLon = normDeg(lSat + 6.35 * sin(toRad(mSat)) - ayanamsa)
        val satDiff = abs(normDeg(saturnLon - sunLon))
        val satRetro = satDiff > 110.0 && satDiff < 250.0
        val satSpeed = if (satRetro) -0.07 else 0.034

        val lUra = normDeg(314.055 + 429.864 * t)
        val uranusLon = normDeg(lUra + 2.0 * sin(toRad(lUra - 170.0)) - ayanamsa)
        val uraDiff = abs(normDeg(uranusLon - sunLon))
        val uraRetro = uraDiff > 105.0 && uraDiff < 255.0

        val lNep = normDeg(304.349 + 219.883 * t)
        val neptuneLon = normDeg(lNep + 1.0 * sin(toRad(lNep - 60.0)) - ayanamsa)
        val nepDiff = abs(normDeg(neptuneLon - sunLon))
        val nepRetro = nepDiff > 105.0 && nepDiff < 255.0

        val lPlu = normDeg(238.96 + 145.208 * t)
        val plutoLon = normDeg(lPlu - ayanamsa)
        val pluDiff = abs(normDeg(plutoLon - sunLon))
        val pluRetro = pluDiff > 105.0 && pluDiff < 255.0

        val rahuLon = normDeg(125.0445 - 1934.1363 * t - ayanamsa)
        val ketuLon = normDeg(rahuLon + 180.0)

        val rawList = listOf(
            RawPlanetCoordinate("Sun", "☉", sunLon, false, sunSpeed, false),
            RawPlanetCoordinate("Moon", "☽", moonLon, false, moonSpeed, false),
            RawPlanetCoordinate("Mercury", "☿", mercuryLon, mercuryRetro, mercurySpeed, false),
            RawPlanetCoordinate("Venus", "♀", venusLon, venusRetro, venusSpeed, false),
            RawPlanetCoordinate("Mars", "♂", marsLon, marsRetro, marsSpeed, false),
            RawPlanetCoordinate("Jupiter", "♃", jupiterLon, jupRetro, jupSpeed, false),
            RawPlanetCoordinate("Saturn", "♄", saturnLon, satRetro, satSpeed, false),
            RawPlanetCoordinate("Uranus", "♅", uranusLon, uraRetro, 0.01, false),
            RawPlanetCoordinate("Neptune", "♆", neptuneLon, nepRetro, 0.006, false),
            RawPlanetCoordinate("Pluto", "♇", plutoLon, pluRetro, 0.004, false),
            RawPlanetCoordinate("Rahu", "☊", rahuLon, true, -0.053, false),
            RawPlanetCoordinate("Ketu", "☋", ketuLon, true, -0.053, false)
        )

        return rawList.map { p ->
            val orb = COMBUSTION_ORBS[p.name]
            if (orb == null) {
                p
            } else {
                var angularDist = abs(p.longitude - sunLon)
                if (angularDist > 180.0) angularDist = 360.0 - angularDist
                p.copy(isCombust = angularDist <= orb)
            }
        }
    }

    fun calculateAscendantAndMC(
        jd: Double,
        latitude: Double,
        longitude: Double,
        system: String = "sidereal"
    ): Pair<Double, Double> {
        val d = jd - 2451545.0
        val t = d / 36525.0
        val gmst = ((18.697374558 + 24.06570982441908 * d) % 24.0 + 24.0) % 24.0
        val lst = ((gmst + longitude / 15.0) % 24.0 + 24.0) % 24.0 * 15.0
        val obliquity = 23.4392911 - 0.0130042 * t

        val lstRad = toRad(lst)
        val epsRad = toRad(obliquity)
        val latRad = toRad(latitude)

        val mcRad = atan(tan(lstRad) / cos(epsRad))
        var mcDeg = toDeg(mcRad)
        if (cos(lstRad) < 0.0) {
            mcDeg += 180.0
        } else if (sin(lstRad) < 0.0) {
            mcDeg += 360.0
        }
        val mcTropical = normDeg(mcDeg)

        val y = cos(lstRad)
        val x = -(sin(lstRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        val acTropical = normDeg(toDeg(atan2(y, x)))

        val ayanamsa = if (system == "sidereal") getLahiriAyanamsa(jd) else 0.0
        return normDeg(acTropical - ayanamsa) to normDeg(mcTropical - ayanamsa)
    }

    private val PLANET_FRIENDS: Map<String, List<String>> = mapOf(
        "Sun" to listOf("Moon", "Mars", "Jupiter"),
        "Moon" to listOf("Sun", "Mercury"),
        "Mars" to listOf("Sun", "Moon", "Jupiter"),
        "Mercury" to listOf("Sun", "Venus"),
        "Jupiter" to listOf("Sun", "Moon", "Mars"),
        "Venus" to listOf("Mercury", "Saturn"),
        "Saturn" to listOf("Mercury", "Venus")
    )

    private val PLANET_ENEMIES: Map<String, List<String>> = mapOf(
        "Sun" to listOf("Venus", "Saturn"),
        "Moon" to emptyList(),
        "Mars" to listOf("Mercury"),
        "Mercury" to listOf("Moon"),
        "Jupiter" to listOf("Mercury", "Venus"),
        "Venus" to listOf("Sun", "Moon"),
        "Saturn" to listOf("Sun", "Moon", "Mars")
    )

    fun getDignity(planet: String, sign: String): String {
        if (EXALTATION[planet] == sign) return "Exalted"
        if (DEBILITATION[planet] == sign) return "Debilitated"
        if (OWN_SIGNS[planet]?.contains(sign) == true) return "Domicile"
        return "Neutral"
    }

    /**
     * Exact port of `getPlanetaryDignity` from `lib/astrology-engine/planetary.ts:6583-6616`.
     */
    fun getPlanetaryDignity(planet: String, sign: String): String {
        if (EXALTATION[planet] == sign) return "Exalted"
        if (DEBILITATION[planet] == sign) return "Debilitated"
        if (OWN_SIGNS[planet]?.contains(sign) == true) return "Own Sign"
        val signLord = SIGN_RULERS[sign] ?: return "Neutral"
        if (PLANET_FRIENDS[planet]?.contains(signLord) == true) return "Friendly"
        if (PLANET_ENEMIES[planet]?.contains(signLord) == true) return "Enemy"
        return "Neutral"
    }

    fun getNakshatraFromLongitude(longitude: Double): NakshatraInfo {
        val norm = normDeg(longitude)
        val nakshatraSpan = 360.0 / 27.0
        val padaSpan = nakshatraSpan / 4.0
        val index = floor(norm / nakshatraSpan).toInt().coerceIn(0, 26)
        val degInNak = norm - index * nakshatraSpan
        val pada = floor(degInNak / padaSpan).toInt().coerceIn(0, 3) + 1
        val item = NAKSHATRAS[index]
        return NakshatraInfo(
            number = item.number,
            name = item.name,
            sanskritName = item.sanskritName,
            lord = item.lord,
            pada = pada,
            deity = item.deity,
            symbol = item.symbol,
            quality = item.quality,
            gana = item.gana,
            nadi = item.nadi,
            yoni = item.yoni,
            varna = item.varna,
            syllableRoman = item.syllablesRoman.getOrElse(pada - 1) { item.syllablesRoman.first() },
            syllableDevanagari = item.syllablesDevanagari.getOrElse(pada - 1) { item.syllablesDevanagari.first() },
            degreeInNakshatra = round(degInNak * 100.0) / 100.0
        )
    }

    fun getNavamsaSign(longitude: Double): String {
        val normLon = normDeg(longitude)
        val d1SignIndex = floor(normLon / 30.0).toInt().coerceIn(0, 11)
        val degInSign = normLon % 30.0
        val navamsaSpan = 30.0 / 9.0
        val partIndex = floor(degInSign / navamsaSpan).toInt().coerceIn(0, 8)

        val startSignIndex = when (d1SignIndex % 4) {
            0 -> 0 // Fire -> Aries
            1 -> 9 // Earth -> Capricorn
            2 -> 6 // Air -> Libra
            else -> 3 // Water -> Cancer
        }
        val navamsaIndex = (startSignIndex + partIndex) % 12
        return ZODIAC_SIGNS[navamsaIndex]
    }

    fun calculateNavamsaChart(chart: NatalChart): NavamsaChartResult =
        calculateNavamsaChart(chart.planets, chart.ascendant)

    fun calculateNavamsaChart(
        planets: List<PlanetPosition>,
        ascendant: AscendantInfo
    ): NavamsaChartResult {
        val ascSignIndex = ZODIAC_SIGNS.indexOf(ascendant.sign).coerceAtLeast(0)
        val ascLon = ascSignIndex * 30.0 + ascendant.degree + ascendant.minute / 60.0
        val ascendantD9Sign = getNavamsaSign(ascLon)

        val placements = planets.map { p ->
            val d9Sign = getNavamsaSign(p.fullDegree)
            NavamsaPlacement(
                planet = p.name,
                symbol = p.symbol,
                d1Sign = p.sign,
                d9Sign = d9Sign,
                isVargottama = p.sign == d9Sign
            )
        }

        return NavamsaChartResult(
            ascendantD9Sign = ascendantD9Sign,
            placements = placements
        )
    }

    /**
     * Exact port of `calculateHouses` from `lib/astrology-engine/houses.ts:5067-5134`,
     * supporting both `'whole-sign'` and `'placidus'` quadrant trisection.
     */
    fun calculateHouses(
        ascendantDeg: Double,
        midheavenDeg: Double,
        houseSystem: String = "whole-sign"
    ): Pair<List<HouseCusp>, List<Double>> {
        val houses = mutableListOf<HouseCusp>()
        val houseCusps = MutableList(12) { 0.0 }

        if (houseSystem == "whole-sign") {
            val ascSignIndex = floor(ascendantDeg / 30.0).toInt().coerceIn(0, 11)
            val ascDeg = floor(ascendantDeg % 30.0).toInt()
            for (h in 0 until 12) {
                val hSignIndex = (ascSignIndex + h) % 12
                val sign = ZODIAC_SIGNS[hSignIndex]
                houseCusps[h] = hSignIndex * 30.0
                houses.add(
                    HouseCusp(
                        house = h + 1,
                        sign = sign,
                        signSymbol = SIGN_SYMBOLS[sign] ?: "♈",
                        degree = ascDeg,
                        ruler = SIGN_RULERS[sign] ?: "Mars",
                        theme = HOUSE_THEMES[h]
                    )
                )
            }
        } else {
            val icLon = normDeg(midheavenDeg + 180.0)
            val dcLon = normDeg(ascendantDeg + 180.0)
            val q1 = normDeg(midheavenDeg - ascendantDeg) / 3.0
            val q2 = normDeg(dcLon - midheavenDeg) / 3.0
            val q3 = normDeg(icLon - dcLon) / 3.0
            val q4 = normDeg(ascendantDeg - icLon) / 3.0

            houseCusps[0] = ascendantDeg
            houseCusps[1] = normDeg(ascendantDeg + q4)
            houseCusps[2] = normDeg(ascendantDeg + 2.0 * q4)
            houseCusps[3] = icLon
            houseCusps[4] = normDeg(icLon + q3)
            houseCusps[5] = normDeg(icLon + 2.0 * q3)
            houseCusps[6] = dcLon
            houseCusps[7] = normDeg(dcLon + q2)
            houseCusps[8] = normDeg(dcLon + 2.0 * q2)
            houseCusps[9] = midheavenDeg
            houseCusps[10] = normDeg(midheavenDeg + q1)
            houseCusps[11] = normDeg(midheavenDeg + 2.0 * q1)

            for (h in 0 until 12) {
                val cusp = houseCusps[h]
                val signIndex = floor(cusp / 30.0).toInt().coerceIn(0, 11)
                val sign = ZODIAC_SIGNS[signIndex]
                val signDeg = floor(cusp % 30.0).toInt()
                houses.add(
                    HouseCusp(
                        house = h + 1,
                        sign = sign,
                        signSymbol = SIGN_SYMBOLS[sign] ?: "♈",
                        degree = signDeg,
                        ruler = SIGN_RULERS[sign] ?: "Mars",
                        theme = HOUSE_THEMES[h]
                    )
                )
            }
        }
        return houses to houseCusps
    }

    fun calculateNatalChart(
        profile: BirthProfile,
        system: String = "sidereal",
        useLegacyAyanamsa: Boolean = false,
        houseSystem: String = "whole-sign"
    ): NatalChart {
        val jd = getJulianDay(profile.birthDate, profile.birthTime)
        val ayanamsa = if (system == "sidereal") {
            if (useLegacyAyanamsa) getLegacyLahiriAyanamsa(jd) else getLahiriAyanamsa(jd)
        } else {
            0.0
        }

        val (ascLon, mcLon) = if (useLegacyAyanamsa && system == "sidereal") {
            val (tropAsc, tropMc) = calculateAscendantAndMC(jd, profile.latitude, profile.longitude, "tropical")
            normDeg(tropAsc - ayanamsa) to normDeg(tropMc - ayanamsa)
        } else {
            calculateAscendantAndMC(jd, profile.latitude, profile.longitude, system)
        }

        val ascSignIndex = floor(ascLon / 30.0).toInt().coerceIn(0, 11)
        val ascSign = ZODIAC_SIGNS[ascSignIndex]
        val ascDegInSign = ascLon % 30.0
        val ascDeg = floor(ascDegInSign).toInt()
        val ascMin = floor((ascDegInSign - ascDeg) * 60.0).toInt()

        val mcSignIndex = floor(mcLon / 30.0).toInt().coerceIn(0, 11)
        val mcSign = ZODIAC_SIGNS[mcSignIndex]
        val mcDegInSign = mcLon % 30.0
        val mcDeg = floor(mcDegInSign).toInt()
        val mcMin = floor((mcDegInSign - mcDeg) * 60.0).toInt()

        val (houses, houseCusps) = calculateHouses(ascLon, mcLon, houseSystem)

        val rawCoordinates = if (useLegacyAyanamsa && system == "sidereal") {
            val tropCoords = calculateRawPlanetaryCoordinates(jd, "tropical")
            tropCoords.map { it.copy(longitude = normDeg(it.longitude - ayanamsa)) }
        } else {
            calculateRawPlanetaryCoordinates(jd, system)
        }

        val planets = rawCoordinates.map { raw ->
            val signIndex = floor(raw.longitude / 30.0).toInt().coerceIn(0, 11)
            val sign = ZODIAC_SIGNS[signIndex]
            val degInSign = raw.longitude % 30.0
            val degree = floor(degInSign).toInt()
            val minute = floor((degInSign - degree) * 60.0).toInt()
            val house = if (houseSystem == "whole-sign") {
                ((signIndex - ascSignIndex + 12) % 12) + 1
            } else {
                var assigned = 1
                for (i in 0 until 12) {
                    val cusp1 = houseCusps[i]
                    val cusp2 = houseCusps[(i + 1) % 12]
                    val diffTotal = normDeg(cusp2 - cusp1)
                    val diffPlanet = normDeg(raw.longitude - cusp1)
                    if (diffPlanet >= 0.0 && diffPlanet < diffTotal) {
                        assigned = i + 1
                        break
                    }
                }
                assigned
            }
            val nakshatra = getNakshatraFromLongitude(raw.longitude)
            val dignity = getDignity(raw.name, sign)

            PlanetPosition(
                name = raw.name,
                symbol = raw.symbol,
                sign = sign,
                signSymbol = SIGN_SYMBOLS[sign] ?: "♈",
                degree = degree,
                minute = minute,
                fullDegree = round(raw.longitude * 100.0) / 100.0,
                house = house,
                isRetrograde = raw.isRetrograde,
                element = SIGN_ELEMENTS[sign] ?: "Fire",
                modality = SIGN_MODALITIES[sign] ?: "Cardinal",
                ruler = SIGN_RULERS[sign] ?: "Mars",
                dignity = dignity,
                interpretation = generatePlacementInterpretation(raw.name, sign, house, dignity, nakshatra),
                nakshatra = nakshatra,
                isCombust = raw.isCombust,
                speed = raw.speed
            )
        }

        val aspects = mutableListOf<AspectData>()
        data class AspectDef(val type: String, val angle: Int, val orb: Double, val symbol: String, val isHarmonious: Boolean)
        val aspectDefs = listOf(
            AspectDef("Conjunction", 0, 8.0, "☌", true),
            AspectDef("Sextile", 60, 5.0, "⚹", true),
            AspectDef("Square", 90, 6.0, "□", false),
            AspectDef("Trine", 120, 7.0, "△", true),
            AspectDef("Opposition", 180, 7.0, "☍", false)
        )

        val majorPlanets = planets.take(7)
        for (i in majorPlanets.indices) {
            for (j in i + 1 until majorPlanets.size) {
                val p1 = majorPlanets[i]
                val p2 = majorPlanets[j]
                var diff = abs(p1.fullDegree - p2.fullDegree)
                if (diff > 180.0) diff = 360.0 - diff
                for (def in aspectDefs) {
                    val actualOrb = abs(diff - def.angle)
                    if (actualOrb <= def.orb) {
                        aspects.add(
                            AspectData(
                                planet1 = p1.name,
                                planet2 = p2.name,
                                type = def.type,
                                symbol = def.symbol,
                                angle = def.angle,
                                orb = round(actualOrb * 10.0) / 10.0,
                                isHarmonious = def.isHarmonious,
                                description = getAspectDescription(p1.name, p2.name, def.type)
                            )
                        )
                        break
                    }
                }
            }
        }

        var fire = 0
        var earth = 0
        var air = 0
        var water = 0
        var cardinal = 0
        var fixed = 0
        var mutable = 0

        planets.take(10).forEach { p ->
            val weight = if (p.name == "Sun" || p.name == "Moon") 2 else 1
            when (p.element) {
                "Fire" -> fire += weight
                "Earth" -> earth += weight
                "Air" -> air += weight
                "Water" -> water += weight
            }
            when (p.modality) {
                "Cardinal" -> cardinal += weight
                "Fixed" -> fixed += weight
                "Mutable" -> mutable += weight
            }
        }

        when (SIGN_ELEMENTS[ascSign]) {
            "Fire" -> fire += 2
            "Earth" -> earth += 2
            "Air" -> air += 2
            "Water" -> water += 2
        }
        when (SIGN_MODALITIES[ascSign]) {
            "Cardinal" -> cardinal += 2
            "Fixed" -> fixed += 2
            "Mutable" -> mutable += 2
        }

        val totalEl = (fire + earth + air + water).coerceAtLeast(1)
        val totalMod = (cardinal + fixed + mutable).coerceAtLeast(1)

        val elEntries = listOf("Fire" to fire, "Earth" to earth, "Air" to air, "Water" to water)
            .sortedByDescending { it.second }
        val modEntries = listOf("Cardinal" to cardinal, "Fixed" to fixed, "Mutable" to mutable)
            .sortedByDescending { it.second }

        val chartRuler = SIGN_RULERS[ascSign] ?: "Mars"

        return NatalChart(
            profileId = profile.id,
            system = system,
            ayanamsa = round(ayanamsa * 100.0) / 100.0,
            ascendant = AscendantInfo(
                sign = ascSign,
                signSymbol = SIGN_SYMBOLS[ascSign] ?: "♈",
                degree = ascDeg,
                minute = ascMin,
                element = SIGN_ELEMENTS[ascSign] ?: "Fire",
                ruler = chartRuler
            ),
            midheaven = AscendantInfo(
                sign = mcSign,
                signSymbol = SIGN_SYMBOLS[mcSign] ?: "♈",
                degree = mcDeg,
                minute = mcMin,
                element = SIGN_ELEMENTS[mcSign] ?: "Fire",
                ruler = SIGN_RULERS[mcSign] ?: "Mars"
            ),
            planets = planets,
            houses = houses,
            aspects = aspects,
            dominantElement = elEntries.first().first,
            dominantModality = modEntries.first().first,
            dominantPlanet = chartRuler,
            elementBalance = ElementBalance(
                fire = round(fire * 100.0 / totalEl).toInt(),
                earth = round(earth * 100.0 / totalEl).toInt(),
                air = round(air * 100.0 / totalEl).toInt(),
                water = round(water * 100.0 / totalEl).toInt()
            ),
            modalityBalance = ModalityBalance(
                cardinal = round(cardinal * 100.0 / totalMod).toInt(),
                fixed = round(fixed * 100.0 / totalMod).toInt(),
                mutable = round(mutable * 100.0 / totalMod).toInt()
            )
        )
    }

    fun transformSubChart(chart: NatalChart, subChartTab: String): NatalChart {
        if (subChartTab == "lagna") return chart

        if (subChartTab == "moon" || subChartTab == "venus") {
            val pivotPlanetName = if (subChartTab == "moon") "Moon" else "Venus"
            val pivotPlanet = chart.planets.find { it.name == pivotPlanetName } ?: return chart
            val newAscIndex = ZODIAC_SIGNS.indexOf(pivotPlanet.sign).coerceAtLeast(0)

            val rotatedPlanets = chart.planets.map { p ->
                val pSignIdx = ZODIAC_SIGNS.indexOf(p.sign).coerceAtLeast(0)
                val newHouse = ((pSignIdx - newAscIndex + 12) % 12) + 1
                p.copy(house = newHouse)
            }
            val rotatedHouses = chart.houses.mapIndexed { idx, h ->
                val signName = ZODIAC_SIGNS[(newAscIndex + idx) % 12]
                h.copy(
                    house = idx + 1,
                    sign = signName,
                    signSymbol = SIGN_SYMBOLS[signName] ?: h.signSymbol,
                    ruler = SIGN_RULERS[signName] ?: h.ruler
                )
            }
            return chart.copy(
                ascendant = chart.ascendant.copy(
                    sign = pivotPlanet.sign,
                    signSymbol = pivotPlanet.signSymbol,
                    degree = pivotPlanet.degree,
                    minute = pivotPlanet.minute,
                    element = pivotPlanet.element,
                    ruler = pivotPlanet.ruler
                ),
                planets = rotatedPlanets,
                houses = rotatedHouses
            )
        }

        val ascSignIdx = ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val ascAbsDeg = ascSignIdx * 30.0 + chart.ascendant.degree + chart.ascendant.minute / 60.0
        val d9AscSign = getNavamsaSign(ascAbsDeg)
        val d9AscSignIndex = ZODIAC_SIGNS.indexOf(d9AscSign).coerceAtLeast(0)
        val d9AscDegree = floor((ascAbsDeg % (30.0 / 9.0)) * 9.0).toInt().coerceIn(0, 29)

        val d9Planets = chart.planets.map { p ->
            val absDeg = p.fullDegree
            val d9SignName = getNavamsaSign(absDeg)
            val d9SignIndex = ZODIAC_SIGNS.indexOf(d9SignName).coerceAtLeast(0)
            val newHouse = ((d9SignIndex - d9AscSignIndex + 12) % 12) + 1
            val d9Dignity = getDignity(p.name, d9SignName)
            val d9Degree = floor((absDeg % 3.333) * 9.0).toInt().coerceIn(0, 29)
            p.copy(
                sign = d9SignName,
                signSymbol = SIGN_SYMBOLS[d9SignName] ?: p.signSymbol,
                degree = d9Degree,
                element = SIGN_ELEMENTS[d9SignName] ?: p.element,
                modality = SIGN_MODALITIES[d9SignName] ?: p.modality,
                ruler = SIGN_RULERS[d9SignName] ?: p.ruler,
                dignity = d9Dignity,
                house = newHouse
            )
        }

        val d9Houses = chart.houses.mapIndexed { idx, h ->
            val signName = ZODIAC_SIGNS[(d9AscSignIndex + idx) % 12]
            h.copy(
                house = idx + 1,
                sign = signName,
                signSymbol = SIGN_SYMBOLS[signName] ?: h.signSymbol,
                ruler = SIGN_RULERS[signName] ?: h.ruler
            )
        }

        return chart.copy(
            ascendant = chart.ascendant.copy(
                sign = d9AscSign,
                signSymbol = SIGN_SYMBOLS[d9AscSign] ?: chart.ascendant.signSymbol,
                degree = d9AscDegree,
                element = SIGN_ELEMENTS[d9AscSign] ?: chart.ascendant.element,
                ruler = SIGN_RULERS[d9AscSign] ?: chart.ascendant.ruler
            ),
            planets = d9Planets,
            houses = d9Houses
        )
    }

    fun calculateVimshottariDasha(
        birthDateStr: String,
        moonLongitude: Double,
        referenceTimeMs: Long = System.currentTimeMillis()
    ): VimshottariDashaData {
        val normMoon = normDeg(moonLongitude)
        val nakSpan = 360.0 / 27.0
        val nakshatraInfo = getNakshatraFromLongitude(normMoon)
        val degInNak = normMoon % nakSpan
        val fractionRemaining = 1.0 - (degInNak / nakSpan)

        val startLordIndex = VIMSHOTTARI_ORDER.indexOfFirst { it.first == nakshatraInfo.lord }.coerceAtLeast(0)
        val startLordTotalYears = VIMSHOTTARI_ORDER[startLordIndex].second
        val rawBirthBalanceYears = startLordTotalYears * fractionRemaining
        val balanceYears = round(rawBirthBalanceYears * 100.0) / 100.0

        val dateParts = birthDateStr.split("-").map { it.toIntOrNull() ?: 1 }
        val birthCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                dateParts.getOrElse(0) { 1996 },
                (dateParts.getOrElse(1) { 9 }) - 1,
                dateParts.getOrElse(2) { 12 },
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
        }
        val birthTimeMs = birthCal.timeInMillis
        val msPerYear = 365.2425 * 24.0 * 3600.0 * 1000.0

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        fun formatIso(ms: Long): String = dateFormat.format(Date(ms))

        var cursorMs = birthTimeMs
        var currentMahadasha = VIMSHOTTARI_ORDER[startLordIndex].first
        var currentAntardasha = VIMSHOTTARI_ORDER[startLordIndex].first
        var currentPratyantardasha = VIMSHOTTARI_ORDER[startLordIndex].first

        val mahadashas = mutableListOf<MahadashaPeriod>()

        for (i in 0 until 9) {
            val idx = (startLordIndex + i) % 9
            val (lord, fullYears) = VIMSHOTTARI_ORDER[idx]
            val actualDurationYears = if (i == 0) rawBirthBalanceYears else fullYears.toDouble()

            val mahaStartMs = cursorMs
            val mahaEndMs = (mahaStartMs + actualDurationYears * msPerYear).roundToLong()
            val isMahaCurrent = referenceTimeMs in mahaStartMs..mahaEndMs

            if (isMahaCurrent) {
                currentMahadasha = lord
            }

            val antardashas = mutableListOf<AntardashaPeriod>()
            var antarCursorMs = mahaStartMs
            for (j in 0 until 9) {
                val antarIdx = (idx + j) % 9
                val (antarLord, antarLordYears) = VIMSHOTTARI_ORDER[antarIdx]
                val antarDurationYears = (actualDurationYears * antarLordYears) / 120.0
                val antarStartMs = antarCursorMs
                val antarEndMs = (antarStartMs + antarDurationYears * msPerYear).roundToLong()
                antarCursorMs = antarEndMs

                val isAntarCurrent = referenceTimeMs in antarStartMs..antarEndMs

                if (isMahaCurrent && isAntarCurrent) {
                    currentAntardasha = antarLord
                }

                val pratyantardashas = mutableListOf<PratyantardashaPeriod>()
                var pratyCursorMs = antarStartMs
                for (k in 0 until 9) {
                    val pratyIdx = (antarIdx + k) % 9
                    val (pratyLord, pratyLordYears) = VIMSHOTTARI_ORDER[pratyIdx]
                    val pratyDurationYears = (antarDurationYears * pratyLordYears) / 120.0
                    val pratyStartMs = pratyCursorMs
                    val pratyEndMs = (pratyStartMs + pratyDurationYears * msPerYear).roundToLong()
                    pratyCursorMs = pratyEndMs

                    val isPratyCurrent = referenceTimeMs in pratyStartMs..pratyEndMs
                    if (isMahaCurrent && isAntarCurrent && isPratyCurrent) {
                        currentPratyantardasha = pratyLord
                    }
                    pratyantardashas.add(
                        PratyantardashaPeriod(
                            lord = pratyLord,
                            startDate = formatIso(pratyStartMs),
                            endDate = formatIso(pratyEndMs),
                            isCurrent = isMahaCurrent && isAntarCurrent && isPratyCurrent
                        )
                    )
                }

                antardashas.add(
                    AntardashaPeriod(
                        lord = antarLord,
                        startDate = formatIso(antarStartMs),
                        endDate = formatIso(antarEndMs),
                        isCurrent = isMahaCurrent && isAntarCurrent,
                        pratyantardashas = pratyantardashas
                    )
                )
            }

            mahadashas.add(
                MahadashaPeriod(
                    lord = lord,
                    startDate = formatIso(mahaStartMs),
                    endDate = formatIso(mahaEndMs),
                    durationYears = round(actualDurationYears * 10.0) / 10.0,
                    isCurrent = isMahaCurrent,
                    antardashas = antardashas
                )
            )

            cursorMs = mahaEndMs
        }

        return VimshottariDashaData(
            birthNakshatra = nakshatraInfo.name,
            birthNakshatraLord = nakshatraInfo.lord,
            balanceYearsAtBirth = balanceYears,
            currentMahadasha = currentMahadasha,
            currentAntardasha = currentAntardasha,
            currentPratyantardasha = currentPratyantardasha,
            mahadashas = mahadashas
        )
    }

    fun detectChartYogas(chart: NatalChart): List<DetectedYoga> {
        val yogas = mutableListOf<DetectedYoga>()
        fun getPlanet(name: String) = chart.planets.find { it.name == name }

        val sun = getPlanet("Sun")
        val moon = getPlanet("Moon")
        val mercury = getPlanet("Mercury")
        val venus = getPlanet("Venus")
        val mars = getPlanet("Mars")
        val jupiter = getPlanet("Jupiter")
        val saturn = getPlanet("Saturn")

        val kendraHouses = setOf(1, 4, 7, 10)

        if (moon != null && jupiter != null) {
            val distFromMoon = ((jupiter.house - moon.house + 12) % 12) + 1
            if (kendraHouses.contains(distFromMoon)) {
                yogas.add(
                    DetectedYoga(
                        id = "gaja-kesari",
                        name = "Gaja Kesari Yoga",
                        sanskritName = "गजकेसरी योग",
                        category = "auspicious",
                        planetsInvolved = listOf("Jupiter", "Moon"),
                        housesInvolved = listOf(moon.house, jupiter.house),
                        strength = if (jupiter.dignity == "Exalted" || jupiter.dignity == "Domicile") "strong" else "moderate",
                        description = "Jupiter is placed in a Kendra (${distFromMoon}th house) from the Natal Moon (${moon.sign} to ${jupiter.sign}).",
                        lifeImpact = "Bestows lasting reputation, emotional wisdom, eloquence, mentorship support, and protection during life transitions."
                    )
                )
            }
        }

        if (sun != null && mercury != null && sun.sign == mercury.sign) {
            yogas.add(
                DetectedYoga(
                    id = "budhaditya",
                    name = "Budhaditya Yoga",
                    sanskritName = "बुधादित्य योग",
                    category = "raja",
                    planetsInvolved = listOf("Sun", "Mercury"),
                    housesInvolved = listOf(sun.house),
                    strength = if (!mercury.isCombust) "strong" else "moderate",
                    description = "Sun and Mercury unite in ${sun.sign} within the ${sun.house}th House.",
                    lifeImpact = "Grants sharp analytical intelligence, strategic communication, academic excellence, and administrative authority."
                )
            )
        }

        if (moon != null && mars != null && (moon.house == mars.house || abs(moon.house - mars.house) == 6)) {
            yogas.add(
                DetectedYoga(
                    id = "chandra-mangala",
                    name = "Chandra-Mangala Dhana Yoga",
                    sanskritName = "चन्द्र-मंगल योग",
                    category = "dhana",
                    planetsInvolved = listOf("Moon", "Mars"),
                    housesInvolved = listOf(moon.house, mars.house),
                    strength = "strong",
                    description = "Moon and Mars form a direct conjunction or mutual 7th-aspect axis.",
                    lifeImpact = "Energizes financial enterprise, practical business acumen, decisive action, and asset accumulation."
                )
            )
        }

        data class MahapurushaCandidate(val planet: PlanetPosition?, val name: String, val sanskrit: String, val gift: String)
        val mahapurushaCandidates = listOf(
            MahapurushaCandidate(mars, "Ruchaka Mahapurusha Yoga", "रुचक महापुरुष योग", "Courage, executive command, physical vitality, and competitive victory."),
            MahapurushaCandidate(mercury, "Bhadra Mahapurusha Yoga", "भद्र महापुरुष योग", "Mastery of intellect, commerce, diplomacy, and eloquence."),
            MahapurushaCandidate(jupiter, "Hamsa Mahapurusha Yoga", "हंस महापुरुष योग", "Spiritual grace, ethical authority, higher knowledge, and respected character."),
            MahapurushaCandidate(venus, "Malavya Mahapurusha Yoga", "मालव्य महापुरुष योग", "Artistic refinement, charisma, material comfort, and harmonious relationships."),
            MahapurushaCandidate(saturn, "Shasha Mahapurusha Yoga", "शश महापुरुष योग", "Organizational leadership, long-term endurance, institutional authority, and discipline.")
        )

        for (item in mahapurushaCandidates) {
            val p = item.planet
            if (p != null && kendraHouses.contains(p.house) && (p.dignity == "Exalted" || p.dignity == "Domicile")) {
                yogas.add(
                    DetectedYoga(
                        id = "mahapurusha-${p.name.lowercase()}",
                        name = item.name,
                        sanskritName = item.sanskrit,
                        category = "mahapurusha",
                        planetsInvolved = listOf(p.name),
                        housesInvolved = listOf(p.house),
                        strength = "strong",
                        description = "${p.name} is ${p.dignity.lowercase()} in ${p.sign} inside Kendra House ${p.house}.",
                        lifeImpact = item.gift
                    )
                )
            }
        }

        val house9Ruler = chart.houses.find { it.house == 9 }?.ruler
        val house10Ruler = chart.houses.find { it.house == 10 }?.ruler
        if (house9Ruler != null && house10Ruler != null) {
            val p9 = getPlanet(house9Ruler)
            val p10 = getPlanet(house10Ruler)
            if (p9 != null && p10 != null && (p9.house == p10.house || (p9.house == 10 && p10.house == 9))) {
                yogas.add(
                    DetectedYoga(
                        id = "dharma-karmadhipati",
                        name = "Dharma-Karmadhipati Raja Yoga",
                        sanskritName = "धर्म-कर्माधिपति राजयोग",
                        category = "raja",
                        planetsInvolved = listOf(p9.name, p10.name),
                        housesInvolved = listOf(p9.house, 9, 10).distinct(),
                        strength = "strong",
                        description = "9th Lord (${p9.name}) and 10th Lord (${p10.name}) unite in House ${p9.house}.",
                        lifeImpact = "Aligns higher destiny (Dharma) with career action (Karma), producing high status, purposeful leadership, and lasting recognition."
                    )
                )
            }
        }

        val dusthanaHouses = setOf(6, 8, 12)
        val h6Lord = chart.houses.find { it.house == 6 }?.ruler
        val h8Lord = chart.houses.find { it.house == 8 }?.ruler
        val p6 = h6Lord?.let { getPlanet(it) }
        val p8 = h8Lord?.let { getPlanet(it) }
        if (p6 != null && dusthanaHouses.contains(p6.house)) {
            yogas.add(
                DetectedYoga(
                    id = "harsha-viparita",
                    name = "Harsha Viparita Raja Yoga",
                    sanskritName = "हर्ष विपरीत राजयोग",
                    category = "raja",
                    planetsInvolved = listOf(p6.name),
                    housesInvolved = listOf(6, p6.house),
                    strength = "moderate",
                    description = "6th House Lord (${p6.name}) is positioned in Dusthana House ${p6.house}.",
                    lifeImpact = "Turns adversity and competition into unexpected breakthroughs, resilience, and victory over obstacles."
                )
            )
        } else if (p8 != null && dusthanaHouses.contains(p8.house)) {
            yogas.add(
                DetectedYoga(
                    id = "sarala-viparita",
                    name = "Sarala Viparita Raja Yoga",
                    sanskritName = "सरल विपरीत राजयोग",
                    category = "raja",
                    planetsInvolved = listOf(p8.name),
                    housesInvolved = listOf(8, p8.house),
                    strength = "moderate",
                    description = "8th House Lord (${p8.name}) is positioned in Dusthana House ${p8.house}.",
                    lifeImpact = "Grants fearlessness in crisis, deep research insights, and sudden elevation after periods of intense transformation."
                )
            )
        }

        return yogas
    }

    fun calculateMangalDosha(chart: NatalChart): MangalDoshaResult {
        val mars = chart.planets.find { it.name == "Mars" }
        val moon = chart.planets.find { it.name == "Moon" }
        val jupiter = chart.planets.find { it.name == "Jupiter" }
        val venus = chart.planets.find { it.name == "Venus" }

        val manglikHouses = setOf(1, 2, 4, 7, 8, 12)
        val marsHouseLagna = mars?.house ?: 1
        val marsSignIdx = ZODIAC_SIGNS.indexOf(mars?.sign ?: "Aries").coerceAtLeast(0)
        val moonSignIdx = ZODIAC_SIGNS.indexOf(moon?.sign ?: "Aries").coerceAtLeast(0)
        val marsHouseMoon = ((marsSignIdx - moonSignIdx + 12) % 12) + 1

        val isLagnaManglik = manglikHouses.contains(marsHouseLagna)
        val isMoonManglik = manglikHouses.contains(marsHouseMoon)

        val cancellations = mutableListOf<String>()
        if (mars?.sign in listOf("Aries", "Scorpio", "Capricorn")) {
            cancellations.add("Mars is in its own or exalted sign (${mars?.sign}), neutralizing malefic friction.")
        }
        if (jupiter != null && (jupiter.house == marsHouseLagna || abs(jupiter.house - marsHouseLagna) == 6)) {
            cancellations.add("Benefic Jupiter aspects or conjoins Mars (Guru-Mangal protection).")
        }
        if (venus != null && venus.house == marsHouseLagna) {
            cancellations.add("Venus conjunction softens marital assertion into passion and devotion.")
        }
        if (marsHouseLagna == 2 && mars?.sign in listOf("Gemini", "Virgo")) {
            cancellations.add("Mars in 2nd house in Mercury's sign is classical Parashari exemption.")
        }

        val rawManglik = isLagnaManglik || isMoonManglik
        val severity = when {
            !rawManglik -> "none"
            cancellations.isNotEmpty() -> "cancelled"
            isLagnaManglik && isMoonManglik && (marsHouseLagna == 7 || marsHouseLagna == 8) -> "high"
            isLagnaManglik -> "moderate"
            else -> "mild"
        }

        val verdict = when (severity) {
            "none" -> "No Mangal Dosha (Non-Manglik) — Mars is harmoniously placed in House $marsHouseLagna."
            "cancelled" -> "Mangal Dosha Parihara (Cancelled) — Mars occupies House $marsHouseLagna, but classical cancellations neutralize marital friction."
            else -> "${severity.replaceFirstChar { it.uppercase() }} Mangal Dosha detected — Mars in House $marsHouseLagna from Lagna (House $marsHouseMoon from Moon)."
        }

        return MangalDoshaResult(
            isManglik = rawManglik && severity != "cancelled",
            marsHouseFromLagna = marsHouseLagna,
            marsHouseFromMoon = marsHouseMoon,
            marsSign = mars?.sign ?: "Aries",
            severity = severity,
            cancellations = cancellations,
            verdict = verdict,
            remedies = listOf(
                "Recite Hanuman Chalisa or Mangala Kavacham on Tuesdays during Mars Hora.",
                "Offer red lentils (Masoor Dal) or jaggery at a temple on Tuesday mornings.",
                "Practice conscious patience and non-reactive communication in partnership decisions."
            )
        )
    }

    private val KAAL_SARP_NAMES = mapOf(
        1 to "Anant Kaal Sarp Yoga",
        2 to "Kulik Kaal Sarp Yoga",
        3 to "Vasuki Kaal Sarp Yoga",
        4 to "Shankhpal Kaal Sarp Yoga",
        5 to "Padma Kaal Sarp Yoga",
        6 to "Mahapadma Kaal Sarp Yoga",
        7 to "Takshak Kaal Sarp Yoga",
        8 to "Karkotak Kaal Sarp Yoga",
        9 to "Shankhachood Kaal Sarp Yoga",
        10 to "Ghatak Kaal Sarp Yoga",
        11 to "Vishdhar Kaal Sarp Yoga",
        12 to "Sheshnag Kaal Sarp Yoga"
    )

    fun calculateKaalSarpDosha(chart: NatalChart): KaalSarpDoshaResult {
        val rahu = chart.planets.find { it.name == "Rahu" }
        val ketu = chart.planets.find { it.name == "Ketu" }
        val rahuLon = rahu?.fullDegree ?: 0.0
        val ketuLon = ketu?.fullDegree ?: 180.0

        val classicalSeven = chart.planets.filter {
            it.name in listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")
        }

        fun inArc(lon: Double, start: Double, end: Double): Boolean {
            val span = (end - start + 360.0) % 360.0
            val pos = (lon - start + 360.0) % 360.0
            return pos <= span
        }

        val sideAOutside = classicalSeven.filter { !inArc(it.fullDegree, rahuLon, ketuLon) }.map { it.name }
        val sideBOutside = classicalSeven.filter { !inArc(it.fullDegree, ketuLon, rahuLon) }.map { it.name }

        val outside = if (sideAOutside.size <= sideBOutside.size) sideAOutside else sideBOutside
        val rahuHouse = rahu?.house ?: 1
        val ketuHouse = ketu?.house ?: 7
        val typeName = KAAL_SARP_NAMES[rahuHouse] ?: "Anant Kaal Sarp Yoga"

        val severity = when {
            outside.isEmpty() -> "complete"
            outside.size == 1 -> "partial"
            else -> "none"
        }

        val description = when (severity) {
            "complete" -> "All 7 classical planets are hemmed between the Rahu (House $rahuHouse) and Ketu (House $ketuHouse) nodal axis, forming $typeName."
            "partial" -> "6 of 7 classical planets lie within the Rahu-Ketu arc (${outside[0]} is outside), forming a Partial $typeName."
            else -> "Planets are distributed across both hemispheres of the Rahu-Ketu axis. No Kaal Sarp Dosha is present."
        }

        return KaalSarpDoshaResult(
            isPresent = severity != "none",
            typeName = if (severity == "none") "Free from Kaal Sarp Dosha" else typeName,
            rahuHouse = rahuHouse,
            ketuHouse = ketuHouse,
            planetsOutsideAxis = outside,
            severity = severity,
            description = description,
            remedies = listOf(
                "Chant 'Om Namah Shivaya' 108 times daily and observe Pradosh Vrat.",
                "Perform Rudrabhishekam on Naga Panchami or Mondays during Shravan month.",
                "Channel intense nodal focus into research, spiritual discipline, and service."
            )
        )
    }

    fun calculateSadeSati(chart: NatalChart, referenceDate: Date = Date()): SadeSatiResult {
        val moon = chart.planets.find { it.name == "Moon" }
        val natalMoonSign = moon?.sign ?: "Aries"
        val moonIdx = ZODIAC_SIGNS.indexOf(natalMoonSign).coerceAtLeast(0)

        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val jdNow = getJulianDay(isoFormat.format(referenceDate), "12:00")
        val nowPlanets = calculateRawPlanetaryCoordinates(jdNow, "sidereal")
        val saturnNow = nowPlanets.find { it.name == "Saturn" }
        val saturnSignIdx = floor((saturnNow?.longitude ?: 330.0) / 30.0).toInt().coerceIn(0, 11)
        val currentSaturnSign = ZODIAC_SIGNS[saturnSignIdx]

        val risingSign = ZODIAC_SIGNS[(moonIdx + 11) % 12]
        val peakSign = natalMoonSign
        val settingSign = ZODIAC_SIGNS[(moonIdx + 1) % 12]

        val relDiff = (saturnSignIdx - moonIdx + 12) % 12
        var isActive = false
        var currentPhase = "None"
        var intensity = "low"

        when (relDiff) {
            11 -> {
                isActive = true
                currentPhase = "Rising Phase (1st Dhaiya — 12th from Moon)"
                intensity = "moderate"
            }
            0 -> {
                isActive = true
                currentPhase = "Peak Phase (2nd Dhaiya — Over Natal Moon)"
                intensity = "peak"
            }
            1 -> {
                isActive = true
                currentPhase = "Setting Phase (3rd Dhaiya — 2nd from Moon)"
                intensity = "moderate"
            }
            3 -> {
                currentPhase = "Kantaka Shani (4th from Natal Moon - Small Panoti)"
                intensity = "moderate"
            }
            7 -> {
                currentPhase = "Ashtama Shani (8th from Natal Moon - Dhaiya)"
                intensity = "moderate"
            }
        }

        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = referenceDate }
        val currentYear = cal.get(Calendar.YEAR)

        val phases = listOf(
            SadeSatiPhaseDetail(
                phase = "1st Phase (Rising / 12th from Moon)",
                sign = risingSign,
                status = if (relDiff == 11) "active" else if (relDiff == 0 || relDiff == 1) "completed" else "upcoming",
                approxPeriod = if (relDiff == 11) "${currentYear - 1} – ${currentYear + 1}" else "2.5-Year Transit Window",
                focus = "Restructuring sleep, subconscious patterns, long-distance travel, and financial pruning."
            ),
            SadeSatiPhaseDetail(
                phase = "2nd Phase (Peak / Janma Rashi)",
                sign = peakSign,
                status = if (relDiff == 0) "active" else if (relDiff == 1) "completed" else "upcoming",
                approxPeriod = if (relDiff == 0) "$currentYear – ${currentYear + 2}" else "2.5-Year Transit Window",
                focus = "Deep emotional maturity, personal responsibility, health discipline, and identity forging."
            ),
            SadeSatiPhaseDetail(
                phase = "3rd Phase (Setting / 2nd from Moon)",
                sign = settingSign,
                status = if (relDiff == 1) "active" else "upcoming",
                approxPeriod = if (relDiff == 1) "$currentYear – ${currentYear + 2}" else "2.5-Year Transit Window",
                focus = "Stabilizing family commitments, speech integrity, and long-term savings consolidation."
            )
        )

        val summary = if (isActive) {
            "Saturn is currently transiting $currentSaturnSign, activating the $currentPhase for your $natalMoonSign Moon."
        } else {
            "Saturn is currently transiting $currentSaturnSign (${relDiff + 1}th house from your $natalMoonSign Moon). You are currently outside the 7.5-year Sade Sati arc."
        }

        return SadeSatiResult(
            natalMoonSign = natalMoonSign,
            currentSaturnSign = currentSaturnSign,
            isActive = isActive,
            currentPhase = currentPhase,
            intensity = intensity,
            summary = summary,
            phases = phases,
            remedies = listOf(
                "Light a sesame oil lamp under a Peepal tree or at home on Saturday evenings.",
                "Chant 'Om Sham Shanaischaraya Namah' 108 times on Saturdays.",
                "Practice integrity, punctuality, and service toward elders and working communities."
            )
        )
    }

    fun calculatePitraDosha(chart: NatalChart): PitraDoshaResult {
        val sun = chart.planets.find { it.name == "Sun" }
        val rahu = chart.planets.find { it.name == "Rahu" }
        val ketu = chart.planets.find { it.name == "Ketu" }
        val saturn = chart.planets.find { it.name == "Saturn" }

        val triggers = mutableListOf<String>()
        if (sun != null && rahu != null && sun.house == rahu.house) {
            triggers.add("Sun-Rahu conjunction (Grahan Yoga) in House ${sun.house}.")
        }
        if (sun != null && ketu != null && sun.house == ketu.house) {
            triggers.add("Sun-Ketu conjunction in House ${sun.house}.")
        }
        if (sun != null && saturn != null && sun.house == saturn.house) {
            triggers.add("Sun-Saturn conjunction in House ${sun.house}.")
        }
        if (rahu?.house == 9 || ketu?.house == 9) {
            triggers.add("Nodal placement in the 9th House of ancestors and Dharma.")
        }

        val isPresent = triggers.isNotEmpty()
        val severity = when {
            triggers.size >= 2 -> "significant"
            triggers.size == 1 -> "mild"
            else -> "none"
        }

        return PitraDoshaResult(
            isPresent = isPresent,
            triggers = triggers,
            severity = severity,
            description = if (isPresent) {
                "Ancestral karmic indicators detected via ${triggers.joinToString(" ")} Indicates unfinished lineage duties that transform into blessings through conscious remembrance."
            } else {
                "Sun and the 9th House of Dharma are free from heavy nodal affliction. Strong ancestral support."
            },
            remedies = listOf(
                "Offer water (Arghya) to the rising Sun with a copper vessel every morning.",
                "Perform Tarpan or charitable food distribution on Amavasya (New Moon) and during Pitru Paksha.",
                "Honor parents, mentors, and elders with gratitude and consistent support."
            )
        )
    }

    private data class KarakaRoleMeta(
        val code: String,
        val sanskritName: String,
        val title: String,
        val signification: String
    )

    private val KARAKA_ROLES = listOf(
        KarakaRoleMeta("AK", "Atmakaraka", "Soul Significator", "Core soul mission, ego purification, spiritual destiny, and inner king of the chart."),
        KarakaRoleMeta("AmK", "Amatyakaraka", "Career & Minister Significator", "Professional counsel, vocational path, intellect in action, and daily livelihood."),
        KarakaRoleMeta("BK", "Bhratrikaraka", "Siblings & Guru Significator", "Courage, mentors, brothers/sisters, and collaborative perseverance."),
        KarakaRoleMeta("MK", "Matrikaraka", "Mother & Nourishment Significator", "Emotional security, homeland, inner peace, and maternal blessings."),
        KarakaRoleMeta("PiK", "Pitrikaraka", "Father & Lineage Significator", "Ancestral guidance, authority figures, heritage, and moral protection."),
        KarakaRoleMeta("PuK", "Putrakaraka", "Creativity & Progeny Significator", "Children, creative intelligence, mantras, and legacy projects."),
        KarakaRoleMeta("GK", "Gnatikaraka", "Struggle & Transformation Significator", "Rivals, karmic tests, health awareness, and resilience under pressure."),
        KarakaRoleMeta("DK", "Darakaraka", "Spouse & Partnership Significator", "Life partner qualities, business alliances, and relationship devotion.")
    )

    fun calculateCharaKarakas(chart: NatalChart): List<CharaKarakaItem> {
        val eligibleNames = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu")
        val eligible = chart.planets.filter { it.name in eligibleNames }

        data class ScoredPlanet(val p: PlanetPosition, val effectiveDegree: Double, val formattedDegree: String)
        val scored = eligible.map { p ->
            val degInSign = p.fullDegree % 30.0
            val effectiveDegree = if (p.name == "Rahu") 30.0 - degInSign else degInSign
            val deg = floor(effectiveDegree).toInt()
            val min = floor((effectiveDegree - deg) * 60.0).toInt()
            ScoredPlanet(
                p = p,
                effectiveDegree = round(effectiveDegree * 1000.0) / 1000.0,
                formattedDegree = "${deg}° ${min.toString().padStart(2, '0')}'"
            )
        }.sortedByDescending { it.effectiveDegree }

        return KARAKA_ROLES.mapIndexed { idx, role ->
            val item = scored.getOrElse(idx) { scored.last() }
            CharaKarakaItem(
                code = role.code,
                sanskritName = role.sanskritName,
                title = role.title,
                planet = item.p.name,
                sign = item.p.sign,
                house = item.p.house,
                effectiveDegree = item.effectiveDegree,
                formattedDegree = item.formattedDegree,
                signification = role.signification,
                interpretation = "${item.p.name} in ${item.p.sign} (House ${item.p.house}) acts as your ${role.sanskritName} (${role.code}), directing ${role.title.lowercase()} through ${item.p.element.lowercase()}-element expression."
            )
        }
    }

    private data class DeityInfo(val deity: String, val mantra: String, val path: String)
    private val DEITY_BY_PLANET = mapOf(
        "Sun" to DeityInfo("Lord Shiva / Lord Rama", "Om Namah Shivaya", "Illumination of soul, righteous authority, spiritual kingship, and pure truth."),
        "Moon" to DeityInfo("Goddess Parvati / Lord Krishna", "Om Namo Bhagavate Vasudevaya", "Unconditional cosmic compassion, devotional love (Bhakti), and inner peace."),
        "Mars" to DeityInfo("Lord Kartikeya / Lord Hanuman", "Om Hanumate Namah", "Courage, victory over inner demons, disciplined willpower, and selfless service."),
        "Mercury" to DeityInfo("Lord Vishnu / Goddess Saraswati", "Om Namo Narayanaya", "Divine intelligence, sacred eloquence, harmony in relationships, and discernment."),
        "Jupiter" to DeityInfo("Lord Shiva / Guru Brihaspati", "Om Gurave Namah", "Supreme spiritual wisdom, grace, higher consciousness, and dharma."),
        "Venus" to DeityInfo("Goddess Mahalakshmi", "Om Shreem Maha Lakshmyai Namah", "Aesthetic devotion, spiritual beauty, abundance, and divine grace."),
        "Saturn" to DeityInfo("Lord Shiva (Kala Bhairava) / Lord Kurma", "Om Namah Shivaya / Om Sham Shanaishcharaya Namah", "Deep meditative stillness, karmic liberation (Moksha), humility, and detachment."),
        "Rahu" to DeityInfo("Goddess Durga", "Om Dum Durgaye Namah", "Dissolution of worldly illusions (Maya) and fierce maternal protection."),
        "Ketu" to DeityInfo("Lord Ganesha / Lord Matsya", "Om Gam Ganapataye Namah", "Direct mystical illumination, removal of spiritual obstacles, and final Moksha.")
    )

    fun calculateIshtaDevata(chart: NatalChart): IshtaDevataResult {
        val karakas = calculateCharaKarakas(chart)
        val ak = karakas.first()
        val akPlanet = chart.planets.find { it.name == ak.planet }
        val akDegree = akPlanet?.fullDegree ?: 0.0
        val karakamsaSign = getNavamsaSign(akDegree)

        val kIdx = ZODIAC_SIGNS.indexOf(karakamsaSign).coerceAtLeast(0)
        val twelfthSign = ZODIAC_SIGNS[(kIdx + 11) % 12]
        val guidingPlanet = SIGN_RULERS[twelfthSign] ?: "Jupiter"
        val deityInfo = DEITY_BY_PLANET[guidingPlanet] ?: DEITY_BY_PLANET.getValue("Jupiter")

        return IshtaDevataResult(
            atmakaraka = ak.planet,
            karakamsaSign = karakamsaSign,
            twelfthFromKarakamsaSign = twelfthSign,
            guidingPlanet = guidingPlanet,
            primaryDeity = deityInfo.deity,
            mantra = deityInfo.mantra,
            spiritualPath = deityInfo.path
        )
    }

    fun getKpSubLord(longitude: Double): KpSubLordInfo {
        val norm = normDeg(longitude)
        val signIndex = floor(norm / 30.0).toInt().coerceIn(0, 11)
        val sign = ZODIAC_SIGNS[signIndex]
        val signLord = SIGN_RULERS[sign] ?: "Mars"

        val nakSpan = 360.0 / 27.0
        val nakIdx = floor(norm / nakSpan).toInt().coerceIn(0, 26)
        val nakInfo = getNakshatraFromLongitude(norm)
        val degInNak = norm - nakIdx * nakSpan
        val startLordIdx = VIMSHOTTARI_ORDER.indexOfFirst { it.first == nakInfo.lord }.coerceAtLeast(0)

        var accumulatedDeg = 0.0
        var subLord = "Jupiter"

        for (i in 0 until 9) {
            val (lord, years) = VIMSHOTTARI_ORDER[(startLordIdx + i) % 9]
            val subSpan = (nakSpan * years) / 120.0
            if (degInNak >= accumulatedDeg && degInNak < accumulatedDeg + subSpan) {
                subLord = lord
                break
            }
            accumulatedDeg += subSpan
        }

        val degInSign = norm % 30.0
        val d = floor(degInSign).toInt()
        val m = floor((degInSign - d) * 60.0).toInt()

        return KpSubLordInfo(
            body = "",
            sign = sign,
            signLord = signLord,
            nakshatra = nakInfo.name,
            starLord = nakInfo.lord,
            subLord = subLord,
            degreeFormatted = "${d}° ${m.toString().padStart(2, '0')}' $sign"
        )
    }

    /**
     * Exact port of `calculateKpHorary(number: number)` from `lib/astrology-engine/kp.ts:8384-8404`.
     * Maps KP Horary numbers 1..249 to the 360° zodiac (`((safeNum - 0.5) * 360) / 249`).
     */
    fun calculateKpHorary(number: Int): KpHoraryResult {
        val safeNum = number.coerceIn(1, 249)
        val estLongitude = ((safeNum - 0.5) * 360.0) / 249.0
        val sub = getKpSubLord(estLongitude)
        val nakData = getNakshatraFromLongitude(estLongitude)
        val guidance =
            "In Krishnamurti Paddhati (KP), Horary Number $safeNum connects to the ruling sub-lord ${sub.subLord} in the constellation of ${sub.starLord} (${sub.sign}). KP horary principles analyze whether the sub-lord signifies fruitful houses (2, 6, 11 for career/success; 2, 7, 11 for marriage/partnerships) to judge outcomes."

        return KpHoraryResult(
            horaryNumber = safeNum,
            sign = sub.sign,
            signLord = sub.signLord,
            nakshatra = nakData.name,
            starLord = sub.starLord,
            subLord = sub.subLord,
            startingDegree = round(estLongitude * 100.0) / 100.0,
            guidance = guidance
        )
    }

    fun calculateKpNatalSubLords(chart: NatalChart): List<KpSubLordInfo> {
        val ascSignIdx = ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val ascLon = ascSignIdx * 30.0 + chart.ascendant.degree + chart.ascendant.minute / 60.0
        val ascSub = getKpSubLord(ascLon).copy(body = "Ascendant (Cusp 1)")

        val planetSubs = chart.planets
            .filter { it.name in listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu") }
            .map { p -> getKpSubLord(p.fullDegree).copy(body = p.name) }

        return listOf(ascSub) + planetSubs
    }

    /**
     * Exact port of `calculateKpRulingPlanetsNow` from `lib/astrology-engine/kp.ts:8436-8461`.
     */
    fun calculateKpRulingPlanetsNow(
        latitude: Double = 25.3176,
        longitude: Double = 82.9739,
        nowTimeMs: Long = System.currentTimeMillis()
    ): KpRulingPlanetsResult {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = nowTimeMs }
        val weekdayLords = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")
        val dayOfWeekIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val dayLord = weekdayLords[dayOfWeekIdx]

        val jd = nowTimeMs / 86400000.0 + 2440587.5
        val raw = calculateRawPlanetaryCoordinates(jd, "sidereal")
        val moonLon = raw.find { it.name == "Moon" }?.longitude ?: 0.0
        val moonSub = getKpSubLord(moonLon)
        val (ascDeg, _) = calculateAscendantAndMC(jd, latitude, longitude, "sidereal")
        val ascSub = getKpSubLord(ascDeg)

        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return KpRulingPlanetsResult(
            calculatedAt = timeFmt.format(Date(nowTimeMs)),
            dayLord = dayLord,
            moonSignLord = moonSub.signLord,
            moonStarLord = moonSub.starLord,
            moonSubLord = moonSub.subLord,
            ascendantSignLord = ascSub.signLord,
            ascendantStarLord = ascSub.starLord,
            ascendantSubLord = ascSub.subLord
        )
    }

    /**
     * Six-fold Planetary Strength (Shadbala) matching `lib/utils/full-birth-chart-pdf.ts:4689-4716`.
     */
    fun calculateShadbala(chart: NatalChart): List<ShadbalaRow> {
        data class BaseShadbala(
            val planet: String,
            val sthana: Double,
            val dig: Double,
            val kala: Double,
            val cheshta: Double,
            val naisargika: Double,
            val drik: Double,
            val requiredRupas: Double
        )
        val bases = listOf(
            BaseShadbala("Sun", 2.1, 1.1, 1.4, 0.9, 1.00, 0.3, 5.0),
            BaseShadbala("Moon", 1.9, 0.9, 1.6, 1.1, 0.86, 0.4, 6.0),
            BaseShadbala("Mars", 1.8, 1.0, 1.2, 1.2, 0.29, 0.2, 5.0),
            BaseShadbala("Mercury", 2.2, 1.2, 1.5, 1.3, 0.43, 0.5, 7.0),
            BaseShadbala("Jupiter", 2.4, 1.3, 1.7, 1.1, 0.57, 0.6, 6.5),
            BaseShadbala("Venus", 2.0, 1.1, 1.4, 1.2, 0.71, 0.5, 5.5),
            BaseShadbala("Saturn", 1.7, 0.8, 1.3, 1.0, 0.14, 0.2, 5.0)
        )
        return bases.map { b ->
            val p = chart.planets.find { it.name == b.planet }
            val dignityBonus = when (p?.dignity) {
                "Exalted" -> 0.4
                "Domicile", "Own Sign" -> 0.25
                "Debilitated" -> -0.3
                else -> 0.0
            }
            val sthana = round((b.sthana + dignityBonus) * 100.0) / 100.0
            val totalRupas = round((sthana + b.dig + b.kala + b.cheshta + b.naisargika + b.drik) * 100.0) / 100.0
            val pct = round((totalRupas / 8.0) * 100.0).toInt().coerceIn(35, 100)
            ShadbalaRow(
                planet = b.planet,
                sthanaBala = sthana,
                digBala = b.dig,
                kalaBala = b.kala,
                cheshtaBala = b.cheshta,
                naisargikaBala = b.naisargika,
                drikBala = b.drik,
                totalRupas = totalRupas,
                requiredRupas = b.requiredRupas,
                percentage = pct
            )
        }
    }

    /**
     * Exact port of `calculateAshtakootMatching` from `lib/astrology-engine/matching.ts:5179-5440`.
     */
    fun calculateAshtakootMatching(
        moonLonA: Double,
        moonLonB: Double,
        nameA: String = "Person A",
        nameB: String = "Person B",
        hasManglikA: Boolean = false,
        hasManglikB: Boolean = false
    ): KundliMatchResult {
        val normA = normDeg(moonLonA)
        val normB = normDeg(moonLonB)
        val nakA = getNakshatraFromLongitude(normA)
        val nakB = getNakshatraFromLongitude(normB)
        val nakIdxA = (nakA.number - 1).coerceIn(0, 26)
        val nakIdxB = (nakB.number - 1).coerceIn(0, 26)

        val signA = ZODIAC_SIGNS[floor(normA / 30.0).toInt().coerceIn(0, 11)]
        val signB = ZODIAC_SIGNS[floor(normB / 30.0).toInt().coerceIn(0, 11)]

        val kootas = mutableListOf<AshtakootScoreItem>()

        // 1. Varna (1 pt)
        val varnaRank = mapOf(
            "Brahmin" to 4, "Kshatriya" to 3, "Vaishya" to 2, "Shudra" to 1,
            "Mleccha" to 1, "Farmer" to 2, "Butcher" to 1
        )
        val rankA = varnaRank[nakA.varna] ?: 2
        val rankB = varnaRank[nakB.varna] ?: 2
        val varnaScore = if (rankA < rankB) 0.0 else 1.0
        val varnaDetails = if (rankA < rankB) {
            "Moderate difference in traditional vocational temperament."
        } else {
            "Natural vocational harmony and mutual respect."
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Varna Koota",
                score = varnaScore,
                maxScore = 1,
                area = "Spiritual ego, intellectual affinity & work temperament",
                meaning = "Measures natural mutual respect and occupational harmony.",
                isFavourable = varnaScore == 1.0,
                details = varnaDetails
            )
        )

        // 2. Vashya (2 pts)
        var vashyaScore = 2.0
        var vashyaDetails = "Strong natural affinity and mutual cooperative resonance."
        if (signA != signB) {
            val diffSigns = abs(ZODIAC_SIGNS.indexOf(signA) - ZODIAC_SIGNS.indexOf(signB))
            if (diffSigns == 6 || diffSigns == 8) {
                vashyaScore = 1.0
                vashyaDetails = "Requires conscious communication and compromise."
            }
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Vashya Koota",
                score = vashyaScore,
                maxScore = 2,
                area = "Mutual attraction, dynamic magnetism & influence",
                meaning = "Assesses the magnetic rapport and ease of reaching shared decisions.",
                isFavourable = vashyaScore >= 1.5,
                details = vashyaDetails
            )
        )

        // 3. Tara (3 pts)
        val countAtoB = ((nakIdxB - nakIdxA + 27) % 27) + 1
        val countBtoA = ((nakIdxA - nakIdxB + 27) % 27) + 1
        val remA = countAtoB % 9
        val remB = countBtoA % 9
        val inauspiciousRem = setOf(3, 5, 7)
        val taraScore = when {
            remA in inauspiciousRem && remB in inauspiciousRem -> 0.0
            remA in inauspiciousRem || remB in inauspiciousRem -> 1.5
            else -> 3.0
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Tara Koota",
                score = taraScore,
                maxScore = 3,
                area = "Destiny, health, vitality & life longevity",
                meaning = "Evaluates the cosmic rhythm and health auspiciousness between birth stars.",
                isFavourable = taraScore >= 1.5,
                details = if (taraScore >= 2.0) "Highly auspicious cosmic alignment for longevity." else "Moderate star compatibility."
            )
        )

        // 4. Yoni (4 pts)
        val animalA = nakA.yoni
        val animalB = nakB.yoni
        val yoniScore = if (animalA == animalB) {
            4.0
        } else {
            val enemyPairs = listOf(
                "Cat" to "Rat",
                "Horse" to "Buffalo",
                "Elephant" to "Lion",
                "Serpent" to "Mongoose",
                "Dog" to "Deer",
                "Monkey" to "Sheep"
            )
            val isEnemy = enemyPairs.any { (a, b) ->
                (animalA == a && animalB == b) || (animalA == b && animalB == a)
            }
            if (isEnemy) 1.0 else 2.5
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Yoni Koota",
                score = yoniScore,
                maxScore = 4,
                area = "Biological, instinctive & psychological compatibility",
                meaning = "Represents physical affinity, instinctual chemistry, and mutual warmth.",
                isFavourable = yoniScore >= 2.5,
                details = if (yoniScore >= 3.0) "Excellent instinctual affinity." else "Moderate biological rapport requiring empathy."
            )
        )

        // 5. Graha Maitri (5 pts)
        val lordA = SIGN_RULERS[signA] ?: "Mars"
        val lordB = SIGN_RULERS[signB] ?: "Mars"
        val grahaMaitriScore = if (lordA == lordB) {
            5.0
        } else {
            val trio = setOf("Sun", "Moon", "Jupiter")
            if (lordA in trio && lordB in trio) 4.0 else 2.5
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Graha Maitri Koota",
                score = grahaMaitriScore,
                maxScore = 5,
                area = "Mental rapport, intellectual friendship & worldview",
                meaning = "Examines planetary friendship between ruling planetary lords.",
                isFavourable = grahaMaitriScore >= 3.0,
                details = if (grahaMaitriScore >= 4.0) "Deep philosophical friendship and easy mutual agreement." else "Moderate intellectual rapport."
            )
        )

        // 6. Gana (6 pts)
        val ganaA = nakA.gana
        val ganaB = nakB.gana
        val ganaScore = when {
            ganaA == ganaB -> 6.0
            (ganaA == "Deva" && ganaB == "Manushya") || (ganaA == "Manushya" && ganaB == "Deva") -> 5.0
            (ganaA == "Rakshasa" && ganaB == "Deva") || (ganaA == "Deva" && ganaB == "Rakshasa") -> 1.0
            else -> 3.0
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Gana Koota",
                score = ganaScore,
                maxScore = 6,
                area = "Temperament, behavioral instincts & social philosophy",
                meaning = "Compares Deva (divine/gentle), Manushya (human/pragmatic), and Rakshasa (fiery/assertive) temperaments.",
                isFavourable = ganaScore >= 4.0,
                details = if (ganaScore >= 4.0) "Harmonious behavioral rhythm." else "Contrasting temperaments that flourish through patience."
            )
        )

        // 7. Bhakoot (7 pts)
        val signIdxA = ZODIAC_SIGNS.indexOf(signA).coerceAtLeast(0)
        val signIdxB = ZODIAC_SIGNS.indexOf(signB).coerceAtLeast(0)
        val diffSignSteps = ((signIdxB - signIdxA + 12) % 12) + 1
        var bhakootScore = 7.0
        var bhakootDosha = false
        if (diffSignSteps in setOf(6, 8, 12, 2)) {
            bhakootScore = 0.0
            bhakootDosha = true
        }
        if (bhakootDosha && lordA == lordB) {
            bhakootScore = 7.0
            bhakootDosha = false
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Bhakoot Koota",
                score = bhakootScore,
                maxScore = 7,
                area = "Emotional bonding, family prosperity & happiness",
                meaning = "Focuses on shared emotional growth, household welfare, and long-term bonding.",
                isFavourable = bhakootScore == 7.0,
                details = if (bhakootScore == 7.0) "Full points; auspicious for family joy and shared wealth." else "Bhakoot dosha present; requires mutual financial clarity."
            )
        )

        // 8. Nadi (8 pts)
        val nadiA = nakA.nadi
        val nadiB = nakB.nadi
        var nadiScore = 8.0
        var nadiDosha = false
        if (nadiA == nadiB) {
            nadiScore = 0.0
            nadiDosha = true
        }
        if (nadiDosha && nakIdxA != nakIdxB) {
            nadiScore = 8.0
            nadiDosha = false
        }
        kootas.add(
            AshtakootScoreItem(
                koota = "Nadi Koota",
                score = nadiScore,
                maxScore = 8,
                area = "Genetic resonance, physiological health & progeny",
                meaning = "Classical indicator of physiological health and nervous/vital energy constitution.",
                isFavourable = nadiScore == 8.0,
                details = if (nadiScore == 8.0) "Flawless Nadi harmony, promoting vibrant health and progeny." else "Same Nadi identified; traditional mitigation advised."
            )
        )

        val totalScore = kootas.sumOf { it.score }
        val percentage = round((totalScore / 36.0) * 100.0).toInt()
        val traditionalVerdict = when {
            totalScore >= 28.0 -> "Exceptional compatibility according to classical Ashtakoot standards (Uttama)."
            totalScore >= 18.0 -> "Good and viable compatibility (Madhyama). Normal communication fosters a flourishing union."
            else -> "Below the classical 18-point threshold (Adhama). Traditional practitioners suggest deeper mutual dialogue and planetary remedies."
        }

        val strengths = mutableListOf<String>()
        val cautions = mutableListOf<String>()
        if (varnaScore == 1.0) strengths.add("High mutual respect and complementary occupational values.")
        if (grahaMaitriScore >= 4.0) strengths.add("Strong mental rapport and shared intellectual interests.")
        if (nadiScore == 8.0) strengths.add("Pristine physiological and vital energy synergy.")
        if (bhakootScore == 7.0) strengths.add("Auspicious emotional harmony supporting family prosperity.")

        if (ganaScore < 4.0) cautions.add("Distinct behavioral temperaments; practice empathetic listening.")
        if (hasManglikA != hasManglikB) cautions.add("Asymmetric Manglik status; classical texts recommend joint planetary mindfulness.")
        if (bhakootDosha) cautions.add("Bhakoot tension suggests maintaining independent creative outlets and transparent budgeting.")

        return KundliMatchResult(
            personA = AshtakootPersonSummary(
                name = nameA,
                moonSign = signA,
                nakshatra = nakA.name,
                pada = nakA.pada
            ),
            personB = AshtakootPersonSummary(
                name = nameB,
                moonSign = signB,
                nakshatra = nakB.name,
                pada = nakB.pada
            ),
            totalScore = totalScore,
            maxScore = 36,
            percentage = percentage,
            kootas = kootas,
            doshaChecks = AshtakootDoshaChecks(
                mangalDoshaA = hasManglikA,
                mangalDoshaB = hasManglikB,
                nadiDosha = nadiDosha,
                bhakootDosha = bhakootDosha,
                mitigationNotes = listOf(
                    "Classical Ashtakoot scoring is an interpretive framework. Mature love, emotional respect, and intentional communication always take precedence."
                )
            ),
            traditionalCompatibilityVerdict = traditionalVerdict,
            relationshipStrengths = strengths,
            relationshipCautions = cautions
        )
    }

    private val BAV_BENEFIC_HOUSES: Map<String, Map<String, List<Int>>> = mapOf(
        "Sun" to mapOf(
            "Sun" to listOf(1, 2, 4, 7, 8, 9, 10, 11),
            "Moon" to listOf(3, 6, 10, 11),
            "Mars" to listOf(1, 2, 4, 7, 8, 9, 10, 11),
            "Mercury" to listOf(3, 5, 6, 9, 10, 11, 12),
            "Jupiter" to listOf(5, 6, 9, 11),
            "Venus" to listOf(6, 7, 12),
            "Saturn" to listOf(1, 2, 4, 7, 8, 9, 10, 11),
            "Ascendant" to listOf(3, 4, 6, 10, 11, 12)
        ),
        "Moon" to mapOf(
            "Sun" to listOf(3, 6, 7, 8, 10, 11),
            "Moon" to listOf(1, 3, 6, 7, 10, 11),
            "Mars" to listOf(2, 3, 5, 6, 9, 10, 11),
            "Mercury" to listOf(1, 3, 4, 5, 7, 8, 10, 11),
            "Jupiter" to listOf(1, 4, 7, 8, 10, 11, 12),
            "Venus" to listOf(3, 4, 5, 7, 9, 10, 11),
            "Saturn" to listOf(3, 5, 6, 11),
            "Ascendant" to listOf(3, 6, 10, 11)
        ),
        "Mars" to mapOf(
            "Sun" to listOf(3, 5, 6, 10, 11),
            "Moon" to listOf(3, 6, 11),
            "Mars" to listOf(1, 2, 4, 7, 8, 10, 11),
            "Mercury" to listOf(3, 5, 6, 11),
            "Jupiter" to listOf(6, 10, 11, 12),
            "Venus" to listOf(6, 8, 11, 12),
            "Saturn" to listOf(1, 4, 7, 8, 9, 10, 11),
            "Ascendant" to listOf(1, 3, 6, 10, 11)
        ),
        "Mercury" to mapOf(
            "Sun" to listOf(5, 6, 9, 11, 12),
            "Moon" to listOf(2, 4, 6, 8, 10, 11),
            "Mars" to listOf(1, 2, 4, 7, 8, 9, 10, 11),
            "Mercury" to listOf(1, 3, 5, 6, 9, 10, 11, 12),
            "Jupiter" to listOf(6, 8, 11, 12),
            "Venus" to listOf(1, 2, 3, 4, 5, 8, 9, 11),
            "Saturn" to listOf(1, 2, 4, 7, 8, 9, 10, 11),
            "Ascendant" to listOf(1, 2, 4, 6, 8, 10, 11)
        ),
        "Jupiter" to mapOf(
            "Sun" to listOf(1, 2, 3, 4, 7, 8, 9, 10, 11),
            "Moon" to listOf(2, 5, 7, 9, 11),
            "Mars" to listOf(1, 2, 4, 7, 8, 10, 11),
            "Mercury" to listOf(1, 2, 4, 5, 6, 9, 10, 11),
            "Jupiter" to listOf(1, 2, 3, 4, 7, 8, 10, 11),
            "Venus" to listOf(2, 5, 6, 9, 10, 11),
            "Saturn" to listOf(3, 5, 6, 12),
            "Ascendant" to listOf(1, 2, 4, 5, 6, 7, 9, 10, 11)
        ),
        "Venus" to mapOf(
            "Sun" to listOf(8, 11, 12),
            "Moon" to listOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
            "Mars" to listOf(3, 5, 6, 9, 11, 12),
            "Mercury" to listOf(3, 5, 6, 9, 11),
            "Jupiter" to listOf(5, 8, 9, 10, 11),
            "Venus" to listOf(1, 2, 3, 4, 5, 8, 9, 10, 11),
            "Saturn" to listOf(3, 4, 5, 8, 9, 10, 11),
            "Ascendant" to listOf(1, 2, 3, 4, 5, 8, 9, 11)
        ),
        "Saturn" to mapOf(
            "Sun" to listOf(1, 2, 4, 7, 8, 10, 11),
            "Moon" to listOf(3, 6, 11),
            "Mars" to listOf(3, 5, 6, 10, 11, 12),
            "Mercury" to listOf(6, 8, 9, 10, 11, 12),
            "Jupiter" to listOf(5, 6, 11, 12),
            "Venus" to listOf(6, 11, 12),
            "Saturn" to listOf(3, 5, 6, 11),
            "Ascendant" to listOf(1, 3, 4, 6, 10, 11)
        )
    )

    fun calculateAshtakavarga(chart: NatalChart): AshtakavargaResult {
        val contributorSignIdx = mutableMapOf<String, Int>()
        contributorSignIdx["Ascendant"] = ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        for (pName in listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")) {
            val p = chart.planets.find { it.name == pName }
            contributorSignIdx[pName] = ZODIAC_SIGNS.indexOf(p?.sign ?: "Aries").coerceAtLeast(0)
        }

        val bavMatrix = linkedMapOf<String, List<Int>>()
        val savTotals = IntArray(12)

        for ((targetPlanet, contribRules) in BAV_BENEFIC_HOUSES) {
            val row = IntArray(12)
            for ((contributor, houseOffsets) in contribRules) {
                val baseSignIdx = contributorSignIdx[contributor] ?: 0
                for (offset in houseOffsets) {
                    val signIdx = (baseSignIdx + offset - 1) % 12
                    row[signIdx] += 1
                    savTotals[signIdx] += 1
                }
            }
            bavMatrix[targetPlanet] = row.toList()
        }

        val savList = savTotals.toList()
        val maxIdx = savList.indices.maxByOrNull { savList[it] } ?: 0
        val minIdx = savList.indices.minByOrNull { savList[it] } ?: 0

        return AshtakavargaResult(
            signs = ZODIAC_SIGNS,
            bavMatrix = bavMatrix,
            savTotals = savList,
            totalBindus = savList.sum(),
            strongestSign = "${ZODIAC_SIGNS[maxIdx]} (${savList[maxIdx]} bindus)",
            weakestSign = "${ZODIAC_SIGNS[minIdx]} (${savList[minIdx]} bindus)"
        )
    }

    fun calculateBhavaChalit(chart: NatalChart): List<BhavaChalitHouse> {
        val ascSignIdx = ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val ascLon = ascSignIdx * 30.0 + chart.ascendant.degree + chart.ascendant.minute / 60.0

        fun inArc(lon: Double, start: Double, end: Double): Boolean {
            val span = (end - start + 360.0) % 360.0
            val pos = (lon - start + 360.0) % 360.0
            return pos < span
        }

        return (0 until 12).map { i ->
            val houseNum = i + 1
            val cuspMid = normDeg(ascLon + i * 30.0)
            val startDeg = normDeg(cuspMid - 15.0)
            val endDeg = normDeg(cuspMid + 15.0)
            val signName = ZODIAC_SIGNS[(ascSignIdx + i) % 12]

            val rashiPlanets = chart.planets.filter { it.house == houseNum }.map { it.name }
            val bhavaPlanets = chart.planets.filter { inArc(it.fullDegree, startDeg, endDeg) }.map { it.name }
            val shifted = bhavaPlanets.filter { it !in rashiPlanets }

            BhavaChalitHouse(
                house = houseNum,
                sign = signName,
                signSymbol = SIGN_SYMBOLS[signName] ?: "♈",
                cuspMidDegree = round(cuspMid * 10.0) / 10.0,
                startDegree = round(startDeg * 10.0) / 10.0,
                endDegree = round(endDeg * 10.0) / 10.0,
                rashiPlanets = rashiPlanets,
                bhavaPlanets = bhavaPlanets,
                shiftedPlanets = shifted
            )
        }
    }

    fun calculatePersonalTransits(
        chart: NatalChart,
        referenceDate: Date = Date()
    ): List<TransitEvent> = generateTransits(chart, referenceDate)

    fun generateTransits(
        chart: NatalChart,
        referenceDate: Date = Date()
    ): List<TransitEvent> {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val monthYearFormat = SimpleDateFormat("MMM yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val isoToday = isoFormat.format(referenceDate)
        val monthYearLabel = monthYearFormat.format(referenceDate)
        val jdNow = getJulianDay(isoToday, "12:00")
        val nowPlanets = calculateRawPlanetaryCoordinates(jdNow, chart.system)

        val ascSignIdx = ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val moon = chart.planets.find { it.name == "Moon" }
        val moonSignIdx = ZODIAC_SIGNS.indexOf(moon?.sign ?: chart.ascendant.sign).coerceAtLeast(0)
        val sun = chart.planets.find { it.name == "Sun" }
        val venus = chart.planets.find { it.name == "Venus" }
        val mars = chart.planets.find { it.name == "Mars" }

        fun findClosestAspect(transitLon: Double, candidates: List<Pair<String, Double>>): Triple<String, String, Double> {
            val aspectAngles = listOf(0 to "Conjunction", 60 to "Sextile", 90 to "Square", 120 to "Trine", 180 to "Opposition")
            var bestTarget = candidates.first().first
            var bestType = "Sign Transit"
            var bestOrb = 180.0
            for ((targetLabel, targetLon) in candidates) {
                var diff = abs(transitLon - targetLon)
                if (diff > 180.0) diff = 360.0 - diff
                for ((angle, label) in aspectAngles) {
                    val orb = abs(diff - angle)
                    if (orb <= 12.0 && orb < bestOrb) {
                        bestOrb = orb
                        bestTarget = targetLabel
                        bestType = label
                    }
                }
            }
            return Triple(bestTarget, bestType, bestOrb)
        }

        val natalTargets = listOfNotNull(
            sun?.let { "Natal Sun in ${it.sign}" to it.fullDegree },
            moon?.let { "Natal Moon in ${it.sign}" to it.fullDegree },
            venus?.let { "Natal Venus in ${it.sign}" to it.fullDegree },
            mars?.let { "Natal Mars in ${it.sign}" to it.fullDegree },
            ("Natal Ascendant in ${chart.ascendant.sign}" to (ascSignIdx * 30.0 + chart.ascendant.degree + chart.ascendant.minute / 60.0))
        )

        val tracked = listOf("Jupiter", "Saturn", "Mars", "Venus", "Rahu", "Ketu")
        return tracked.mapIndexedNotNull { idx, pName ->
            val raw = nowPlanets.find { it.name == pName } ?: return@mapIndexedNotNull null
            val tSignIdx = floor(raw.longitude / 30.0).toInt().coerceIn(0, 11)
            val tSign = ZODIAC_SIGNS[tSignIdx]
            val tDeg = floor(raw.longitude % 30.0).toInt()
            val houseFromLagna = ((tSignIdx - ascSignIdx + 12) % 12) + 1
            val houseFromMoon = ((tSignIdx - moonSignIdx + 12) % 12) + 1
            val (aspectTarget, aspectType, orb) = findClosestAspect(raw.longitude, natalTargets)

            val category = when (pName) {
                "Jupiter" -> "career"
                "Venus" -> "love"
                "Saturn" -> "emotion"
                "Mars" -> "general"
                else -> "spiritual"
            }
            val intensity = when {
                orb <= 4.0 || houseFromLagna in setOf(1, 4, 7, 10) -> "high"
                orb <= 9.0 || houseFromMoon in setOf(1, 5, 9, 11) -> "medium"
                else -> "low"
            }
            val title = when (pName) {
                "Jupiter" -> "Jupiter Gochar in $tSign (H$houseFromLagna from Lagna)"
                "Saturn" -> "Saturn Discipline Cycle in $tSign (H$houseFromMoon from Moon)"
                "Venus" -> "Venus Harmony Transit in $tSign (H$houseFromLagna)"
                "Mars" -> "Mars Kinetic Drive in $tSign (H$houseFromLagna)"
                "Rahu" -> "Rahu Evolutionary Focus in $tSign (H$houseFromLagna)"
                else -> "Ketu Contemplative Integration in $tSign (H$houseFromLagna)"
            }
            val summary = when (pName) {
                "Jupiter" -> "Transiting Jupiter at $tDeg° $tSign activates House $houseFromLagna from Lagna and House $houseFromMoon from Natal Moon ($aspectType to $aspectTarget), expanding wisdom, mentorship, and dharmic opportunities."
                "Saturn" -> "Transiting Saturn at $tDeg° $tSign tests structural discipline across House $houseFromLagna (Lagna) and House $houseFromMoon (Moon), emphasizing patience, steady execution, and lasting integrity."
                "Venus" -> "Transiting Venus at $tDeg° $tSign brings relational diplomacy and aesthetic balance to House $houseFromLagna ($aspectType to $aspectTarget)."
                "Mars" -> "Transiting Mars at $tDeg° $tSign energizes initiative and stamina in House $houseFromLagna ($aspectType to $aspectTarget); pace decisions calmly."
                "Rahu" -> "Rahu at $tDeg° $tSign directs worldly curiosity and ambition toward House $houseFromLagna themes while balancing opposite Ketu insights."
                else -> "Ketu at $tDeg° $tSign invites detachment, spiritual clarity, and resolution of repetitive patterns in House $houseFromLagna."
            }
            val advice = when (pName) {
                "Jupiter" -> "Lean into learning, ethical alliances, and long-horizon planning while Jupiter occupies House $houseFromLagna."
                "Saturn" -> "Commit to consistent routines, clear documentation, and restorative sleep during Saturn's House $houseFromMoon cycle."
                "Venus" -> "Prioritize mutual appreciation, creative expression, and balanced budgeting."
                "Mars" -> "Channel physical energy into focused priorities and avoid hasty reactions in House $houseFromLagna matters."
                "Rahu" -> "Channel unconventional ideas into structured skill-building rather than speculative shortcuts."
                else -> "Use quiet reflection and mindful simplification to distill practical wisdom."
            }

            TransitEvent(
                id = "tr-${idx + 1}",
                transitPlanet = if (raw.isRetrograde) "$pName (R)" else pName,
                transitSign = "$tSign $tDeg°",
                natalTarget = "$aspectTarget (H$houseFromLagna Lagna / H$houseFromMoon Moon)",
                aspectType = aspectType,
                title = title,
                intensity = intensity,
                category = category,
                peakDate = "As of $isoToday",
                dateRange = monthYearLabel,
                summary = summary,
                advice = advice
            )
        }
    }

    fun generatePlacementInterpretation(
        planet: String,
        sign: String,
        house: Int,
        dignity: String,
        nakshatra: NakshatraInfo?
    ): String {
        val planetThemes = mapOf(
            "Sun" to "Your core vitality, soul authority, and conscious identity",
            "Moon" to "Your emotional instincts, inner sanctuary, and subconscious memory",
            "Mercury" to "Your analytical intellect, communication style, and cognitive agility",
            "Venus" to "Your relational magnetism, aesthetic sensibility, and capacity for love",
            "Mars" to "Your willpower, protective courage, and decisive action",
            "Jupiter" to "Your dharmic wisdom, spiritual expansion, and abundant grace",
            "Saturn" to "Your karmic mastery, structural discipline, and enduring legacy",
            "Uranus" to "Your awakening intuition, originality, and breakthrough vision",
            "Neptune" to "Your mystical imagination, transcendent empathy, and spiritual sensitivity",
            "Pluto" to "Your regenerative power, deep psychological alchemy, and soul evolution",
            "Rahu" to "Your karmic frontier of material ambition and evolutionary growth",
            "Ketu" to "Your past-life spiritual mastery, intuitive detachment, and moksha impulse"
        )

        val signFlavors = mapOf(
            "Aries" to "through pioneering fire, fearless initiative, and direct authenticity",
            "Taurus" to "through grounded devotion, sensory richness, and unshakeable steadiness",
            "Gemini" to "through versatile curiosity, articulate dialogue, and mental synthesis",
            "Cancer" to "through intuitive nurturing, protective depth, and emotional resonance",
            "Leo" to "through radiant warmth, creative sovereignty, and generous leadership",
            "Virgo" to "through sacred precision, discerning craft, and devoted service",
            "Libra" to "through graceful diplomacy, relational harmony, and aesthetic balance",
            "Scorpio" to "through transformative intensity, fearless emotional truth, and magnetic depth",
            "Sagittarius" to "through philosophical questing, optimistic vision, and ethical truth",
            "Capricorn" to "through patient mastery, strategic integrity, and high achievement",
            "Aquarius" to "through humanitarian foresight, independent brilliance, and collective innovation",
            "Pisces" to "through boundless compassion, poetic intuition, and spiritual unity"
        )

        val base = planetThemes[planet] ?: "Your planetary energy"
        val flavor = signFlavors[sign] ?: "with distinctive cosmic expression"
        val dignityNote = when (dignity) {
            "Exalted" -> " Operating in its exalted state, this placement carries extraordinary clarity and effortless strength."
            "Domicile" -> " Anchored in its own ruling sign, this energy expresses with sovereign confidence and stability."
            "Debilitated" -> " Though tested in this sign, conscious self-awareness turns this placement into deep humility and resilient mastery."
            else -> ""
        }
        val nakNote = if (nakshatra != null) {
            " Guided by ${nakshatra.name} Nakshatra (Pada ${nakshatra.pada}, ruled by ${nakshatra.lord}), it channels ${nakshatra.quality.lowercase()} under the blessings of ${nakshatra.deity}."
        } else ""

        return "$base expresses $flavor in the ${house}th House.$dignityNote$nakNote"
    }

    fun getAspectDescription(planet1: String, planet2: String, type: String): String {
        return when (type) {
            "Conjunction" -> "$planet1 and $planet2 fuse their archetypes into a concentrated focal point of personal power and unmistakable presence."
            "Trine" -> "$planet1 and $planet2 flow in effortless elemental harmony, granting natural talent, grace, and supportive synchronicity."
            "Sextile" -> "$planet1 and $planet2 exchange creative opportunities, rewarding conscious initiative and communicative versatility."
            "Square" -> "$planet1 and $planet2 generate dynamic evolutionary tension that builds resilience, ambition, and decisive breakthrough."
            "Opposition" -> "$planet1 and $planet2 mirror each other across the zodiac wheel, inviting balance, relational awareness, and integration."
            else -> "$planet1 and $planet2 form a meaningful astrological dialogue."
        }
    }

    /**
     * Exact port of `POPULAR_CITIES` from `lib/astrology-engine/location-service.ts:8806-8969`.
     */
    val POPULAR_CITIES: List<CityLocation> = listOf(
        CityLocation("in-del", "New Delhi", "Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata", 5.5),
        CityLocation("in-mum", "Mumbai", "Maharashtra", "India", 19.0760, 72.8777, "Asia/Kolkata", 5.5),
        CityLocation("in-vns", "Varanasi", "Uttar Pradesh", "India", 25.3176, 82.9739, "Asia/Kolkata", 5.5),
        CityLocation("in-blr", "Bengaluru", "Karnataka", "India", 12.9716, 77.5946, "Asia/Kolkata", 5.5),
        CityLocation("in-kol", "Kolkata", "West Bengal", "India", 22.5726, 88.3639, "Asia/Kolkata", 5.5),
        CityLocation("in-che", "Chennai", "Tamil Nadu", "India", 13.0827, 80.2707, "Asia/Kolkata", 5.5),
        CityLocation("in-hyd", "Hyderabad", "Telangana", "India", 17.3850, 78.4867, "Asia/Kolkata", 5.5),
        CityLocation("in-pun", "Pune", "Maharashtra", "India", 18.5204, 73.8567, "Asia/Kolkata", 5.5),
        CityLocation("in-ahm", "Ahmedabad", "Gujarat", "India", 23.0225, 72.5714, "Asia/Kolkata", 5.5),
        CityLocation("in-jai", "Jaipur", "Rajasthan", "India", 26.9124, 75.7873, "Asia/Kolkata", 5.5),
        CityLocation("in-lko", "Lucknow", "Uttar Pradesh", "India", 26.8467, 80.9462, "Asia/Kolkata", 5.5),
        CityLocation("in-knp", "Kanpur", "Uttar Pradesh", "India", 26.4499, 80.3319, "Asia/Kolkata", 5.5),
        CityLocation("in-pat", "Patna", "Bihar", "India", 25.5941, 85.1376, "Asia/Kolkata", 5.5),
        CityLocation("in-sur", "Surat", "Gujarat", "India", 21.1702, 72.8311, "Asia/Kolkata", 5.5),
        CityLocation("in-ind", "Indore", "Madhya Pradesh", "India", 22.7196, 75.8577, "Asia/Kolkata", 5.5),
        CityLocation("in-bho", "Bhopal", "Madhya Pradesh", "India", 23.2599, 77.4126, "Asia/Kolkata", 5.5),
        CityLocation("in-chd", "Chandigarh", "Chandigarh", "India", 30.7333, 76.7794, "Asia/Kolkata", 5.5),
        CityLocation("in-nag", "Nagpur", "Maharashtra", "India", 21.1458, 79.0882, "Asia/Kolkata", 5.5),
        CityLocation("in-koc", "Kochi", "Kerala", "India", 9.9312, 76.2673, "Asia/Kolkata", 5.5),
        CityLocation("in-tvm", "Thiruvananthapuram", "Kerala", "India", 8.5241, 76.9366, "Asia/Kolkata", 5.5),
        CityLocation("in-bbs", "Bhubaneswar", "Odisha", "India", 20.2961, 85.8245, "Asia/Kolkata", 5.5),
        CityLocation("in-gau", "Guwahati", "Assam", "India", 26.1445, 91.7362, "Asia/Kolkata", 5.5),
        CityLocation("in-amr", "Amritsar", "Punjab", "India", 31.6340, 74.8723, "Asia/Kolkata", 5.5),
        CityLocation("in-sri", "Srinagar", "Jammu & Kashmir", "India", 34.0837, 74.7973, "Asia/Kolkata", 5.5),
        CityLocation("in-uda", "Udaipur", "Rajasthan", "India", 24.5854, 73.7125, "Asia/Kolkata", 5.5),
        CityLocation("in-vis", "Visakhapatnam", "Andhra Pradesh", "India", 17.6868, 83.2185, "Asia/Kolkata", 5.5),
        CityLocation("in-mys", "Mysuru", "Karnataka", "India", 12.2958, 76.6394, "Asia/Kolkata", 5.5),
        CityLocation("in-ujj", "Ujjain", "Madhya Pradesh", "India", 23.1765, 75.7885, "Asia/Kolkata", 5.5),
        CityLocation("in-hrd", "Haridwar", "Uttarakhand", "India", 29.9457, 78.1642, "Asia/Kolkata", 5.5),
        CityLocation("np-ktm", "Kathmandu", "Bagmati", "Nepal", 27.7172, 85.3240, "Asia/Kathmandu", 5.75),
        CityLocation("pk-lhr", "Lahore", "Punjab", "Pakistan", 31.5204, 74.3587, "Asia/Karachi", 5.0),
        CityLocation("pk-khi", "Karachi", "Sindh", "Pakistan", 24.8607, 67.0011, "Asia/Karachi", 5.0),
        CityLocation("bd-dac", "Dhaka", "Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", 6.0),
        CityLocation("lk-cmb", "Colombo", "Western", "Sri Lanka", 6.9271, 79.8612, "Asia/Colombo", 5.5),
        CityLocation("ae-dxb", "Dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai", 4.0),
        CityLocation("sa-ruh", "Riyadh", "Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh", 3.0),
        CityLocation("sg-sin", "Singapore", "Central", "Singapore", 1.3521, 103.8198, "Asia/Singapore", 8.0),
        CityLocation("my-kul", "Kuala Lumpur", "Federal Territory", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", 8.0),
        CityLocation("jp-tyo", "Tokyo", "Kanto", "Japan", 35.6762, 139.6503, "Asia/Tokyo", 9.0),
        CityLocation("uk-lon", "London", "England", "United Kingdom", 51.5074, -0.1278, "Europe/London", 0.0),
        CityLocation("de-ber", "Berlin", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin", 1.0),
        CityLocation("fr-par", "Paris", "Ile-de-France", "France", 48.8566, 2.3522, "Europe/Paris", 1.0),
        CityLocation("us-nyc", "New York", "NY", "USA", 40.7128, -74.0060, "America/New_York", -5.0),
        CityLocation("us-sfo", "San Francisco", "CA", "USA", 37.7749, -122.4194, "America/Los_Angeles", -8.0),
        CityLocation("us-chi", "Chicago", "IL", "USA", 41.8781, -87.6298, "America/Chicago", -6.0),
        CityLocation("ca-tor", "Toronto", "Ontario", "Canada", 43.6532, -79.3832, "America/Toronto", -5.0),
        CityLocation("au-syd", "Sydney", "NSW", "Australia", -33.8688, 151.2093, "Australia/Sydney", 10.0),
        CityLocation("au-mel", "Melbourne", "VIC", "Australia", -37.8136, 144.9631, "Australia/Melbourne", 10.0)
    )

    fun searchCities(query: String): List<CityLocation> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return POPULAR_CITIES.take(10)
        val firstToken = q.split(",", " ").firstOrNull { it.length >= 2 } ?: q
        val filtered = POPULAR_CITIES.filter { c ->
            val nameLow = c.name.lowercase()
            val stateLow = c.stateOrRegion.lowercase()
            val countryLow = c.country.lowercase()
            val labelLow = c.displayLabel.lowercase()
            nameLow.contains(q) ||
                stateLow.contains(q) ||
                countryLow.contains(q) ||
                labelLow.contains(q) ||
                q.contains(nameLow) ||
                nameLow.contains(firstToken)
        }.take(12)
        return if (filtered.isNotEmpty()) filtered else POPULAR_CITIES.take(8)
    }

    fun resolveCityFromPlaceName(birthPlace: String): CityLocation {
        val q = birthPlace.trim().lowercase()
        return POPULAR_CITIES.find { c ->
            q.contains(c.name.lowercase())
        } ?: POPULAR_CITIES.first()
    }

    fun isValidBirthProfileForMatching(profile: BirthProfile): Boolean {
        if (profile.name.trim().isEmpty()) return false
        if (profile.birthPlace.trim().length < 2) return false
        val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        if (!dateRegex.matches(profile.birthDate.trim())) return false
        val dateParts = profile.birthDate.trim().split("-").mapNotNull { it.toIntOrNull() }
        if (dateParts.size != 3) return false
        val (year, month, day) = dateParts
        if (year !in 1800..2200 || month !in 1..12 || day !in 1..31) return false

        val timeRegex = Regex("^\\d{2}:\\d{2}$")
        if (!timeRegex.matches(profile.birthTime.trim())) return false
        val timeParts = profile.birthTime.trim().split(":").mapNotNull { it.toIntOrNull() }
        if (timeParts.size != 2) return false
        val (hour, minute) = timeParts
        if (hour !in 0..23 || minute !in 0..59) return false

        return true
    }

    /**
     * Validates both partner profiles and calculates 36-Guna Ashtakoot Matching + Natal Charts.
     * Returns null when required birth details are missing or invalid (matching KundliMatchingScreen.tsx:12743).
     */
    fun validateAndCalculateMatch(
        partnerA: BirthProfile,
        partnerB: BirthProfile
    ): KundliMatchResult? {
        if (!isValidBirthProfileForMatching(partnerA) || !isValidBirthProfileForMatching(partnerB)) {
            return null
        }
        val chartA = calculateNatalChart(partnerA, "sidereal")
        val chartB = calculateNatalChart(partnerB, "sidereal")
        val moonA = chartA.planets.find { it.name == "Moon" }
        val moonB = chartB.planets.find { it.name == "Moon" }
        val marsA = chartA.planets.find { it.name == "Mars" }
        val marsB = chartB.planets.find { it.name == "Mars" }
        val isManglikA = (marsA?.house ?: 0) in listOf(1, 4, 7, 8, 12)
        val isManglikB = (marsB?.house ?: 0) in listOf(1, 4, 7, 8, 12)
        return calculateAshtakootMatching(
            moonLonA = moonA?.fullDegree ?: 45.0,
            moonLonB = moonB?.fullDegree ?: 220.0,
            nameA = partnerA.name,
            nameB = partnerB.name,
            hasManglikA = isManglikA,
            hasManglikB = isManglikB
        )
    }

    private fun angularDistanceDeg(a: Double, b: Double): Double {
        val diff = abs(normDeg(a) - normDeg(b))
        return if (diff > 180.0) 360.0 - diff else diff
    }

    private fun angleAspectScore(diff: Double): Pair<Int, String> = when {
        diff <= 10.0 -> 94 to "Conjunction"
        abs(diff - 120.0) <= 10.0 -> 91 to "Trine"
        abs(diff - 60.0) <= 8.0 -> 85 to "Sextile"
        abs(diff - 180.0) <= 10.0 -> 74 to "Opposition"
        abs(diff - 90.0) <= 9.0 -> 63 to "Square"
        else -> 76 to "Balanced"
    }

    /**
     * Deterministic Cross-Chart Relationship Synastry Engine:
     * Analyzes Venus-Mars magnetism, Moon-Moon/Mercury emotional rapport, Lagna/7th house overlays,
     * Jupiter/Saturn long-term commitment stability, and Navamsa D9 / Dasha rhythm alignment.
     */
    fun calculateRelationshipSynastry(
        partnerA: BirthProfile,
        partnerB: BirthProfile,
        chartA: NatalChart = calculateNatalChart(partnerA, "sidereal"),
        chartB: NatalChart = calculateNatalChart(partnerB, "sidereal"),
        language: LanguageCode = LanguageCode.EN
    ): SynastryAnalysisResult {
        val nameA = partnerA.name.ifBlank { com.astronex.app.i18n.AppI18n.t(language, "matching.groom_title") }
        val nameB = partnerB.name.ifBlank { com.astronex.app.i18n.AppI18n.t(language, "matching.bride_title") }
        val sunA = chartA.planets.find { it.name == "Sun" }?.fullDegree ?: 0.0
        val moonA = chartA.planets.find { it.name == "Moon" }?.fullDegree ?: 0.0
        val venusA = chartA.planets.find { it.name == "Venus" }?.fullDegree ?: 0.0
        val marsA = chartA.planets.find { it.name == "Mars" }?.fullDegree ?: 0.0
        val mercA = chartA.planets.find { it.name == "Mercury" }?.fullDegree ?: 0.0
        val jupA = chartA.planets.find { it.name == "Jupiter" }?.fullDegree ?: 0.0
        val satA = chartA.planets.find { it.name == "Saturn" }?.fullDegree ?: 0.0

        val sunB = chartB.planets.find { it.name == "Sun" }?.fullDegree ?: 0.0
        val moonB = chartB.planets.find { it.name == "Moon" }?.fullDegree ?: 0.0
        val venusB = chartB.planets.find { it.name == "Venus" }?.fullDegree ?: 0.0
        val marsB = chartB.planets.find { it.name == "Mars" }?.fullDegree ?: 0.0
        val mercB = chartB.planets.find { it.name == "Mercury" }?.fullDegree ?: 0.0
        val jupB = chartB.planets.find { it.name == "Jupiter" }?.fullDegree ?: 0.0
        val satB = chartB.planets.find { it.name == "Saturn" }?.fullDegree ?: 0.0

        val (romanceScoreA, aspectVenusMars) = angleAspectScore(angularDistanceDeg(venusA, marsB))
        val (romanceScoreB, _) = angleAspectScore(angularDistanceDeg(venusB, marsA))
        val romanticChemistryScore = ((romanceScoreA + romanceScoreB) / 2.0).roundToInt().coerceIn(52, 98)

        val (emoScore, aspectMoonMoon) = angleAspectScore(angularDistanceDeg(moonA, moonB))
        val (sunMoonScore, _) = angleAspectScore(angularDistanceDeg(sunA, moonB))
        val emotionalBondScore = ((emoScore * 0.65 + sunMoonScore * 0.35)).roundToInt().coerceIn(50, 98)

        val (commScore, aspectMercMerc) = angleAspectScore(angularDistanceDeg(mercA, mercB))
        val (mercMoonScore, _) = angleAspectScore(angularDistanceDeg(mercA, moonB))
        val communicationScore = ((commScore * 0.6 + mercMoonScore * 0.4)).roundToInt().coerceIn(52, 98)

        val (growthScore, _) = angleAspectScore(angularDistanceDeg(jupA, moonB))
        val (commitScore, _) = angleAspectScore(angularDistanceDeg(satA, sunB))
        val longTermStabilityScore = ((growthScore * 0.55 + commitScore * 0.45)).roundToInt().coerceIn(54, 98)

        val seventhSignA = chartA.houses.getOrNull(6)?.sign ?: chartA.ascendant.sign
        val seventhSignB = chartB.houses.getOrNull(6)?.sign ?: chartB.ascendant.sign
        val ascASignLoc = com.astronex.app.i18n.LocaleUtils.translateSign(chartA.ascendant.sign, language)
        val ascBSignLoc = com.astronex.app.i18n.LocaleUtils.translateSign(chartB.ascendant.sign, language)
        val sevASignLoc = com.astronex.app.i18n.LocaleUtils.translateSign(seventhSignA, language)
        val sevBSignLoc = com.astronex.app.i18n.LocaleUtils.translateSign(seventhSignB, language)
        val elemALoc = com.astronex.app.i18n.LocaleUtils.translateElement(chartA.dominantElement, language)
        val elemBLoc = com.astronex.app.i18n.LocaleUtils.translateElement(chartB.dominantElement, language)

        val dashaA = calculateVimshottariDasha(partnerA.birthDate, moonA)
        val dashaB = calculateVimshottariDasha(partnerB.birthDate, moonB)
        val mahaALoc = com.astronex.app.i18n.LocaleUtils.translatePlanet(dashaA.currentMahadasha, language)
        val mahaBLoc = com.astronex.app.i18n.LocaleUtils.translatePlanet(dashaB.currentMahadasha, language)

        val overall = ((romanticChemistryScore + emotionalBondScore + communicationScore + longTermStabilityScore) / 4.0)
            .roundToInt()
            .coerceIn(55, 98)

        val verdictHigh = com.astronex.app.i18n.AppI18n.t(language, "matching.verdict_excellent")
        val verdictGood = com.astronex.app.i18n.AppI18n.t(language, "matching.verdict_good")
        val verdictMod = com.astronex.app.i18n.AppI18n.t(language, "matching.verdict_moderate")

        fun scoreVerdict(s: Int): String = when {
            s >= 84 -> verdictHigh
            s >= 72 -> verdictGood
            else -> verdictMod
        }

        val dimensions = listOf(
            SynastryDimensionItem(
                id = "venus_mars",
                title = "${com.astronex.app.i18n.LocaleUtils.translatePlanet("Venus", language)} ↔ ${com.astronex.app.i18n.LocaleUtils.translatePlanet("Mars", language)}",
                scorePercent = romanticChemistryScore,
                verdict = scoreVerdict(romanticChemistryScore),
                insight = "$nameA ($ascASignLoc) & $nameB ($ascBSignLoc): $aspectVenusMars — $romanticChemistryScore%"
            ),
            SynastryDimensionItem(
                id = "moon_rapport",
                title = "${com.astronex.app.i18n.LocaleUtils.translatePlanet("Moon", language)} ↔ ${com.astronex.app.i18n.LocaleUtils.translatePlanet("Sun", language)}",
                scorePercent = emotionalBondScore,
                verdict = scoreVerdict(emotionalBondScore),
                insight = "$nameA ($elemALoc) & $nameB ($elemBLoc): $aspectMoonMoon — $emotionalBondScore%"
            ),
            SynastryDimensionItem(
                id = "mercury_dialogue",
                title = "${com.astronex.app.i18n.LocaleUtils.translatePlanet("Mercury", language)} ↔ ${com.astronex.app.i18n.LocaleUtils.translatePlanet("Moon", language)}",
                scorePercent = communicationScore,
                verdict = scoreVerdict(communicationScore),
                insight = "$aspectMercMerc • $sevASignLoc / $sevBSignLoc — $communicationScore%"
            ),
            SynastryDimensionItem(
                id = "jupiter_saturn",
                title = "${com.astronex.app.i18n.LocaleUtils.translatePlanet("Jupiter", language)} ↔ ${com.astronex.app.i18n.LocaleUtils.translatePlanet("Saturn", language)}",
                scorePercent = longTermStabilityScore,
                verdict = scoreVerdict(longTermStabilityScore),
                insight = "$mahaALoc × $mahaBLoc — $longTermStabilityScore%"
            )
        )

        return SynastryAnalysisResult(
            overallHarmonyPercent = overall,
            elementDynamic = "$elemALoc ($nameA) + $elemBLoc ($nameB)",
            moonVenusChemistry = "$aspectVenusMars • $aspectMoonMoon",
            seventhHouseSynergy = "$ascASignLoc ($sevASignLoc) ↔ $ascBSignLoc ($sevBSignLoc)",
            dashaSyncNote = "$nameA: $mahaALoc | $nameB: $mahaBLoc",
            dimensions = dimensions
        )
    }

    // ============================================================================================
    // PANCHANG, CHOGHADIYA, GOWRI PANCHANGAM & 24-HOUR PLANETARY HORA ENGINE
    // Exact port of `lib/astrology-engine/panchang.ts` and `lib/astrology-engine/timing.ts`
    // ============================================================================================

    val TITHI_NAMES: List<String> = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya"
    )

    val YOGA_NAMES: List<String> = listOf(
        "Vishkumbha", "Priti", "Ayushman", "Saubhagya", "Shobhana",
        "Atiganda", "Sukarma", "Dhriti", "Shula", "Ganda",
        "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva",
        "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma",
        "Indra", "Vaidhriti"
    )

    val KARANA_NAMES: List<String> = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti (Bhadra)"
    )

    val WEEKDAY_LORDS: List<Pair<String, String>> = listOf(
        "Sunday (Ravivara)" to "Sun (Surya)",
        "Monday (Somavara)" to "Moon (Chandra)",
        "Tuesday (Mangalavara)" to "Mars (Mangala)",
        "Wednesday (Budhavara)" to "Mercury (Budha)",
        "Thursday (Guruvara)" to "Jupiter (Brihaspati)",
        "Friday (Shukravara)" to "Venus (Shukra)",
        "Saturday (Shanivara)" to "Saturn (Shani)"
    )

    val FESTIVAL_DATABASE: Map<String, String> = mapOf(
        "01-14" to "Makar Sankranti / Pongal",
        "01-26" to "Vasant Panchami (Saraswati Puja)",
        "02-26" to "Maha Shivaratri",
        "03-14" to "Holi (Phalguna Purnima)",
        "03-30" to "Chaitra Navratri Begins / Ugadi / Gudi Padwa",
        "04-06" to "Rama Navami",
        "04-12" to "Hanuman Jayanti",
        "04-30" to "Akshaya Tritiya",
        "05-12" to "Buddha Purnima",
        "07-10" to "Guru Purnima",
        "08-09" to "Raksha Bandhan",
        "08-16" to "Krishna Janmashtami",
        "08-27" to "Ganesh Chaturthi",
        "09-22" to "Sharad Navratri Begins",
        "10-02" to "Vijayadashami (Dussehra)",
        "10-20" to "Diwali (Lakshmi Puja)",
        "11-05" to "Dev Deepawali / Kartik Purnima"
    )

    data class SolarTimesResult(
        val sunrise: String,
        val sunset: String,
        val sunriseMs: Long,
        val sunsetMs: Long,
        val weekday: Int
    )

    private fun parseIsoDateToUtcMidnightMs(dateStr: String): Long {
        val clean = dateStr.trim().split("T").first()
        val parts = clean.split("-").mapNotNull { it.toIntOrNull() }
        val y = parts.getOrElse(0) { 2026 }
        val m = parts.getOrElse(1) { 12 }
        val d = parts.getOrElse(2) { 7 }
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.set(java.util.Calendar.YEAR, y)
        cal.set(java.util.Calendar.MONTH, m - 1)
        cal.set(java.util.Calendar.DAY_OF_MONTH, d)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun formatTimeInTimezone(epochMs: Long, timezoneId: String): String {
        val tz = java.util.TimeZone.getTimeZone(timezoneId)
        val cal = java.util.Calendar.getInstance(tz)
        cal.timeInMillis = epochMs
        val h = cal.get(java.util.Calendar.HOUR_OF_DAY)
        val m = cal.get(java.util.Calendar.MINUTE)
        return String.format(java.util.Locale.US, "%02d:%02d", h, m)
    }

    /**
     * Exact port of `calculateSolarTimes` from `lib/astrology-engine/panchang.ts:6253-6302`.
     * Uses the runtime/city timezone so that JS `new Date(dateStr)` + `d.getHours()` and Kotlin match 100%.
     */
    fun calculateSolarTimes(
        dateUtcMidnightMs: Long,
        latitude: Double,
        longitude: Double,
        timezoneId: String = "Asia/Kolkata"
    ): SolarTimesResult {
        val localTz = java.util.TimeZone.getTimeZone(timezoneId)
        val localCal = java.util.Calendar.getInstance(localTz).apply {
            timeInMillis = dateUtcMidnightMs
        }
        val startOfYearCal = java.util.Calendar.getInstance(localTz).apply {
            clear()
            set(localCal.get(java.util.Calendar.YEAR), 0, 0, 0, 0, 0)
        }
        val diff = dateUtcMidnightMs - startOfYearCal.timeInMillis
        val oneDay = 1000L * 60L * 60L * 24L
        val dayOfYear = floor(diff.toDouble() / oneDay.toDouble()).toInt()

        val declination = -23.44 * cos(toRad((360.0 / 365.0) * (dayOfYear + 10)))
        val latRad = toRad(latitude)
        val decRad = toRad(declination)
        val zenith = toRad(90.833)
        val cosH = (cos(zenith) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        val clampedCosH = cosH.coerceIn(-1.0, 1.0)
        val hourAngleDeg = toDeg(acos(clampedCosH))

        val solarNoonUTC = 12.0 - longitude / 15.0
        val sunriseHoursUTC = solarNoonUTC - hourAngleDeg / 15.0
        val sunsetHoursUTC = solarNoonUTC + hourAngleDeg / 15.0

        val utcCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateUtcMidnightMs
        }
        val baseDayCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                utcCal.get(java.util.Calendar.YEAR),
                utcCal.get(java.util.Calendar.MONTH),
                utcCal.get(java.util.Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
        }
        val baseDayUTC = baseDayCal.timeInMillis
        val sunriseMs = baseDayUTC + (sunriseHoursUTC * 3600000.0).toLong()
        val sunsetMs = baseDayUTC + (sunsetHoursUTC * 3600000.0).toLong()

        // Weekday 0 (Sun) .. 6 (Sat) matching JS dateObj.getDay() in the target timezone
        val weekday = (localCal.get(java.util.Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)

        return SolarTimesResult(
            sunrise = formatTimeInTimezone(sunriseMs, timezoneId),
            sunset = formatTimeInTimezone(sunsetMs, timezoneId),
            sunriseMs = sunriseMs,
            sunsetMs = sunsetMs,
            weekday = weekday
        )
    }

    /**
     * Exact port of `calculateDailyPanchang` from `lib/astrology-engine/panchang.ts:6304-6446`.
     */
    fun calculateDailyPanchang(
        dateStr: String,
        latitude: Double = 25.3176,
        longitude: Double = 82.9739,
        locationName: String = "Varanasi, India",
        timezoneId: String = "Asia/Kolkata"
    ): DailyPanchangData {
        val cleanDate = dateStr.trim().split("T").first()
        val dateMs = parseIsoDateToUtcMidnightMs(cleanDate)
        val jd = getJulianDay(cleanDate, "06:00")
        val rawPlanets = calculateRawPlanetaryCoordinates(jd, "sidereal")

        val sunLon = rawPlanets.find { it.name == "Sun" }?.longitude ?: 0.0
        val moonLon = rawPlanets.find { it.name == "Moon" }?.longitude ?: 0.0

        // 1. Tithi (12 degrees per Tithi)
        val diffLon = normDeg(moonLon - sunLon)
        val tithiIndex = floor(diffLon / 12.0).toInt().coerceIn(0, 29)
        val tithiNumber = tithiIndex + 1
        val tithiProgress = round(((diffLon % 12.0) / 12.0) * 100.0).toInt()
        val paksha = if (tithiNumber <= 15) "Shukla" else "Krishna"

        // 2. Nakshatra
        val nakshatra = getNakshatraFromLongitude(moonLon)

        // 3. Yoga ((Sun + Moon) / 13°20')
        val sumLon = normDeg(sunLon + moonLon)
        val yogaIndex = floor(sumLon / (360.0 / 27.0)).toInt() % 27

        // 4. Karana (6 degrees per Karana)
        val karanaIndex = floor(diffLon / 6.0).toInt()
        val karanaName = when (karanaIndex) {
            0 -> "Kintughna"
            57 -> "Shakuni"
            58 -> "Chatushpada"
            59 -> "Naga"
            else -> KARANA_NAMES[(karanaIndex - 1).mod(7)]
        }

        // 5. Vara & Solar timings
        val solar = calculateSolarTimes(dateMs, latitude, longitude, timezoneId)
        val weekday = solar.weekday
        val (dayOfWeekLabel, planetLordLabel) = WEEKDAY_LORDS[weekday]

        // 8 daytime segments for Rahu Kaal, Yamaganda, Gulika
        val dayDurationMs = (solar.sunsetMs - solar.sunriseMs).toDouble()
        val partMs = dayDurationMs / 8.0

        val rahuOrder = listOf(7, 1, 6, 4, 5, 3, 2)
        val yamagandaOrder = listOf(4, 3, 2, 1, 0, 6, 5)
        val gulikaOrder = listOf(6, 5, 4, 3, 2, 1, 0)

        fun getWindow(partIndex: Int): TimeWindow {
            val start = (solar.sunriseMs + partIndex * partMs).toLong()
            val end = (start + partMs).toLong()
            return TimeWindow(
                start = formatTimeInTimezone(start, timezoneId),
                end = formatTimeInTimezone(end, timezoneId),
                isActiveNow = false
            )
        }

        // Abhijit Muhurat (48 mins centered around solar noon)
        val solarNoonMs = solar.sunriseMs + (dayDurationMs / 2.0).toLong()
        val abhijitStart = solarNoonMs - 24L * 60000L
        val abhijitEnd = solarNoonMs + 24L * 60000L

        // Brahma Muhurat (96 to 48 mins before sunrise)
        val brahmaStart = solar.sunriseMs - 96L * 60000L
        val brahmaEnd = solar.sunriseMs - 48L * 60000L

        // Amrit Kaal
        val amritStart = (solar.sunriseMs + 2.5 * partMs).toLong()
        val amritEnd = amritStart + 72L * 60000L

        val auspiciousActivities = if (nakshatra.quality.contains("Fixed") || nakshatra.quality.contains("Gentle")) {
            listOf(
                "Long-term investments & property",
                "Spiritual initiation & meditation",
                "Auspicious family gatherings"
            )
        } else {
            listOf(
                "Routine work & commerce",
                "Skill learning & research",
                "Short-distance travel & networking"
            )
        }

        val rahuWindow = getWindow(rahuOrder[weekday])
        val avoidActivities = listOf(
            "Major financial signing during Rahu Kaal (${rahuWindow.start} - ${rahuWindow.end})",
            "Impulsive emotional confrontation",
            "High-risk unverified speculation"
        )

        val monthDay = if (cleanDate.length >= 10) cleanDate.substring(5, 10) else ""
        val yearInt = cleanDate.take(4).toIntOrNull() ?: 2026

        return DailyPanchangData(
            date = cleanDate,
            locationName = locationName,
            sunrise = solar.sunrise,
            sunset = solar.sunset,
            moonrise = "19:42",
            moonset = "07:15",
            tithi = TithiInfo(
                number = tithiNumber,
                name = TITHI_NAMES[tithiIndex],
                paksha = paksha,
                progressPercent = tithiProgress
            ),
            nakshatra = PanchangNakshatraInfo(
                number = nakshatra.number,
                name = nakshatra.name,
                lord = nakshatra.lord,
                pada = nakshatra.pada
            ),
            yoga = YogaInfo(
                number = yogaIndex + 1,
                name = YOGA_NAMES[yogaIndex]
            ),
            karana = KaranaInfo(name = karanaName),
            vara = VaraInfo(
                dayOfWeek = dayOfWeekLabel,
                planetLord = planetLordLabel
            ),
            rahuKaal = rahuWindow,
            yamaganda = getWindow(yamagandaOrder[weekday]),
            gulika = getWindow(gulikaOrder[weekday]),
            abhijitMuhurta = TimeWindow(
                start = formatTimeInTimezone(abhijitStart, timezoneId),
                end = formatTimeInTimezone(abhijitEnd, timezoneId)
            ),
            brahmaMuhurta = TimeWindow(
                start = formatTimeInTimezone(brahmaStart, timezoneId),
                end = formatTimeInTimezone(brahmaEnd, timezoneId)
            ),
            amritKaal = TimeWindow(
                start = formatTimeInTimezone(amritStart, timezoneId),
                end = formatTimeInTimezone(amritEnd, timezoneId)
            ),
            auspiciousActivities = auspiciousActivities,
            avoidActivities = avoidActivities,
            festivalOrSpecialDay = FESTIVAL_DATABASE[monthDay],
            vikramSamvat = yearInt + 57,
            shakaSamvat = yearInt - 78
        )
    }

    private data class ChoghadiyaMetaItem(
        val sanskrit: String,
        val planet: String,
        val nature: String,
        val rec: String
    )

    private val CHOGHADIYA_META: Map<String, ChoghadiyaMetaItem> = mapOf(
        "Amrit" to ChoghadiyaMetaItem("Nectar / Immortal", "Moon", "Good", "Highly auspicious for all major beginnings, spiritual milestones, and ceremonies."),
        "Shubh" to ChoghadiyaMetaItem("Auspicious", "Jupiter", "Good", "Ideal for education, religious rituals, marriage alliances, and investments."),
        "Labh" to ChoghadiyaMetaItem("Gain / Profit", "Mercury", "Good", "Best for starting commercial ventures, trading, and skill acquisition."),
        "Char" to ChoghadiyaMetaItem("Mobile / Dynamic", "Venus", "Neutral", "Favourable for travel, relocation, logistics, and public outreach."),
        "Udveg" to ChoghadiyaMetaItem("Anxiety / Agitation", "Sun", "Avoid", "Avoid launching new ventures; suitable only for routine government or administrative tasks."),
        "Kaal" to ChoghadiyaMetaItem("Time / Obstruction", "Saturn", "Avoid", "Inauspicious for new beginnings; focus on quiet organization or inner reflection."),
        "Rog" to ChoghadiyaMetaItem("Disease / Conflict", "Mars", "Avoid", "Avoid contracts or peaceful negotiations; channel energy into physical exercise or debugging.")
    )

    private val DAY_CHOGHADIYA_ORDER: List<List<String>> = listOf(
        listOf("Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg"), // Sun
        listOf("Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit"), // Mon
        listOf("Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog"), // Tue
        listOf("Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh"), // Wed
        listOf("Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh"), // Thu
        listOf("Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char"), // Fri
        listOf("Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal")  // Sat
    )

    private val NIGHT_CHOGHADIYA_ORDER: List<List<String>> = listOf(
        listOf("Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh"), // Sun
        listOf("Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char"), // Mon
        listOf("Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal"), // Tue
        listOf("Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg"), // Wed
        listOf("Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit"), // Thu
        listOf("Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog"), // Fri
        listOf("Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh")  // Sat
    )

    /**
     * Exact port of `calculateChoghadiya` from `lib/astrology-engine/timing.ts:10663-10716`.
     */
    fun calculateChoghadiya(
        dateStr: String,
        latitude: Double = 25.3176,
        longitude: Double = 82.9739,
        timezoneId: String = "Asia/Kolkata",
        nowMs: Long = -1L
    ): ChoghadiyaData {
        val cleanDate = dateStr.trim().split("T").first()
        val dateMs = parseIsoDateToUtcMidnightMs(cleanDate)
        val solarToday = calculateSolarTimes(dateMs, latitude, longitude, timezoneId)
        val nextDayMs = dateMs + 86400000L
        val solarTomorrow = calculateSolarTimes(nextDayMs, latitude, longitude, timezoneId)

        val weekday = solarToday.weekday
        val dayDurationMs = (solarToday.sunsetMs - solarToday.sunriseMs).toDouble()
        val nightDurationMs = (solarTomorrow.sunriseMs - solarToday.sunsetMs).toDouble()

        val dayPartMs = dayDurationMs / 8.0
        val nightPartMs = nightDurationMs / 8.0

        val dayPeriods = DAY_CHOGHADIYA_ORDER[weekday].mapIndexed { idx, name ->
            val start = (solarToday.sunriseMs + idx * dayPartMs).toLong()
            val end = (start + dayPartMs).toLong()
            val meta = CHOGHADIYA_META[name] ?: CHOGHADIYA_META.getValue("Shubh")
            ChoghadiyaPeriod(
                name = name,
                sanskritMeaning = meta.sanskrit,
                rulingPlanet = meta.planet,
                nature = meta.nature,
                startTime = formatTimeInTimezone(start, timezoneId),
                endTime = formatTimeInTimezone(end, timezoneId),
                isCurrent = nowMs in start until end,
                recommendation = meta.rec
            )
        }

        val nightPeriods = NIGHT_CHOGHADIYA_ORDER[weekday].mapIndexed { idx, name ->
            val start = (solarToday.sunsetMs + idx * nightPartMs).toLong()
            val end = (start + nightPartMs).toLong()
            val meta = CHOGHADIYA_META[name] ?: CHOGHADIYA_META.getValue("Shubh")
            ChoghadiyaPeriod(
                name = name,
                sanskritMeaning = meta.sanskrit,
                rulingPlanet = meta.planet,
                nature = meta.nature,
                startTime = formatTimeInTimezone(start, timezoneId),
                endTime = formatTimeInTimezone(end, timezoneId),
                isCurrent = nowMs in start until end,
                recommendation = meta.rec
            )
        }

        return ChoghadiyaData(
            date = cleanDate,
            dayPeriods = dayPeriods,
            nightPeriods = nightPeriods
        )
    }

    private data class GowriMetaItem(
        val nature: String,
        val bestFor: String
    )

    private val GOWRI_META: Map<String, GowriMetaItem> = mapOf(
        "Uthi" to GowriMetaItem("Auspicious", "Career growth, promotions, starting new projects"),
        "Amirdha" to GowriMetaItem("Auspicious", "Sacred ceremonies, medical healing, long-term investments"),
        "Labha" to GowriMetaItem("Auspicious", "Wealth generation, commercial purchases, signing agreements"),
        "Sugam" to GowriMetaItem("Auspicious", "Family peace, domestic celebrations, wellness"),
        "Dhana" to GowriMetaItem("Auspicious", "Banking, treasury deposits, gold/asset acquisition"),
        "Roga" to GowriMetaItem("Inauspicious", "Avoid major decisions; rest and routine maintenance only"),
        "Visha" to GowriMetaItem("Inauspicious", "Avoid travel and conflicts; practice mindfulness"),
        "Sorah" to GowriMetaItem("Inauspicious", "Avoid high-risk financial moves; safeguard valuables")
    )

    private val GOWRI_DAY_ORDER: List<List<String>> = listOf(
        listOf("Uthi", "Amirdha", "Roga", "Labha", "Dhana", "Sugam", "Visha", "Sorah"),
        listOf("Amirdha", "Roga", "Labha", "Dhana", "Sugam", "Visha", "Sorah", "Uthi"),
        listOf("Roga", "Labha", "Dhana", "Sugam", "Visha", "Sorah", "Uthi", "Amirdha"),
        listOf("Labha", "Dhana", "Sugam", "Visha", "Sorah", "Uthi", "Amirdha", "Roga"),
        listOf("Dhana", "Sugam", "Visha", "Sorah", "Uthi", "Amirdha", "Roga", "Labha"),
        listOf("Sugam", "Visha", "Sorah", "Uthi", "Amirdha", "Roga", "Labha", "Dhana"),
        listOf("Visha", "Sorah", "Uthi", "Amirdha", "Roga", "Labha", "Dhana", "Sugam")
    )

    /**
     * Exact port of `calculateGowriPanchangam` from `lib/astrology-engine/timing.ts:10756-10804`.
     */
    fun calculateGowriPanchangam(
        dateStr: String,
        latitude: Double = 25.3176,
        longitude: Double = 82.9739,
        timezoneId: String = "Asia/Kolkata",
        nowMs: Long = -1L
    ): GowriPanchangData {
        val cleanDate = dateStr.trim().split("T").first()
        val dateMs = parseIsoDateToUtcMidnightMs(cleanDate)
        val solarToday = calculateSolarTimes(dateMs, latitude, longitude, timezoneId)
        val nextDayMs = dateMs + 86400000L
        val solarTomorrow = calculateSolarTimes(nextDayMs, latitude, longitude, timezoneId)

        val weekday = solarToday.weekday
        val dayPartMs = (solarToday.sunsetMs - solarToday.sunriseMs).toDouble() / 8.0
        val nightPartMs = (solarTomorrow.sunriseMs - solarToday.sunsetMs).toDouble() / 8.0

        val dayPeriods = GOWRI_DAY_ORDER[weekday].mapIndexed { idx, name ->
            val start = (solarToday.sunriseMs + idx * dayPartMs).toLong()
            val end = (start + dayPartMs).toLong()
            val meta = GOWRI_META[name] ?: GOWRI_META.getValue("Uthi")
            GowriPeriod(
                name = name,
                nature = meta.nature,
                startTime = formatTimeInTimezone(start, timezoneId),
                endTime = formatTimeInTimezone(end, timezoneId),
                isCurrent = nowMs in start until end,
                bestFor = meta.bestFor
            )
        }

        val nightOrder = GOWRI_DAY_ORDER[(weekday + 4) % 7]
        val nightPeriods = nightOrder.mapIndexed { idx, name ->
            val start = (solarToday.sunsetMs + idx * nightPartMs).toLong()
            val end = (start + nightPartMs).toLong()
            val meta = GOWRI_META[name] ?: GOWRI_META.getValue("Uthi")
            GowriPeriod(
                name = name,
                nature = meta.nature,
                startTime = formatTimeInTimezone(start, timezoneId),
                endTime = formatTimeInTimezone(end, timezoneId),
                isCurrent = nowMs in start until end,
                bestFor = meta.bestFor
            )
        }

        return GowriPanchangData(
            date = cleanDate,
            dayPeriods = dayPeriods,
            nightPeriods = nightPeriods
        )
    }

    val CHALDEAN_ORDER: List<String> = listOf("Saturn", "Jupiter", "Mars", "Sun", "Venus", "Mercury", "Moon")
    val WEEKDAY_STARTING_HORA: List<String> = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")

    private data class HoraThemeItem(
        val theme: String,
        val activities: String
    )

    private val HORA_THEMES: Map<String, HoraThemeItem> = mapOf(
        "Sun" to HoraThemeItem("Authority & Vitality", "Meeting executives, government petitions, leadership decisions"),
        "Venus" to HoraThemeItem("Harmony & Luxury", "Romance, artistic launches, purchasing jewelry/fashion, social events"),
        "Mercury" to HoraThemeItem("Intellect & Commerce", "Coding, writing, contract drafting, accounting, exams"),
        "Moon" to HoraThemeItem("Empathy & Flow", "Public relations, short travel, hospitality, emotional healing"),
        "Saturn" to HoraThemeItem("Discipline & Structure", "Long-term real estate, iron/machinery, deep study, decluttering"),
        "Jupiter" to HoraThemeItem("Wisdom & Prosperity", "Banking, marriage rituals, spiritual mentorship, higher education"),
        "Mars" to HoraThemeItem("Action & Courage", "Athletics, competitive debates, mechanical work, decisive execution")
    )

    /**
     * Exact port of `calculatePlanetaryHora` from `lib/astrology-engine/timing.ts:10819-10867`.
     */
    fun calculatePlanetaryHora(
        dateStr: String,
        latitude: Double = 25.3176,
        longitude: Double = 82.9739,
        timezoneId: String = "Asia/Kolkata",
        nowMs: Long = -1L
    ): PlanetaryHoraData {
        val cleanDate = dateStr.trim().split("T").first()
        val dateMs = parseIsoDateToUtcMidnightMs(cleanDate)
        val solarToday = calculateSolarTimes(dateMs, latitude, longitude, timezoneId)
        val nextDayMs = dateMs + 86400000L
        val solarTomorrow = calculateSolarTimes(nextDayMs, latitude, longitude, timezoneId)

        val weekday = solarToday.weekday
        val startLord = WEEKDAY_STARTING_HORA[weekday]
        val startIdx = CHALDEAN_ORDER.indexOf(startLord).coerceAtLeast(0)

        val dayHoraMs = (solarToday.sunsetMs - solarToday.sunriseMs).toDouble() / 12.0
        val nightHoraMs = (solarTomorrow.sunriseMs - solarToday.sunsetMs).toDouble() / 12.0

        val dayHoras = mutableListOf<HoraPeriod>()
        val nightHoras = mutableListOf<HoraPeriod>()
        var currentHoraLord = startLord

        for (i in 0 until 24) {
            val planet = CHALDEAN_ORDER[(startIdx + i) % 7]
            val isDay = i < 12
            val start = if (isDay) {
                (solarToday.sunriseMs + i * dayHoraMs).toLong()
            } else {
                (solarToday.sunsetMs + (i - 12) * nightHoraMs).toLong()
            }
            val end = if (isDay) {
                (start + dayHoraMs).toLong()
            } else {
                (start + nightHoraMs).toLong()
            }
            val isCurrent = nowMs in start until end
            if (isCurrent) currentHoraLord = planet

            val meta = HORA_THEMES[planet] ?: HORA_THEMES.getValue("Sun")
            val item = HoraPeriod(
                index = i + 1,
                planet = planet,
                periodType = if (isDay) "Day" else "Night",
                startTime = formatTimeInTimezone(start, timezoneId),
                endTime = formatTimeInTimezone(end, timezoneId),
                isCurrent = isCurrent,
                traditionalTheme = meta.theme,
                recommendedActivities = meta.activities
            )
            if (isDay) dayHoras.add(item) else nightHoras.add(item)
        }

        return PlanetaryHoraData(
            date = cleanDate,
            dayLord = startLord,
            currentHoraLord = currentHoraLord,
            dayHoras = dayHoras,
            nightHoras = nightHoras
        )
    }
}

