package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * 15-language strings for the Vedic Analysis Suite panels and 4-page Birth Chart PDF Modal.
 * Keeps `ChartsUiTranslations.kt` concise while guaranteeing zero hardcoded English leaks.
 */
object ChartsPanelTranslations {

    fun starLordDeityLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "STAR LORD & DEITY"
        LanguageCode.HI -> "नक्षत्र स्वामी एवं देवता"
        LanguageCode.HINGLISH -> "NAKSHATRA LORD & DEITY"
        LanguageCode.BN -> "নক্ষত্র অধিপতি ও দেবতা"
        LanguageCode.TA -> "நட்சத்திர அதிபதி & தெய்வம்"
        LanguageCode.TE -> "నక్షత్రాధిపతి & దేవత"
        LanguageCode.MR -> "नक्षत्र स्वामी व देवता"
        LanguageCode.GU -> "નક્ષત્ર સ્વામી અને દેવતા"
        LanguageCode.KN -> "ನಕ್ಷತ್ರಾಧಿಪತಿ ಮತ್ತು ದೇವತೆ"
        LanguageCode.ML -> "നക്ഷത്രാധിപൻ & ദേവത"
        LanguageCode.PA -> "ਨਛੱਤਰ ਸੁਆਮੀ ਅਤੇ ਦੇਵਤਾ"
        LanguageCode.OR -> "ନକ୍ଷତ୍ର ସ୍ୱାମୀ ଓ ଦେବତା"
        LanguageCode.AS -> "নক্ষত্ৰ অধিপতি আৰু দেৱতা"
        LanguageCode.UR -> "نکشتر مالک اور دیوتا"
        LanguageCode.AR -> "رب المنزلة والإله الحامي"
    }

    fun speedLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "SPEED (°/DAY)"
        LanguageCode.HI -> "गति (°/दिन)"
        LanguageCode.HINGLISH -> "SPEED (°/DAY)"
        LanguageCode.BN -> "গতি (°/দিন)"
        LanguageCode.TA -> "வேகம் (°/நாள்)"
        LanguageCode.TE -> "వేగం (°/రోజు)"
        LanguageCode.MR -> "वेग (°/दिवस)"
        LanguageCode.GU -> "ગતિ (°/દિવસ)"
        LanguageCode.KN -> "ವೇಗ (°/ದಿನ)"
        LanguageCode.ML -> "വേഗത (°/ദിവസം)"
        LanguageCode.PA -> "ਰਫ਼ਤਾਰ (°/ਦਿਨ)"
        LanguageCode.OR -> "ଗତି (°/ଦିନ)"
        LanguageCode.AS -> "গতি (°/দিন)"
        LanguageCode.UR -> "رفتار (°/یوم)"
        LanguageCode.AR -> "السرعة (°/يوم)"
    }

    fun dashaSummarySubtitle(nak: String, lord: String, yrs: Double, lang: LanguageCode): String {
        val locNak = LocaleUtils.translateNakshatra(nak, lang)
        val locLord = LocaleUtils.translatePlanet(lord, lang)
        val dec = LocaleUtils.formatDecimal(yrs, 2, lang)
        val yrUnit = AppI18n.t(lang, "common.yrs")
        return when (lang) {
            LanguageCode.EN -> "Birth Star: $locNak (Lord: $locLord) • Balance at Birth: $dec $yrUnit"
            LanguageCode.HI -> "जन्म नक्षत्र: $locNak (स्वामी: $locLord) • जन्म शेष: $dec $yrUnit"
            LanguageCode.HINGLISH -> "Janam Nakshatra: $locNak (Lord: $locLord) • Balance: $dec $yrUnit"
            LanguageCode.BN -> "জন্ম নক্ষত্র: $locNak (অধিপতি: $locLord) • জন্মে অবশিষ্ট: $dec $yrUnit"
            LanguageCode.TA -> "ஜென்ம நட்சத்திரம்: $locNak (அதிபதி: $locLord) • பிறப்பு இருப்பு: $dec $yrUnit"
            LanguageCode.TE -> "జన్మ నక్షత్రం: $locNak (అధిపతి: $locLord) • జనన శేషం: $dec $yrUnit"
            LanguageCode.MR -> "जन्म नक्षत्र: $locNak (स्वामी: $locLord) • जन्म शिल्लक: $dec $yrUnit"
            LanguageCode.GU -> "જન્મ નક્ષત્ર: $locNak (સ્વામી: $locLord) • જન્મ બાકી: $dec $yrUnit"
            LanguageCode.KN -> "ಜನ್ಮ ನಕ್ಷತ್ರ: $locNak (ಅಧಿಪತಿ: $locLord) • ಜನನ ಶೇಷ: $dec $yrUnit"
            LanguageCode.ML -> "ജന്മനക്ഷത്രം: $locNak (അധിപൻ: $locLord) • ശിഷ്ടദശ: $dec $yrUnit"
            LanguageCode.PA -> "ਜਨਮ ਨਛੱਤਰ: $locNak (ਸੁਆਮੀ: $locLord) • ਜਨਮ ਬਕਾਇਆ: $dec $yrUnit"
            LanguageCode.OR -> "ଜନ୍ମ ନକ୍ଷତ୍ର: $locNak (ସ୍ୱାମୀ: $locLord) • ଜନ୍ମ ଶେଷ: $dec $yrUnit"
            LanguageCode.AS -> "জন্ম নক্ষত্ৰ: $locNak (স্বামী: $locLord) • জন্ম বাকী: $dec $yrUnit"
            LanguageCode.UR -> "پیدائشی نکشتر: $locNak (حاکم: $locLord) • بقیہ مدت: $dec $yrUnit"
            LanguageCode.AR -> "منزلة الميلاد: $locNak (الحاكم: $locLord) • المتبقي عند الميلاد: $dec $yrUnit"
        }
    }

    fun level1Maha(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "LEVEL 1: MAHADASHA (MAJOR PERIODS — TAP TO DRILL DOWN)"
        LanguageCode.HI -> "स्तर १: महादशा (मुख्य काल — विस्तार हेतु टैप करें)"
        LanguageCode.HINGLISH -> "LEVEL 1: MAHADASHA (TAP KARKE DETAILS DEKHEIN)"
        LanguageCode.BN -> "ধাপ ১: মহাদশা (প্রধান অধ্যায় — বিস্তারিত দেখতে ট্যাপ করুন)"
        LanguageCode.TA -> "நிலை 1: மகா தசை (முக்கிய காலங்கள்)"
        LanguageCode.TE -> "స్థాయి 1: మహాదశ (ప్రధాన దశలు)"
        LanguageCode.MR -> "स्तर १: महादशा (मुख्य कालावधी)"
        LanguageCode.GU -> "સ્તર ૧: મહાદશા (મુખ્ય સમયગાળો)"
        LanguageCode.KN -> "ಹಂತ 1: ಮಹಾದಶಾ (ಪ್ರಮುಖ ಅವಧಿ)"
        LanguageCode.ML -> "ഘട്ടം 1: മഹാദശ (പ്രധാന കാലഘട്ടം)"
        LanguageCode.PA -> "ਪੱਧਰ 1: ਮਹਾਂਦਸ਼ਾ (ਮੁੱਖ ਦੌਰ)"
        LanguageCode.OR -> "ସ୍ତର ୧: ମହାଦଶା (ମୁଖ୍ୟ ସମୟ)"
        LanguageCode.AS -> "স্তৰ ১: মহাদশা (মুখ্য কাল)"
        LanguageCode.UR -> "درجہ 1: مہادشا (بڑے ادوار)"
        LanguageCode.AR -> "المستوى 1: ماهادشا (الفترات الرئيسية)"
    }

    fun level2Antar(mahaLord: String, lang: LanguageCode): String {
        val lord = LocaleUtils.translatePlanet(mahaLord, lang)
        return when (lang) {
            LanguageCode.EN -> "LEVEL 2: ${mahaLord.uppercase()} MAHADASHA → ANTARDASHA SUB-PERIODS"
            LanguageCode.HI -> "स्तर २: $lord महादशा → अंतर्दशा उप-काल"
            LanguageCode.HINGLISH -> "LEVEL 2: $lord MAHADASHA → ANTARDASHA"
            LanguageCode.BN -> "ধাপ ২: $lord মহাদশা → অন্তর্দশা উপ-অধ্যায়"
            LanguageCode.TA -> "நிலை 2: $lord மகா தசை → அந்தர் தசை"
            LanguageCode.TE -> "స్థాయి 2: $lord మహాదశ → అంతర్దశ"
            LanguageCode.MR -> "स्तर २: $lord महादशा → अंतर्दशा"
            LanguageCode.GU -> "સ્તર ૨: $lord મહાદશા → અંતર્દશા"
            LanguageCode.KN -> "ಹಂತ 2: $lord ಮಹಾದಶಾ → ಅಂತರ್ದಶಾ"
            LanguageCode.ML -> "ഘട്ടം 2: $lord മഹാദശ → അപഹാരം"
            LanguageCode.PA -> "ਪੱਧਰ 2: $lord ਮਹਾਂਦਸ਼ਾ → ਅੰਤਰਦਸ਼ਾ"
            LanguageCode.OR -> "ସ୍ତର ୨: $lord ମହାଦଶା → ଅନ୍ତର୍ଦଶା"
            LanguageCode.AS -> "স্তৰ ২: $lord মহাদশা → অন্তৰ্দশা"
            LanguageCode.UR -> "درجہ 2: $lord مہادشا ← انتردشا"
            LanguageCode.AR -> "المستوى 2: داشا $lord ← الفترات الفرعية"
        }
    }

    fun level3Praty(mahaLord: String, antarLord: String, lang: LanguageCode): String {
        val m = LocaleUtils.translatePlanet(mahaLord, lang)
        val a = LocaleUtils.translatePlanet(antarLord, lang)
        return when (lang) {
            LanguageCode.EN -> "LEVEL 3: ${mahaLord.uppercase()} / ${antarLord.uppercase()} → PRATYANTARDASHA MICRO-PERIODS"
            LanguageCode.HI -> "स्तर ३: $m / $a → प्रत्यंतर्दशा सूक्ष्म काल"
            LanguageCode.HINGLISH -> "LEVEL 3: $m / $a → PRATYANTARDASHA"
            LanguageCode.BN -> "ধাপ ৩: $m / $a → প্রত্যন্তর্দশা সূক্ষ্ম কাল"
            LanguageCode.TA -> "நிலை 3: $m / $a → பிரத்யந்தர தசை"
            LanguageCode.TE -> "స్థాయి 3: $m / $a → ప్రత్యంతర్దశ"
            LanguageCode.MR -> "स्तर ३: $m / $a → प्रत्यंतर्दशा"
            LanguageCode.GU -> "સ્તર ૩: $m / $a → પ્રત્યંતર્દશા"
            LanguageCode.KN -> "ಹಂತ 3: $m / $a → ಪ್ರತ್ಯಂತರ್ದಶಾ"
            LanguageCode.ML -> "ഘട്ടം 3: $m / $a → പ്രത്യന്തരദശ"
            LanguageCode.PA -> "ਪੱਧਰ 3: $m / $a → ਪ੍ਰਤਯੰਤਰਦਸ਼ਾ"
            LanguageCode.OR -> "ସ୍ତର ୩: $m / $a → ପ୍ରତ୍ୟନ୍ତର୍ଦଶା"
            LanguageCode.AS -> "স্তৰ ৩: $m / $a → প্ৰত্যন্তৰ্দশা"
            LanguageCode.UR -> "درجہ 3: $m / $a ← پرتینتر دشا"
            LanguageCode.AR -> "المستوى 3: $m / $a ← الفترات الدقيقة"
        }
    }

    fun currentLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "CURRENT"
        else -> AppI18n.t(lang, "panchang.current_now")
    }

    fun noYogasText(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Balanced Parashari Configuration — Planets form steady elemental support without extreme volatility."
        LanguageCode.HI -> "संतुलित पराशरी विन्यास — ग्रह अत्यधिक अस्थिरता के बिना स्थिर तत्व समर्थन प्रदान करते हैं।"
        LanguageCode.HINGLISH -> "Santulit Parashari sthiti — grah bina utar-chadhaav ke sthir sahyog dete hain."
        LanguageCode.BN -> "সুষম পরাশরী বিন্যাস — গ্রহগুলি অস্থিরতা ছাড়াই স্থিতিশীল সহায়তা দিচ্ছে।"
        LanguageCode.TA -> "சீரான பராசர அமைப்பு — கிரகங்கள் நிலையான ஆதரவை அளிக்கின்றன."
        LanguageCode.TE -> "సమతుల్య పరాశర స్థితి — గ్రహాలు స్థిరమైన మద్దతును అందిస్తున్నాయి."
        LanguageCode.MR -> "संतुलित पराशरी रचना — ग्रह स्थिर व सकारात्मक पाठबळ देतात."
        LanguageCode.GU -> "સંતુલિત પરાશરી રચના — ગ્રહો સ્થિર સમર્થન આપે છે."
        LanguageCode.KN -> "ಸಮತೋಲಿತ ಪರಾಶರ ಸಂಯೋಜನೆ — ಗ್ರಹಗಳು ಸ್ಥಿರ ಬೆಂಬಲ ನೀಡುತ್ತವೆ."
        LanguageCode.ML -> "സന്തുലിത പരാശര വിന്യാസം — ഗ്രഹങ്ങൾ സ്ഥിരമായ പിന്തുണ നൽകുന്നു."
        LanguageCode.PA -> "ਸੰਤੁਲਿਤ ਪਰਾਸ਼ਰੀ ਸਥਿਤੀ — ਗ੍ਰਹਿ ਸਥਿਰ ਸਹਿਯੋਗ ਦਿੰਦੇ ਹਨ।"
        LanguageCode.OR -> "ସନ୍ତୁଳିତ ପରାଶରୀ ସ୍ଥିତି — ଗ୍ରହମାନେ ସ୍ଥିର ସମର୍ଥન ଦିଅନ୍ତି।"
        LanguageCode.AS -> "সুষম পৰাশৰী বিন্যাস — গ্ৰহবোৰে স্থিৰ সমৰ্থন দিয়ে।"
        LanguageCode.UR -> "متوازن پراشری ترتیب — سیارے مستقل اور متوازن مدد فراہم کر رہے ہیں۔"
        LanguageCode.AR -> "تكوين متوازن — الكواكب توفر دعماً مستقراً دون تقلبات حادة."
    }

    fun charaKarakasHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ 8 JAIMINI CHARA KARAKAS (SOUL SIGNIFICATORS)"
        LanguageCode.HI -> "✦ ८ जैमिनी चर कारक (आत्म संकेतक)"
        LanguageCode.HINGLISH -> "✦ 8 JAIMINI CHARA KARAKAS (SOUL SIGNIFICATORS)"
        LanguageCode.BN -> "✦ ৮ জৈমিনি চর কারক"
        LanguageCode.TA -> "✦ 8 ஜைமினி சர காரகங்கள்"
        LanguageCode.TE -> "✦ 8 జైమిని చర కారకాలు"
        LanguageCode.MR -> "✦ ८ जैमिनी चर कारक"
        LanguageCode.GU -> "✦ ૮ જૈમિની ચર કારક"
        LanguageCode.KN -> "✦ 8 ಜೈಮಿನಿ ಚರ ಕಾರಕಗಳು"
        LanguageCode.ML -> "✦ 8 ജൈമിനി ചരകാരകങ്ങൾ"
        LanguageCode.PA -> "✦ 8 ਜੈਮਿਨੀ ਚਰ ਕਾਰਕ"
        LanguageCode.OR -> "✦ ୮ ଜୈମିନୀ ଚର କାରକ"
        LanguageCode.AS -> "✦ ৮ জৈমিনী চৰ কাৰক"
        LanguageCode.UR -> "✦ 8 جیمنی چر کارک"
        LanguageCode.AR -> "✦ دلالات جايميني الثمانية للروح"
    }

    fun kpSubLordsHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ KRISHNAMURTI PADHDHATI (KP) NATAL SUB-LORDS"
        LanguageCode.HI -> "✦ कृष्णमूर्ति पद्धति (KP) जन्म उपनक्षत्र स्वामी"
        LanguageCode.HINGLISH -> "✦ KP NATAL SUB-LORDS"
        LanguageCode.BN -> "✦ কৃষ্ণমূর্তি পদ্ধতি (KP) উপ-অধিপতি"
        LanguageCode.TA -> "✦ கிருஷ்ணமூர்த்தி பத்ததி (KP) உப அதிபதிகள்"
        LanguageCode.TE -> "✦ కృష్ణమూర్తి పద్ధతి (KP) సబ్-లార్డ్స్"
        LanguageCode.MR -> "✦ कृष्णमूर्ती पद्धती (KP) सब-लॉर्ड"
        LanguageCode.GU -> "✦ કૃષ્ણમૂર્તિ પદ્ધતિ (KP) સબ-લોર્ડ્સ"
        LanguageCode.KN -> "✦ ಕೃಷ್ಣಮೂರ್ತಿ ಪದ್ಧತಿ (KP) ಸಬ್-ಲಾರ್ಡ್ಸ್"
        LanguageCode.ML -> "✦ കൃഷ്ണമൂർത്തി പദ്ധതി (KP) സബ്-ലോർഡുകൾ"
        LanguageCode.PA -> "✦ ਕ੍ਰਿਸ਼ਨਾਮੂਰਤੀ ਪੱਧਤੀ (KP) ਸਬ-ਲਾਰਡ"
        LanguageCode.OR -> "✦ କୃଷ୍ଣମୂର୍ତ୍ତି ପଦ୍ଧତି (KP) ସବ୍-ଲର୍ଡ"
        LanguageCode.AS -> "✦ কৃষ্ণমূৰ্তি পদ্ধতি (KP) উপ-অধিপতি"
        LanguageCode.UR -> "✦ کرشنامورتی پدھتی (KP) سب لارڈز"
        LanguageCode.AR -> "✦ الحكام الفرعيون لنظام كيه بي (KP)"
    }

    fun kpHoraryHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ KP HORARY 1–249 SUB-LORD TABLE"
        LanguageCode.HI -> "✦ KP प्रश्न १–२४९ उपनक्षत्र तालिका"
        LanguageCode.HINGLISH -> "✦ KP HORARY 1–249 TABLE"
        LanguageCode.BN -> "✦ KP প্রশ্ন ১–২৪৯ তালিকা"
        LanguageCode.TA -> "✦ KP பிரசன்னம் 1–249 அட்டவணை"
        LanguageCode.TE -> "✦ KP ప్రశ్న 1–249 పట్టిక"
        LanguageCode.MR -> "✦ KP प्रश्न १–२४९ तक्ता"
        LanguageCode.GU -> "✦ KP પ્રશ્ન ૧–૨૪૯ કોષ્ટક"
        LanguageCode.KN -> "✦ KP ಪ್ರಶ್ನ 1–249 ಪಟ್ಟಿ"
        LanguageCode.ML -> "✦ KP പ്രശ്നം 1–249 പട്ടിക"
        LanguageCode.PA -> "✦ KP ਪ੍ਰਸ਼ਨ 1–249 ਸੂਚੀ"
        LanguageCode.OR -> "✦ KP ପ୍ରଶ୍ନ ୧–୨୪୯ ସାରଣୀ"
        LanguageCode.AS -> "✦ KP প্ৰশ্ন ১–২৪৯ তালিকা"
        LanguageCode.UR -> "✦ KP سوالی جدول 1–249"
        LanguageCode.AR -> "✦ جدول التساؤل الفلكي (1–249 KP)"
    }

    fun bavHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ BHINNASHTAKAVARGA (BAV) — INDIVIDUAL GRAHA BINDUS"
        LanguageCode.HI -> "✦ भिन्नाष्टकवर्ग (BAV) — प्रत्येक ग्रह के बिंदु"
        LanguageCode.HINGLISH -> "✦ BHINNASHTAKAVARGA (BAV) — GRAHA BINDUS"
        LanguageCode.BN -> "✦ ভিন্নাষ্টকবর্গ (BAV) — একক গ্রহ বিন্দু"
        LanguageCode.TA -> "✦ பின்னாஷ்டவர்க்கம் (BAV) — கிரக பரல்கள்"
        LanguageCode.TE -> "✦ భిన్నాష్టకవర్గం (BAV) — గ్రహ బిందువులు"
        LanguageCode.MR -> "✦ भिन्नाष्टकवर्ग (BAV) — वैयक्तिक ग्रह बिंदू"
        LanguageCode.GU -> "✦ ભિન્નાષ્ટકવર્ગ (BAV) — ગ્રહ બિંદુઓ"
        LanguageCode.KN -> "✦ ಭಿನ್ನಾಷ್ಟಕವರ್ಗ (BAV) — ಗ್ರಹ ಬಿಂದುಗಳು"
        LanguageCode.ML -> "✦ ഭിന്നാഷ്ടകവർഗ്ഗം (BAV) — ഗ്രഹ ബിന്ദുക്കൾ"
        LanguageCode.PA -> "✦ ਭਿੰਨਾਸ਼ਟਕਵਰਗ (BAV) — ਗ੍ਰਹਿ ਬਿੰਦੂ"
        LanguageCode.OR -> "✦ ଭିନ୍ନାଷ୍ଟକବର୍ଗ (BAV) — ଗ୍ରହ ବିନ୍ଦୁ"
        LanguageCode.AS -> "✦ ভিন্নাষ্টকবৰ্গ (BAV) — গ্ৰহ বিন্দু"
        LanguageCode.UR -> "✦ بھناشٹک ورگ (BAV) — انفرادی سیارہ بندو"
        LanguageCode.AR -> "✦ بيناشتاكافارغا (BAV) — نقاط كل كوكب"
    }

    fun strongestWeakestBindus(strong: String, weak: String, total: Int, lang: LanguageCode): Pair<String, String> {
        val sLoc = LocaleUtils.translateSign(strong, lang)
        val wLoc = LocaleUtils.translateSign(weak, lang)
        val tLoc = LocaleUtils.formatInt(total, lang)
        return when (lang) {
            LanguageCode.EN -> "Strongest: $strong • Weakest: $weak" to "$total Total Bindus"
            LanguageCode.HI -> "प्रबल: $sLoc • निर्बल: $wLoc" to "$tLoc कुल बिंदु"
            LanguageCode.HINGLISH -> "Strongest: $sLoc • Weakest: $wLoc" to "$tLoc Total Bindus"
            LanguageCode.BN -> "সবচেয়ে শক্তিশালী: $sLoc • দুর্বলতম: $wLoc" to "$tLoc মোট বিন্দু"
            LanguageCode.TA -> "வலிமை: $sLoc • குறைவு: $wLoc" to "$tLoc மொத்த பரல்கள்"
            LanguageCode.TE -> "బలమైనది: $sLoc • బలహీనమైనది: $wLoc" to "$tLoc మొత్తం బిందువులు"
            LanguageCode.MR -> "बलिष्ठ: $sLoc • दुर्बल: $wLoc" to "$tLoc एकूण बिंदू"
            LanguageCode.GU -> "બળવાન: $sLoc • નબળી: $wLoc" to "$tLoc કુલ બિંદુ"
            LanguageCode.KN -> "ಬಲಿಷ್ಠ: $sLoc • ದುರ್ಬಲ: $wLoc" to "$tLoc ಒಟ್ಟು ಬಿಂದು"
            LanguageCode.ML -> "ശക്തം: $sLoc • ദുർബലം: $wLoc" to "$tLoc ആകെ ബിന്ദു"
            LanguageCode.PA -> "ਤਾਕਤਵਰ: $sLoc • ਕਮਜ਼ੋਰ: $wLoc" to "$tLoc ਕੁੱਲ ਬਿੰਦੂ"
            LanguageCode.OR -> "ଶକ୍ତିଶାଳୀ: $sLoc • ଦୁର୍ବଳ: $wLoc" to "$tLoc ମୋଟ ବିନ୍ଦୁ"
            LanguageCode.AS -> "শক্তিশালী: $sLoc • দুৰ্বল: $wLoc" to "$tLoc মুঠ বিন্দু"
            LanguageCode.UR -> "مضبوط ترین: $sLoc • کمزور ترین: $wLoc" to "$tLoc کل بندو"
            LanguageCode.AR -> "الأقوى: $sLoc • الأضعف: $wLoc" to "$tLoc إجمالي النقاط"
        }
    }

    fun pdfModalEyebrow(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "MASTER KUNDLI DOSSIER EXPORT"
        LanguageCode.HI -> "मास्टर कुंडली दस्तावेज़ निर्यात"
        LanguageCode.HINGLISH -> "MASTER KUNDLI DOSSIER EXPORT"
        LanguageCode.BN -> "মাস্টার কুণ্ডলী ডসিয়ার এক্সপোর্ট"
        LanguageCode.TA -> "முழு ஜாதக ஆவண பதிவிறக்கம்"
        LanguageCode.TE -> "మాస్టర్ కుండలి PDF ఎగుమతి"
        LanguageCode.MR -> "संपूर्ण कुंडली दस्तऐवज निर्यात"
        LanguageCode.GU -> "માસ્ટર કુંડળી PDF નિકાસ"
        LanguageCode.KN -> "ಮಾಸ್ಟರ್ ಕುಂಡಲಿ PDF ರಫ್ತು"
        LanguageCode.ML -> "മാസ്റ്റർ ജാതക PDF എക്സ്പോർട്ട്"
        LanguageCode.PA -> "ਮਾਸਟਰ ਕੁੰਡਲੀ PDF ਨਿਰਯਾਤ"
        LanguageCode.OR -> "ମାଷ୍ଟର କୁଣ୍ଡଳୀ PDF ରପ୍ତାନି"
        LanguageCode.AS -> "মাষ্টাৰ কুণ্ডলী PDF ৰপ্তানি"
        LanguageCode.UR -> "ماسٹر کنڈلی دستاویز برآمد"
        LanguageCode.AR -> "تصدير ملف الخريطة الشامل"
    }

    fun pdfModalTitle(name: String, lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "$name's 4-Page Birth Chart PDF"
        LanguageCode.HI -> "$name की ४-पृष्ठ जन्म कुंडली PDF"
        LanguageCode.HINGLISH -> "$name ki 4-Page Birth Chart PDF"
        LanguageCode.BN -> "$name-এর ৪-পৃষ্ঠার জন্মকুণ্ডলী PDF"
        LanguageCode.TA -> "$name - 4-பக்க ஜாதக PDF"
        LanguageCode.TE -> "$name యొక్క 4-పేజీల జన్మ కుండలి PDF"
        LanguageCode.MR -> "$name यांची ४-पानी जन्मकुंडली PDF"
        LanguageCode.GU -> "$name ની ૪-પાનાની જન્મકુંડળી PDF"
        LanguageCode.KN -> "$name ಅವರ 4-ಪುಟಗಳ ಜನ್ಮ ಕುಂಡಲಿ PDF"
        LanguageCode.ML -> "$name - 4-പേജ് ജാതക PDF"
        LanguageCode.PA -> "$name ਦੀ 4-ਪੰਨਿਆਂ ਦੀ ਜਨਮ ਕੁੰਡਲੀ PDF"
        LanguageCode.OR -> "$name ଙ୍କ ୪-ପୃଷ୍ଠା ଜନ୍ମ କୁଣ୍ଡଳୀ PDF"
        LanguageCode.AS -> "$name ৰ ৪-পৃষ্ঠাৰ জন্ম কুণ্ডলী PDF"
        LanguageCode.UR -> "$name کا 4 صفحات پر مشتمل زائچہ PDF"
        LanguageCode.AR -> "ملف PDF لخريطة ميلاد $name (4 صفحات)"
    }

    fun pdfModalOutline(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "• Page 1: Cover, Native Birth Metadata, Sacred Triad, Vector D1 & D9 Kundli\n• Page 2: Complete Planetary Ephemeris Table & Ashtakavarga SAV Matrix\n• Page 3: Synthesis of 12 Bhavas & 120-Year Vimshottari Mahadasha Timeline\n• Page 4: Classical Yogas, Dosha Audit, Jaimini Karakas & Remedies"
        LanguageCode.HI -> "• पृष्ठ १: आवरण, जन्म विवरण, त्रिक तथा D1 एवं D9 कुंडली\n• पृष्ठ २: संपूर्ण ग्रह कैलेंडर तालिका एवं सर्वाष्टकवर्ग चक्र\n• पृष्ठ ३: १२ भावों का विश्लेषण एवं १२०-वर्षीय विंशोत्तरी महादशा\n• पृष्ठ ४: शास्त्रीय योग, दोष समीक्षा, जैमिनी कारक एवं उपाय"
        LanguageCode.HINGLISH -> "• Page 1: Cover, Birth Details, Sacred Triad, D1 & D9 Kundli\n• Page 2: Complete Planetary Table & Ashtakavarga SAV Matrix\n• Page 3: 12 Bhavas & 120-Year Vimshottari Mahadasha\n• Page 4: Classical Yogas, Doshas, Jaimini Karakas & Remedies"
        LanguageCode.BN -> "• পৃষ্ঠা ১: প্রচ্ছদ, জন্ম তথ্য, ত্রয়ী ও D1-D9 কুণ্ডলী\n• পৃষ্ঠা ২: সম্পূর্ণ গ্রহ তালিকা ও অষ্টকবর্গ সারণি\n• পৃষ্ঠা ৩: ১২ ভাব ও ১২০ বছরের বিংশোত্তরী মহাদশা\n• পৃষ্ঠা ৪: শাস্ত্রীয় যোগ, দোষ ও প্রতিকার"
        LanguageCode.TA -> "• பக்கம் 1: பிறப்பு விவரம், D1 & D9 ஜாதக கட்டங்கள்\n• பக்கம் 2: கிரக நிலை அட்டவணை & அஷ்டவர்க்கம்\n• பக்கம் 3: 12 பாவ பலன்கள் & 120-ஆண்டு தசாபுத்தி\n• பக்கம் 4: யோகங்கள், தோஷ ஆய்வு & பரிகாரங்கள்"
        LanguageCode.TE -> "• పేజీ 1: జనన వివరాలు, D1 & D9 కుండలు\n• పేజీ 2: గ్రహ స్థితి పట్టిక & అష్టకవర్గం\n• పేజీ 3: 12 భావాలు & వింశోత్తరి మహాదశ\n• పేజీ 4: యోగాలు, దోష సమీక్ష & పరిహారాలు"
        LanguageCode.MR -> "• पान १: जन्म तपशील, D1 व D9 कुंडली\n• पान २: संपूर्ण ग्रह कोष्टक व अष्टकवर्ग\n• पान ३: १२ स्थाने व विंशोत्तरी महादशा\n• पान ४: योग, दोष परीक्षण व उपाय"
        LanguageCode.GU -> "• પાનું ૧: જન્મ વિગતો, D1 અને D9 કુંડળી\n• પાનું ૨: ગ્રહ કોષ્ટક અને અષ્ટકવર્ગ\n• પાનું ૩: ૧૨ ભાવ અને વિંશોત્તરી મહાદશા\n• પાનું ૪: યોગ, દોષ અને ઉપાયો"
        LanguageCode.KN -> "• ಪುಟ 1: ಜನ್ಮ ವಿವರಗಳು, D1 ಮತ್ತು D9 ಕುಂಡಲಿ\n• ಪುಟ 2: ಗ್ರಹ ಪಟ್ಟಿ ಮತ್ತು ಅಷ್ಟಕವರ್ಗ\n• ಪುಟ 3: 12 ಭಾವಗಳು ಮತ್ತು ವಿಂಶೋತ್ತರಿ ಮಹಾದಶಾ\n• ಪುಟ 4: ಯೋಗಗಳು, ದೋಷ ಮತ್ತು ಪರಿಹಾರಗಳು"
        LanguageCode.ML -> "• പേജ് 1: ജനന വിവരങ്ങൾ, D1 & D9 ജാതകങ്ങൾ\n• പേജ് 2: ഗ്രഹനിലയും അഷ്ടകവർഗ്ഗവും\n• പേജ് 3: 12 ഭാവങ്ങളും വിംശോത്തരി മഹാദശയും\n• പേജ് 4: യോഗങ്ങൾ, ദോഷങ്ങളും പരിഹാരങ്ങളും"
        LanguageCode.PA -> "• ਪੰਨਾ 1: ਜਨਮ ਵੇਰਵੇ, D1 ਅਤੇ D9 ਕੁੰਡਲੀ\n• ਪੰਨਾ 2: ਗ੍ਰਹਿ ਸੂਚੀ ਅਤੇ ਅਸ਼ਟਕਵਰਗ\n• ਪੰਨਾ 3: 12 ਭਾਵ ਅਤੇ ਵਿੰਸ਼ੋਤਰੀ ਮਹਾਂਦਸ਼ਾ\n• ਪੰਨਾ 4: ਯੋਗ, ਦੋਸ਼ ਅਤੇ ਉਪਾਅ"
        LanguageCode.OR -> "• ପୃଷ୍ଠା ୧: ଜନ୍ମ ବିବରଣୀ, D1 ଓ D9 କୁଣ୍ଡଳୀ\n• ପୃଷ୍ଠା ୨: ଗ୍ରହ ସାରଣୀ ଓ ଅଷ୍ଟକବର୍ଗ\n• ପୃଷ୍ଠା ୩: ୧୨ ଭାବ ଓ ବିଂଶୋତ୍ତରୀ ମହାଦଶା\n• ପୃଷ୍ଠା ୪: ଯୋଗ, ଦୋଷ ଓ ପ୍ରତିକାର"
        LanguageCode.AS -> "• পৃষ্ঠা ১: জন্ম বিৱৰণ, D1 আৰু D9 কুণ্ডলী\n• পৃষ্ঠা ২: গ্ৰহ তালিকা আৰু অষ্টকবৰ্গ\n• পৃষ্ঠা ৩: ১২ ভাৱ আৰু বিংশোত্তৰী মহাদশা\n• পৃষ্ঠা ৪: যোগ, দোষ আৰু প্ৰতিকাৰ"
        LanguageCode.UR -> "• صفحہ 1: پیدائشی کوائف، D1 اور D9 زائچہ\n• صفحہ 2: سیاروں کا جدول اور اشٹک ورگ\n• صفحہ 3: 12 خانوں کا تجزیہ اور ونشوتری دشا\n• صفحہ 4: کلاسیکی یوگ، دوش اور تدابیر"
        LanguageCode.AR -> "• الصفحة 1: بيانات الميلاد، وخرائط D1 وD9\n• الصفحة 2: جدول الكواكب الكامل ومصفوفة SAV\n• الصفحة 3: تحليل البيوت الـ 12 وخط داشا الزمني\n• الصفحة 4: اليوغا الكلاسيكية والتوصيات الفلكية"
    }

    fun pdfUnlockShare(isFree: Boolean, lang: LanguageCode): Pair<String, String> = if (isFree) {
        AppI18n.t(lang, "common.premium_only") to AppI18n.t(lang, "common.upgrade_now")
    } else {
        AppI18n.t(lang, "common.download") to AppI18n.t(lang, "common.share")
    }
}
