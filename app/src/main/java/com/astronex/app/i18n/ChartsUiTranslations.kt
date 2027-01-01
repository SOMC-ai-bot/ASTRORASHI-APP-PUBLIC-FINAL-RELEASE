package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * 15-language localization strings dedicated to Kundli charts, Western Wheel,
 * Vedic Analysis Suite tabs, and Birth Chart dialogs while preserving exact EN strings.
 */
object ChartsUiTranslations {
    fun heroTitleWestern(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Western Natal Chart"
        LanguageCode.HI -> "पाश्चात्य जन्म कुंडली"
        LanguageCode.HINGLISH -> "Western Natal Chart"
        LanguageCode.BN -> "পাশ্চাত্য জন্মকুণ্ডলী"
        LanguageCode.TA -> "மேற்கத்திய பிறப்பு ஜாதகம்"
        LanguageCode.TE -> "పాశ్చాత్య జన్మ కుండలి"
        LanguageCode.MR -> "पाश्चात्य जन्मकुंडली"
        LanguageCode.GU -> "પાશ્ચાત્ય જન્મકુંડળી"
        LanguageCode.KN -> "ಪಾಶ್ಚಾತ್ಯ ಜನ್ಮ ಕುಂಡಲಿ"
        LanguageCode.ML -> "പാശ്ചാത്യ ജന്മ ജാതകം"
        LanguageCode.PA -> "ਪੱਛਮੀ ਜਨਮ ਕੁੰਡਲੀ"
        LanguageCode.OR -> "ପାଶ୍ଚାତ୍ୟ ଜନ୍ମ କୁଣ୍ଡଳୀ"
        LanguageCode.AS -> "পাশ্চাত্য জন্ম কুণ্ডলী"
        LanguageCode.UR -> "مغربی پیدائشی زائچہ"
        LanguageCode.AR -> "خريطة الميلاد الغربية"
    }

    fun heroTitleNavamsa(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Navamsa Chart (D9)"
        LanguageCode.HI -> "नवांश कुंडली (D9)"
        LanguageCode.HINGLISH -> "Navamsa Chart (D9)"
        LanguageCode.BN -> "নবাংশ কুণ্ডলী (D9)"
        LanguageCode.TA -> "நவாம்ச ஜாதகம் (D9)"
        LanguageCode.TE -> "నవాంశ కుండలి (D9)"
        LanguageCode.MR -> "नवांश कुंडली (D9)"
        LanguageCode.GU -> "નવાંશ કુંડળી (D9)"
        LanguageCode.KN -> "ನವಾಂಶ ಕುಂಡಲಿ (D9)"
        LanguageCode.ML -> "നവാംശ ജാതകം (D9)"
        LanguageCode.PA -> "ਨਵਾਂਸ਼ ਕੁੰਡਲੀ (D9)"
        LanguageCode.OR -> "ନବାଂଶ କୁଣ୍ଡଳୀ (D9)"
        LanguageCode.AS -> "নৱাংশ কুণ্ডলী (D9)"
        LanguageCode.UR -> "نوامش زائچہ (D9)"
        LanguageCode.AR -> "خريطة نافامسا (D9)"
    }

    fun heroTitleMoon(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Chandra Lagna (Moon Chart)"
        LanguageCode.HI -> "चंद्र लग्न (चंद्र कुंडली)"
        LanguageCode.HINGLISH -> "Chandra Lagna (Moon Chart)"
        LanguageCode.BN -> "চন্দ্র লগ্ন (চন্দ্র কুণ্ডলী)"
        LanguageCode.TA -> "சந்திர லக்னம் (ராசி சக்கரம்)"
        LanguageCode.TE -> "చంద్ర లగ్నం (చంద్ర కుండలి)"
        LanguageCode.MR -> "चंद्र लग्न (चंद्र कुंडली)"
        LanguageCode.GU -> "ચંદ્ર લગ્ન (ચંદ્ર કુંડળી)"
        LanguageCode.KN -> "ಚಂದ್ರ ಲಗ್ನ (ಚಂದ್ರ ಕುಂಡಲಿ)"
        LanguageCode.ML -> "ചന്ദ്ര ലഗ്നം (ചന്ദ്ര ജാതകം)"
        LanguageCode.PA -> "ਚੰਦਰ ਲਗਨ (ਚੰਦਰ ਕੁੰਡਲੀ)"
        LanguageCode.OR -> "ଚନ୍ଦ୍ର ଲଗ୍ନ (ଚନ୍ଦ୍ର କୁଣ୍ଡଳୀ)"
        LanguageCode.AS -> "চন্দ্ৰ লগ্ন (চন্দ্ৰ কুণ্ডলী)"
        LanguageCode.UR -> "چندرا لگن (قمری زائچہ)"
        LanguageCode.AR -> "طالع القمر (خريطة شاندرا)"
    }

    fun heroTitleVenus(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Shukra Lagna (Venus Chart)"
        LanguageCode.HI -> "शुक्र लग्न (शुक्र कुंडली)"
        LanguageCode.HINGLISH -> "Shukra Lagna (Venus Chart)"
        LanguageCode.BN -> "শুক্র লগ্ন (শুক্র কুণ্ডলী)"
        LanguageCode.TA -> "சுக்கிர லக்னம் (சுக்கிர ஜாதகம்)"
        LanguageCode.TE -> "శుక్ర లగ్నం (శుక్ర కుండలి)"
        LanguageCode.MR -> "शुक्र लग्न (शुक्र कुंडली)"
        LanguageCode.GU -> "શુક્ર લગ્ન (શુક્ર કુંડળી)"
        LanguageCode.KN -> "ಶುಕ್ರ ಲಗ್ನ (ಶುಕ್ರ ಕುಂಡಲಿ)"
        LanguageCode.ML -> "ശുക്ര ലഗ്നം (ശുക്ര ജാതകം)"
        LanguageCode.PA -> "ਸ਼ੁੱਕਰ ਲਗਨ (ਸ਼ੁੱਕਰ ਕੁੰਡਲੀ)"
        LanguageCode.OR -> "ଶୁକ୍ର ଲଗ୍ନ (ଶୁକ୍ର କୁଣ୍ଡଳୀ)"
        LanguageCode.AS -> "শুক্ৰ লগ্ন (শুক্ৰ কুণ্ডলী)"
        LanguageCode.UR -> "شکر لگن (زہرہ زائچہ)"
        LanguageCode.AR -> "طالع الزهرة (خريطة شوكرا)"
    }

    fun subTabLagna(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Lagna (D1)"
        LanguageCode.HI -> "लग्न (D1)"
        LanguageCode.HINGLISH -> "Lagna (D1)"
        LanguageCode.BN -> "লগ্ন (D1)"
        LanguageCode.TA -> "லக்னம் (D1)"
        LanguageCode.TE -> "లగ్నం (D1)"
        LanguageCode.MR -> "लग्न (D1)"
        LanguageCode.GU -> "લગ્ન (D1)"
        LanguageCode.KN -> "ಲಗ್ನ (D1)"
        LanguageCode.ML -> "ലഗ്നം (D1)"
        LanguageCode.PA -> "ਲਗਨ (D1)"
        LanguageCode.OR -> "ଲଗ୍ନ (D1)"
        LanguageCode.AS -> "লগ্ন (D1)"
        LanguageCode.UR -> "لگن (D1)"
        LanguageCode.AR -> "الطالع (D1)"
    }

