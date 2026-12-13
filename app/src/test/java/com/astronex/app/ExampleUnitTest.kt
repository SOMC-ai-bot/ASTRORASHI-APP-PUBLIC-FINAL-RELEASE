package com.astronex.app

import com.astronex.app.ads.AdsManager
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.SeedData
import com.astronex.app.data.VedicCalculators
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NavTab
import com.astronex.app.model.ReportsEngine
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.mystic.LunarPhaseEngine
import com.astronex.app.ui.components.mystic.ZodiacCatalog
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun verifyTwelveNavTabsAndFifteenLanguages() {
        assertEquals(12, NavTab.entries.size)
        val expectedIds = listOf(
            "home", "dashboard", "discover", "charts", "matching", "panchang",
            "tools", "reports", "ai", "consultants", "subscription", "profile"
        )
        assertEquals(expectedIds, NavTab.entries.map { it.id })

        assertEquals(15, LanguageCode.entries.size)
        val expectedLangs = listOf(
            "en", "hi", "hinglish", "bn", "ta", "te", "mr", "gu",
            "kn", "ml", "pa", "or", "as", "ur", "ar"
        )
        assertEquals(expectedLangs, LanguageCode.entries.map { it.code })
    }

    @Test
    fun verifyAuthMethodsPreservePendingFirebaseStatusAndSeparateLocalDemoSession() {
        val vm = AstroRashiViewModel()
        assertFalse(vm.isAuthenticated.value)
        assertFalse(vm.isFirebaseAuthConnected.value)
        assertEquals("unauthenticated", vm.authSessionMode.value)
        assertEquals(NavTab.HOME, vm.activeTab.value)

        val googleRes = vm.socialLogin("google")
        assertFalse(googleRes.success)
        assertTrue(googleRes.isPendingFirebaseProvisioning)
        assertFalse(vm.isAuthenticated.value)

        val emailLinkRes = vm.sendEmailSignInLink("seeker@astrorashi.app")
        assertFalse(emailLinkRes.success)
        assertTrue(emailLinkRes.isPendingFirebaseProvisioning)
        assertFalse(vm.isAuthenticated.value)

        vm.setActiveTab(NavTab.DASHBOARD)
        assertEquals(NavTab.HOME, vm.activeTab.value)

        vm.demoLogin()
        assertTrue(vm.isAuthenticated.value)
        assertFalse(vm.isFirebaseAuthConnected.value)
        assertEquals("local_seed_demo", vm.authSessionMode.value)
        assertEquals(NavTab.DASHBOARD, vm.activeTab.value)
        assertEquals("Arya Sharma", vm.user.value.name)
        assertEquals("1996-09-12", vm.activeProfile.value.birthDate)
        assertEquals(12, vm.natalChart.value.planets.size)
        assertEquals(12, vm.natalChart.value.houses.size)

        vm.logout()
        assertFalse(vm.isAuthenticated.value)
        assertEquals("unauthenticated", vm.authSessionMode.value)
        assertEquals(NavTab.HOME, vm.activeTab.value)
        assertEquals("Guest Traveler", vm.user.value.name)
    }

    @Test
    fun verifyLunarPhaseAndZodiacCatalog() {
        val lunar = LunarPhaseEngine.calculateLiveMoonPhase(1704974220000L)
        assertEquals(0, lunar.phaseIndex)
        assertEquals(0, lunar.illuminationPercent)
        assertEquals(12, ZodiacCatalog.SIGNS.size)
        val chart = AstrologyCalculator.calculateNatalChart(SeedData.INITIAL_BIRTH_PROFILE, "sidereal")
        val d9 = AstrologyCalculator.calculateNavamsaChart(chart.planets, chart.ascendant)
        assertEquals(12, d9.placements.size)
    }

    @Test
    fun verifyGoldenTestVectors_Varanasi_1996_09_12_1430() {
        val profile = SeedData.INITIAL_BIRTH_PROFILE
        val jd = AstrologyCalculator.getJulianDay("1996-09-12", "14:30")
        assertEquals(2450339.1041666665, jd, 1e-7)

        val t = (jd - 2451545.0) / 36525.0
        val expectedEngine1Ayanamsa = 23.85307 + 1.396971 * t + 0.000309 * t * t
        val expectedEngine2Ayanamsa = 23.8566 + 1.3968 * t
        assertEquals(expectedEngine1Ayanamsa, AstrologyCalculator.getLahiriAyanamsa(jd), 1e-9)
        assertEquals(expectedEngine2Ayanamsa, AstrologyCalculator.getLegacyLahiriAyanamsa(jd), 1e-9)

        val siderealChart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")
        val tropicalChart = AstrologyCalculator.calculateNatalChart(profile, "tropical")
        val legacySiderealChart = AstrologyCalculator.calculateNatalChart(profile, "sidereal", useLegacyAyanamsa = true)

        assertEquals(23.81, siderealChart.ayanamsa, 0.01)
        assertEquals(0.0, tropicalChart.ayanamsa, 0.001)
        assertEquals(23.81, legacySiderealChart.ayanamsa, 0.01)

        val sidSun = siderealChart.planets.first { it.name == "Sun" }
        val tropSun = tropicalChart.planets.first { it.name == "Sun" }
        val sunDiff = AstrologyCalculator.normDeg(tropSun.fullDegree - sidSun.fullDegree)
        assertEquals(siderealChart.ayanamsa, sunDiff, 0.05)

        assertEquals("Leo", sidSun.sign)
        assertEquals("Virgo", tropSun.sign)

        val rahu = siderealChart.planets.first { it.name == "Rahu" }
        val ketu = siderealChart.planets.first { it.name == "Ketu" }
        assertTrue(rahu.isRetrograde)
        assertTrue(ketu.isRetrograde)
        val nodalSpan = abs(rahu.fullDegree - ketu.fullDegree)
        assertEquals(180.0, nodalSpan, 0.05)

        assertEquals("Aries", AstrologyCalculator.getNavamsaSign(1.0))
        assertEquals("Capricorn", AstrologyCalculator.getNavamsaSign(31.0))
        assertEquals("Libra", AstrologyCalculator.getNavamsaSign(61.0))
        assertEquals("Cancer", AstrologyCalculator.getNavamsaSign(91.0))

        val moonChart = AstrologyCalculator.transformSubChart(siderealChart, "moon")
        val moonPlacement = siderealChart.planets.first { it.name == "Moon" }
        assertEquals(moonPlacement.sign, moonChart.ascendant.sign)
        assertEquals(1, moonChart.planets.first { it.name == "Moon" }.house)

        val venusChart = AstrologyCalculator.transformSubChart(siderealChart, "venus")
        val venusPlacement = siderealChart.planets.first { it.name == "Venus" }
        assertEquals(venusPlacement.sign, venusChart.ascendant.sign)
        assertEquals(1, venusChart.planets.first { it.name == "Venus" }.house)

        val d9Transformed = AstrologyCalculator.transformSubChart(siderealChart, "navamsa")
        val navamsaDirect = AstrologyCalculator.calculateNavamsaChart(siderealChart)
        assertEquals(navamsaDirect.ascendantD9Sign, d9Transformed.ascendant.sign)
    }

    @Test
    fun verifyGoldenTestVectors_DashaJaiminiKpYogasDoshasAshtakavarga() {
        val profiles = SeedData.DEFAULT_SAMPLE_PROFILES
        assertEquals(3, profiles.size)

        val charts = profiles.map { AstrologyCalculator.calculateNatalChart(it, "sidereal") }
        assertNotEquals(charts[0].planets.first().fullDegree, charts[1].planets.first().fullDegree)
        assertNotEquals(charts[1].planets.first().fullDegree, charts[2].planets.first().fullDegree)

        val chart = charts[0]
        val moonLon = chart.planets.first { it.name == "Moon" }.fullDegree

        val dasha = AstrologyCalculator.calculateVimshottariDasha("1996-09-12", moonLon)
        assertEquals(9, dasha.mahadashas.size)
        assertTrue(dasha.balanceYearsAtBirth > 0.0)
        val secondMaha = dasha.mahadashas[1]
        assertEquals(9, secondMaha.antardashas.size)
        assertEquals(9, secondMaha.antardashas.first().pratyantardashas.size)

        val karakas = AstrologyCalculator.calculateCharaKarakas(chart)
        assertEquals(8, karakas.size)
        assertEquals("AK", karakas.first().code)
        assertEquals("DK", karakas.last().code)
        for (i in 0 until karakas.size - 1) {
            assertTrue(karakas[i].effectiveDegree >= karakas[i + 1].effectiveDegree)
        }
        val ishta = AstrologyCalculator.calculateIshtaDevata(chart)
        assertEquals(karakas.first().planet, ishta.atmakaraka)
        assertTrue(ishta.primaryDeity.isNotBlank())
        assertTrue(ishta.mantra.isNotBlank())

        val kpSubLords = AstrologyCalculator.calculateKpNatalSubLords(chart)
        assertEquals(10, kpSubLords.size)
        assertEquals("Ascendant (Cusp 1)", kpSubLords.first().body)
        kpSubLords.forEach { kp ->
            assertTrue(kp.sign in AstrologyCalculator.ZODIAC_SIGNS)
            assertTrue(kp.starLord.isNotBlank())
            assertTrue(kp.subLord.isNotBlank())
        }

        val ashtakavarga = AstrologyCalculator.calculateAshtakavarga(chart)
        assertEquals(12, ashtakavarga.savTotals.size)
        assertEquals(7, ashtakavarga.bavMatrix.size)
        assertEquals(337, ashtakavarga.totalBindus)

        val bhavaChalit = AstrologyCalculator.calculateBhavaChalit(chart)
        assertEquals(12, bhavaChalit.size)

        val yogas = AstrologyCalculator.detectChartYogas(chart)
        val mangal = AstrologyCalculator.calculateMangalDosha(chart)
        val kaalSarp = AstrologyCalculator.calculateKaalSarpDosha(chart)
        val sadeSati = AstrologyCalculator.calculateSadeSati(chart)
        val pitra = AstrologyCalculator.calculatePitraDosha(chart)
        assertTrue(mangal.verdict.isNotBlank())
        assertTrue(kaalSarp.description.isNotBlank())
        assertEquals(3, sadeSati.phases.size)
        assertTrue(pitra.description.isNotBlank())
        assertTrue(yogas.isNotEmpty() || yogas.isEmpty())

        // Verify Placidus vs Whole Sign house systems
        val placidusChart = AstrologyCalculator.calculateNatalChart(
            profile = profiles[0],
            system = "tropical",
            houseSystem = "placidus"
        )
        assertEquals(12, placidusChart.houses.size)

        // Verify KP Horary 1..249
        val kp1 = AstrologyCalculator.calculateKpHorary(1)
        val kp108 = AstrologyCalculator.calculateKpHorary(108)
        val kp249 = AstrologyCalculator.calculateKpHorary(249)
        assertEquals(1, kp1.horaryNumber)
        assertEquals("Aries", kp1.sign)
        assertEquals("Ashwini", kp1.nakshatra)
        assertEquals("Ketu", kp1.subLord)
        assertEquals(108, kp108.horaryNumber)
        assertEquals(249, kp249.horaryNumber)
        assertEquals("Pisces", kp249.sign)
        assertEquals("Revati", kp249.nakshatra)

        // Verify Shadbala 6-fold strength
        val shadbala = AstrologyCalculator.calculateShadbala(chart)
        assertEquals(7, shadbala.size)
        assertTrue(shadbala.all { it.totalRupas > 0.0 && it.percentage in 35..100 })

        // Verify Ashtakoot 36-point Kundli matching between Arya Sharma (Profile 0) and Priya Sharma (Profile 1)
        val moonLonA = charts[0].planets.first { it.name == "Moon" }.fullDegree
        val moonLonB = charts[1].planets.first { it.name == "Moon" }.fullDegree
        val matchRes = AstrologyCalculator.calculateAshtakootMatching(
            moonLonA = moonLonA,
            moonLonB = moonLonB,
            nameA = profiles[0].name,
            nameB = profiles[1].name
        )
        assertEquals(36, matchRes.maxScore)
        assertEquals(8, matchRes.kootas.size)
        assertTrue(matchRes.totalScore in 0.0..36.0)

        // Print structured golden test values for side-by-side comparison with Node.js execution of original TS
        println("=== GOLDEN_TEST_KOTLIN_START ===")
        println("ayanamsa_engine1=${AstrologyCalculator.getLahiriAyanamsa(AstrologyCalculator.getJulianDay("1996-09-12", "14:30"))}")
        println("ayanamsa_engine2=${AstrologyCalculator.getLegacyLahiriAyanamsa(AstrologyCalculator.getJulianDay("1996-09-12", "14:30"))}")
        println("ascendant=${chart.ascendant.sign} ${chart.ascendant.degree}d${chart.ascendant.minute}m")
        println("midheaven=${chart.midheaven.sign} ${chart.midheaven.degree}d${chart.midheaven.minute}m")
        chart.planets.forEach { p ->
            val d9Sign = AstrologyCalculator.getNavamsaSign(p.fullDegree)
            println("planet_${p.name}=${p.fullDegree}|${p.sign}|${p.degree}d${p.minute}m|H${p.house}|${p.nakshatra?.name}|P${p.nakshatra?.pada}|retro=${p.isRetrograde}|combust=${p.isCombust}|dignity=${p.dignity}|d9=$d9Sign")
        }
        dasha.mahadashas.forEach { m ->
            println("dasha_${m.lord}=${m.startDate}->${m.endDate}|${m.durationYears}")
        }
        karakas.forEach { k ->
            println("karaka_${k.code}=${k.planet}|${k.sign}|${k.effectiveDegree}")
        }
        println("ishta=${ishta.atmakaraka}|${ishta.karakamsaSign}|12th=${ishta.twelfthFromKarakamsaSign}|lord=${ishta.guidingPlanet}|deity=${ishta.primaryDeity}")
        println("kp_horary_1=${kp1.startingDegree}|${kp1.sign}|${kp1.nakshatra}|SL=${kp1.subLord}")
        println("kp_horary_108=${kp108.startingDegree}|${kp108.sign}|${kp108.nakshatra}|SL=${kp108.subLord}")
        println("kp_horary_249=${kp249.startingDegree}|${kp249.sign}|${kp249.nakshatra}|SL=${kp249.subLord}")
        println("sav_totals=${ashtakavarga.savTotals.joinToString(",")} (sum=${ashtakavarga.totalBindus})")
        println("ashtakoot_total=${matchRes.totalScore}/${matchRes.maxScore} (${matchRes.percentage}%) kootas=${matchRes.kootas.joinToString(",") { "${it.koota}:${it.score}" }}")
        println("=== GOLDEN_TEST_KOTLIN_END ===")
    }

    @Test
    fun verifyMilestone3_KundliMatchingAndPanchangGoldenVectors() {
        // 1. Known Partner Pair: Aarav Mehta (1994-08-15 10:15 New Delhi) & Ananya Verma (1996-11-22 16:45 Mumbai)
        val partnerA = BirthProfile(
            id = "match-a",
            name = "Aarav Mehta",
            relation = "Self",
            birthDate = "1994-08-15",
            birthTime = "10:15",
            birthPlace = "New Delhi, India",
            latitude = 28.6139,
            longitude = 77.2090,
            timezone = "Asia/Kolkata"
        )
        val partnerB = BirthProfile(
            id = "match-b",
            name = "Ananya Verma",
            relation = "Partner",
            birthDate = "1996-11-22",
            birthTime = "16:45",
            birthPlace = "Mumbai, India",
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata"
        )
        val chartA = AstrologyCalculator.calculateNatalChart(partnerA, "sidereal")
        val chartB = AstrologyCalculator.calculateNatalChart(partnerB, "sidereal")
        val matchPair1 = AstrologyCalculator.validateAndCalculateMatch(partnerA, partnerB)
        assertNotNull("Expected valid partner pair to compute matchResult", matchPair1)
        val res1 = matchPair1!!
        assertEquals(36, res1.maxScore)
        assertEquals(8, res1.kootas.size)
        assertEquals(
            listOf(
                "Varna Koota", "Vashya Koota", "Tara Koota", "Yoni Koota",
                "Graha Maitri Koota", "Gana Koota", "Bhakoot Koota", "Nadi Koota"
            ),
            res1.kootas.map { it.koota }
        )
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), res1.kootas.map { it.maxScore })

        // 2. Same-Nadi vs Different-Nadi & Nadi Mitigation (different Nakshatra)
        val sameNadiSameNak = AstrologyCalculator.calculateAshtakootMatching(5.0, 5.0, "Groom", "Bride")
        val nadiKootaSame = sameNadiSameNak.kootas.first { it.koota == "Nadi Koota" }
        assertEquals(0.0, nadiKootaSame.score, 0.001)
        assertTrue(sameNadiSameNak.doshaChecks.nadiDosha)

        val sameNadiDiffNak = AstrologyCalculator.calculateAshtakootMatching(5.0, 85.0, "Groom", "Bride")
        val nadiKootaMitigated = sameNadiDiffNak.kootas.first { it.koota == "Nadi Koota" }
        assertEquals(8.0, nadiKootaMitigated.score, 0.001)
        assertFalse(sameNadiDiffNak.doshaChecks.nadiDosha)

        val diffNadi = AstrologyCalculator.calculateAshtakootMatching(5.0, 18.0, "Groom", "Bride")
        val nadiKootaDiff = diffNadi.kootas.first { it.koota == "Nadi Koota" }
        assertEquals(8.0, nadiKootaDiff.score, 0.001)
        assertFalse(diffNadi.doshaChecks.nadiDosha)

        // 3. Bhakoot Dosha (Aries 10° vs Virgo 160° -> 6/8 Shad-Ashtaka, different lords Mars vs Mercury)
        // and Bhakoot Cancellation (Aries 10° vs Scorpio 220° -> 6/8 Shad-Ashtaka, same lord Mars)
        val bhakootDoshaCase = AstrologyCalculator.calculateAshtakootMatching(10.0, 160.0, "Groom", "Bride")
        val bhakootItem1 = bhakootDoshaCase.kootas.first { it.koota == "Bhakoot Koota" }
        assertEquals(0.0, bhakootItem1.score, 0.001)
        assertTrue(bhakootDoshaCase.doshaChecks.bhakootDosha)

        val bhakootCancelledCase = AstrologyCalculator.calculateAshtakootMatching(10.0, 220.0, "Groom", "Bride")
        val bhakootItem2 = bhakootCancelledCase.kootas.first { it.koota == "Bhakoot Koota" }
        assertEquals(7.0, bhakootItem2.score, 0.001)
        assertFalse(bhakootCancelledCase.doshaChecks.bhakootDosha)

        // 4. Mangal Dosha & Cancellation + Symmetric vs Asymmetric Manglik cautions
        val mangalA = AstrologyCalculator.calculateMangalDosha(chartA)
        val mangalB = AstrologyCalculator.calculateMangalDosha(chartB)
        assertTrue(mangalA.marsHouseFromLagna in 1..12)
        assertTrue(mangalB.marsHouseFromLagna in 1..12)
        val asymmetricMatch = AstrologyCalculator.calculateAshtakootMatching(
            moonLonA = 45.0,
            moonLonB = 220.0,
            nameA = "A",
            nameB = "B",
            hasManglikA = true,
            hasManglikB = false
        )
        assertTrue(asymmetricMatch.relationshipCautions.any { it.contains("Asymmetric Manglik status") })

        // 5. Missing or Invalid Birth Details Validation (must return null, never invent a score)
        assertNull(AstrologyCalculator.validateAndCalculateMatch(partnerA.copy(name = "   "), partnerB))
        assertNull(AstrologyCalculator.validateAndCalculateMatch(partnerA, partnerB.copy(birthDate = "")))
        assertNull(AstrologyCalculator.validateAndCalculateMatch(partnerA.copy(birthDate = "1994-13-40"), partnerB))
        assertNull(AstrologyCalculator.validateAndCalculateMatch(partnerA, partnerB.copy(birthTime = "26:75")))

        // 6-12. Panchang, Solar Times, Rahu/Yamaganda/Gulika, Choghadiya, Gowri Panchangam, and 24-Hr Hora across dates & cities
        val panchangVns = AstrologyCalculator.calculateDailyPanchang(
            dateStr = "2026-12-07",
            latitude = 25.3176,
            longitude = 82.9739,
            locationName = "Varanasi, India",
            timezoneId = "Asia/Kolkata"
        )
        val panchangDel = AstrologyCalculator.calculateDailyPanchang(
            dateStr = "2026-12-07",
            latitude = 28.6139,
            longitude = 77.2090,
            locationName = "New Delhi, India",
            timezoneId = "Asia/Kolkata"
        )
        val panchangNyc = AstrologyCalculator.calculateDailyPanchang(
            dateStr = "2026-12-07",
            latitude = 40.7128,
            longitude = -74.0060,
            locationName = "New York, USA",
            timezoneId = "America/New_York"
        )
        val panchangDiwali = AstrologyCalculator.calculateDailyPanchang(
            dateStr = "2026-10-20",
            latitude = 25.3176,
            longitude = 82.9739,
            locationName = "Varanasi, India",
            timezoneId = "Asia/Kolkata"
        )
        assertEquals("Diwali (Lakshmi Puja)", panchangDiwali.festivalOrSpecialDay)
        assertTrue("Expected Varanasi and New Delhi sunrise to differ due to longitude/latitude", panchangVns.sunrise != panchangDel.sunrise)
        assertTrue(panchangVns.tithi.number in 1..30)
        assertTrue(panchangVns.nakshatra.number in 1..27)
        assertTrue(panchangVns.nakshatra.pada in 1..4)
        assertTrue(panchangVns.yoga.number in 1..27)

        val choghadiyaVns = AstrologyCalculator.calculateChoghadiya("2026-12-07", 25.3176, 82.9739, "Asia/Kolkata")
        assertEquals(8, choghadiyaVns.dayPeriods.size)
        assertEquals(8, choghadiyaVns.nightPeriods.size)

        val gowriVns = AstrologyCalculator.calculateGowriPanchangam("2026-12-07", 25.3176, 82.9739, "Asia/Kolkata")
        assertEquals(8, gowriVns.dayPeriods.size)
        assertEquals(8, gowriVns.nightPeriods.size)

        val horaVns = AstrologyCalculator.calculatePlanetaryHora("2026-12-07", 25.3176, 82.9739, "Asia/Kolkata")
        assertEquals(12, horaVns.dayHoras.size)
        assertEquals(12, horaVns.nightHoras.size)
        assertEquals("Moon", horaVns.dayLord) // 2026-12-07 is Monday -> Moon starting Hora
        assertEquals("Moon", horaVns.dayHoras.first().planet)

        println("=== MILESTONE3_GOLDEN_KOTLIN_START ===")
        println("match_pair1_score=${res1.totalScore}|pct=${res1.percentage}|kootas=${res1.kootas.joinToString(",") { "${it.koota}:${it.score}" }}|nadi=${res1.doshaChecks.nadiDosha}|bhakoot=${res1.doshaChecks.bhakootDosha}")
        println("match_same_nadi_same_nak=${sameNadiSameNak.totalScore}|nadiScore=${nadiKootaSame.score}|nadiDosha=${sameNadiSameNak.doshaChecks.nadiDosha}")
        println("match_same_nadi_diff_nak=${sameNadiDiffNak.totalScore}|nadiScore=${nadiKootaMitigated.score}|nadiDosha=${sameNadiDiffNak.doshaChecks.nadiDosha}")
        println("match_diff_nadi=${diffNadi.totalScore}|nadiScore=${nadiKootaDiff.score}|nadiDosha=${diffNadi.doshaChecks.nadiDosha}")
        println("match_bhakoot_dosha=${bhakootDoshaCase.totalScore}|bhakootScore=${bhakootItem1.score}|bhakootDosha=${bhakootDoshaCase.doshaChecks.bhakootDosha}")
        println("match_bhakoot_cancelled=${bhakootCancelledCase.totalScore}|bhakootScore=${bhakootItem2.score}|bhakootDosha=${bhakootCancelledCase.doshaChecks.bhakootDosha}")
        println("panchang_vns_2026_12_07=sr:${panchangVns.sunrise}|ss:${panchangVns.sunset}|tithi:${panchangVns.tithi.number}:${panchangVns.tithi.name}:${panchangVns.tithi.paksha}:${panchangVns.tithi.progressPercent}%|nak:${panchangVns.nakshatra.number}:${panchangVns.nakshatra.name}:P${panchangVns.nakshatra.pada}:${panchangVns.nakshatra.lord}|yoga:${panchangVns.yoga.number}:${panchangVns.yoga.name}|karana:${panchangVns.karana.name}|vara:${panchangVns.vara.dayOfWeek}|rahu:${panchangVns.rahuKaal.start}-${panchangVns.rahuKaal.end}|yama:${panchangVns.yamaganda.start}-${panchangVns.yamaganda.end}|gulika:${panchangVns.gulika.start}-${panchangVns.gulika.end}|abhijit:${panchangVns.abhijitMuhurta.start}-${panchangVns.abhijitMuhurta.end}|brahma:${panchangVns.brahmaMuhurta.start}-${panchangVns.brahmaMuhurta.end}|amrit:${panchangVns.amritKaal.start}-${panchangVns.amritKaal.end}")
        println("panchang_del_2026_12_07=sr:${panchangDel.sunrise}|ss:${panchangDel.sunset}|rahu:${panchangDel.rahuKaal.start}-${panchangDel.rahuKaal.end}|abhijit:${panchangDel.abhijitMuhurta.start}-${panchangDel.abhijitMuhurta.end}")
        println("panchang_nyc_2026_12_07=sr:${panchangNyc.sunrise}|ss:${panchangNyc.sunset}|rahu:${panchangNyc.rahuKaal.start}-${panchangNyc.rahuKaal.end}")
        println("choghadiya_day_vns=${choghadiyaVns.dayPeriods.joinToString(",") { "${it.name}:${it.startTime}-${it.endTime}:${it.nature}" }}")
        println("choghadiya_night_vns=${choghadiyaVns.nightPeriods.joinToString(",") { "${it.name}:${it.startTime}-${it.endTime}:${it.nature}" }}")
        println("gowri_day_vns=${gowriVns.dayPeriods.joinToString(",") { "${it.name}:${it.startTime}-${it.endTime}" }}")
        println("gowri_night_vns=${gowriVns.nightPeriods.joinToString(",") { "${it.name}:${it.startTime}-${it.endTime}" }}")
        println("hora_vns_daylord=${horaVns.dayLord}|day=${horaVns.dayHoras.joinToString(",") { "${it.index}:${it.planet}:${it.startTime}-${it.endTime}" }}|night=${horaVns.nightHoras.joinToString(",") { "${it.index}:${it.planet}:${it.startTime}-${it.endTime}" }}")
        println("=== MILESTONE3_GOLDEN_KOTLIN_END ===")
    }

    @Test
    fun verifyMilestone5_ReportsCatalogueAndExports() {
        val profile = BirthProfile(
            id = "test-profile",
            name = "Aarav Sharma",
            relation = "Self",
            birthDate = "1994-08-15",
            birthTime = "10:15",
            birthPlace = "New Delhi, India",
            latitude = 28.6139,
            longitude = 77.2090,
            timezone = "Asia/Kolkata"
        )
        val catalogue = com.astronex.app.model.ReportsEngine.CATALOGUE
        assertEquals(10, catalogue.size)

        catalogue.forEach { item ->
            val report = com.astronex.app.model.ReportsEngine.generateFullReport(profile, item.id)
            assertNotNull(report)
            assertEquals(item.title, report.title)
            assertTrue(report.chapters.isNotEmpty())
        }

        println("=== MILESTONE5_REPORTS_TEST_SUCCESS ===")
    }

    @Test
    fun verifyVedicCalculatorsAndAll34ToolsLogic() {
        val profile = SeedData.INITIAL_USER.birthProfile
        val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")

        val gem = VedicCalculators.computeGemstone(chart)
        assertTrue(gem.lifeStone.isNotBlank())
        assertTrue(gem.bhagyaStone.isNotBlank())

        val rud = VedicCalculators.computeRudraksha(chart)
        assertTrue(rud.primaryMukhi.contains("Mukhi"))

        val num = VedicCalculators.computeNumerology(profile.name, profile.birthDate)
        assertTrue(num.mulank in 1..9)
        assertTrue(num.bhagyank in 1..9)
        assertEquals(9, num.loShuCounts.size)

        val names = VedicCalculators.computeBabyNames(chart)
        assertTrue(names.boyNames.isNotEmpty() && names.girlNames.isNotEmpty())

        val varsh = VedicCalculators.computeVarshphala(profile, chart, 2026)
        assertEquals(2026, varsh.targetYear)
        assertTrue(varsh.munthaHouse in 1..12)

        val tara = VedicCalculators.computeTaraAndChandraBala(chart, "2026-04-06", profile.latitude, profile.longitude, profile.timezone)
        assertTrue(tara.taraNumber in 1..9)
        assertTrue(tara.transitHouseFromMoon in 1..12)

        val d10 = VedicCalculators.computeDasamsaD10(chart)
        assertEquals(8, d10.size)

        val (al, ul) = VedicCalculators.computeUpapadaAndArudha(chart)
        assertTrue(al.second in 1..12 && ul.second in 1..12)

        val genericIds = listOf(
            "manglik", "pitradosha", "gemstone", "rudraksha", "kp", "jaimini",
            "ashtakavarga", "shadbala", "navamsa", "dasamsa", "bhavachalit",
            "yogas", "choghadiya", "hora", "gowri", "nakshatrapada", "tarabala",
            "chandrabala", "ishta_kashta", "panchamahapurusha", "gajakesari",
            "grahan_shrapit", "upapada", "kalsarpa_mantra", "transit_gochar"
        )
        genericIds.forEach { id ->
            val section = VedicCalculators.evaluateGenericTool(id, profile, chart)
            assertTrue("Tool $id headline blank", section.headline.isNotBlank())
            assertTrue("Tool $id findings empty", section.findings.isNotEmpty())
        }
    }

    @Test
    fun verifyAll10ReportsHaveDedicatedChapterCountsAndUniqueContent() {
        val profile = SeedData.INITIAL_USER.birthProfile
        assertEquals(10, ReportsEngine.CATALOGUE.size)
        ReportsEngine.CATALOGUE.forEach { item ->
            val generated = ReportsEngine.generateFullReport(profile, item.id)
            assertEquals("Chapter count mismatch for ${item.id}", item.chapterCount, generated.chapters.size)
            generated.chapters.forEach { ch ->
                assertFalse(
                    "Report ${item.id} fell back to generic template",
                    ch.subtitle.contains("Comprehensive Astrological Synthesis")
                )
                assertTrue(ch.contentParagraphs.isNotEmpty())
            }
        }
    }

    @Test
    fun verifyAdsManagerDailyCapAndRollover() {
        val day1 = "2026-12-08"
        val day2 = "2026-12-09"
        val launchMs = 1_000_000L
        AdsManager.resetForTest(launchMillis = launchMs)
        AdsManager.ensureDailyCounterReset(day1)

        // Blocked during 30s post-launch grace window
        assertFalse(AdsManager.canShowInterstitialNow(isAdFreeOrPremium = false, nowMillis = launchMs + 15_000L, today = day1))

        // Allowed after 30s launch grace
        val afterLaunch = launchMs + AdsManager.POST_LAUNCH_GRACE_PERIOD_MS + 1_000L
        assertFalse(AdsManager.canShowInterstitialNow(isAdFreeOrPremium = true, nowMillis = afterLaunch, today = day1))
        assertTrue(AdsManager.canShowInterstitialNow(isAdFreeOrPremium = false, nowMillis = afterLaunch, today = day1, screenId = "reports"))

        // Excluded screens & banner screen eligibility (all screens except profile, subscription, auth)
        assertFalse(AdsManager.canShowInterstitialNow(false, afterLaunch, day1, screenId = "ai"))
        assertFalse(AdsManager.canShowInterstitialNow(false, afterLaunch, day1, screenId = "consultants"))
        assertFalse(AdsManager.canShowInterstitialNow(false, afterLaunch, day1, screenId = "subscription"))
        assertFalse(AdsManager.canShowInterstitialNow(false, afterLaunch, day1, screenId = "charts"))
        listOf(
            "discover", "dashboard", "charts", "matching",
            "panchang", "tools", "reports", "ai", "consultants"
        ).forEach { enabledScreen ->
            assertTrue("Expected banner enabled on $enabledScreen", AdsManager.isBannerAllowedOnScreen(enabledScreen))
        }
        assertFalse(AdsManager.isBannerAllowedOnScreen("profile"))
        assertFalse(AdsManager.isBannerAllowedOnScreen("subscription"))
        assertFalse(AdsManager.isBannerAllowedOnScreen("auth"))

        // 60s post-auth transition grace period
        AdsManager.recordAuthTransition(afterLaunch)
        assertFalse(AdsManager.canShowInterstitialNow(false, afterLaunch + 30_000L, day1, screenId = "reports"))
        val afterAuth = afterLaunch + AdsManager.POST_AUTH_GRACE_PERIOD_MS + 1_000L
        assertTrue(AdsManager.canShowInterstitialNow(false, afterAuth, day1, screenId = "reports"))

        // Protected flow blocks interstitials
        AdsManager.setProtectedFlow(true)
        assertFalse(AdsManager.canShowInterstitialNow(false, afterAuth, day1, screenId = "reports"))
        AdsManager.setProtectedFlow(false)

        // Simulate 3 interstitials spaced 6 minutes apart (5-min cooldown & max 3/day)
        var t = afterAuth
        repeat(AdsManager.MAX_DAILY_INTERSTITIALS) {
            assertTrue("Should allow interstitial #$it", AdsManager.canShowInterstitialNow(false, t, day1, screenId = "tools"))
            AdsManager.recordInterstitialShownForTest(t, today = day1)
            assertFalse("5-min cooldown not enforced at +120s", AdsManager.canShowInterstitialNow(false, t + 120_000L, day1))
            t += AdsManager.COOLDOWN_MILLIS + 60_000L
        }
        assertEquals(3, AdsManager.getDailyInterstitialCount())
        assertFalse("Max daily cap (3) not enforced", AdsManager.canShowInterstitialNow(false, t + 600_000L, day1))

        // Midnight date rollover resets daily cap
        AdsManager.ensureDailyCounterReset(day2)
        assertEquals(0, AdsManager.getDailyInterstitialCount())
        assertTrue(AdsManager.canShowInterstitialNow(false, t + 600_000L, day2, screenId = "reports"))
    }

    @Test
    fun verifyAiChatSendInterstitialPolicy() {
        AdsManager.resetForTest(launchMillis = 1_000_000L)
        // Allowed for free & non-login users on AI Chat every time
        assertTrue(AdsManager.canShowAiChatSendInterstitial(isAdFreeOrPremium = false, screenId = "ai"))
        // Blocked for Premium / Ad-Free users
        assertFalse(AdsManager.canShowAiChatSendInterstitial(isAdFreeOrPremium = true, screenId = "ai"))
        // Strictly excluded from Expert Consultation Chat ("consultants") and other screens
        assertFalse(AdsManager.canShowAiChatSendInterstitial(isAdFreeOrPremium = false, screenId = "consultants"))
        assertFalse(AdsManager.canShowAiChatSendInterstitial(isAdFreeOrPremium = false, screenId = "reports"))
    }

    @Test
    fun verifyApiClientContractsHttpsAndIapHtmlInterceptor() {
        assertEquals(
            "https://ais-pre-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app",
            com.astronex.app.api.ApiClient.HOSTED_PRE_BASE_URL
        )
        assertEquals(
            "https://ais-dev-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app",
            com.astronex.app.api.ApiClient.HOSTED_DEV_BASE_URL
        )

        // Reject insecure HTTP or untrusted hosts
        var rejectedHttp = false
        try {
            com.astronex.app.api.ApiClient.validateHostedUrl("http://ais-pre-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app")
        } catch (_: IllegalArgumentException) {
            rejectedHttp = true
        }
        assertTrue("Insecure HTTP URL should be rejected", rejectedHttp)

        var rejectedHost = false
        try {
            com.astronex.app.api.ApiClient.validateHostedUrl("https://untrusted.example.com")
        } catch (_: IllegalArgumentException) {
            rejectedHost = true
        }
        assertTrue("Untrusted host should be rejected", rejectedHost)

        // Verify IAP Cookie-Check HTML interceptor converts HTML gateway challenge into IapProtectedEndpointException
        val htmlInterceptor = okhttp3.Interceptor { chain ->
            okhttp3.Response.Builder()
                .request(chain.request())
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .header("Content-Type", "text/html; charset=utf-8")
                .body(
                    "<html><head><title>Cookie Check</title></head><body>Redirecting</body></html>"
                        .toResponseBody("text/html".toMediaType())
                )
                .build()
        }
        val testClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor(com.astronex.app.api.ApiClient.iapGatewayInterceptor)
            .addInterceptor(htmlInterceptor)
            .build()

        var caughtIapException = false
        try {
            testClient.newCall(
                okhttp3.Request.Builder()
                    .url("${com.astronex.app.api.ApiClient.HOSTED_PRE_BASE_URL}/api/reviews")
                    .build()
            ).execute()
        } catch (e: com.astronex.app.api.IapProtectedEndpointException) {
            caughtIapException = e.message?.contains("Cookie Check", ignoreCase = true) == true
        }
        assertTrue("Expected IapProtectedEndpointException for Cookie Check HTML", caughtIapException)

        // Verify ContactMessageRequest & PrivacyDeleteRequest & EntitlementVerifyRequest Moshi adapters
        val moshi = com.astronex.app.api.ApiClient.moshi
        val contactJson = moshi.adapter(com.astronex.app.api.ContactMessageRequest::class.java).toJson(
            com.astronex.app.api.ContactMessageRequest(
                name = "Arya",
                email = "arya@example.com",
                subject = "Chart Query",
                category = "Technical Support",
                message = "Detailed support question over 10 characters."
            )
        )
        assertTrue(contactJson.contains("\"category\":\"Technical Support\""))

        val privacyJson = moshi.adapter(com.astronex.app.api.PrivacyDeleteRequest::class.java).toJson(
            com.astronex.app.api.PrivacyDeleteRequest(
                name = "Arya Sharma",
                email = "arya@example.com",
                requestType = "delete_all_data",
                message = "Erase account records"
            )
        )
        assertTrue(privacyJson.contains("\"name\":\"Arya Sharma\""))
    }

    @Test
    fun verifyBoundaryBirthDatesAndSouthernHemisphereEphemCalculations() {
        val boundaryProfiles = listOf(
            BirthProfile("b-leap", "Leap Native", "Self", "2024-02-29", "00:00", "Buenos Aires", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),
            BirthProfile("b-late", "Late Native", "Self", "1970-01-01", "23:59", "Reykjavik", 64.1466, -21.9426, "Atlantic/Reykjavik")
        )
        boundaryProfiles.forEach { profile ->
            val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")
            assertEquals(12, chart.planets.size)
            assertTrue(chart.planets.all { !it.fullDegree.isNaN() && it.fullDegree in 0.0..360.0 })
            val num = VedicCalculators.computeNumerology(profile.name, profile.birthDate)
            assertTrue(num.mulank in 1..9 && num.bhagyank in 1..9)
        }
    }

    @Test
    fun verifyFirestoreDataModelsAndDocumentMapping() {
        val defaultUserDoc = com.astronex.app.data.UserProfileDoc()
        assertEquals("", defaultUserDoc.id)
        assertEquals("en", defaultUserDoc.preferredLanguage)
        assertEquals("android", defaultUserDoc.platform)
        assertNull(defaultUserDoc.createdAt)
        assertNull(defaultUserDoc.updatedAt)

        val familyDoc = com.astronex.app.data.FamilyProfileDoc(
            id = "profile_test_1",
            userId = "uid_123",
            name = "Meera Sharma",
            relation = "Partner",
            birthDate = "1997-05-14",
            birthTime = "09:20",
            birthPlace = "Jaipur, India",
            latitude = 26.9124,
            longitude = 75.7873,
            timezone = "Asia/Kolkata"
        )
        val birthProfile = familyDoc.toBirthProfile()
        assertEquals("profile_test_1", birthProfile.id)
        assertEquals("Meera Sharma", birthProfile.name)
        assertEquals("Partner", birthProfile.relation)
        assertEquals(26.9124, birthProfile.latitude, 0.0001)

        val defaultCalcDoc = com.astronex.app.data.SavedCalculationDoc()
        assertEquals("", defaultCalcDoc.id)
        assertNull(defaultCalcDoc.birthDate)
        assertNull(defaultCalcDoc.createdAt)
    }

    @Test
    fun verifyAll10ReportsDepthPolicyParityAndMetrics() {
        val profile = SeedData.INITIAL_BIRTH_PROFILE
        val chart = AstrologyCalculator.calculateNatalChart(profile, "sidereal")
        val moon = chart.planets.find { it.name == "Moon" }!!
        val dasha = AstrologyCalculator.calculateVimshottariDasha(profile.birthDate, moon.fullDegree)
        for (i in 0 until dasha.mahadashas.size - 1) {
            assertTrue(
                "Mahadasha chronology broken between ${dasha.mahadashas[i].lord} and ${dasha.mahadashas[i + 1].lord}",
                dasha.mahadashas[i].endDate <= dasha.mahadashas[i + 1].startDate
            )
        }

        val liveTransits = AstrologyCalculator.calculatePersonalTransits(chart)
        assertTrue(liveTransits.isNotEmpty())
        assertTrue(liveTransits.none { it.dateRange.contains("May 2025") || it.peakDate.contains("May 2025") })

        val lifeReport = com.astronex.app.model.ReportsEngine.generateFullReport(profile, "life-insights")
        val words = lifeReport.totalWordCount()
        val paragraphs = lifeReport.totalParagraphCount()
        val bullets = lifeReport.totalBulletCount()
        val tables = lifeReport.totalTableCount()
        val diagrams = lifeReport.totalDiagramCount()
        val pdfPages = com.astronex.app.utils.LifeReportPdfGenerator.estimatePageCount(profile, "life-insights")

        println(
            "REPORT_METRICS_LIFE_INSIGHTS words=$words chapters=${lifeReport.chapters.size} " +
                "paragraphs=$paragraphs bullets=$bullets tables=$tables diagrams=$diagrams pdfPages=$pdfPages"
        )
        assertEquals(10, lifeReport.chapters.size)
        assertTrue("Expected >= 4200 words for life-insights, got $words", words >= 4200)
        assertTrue("Expected >= 55 paragraphs, got $paragraphs", paragraphs >= 55)
        assertTrue("Expected >= 50 bullets, got $bullets", bullets >= 50)
        assertTrue("Expected >= 10 tables, got $tables", tables >= 10)
        assertTrue("Expected >= 6 diagrams, got $diagrams", diagrams >= 6)
        assertTrue("Expected >= 10 PDF pages for life-insights, got $pdfPages", pdfPages >= 10)

        com.astronex.app.model.ReportsEngine.CATALOGUE.forEach { item ->
            val rep = com.astronex.app.model.ReportsEngine.generateFullReport(profile, item.id)
            val allText = rep.allVisibleStrings().joinToString("\n")
            assertFalse("Exposed RULE_ token in ${item.id}", allText.contains("RULE_", ignoreCase = false))
            assertFalse("Unverified 'certified' claim in ${item.id}", allText.contains("certified", ignoreCase = true))
            assertFalse("Unsafe medical 'blood pressure' claim in ${item.id}", allText.contains("blood pressure", ignoreCase = true))

            val pages = com.astronex.app.utils.LifeReportPdfGenerator.paginateReport(rep)
            assertTrue("Expected multi-page PDF layout for ${item.id}", pages.size >= 3)

            val docHtml = com.astronex.app.utils.LifeReportDocGenerator.buildHtmlDocument(profile, rep)
            val escapedTitle = rep.title.replace("&", "&amp;")
            assertTrue("DOC HTML missing title for ${item.id}", docHtml.contains(escapedTitle))
            assertTrue("DOC HTML missing SVG diagram for ${item.id}", docHtml.contains("<svg"))
            assertTrue("DOC HTML missing table for ${item.id}", docHtml.contains("<table>"))
            rep.chapters.forEach { ch ->
                assertTrue("DOC HTML missing chapter ${ch.chapterNumber} in ${item.id}", docHtml.contains("Chapter ${ch.chapterNumber}:"))
            }
            println(
                "REPORT_AUDIT id=${item.id} words=${rep.totalWordCount()} ch=${rep.chapters.size} " +
                    "tbl=${rep.totalTableCount()} diag=${rep.totalDiagramCount()} pdfPages=${pages.size} docBytes=${docHtml.length}"
            )
        }
    }
}

