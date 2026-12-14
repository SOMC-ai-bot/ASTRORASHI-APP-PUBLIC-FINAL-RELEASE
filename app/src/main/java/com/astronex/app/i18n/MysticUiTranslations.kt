package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * 15-language UI labels for Mystic Ribbon, Zodiac Masterclass Modal, Discover Hero Pitch,
 * Company Footer forms, and Auth validation messages while preserving exact EN strings.
 */
object MysticUiTranslations {
    fun lunarHeaderTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Psychic Readings & Lunar Calendar"
        else -> AppI18n.t(lang, "home.lunar_title")
    }

    fun zodiacHeaderBadge(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ SIDEREAL ZODIAC MASTERCLASSES"
        else -> AppI18n.t(lang, "home.zodiac_explorer_badge")
    }

    fun zodiacHeaderTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Know Yourself Through Your Sign"
        else -> AppI18n.t(lang, "home.zodiac_explorer_title")
    }

    fun zodiacHeaderDesc(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Click any of the 12 cosmic constellations to open its comprehensive natal blueprint, planetary rulership, and full chart dossier."
        LanguageCode.HI -> "विस्तृत जन्म कुंडली विवरण, ग्रह स्वामी और संपूर्ण राशि विश्लेषण देखने के लिए 12 राशियों में से किसी पर भी क्लिक करें।"
        LanguageCode.HINGLISH -> "Apna complete natal blueprint, planet lord aur rashifal dossier dekhne ke liye kisi bhi 12 rashiyon par click karein."
        LanguageCode.BN -> "বিস্তারিত জন্মকুণ্ডলী, গ্রহাধিপতি ও সম্পূর্ণ রাশিচক্র বিবরণ দেখতে ১২টি রাশির যেকোনোটিতে ক্লিক করুন।"
        LanguageCode.TA -> "விரிவான ஜாதக அமைப்பு, கிரக ஆட்சி மற்றும் முழு ராசி பலன்களை அறிய 12 ராசிகளில் ஒன்றைக் கிளிக் செய்யவும்."
        LanguageCode.TE -> "పూర్తి జన్మ కుండలి విశ్లేషణ, గ్రహ ఆధిపత్యం మరియు రాశి వివరాల కోసం 12 రాశులలో ఏదైనా క్లిక్ చేయండి."
        LanguageCode.MR -> "संपूर्ण जन्मकुंडली, ग्रह स्वामी आणि राशीचे सखोल विश्लेषण पाहण्यासाठी १२ राशींपैकी एकावर क्लिक करा."
        LanguageCode.GU -> "વિગતવાર જન્મકુંડળી, ગ્રહ અધિપતિ અને સંપૂર્ણ રાશિ વિશ્લેષણ જોવા માટે ૧૨ રાશિઓમાંથી કોઈપણ પર ક્લિક કરો."
        LanguageCode.KN -> "ವಿವರವಾದ ಜನ್ಮ ಕುಂಡಲಿ, ಗ್ರಹ ಆಳ್ವಿಕೆ ಮತ್ತು ಸಂಪೂರ್ಣ ರಾಶಿ ವಿಶ್ಲೇಷಣೆಗಾಗಿ 12 ರಾಶಿಗಳಲ್ಲಿ ಒಂದನ್ನು ಕ್ಲಿಕ್ ಮಾಡಿ."
        LanguageCode.ML -> "വിശദമായ ജാതക വിവരണം, ഗ്രഹാധിപത്യം, പൂർണ്ണ രാശി വിശകലനം എന്നിവയ്ക്കായി 12 രാശികളിൽ ഒന്നിൽ ക്ലിക്ക് ചെയ്യുക."
        LanguageCode.PA -> "ਵਿਸਤ੍ਰਿਤ ਜਨਮ ਕੁੰਡਲੀ, ਗ੍ਰਹਿ ਸੁਆਮੀ ਅਤੇ ਪੂਰੀ ਰਾਸ਼ੀ ਜਾਣਕਾਰੀ ਖੋਲ੍ਹਣ ਲਈ 12 ਰਾਸ਼ੀਆਂ ਵਿੱਚੋਂ ਕਿਸੇ 'ਤੇ ਵੀ ਕਲਿੱਕ ਕਰੋ।"
        LanguageCode.OR -> "ସମ୍ପୂର୍ଣ୍ଣ ଜନ୍ମ କୁଣ୍ଡଳୀ, ଗ୍ରହ ଅଧିପତି ଏବଂ ରାଶି ବିଶ୍ଳେଷଣ ଦେଖିବା ପାଇଁ ୧୨ଟି ରାଶିରୁ ଯେକୌଣସି ଉପରେ କ୍ଲিক୍ କରନ୍ତୁ।"
        LanguageCode.AS -> "বিস্তৃত জন্ম কুণ্ডলী, গ্ৰহ অধিপতি আৰু সম্পূৰ্ণ ৰাশি বিশ্লেষণ চাবলৈ ১২টা ৰাশিৰ যিকোনো এটাত ক্লিক কৰক।"
        LanguageCode.UR -> "تفصیلی زائچہ، سیاروں کی حکمرانی اور مکمل برج رپورٹ کھولنے کے لیے 12 برجوں میں سے کسی پر کلک کریں۔"
        LanguageCode.AR -> "انقر على أي من الأبراج الاثني عشر لفتح ملفها الفلكي الشامل وحكم الكواكب وخريطة الميلاد."
    }

    fun viewChartArrow(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "View Chart →"
        LanguageCode.HI -> "कुंडली देखें →"
        LanguageCode.HINGLISH -> "Chart Dekhein →"
        LanguageCode.BN -> "কুষ্ঠি দেখুন →"
        LanguageCode.TA -> "ஜாதகம் காண்க →"
        LanguageCode.TE -> "కుండలి చూడండి →"
        LanguageCode.MR -> "कुंडली पहा →"
        LanguageCode.GU -> "કુંડળી જુઓ →"
        LanguageCode.KN -> "ಕುಂಡಲಿ ನೋಡಿ →"
        LanguageCode.ML -> "ജാതകം കാണുക →"
        LanguageCode.PA -> "ਕੁੰਡਲੀ ਦੇਖੋ →"
        LanguageCode.OR -> "କୁଣ୍ଡଳୀ ଦେଖନ୍ତୁ →"
        LanguageCode.AS -> "কুণ্ডলী চাওক →"
        LanguageCode.UR -> "زائچہ دیکھیں ←"
        LanguageCode.AR -> "عرض الخريطة ←"
    }

    fun openZodiacGuideLabel(lang: LanguageCode, localizedSignName: String): String = when (lang) {
        LanguageCode.EN -> "Open Complete $localizedSignName Chart & Deep Guide"
        LanguageCode.HI -> "$localizedSignName कुंडली और गहन मार्गदर्शिका खोलें"
        LanguageCode.HINGLISH -> "Poori $localizedSignName Chart & Deep Guide Kholein"
        LanguageCode.BN -> "$localizedSignName সম্পূর্ণ কুষ্ঠি ও গাইড দেখুন"
        LanguageCode.TA -> "முழு $localizedSignName ஜாதகம் & வழிகாட்டியைத் திற"
        LanguageCode.TE -> "పూర్తి $localizedSignName కుండలి & గైడ్ తెరవండి"
        LanguageCode.MR -> "संपूर्ण $localizedSignName कुंडली आणि मार्गदर्शिका पहा"
        LanguageCode.GU -> "સંપૂર્ણ $localizedSignName કુંડળી અને માર્ગદર્શિકા ખોલો"
        LanguageCode.KN -> "ಸಂಪೂರ್ಣ $localizedSignName ಕುಂಡಲಿ ಮತ್ತು ಮಾರ್ಗದರ್ಶಿ ತೆರೆಯಿರಿ"
        LanguageCode.ML -> "പൂർണ്ണ $localizedSignName ജാതകവും ഗൈഡും തുറക്കുക"
        LanguageCode.PA -> "ਪੂਰੀ $localizedSignName ਕੁੰਡਲੀ ਅਤੇ ਗਾਈਡ ਖੋਲ੍ਹੋ"
        LanguageCode.OR -> "ସମ୍ପୂର୍ଣ୍ଣ $localizedSignName କୁଣ୍ଡଳୀ ଓ ଗାଇଡ୍ ଖୋଲନ୍ତୁ"
        LanguageCode.AS -> "সম্পূৰ্ণ $localizedSignName কুণ্ডলী আৰু গাইড খোলক"
        LanguageCode.UR -> "مکمل $localizedSignName زائچہ اور گائیڈ کھولیں"
        LanguageCode.AR -> "فتح خريطة $localizedSignName والدليل الشامل"
    }

    fun labelElement(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Element:"
        LanguageCode.HI -> "तत्व:"
        LanguageCode.HINGLISH -> "Tatva (Element):"
        LanguageCode.BN -> "উপাদান:"
        LanguageCode.TA -> "பூதம் (Element):"
        LanguageCode.TE -> "తత్వం:"
        LanguageCode.MR -> "तत्त्व:"
        LanguageCode.GU -> "તત્વ:"
        LanguageCode.KN -> "ತತ್ವ:"
        LanguageCode.ML -> "മൂലകം:"
        LanguageCode.PA -> "ਤੱਤ:"
        LanguageCode.OR -> "ତତ୍ତ୍ୱ:"
        LanguageCode.AS -> "তত্ত্ব:"
        LanguageCode.UR -> "عنصر:"
        LanguageCode.AR -> "العنصر:"
    }

    fun labelModality(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Modality:"
        LanguageCode.HI -> "स्वभाव (चर/स्थिर):"
        LanguageCode.HINGLISH -> "Modality:"
        LanguageCode.BN -> "স্বভাব:"
        LanguageCode.TA -> "தன்மை:"
        LanguageCode.TE -> "స్వభావం:"
        LanguageCode.MR -> "स्वभाव:"
        LanguageCode.GU -> "સ્વભાવ:"
        LanguageCode.KN -> "ಸ್ವಭಾವ:"
        LanguageCode.ML -> "സ്വഭാവം:"
        LanguageCode.PA -> "ਸੁਭਾਅ:"
        LanguageCode.OR -> "ସ୍ୱଭାବ:"
        LanguageCode.AS -> "স্বভাৱ:"
        LanguageCode.UR -> "کیفیت:"
        LanguageCode.AR -> "الطبيعة:"
    }

    fun labelRulingLord(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Ruling Lord:"
        LanguageCode.HI -> "राशि स्वामी:"
        LanguageCode.HINGLISH -> "Ruling Lord:"
        LanguageCode.BN -> "রাশি অধিপতি:"
        LanguageCode.TA -> "ராசி அதிபதி:"
        LanguageCode.TE -> "రాశ్యాధిపతి:"
        LanguageCode.MR -> "राशी स्वामी:"
        LanguageCode.GU -> "રાશિ સ્વામી:"
        LanguageCode.KN -> "ರಾಶ್ಯಾಧಿಪತಿ:"
        LanguageCode.ML -> "രാശ്യാധിപൻ:"
        LanguageCode.PA -> "ਰਾਸ਼ੀ ਸੁਆਮੀ:"
        LanguageCode.OR -> "ରାଶି ସ୍ୱାମୀ:"
        LanguageCode.AS -> "ৰাশি স্বামী:"
        LanguageCode.UR -> "حاکم سیارہ:"
        LanguageCode.AR -> "الكوكب الحاكم:"
    }

    fun labelBodyAnatomy(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Body Anatomy:"
        LanguageCode.HI -> "शरीर अंग:"
        LanguageCode.HINGLISH -> "Body Anatomy:"
        LanguageCode.BN -> "শরীরের অংশ:"
        LanguageCode.TA -> "உடல் உறுப்பு:"
        LanguageCode.TE -> "శరీర భాగం:"
        LanguageCode.MR -> "शरीर अवयव:"
        LanguageCode.GU -> "શરીરના અંગ:"
        LanguageCode.KN -> "ದೇಹದ ಅಂಗ:"
        LanguageCode.ML -> "ശരീരഭാഗം:"
        LanguageCode.PA -> "ਸਰੀਰ ਦੇ ਅੰਗ:"
        LanguageCode.OR -> "ଶରୀର ଅଙ୍ଗ:"
        LanguageCode.AS -> "শৰীৰৰ অংগ:"
        LanguageCode.UR -> "جسمانی اعضا:"
        LanguageCode.AR -> "العضو المرتبط:"
    }

    fun labelKarmicSuperpower(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Karmic Superpower:"
        LanguageCode.HI -> "✦ कर्मिक विशेष शक्ति:"
        LanguageCode.HINGLISH -> "✦ Karmic Superpower:"
        LanguageCode.BN -> "✦ কর্মিক বিশেষ শক্তি:"
        LanguageCode.TA -> "✦ கர்ம ஆற்றல்:"
        LanguageCode.TE -> "✦ కర్మ శక్తి:"
        LanguageCode.MR -> "✦ कर्मिक सामर्थ्य:"
        LanguageCode.GU -> "✦ કર્મિક વિશેષ શક્તિ:"
        LanguageCode.KN -> "✦ ಕರ್ಮ ಶಕ್ತಿ:"
        LanguageCode.ML -> "✦ കർമ്മ ശക്തി:"
        LanguageCode.PA -> "✦ ਕਰਮਿਕ ਸ਼ਕਤੀ:"
        LanguageCode.OR -> "✦ କର୍ମିକ ଶକ୍ତି:"
        LanguageCode.AS -> "✦ কৰ্মিক শক্তি:"
        LanguageCode.UR -> "✦ کرم کی خاص قوت:"
        LanguageCode.AR -> "✦ الهبة الكرمية:"
    }

    fun modalNakshatraTitle(lang: LanguageCode, signUpper: String): String = when (lang) {
        LanguageCode.EN -> "✦ STELLAR CONSTELLATIONS INSIDE $signUpper"
        LanguageCode.HI -> "✦ $signUpper राशि के अंतर्गत नक्षत्र"
        LanguageCode.HINGLISH -> "✦ $signUpper MEIN SHAMIL NAKSHATRAS"
        LanguageCode.BN -> "✦ $signUpper রাশির অন্তর্গত নক্ষত্রসমূহ"
        LanguageCode.TA -> "✦ $signUpper ராசியில் உள்ள நட்சத்திரங்கள்"
        LanguageCode.TE -> "✦ $signUpper రాశిలోని నక్షత్రాలు"
        LanguageCode.MR -> "✦ $signUpper राशीतील नक्षत्रे"
        LanguageCode.GU -> "✦ $signUpper રાશિમાં સમાવિષ્ટ નક્ષત્રો"
        LanguageCode.KN -> "✦ $signUpper ರಾಶಿಯಲ್ಲಿರುವ ನಕ್ಷತ್ರಗಳು"
        LanguageCode.ML -> "✦ $signUpper രാശിയിലെ നക്ഷത്രങ്ങൾ"
        LanguageCode.PA -> "✦ $signUpper ਰਾਸ਼ੀ ਵਿੱਚ ਨਕਸ਼ੱਤਰ"
        LanguageCode.OR -> "✦ $signUpper ରାଶିରେ ଥିବା ନକ୍ଷତ୍ର"
        LanguageCode.AS -> "✦ $signUpper ৰাশিৰ অন্তৰ্গত নক্ষত্ৰসমূহ"
        LanguageCode.UR -> "✦ $signUpper برج کے تحت نکشتر"
        LanguageCode.AR -> "✦ المنازل القمرية داخل برج $signUpper"
    }

    fun modalBlueprintTitle(lang: LanguageCode, signName: String, sanskrit: String): String = when (lang) {
        LanguageCode.EN -> "The Cosmic Blueprint of $signName ($sanskrit)"
        LanguageCode.HI -> "$signName ($sanskrit) का ब्रह्मांडीय स्वरूप"
        LanguageCode.HINGLISH -> "$signName ($sanskrit) ka Cosmic Blueprint"
        LanguageCode.BN -> "$signName ($sanskrit)-এর মহাজাগতিক রূপরেখা"
        LanguageCode.TA -> "$signName ($sanskrit) ராசியின் ஆழமான அமைப்பு"
        LanguageCode.TE -> "$signName ($sanskrit) విశ్వ స్వరూపం"
        LanguageCode.MR -> "$signName ($sanskrit) राशीचा सखोल आराखडा"
        LanguageCode.GU -> "$signName ($sanskrit) નું બ્રહ્માંડીય સ્વરૂપ"
        LanguageCode.KN -> "$signName ($sanskrit) ರಾಶಿಯ ಬ್ರಹ್ಮಾಂಡ ನಕ್ಷೆ"
        LanguageCode.ML -> "$signName ($sanskrit) രാശിയുടെ പ്രപഞ്ച ഘടന"
        LanguageCode.PA -> "$signName ($sanskrit) ਦਾ ਬ੍ਰਹਿਮੰਡੀ ਸਰੂਪ"
        LanguageCode.OR -> "$signName ($sanskrit) ର ବ୍ରହ୍ମାଣ୍ଡୀୟ ସ୍ୱରୂପ"
        LanguageCode.AS -> "$signName ($sanskrit) ৰ মহাজাগতিক ৰূপৰেখা"
        LanguageCode.UR -> "$signName ($sanskrit) کا کائناتی نقشہ"
        LanguageCode.AR -> "المخطط الكوني لبرج $signName ($sanskrit)"
    }

    fun modalStrengthsTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Core Strengths & Powers"
        LanguageCode.HI -> "✦ प्रमुख शक्तियां एवं गुण"
        LanguageCode.HINGLISH -> "✦ Mukhya Taqat aur Gun"
        LanguageCode.BN -> "✦ মূল শক্তি ও গুণাবলী"
        LanguageCode.TA -> "✦ முக்கிய பலங்கள்"
        LanguageCode.TE -> "✦ ప్రధాన బలాలు"
        LanguageCode.MR -> "✦ मुख्य बलस्थाने"
        LanguageCode.GU -> "✦ મુખ્ય શક્તિઓ અને ગુણો"
        LanguageCode.KN -> "✦ ಪ್ರಮುಖ ಶಕ್ತಿಗಳು"
        LanguageCode.ML -> "✦ പ്രധാന ശക്തികൾ"
        LanguageCode.PA -> "✦ ਮੁੱਖ ਤਾਕਤਾਂ ਅਤੇ ਗੁਣ"
        LanguageCode.OR -> "✦ ପ୍ରମୁଖ ଶକ୍ତି ଓ ଗୁଣ"
        LanguageCode.AS -> "✦ মূল শক্তি আৰু গুণাৱলী"
        LanguageCode.UR -> "✦ بنیادی خوبیاں اور قوتیں"
        LanguageCode.AR -> "✦ نقاط القوة الأساسية"
    }

    fun modalChallengesTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ Karmic Growth Edges"
        LanguageCode.HI -> "✦ आत्म-विकास के क्षेत्र"
        LanguageCode.HINGLISH -> "✦ Sudhaar ke Kshetra"
        LanguageCode.BN -> "✦ কর্মিক উন্নতির ক্ষেত্র"
        LanguageCode.TA -> "✦ வளர்ச்சி காண வேண்டியவை"
        LanguageCode.TE -> "✦ జాగ్రత్త వహించాల్సిన అంశాలు"
        LanguageCode.MR -> "✦ सुधारणेची क्षेत्रे"
        LanguageCode.GU -> "✦ સુધારણાના ક્ષેત્રો"
        LanguageCode.KN -> "✦ ಸುಧಾರಿಸಬೇಕಾದ ಅಂಶಗಳು"
        LanguageCode.ML -> "✦ ശ്രദ്ധിക്കേണ്ട മേഖലകൾ"
        LanguageCode.PA -> "✦ ਸੁਧਾਰ ਦੇ ਖੇਤਰ"
        LanguageCode.OR -> "✦ ଉନ୍ନତିର କ୍ଷେତ୍ର"
        LanguageCode.AS -> "✦ উন্নতিৰ দিশসমূহ"
        LanguageCode.UR -> "✦ اصلاح طلب پہلو"
        LanguageCode.AR -> "✦ مجالات النمو والتوازن"
    }

    fun modalCareerTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Prime Vocational Trajectories"
        LanguageCode.HI -> "प्रमुख करियर व व्यवसाय क्षेत्र"
        LanguageCode.HINGLISH -> "Best Career Options"
        LanguageCode.BN -> "উপযুক্ত কর্মক্ষেত্রসমূহ"
        LanguageCode.TA -> "சிறந்த தொழில் துறைகள்"
        LanguageCode.TE -> "అనుకూలమైన వృత్తి రంగాలు"
        LanguageCode.MR -> "प्रमुख करिअर क्षेत्रे"
        LanguageCode.GU -> "શ્રેષ્ઠ કારકિર્દી ક્ષેત્રો"
        LanguageCode.KN -> "ಪ್ರಮುಖ ವೃತ್ತಿ ಕ್ಷೇತ್ರಗಳು"
        LanguageCode.ML -> "അനുയോജ്യമായ തൊഴിൽ മേഖലകൾ"
        LanguageCode.PA -> "ਮੁੱਖ ਕਰੀਅਰ ਖੇਤਰ"
        LanguageCode.OR -> "ପ୍ରମୁଖ କ୍ୟାରିଅର କ୍ଷେତ୍ର"
        LanguageCode.AS -> "প্ৰধান কেৰিয়াৰ ক্ষেত্ৰ"
        LanguageCode.UR -> "بہترین پیشہ ورانہ شعبے"
        LanguageCode.AR -> "المسارات المهنية المناسبة"
    }

    fun modalSynastryTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Auspicious Partner Synastry"
        LanguageCode.HI -> "शुभ जीवनसाथी व राशियों से सामंजस्य"
        LanguageCode.HINGLISH -> "Best Partner Compatibility"
        LanguageCode.BN -> "শুভ সঙ্গী ও রাশি সামঞ্জস্য"
        LanguageCode.TA -> "பொருத்தமான ராசிகள்"
        LanguageCode.TE -> "అనుకూల రాశుల పొంతన"
        LanguageCode.MR -> "शुभ जोडीदार राशी"
        LanguageCode.GU -> "શુભ જીવનસાથી રાશિઓ"
        LanguageCode.KN -> "ಶುಭ ಜೋಡಿ ರಾಶಿಗಳು"
        LanguageCode.ML -> "അനുയോജ്യമായ രാശികൾ"
        LanguageCode.PA -> "ਸ਼ੁਭ ਸਾਥੀ ਰਾਸ਼ੀਆਂ"
        LanguageCode.OR -> "ଶୁଭ ସାଥୀ ରାଶି"
        LanguageCode.AS -> "শুভ সংগী ৰাশি"
        LanguageCode.UR -> "موزوں شریک حیات کے برج"
        LanguageCode.AR -> "التوافق الفلكي مع الأبراج"
    }

    fun modalBestCompatPrefix(lang: LanguageCode, listText: String): String = when (lang) {
        LanguageCode.EN -> "Best compatibility with: $listText"
        LanguageCode.HI -> "सर्वोत्तम सामंजस्य: $listText"
        LanguageCode.HINGLISH -> "Best compatibility: $listText"
        LanguageCode.BN -> "সেরা সামঞ্জস্য: $listText"
        LanguageCode.TA -> "சிறந்த பொருத்தம்: $listText"
        LanguageCode.TE -> "ఉత్తమ పొంతన: $listText"
        LanguageCode.MR -> "सर्वोत्तम जुळणी: $listText"
        LanguageCode.GU -> "શ્રેષ્ઠ સુસંગતતા: $listText"
        LanguageCode.KN -> "ಅತ್ಯುತ್ತಮ ಹೊಂದಾಣಿಕೆ: $listText"
        LanguageCode.ML -> "മികച്ച പൊരുത്തം: $listText"
        LanguageCode.PA -> "ਸਭ ਤੋਂ ਵਧੀਆ ਮੇਲ: $listText"
        LanguageCode.OR -> "ଶ୍ରେଷ୍ଠ ସାମଞ୍ଜସ୍ୟ: $listText"
        LanguageCode.AS -> "শ্ৰেষ্ঠ সামঞ্জস্য: $listText"
        LanguageCode.UR -> "بہترین ہم آہنگی: $listText"
        LanguageCode.AR -> "أفضل توافق مع: $listText"
    }

    fun modalMantraHeader(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "SACRED PLANETARY BEEJ MANTRA"
        LanguageCode.HI -> "पवित्र ग्रह बीज मंत्र"
        LanguageCode.HINGLISH -> "PAVITRA GRAHA BEEJ MANTRA"
        LanguageCode.BN -> "পবিত্র গ্রহ বীজ মন্ত্র"
        LanguageCode.TA -> "புனித கிரக பீஜ மந்திரம்"
        LanguageCode.TE -> "పవిత్ర గ్రహ బీజ మంత్రం"
        LanguageCode.MR -> "पवित्र ग्रह बीज मंत्र"
        LanguageCode.GU -> "પવિત્ર ગ્રહ બીજ મંત્ર"
        LanguageCode.KN -> "ಪವಿತ್ರ ಗ್ರಹ ಬೀಜ ಮಂತ್ರ"
        LanguageCode.ML -> "പുണ്യ ഗ്രഹ ബീജ മന്ത്രം"
        LanguageCode.PA -> "ਪਵਿੱਤਰ ਗ੍ਰਹਿ ਬੀਜ ਮੰਤਰ"
        LanguageCode.OR -> "ପବିତ୍ର ଗ୍ରହ ବୀଜ ମନ୍ତ୍ର"
        LanguageCode.AS -> "পৱিত্ৰ গ্ৰহ বীজ মন্ত্ৰ"
        LanguageCode.UR -> "مقدس سیاروی منتر"
        LanguageCode.AR -> "الذكر الكوكبي المقدس"
    }

    fun modalMantraHint(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Recite 108 times at sunrise or dusk to harmonize planetary energies."
        LanguageCode.HI -> "ग्रह ऊर्जा को संतुलित करने के लिए सूर्योदय या संध्या के समय १०८ बार जप करें।"
        LanguageCode.HINGLISH -> "Graha urja ko santulit karne ke liye subah ya shaam 108 baar jaap karein."
        LanguageCode.BN -> "গ্রহের শক্তি ভারসাম্য করতে সূর্যোদয় বা সন্ধ্যায় ১০৮ বার জপ করুন।"
        LanguageCode.TA -> "கிரக சக்திகளை சமநிலைப்படுத்த சூரிய உதயம் அல்லது மாலையில் 108 முறை பாராயணம் செய்யவும்."
        LanguageCode.TE -> "గ్రహ శక్తులను సమతుల్యం చేయడానికి సూర్యోదయం లేదా సంధ్యా సమయంలో 108 సార్లు జపించండి."
        LanguageCode.MR -> "ग्रह ऊर्जा संतुलित करण्यासाठी सूर्योदय किंवा संध्याकाळी १०८ वेळा जप करा."
        LanguageCode.GU -> "ગ્રહ ઊર્જાને સંતુલિત કરવા સૂર્યોદય કે સંધ્યા સમયે ૧૦૮ વાર જાપ કરો."
        LanguageCode.KN -> "ಗ್ರಹ ಶಕ್ತಿಗಳನ್ನು ಸಮತೋಲನಗೊಳಿಸಲು ಸೂರ್ಯೋದಯ ಅಥವಾ ಸಂಜೆ 108 ಬಾರಿ ಪಠಿಸಿ."
        LanguageCode.ML -> "ഗ്രഹോർജ്ജം സന്തുലിതമാക്കാൻ സൂര്യോദയത്തിലോ സന്ധ്യയിലോ 108 തവണ ജപിക്കുക."
        LanguageCode.PA -> "ਗ੍ਰਹਿ ਊਰਜਾ ਨੂੰ ਸੰਤੁਲਿਤ ਕਰਨ ਲਈ ਸਵੇਰੇ ਜਾਂ ਸ਼ਾਮ 108 ਵਾਰ ਜਾਪ ਕਰੋ।"
        LanguageCode.OR -> "ଗ୍ରହ ଶକ୍ତିକୁ ସନ୍ତୁଳିତ କରିବାକୁ ସୂର୍ଯ୍ୟୋଦୟ କିମ୍ବା ସନ୍ଧ୍ୟାରେ ୧୦୮ ଥର ଜପ କରନ୍ତୁ।"
        LanguageCode.AS -> "গ্ৰহৰ শক্তি ভাৰসাম্য কৰিবলৈ সূৰ্যোদয় বা গধূলি ১০৮ বাৰ জপ কৰক।"
        LanguageCode.UR -> "سیاروں کی توانائی کو متوازن رکھنے کے لیے طلوع یا غروب آفتاب پر 108 مرتبہ تلاوت کریں۔"
        LanguageCode.AR -> "يُردد 108 مرات عند الشروق أو الغروب لموازنة الطاقات الكوكبية."
    }

    fun closeDossier(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Close Dossier"
        else -> AppI18n.t(lang, "common.close")
    }

    fun askAstrologerBtn(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Ask Astrologer"
        else -> AppI18n.t(lang, "home.ask_ai_cta")
    }

    fun calculateBirthChartBtn(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Calculate Birth Chart"
        else -> AppI18n.t(lang, "home.explore_birth_chart")
    }

    fun askSignForecastPrompt(lang: LanguageCode, signName: String, sanskrit: String): String = when (lang) {
        LanguageCode.EN -> "Tell me my complete astrological forecast and karma lessons for $signName ($sanskrit)"
        LanguageCode.HI -> "$signName ($sanskrit) के लिए मेरा संपूर्ण ज्योतिषीय भविष्यफल और कर्मिक पाठ बताएं।"
        LanguageCode.HINGLISH -> "$signName ($sanskrit) ke liye mera complete rashifal aur karma lessons batayein."
        LanguageCode.BN -> "$signName ($sanskrit) রাশির জন্য আমার সম্পূর্ণ জ্যোতিষ ভবিষ্যদ্বাণী ও কর্মফল বলুন।"
        LanguageCode.TA -> "$signName ($sanskrit) ராசிக்கான எனது முழு ஜோதிட பலன்கள் மற்றும் கர்ம பாடங்களைக் கூறுங்கள்."
        LanguageCode.TE -> "$signName ($sanskrit) రాశికి సంబంధించిన నా పూర్తి జ్యోతిష్య ఫలితాలు మరియు కర్మ పాఠాలు చెప్పండి."
        LanguageCode.MR -> "$signName ($sanskrit) राशीसाठी माझे संपूर्ण भविष्य आणि कर्मिक धडे सांगा."
        LanguageCode.GU -> "$signName ($sanskrit) માટે મારું સંપૂર્ણ જ્યોતિષ ભવિષ્યફળ અને કર્મના પાઠ જણાવો."
        LanguageCode.KN -> "$signName ($sanskrit) ರಾಶಿಗೆ ನನ್ನ ಸಂಪೂರ್ಣ ಜ್ಯೋತಿಷ್ಯ ಫಲ ಮತ್ತು ಕರ್ಮ ಪಾಠಗಳನ್ನು ತಿಳಿಸಿ."
        LanguageCode.ML -> "$signName ($sanskrit) രാശിക്കുള്ള എന്റെ സമ്പൂർണ്ണ ജ്യോതിഷ ഫലങ്ങളും കർമ്മ പാഠങ്ങളും പറയൂ."
        LanguageCode.PA -> "$signName ($sanskrit) ਲਈ ਮੇਰਾ ਪੂਰਾ ਜੋਤਿਸ਼ ਭਵਿੱਖਫ਼ਲ ਅਤੇ ਕਰਮ ਸਬਕ ਦੱਸੋ।"
        LanguageCode.OR -> "$signName ($sanskrit) ପାଇଁ ମୋର ସମ୍ପୂର୍ଣ୍ଣ ଜ୍ୟୋତିଷ ଫଳାଫଳ ଓ କର୍ମ ପାଠ କୁହନ୍ତୁ।"
        LanguageCode.AS -> "$signName ($sanskrit) ৰ বাবে মোৰ সম্পূৰ্ণ জ্যোতিষ ফলাফল আৰু কৰ্মিক শিক্ষা জনাওক।"
        LanguageCode.UR -> "$signName ($sanskrit) کے لیے میری مکمل فلکیاتی پیش گوئی اور کرم کے اسباق بتائیں۔"
        LanguageCode.AR -> "أخبرني بالتوقعات الفلكية الكاملة والدروس الكرمية لبرج $signName ($sanskrit)."
    }

    fun mandalaPitchBadge(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "✦ DIVINE TIMING & KARMIC ROADMAPS"
        LanguageCode.HI -> "✦ दिव्य समय व कर्मिक मार्गदर्शिका"
        LanguageCode.HINGLISH -> "✦ DIVINE TIMING & KARMIC ROADMAPS"
        LanguageCode.BN -> "✦ দিব্য সময় ও কর্মিক পথনির্দেশ"
        LanguageCode.TA -> "✦ தெய்வீக காலமும் கர்ம வழிகாட்டியும்"
        LanguageCode.TE -> "✦ దివ్య సమయం & కర్మ మార్గదర్శి"
        LanguageCode.MR -> "✦ दिव्य काळ व कर्मिक दिशादर्शक"
        LanguageCode.GU -> "✦ દિવ્ય સમય અને કર્મિક માર્ગદર્શિકા"
        LanguageCode.KN -> "✦ ದಿವ್ಯ ಸಮಯ ಮತ್ತು ಕರ್ಮ ಮಾರ್ಗದರ್ಶಿ"
        LanguageCode.ML -> "✦ ദിവ്യ സമയവും കർമ്മ വഴികാട്ടിയും"
        LanguageCode.PA -> "✦ ਬ੍ਰਹਿਮੰਡੀ ਸਮਾਂ ਅਤੇ ਕਰਮ ਮਾਰਗਦਰਸ਼ਨ"
        LanguageCode.OR -> "✦ ଦିବ୍ୟ ସମୟ ଓ କର୍ମିକ ଦିଗଦର୍ଶନ"
        LanguageCode.AS -> "✦ দিব্য সময় আৰু কৰ্মিক পথনিৰ্দেশ"
        LanguageCode.UR -> "✦ مقدس اوقات اور کرم کا راستہ"
        LanguageCode.AR -> "✦ التوقيت الإلهي وخريطة المسار الروحي"
    }

    fun mandalaPitchTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "We Can Help Find Your Future With Authentic Vedic Astrology"
        LanguageCode.HI -> "प्रामाणिक वैदिक ज्योतिष से अपने भविष्य की स्पष्ट दिशा जानें"
        LanguageCode.HINGLISH -> "Authentic Vedic Astrology Se Apna Bhavishya Jaanein"
        LanguageCode.BN -> "প্রামাণিক বৈদিক জ্যোতিষের মাধ্যমে আপনার ভবিষ্যৎ জানুন"
        LanguageCode.TA -> "உண்மையான வேத ஜோதிடத்தால் உங்கள் எதிர்காலத்தைத் தெளிவாக அறியுங்கள்"
        LanguageCode.TE -> "ప్రామాణిక వేద జ్యోతిష్యంతో మీ భవిష్యత్తును స్పష్టంగా తెలుసుకోండి"
        LanguageCode.MR -> "अस्सल वैदिक ज्योतिषशास्त्राने तुमचे भविष्य जाणून घ्या"
        LanguageCode.GU -> "પ્રામાણિક વૈદિક જ્યોતિષ દ્વારા તમારું ભવિષ્ય જાણો"
        LanguageCode.KN -> "ನಿಖರ ವೈದಿಕ ಜ್ಯೋತಿಷ್ಯದೊಂದಿಗೆ ನಿಮ್ಮ ಭವಿಷ್ಯವನ್ನು ಅರಿಯಿರಿ"
        LanguageCode.ML -> "യഥാർത്ഥ വേദ ജ്യോതിഷത്തിലൂടെ നിങ്ങളുടെ ഭാവി അറിയൂ"
        LanguageCode.PA -> "ਅਸਲੀ ਵੈਦਿਕ ਜੋਤਿਸ਼ ਨਾਲ ਆਪਣਾ ਭਵਿੱਖ ਜਾਣੋ"
        LanguageCode.OR -> "ପ୍ରାଚୀନ ବୈଦିକ ଜ୍ୟୋତିଷ ମାଧ୍ୟମରେ ଆପଣଙ୍କ ଭବିଷ୍ୟତ ଜାଣନ୍ତୁ"
        LanguageCode.AS -> "প্ৰামাণিক বৈদিক জ্যোতিষৰ দ্বাৰা আপোনাৰ ভৱিষ্যত জানক"
        LanguageCode.UR -> "مستند ویدک علم نجوم کے ساتھ اپنے مستقبل کو روشن بنائیں"
        LanguageCode.AR -> "اكتشف مستقبلك بوضوح عبر التنجيم الفيدي الأصيل"
    }

    fun mandalaPitchDesc(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Our calculation engine cross-references real-time sidereal planetary degrees with classical Vedic Jyotish principles. Receive pinpoint timelines for career ascendance, marriage muhurats, and Shani Sade Sati remedies."
        LanguageCode.HI -> "हमारा गणना इंजन वास्तविक समय की सायन-निरयण ग्रह स्थितियों का शास्त्रीय वैदिक ज्योतिष सिद्धांतों से मिलान करता है। करियर उन्नति, विवाह मुहूर्त और शनि साढ़ेसाती के सटीक उपाय प्राप्त करें।"
        LanguageCode.HINGLISH -> "Hamara calculation engine real-time sidereal planetary degrees ko Vedic Jyotish se match karta hai. Career growth, shaadi muhurat aur Shani Sade Sati ke exact upay paayein."
        LanguageCode.BN -> "আমাদের গণনা ইঞ্জিন প্রকৃত গ্রহ অবস্থানকে প্রাচীন বৈদিক জ্যোতিষ সূত্রের সাথে মিলিয়ে দেখে। কর্মজীবনের উন্নতি, বিবাহ মুহূর্ত ও শনি সাড়েসাতির নির্ভুল প্রতিকার পান।"
        LanguageCode.TA -> "எமது கணிப்பு இயந்திரம் துல்லிய கிரக பாகைகளை பாரம்பரிய வேத ஜோதிட விதிகளுடன் ஒப்பிடுகிறது. தொழில் உயர்வு, திருமண முகூர்த்தம் மற்றும் சனி பரிகாரங்களைப் பெறுங்கள்."
        LanguageCode.TE -> "మా గణన వ్యవస్థ గ్రహ డిగ్రీలను శాస్త్రీయ వేద జ్యోతిష్య సూత్రాలతో సరిపోల్చుతుంది. కెరీర్ పురోగతి, వివాహ ముహూర్తాలు మరియు శని దోష పరిహారాలను పొందండి."
        LanguageCode.MR -> "आमचे गणितीय इंजिन अचूक ग्रह अंशांची शास्त्रीय वैदिक ज्योतिष नियमांशी जुळवणी करते. करिअर प्रगती, विवाह मुहूर्त आणि शनि साडेसातीचे अचूक उपाय मिळवा."
        LanguageCode.GU -> "અમારું ગણતરી એન્જિન ચોક્કસ ગ્રહ અંશોને શાસ્ત્રીય વૈદિક જ્યોતિષ સિદ્ધાંતો સાથે સરખાવે છે. કારકિર્દી પ્રગતિ, લગ્ન મુહૂર્ત અને શનિ સાડાસાતીના ઉપાયો મેળવો."
        LanguageCode.KN -> "ನಮ್ಮ ಗಣನಾ ಯಂತ್ರವು ನಿಖರ ಗ್ರಹಾಂಶಗಳನ್ನು ಶಾಸ್ತ್ರೀಯ ವೈದಿಕ ಜ್ಯೋತಿಷ್ಯದೊಂದಿಗೆ ತಾಳೆ ಮಾಡುತ್ತದೆ. ವೃತ್ತಿ ಪ್ರಗತಿ, ವಿವಾಹ ಮುಹೂರ್ತ ಮತ್ತು ಶನಿ ಪರಿಹಾರಗಳನ್ನು ಪಡೆಯಿರಿ."
        LanguageCode.ML -> "ഞങ്ങളുടെ ഗണന സംവിധാനം കൃത്യമായ ഗ്രഹസ്ഥാനങ്ങളെ ക്ലാസിക്കൽ വേദ ജ്യോതിഷ തത്വങ്ങളുമായി ഒത്തുനോക്കുന്നു. തൊഴിൽ, വിവാഹ മുഹൂർത്തം, ശനി പരിഹാരങ്ങൾ എന്നിവ നേടൂ."
        LanguageCode.PA -> "ਸਾਡਾ ਗਣਨਾ ਇੰਜਣ ਸਹੀ ਗ੍ਰਹਿ ਡਿਗਰੀਆਂ ਨੂੰ ਵੈਦਿਕ ਜੋਤਿਸ਼ ਸਿਧਾਂਤਾਂ ਨਾਲ ਮਿਲਾਉਂਦਾ ਹੈ। ਕਰੀਅਰ ਦੀ ਤਰੱਕੀ, ਵਿਆਹ ਦੇ ਮੁਹੂਰਤ ਅਤੇ ਸ਼ਨੀ ਸਾੜ੍ਹਸਤੀ ਦੇ ਸਹੀ ਉਪਾਅ ਪਾਓ।"
        LanguageCode.OR -> "ଆମର ଗଣନା ଇଞ୍ଜିନ୍ ସଠିକ୍ ଗ୍ରହ ଡିଗ୍ରୀକୁ ବୈଦିକ ଜ୍ୟୋତିଷ ସୂତ୍ର ସହ ମିଳାଏ। କ୍ୟାରିଅର ଉନ୍ନତି, ବିବାହ ମୁହୂର୍ତ୍ତ ଏବଂ ଶନି ସାଢ଼େସାତୀ ପ୍ରତିକାର ପାଆନ୍ତୁ।"
        LanguageCode.AS -> "আমাৰ গণনা ইঞ্জিনে প্ৰকৃত গ্ৰহ অৱস্থানক বৈদিক জ্যোতিষ নীতিৰ সৈতে মিলাই লয়। কেৰিয়াৰ উন্নতি, বিবাহ মুহূৰ্ত আৰু শনি সাৰেসাতীৰ সঠিক প্ৰতিকাৰ লাভ কৰক।"
        LanguageCode.UR -> "ہمارا حسابی نظام حقیقی سیاروں کے درجات کو کلاسیکی ویدک اصولوں سے ملا کر کیریئر، شادی کے مبارک اوقات اور شنی ساڑھ ستی کی تدابیر فراہم کرتا ہے۔"
        LanguageCode.AR -> "يطابق محرك الحسابات الفلكية مواقع الكواكب الدقيقة مع أصول التنجيم الفيدي الكلاسيكي لتحديد أوقات التقدم المهني والزواج ومعالجة التحديات."
    }

    fun learnMore(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Learn More"
        LanguageCode.HI -> "और जानें"
        LanguageCode.HINGLISH -> "Aur Jaanein"
        LanguageCode.BN -> "আরও জানুন"
        LanguageCode.TA -> "மேலும் அறிய"
        LanguageCode.TE -> "మరింత తెలుసుకోండి"
        LanguageCode.MR -> "अधिक जाणून घ्या"
        LanguageCode.GU -> "વધુ જાણો"
        LanguageCode.KN -> "ಇನ್ನಷ್ಟು ತಿಳಿಯಿರಿ"
        LanguageCode.ML -> "കൂടുതൽ അറിയുക"
        LanguageCode.PA -> "ਹੋਰ ਜਾਣੋ"
        LanguageCode.OR -> "ଅଧିକ ଜାଣନ୍ତୁ"
        LanguageCode.AS -> "অধিক জানক"
        LanguageCode.UR -> "مزید جانیں"
        LanguageCode.AR -> "اعرف المزيد"
    }

    fun badgeToolsCount(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "33+ Tools"
        else -> "${LocaleUtils.formatInt(34, lang)} ${AppI18n.t(lang, "nav.tools")}"
    }

    fun badgeReportsCount(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "10 Dossiers"
        else -> "${LocaleUtils.formatInt(10, lang)} ${AppI18n.t(lang, "nav.reports")}"
    }

    fun periodLabel(periodEn: String, lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> periodEn
        else -> when (periodEn.lowercase()) {
            "morning" -> AppI18n.t(lang, "greeting.morning")
            "afternoon" -> AppI18n.t(lang, "greeting.afternoon")
            "evening" -> AppI18n.t(lang, "greeting.evening")
            else -> AppI18n.t(lang, "greeting.night")
        }
    }

    fun footerIosSoon(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "iPhone app coming soon"
        LanguageCode.HI -> "iPhone ऐप शीघ्र आ रहा है"
        LanguageCode.HINGLISH -> "iPhone app jaldi aa raha hai"
        LanguageCode.BN -> "iPhone অ্যাপ শীঘ্রই আসছে"
        LanguageCode.TA -> "iPhone செயலி விரைவில் வருகிறது"
        LanguageCode.TE -> "iPhone యాప్ త్వరలో వస్తోంది"
        LanguageCode.MR -> "iPhone ॲप लवकरच येत आहे"
        LanguageCode.GU -> "iPhone એપ ટૂંક સમયમાં આવી રહી છે"
        LanguageCode.KN -> "iPhone ಆ್ಯಪ್ ಶೀಘ್ರದಲ್ಲೇ ಬರಲಿದೆ"
        LanguageCode.ML -> "iPhone ആപ്പ് ഉടൻ വരുന്നു"
        LanguageCode.PA -> "iPhone ਐਪ ਜਲਦੀ ਆ ਰਿਹਾ ਹੈ"
        LanguageCode.OR -> "iPhone ଆପ୍ ଶୀଘ୍ର ଆସୁଛି"
        LanguageCode.AS -> "iPhone এপ শীঘ্ৰেই আহি আছে"
        LanguageCode.UR -> "آئی فون ایپ جلد آ رہی ہے"
        LanguageCode.AR -> "تطبيق آيفون قريباً"
    }

    fun footerSslBadge(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Secure 256-Bit SSL"
        LanguageCode.HI -> "256-बिट SSL सुरक्षित"
        LanguageCode.HINGLISH -> "Secure 256-Bit SSL"
        LanguageCode.BN -> "সুরক্ষিত ২৫৬-বিট SSL"
        LanguageCode.TA -> "பாதுகாப்பான 256-பிட் SSL"
        LanguageCode.TE -> "సురక్షిత 256-బిట్ SSL"
        LanguageCode.MR -> "सुरक्षित २५६-बिट SSL"
        LanguageCode.GU -> "સુરક્ષિત ૨૫૬-બિટ SSL"
        LanguageCode.KN -> "ಸುರಕ್ಷಿತ 256-ಬಿಟ್ SSL"
        LanguageCode.ML -> "സുരക്ഷിതമായ 256-ബിറ്റ് SSL"
        LanguageCode.PA -> "ਸੁਰੱਖਿਅਤ 256-ਬਿੱਟ SSL"
        LanguageCode.OR -> "ସୁରକ୍ଷିତ ୨୫୬-ବିଟ୍ SSL"
        LanguageCode.AS -> "সুৰক্ষিত ২৫৬-বিট SSL"
        LanguageCode.UR -> "محفوظ 256 بٹ SSL"
        LanguageCode.AR -> "اتصال آمن 256-Bit SSL"
    }

    fun supportCategoryLabel(canonical: String, lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> canonical
        LanguageCode.HI -> when (canonical) {
            "General Enquiries" -> "सामान्य पूछताछ"
            "Technical Support" -> "तकनीकी सहायता"
            "Subscription & Billing" -> "सदस्यता व बिलिंग"
            else -> "गोपनीयता व डेटा अनुरोध"
        }
        LanguageCode.HINGLISH -> when (canonical) {
            "General Enquiries" -> "General Enquiries"
            "Technical Support" -> "Tech Support"
            "Subscription & Billing" -> "Subscription & Billing"
            else -> "Privacy & Data"
        }
        LanguageCode.BN -> when (canonical) {
            "General Enquiries" -> "সাধারণ জিজ্ঞাসা"
            "Technical Support" -> "প্রযুক্তিগত সহায়তা"
            "Subscription & Billing" -> "সাবস্ক্রিপশন ও বিলিং"
            else -> "গোপনীয়তা ও ডেটা অনুরোধ"
        }
        LanguageCode.TA -> when (canonical) {
            "General Enquiries" -> "பொது விசாரணைகள்"
            "Technical Support" -> "தொழில்நுட்ப உதவி"
            "Subscription & Billing" -> "சந்தா & கட்டணம்"
            else -> "தனியுரிமை & தரவு"
        }
        LanguageCode.TE -> when (canonical) {
            "General Enquiries" -> "సాధారణ విచారణలు"
            "Technical Support" -> "సాంకేతిక సహాయం"
            "Subscription & Billing" -> "సభ్యత్వం & బిల్లింగ్"
            else -> "గోప్యత & డేటా అభ్యర్థనలు"
        }
        LanguageCode.MR -> when (canonical) {
            "General Enquiries" -> "सामान्य चौकशी"
            "Technical Support" -> "तांत्रिक सहाय्य"
            "Subscription & Billing" -> "सदस्यत्व व बिलिंग"
            else -> "गोपनीयता व डेटा विनंती"
        }
        LanguageCode.GU -> when (canonical) {
            "General Enquiries" -> "સામાન્ય પૂછપરછ"
            "Technical Support" -> "ટેકનિકલ સપોર્ટ"
            "Subscription & Billing" -> "સબ્સ્ક્રિપ્શન અને બિલિંગ"
            else -> "ગોપનીયતા અને ડેટા વિનંતી"
        }
        LanguageCode.KN -> when (canonical) {
            "General Enquiries" -> "ಸಾಮಾನ್ಯ ವಿಚಾರಣೆ"
            "Technical Support" -> "ತಾಂತ್ರಿಕ ಬೆಂಬಲ"
            "Subscription & Billing" -> "ಚಂದಾದಾರಿಕೆ ಮತ್ತು ಬಿಲ್ಲಿಂಗ್"
            else -> "ಗೌಪ್ಯತೆ ಮತ್ತು ಡೇಟಾ ವಿನಂತಿ"
        }
        LanguageCode.ML -> when (canonical) {
            "General Enquiries" -> "പൊതുവായ അന്വേഷണങ്ങൾ"
            "Technical Support" -> "സാങ്കേതിക സഹായം"
            "Subscription & Billing" -> "സബ്സ്ക്രിപ്ഷനും ബില്ലിംഗും"
            else -> "സ്വകാര്യതയും ഡാറ്റയും"
        }
        LanguageCode.PA -> when (canonical) {
            "General Enquiries" -> "ਆਮ ਪੁੱਛਗਿੱਛ"
            "Technical Support" -> "ਤਕਨੀਕੀ ਸਹਾਇਤਾ"
            "Subscription & Billing" -> "ਸਬਸਕ੍ਰਿਪਸ਼ਨ ਅਤੇ ਬਿਲਿੰਗ"
            else -> "ਗੋਪਨੀਯਤਾ ਅਤੇ ਡੇਟਾ ਬੇਨਤੀ"
        }
        LanguageCode.OR -> when (canonical) {
            "General Enquiries" -> "ସାଧାରଣ ପଚରାଉଚରା"
            "Technical Support" -> "ବୈଷୟିକ ସହାୟତା"
            "Subscription & Billing" -> "ସଦସ୍ୟତା ଓ ବିଲିଂ"
            else -> "ଗୋପନୀୟତା ଓ ତଥ୍ୟ ଅନୁରୋଧ"
        }
        LanguageCode.AS -> when (canonical) {
            "General Enquiries" -> "সাধাৰণ অনুসন্ধান"
            "Technical Support" -> "কাৰিকৰী সহায়"
            "Subscription & Billing" -> "চাবস্ক্ৰিপচন আৰু বিলিং"
            else -> "গোপনীয়তা আৰু তথ্য অনুৰোধ"
        }
        LanguageCode.UR -> when (canonical) {
            "General Enquiries" -> "عام سوالات"
            "Technical Support" -> "تکنیکی معاونت"
            "Subscription & Billing" -> "سبسکرپشن اور بلنگ"
            else -> "پرائیویسی اور ڈیٹا درخواستیں"
        }
        LanguageCode.AR -> when (canonical) {
            "General Enquiries" -> "استفسارات عامة"
            "Technical Support" -> "الدعم الفني"
            "Subscription & Billing" -> "الاشتراك والفوترة"
            else -> "طلبات الخصوصية والبيانات"
        }
    }

    fun deleteMyDataLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Delete My Data"
        else -> AppI18n.t(lang, "profile.delete_account")
    }

    fun exportMyDataLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Export Data Archive"
        LanguageCode.HI -> "डेटा संग्रह निर्यात करें"
        LanguageCode.HINGLISH -> "Data Archive Export Karein"
        LanguageCode.BN -> "ডেটা আর্কাইভ এক্সপোর্ট করুন"
        LanguageCode.TA -> "தரவு காப்பகத்தை ஏற்றுமதி செய்"
        LanguageCode.TE -> "డేటా ఆర్కైవ్ ఎగుమతి చేయండి"
        LanguageCode.MR -> "डेटा संग्रह निर्यात करा"
        LanguageCode.GU -> "ડેટા આર્કાઇવ નિકાસ કરો"
        LanguageCode.KN -> "ಡೇಟಾ ಆರ್ಕೈವ್ ರಫ್ತು ಮಾಡಿ"
        LanguageCode.ML -> "ഡാറ്റ ആർക്കൈവ് എക്സ്പോർട്ട് ചെയ്യുക"
        LanguageCode.PA -> "ਡੇਟਾ ਆਰਕਾਈਵ ਨਿਰਯਾਤ ਕਰੋ"
        LanguageCode.OR -> "ଡାଟା ଆର୍କାଇଭ୍ ଏକ୍ସପୋର୍ଟ୍ କରନ୍ତୁ"
        LanguageCode.AS -> "তথ্য আৰ্কাইভ ৰপ্তানি কৰক"
        LanguageCode.UR -> "ڈیٹا محفوظات برآمد کریں"
        LanguageCode.AR -> "تصدير أرشيف البيانات"
    }

    fun subjectLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Subject"
        LanguageCode.HI -> "विषय"
        LanguageCode.HINGLISH -> "Subject (Vishay)"
        LanguageCode.BN -> "বিষয়"
        LanguageCode.TA -> "பொருள்"
        LanguageCode.TE -> "విషయం"
        LanguageCode.MR -> "विषय"
        LanguageCode.GU -> "વિષય"
        LanguageCode.KN -> "ವಿಷಯ"
        LanguageCode.ML -> "വിഷയം"
        LanguageCode.PA -> "ਵਿਸ਼ਾ"
        LanguageCode.OR -> "ବିଷୟ"
        LanguageCode.AS -> "বিষয়"
        LanguageCode.UR -> "موضوع"
        LanguageCode.AR -> "الموضوع"
    }

    fun messageHintLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "How can we assist you? (min 10 chars)"
        LanguageCode.HI -> "हम आपकी किस प्रकार सहायता कर सकते हैं? (न्यूनतम १० अक्षर)"
        LanguageCode.HINGLISH -> "Hum aapki kaise madad kar sakte hain? (min 10 chars)"
        LanguageCode.BN -> "আমরা আপনাকে কীভাবে সাহায্য করতে পারি? (কমপক্ষে ১০ অক্ষর)"
        LanguageCode.TA -> "நாங்கள் உங்களுக்கு எவ்வாறு உதவ முடியும்? (குறைந்தது 10 எழுத்துகள்)"
        LanguageCode.TE -> "మేము మీకు ఎలా సహాయపడగలము? (కనీసం 10 అక్షరాలు)"
        LanguageCode.MR -> "आम्ही तुम्हाला कशी मदत करू शकतो? (किमान १० अक्षरे)"
        LanguageCode.GU -> "અમે તમને કેવી રીતે મદદ કરી શકીએ? (ઓછામાં ઓછા ૧૦ અક્ષરો)"
        LanguageCode.KN -> "ನಾವು ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಬಹುದು? (ಕನಿಷ್ಠ 10 ಅಕ್ಷರಗಳು)"
        LanguageCode.ML -> "ഞങ്ങൾക്ക് നിങ്ങളെ എങ്ങനെ സഹായിക്കാനാകും? (കുറഞ്ഞത് 10 അക്ഷരങ്ങൾ)"
        LanguageCode.PA -> "ਅਸੀਂ ਤੁਹਾਡੀ ਕਿਵੇਂ ਮਦਦ ਕਰ ਸਕਦੇ ਹਾਂ? (ਘੱਟੋ-ਘੱਟ 10 ਅੱਖਰ)"
        LanguageCode.OR -> "ଆମେ ଆପଣଙ୍କୁ କିପରି ସାହାଯ୍ୟ କରିପାରିବୁ? (ସର୍ବନିମ୍ନ ୧୦ ଅକ୍ଷର)"
        LanguageCode.AS -> "আমি আপোনাক কেনেকৈ সহায় কৰিব পাৰোঁ? (নূন্যতম ১০টা আখৰ)"
        LanguageCode.UR -> "ہم آپ کی کیا مدد کر سکتے ہیں؟ (کم از کم 10 حروف)"
        LanguageCode.AR -> "كيف يمكننا مساعدتك؟ (10 أحرف على الأقل)"
    }

    fun sendToSupportBtn(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Send Message to Support"
        LanguageCode.HI -> "सहायता टीम को संदेश भेजें"
        LanguageCode.HINGLISH -> "Support Ko Message Bhejein"
        LanguageCode.BN -> "সাপোর্টে বার্তা পাঠান"
        LanguageCode.TA -> "ஆதரவு குழுவிற்கு செய்தி அனுப்பு"
        LanguageCode.TE -> "సపోర్ట్‌కు సందేశం పంపండి"
        LanguageCode.MR -> "सपोर्ट टीमला संदेश पाठवा"
        LanguageCode.GU -> "સપોર્ટને સંદેશ મોકલો"
        LanguageCode.KN -> "ಬೆಂಬಲ ತಂಡಕ್ಕೆ ಸಂದೇಶ ಕಳುಹಿಸಿ"
        LanguageCode.ML -> "സപ്പോർട്ടിലേക്ക് സന്ദേശം അയയ്ക്കുക"
        LanguageCode.PA -> "ਸਹਾਇਤਾ ਟੀਮ ਨੂੰ ਸੁਨੇਹਾ ਭੇਜੋ"
        LanguageCode.OR -> "ସପୋର୍ଟକୁ ବାର୍ତ୍ତା ପଠାନ୍ତୁ"
        LanguageCode.AS -> "চাপৰ্টলৈ বাৰ্তা পঠিয়াওক"
        LanguageCode.UR -> "سپورٹ کو پیغام بھیجیں"
        LanguageCode.AR -> "إرسال رسالة إلى الدعم"
    }

    fun submitPrivacyBtn(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Submit Privacy Request"
        LanguageCode.HI -> "गोपनीयता अनुरोध भेजें"
        LanguageCode.HINGLISH -> "Privacy Request Submit Karein"
        LanguageCode.BN -> "গোপনীয়তা অনুরোধ জমা দিন"
        LanguageCode.TA -> "தனியுரிமை கோரிக்கையை சமர்ப்பி"
        LanguageCode.TE -> "గోప్యత అభ్యర్థనను సమర్పించండి"
        LanguageCode.MR -> "गोपनीयता विनंती सबमिट करा"
        LanguageCode.GU -> "ગોપનીયતા વિનંતી સબમિટ કરો"
        LanguageCode.KN -> "ಗೌಪ್ಯತೆ ವಿನಂತಿ ಸಲ್ಲಿಸಿ"
        LanguageCode.ML -> "സ്വകാര്യതാ അഭ്യർത്ഥന സമർപ്പിക്കുക"
        LanguageCode.PA -> "ਗੋਪਨੀਯਤਾ ਬੇਨਤੀ ਦਰਜ ਕਰੋ"
        LanguageCode.OR -> "ଗୋପନୀୟତା ଅନୁରୋଧ ଦାଖଲ କରନ୍ତୁ"
        LanguageCode.AS -> "গোপনীয়তা অনুৰোধ দাখিল কৰক"
        LanguageCode.UR -> "پرائیویسی کی درخواست جمع کریں"
        LanguageCode.AR -> "إرسال طلب الخصوصية"
    }
}