    fun contextLine(
        lang: LanguageCode,
        isVedic: Boolean,
        ownerName: String?,
        birthDate: String,
        birthTime: String,
        birthPlace: String
    ): String {
        val sysLabel = if (isVedic) AppI18n.t(lang, "charts.vedic_sidereal") else AppI18n.t(lang, "charts.western_tropical")
        val fDate = LocaleUtils.formatDate(birthDate, lang)
        val fTime = LocaleUtils.formatTime(birthTime, lang)
        return if (!ownerName.isNullOrBlank()) {
            when (lang) {
                LanguageCode.EN -> "Viewing ${if (isVedic) "Vedic" else "Western"} horoscope for: $ownerName • Born $birthDate at $birthTime ($birthPlace)"
                LanguageCode.HI -> "$ownerName की $sysLabel कुंडली • जन्म $fDate, $fTime ($birthPlace)"
                LanguageCode.HINGLISH -> "$ownerName ki $sysLabel kundli • Janam $fDate, $fTime ($birthPlace)"
                LanguageCode.BN -> "$ownerName-এর $sysLabel কুষ্ঠি • জন্ম $fDate, $fTime ($birthPlace)"
                LanguageCode.TA -> "$ownerName - $sysLabel ஜாதகம் • பிறப்பு $fDate, $fTime ($birthPlace)"
                LanguageCode.TE -> "$ownerName యొక్క $sysLabel జాతకం • జననం $fDate, $fTime ($birthPlace)"
                LanguageCode.MR -> "$ownerName यांची $sysLabel कुंडली • जन्म $fDate, $fTime ($birthPlace)"
                LanguageCode.GU -> "$ownerName ની $sysLabel કુંડળી • જન્મ $fDate, $fTime ($birthPlace)"
                LanguageCode.KN -> "$ownerName ಅವರ $sysLabel ಜಾತಕ • ಜನನ $fDate, $fTime ($birthPlace)"
                LanguageCode.ML -> "$ownerName - $sysLabel ജാതകം • ജനനം $fDate, $fTime ($birthPlace)"
                LanguageCode.PA -> "$ownerName ਦੀ $sysLabel ਕੁੰਡਲੀ • ਜਨਮ $fDate, $fTime ($birthPlace)"
                LanguageCode.OR -> "$ownerName ଙ୍କ $sysLabel କୁଣ୍ଡଳୀ • ଜନ୍ମ $fDate, $fTime ($birthPlace)"
                LanguageCode.AS -> "$ownerName ৰ $sysLabel কুণ্ডলী • জন্ম $fDate, $fTime ($birthPlace)"
                LanguageCode.UR -> "$ownerName کا $sysLabel زائچہ • پیدائش $fDate، $fTime ($birthPlace)"
                LanguageCode.AR -> "خريطة $sysLabel لـ $ownerName • الميلاد $fDate الساعة $fTime ($birthPlace)"
            }
        } else {
            when (lang) {
                LanguageCode.EN -> "${if (isVedic) "Vedic" else "Western"} Horoscope • Born $birthDate at $birthTime ($birthPlace)"
                LanguageCode.HI -> "$sysLabel कुंडली • जन्म $fDate, $fTime ($birthPlace)"
                LanguageCode.HINGLISH -> "$sysLabel Horoscope • Janam $fDate, $fTime ($birthPlace)"
                LanguageCode.BN -> "$sysLabel কুষ্ঠি • জন্ম $fDate, $fTime ($birthPlace)"
                LanguageCode.TA -> "$sysLabel ஜாதகம் • பிறப்பு $fDate, $fTime ($birthPlace)"
                LanguageCode.TE -> "$sysLabel జాతకం • జననం $fDate, $fTime ($birthPlace)"
                LanguageCode.MR -> "$sysLabel कुंडली • जन्म $fDate, $fTime ($birthPlace)"
                LanguageCode.GU -> "$sysLabel કુંડળી • જન્મ $fDate, $fTime ($birthPlace)"
                LanguageCode.KN -> "$sysLabel ಜಾತಕ • ಜನನ $fDate, $fTime ($birthPlace)"
                LanguageCode.ML -> "$sysLabel ജാതകം • ജനനം $fDate, $fTime ($birthPlace)"
                LanguageCode.PA -> "$sysLabel ਕੁੰਡਲੀ • ਜਨਮ $fDate, $fTime ($birthPlace)"
                LanguageCode.OR -> "$sysLabel କୁଣ୍ଡଳୀ • ଜନ୍ମ $fDate, $fTime ($birthPlace)"
                LanguageCode.AS -> "$sysLabel কুণ্ডলী • জন্ম $fDate, $fTime ($birthPlace)"
                LanguageCode.UR -> "$sysLabel زائچہ • پیدائش $fDate، $fTime ($birthPlace)"
                LanguageCode.AR -> "الخريطة الفلكية ($sysLabel) • الميلاد $fDate، $fTime ($birthPlace)"
            }
        }
    }

    fun tapPlanetTip(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Tip: Tap one or more planets in the chart or table to inspect and ask the AI Astrologer."
        LanguageCode.HI -> "सुझाव: जांचने और AI ज्योतिषी से पूछने के लिए कुंडली या तालिका में एक या अधिक ग्रहों पर टैप करें।"
        LanguageCode.HINGLISH -> "Tip: Chart ya table mein kisi bhi grah par tap karein aur AI Astrologer se poochhein."
        LanguageCode.BN -> "টিপ: বিস্তারিত জানতে ও AI জ্যোতিষীকে প্রশ্ন করতে চার্ট বা তালিকার এক বা একাধিক গ্রহে ট্যাপ করুন।"
        LanguageCode.TA -> "குறிப்பு: கிரகங்களைத் தட்டி அவற்றின் பலன்களை AI ஜோதிடரிடம் கேளுங்கள்."
        LanguageCode.TE -> "సూచన: చార్ట్ లేదా పట్టికలోని ఒకటి లేదా అంతకంటే ఎక్కువ గ్రహాలపై నొక్కి AI జ్యోతిష్యుడిని అడగండి."
        LanguageCode.MR -> "टीप: विश्लेषण पाहण्यासाठी आणि AI ज्योतिषांना विचारण्यासाठी कुंडली किंवा तक्त्यातील ग्रहांवर टॅप करा."
        LanguageCode.GU -> "ટિપ: વિશ્લેષણ જોવા અને AI જ્યોતિષીને પૂછવા માટે ચાર્ટ કે કોષ્ટકમાં ગ્રહો પર ટૅપ કરો."
        LanguageCode.KN -> "ಸಲಹೆ: ಪರಿಶೀಲಿಸಲು ಮತ್ತು AI ಜ್ಯೋತಿಷಿಯನ್ನು ಕೇಳಲು ಚಾರ್ಟ್ ಅಥವಾ ಪಟ್ಟಿಯಲ್ಲಿರುವ ಗ್ರಹಗಳನ್ನು ಟ್ಯಾಪ್ ಮಾಡಿ."
        LanguageCode.ML -> "സൂചന: പരിശോധിക്കാനും AI ജ്യോതിഷിയോട് ചോദിക്കാനും ചാർട്ടിലോ പട്ടികയിലോ ഉള്ള ഗ്രഹങ്ങളിൽ ടാപ്പ് ചെയ്യുക."
        LanguageCode.PA -> "ਸੁਝਾਅ: ਜਾਂਚ ਕਰਨ ਅਤੇ AI ਜੋਤਸ਼ੀ ਨੂੰ ਪੁੱਛਣ ਲਈ ਕੁੰਡਲੀ ਜਾਂ ਸੂਚੀ ਵਿੱਚ ਗ੍ਰਹਿਆਂ 'ਤੇ ਟੈਪ ਕਰੋ।"
        LanguageCode.OR -> "ଟିପ୍‌: ବିଶ୍ଳେଷଣ ଦେଖିବାକୁ ଏବଂ AI ଜ୍ୟୋତିଷୀଙ୍କୁ ପଚାରିବାକୁ ଗ୍ରହ ଉପରେ ଟ୍ୟାପ୍ କରନ୍ତୁ।"
        LanguageCode.AS -> "টিপ: পৰীক্ষা কৰিবলৈ আৰু AI জ্যোতিষীক সুধিবলৈ গ্ৰহবোৰত টেপ কৰক।"
        LanguageCode.UR -> "مشورہ: تفصیل دیکھنے اور AI نجومی سے پوچھنے کے لیے چارٹ یا جدول میں ایک یا زیادہ سیاروں پر ٹیپ کریں۔"
        LanguageCode.AR -> "تلميح: اضغط على كوكب أو أكثر في الخريطة أو الجدول لفحصه وسؤال المنجم الذكي."
    }

