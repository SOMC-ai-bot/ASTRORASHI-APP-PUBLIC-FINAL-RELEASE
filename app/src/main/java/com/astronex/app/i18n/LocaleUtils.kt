package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Centralized locale, RTL direction, number/date/time formatting, and Vedic domain-term
 * localization across all 15 supported AstroRashi languages.
 *
 * Canonical domain models (AstrologyCalculator) retain English IDs/strings so calculations
 * and lookups stay deterministic, while presentation, reports, and PDF/DOC layers format
 * through LocaleUtils.
 */
object LocaleUtils {

    fun isRtl(language: LanguageCode): Boolean =
        language == LanguageCode.AR || language == LanguageCode.UR

    fun localeFor(language: LanguageCode): Locale = when (language) {
        LanguageCode.EN -> Locale.US
        LanguageCode.HI -> Locale.forLanguageTag("hi-IN")
        LanguageCode.HINGLISH -> Locale.forLanguageTag("en-IN")
        LanguageCode.BN -> Locale.forLanguageTag("bn-IN")
        LanguageCode.TA -> Locale.forLanguageTag("ta-IN")
        LanguageCode.TE -> Locale.forLanguageTag("te-IN")
        LanguageCode.MR -> Locale.forLanguageTag("mr-IN")
        LanguageCode.GU -> Locale.forLanguageTag("gu-IN")
        LanguageCode.KN -> Locale.forLanguageTag("kn-IN")
        LanguageCode.ML -> Locale.forLanguageTag("ml-IN")
        LanguageCode.PA -> Locale.forLanguageTag("pa-IN")
        LanguageCode.OR -> Locale.forLanguageTag("or-IN")
        LanguageCode.AS -> Locale.forLanguageTag("as-IN")
        LanguageCode.UR -> Locale.forLanguageTag("ur-PK")
        LanguageCode.AR -> Locale.forLanguageTag("ar-SA")
    }

    fun formatInt(value: Int, language: LanguageCode): String {
        if (language == LanguageCode.EN || language == LanguageCode.HINGLISH) {
            return value.toString()
        }
        return try {
            NumberFormat.getIntegerInstance(localeFor(language)).format(value)
        } catch (_: Throwable) {
            value.toString()
        }
    }

    fun formatDecimal(value: Double, decimals: Int = 1, language: LanguageCode): String {
        return try {
            val nf = NumberFormat.getNumberInstance(localeFor(language)).apply {
                minimumFractionDigits = decimals
                maximumFractionDigits = decimals
            }
            nf.format(value)
        } catch (_: Throwable) {
            "%.${decimals}f".format(Locale.US, value)
        }
    }

    fun formatPercent(value: Int, language: LanguageCode): String {
        return try {
            if (language == LanguageCode.EN || language == LanguageCode.HINGLISH) {
                "$value%"
            } else {
                val nf = NumberFormat.getPercentInstance(localeFor(language)).apply {
                    maximumFractionDigits = 0
                }
                nf.format(value / 100.0)
            }
        } catch (_: Throwable) {
            "$value%"
        }
    }

    fun formatDate(isoDate: String, language: LanguageCode): String {
        val clean = isoDate.trim()
        if (clean.isEmpty()) return clean
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val parsed = parser.parse(clean) ?: return clean
            if (language == LanguageCode.EN) {
                SimpleDateFormat("dd MMM yyyy", Locale.US).format(parsed)
            } else {
                DateFormat.getDateInstance(DateFormat.MEDIUM, localeFor(language)).format(parsed)
            }
        } catch (_: Throwable) {
            clean
        }
    }

    fun formatTime(hhMm: String, language: LanguageCode): String {
        val clean = hhMm.trim()
        if (clean.isEmpty()) return clean
        return try {
            val parts = clean.split(":")
            if (parts.size < 2) return clean
            val hour = parts[0].toInt()
            val minute = parts[1].take(2).toInt()
            if (hour !in 0..23 || minute !in 0..59) return clean
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
            }
            val pattern = when (language) {
                LanguageCode.EN, LanguageCode.HINGLISH -> "hh:mm a"
                LanguageCode.AR, LanguageCode.UR -> "hh:mm a"
                else -> "HH:mm"
            }
            SimpleDateFormat(pattern, localeFor(language)).format(cal.time)
        } catch (_: Throwable) {
            clean
        }
    }

    fun formatDegreeMinute(degree: Int, minute: Int, language: LanguageCode): String {
        return "${formatInt(degree, language)}° ${formatInt(minute, language)}'"
    }

    private val signTranslations: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Aries" to "मेष", "Taurus" to "वृषभ", "Gemini" to "मिथुन", "Cancer" to "कर्क",
            "Leo" to "सिंह", "Virgo" to "कन्या", "Libra" to "तुला", "Scorpio" to "वृश्चिक",
            "Sagittarius" to "धनु", "Capricorn" to "मकर", "Aquarius" to "कुंभ", "Pisces" to "मीन"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Aries" to "Mesh (Aries)", "Taurus" to "Vrishabh (Taurus)", "Gemini" to "Mithun (Gemini)",
            "Cancer" to "Kark (Cancer)", "Leo" to "Simha (Leo)", "Virgo" to "Kanya (Virgo)",
            "Libra" to "Tula (Libra)", "Scorpio" to "Vrishchik (Scorpio)", "Sagittarius" to "Dhanu (Sagittarius)",
            "Capricorn" to "Makar (Capricorn)", "Aquarius" to "Kumbh (Aquarius)", "Pisces" to "Meen (Pisces)"
        ),
        LanguageCode.BN to mapOf(
            "Aries" to "মেষ", "Taurus" to "বৃষ", "Gemini" to "মিথুন", "Cancer" to "কর্কট",
            "Leo" to "সিংহ", "Virgo" to "কন্যা", "Libra" to "তুলা", "Scorpio" to "বৃশ্চিক",
            "Sagittarius" to "ধনু", "Capricorn" to "মকর", "Aquarius" to "কুম্ভ", "Pisces" to "মীন"
        ),
        LanguageCode.TA to mapOf(
            "Aries" to "மேஷம்", "Taurus" to "ரிஷபம்", "Gemini" to "மிதுனம்", "Cancer" to "கடகம்",
            "Leo" to "சிம்மம்", "Virgo" to "கன்னி", "Libra" to "துலாம்", "Scorpio" to "விருச்சிகம்",
            "Sagittarius" to "தனுசு", "Capricorn" to "மகரம்", "Aquarius" to "கும்பம்", "Pisces" to "மீனம்"
        ),
        LanguageCode.TE to mapOf(
            "Aries" to "మేషం", "Taurus" to "వృషభం", "Gemini" to "మిథునం", "Cancer" to "కర్కాటకం",
            "Leo" to "సింహం", "Virgo" to "కన్య", "Libra" to "తుల", "Scorpio" to "వృశ్చికం",
            "Sagittarius" to "ధనుస్సు", "Capricorn" to "మకరం", "Aquarius" to "కుంభం", "Pisces" to "మీనం"
        ),
        LanguageCode.MR to mapOf(
            "Aries" to "मेष", "Taurus" to "वृषभ", "Gemini" to "मिथुन", "Cancer" to "कर्क",
            "Leo" to "सिंह", "Virgo" to "कन्या", "Libra" to "तुळ", "Scorpio" to "वृश्चिक",
            "Sagittarius" to "धनु", "Capricorn" to "मकर", "Aquarius" to "कुंभ", "Pisces" to "मीन"
        ),
        LanguageCode.GU to mapOf(
            "Aries" to "મેષ", "Taurus" to "વૃષભ", "Gemini" to "મિથુન", "Cancer" to "કર્ક",
            "Leo" to "સિંહ", "Virgo" to "કન્યા", "Libra" to "તુલા", "Scorpio" to "વૃશ્ચિક",
            "Sagittarius" to "ધન", "Capricorn" to "મકર", "Aquarius" to "કુંભ", "Pisces" to "મીન"
        ),
        LanguageCode.KN to mapOf(
            "Aries" to "ಮೇಷ", "Taurus" to "ವೃಷಭ", "Gemini" to "ಮಿಥುನ", "Cancer" to "ಕರ್ಕಾಟಕ",
            "Leo" to "ಸಿಂಹ", "Virgo" to "ಕನ್ಯಾ", "Libra" to "ತುಲಾ", "Scorpio" to "ವೃಶ್ಚಿಕ",
            "Sagittarius" to "ಧನು", "Capricorn" to "ಮಕರ", "Aquarius" to "ಕುಂಭ", "Pisces" to "ಮೀನ"
        ),
        LanguageCode.ML to mapOf(
            "Aries" to "മേടം", "Taurus" to "ഇടവം", "Gemini" to "മിഥുനം", "Cancer" to "കർക്കടകം",
            "Leo" to "ചിങ്ങം", "Virgo" to "കന്നി", "Libra" to "തുലാം", "Scorpio" to "വൃശ്ചികം",
            "Sagittarius" to "ധനു", "Capricorn" to "മകരം", "Aquarius" to "കുംഭം", "Pisces" to "മീനം"
        ),
        LanguageCode.PA to mapOf(
            "Aries" to "ਮੇਖ", "Taurus" to "ਬ੍ਰਿਖ", "Gemini" to "ਮਿਥੁਨ", "Cancer" to "ਕਰਕ",
            "Leo" to "ਸਿੰਘ", "Virgo" to "ਕੰਨਿਆ", "Libra" to "ਤੁਲਾ", "Scorpio" to "ਬ੍ਰਿਸ਼ਚਕ",
            "Sagittarius" to "ਧਨੁ", "Capricorn" to "ਮਕਰ", "Aquarius" to "ਕੁੰਭ", "Pisces" to "ਮੀਨ"
        ),
        LanguageCode.OR to mapOf(
            "Aries" to "ମେଷ", "Taurus" to "ବୃଷ", "Gemini" to "ମିଥୁନ", "Cancer" to "କର୍କଟ",
            "Leo" to "ସିଂହ", "Virgo" to "କନ୍ୟା", "Libra" to "ତୁଳା", "Scorpio" to "ବିଛା",
            "Sagittarius" to "ଧନୁ", "Capricorn" to "ମକର", "Aquarius" to "କୁମ୍ଭ", "Pisces" to "ମୀନ"
        ),
        LanguageCode.AS to mapOf(
            "Aries" to "মেষ", "Taurus" to "বৃষ", "Gemini" to "মিথুন", "Cancer" to "কৰ্কট",
            "Leo" to "সিংহ", "Virgo" to "কন্যা", "Libra" to "তুলা", "Scorpio" to "বৃশ্চিক",
            "Sagittarius" to "ধনু", "Capricorn" to "মকৰ", "Aquarius" to "কুম্ভ", "Pisces" to "মীন"
        ),
        LanguageCode.UR to mapOf(
            "Aries" to "حمل", "Taurus" to "ثور", "Gemini" to "جوزا", "Cancer" to "سرطان",
            "Leo" to "اسد", "Virgo" to "سنبلہ", "Libra" to "میزان", "Scorpio" to "عقرب",
            "Sagittarius" to "قوس", "Capricorn" to "جدی", "Aquarius" to "دلو", "Pisces" to "حوت"
        ),
        LanguageCode.AR to mapOf(
            "Aries" to "الحمل", "Taurus" to "الثور", "Gemini" to "الجوزاء", "Cancer" to "السرطان",
            "Leo" to "الأسد", "Virgo" to "العذراء", "Libra" to "الميزان", "Scorpio" to "العقرب",
            "Sagittarius" to "القوس", "Capricorn" to "الجدي", "Aquarius" to "الدلو", "Pisces" to "الحوت"
        )
    )

    fun translateSign(sign: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return sign
        val clean = sign.trim()
        return signTranslations[language]?.get(clean) ?: clean
    }

    private val planetTranslations: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Sun" to "सूर्य", "Moon" to "चंद्रमा", "Mars" to "मंगल", "Mercury" to "बुध",
            "Jupiter" to "बृहस्पति", "Venus" to "शुक्र", "Saturn" to "शनि",
            "Rahu" to "राहु", "Ketu" to "केतु", "Ascendant" to "लग्न"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Sun" to "Surya (Sun)", "Moon" to "Chandra (Moon)", "Mars" to "Mangal (Mars)",
            "Mercury" to "Budh (Mercury)", "Jupiter" to "Guru (Jupiter)", "Venus" to "Shukra (Venus)",
            "Saturn" to "Shani (Saturn)", "Rahu" to "Rahu", "Ketu" to "Ketu", "Ascendant" to "Lagna"
        ),
        LanguageCode.BN to mapOf(
            "Sun" to "সূর্য", "Moon" to "চন্দ্র", "Mars" to "মঙ্গল", "Mercury" to "বুধ",
            "Jupiter" to "বৃহস্পতি", "Venus" to "শুক্র", "Saturn" to "শনি",
            "Rahu" to "রাহু", "Ketu" to "কেতু", "Ascendant" to "লগ্ন"
        ),
        LanguageCode.TA to mapOf(
            "Sun" to "சூரியன்", "Moon" to "சந்திரன்", "Mars" to "செவ்வாய்", "Mercury" to "புதன்",
            "Jupiter" to "குரு", "Venus" to "சுக்கிரன்", "Saturn" to "சனி",
            "Rahu" to "ராகு", "Ketu" to "கேது", "Ascendant" to "லக்னம்"
        ),
        LanguageCode.TE to mapOf(
            "Sun" to "సూర్యుడు", "Moon" to "చంద్రుడు", "Mars" to "కుజుడు", "Mercury" to "బుధుడు",
            "Jupiter" to "గురువు", "Venus" to "శుక్రుడు", "Saturn" to "శని",
            "Rahu" to "రాహువు", "Ketu" to "కేతువు", "Ascendant" to "లగ్నం"
        ),
        LanguageCode.MR to mapOf(
            "Sun" to "सूर्य", "Moon" to "चंद्र", "Mars" to "मंगळ", "Mercury" to "बुध",
            "Jupiter" to "गुरू", "Venus" to "शुक्र", "Saturn" to "शनि",
            "Rahu" to "राहू", "Ketu" to "केतू", "Ascendant" to "लग्न"
        ),
        LanguageCode.GU to mapOf(
            "Sun" to "સૂર્ય", "Moon" to "ચંદ્ર", "Mars" to "મંગળ", "Mercury" to "બુધ",
            "Jupiter" to "ગુરુ", "Venus" to "શુક્ર", "Saturn" to "શનિ",
            "Rahu" to "રાહુ", "Ketu" to "કેતુ", "Ascendant" to "લગ્ન"
        ),
        LanguageCode.KN to mapOf(
            "Sun" to "ಸೂರ್ಯ", "Moon" to "ಚಂದ್ರ", "Mars" to "ಮಂಗಳ", "Mercury" to "ಬುಧ",
            "Jupiter" to "ಗುರು", "Venus" to "ಶುಕ್ರ", "Saturn" to "ಶನಿ",
            "Rahu" to "ರಾಹು", "Ketu" to "ಕೇತು", "Ascendant" to "ಲಗ್ನ"
        ),
        LanguageCode.ML to mapOf(
            "Sun" to "സൂര്യൻ", "Moon" to "ചന്ദ്രൻ", "Mars" to "ചൊവ്വ", "Mercury" to "ബുധൻ",
            "Jupiter" to "വ്യാഴം", "Venus" to "ശുക്രൻ", "Saturn" to "ശനി",
            "Rahu" to "രാഹു", "Ketu" to "കേതു", "Ascendant" to "ലഗ്നം"
        ),
        LanguageCode.PA to mapOf(
            "Sun" to "ਸੂਰਜ", "Moon" to "ਚੰਦਰਮਾ", "Mars" to "ਮੰਗਲ", "Mercury" to "ਬੁੱਧ",
            "Jupiter" to "ਬ੍ਰਹਿਸਪਤੀ", "Venus" to "ਸ਼ੁੱਕਰ", "Saturn" to "ਸ਼ਨੀ",
            "Rahu" to "ਰਾਹੂ", "Ketu" to "ਕੇਤੂ", "Ascendant" to "ਲਗਨ"
        ),
        LanguageCode.OR to mapOf(
            "Sun" to "ସୂର୍ଯ୍ୟ", "Moon" to "ଚନ୍ଦ୍ର", "Mars" to "ମଙ୍ଗଳ", "Mercury" to "ବୁଧ",
            "Jupiter" to "ବୃହସ୍ପତି", "Venus" to "ଶୁକ୍ର", "Saturn" to "ଶନି",
            "Rahu" to "ରାହୁ", "Ketu" to "କେତୁ", "Ascendant" to "ଲଗ୍ନ"
        ),
        LanguageCode.AS to mapOf(
            "Sun" to "সূৰ্য", "Moon" to "চন্দ্ৰ", "Mars" to "মংগল", "Mercury" to "বুধ",
            "Jupiter" to "বৃহস্পতি", "Venus" to "শুক্ৰ", "Saturn" to "শনি",
            "Rahu" to "ৰাহু", "Ketu" to "কেতু", "Ascendant" to "লগ্ন"
        ),
        LanguageCode.UR to mapOf(
            "Sun" to "شمس", "Moon" to "قمر", "Mars" to "مریخ", "Mercury" to "عطارد",
            "Jupiter" to "مشتری", "Venus" to "زہرہ", "Saturn" to "زحل",
            "Rahu" to "راہو", "Ketu" to "کیتو", "Ascendant" to "طالع"
        ),
        LanguageCode.AR to mapOf(
            "Sun" to "الشمس", "Moon" to "القمر", "Mars" to "المريخ", "Mercury" to "عطارد",
            "Jupiter" to "المشتري", "Venus" to "الزهرة", "Saturn" to "زحل",
            "Rahu" to "راهو", "Ketu" to "كيتو", "Ascendant" to "الطالع"
        )
    )

    fun translatePlanet(planet: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return planet
        val clean = planet.trim()
        return planetTranslations[language]?.get(clean) ?: clean
    }

    fun translateGender(gender: String?, language: LanguageCode): String {
        return when (gender?.trim()?.lowercase()) {
            "male" -> AppI18n.t(language, "gender.male")
            "female" -> AppI18n.t(language, "gender.female")
            "other" -> AppI18n.t(language, "gender.other")
            else -> AppI18n.t(language, "gender.not_selected")
        }
    }

    fun translateDignity(dignity: String, language: LanguageCode): String {
        return when (dignity.trim().lowercase()) {
            "exalted" -> AppI18n.t(language, "dignity.exalted")
            "domicile", "own sign" -> AppI18n.t(language, "dignity.domicile")
            "debilitated" -> AppI18n.t(language, "dignity.debilitated")
            "neutral" -> AppI18n.t(language, "dignity.neutral")
            "retrograde" -> AppI18n.t(language, "dignity.retrograde")
            "combust" -> AppI18n.t(language, "dignity.combust")
            else -> dignity
        }
    }

    fun translateElement(element: String, language: LanguageCode): String {
        return when (element.trim().lowercase()) {
            "fire" -> AppI18n.t(language, "element.fire")
            "earth" -> AppI18n.t(language, "element.earth")
            "air" -> AppI18n.t(language, "element.air")
            "water" -> AppI18n.t(language, "element.water")
            else -> element
        }
    }

    fun translateModality(modality: String, language: LanguageCode): String {
        return when (modality.trim().lowercase()) {
            "cardinal" -> AppI18n.t(language, "modality.cardinal")
            "fixed" -> AppI18n.t(language, "modality.fixed")
            "mutable" -> AppI18n.t(language, "modality.mutable")
            else -> modality
        }
    }

    fun translateKootaName(koota: String, language: LanguageCode): String {
        return when (koota.trim().lowercase()) {
            "varna" -> AppI18n.t(language, "koota.varna")
            "vashya" -> AppI18n.t(language, "koota.vashya")
            "tara" -> AppI18n.t(language, "koota.tara")
            "yoni" -> AppI18n.t(language, "koota.yoni")
            "graha maitri" -> AppI18n.t(language, "koota.graha_maitri")
            "gana" -> AppI18n.t(language, "koota.gana")
            "bhakoot" -> AppI18n.t(language, "koota.bhakoot")
            "nadi" -> AppI18n.t(language, "koota.nadi")
            else -> koota
        }
    }

    fun translateKootaArea(area: String, language: LanguageCode): String {
        val lower = area.trim().lowercase()
        return when {
            lower.contains("spiritual") || lower.contains("work") -> AppI18n.t(language, "koota.area.varna")
            lower.contains("attraction") || lower.contains("dominance") -> AppI18n.t(language, "koota.area.vashya")
            lower.contains("destiny") || lower.contains("health") && !lower.contains("progeny") -> AppI18n.t(language, "koota.area.tara")
            lower.contains("intimacy") || lower.contains("chemistry") -> AppI18n.t(language, "koota.area.yoni")
            lower.contains("mental") || lower.contains("friendship") -> AppI18n.t(language, "koota.area.graha_maitri")
            lower.contains("temperament") -> AppI18n.t(language, "koota.area.gana")
            lower.contains("emotional") || lower.contains("prosperity") -> AppI18n.t(language, "koota.area.bhakoot")
            lower.contains("progeny") || lower.contains("genetic") -> AppI18n.t(language, "koota.area.nadi")
            else -> area
        }
    }

    fun translateDoshaSeverity(severity: String, language: LanguageCode): String {
        return when (severity.trim().lowercase()) {
            "none", "absent", "clear" -> AppI18n.t(language, "dosha.status.clear")
            "mild", "low" -> AppI18n.t(language, "dosha.status.mild")
            "moderate" -> AppI18n.t(language, "dosha.status.moderate")
            "high", "strong", "severe" -> AppI18n.t(language, "dosha.status.strong")
            "active" -> AppI18n.t(language, "dosha.status.active")
            "inactive" -> AppI18n.t(language, "dosha.status.inactive")
            "present" -> AppI18n.t(language, "dosha.status.present")
            else -> severity
        }
    }

    fun translatePanchangNature(nature: String, language: LanguageCode): String {
        return when (nature.trim().lowercase()) {
            "good", "auspicious" -> AppI18n.t(language, "panchang.nature_auspicious")
            "neutral" -> AppI18n.t(language, "panchang.nature_neutral")
            "avoid", "inauspicious" -> AppI18n.t(language, "panchang.nature_inauspicious")
            else -> nature
        }
    }

    fun translatePaksha(paksha: String, language: LanguageCode): String {
        return when (paksha.trim().lowercase()) {
            "shukla" -> AppI18n.t(language, "panchang.paksha_shukla")
            "krishna" -> AppI18n.t(language, "panchang.paksha_krishna")
            else -> paksha
        }
    }

    fun translateWeekday(weekday: String, language: LanguageCode): String {
        val idx = listOf("sunday", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday")
            .indexOf(weekday.trim().lowercase())
        if (idx < 0) return weekday
        val cal = Calendar.getInstance().apply { set(Calendar.DAY_OF_WEEK, idx + 1) }
        return try {
            SimpleDateFormat("EEEE", localeFor(language)).format(cal.time)
        } catch (_: Throwable) {
            weekday
        }
    }

    fun translateNakshatra(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTables.nakshatras[language]?.get(clean) ?: clean
    }

    fun translateTithi(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        val bases = LocaleDomainTables.tithiBases[language] ?: return clean
        return when {
            clean.startsWith("Shukla ", ignoreCase = true) -> {
                val base = clean.removePrefix("Shukla ").trim()
                val pakshaLoc = translatePaksha("Shukla", language)
                val baseLoc = bases[base] ?: base
                "$pakshaLoc $baseLoc"
            }
            clean.startsWith("Krishna ", ignoreCase = true) -> {
                val base = clean.removePrefix("Krishna ").trim()
                val pakshaLoc = translatePaksha("Krishna", language)
                val baseLoc = bases[base] ?: base
                "$pakshaLoc $baseLoc"
            }
            clean.startsWith("Purnima", ignoreCase = true) -> bases["Purnima"] ?: clean
            clean.startsWith("Amavasya", ignoreCase = true) -> bases["Amavasya"] ?: clean
            else -> bases[clean] ?: clean
        }
    }

    fun translateYogaName(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTablesExtra.nityaYogas[language]?.get(clean) ?: clean
    }

    fun translateKarana(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTables.karanas[language]?.get(clean) ?: clean
    }

    fun translateChoghadiyaName(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTables.choghadiyaNames[language]?.get(clean) ?: clean
    }

    fun translateGowriName(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTables.gowriNames[language]?.get(clean) ?: clean
    }

    fun translateSpecialYoga(name: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return name
        val clean = name.trim()
        return LocaleDomainTables.specialYogas[language]?.get(clean) ?: clean
    }

    fun translateRelation(relation: String, language: LanguageCode): String {
        if (language == LanguageCode.EN) return relation
        val clean = relation.trim()
        return LocaleDomainTables.relations[language]?.entries
            ?.firstOrNull { it.key.equals(clean, ignoreCase = true) }
            ?.value ?: clean
    }

    fun translateHouseTheme(houseNumber: Int, language: LanguageCode): String {
        val enFallback = com.astronex.app.data.AstrologyCalculator.HOUSE_THEMES
            .getOrElse(houseNumber - 1) { "House $houseNumber" }
        if (language == LanguageCode.EN) return enFallback
        return LocaleDomainTablesExtra.houseThemes[language]
            ?.getOrElse(houseNumber - 1) { enFallback } ?: enFallback
    }
}