    fun northFooter(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Classical North Indian Diamond Kundli (D1 Lagna) • Tap any house or planet"
        LanguageCode.HI -> "✦ शास्त्रीय उत्तर भारतीय हीरा कुंडली (D1 लग्न) • किसी भी भाव या ग्रह पर टैप करें"
        LanguageCode.HINGLISH -> "✦ North Indian Diamond Kundli (D1 Lagna) • Kisi bhi bhav ya grah par tap karein"
        LanguageCode.BN -> "✦ উত্তর ভারতীয় হীরক কুণ্ডলী (D1 লগ্ন) • যেকোনো ভাব বা গ্রহে ট্যাপ করুন"
        LanguageCode.TA -> "✦ வட இந்திய வைர ஜாதகம் (D1 லக்னம்) • பாவம் அல்லது கிரகத்தைத் தட்டவும்"
        LanguageCode.TE -> "✦ ఉత్తర భారతీయ డైమండ్ కుండలి (D1 లగ్నం) • భావం లేదా గ్రహంపై నొక్కండి"
        LanguageCode.MR -> "✦ उत्तर भारतीय कुंडली (D1 लग्न) • कोणत्याही स्थानावर किंवा ग्रहावर टॅप करा"
        LanguageCode.GU -> "✦ ઉત્તર ભારતીય કુંડળી (D1 લગ્ન) • કોઈપણ ભાવ કે ગ્રહ પર ટૅપ કરો"
        LanguageCode.KN -> "✦ ಉತ್ತರ ಭಾರತೀಯ ಕುಂಡಲಿ (D1 ಲಗ್ನ) • ಭಾವ ಅಥವಾ ಗ್ರಹವನ್ನು ಟ್ಯಾಪ್ ಮಾಡಿ"
        LanguageCode.ML -> "✦ ഉത്തരേന്ത്യൻ ജാതകം (D1 ലഗ്നം) • ഭാവത്തിലോ ഗ്രഹത്തിലോ ടാപ്പ് ചെയ്യുക"
        LanguageCode.PA -> "✦ ਉੱਤਰੀ ਭਾਰਤੀ ਕੁੰਡਲੀ (D1 ਲਗਨ) • ਕਿਸੇ ਵੀ ਭਾਵ ਜਾਂ ਗ੍ਰਹਿ 'ਤੇ ਟੈਪ ਕਰੋ"
        LanguageCode.OR -> "✦ ଉତ୍ତର ଭାରତୀୟ କୁଣ୍ଡଳୀ (D1 ଲଗ୍ନ) • ଯେକୌଣସି ଭାବ ବା ଗ୍ରହରେ ଟ୍ୟାପ୍ କରନ୍ତୁ"
        LanguageCode.AS -> "✦ উত্তৰ ভাৰতীয় কুণ্ডলী (D1 লগ্ন) • যিকোনো ভাৱ বা গ্ৰহত টেপ কৰক"
        LanguageCode.UR -> "✦ کلاسیکی شمالی ہندوستانی زائچہ (D1 لگن) • کسی بھی خانے یا سیارے پر ٹیپ کریں"
        LanguageCode.AR -> "✦ خريطة شمال الهند الماسية (D1) • اضغط على أي بيت أو كوكب"
    }

    fun southTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "South Indian Kundli"
        LanguageCode.HI -> "दक्षिण भारतीय कुंडली"
        LanguageCode.HINGLISH -> "South Indian Kundli"
        LanguageCode.BN -> "দক্ষিণ ভারতীয় কুণ্ডলী"
        LanguageCode.TA -> "தென்னிந்திய ராசி கட்டம்"
        LanguageCode.TE -> "దక్షిణ భారతీయ కుండలి"
        LanguageCode.MR -> "दक्षिण भारतीय कुंडली"
        LanguageCode.GU -> "દક્ષિણ ભારતીય કુંડળી"
        LanguageCode.KN -> "ದಕ್ಷಿಣ ಭಾರತೀಯ ಕುಂಡಲಿ"
        LanguageCode.ML -> "ദക്ഷിണേന്ത്യൻ രാശിചക്രം"
        LanguageCode.PA -> "ਦੱਖਣੀ ਭਾਰਤੀ ਕੁੰਡਲੀ"
        LanguageCode.OR -> "ଦକ୍ଷିಣ ଭାରତୀୟ କୁଣ୍ଡଳୀ"
        LanguageCode.AS -> "দক্ষিণ ভাৰতীয় কুণ্ডলী"
        LanguageCode.UR -> "جنوبی ہندوستانی زائچہ"
        LanguageCode.AR -> "خريطة جنوب الهند"
    }

    fun southFooter(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Classical South Indian Fixed-Sign Chart • Clockwise from Aries"
        LanguageCode.HI -> "✦ शास्त्रीय दक्षिण भारतीय स्थिर-राशि चक्र • मेष से दक्षिणावर्त"
        LanguageCode.HINGLISH -> "✦ South Indian Fixed-Sign Chart • Mesh se clockwise"
        LanguageCode.BN -> "✦ দক্ষিণ ভারতীয় স্থির-রাশি চক্র • মেষ থেকে ঘড়ির কাঁটার দিকে"
        LanguageCode.TA -> "✦ தென்னிந்திய நிலையான ராசி கட்டம் • மேஷம் முதல் கடிகார திசையில்"
        LanguageCode.TE -> "✦ దక్షిణ భారతీయ స్థిర రాశి చక్రం • మేషం నుండి సవ్యదిశలో"
        LanguageCode.MR -> "✦ दक्षिण भारतीय स्थिर राशी चक्र • मेषपासून घड्याळाच्या दिशेने"
        LanguageCode.GU -> "✦ દક્ષિણ ભારતીય સ્થિર રાશિ ચક્ર • મેષથી ઘડિયાળની દિશામાં"
        LanguageCode.KN -> "✦ ದಕ್ಷಿಣ ಭಾರತೀಯ ಸ್ಥಿರ ರಾಶಿ ಚಕ್ರ • ಮೇಷದಿಂದ ಪ್ರದಕ್ಷಿಣಾಕಾರವಾಗಿ"
        LanguageCode.ML -> "✦ ദക്ഷിണേന്ത്യൻ സ്ഥിര രാശി ചക്രം • മേടം മുതൽ ഘടികാരദിശയിൽ"
        LanguageCode.PA -> "✦ ਦੱਖਣੀ ਭਾਰਤੀ ਸਥਿਰ-ਰਾਸ਼ੀ ਚੱਕਰ • ਮੇਖ ਤੋਂ ਸੱਜੇ ਪਾਸੇ"
        LanguageCode.OR -> "✦ ଦକ୍ଷିಣ ଭାରତୀୟ ସ୍ଥିର ରାଶି ଚକ୍ର • ମେଷରୁ ଦକ୍ଷିଣାବର୍ତ୍ତ"
        LanguageCode.AS -> "✦ দক্ষিণ ভাৰতীয় স্থিৰ ৰাশি চক্ৰ • মেষৰ পৰা ঘড়ীৰ দিশত"
        LanguageCode.UR -> "✦ جنوبی ہندوستانی مستقل برج چارٹ • حمل سے گھڑی وار"
        LanguageCode.AR -> "✦ مخطط جنوب الهند الثابت • باتجاه عقارب الساعة من الحمل"
    }

    fun eastFooter(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Classical East Indian (Bangla / Odia) Fixed-Sign Kundli • Anti-Clockwise from Aries"
        LanguageCode.HI -> "✦ पूर्व भारतीय (बंगाली / उड़िया) स्थिर-राशि कुंडली • मेष से वामावर्त"
        LanguageCode.HINGLISH -> "✦ East Indian (Bangla / Odia) Kundli • Mesh se anti-clockwise"
        LanguageCode.BN -> "✦ পূর্ব ভারতীয় (বাংলা / ওড়িয়া) স্থির-রাশি কুষ্ঠি • মেষ থেকে বামাবর্তে"
        LanguageCode.TA -> "✦ கிழக்கு இந்திய நிலையான ராசி கட்டம் • மேஷம் முதல் எதிர்திசையில்"
        LanguageCode.TE -> "✦ తూర్పు భారతీయ స్థిర రాశి కుండలి • మేషం నుండి అపసవ్య దిశలో"
        LanguageCode.MR -> "✦ पूर्व भारतीय स्थिर राशी कुंडली • मेषपासून उलट दिशेने"
        LanguageCode.GU -> "✦ પૂર્વ ભારતીય સ્થિર રાશિ કુંડળી • મેષથી વિરુદ્ધ દિશામાં"
        LanguageCode.KN -> "✦ ಪೂರ್ವ ಭಾರತೀಯ ಸ್ಥಿರ ರಾಶಿ ಕುಂಡಲಿ • ಮೇಷದಿಂದ ಅಪ್ರದಕ್ಷಿಣಾಕಾರವಾಗಿ"
        LanguageCode.ML -> "✦ കിഴക്കൻ ഇന്ത്യൻ രാശി ചക്രം • മേടം മുതൽ എതിർദിശയിൽ"
        LanguageCode.PA -> "✦ ਪੂਰਬੀ ਭਾਰਤੀ ਸਥਿਰ ਕੁੰਡਲੀ • ਮੇਖ ਤੋਂ ਉਲਟ ਦਿਸ਼ਾ ਵਿੱਚ"
        LanguageCode.OR -> "✦ ପୂର୍ବ ଭାରତୀୟ (ଓଡ଼ିଆ / ବଙ୍ଗଳା) କୁଣ୍ଡଳୀ • ମେଷରୁ ବାମାବର୍ତ୍ତ"
        LanguageCode.AS -> "✦ পূব ভাৰতীয় (অসমীয়া / বঙালী) কুণ্ডলী • মেষৰ পৰা ঘড়ীৰ বিপৰীত দিশত"
        LanguageCode.UR -> "✦ مشرقی ہندوستانی (بنگلہ / اوড়یا) زائچہ • حمل سے مخالف سمت"
        LanguageCode.AR -> "✦ خريطة شرق الهند الفيدية • عكس عقارب الساعة من الحمل"
    }

    fun wheelLegendHarmonious(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Harmonious"
        LanguageCode.HI -> "शुभ दृष्टि"
        LanguageCode.HINGLISH -> "Shubh Drishti"
        LanguageCode.BN -> "শুভ দৃষ্টি"
        LanguageCode.TA -> "சுப பார்வை"
        LanguageCode.TE -> "శుభ దృష్టి"
        LanguageCode.MR -> "शुभ योग"
        LanguageCode.GU -> "શુભ દૃષ્ટિ"
        LanguageCode.KN -> "ಶುಭ ದೃಷ್ಟಿ"
        LanguageCode.ML -> "ശുഭ ദൃഷ്ടി"
        LanguageCode.PA -> "ਸ਼ੁਭ ਦ੍ਰਿਸ਼ਟੀ"
        LanguageCode.OR -> "ଶୁଭ ଦୃଷ୍ଟି"
        LanguageCode.AS -> "শুভ দৃষ্টি"
        LanguageCode.UR -> "سازگار نظر"
        LanguageCode.AR -> "توافق منسجم"
    }

    fun wheelLegendChallenging(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Challenging"
        LanguageCode.HI -> "संघर्ष योग"
        LanguageCode.HINGLISH -> "Challenging Yoga"
        LanguageCode.BN -> "চ্যালেঞ্জিং যোগ"
        LanguageCode.TA -> "சவாலான பார்வை"
        LanguageCode.TE -> "సవాలు దృష్టి"
        LanguageCode.MR -> "आव्हानात्मक योग"
        LanguageCode.GU -> "પડકારજનક યોગ"
        LanguageCode.KN -> "ಸವಾಲಿನ ದೃಷ್ಟಿ"
        LanguageCode.ML -> "വെല്ലുവിളി ദൃഷ്ടി"
        LanguageCode.PA -> "ਚੁਣੌਤੀਪੂਰਨ"
        LanguageCode.OR -> "ଆହ୍ୱାନମୂଳକ ଯୋଗ"
        LanguageCode.AS -> "প্ৰত্যাহ্বানমূলক"
        LanguageCode.UR -> "آزمائشی زاویہ"
        LanguageCode.AR -> "تحدٍ فلكي"
    }

    fun wheelLegendAxis(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Asc / MC Axis"
        LanguageCode.HI -> "लग्न / दशम अक्ष"
        LanguageCode.HINGLISH -> "Lagna / MC Axis"
        LanguageCode.BN -> "লগ্ন / দশম অক্ষ"
        LanguageCode.TA -> "லக்ன / 10ம் அச்சு"
        LanguageCode.TE -> "లగ్న / దశమ అక్షం"
        LanguageCode.MR -> "लग्न / दशम अक्ष"
        LanguageCode.GU -> "લગ્ન / દશમ અક્ષ"
        LanguageCode.KN -> "ಲಗ್ನ / ದಶಮ ಅಕ್ಷ"
        LanguageCode.ML -> "ലഗ്ന / ദശമ അച്ചുതണ്ട്"
        LanguageCode.PA -> "ਲਗਨ / ਦਸਵਾਂ ਧੁਰਾ"
        LanguageCode.OR -> "ଲଗ୍ନ / ଦଶମ ଅକ୍ଷ"
        LanguageCode.AS -> "লগ্ন / দশম অক্ষ"
        LanguageCode.UR -> "لگن / دسواں محور"
        LanguageCode.AR -> "محور الطالع والعاشر"
    }

    fun animatedBannerTitle(lang: LanguageCode, owner: String?): String {
        val base = when (lang) {
            LanguageCode.EN -> "✦ VEDIC KUNDLI DRAWING"
            LanguageCode.HI -> "✦ वैदिक कुंडली चक्र"
            LanguageCode.HINGLISH -> "✦ VEDIC KUNDLI DRAWING"
            LanguageCode.BN -> "✦ বৈদিক কুণ্ডলী চিত্র"
            LanguageCode.TA -> "✦ வேத ஜாதக சக்கரம்"
            LanguageCode.TE -> "✦ వేద కుండలి చక్రం"
            LanguageCode.MR -> "✦ वैदिक कुंडली चक्र"
            LanguageCode.GU -> "✦ વૈદિક કુંડળી ચક્ર"
            LanguageCode.KN -> "✦ ವೈದಿಕ ಕುಂಡಲಿ ಚಕ್ರ"
            LanguageCode.ML -> "✦ വേദ ജാതക ചക്രം"
            LanguageCode.PA -> "✦ ਵੈਦਿਕ ਕੁੰਡਲੀ ਚੱਕਰ"
            LanguageCode.OR -> "✦ ବୈଦିକ କୁଣ୍ଡଳୀ ଚକ୍ର"
            LanguageCode.AS -> "✦ বৈদিক কুণ্ডলী চক্ৰ"
            LanguageCode.UR -> "✦ ویدک کنڈلی نقشہ"
            LanguageCode.AR -> "✦ رسم الخريطة الفيدية"
        }
        return if (owner != null) "$base • $owner" else base
    }

    fun liveEphemeris(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Live Ephemeris"
        LanguageCode.HI -> "लाइव कैलेंडर"
        LanguageCode.HINGLISH -> "Live Ephemeris"
        LanguageCode.BN -> "লাইভ গ্রহগণনা"
        LanguageCode.TA -> "நேரடி கிரகநிலை"
        LanguageCode.TE -> "లైవ్ గ్రహస్థితి"
        LanguageCode.MR -> "लाइव्ह ग्रहगणित"
        LanguageCode.GU -> "લાઇવ ગ્રહગણિત"
        LanguageCode.KN -> "ಲೈವ್ ಗ್ರಹಸ್ಥಿತಿ"
        LanguageCode.ML -> "തത്സമയ ഗ്രഹനില"
        LanguageCode.PA -> "ਲਾਈਵ ਗ੍ਰਹਿ-ਗਣਨਾ"
        LanguageCode.OR -> "ଲାଇଭ୍ ଗ୍ରହଗଣନା"
        LanguageCode.AS -> "লাইভ গ্ৰহগণনা"
        LanguageCode.UR -> "لائیو فلکی حساب"
        LanguageCode.AR -> "الحساب الفلكي المباشر"
    }

    fun animatedSubtitle(lang: LanguageCode, isD1: Boolean): String = if (isD1) {
        when (lang) {
            LanguageCode.EN -> "Lagna Kundli (D1 Birth Chart)"
            LanguageCode.HI -> "लग्न कुंडली (D1 जन्म चक्र)"
            LanguageCode.HINGLISH -> "Lagna Kundli (D1 Birth Chart)"
            LanguageCode.BN -> "লগ্ন কুণ্ডলী (D1 জন্মছক)"
            LanguageCode.TA -> "லக்ன ஜாதகம் (D1)"
            LanguageCode.TE -> "లగ్న కుండలి (D1 జన్మ చక్రం)"
            LanguageCode.MR -> "लग्न कुंडली (D1 जन्म चक्र)"
            LanguageCode.GU -> "લગ્ન કુંડળી (D1 જન્મ ચક્ર)"
            LanguageCode.KN -> "ಲಗ್ನ ಕುಂಡಲಿ (D1 ಜನ್ಮ ಚಕ್ರ)"
            LanguageCode.ML -> "ലഗ്ന ജാതകം (D1)"
            LanguageCode.PA -> "ਲਗਨ ਕੁੰਡਲੀ (D1 ਜਨਮ ਚੱਕਰ)"
            LanguageCode.OR -> "ଲଗ୍ନ କୁଣ୍ଡଳୀ (D1 ଜନ୍ମ ଚକ୍ର)"
            LanguageCode.AS -> "লগ্ন কুণ্ডলী (D1 জন্ম চক্ৰ)"
            LanguageCode.UR -> "لگن کنڈلی (D1 پیدائشی زائچہ)"
            LanguageCode.AR -> "خريطة الطالع (D1)"
        }
    } else {
        when (lang) {
            LanguageCode.EN -> "Navamsa Kundli (D9 Chart)"
            LanguageCode.HI -> "नवांश कुंडली (D9 चक्र)"
            LanguageCode.HINGLISH -> "Navamsa Kundli (D9 Chart)"
            LanguageCode.BN -> "নবাংশ কুণ্ডলী (D9 ছক)"
            LanguageCode.TA -> "நவாம்ச ஜாதகம் (D9)"
            LanguageCode.TE -> "నవాంశ కుండలి (D9 చక్రం)"
            LanguageCode.MR -> "नवांश कुंडली (D9 चक्र)"
            LanguageCode.GU -> "નવાંશ કુંડળી (D9 ચક્ર)"
            LanguageCode.KN -> "ನವಾಂಶ ಕುಂಡಲಿ (D9 ಚಕ್ರ)"
            LanguageCode.ML -> "നവാംശ ജാതകം (D9)"
            LanguageCode.PA -> "ਨਵਾਂਸ਼ ਕੁੰਡਲੀ (D9 ਚੱਕਰ)"
            LanguageCode.OR -> "ନବାଂଶ କୁଣ୍ଡଳୀ (D9 ଚକ୍ର)"
            LanguageCode.AS -> "নৱাংশ কুণ্ডলী (D9 চক্ৰ)"
            LanguageCode.UR -> "نوامش کنڈلی (D9)"
            LanguageCode.AR -> "خريطة نافامسا (D9)"
        }
    }

    fun animatedHint(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Tap any house to inspect planetary occupancies, traditional significations, and harmonic rashi."
        LanguageCode.HI -> "ग्रह स्थिति, पारंपरिक महत्व और राशि देखने के लिए किसी भी भाव पर टैप करें।"
        LanguageCode.HINGLISH -> "Kisi bhi house par tap karein aur usmein baithe grah aur rashi dekhein."
        LanguageCode.BN -> "গ্রহ অবস্থান, তাৎপর্য ও রাশি দেখতে যেকোনো ভাবে ট্যাপ করুন।"
        LanguageCode.TA -> "கிரக நிலை மற்றும் பாவ பலன்களை அறிய எந்த பாவத்தையும் தட்டவும்."
        LanguageCode.TE -> "గ్రహ స్థితులు మరియు రాశి వివరాల కోసం ఏదైనా భావంపై నొక్కండి."
        LanguageCode.MR -> "ग्रहस्थिती आणि फळे पाहण्यासाठी कोणत्याही स्थानावर टॅप करा."
        LanguageCode.GU -> "ગ્રહ સ્થિતિ અને મહત્વ જોવા માટે કોઈપણ ભાવ પર ટૅપ કરો."
        LanguageCode.KN -> "ಗ್ರಹ ಸ್ಥಿತಿ ಮತ್ತು ರಾಶಿ ವಿವರಗಳಿಗಾಗಿ ಯಾವುದೇ ಭಾವವನ್ನು ಟ್ಯಾಪ್ ಮಾಡಿ."
        LanguageCode.ML -> "ഗ്രഹനിലയും ഭാവഫലങ്ങളും കാണാൻ ഏതെങ്കിലും ഭാവത്തിൽ ടാപ്പ് ചെയ്യുക."
        LanguageCode.PA -> "ਗ੍ਰਹਿ ਸਥਿਤੀ ਅਤੇ ਰਾਸ਼ੀ ਦੇਖਣ ਲਈ ਕਿਸੇ ਵੀ ਭਾਵ 'ਤੇ ਟੈਪ ਕਰੋ।"
        LanguageCode.OR -> "ଗ୍ରହ ଅବସ୍ଥାନ ଓ ରାଶି ଦେଖିବାକୁ ଯେକୌଣସି ଭାବରେ ଟ୍ୟାପ୍ କରନ୍ତୁ।"
        LanguageCode.AS -> "গ্ৰহৰ অৱস্থান আৰু ৰাশি চাবলৈ যিকোনো ভাৱত টেপ কৰক।"
        LanguageCode.UR -> "سیاروں کی پوزیشن اور برج کی تفصیل دیکھنے کے لیے کسی بھی خانے پر ٹیپ کریں۔"
        LanguageCode.AR -> "اضغط على أي بيت لفحص الكواكب الموجودة فيه ودلالاته الفلكية."
    }

    fun animatedNoPlanets(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "No occupying grahas (ruled by lord)"
        LanguageCode.HI -> "कोई ग्रह स्थित नहीं (राशि स्वामी द्वारा शासित)"
        LanguageCode.HINGLISH -> "Koi grah nahi hai (lord dwara governed)"
        LanguageCode.BN -> "কোনো গ্রহ নেই (রাশি অধিপতি দ্বারা পরিচালিত)"
        LanguageCode.TA -> "கிரகங்கள் இல்லை (அதிபதி ஆட்சி)"
        LanguageCode.TE -> "గ్రహాలు లేవు (రాశ్యాధిపతి పాలన)"
        LanguageCode.MR -> "ग्रह स्थित नाहीत (स्वामी नियंत्रित)"
        LanguageCode.GU -> "કોઈ ગ્રહ નથી (રાશિ સ્વામી દ્વારા શાસિત)"
        LanguageCode.KN -> "ಯಾವುದೇ ಗ್ರಹಗಳಿಲ್ಲ (ಅಧಿಪತಿ ನಿಯಂತ್ರಿತ)"
        LanguageCode.ML -> "ഗ്രഹങ്ങളൊന്നുമില്ല (അധിപൻ നിയന്ത്രിക്കുന്നു)"
        LanguageCode.PA -> "ਕੋਈ ਗ੍ਰਹਿ ਨਹੀਂ (ਰਾਸ਼ੀ ਸੁਆਮੀ ਅਧੀਨ)"
        LanguageCode.OR -> "କୌଣସି ଗ୍ରହ ନାହିଁ (ରାଶି ସ୍ୱାମୀ ଶାସିତ)"
        LanguageCode.AS -> "কোনো গ্ৰহ নাই (ৰাশি স্বামী দ্বাৰা শাসিত)"
        LanguageCode.UR -> "کوئی سیارہ موجود نہیں (حاکم سیارے کے زیرِ اثر)"
        LanguageCode.AR -> "لا توجد كواكب مقيمة (يحكمه رب البيت)"
    }

    fun analysisSuiteHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ COMPLETE VEDIC & ASTRONOMICAL ANALYSIS SUITE"
        LanguageCode.HI -> "✦ संपूर्ण वैदिक एवं खगोलीय विश्लेषण सूट"
        LanguageCode.HINGLISH -> "✦ COMPLETE VEDIC & ASTRONOMICAL ANALYSIS"
        LanguageCode.BN -> "✦ সম্পূর্ণ বৈদিক ও জ্যোতির্বৈজ্ঞানিক বিশ্লেষণ"
        LanguageCode.TA -> "✦ முழுமையான வேத மற்றும் வானியல் ஆய்வு"
        LanguageCode.TE -> "✦ పూర్తి వేద & ఖగోళ విశ్లేషణ సూట్"
        LanguageCode.MR -> "✦ संपूर्ण वैदिक व खगोलीय विश्लेषण"
        LanguageCode.GU -> "✦ સંપૂર્ણ વૈદિક અને ખગોળીય વિશ્લેષણ"
        LanguageCode.KN -> "✦ ಸಂಪೂರ್ಣ ವೈದಿಕ ಮತ್ತು ಖಗೋಳ ವಿಶ್ಲೇಷಣೆ"
        LanguageCode.ML -> "✦ സമ്പൂർണ്ണ വേദ-ജ്യോതിശാസ്ത്ര വിശകലനം"
        LanguageCode.PA -> "✦ ਸੰਪੂਰਨ ਵੈਦਿਕ ਅਤੇ ਖਗੋਲੀ ਵਿਸ਼ਲੇਸ਼ਣ"
        LanguageCode.OR -> "✦ ସମ୍ପୂର୍ଣ୍ଣ ବୈଦିକ ଓ ଖଗୋଳୀୟ ବିଶ୍ଳେଷଣ"
        LanguageCode.AS -> "✦ সম্পূৰ্ণ বৈদিক আৰু জ্যোতিৰ্বৈজ্ঞানিক বিশ্লেষণ"
        LanguageCode.UR -> "✦ مکمل ویدک اور فلکیاتی تجزیہ سوٹ"
        LanguageCode.AR -> "✦ منظومة التحليل الفيدي والفلكي الشاملة"
    }

    fun tapMultipleCompare(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Tap multiple to compare"
        LanguageCode.HI -> "तुलना के लिए एक से अधिक चुनें"
        LanguageCode.HINGLISH -> "Compare karne ke liye tap karein"
        LanguageCode.BN -> "তুলনা করতে একাধিক ট্যাপ করুন"
        LanguageCode.TA -> "ஒப்பிட பலவற்றைத் தட்டவும்"
        LanguageCode.TE -> "పోల్చడానికి పలు గ్రహాలను నొక్కండి"
        LanguageCode.MR -> "तुलनेसाठी एकापेक्षा जास्त निवडा"
        LanguageCode.GU -> "સરખામણી માટે વધુ ગ્રહો પસંદ કરો"
        LanguageCode.KN -> "ಹೋಲಿಸಲು ಒಂದಕ್ಕಿಂತ ಹೆಚ್ಚು ಟ್ಯಾಪ್ ಮಾಡಿ"
        LanguageCode.ML -> "താരതമ്യം ചെയ്യാൻ ഒന്നിലധികം ടാപ്പ് ചെയ്യുക"
        LanguageCode.PA -> "ਤੁਲਨਾ ਕਰਨ ਲਈ ਕਈ ਟੈਪ ਕਰੋ"
        LanguageCode.OR -> "ତୁଳନା କରିବାକୁ ଏକାଧିକ ଟ୍ୟାପ୍ କରନ୍ତୁ"
        LanguageCode.AS -> "তুলনা কৰিবলৈ একাধিক টেপ কৰক"
        LanguageCode.UR -> "موازنہ کے لیے متعدد پر ٹیپ کریں"
        LanguageCode.AR -> "اضغط على أكثر من كوكب للمقارنة"
    }

    fun clearSelection(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Clear Selection"
        else -> AppI18n.t(lang, "common.clear")
    }

    fun selectedPlanetsHeader(count: Int, lang: LanguageCode): String {
        val cStr = LocaleUtils.formatInt(count, lang)
        return when (lang) {
            LanguageCode.EN -> "✦ $count PLANET${if (count > 1) "S" else ""} SELECTED:"
            LanguageCode.HI -> "✦ $cStr ग्रह चयनित:"
            LanguageCode.HINGLISH -> "✦ $cStr PLANET SELECTED:"
            LanguageCode.BN -> "✦ $cStr গ্রহ নির্বাচিত:"
            LanguageCode.TA -> "✦ $cStr கிரகம் தேர்வு:"
            LanguageCode.TE -> "✦ $cStr గ్రహం ఎంచుకోబడింది:"
            LanguageCode.MR -> "✦ $cStr ग्रह निवडले:"
            LanguageCode.GU -> "✦ $cStr ગ્રહ પસંદ:"
            LanguageCode.KN -> "✦ $cStr ಗ್ರಹ ಆಯ್ಕೆಯಾಗಿದೆ:"
            LanguageCode.ML -> "✦ $cStr ഗ്രഹം തിരഞ്ഞെടുത്തു:"
            LanguageCode.PA -> "✦ $cStr ਗ੍ਰਹਿ ਚੁਣੇ:"
            LanguageCode.OR -> "✦ $cStr ଗ୍ରହ ବଛାଯାଇଛି:"
            LanguageCode.AS -> "✦ $cStr গ্ৰহ নিৰ্বাচিত:"
            LanguageCode.UR -> "✦ $cStr سیارے منتخب:"
            LanguageCode.AR -> "✦ تم تحديد $cStr كوكب:"
        }
    }

    fun askSelectedBtn(singlePlanetLoc: String?, lang: LanguageCode): String = if (singlePlanetLoc != null) {
        when (lang) {
            LanguageCode.EN -> "Ask Astrologer About $singlePlanetLoc"
            LanguageCode.HI -> "$singlePlanetLoc के बारे में ज्योतिषी से पूछें"
            LanguageCode.HINGLISH -> "$singlePlanetLoc ke baare mein Astrologer se poochhein"
            LanguageCode.BN -> "$singlePlanetLoc সম্পর্কে জ্যোতিষীকে জিজ্ঞাসা করুন"
            LanguageCode.TA -> "$singlePlanetLoc பற்றி ஜோதிடரிடம் கேளுங்கள்"
            LanguageCode.TE -> "$singlePlanetLoc గురించి జ్యోతిష్యుడిని అడగండి"
            LanguageCode.MR -> "$singlePlanetLoc बद्दल ज्योतिषांना विचारा"
            LanguageCode.GU -> "$singlePlanetLoc વિશે જ્યોતિષીને પૂછો"
            LanguageCode.KN -> "$singlePlanetLoc ಬಗ್ಗೆ ಜ್ಯೋತಿಷಿಯನ್ನು ಕೇಳಿ"
            LanguageCode.ML -> "$singlePlanetLoc സംബന്ധിച്ച് ജ്യോതിഷിയോട് ചോദിക്കുക"
            LanguageCode.PA -> "$singlePlanetLoc ਬਾਰੇ ਜੋਤਸ਼ੀ ਨੂੰ ਪੁੱਛੋ"
            LanguageCode.OR -> "$singlePlanetLoc ବିଷୟରେ ଜ୍ୟୋତିଷୀଙ୍କୁ ପଚାରନ୍ତୁ"
            LanguageCode.AS -> "$singlePlanetLoc ৰ বিষয়ে জ্যোতিষীক সোধক"
            LanguageCode.UR -> "$singlePlanetLoc کے بارے میں نجومی سے پوچھیں"
            LanguageCode.AR -> "اسأل المنجم عن $singlePlanetLoc"
        }
    } else {
        when (lang) {
            LanguageCode.EN -> "Ask Astrologer About Selected Planets"
            LanguageCode.HI -> "चयनित ग्रहों के बारे में ज्योतिषी से पूछें"
            LanguageCode.HINGLISH -> "Selected Planets ke baare mein poochhein"
            LanguageCode.BN -> "নির্বাচিত গ্রহগুলি সম্পর্কে জিজ্ঞাসা করুন"
            LanguageCode.TA -> "தேர்ந்தெடுத்த கிரகங்கள் பற்றி கேளுங்கள்"
            LanguageCode.TE -> "ఎంచుకున్న గ్రహాల గురించి అడగండి"
            LanguageCode.MR -> "निवडलेल्या ग्रहांबद्दल विचारा"
            LanguageCode.GU -> "પસંદ કરેલા ગ્રહો વિશે પૂછો"
            LanguageCode.KN -> "ಆಯ್ಕೆಮಾಡಿದ ಗ್ರಹಗಳ ಬಗ್ಗೆ ಕೇಳಿ"
            LanguageCode.ML -> "തിരഞ്ഞെടുത്ത ഗ്രഹങ്ങളെക്കുറിച്ച് ചോദിക്കുക"
            LanguageCode.PA -> "ਚੁਣੇ ਗਏ ਗ੍ਰਹਿਆਂ ਬਾਰੇ ਪੁੱਛੋ"
            LanguageCode.OR -> "ବଛାଯାଇଥିବା ଗ୍ରହ ବିଷୟରେ ପଚାରନ୍ତୁ"
            LanguageCode.AS -> "নিৰ্বাচিত গ্ৰহসমূহৰ বিষয়ে সোধক"
            LanguageCode.UR -> "منتخب سیاروں کے بارے میں پوچھیں"
            LanguageCode.AR -> "اسأل المنجم عن الكواكب المحددة"
        }
    }

    fun panelYogasHeader(count: Int, lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ CLASSICAL PARASHARI YOGAS ($count DETECTED)"
        LanguageCode.HI -> "✦ शास्त्रीय पराशरी योग (${LocaleUtils.formatInt(count, lang)} प्राप्त)"
        LanguageCode.HINGLISH -> "✦ CLASSICAL PARASHARI YOGAS ($count MILE)"
        LanguageCode.BN -> "✦ শাস্ত্রীয় পরাশরী যোগ (${LocaleUtils.formatInt(count, lang)}টি)"
        LanguageCode.TA -> "✦ பாரம்பரிய பராசர யோகங்கள் (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.TE -> "✦ శాస్త్రీయ పరాశర యోగాలు (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.MR -> "✦ शास्त्रीय पराशरी योग (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.GU -> "✦ શાસ્ત્રીય પરાશરી યોગ (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.KN -> "✦ ಶಾಸ್ತ್ರೀಯ ಪರಾಶರ ಯೋಗಗಳು (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.ML -> "✦ ക്ലാസിക്കൽ പരാശര യോഗങ്ങൾ (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.PA -> "✦ ਕਲਾਸੀਕਲ ਪਰਾਸ਼ਰੀ ਯੋਗ (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.OR -> "✦ ଶାସ୍ତ୍ରୀୟ ପରାଶରୀ ଯୋଗ (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.AS -> "✦ শাস্ত্ৰীয় পৰাশৰী যোগ (${LocaleUtils.formatInt(count, lang)})"
        LanguageCode.UR -> "✦ کلاسیکی پراشری یوگ (${LocaleUtils.formatInt(count, lang)} پائے گئے)"
        LanguageCode.AR -> "✦ يوغا باراشاري الكلاسيكية (${LocaleUtils.formatInt(count, lang)})"
    }

    fun panelJaiminiHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ JAIMINI KARAKAMSA & ISHTA DEVATA"
        LanguageCode.HI -> "✦ जैमिनी कारकांश एवं इष्ट देवता"
        LanguageCode.HINGLISH -> "✦ JAIMINI KARAKAMSA & ISHTA DEVATA"
        LanguageCode.BN -> "✦ জৈমিনি কারকাংশ ও ইষ্ট দেবতা"
        LanguageCode.TA -> "✦ ஜைமினி காரகாம்சம் & இஷ்ட தெய்வம்"
        LanguageCode.TE -> "✦ జైమిని కారకాంశ & ఇష్ట దేవత"
        LanguageCode.MR -> "✦ जैमिनी कारकांश व इष्ट देवता"
        LanguageCode.GU -> "✦ જૈમિની કારકાંશ અને ઇષ્ટ દેવતા"
        LanguageCode.KN -> "✦ ಜೈಮಿನಿ ಕಾರಕಾಂಶ ಮತ್ತು ಇಷ್ಟ ದೇವತೆ"
        LanguageCode.ML -> "✦ ജൈമിനി കാരകാംശവും ഇഷ്ടദേവതയും"
        LanguageCode.PA -> "✦ ਜੈਮਿਨੀ ਕਾਰਕਾਂਸ਼ ਅਤੇ ਇਸ਼ਟ ਦੇਵਤਾ"
        LanguageCode.OR -> "✦ ଜୈମିନୀ କାରକାଂଶ ଓ ଇଷ୍ଟ ଦେବତା"
        LanguageCode.AS -> "✦ জৈমিনী কাৰকাংশ আৰু ইষ্ট দেৱতা"
        LanguageCode.UR -> "✦ جیمنی کارکامشا اور اشت دیوتا"
        LanguageCode.AR -> "✦ جايميني كاراكامسا والإله الحامي"
    }

    fun panelSavHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ SARVASHTAKAVARGA (SAV) — 12 SIGN BINDU STRENGTH"
        LanguageCode.HI -> "✦ सर्वाष्टकवर्ग (SAV) — १२ राशियों का बिंदु बल"
        LanguageCode.HINGLISH -> "✦ SARVASHTAKAVARGA (SAV) — 12 SIGN BINDU STRENGTH"
        LanguageCode.BN -> "✦ সর্বাষ্টকবর্গ (SAV) — ১২ রাশির বিন্দু বল"
        LanguageCode.TA -> "✦ சர்வாஷ்டவர்க்கம் (SAV) — 12 ராசி பரல்கள்"
        LanguageCode.TE -> "✦ సర్వాష్టకవర్గం (SAV) — 12 రాశుల బిందు బలం"
        LanguageCode.MR -> "✦ सर्वाष्टकवर्ग (SAV) — १२ राशींचे बिंदू बळ"
        LanguageCode.GU -> "✦ સર્વાષ્ટકવર્ગ (SAV) — ૧૨ રાશિ બિંદુ બળ"
        LanguageCode.KN -> "✦ ಸರ್ವಾಷ್ಟಕವರ್ಗ (SAV) — 12 ರಾಶಿಗಳ ಬಿಂದು ಬಲ"
        LanguageCode.ML -> "✦ സർവ്വാഷ്ടകവർഗ്ഗം (SAV) — 12 രാശി ബിന്ദുബലം"
        LanguageCode.PA -> "✦ ਸਰਵਾਸ਼ਟਕਵਰਗ (SAV) — 12 ਰਾਸ਼ੀਆਂ ਦਾ ਬਿੰਦੂ ਬਲ"
        LanguageCode.OR -> "✦ ସର୍ବାଷ୍ଟକବର୍ଗ (SAV) — ୧୨ ରାଶିର ବିନ୍ଦୁ ବଳ"
        LanguageCode.AS -> "✦ সৰ্বাষ্টকবৰ্গ (SAV) — ১২ ৰাশিৰ বিন্দু বল"
        LanguageCode.UR -> "✦ سرواشٹک ورگ (SAV) — 12 برجوں کی بندو طاقت"
        LanguageCode.AR -> "✦ سارفشتاكافارغا (SAV) — قوة النقاط لـ 12 برجاً"
    }

    fun panelBhavaHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ BHAVA CHALIT CUSP & PLANET SHIFT TABLE"
        LanguageCode.HI -> "✦ भाव चलित संधि एवं ग्रह परिवर्तन तालिका"
        LanguageCode.HINGLISH -> "✦ BHAVA CHALIT CUSP & PLANET SHIFT TABLE"
        LanguageCode.BN -> "✦ ভাব চলিত সন্ধি ও গ্রহ পরিবর্তন তালিকা"
        LanguageCode.TA -> "✦ பாவ சலித சந்தி & கிரக மாற்ற அட்டவணை"
        LanguageCode.TE -> "✦ భావ చలిత సంధి & గ్రహ మార్పు పట్టిక"
        LanguageCode.MR -> "✦ भाव चलित संधी व ग्रह बदल तक्ता"
        LanguageCode.GU -> "✦ ભાવ ચલિત સંધિ અને ગ્રહ ફેરફાર કોષ્ટક"
        LanguageCode.KN -> "✦ ಭಾವ ಚಲಿತ ಸಂಧಿ ಮತ್ತು ಗ್ರಹ ಬದಲಾವಣೆ ಪಟ್ಟಿ"
        LanguageCode.ML -> "✦ ഭാവ ചലിത സന്ധി & ഗ്രഹ മാറ്റ പട്ടിക"
        LanguageCode.PA -> "✦ ਭਾਵ ਚਲਿਤ ਸੰਧੀ ਅਤੇ ਗ੍ਰਹਿ ਤਬਦੀਲੀ ਸੂਚੀ"
        LanguageCode.OR -> "✦ ଭାବ ଚଳିତ ସନ୍ଧି ଓ ଗ୍ରହ ପରିବର୍ତ୍ତନ ସାରଣୀ"
        LanguageCode.AS -> "✦ ভাৱ চলিত সন্ধি আৰু গ্ৰহ পৰিৱৰ্তন তালিকা"
        LanguageCode.UR -> "✦ بھاوا چلت کَسپ اور سیارہ منتقلی جدول"
        LanguageCode.AR -> "✦ جدول بهافا شاليت وانتقال الكواكب"
    }

    fun dashaActiveCycle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "ACTIVE VIMSHOTTARI CYCLE (120-YEAR SYSTEM)"
        LanguageCode.HI -> "सक्रिय विंशोत्तरी दशा चक्र (१२०-वर्षीय प्रणाली)"
        LanguageCode.HINGLISH -> "ACTIVE VIMSHOTTARI CYCLE (120-YEAR SYSTEM)"
        LanguageCode.BN -> "সক্রিয় বিংশোত্তরী দশা চক্র (১২০ বছরের পদ্ধতি)"
        LanguageCode.TA -> "நடப்பு விம்ஷோத்தரி தசை (120-ஆண்டு முறை)"
        LanguageCode.TE -> "ప్రస్తుత వింశోత్తరి దశ చక్రం (120-ఏళ్ల పద్ధతి)"
        LanguageCode.MR -> "सक्रिय विंशोत्तरी दशा चक्र (१२०-वर्षे)"
        LanguageCode.GU -> "સક્રિય વિંશોત્તરી દશા ચક્ર (૧૨૦-વર્ષ)"
        LanguageCode.KN -> "ಪ್ರಸ್ತುತ ವಿಂಶೋತ್ತರಿ ದಶಾ ಚಕ್ರ (120-ವರ್ಷ)"
        LanguageCode.ML -> "നിലവിലെ വിംശോത്തരി ദശാചക്രം (120 വർഷം)"
        LanguageCode.PA -> "ਮੌਜੂਦਾ ਵਿੰਸ਼ੋਤਰੀ ਦਸ਼ਾ ਚੱਕਰ (120-ਸਾਲ)"
        LanguageCode.OR -> "ସକ୍ରିୟ ବିଂଶୋତ୍ତରୀ ଦଶା ଚକ୍ର (୧୨୦-ବର୍ଷ)"
        LanguageCode.AS -> "সক্ৰিয় বিংশোত্তৰী দশা চক্ৰ (১২০-বছৰ)"
        LanguageCode.UR -> "موجودہ ونشوتری دشا دور (120 سالہ نظام)"
        LanguageCode.AR -> "دورة داشا الفعالة (نظام 120 عاماً)"
    }

    fun shadbalaHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ SHADBALA — SIX-FOLD PLANETARY STRENGTH (RUPAS)"
        LanguageCode.HI -> "✦ षड्बल — छह-गुना ग्रह बल (रूप)"
        LanguageCode.HINGLISH -> "✦ SHADBALA — PLANETARY STRENGTH (RUPAS)"
        LanguageCode.BN -> "✦ ষড়বল — ছয়-গুণ গ্রহ বল (রূপ)"
        LanguageCode.TA -> "✦ ஷட்பலம் — ஆறு வகை கிரக பலம்"
        LanguageCode.TE -> "✦ షడ్బలం — ఆరు రకాల గ్రహ బలం"
        LanguageCode.MR -> "✦ षड्बल — सहा प्रकारचे ग्रह बळ"
        LanguageCode.GU -> "✦ ષડ્બળ — છ પ્રકારનું ગ્રહ બળ"
        LanguageCode.KN -> "✦ ಷಡ್ಬಲ — ಆರು ವಿಧದ ಗ್ರಹ ಬಲ"
        LanguageCode.ML -> "✦ ഷഡ്ബലം — ആറുവിധ ഗ്രഹബലം"
        LanguageCode.PA -> "✦ ਸ਼ਡਬਲ — ਛੇ-ਪੱਖੀ ਗ੍ਰਹਿ ਬਲ"
        LanguageCode.OR -> "✦ ଷଡ଼୍‌ବଳ — ଛଅ ପ୍ରକାର ଗ୍ରହ ବଳ"
        LanguageCode.AS -> "✦ ষড়বল — ছয়-বিধ গ্ৰহ বল"
        LanguageCode.UR -> "✦ شدبل — شش پہلو سیاروی قوت"
        LanguageCode.AR -> "✦ شادبالا — القوة السداسية للكواكب"
    }

    fun sudarshanaHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ SUDARSHANA CHAKRA (TRIPLE LAGNA • CHANDRA • SURYA WHEEL)"
        LanguageCode.HI -> "✦ सुदर्शन चक्र (त्रिक लग्न • चंद्र • सूर्य चक्र)"
        LanguageCode.HINGLISH -> "✦ SUDARSHANA CHAKRA (LAGNA • CHANDRA • SURYA)"
        LanguageCode.BN -> "✦ সুদর্শন চক্র (লগ্ন • চন্দ্র • সূর্য চক্রী)"
        LanguageCode.TA -> "✦ சுதர்சன சக்கரம் (லக்னம் • சந்திரன் • சூரியன்)"
        LanguageCode.TE -> "✦ సుదర్శన చక్రం (లగ్న • చంద్ర • సూర్య చక్రం)"
        LanguageCode.MR -> "✦ सुदर्शन चक्र (लग्न • चंद्र • सूर्य चक्र)"
        LanguageCode.GU -> "✦ સુદર્શન ચક્ર (લગ્ન • ચંદ્ર • સૂર્ય ચક્ર)"
        LanguageCode.KN -> "✦ ಸುದರ್ಶನ ಚಕ್ರ (ಲಗ್ನ • ಚಂದ್ರ • ಸೂರ್ಯ ಚಕ್ರ)"
        LanguageCode.ML -> "✦ സുദർശന ചക്രം (ലഗ്നം • ചന്ദ്രൻ • സൂര്യൻ)"
        LanguageCode.PA -> "✦ ਸੁਦਰਸ਼ਨ ਚੱਕਰ (ਲਗਨ • ਚੰਦਰਮਾ • ਸੂਰਜ)"
        LanguageCode.OR -> "✦ ସୁଦର୍ଶନ ଚକ୍ର (ଲଗ୍ନ • ଚନ୍ଦ୍ର • ସୂର୍ଯ୍ୟ)"
        LanguageCode.AS -> "✦ সুদৰ্শন চক্ৰ (লগ্ন • চন্দ্ৰ • সূৰ্য)"
        LanguageCode.UR -> "✦ سدرشن چکر (لگن • چاند • سورج)"
        LanguageCode.AR -> "✦ عجلة سودارشانا (الطالع والقمر والشمس)"
    }

    fun aspectsHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ PLANETARY ASPECTS (DRISHTI & GEOMETRIC ANGLES)"
        LanguageCode.HI -> "✦ ग्रह दृष्टि एवं ज्यामितीय कोण"
        LanguageCode.HINGLISH -> "✦ PLANETARY ASPECTS (DRISHTI)"
        LanguageCode.BN -> "✦ গ্রহের দৃষ্টি ও জ্যামিতিক কোণ"
        LanguageCode.TA -> "✦ கிரகப் பார்வை (திருஷ்டி)"
        LanguageCode.TE -> "✦ గ్రహ దృష్టులు & కోణాలు"
        LanguageCode.MR -> "✦ ग्रह दृष्टी व कोनीय योग"
        LanguageCode.GU -> "✦ ગ્રહ દૃષ્ટિ અને ભૌમિતિક ખૂણા"
        LanguageCode.KN -> "✦ ಗ್ರಹ ದೃಷ್ಟಿ ಮತ್ತು ಕೋನಗಳು"
        LanguageCode.ML -> "✦ ഗ്രഹ ദൃഷ്ടിയും കോണുകളും"
        LanguageCode.PA -> "✦ ਗ੍ਰਹਿ ਦ੍ਰਿਸ਼ਟੀ ਅਤੇ ਕੋਣ"
        LanguageCode.OR -> "✦ ଗ୍ରହ ଦୃଷ୍ଟି ଓ କୋଣ"
        LanguageCode.AS -> "✦ গ্ৰহ দৃষ্টি আৰু কোণ"
        LanguageCode.UR -> "✦ سیاروں کی نظریں (درشتی)"
        LanguageCode.AR -> "✦ الزوايا والارتباطات الكوكبية"
    }

    fun transitsHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ ACTIVE PLANETARY TRANSITS (GOCHAR)"
        LanguageCode.HI -> "✦ सक्रिय ग्रह गोचर (वर्तमान स्थिति)"
        LanguageCode.HINGLISH -> "✦ ACTIVE PLANETARY TRANSITS (GOCHAR)"
        LanguageCode.BN -> "✦ সক্রিয় গ্রহ গোচর"
        LanguageCode.TA -> "✦ நடப்பு கிரக பெயர்ச்சி (கோச்சாரம்)"
        LanguageCode.TE -> "✦ ప్రస్తుత గ్రహ గోచారం"
        LanguageCode.MR -> "✦ सक्रिय ग्रह गोचर"
        LanguageCode.GU -> "✦ સક્રિય ગ્રહ ગોચર"
        LanguageCode.KN -> "✦ ಸಕ್ರಿಯ ಗ್ರಹ ಗೋಚಾರ"
        LanguageCode.ML -> "✦ സജീവ ഗ്രഹ ഗോചരം"
        LanguageCode.PA -> "✦ ਮੌਜੂਦਾ ਗ੍ਰਹਿ ਗੋਚਰ"
        LanguageCode.OR -> "✦ ସକ୍ରିୟ ଗ୍ରହ ଗୋଚର"
        LanguageCode.AS -> "✦ সক্ৰিয় গ্ৰহ গোচৰ"
        LanguageCode.UR -> "✦ موجودہ سیاروں کا گوچر"
        LanguageCode.AR -> "✦ عبورات الكواكب النشطة"
    }
}
