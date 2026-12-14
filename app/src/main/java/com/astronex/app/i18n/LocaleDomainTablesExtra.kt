package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * Additional 15-language domain lookup tables for the 27 Nitya Yogas and 12 Bhava House Themes.
 */
internal object LocaleDomainTablesExtra {

    val nityaYogas: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Vishkumbha" to "विष्कुम्भ", "Priti" to "प्रीति", "Ayushman" to "आयुष्मान", "Saubhagya" to "सौभाग्य",
            "Shobhana" to "शोभन", "Atiganda" to "अतिगण्ड", "Sukarma" to "सुकर्मा", "Dhriti" to "धृति",
            "Shula" to "शूल", "Ganda" to "गण्ड", "Vriddhi" to "वृद्धि", "Dhruva" to "ध्रुव",
            "Vyaghata" to "व्याघात", "Harshana" to "हर्षण", "Vajra" to "वज्र", "Siddhi" to "सिद्धि",
            "Vyatipata" to "व्यतीपात", "Variyan" to "वरीयान", "Parigha" to "परिघ", "Shiva" to "शिव",
            "Siddha" to "सिद्ध", "Sadhya" to "साध्य", "Shubha" to "शुभ", "Shukla" to "शुक्ल",
            "Brahma" to "ब्रह्म", "Indra" to "इन्द्र", "Vaidhriti" to "वैधृति"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Vishkumbha" to "Vishkumbha", "Priti" to "Priti", "Ayushman" to "Ayushman", "Saubhagya" to "Saubhagya",
            "Shobhana" to "Shobhana", "Atiganda" to "Atiganda", "Sukarma" to "Sukarma", "Dhriti" to "Dhriti",
            "Shula" to "Shula", "Ganda" to "Ganda", "Vriddhi" to "Vriddhi", "Dhruva" to "Dhruva",
            "Vyaghata" to "Vyaghata", "Harshana" to "Harshana", "Vajra" to "Vajra", "Siddhi" to "Siddhi",
            "Vyatipata" to "Vyatipata", "Variyan" to "Variyan", "Parigha" to "Parigha", "Shiva" to "Shiva",
            "Siddha" to "Siddha", "Sadhya" to "Sadhya", "Shubha" to "Shubha", "Shukla" to "Shukla",
            "Brahma" to "Brahma", "Indra" to "Indra", "Vaidhriti" to "Vaidhriti"
        ),
        LanguageCode.BN to mapOf(
            "Vishkumbha" to "বিষ্কুম্ভ", "Priti" to "প্রীতি", "Ayushman" to "আয়ুষ্মান", "Saubhagya" to "সৌভাগ্য",
            "Shobhana" to "শোভন", "Atiganda" to "অতিগণ্ড", "Sukarma" to "সুকর্মা", "Dhriti" to "ধৃতি",
            "Shula" to "শূল", "Ganda" to "গণ্ড", "Vriddhi" to "বৃদ্ধি", "Dhruva" to "ধ্রুব",
            "Vyaghata" to "ব্যাঘাত", "Harshana" to "হর্ষণ", "Vajra" to "বজ্র", "Siddhi" to "সিদ্ধি",
            "Vyatipata" to "ব্যতীপাত", "Variyan" to "বরীয়ান", "Parigha" to "পরিঘ", "Shiva" to "শিব",
            "Siddha" to "সিদ্ধ", "Sadhya" to "সাধ্য", "Shubha" to "শুভ", "Shukla" to "শুক্ল",
            "Brahma" to "ব্রহ্ম", "Indra" to "ইন্দ্র", "Vaidhriti" to "বৈধৃতি"
        ),
        LanguageCode.TA to mapOf(
            "Vishkumbha" to "விஷ்கம்பம்", "Priti" to "பிரீதி", "Ayushman" to "ஆயுஷ்மான்", "Saubhagya" to "சௌபாக்கியம்",
            "Shobhana" to "சோபனம்", "Atiganda" to "அதிகண்டம்", "Sukarma" to "சுகர்மா", "Dhriti" to "திருதி",
            "Shula" to "சூலம்", "Ganda" to "கண்டம்", "Vriddhi" to "விருத்தி", "Dhruva" to "துருவம்",
            "Vyaghata" to "வியாகாதம்", "Harshana" to "ஹர்ஷணம்", "Vajra" to "வஜ்ரம்", "Siddhi" to "சித்தி",
            "Vyatipata" to "வியதீபாதம்", "Variyan" to "வரியான்", "Parigha" to "பரிகம்", "Shiva" to "சிவம்",
            "Siddha" to "சித்தம்", "Sadhya" to "சாத்தியம்", "Shubha" to "சுபம்", "Shukla" to "சுக்லம்",
            "Brahma" to "பிரம்மம்", "Indra" to "இந்திரம்", "Vaidhriti" to "வைதிருதி"
        ),
        LanguageCode.TE to mapOf(
            "Vishkumbha" to "విష్కంభ", "Priti" to "ప్రీతి", "Ayushman" to "ఆయుష్మాన్", "Saubhagya" to "సౌభాగ్య",
            "Shobhana" to "శోభన", "Atiganda" to "అతిగండ", "Sukarma" to "సుకర్మ", "Dhriti" to "ధృతి",
            "Shula" to "శూల", "Ganda" to "గండ", "Vriddhi" to "వృద్ధి", "Dhruva" to "ధ్రువ",
            "Vyaghata" to "వ్యాఘాత", "Harshana" to "హర్షణ", "Vajra" to "వజ్ర", "Siddhi" to "సిద్ధి",
            "Vyatipata" to "వ్యతీపాత", "Variyan" to "వరీయాన్", "Parigha" to "పరిఘ", "Shiva" to "శివ",
            "Siddha" to "సిద్ధ", "Sadhya" to "సాధ్య", "Shubha" to "శుభ", "Shukla" to "శుక్ల",
            "Brahma" to "బ్రహ్మ", "Indra" to "ఇంద్ర", "Vaidhriti" to "వైధృతి"
        ),
        LanguageCode.MR to mapOf(
            "Vishkumbha" to "विष्कुंभ", "Priti" to "प्रीति", "Ayushman" to "आयुष्मान", "Saubhagya" to "सौभाग्य",
            "Shobhana" to "शोभन", "Atiganda" to "अतिगंड", "Sukarma" to "सुकर्मा", "Dhriti" to "धृती",
            "Shula" to "शूल", "Ganda" to "गंड", "Vriddhi" to "वृद्धी", "Dhruva" to "ध्रुव",
            "Vyaghata" to "व्याघात", "Harshana" to "हर्षण", "Vajra" to "वज्र", "Siddhi" to "सिद्धी",
            "Vyatipata" to "व्यतीपात", "Variyan" to "वरीयान", "Parigha" to "परिघ", "Shiva" to "शिव",
            "Siddha" to "सिद्ध", "Sadhya" to "साध्य", "Shubha" to "शुभ", "Shukla" to "शुक्ल",
            "Brahma" to "ब्रह्म", "Indra" to "इंद्र", "Vaidhriti" to "वैधृती"
        ),
        LanguageCode.GU to mapOf(
            "Vishkumbha" to "વિષ્કુંભ", "Priti" to "પ્રીતિ", "Ayushman" to "આયુષ્માન", "Saubhagya" to "સૌભાગ્ય",
            "Shobhana" to "શોભન", "Atiganda" to "અતિગંડ", "Sukarma" to "સુકર્મા", "Dhriti" to "ધૃતિ",
            "Shula" to "શૂલ", "Ganda" to "ગંડ", "Vriddhi" to "વૃદ્ધિ", "Dhruva" to "ધ્રુવ",
            "Vyaghata" to "વ્યાઘાત", "Harshana" to "હર્ષણ", "Vajra" to "વજ્ર", "Siddhi" to "સિદ્ધિ",
            "Vyatipata" to "વ્યતીપાત", "Variyan" to "વરીયાન", "Parigha" to "પરિઘ", "Shiva" to "શિવ",
            "Siddha" to "સિદ્ધ", "Sadhya" to "સાધ્ય", "Shubha" to "શુભ", "Shukla" to "શુક્લ",
            "Brahma" to "બ્રહ્મ", "Indra" to "ઇન્દ્ર", "Vaidhriti" to "વૈધૃતિ"
        ),
        LanguageCode.KN to mapOf(
            "Vishkumbha" to "ವಿಷ್ಕಂಭ", "Priti" to "ಪ್ರೀತಿ", "Ayushman" to "ಆಯುಷ್ಮಾನ್", "Saubhagya" to "ಸೌಭಾಗ್ಯ",
            "Shobhana" to "ಶೋಭನ", "Atiganda" to "ಅತಿಗಂಡ", "Sukarma" to "ಸುಕರ್ಮ", "Dhriti" to "ಧೃತಿ",
            "Shula" to "ಶೂಲ", "Ganda" to "ಗಂಡ", "Vriddhi" to "ವೃದ್ಧಿ", "Dhruva" to "ಧ್ರುವ",
            "Vyaghata" to "ವ್ಯಾಘಾತ", "Harshana" to "ಹರ್ಷಣ", "Vajra" to "ವಜ್ರ", "Siddhi" to "ಸಿದ್ಧಿ",
            "Vyatipata" to "ವ್ಯತೀಪಾತ", "Variyan" to "ವರೀಯಾನ್", "Parigha" to "ಪರಿಘ", "Shiva" to "ಶಿವ",
            "Siddha" to "ಸಿದ್ಧ", "Sadhya" to "ಸಾಧ್ಯ", "Shubha" to "ಶುಭ", "Shukla" to "ಶುಕ್ಲ",
            "Brahma" to "ಬ್ರಹ್ಮ", "Indra" to "ಇಂದ್ರ", "Vaidhriti" to "ವೈಧೃತಿ"
        ),
        LanguageCode.ML to mapOf(
            "Vishkumbha" to "വിഷ്കംഭം", "Priti" to "പ്രീതി", "Ayushman" to "ആയുഷ്മാൻ", "Saubhagya" to "സൗഭാഗ്യം",
            "Shobhana" to "ശോഭനം", "Atiganda" to "അതിഗണ്ഡം", "Sukarma" to "സുകർമ്മം", "Dhriti" to "ധൃതി",
            "Shula" to "ശൂലം", "Ganda" to "ഗണ്ഡം", "Vriddhi" to "വൃദ്ധി", "Dhruva" to "ധ്രുവം",
            "Vyaghata" to "വ്യാഘാതം", "Harshana" to "ഹർഷണം", "Vajra" to "വജ്രം", "Siddhi" to "സിദ്ധി",
            "Vyatipata" to "വ്യതീപാതം", "Variyan" to "വരീയൻ", "Parigha" to "പരിഘം", "Shiva" to "ശിവം",
            "Siddha" to "സിദ്ധം", "Sadhya" to "സാധ്യം", "Shubha" to "ശുഭം", "Shukla" to "ശുക്ലം",
            "Brahma" to "ബ്രഹ്മം", "Indra" to "ഇന്ദ്രം", "Vaidhriti" to "വൈധൃതി"
        ),
        LanguageCode.PA to mapOf(
            "Vishkumbha" to "ਵਿਸ਼ਕੁੰਭ", "Priti" to "ਪ੍ਰੀਤੀ", "Ayushman" to "ਆਯੁਸ਼ਮਾਨ", "Saubhagya" to "ਸੌਭਾਗਯ",
            "Shobhana" to "ਸ਼ੋਭਨ", "Atiganda" to "ਅਤਿਗੰਡ", "Sukarma" to "ਸੁਕਰਮ", "Dhriti" to "ਧ੍ਰਿਤੀ",
            "Shula" to "ਸ਼ੂਲ", "Ganda" to "ਗੰਡ", "Vriddhi" to "ਵ੍ਰਿਧੀ", "Dhruva" to "ਧ੍ਰੁਵ",
            "Vyaghata" to "ਵਿਆਘਾਤ", "Harshana" to "ਹਰਸ਼ਣ", "Vajra" to "ਵਜਰ", "Siddhi" to "ਸਿੱਧੀ",
            "Vyatipata" to "ਵਿਅਤੀਪਾਤ", "Variyan" to "ਵਰੀਯਾਨ", "Parigha" to "ਪਰਿਘ", "Shiva" to "ਸ਼ਿਵ",
            "Siddha" to "ਸਿੱਧ", "Sadhya" to "ਸਾਧਯ", "Shubha" to "ਸ਼ੁਭ", "Shukla" to "ਸ਼ੁਕਲ",
            "Brahma" to "ਬ੍ਰਹਮ", "Indra" to "ਇੰਦਰ", "Vaidhriti" to "ਵੈਧ੍ਰਿਤੀ"
        ),
        LanguageCode.OR to mapOf(
            "Vishkumbha" to "ବିଷ୍କୁମ୍ଭ", "Priti" to "ପ୍ରୀତି", "Ayushman" to "ଆୟୁଷ୍ମାନ", "Saubhagya" to "ସୌଭାଗ୍ୟ",
            "Shobhana" to "ଶୋଭନ", "Atiganda" to "ଅତିଗଣ୍ଡ", "Sukarma" to "ସୁକର୍ମା", "Dhriti" to "ଧୃତି",
            "Shula" to "ଶୂଳ", "Ganda" to "ଗଣ୍ଡ", "Vriddhi" to "ବୃଦ୍ଧି", "Dhruva" to "ଧ୍ରୁବ",
            "Vyaghata" to "ବ୍ୟାଘାତ", "Harshana" to "ହର୍ଷଣ", "Vajra" to "ବଜ୍ର", "Siddhi" to "ସିଦ୍ଧି",
            "Vyatipata" to "ବ୍ୟତୀପାତ", "Variyan" to "ବରୀୟାନ", "Parigha" to "ପରିଘ", "Shiva" to "ଶିବ",
            "Siddha" to "ସିଦ୍ଧ", "Sadhya" to "ସାଧ୍ୟ", "Shubha" to "ଶୁଭ", "Shukla" to "ଶୁକ୍ଳ",
            "Brahma" to "ବ୍ରହ୍ମ", "Indra" to "ଇନ୍ଦ୍ର", "Vaidhriti" to "ବୈଧୃତି"
        ),
        LanguageCode.AS to mapOf(
            "Vishkumbha" to "বিষ্কুম্ভ", "Priti" to "প্ৰীতি", "Ayushman" to "আয়ুষ্মান", "Saubhagya" to "সৌভাগ্য",
            "Shobhana" to "শোভন", "Atiganda" to "অতিগণ্ড", "Sukarma" to "সুকৰ্মা", "Dhriti" to "ধৃতি",
            "Shula" to "শূল", "Ganda" to "গণ্ড", "Vriddhi" to "বৃদ্ধি", "Dhruva" to "ধ্ৰুৱ",
            "Vyaghata" to "ব্যাঘাত", "Harshana" to "হৰ্ষণ", "Vajra" to "বজ্ৰ", "Siddhi" to "সিদ্ধি",
            "Vyatipata" to "ব্যতীপাত", "Variyan" to "বৰীয়ান", "Parigha" to "পৰিঘ", "Shiva" to "শিৱ",
            "Siddha" to "সিদ্ধ", "Sadhya" to "সাধ্য", "Shubha" to "শুভ", "Shukla" to "শুক্ল",
            "Brahma" to "ব্ৰহ্ম", "Indra" to "ইন্দ্ৰ", "Vaidhriti" to "বৈধৃতি"
        ),
        LanguageCode.UR to mapOf(
            "Vishkumbha" to "وشکمبھ", "Priti" to "پریتی", "Ayushman" to "آیوشمان", "Saubhagya" to "سوبھاگیہ",
            "Shobhana" to "شوبھن", "Atiganda" to "اتی گنڈ", "Sukarma" to "سکرما", "Dhriti" to "دھرتی",
            "Shula" to "شول", "Ganda" to "گنڈ", "Vriddhi" to "وردھی", "Dhruva" to "دھرو",
            "Vyaghata" to "ویاگھات", "Harshana" to "ہرشن", "Vajra" to "وجر", "Siddhi" to "سدھی",
            "Vyatipata" to "ویتپات", "Variyan" to "وریان", "Parigha" to "پریگھ", "Shiva" to "شو",
            "Siddha" to "سدھ", "Sadhya" to "سادھیہ", "Shubha" to "شبھ", "Shukla" to "شکل",
            "Brahma" to "برہم", "Indra" to "اندر", "Vaidhriti" to "ویدھرتی"
        ),
        LanguageCode.AR to mapOf(
            "Vishkumbha" to "فيشكومبها", "Priti" to "بريتي", "Ayushman" to "أيوشمان", "Saubhagya" to "ساوبهاغيا",
            "Shobhana" to "شوبهانا", "Atiganda" to "أتيغاندا", "Sukarma" to "سوكارما", "Dhriti" to "دهريتي",
            "Shula" to "شولا", "Ganda" to "غاندا", "Vriddhi" to "فريدهي", "Dhruva" to "دهروفا",
            "Vyaghata" to "فياغاتا", "Harshana" to "هارشانا", "Vajra" to "فاجرا", "Siddhi" to "سيدهي",
            "Vyatipata" to "فياتيباتا", "Variyan" to "فاريان", "Parigha" to "باريغا", "Shiva" to "شيفا",
            "Siddha" to "سيدها", "Sadhya" to "سادهيا", "Shubha" to "شوبها", "Shukla" to "شوكلا",
            "Brahma" to "براهما", "Indra" to "إندرا", "Vaidhriti" to "فايدهريتي"
        )
    )

    val houseThemes: Map<LanguageCode, List<String>> = LocaleDomainTables.houseThemeSuffix + mapOf(
        LanguageCode.HINGLISH to listOf(
            "1st House (Tanu) — Self, personality, vitality aur outlook",
            "2nd House (Dhana) — Paisa, parivaar, vaani aur savings",
            "3rd House (Sahaja) — Himmat, siblings, communication aur efforts",
            "4th House (Sukha) — Maa, ghar, man ki shanti aur property",
            "5th House (Putra) — Buddhi, creativity, santan aur Purva Punya",
            "6th House (Ripu) — Seva, health routine, discipline aur obstacles",
            "7th House (Kalatra) — Shaadi, life partner aur business partnership",
            "8th House (Ayur) — Deep transformation, longevity aur shared wealth",
            "9th House (Dharma) — Bhagya, guru, higher wisdom aur long travel",
            "10th House (Karma) — Career, authority, samman aur life mission",
            "11th House (Labha) — Income, labh, wishes aur social circle",
            "12th House (Vyaya) — Moksha, spirituality, foreign lands aur inner rest"
        ),
        LanguageCode.BN to listOf(
            "১ম ভাব (তনু) — আত্ম, স্বাস্থ্য, ব্যক্তিত্ব ও জীবনদৃষ্টি",
            "২য় ভাব (ধন) — ধন, পরিবার, বাণী ও সঞ্চয়",
            "৩য় ভাব (সহজ) — সাহস, ভাইবোন, যোগাযোগ ও উদ্যোগ",
            "৪র্থ ভাব (সুখ) — মাতা, গৃহ, মানসিক শান্তি ও সম্পত্তি",
            "৫ম ভাব (পুত্র) — বুদ্ধি, সৃজনশীলতা, সন্তান ও পূর্বপুণ্য",
            "৬ষ্ঠ ভাব (রিপু) — সেবা, দৈনিক শৃঙ্খলা, আরোগ্য ও বাধা জয়",
            "৭ম ভাব (কলত্র) — বিবাহ, জীবনসঙ্গী ও অংশীদারিত্ব",
            "৮ম ভাব (আয়ু) — আয়ু, রূপান্তর, গূঢ় জ্ঞান ও যৌথ সম্পদ",
            "৯ম ভাব (ধর্ম) — ভাগ্য, গুরু, উচ্চজ্ঞান ও দূরযাত্রা",
            "১০ম ভাব (কর্ম) — কর্মজীবন, মর্যাদা, সাফল্য ও কর্তৃত্ব",
            "১১শ ভাব (লাভ) — আয়, উচ্চাকাঙ্ক্ষা, বন্ধুমহল ও ইচ্ছাপূরণ",
            "১২শ ভাব (ব্যয়) — মোক্ষ, আধ্যাত্মিকতা, বিদেশ ও অবচেতন মন"
        ),
        LanguageCode.TA to listOf(
            "1-ஆம் பாவம் (லக்னம்) — சுயம், உடல் நலம், ஆளுமை",
            "2-ஆம் பாவம் (தனம்) — செல்வம், குடும்பம், வாக்கு",
            "3-ஆம் பாவம் (சகஜம்) — தைரியம், சகோதரர், தொடர்பு",
            "4-ஆம் பாவம் (சுகம்) — தாய், வீடு, மன அமைதி, வாகனம்",
            "5-ஆம் பாவம் (புத்திரம்) — அறிவு, படைப்பாற்றல், குழந்தைகள்",
            "6-ஆம் பாவம் (ரோகம்) — சேவை, ஒழுக்கம், ஆரோக்கியம்",
            "7-ஆம் பாவம் (களத்திரம்) — திருமணம், வாழ்க்கைத் துணை, கூட்டுத் தொழில்",
            "8-ஆம் பாவம் (ஆயுள்) — ஆயுள், ஆன்மீக மாற்றம், ஆராய்ச்சி",
            "9-ஆம் பாவம் (பாக்கியம்) — அதிர்ஷ்டம், குரு, உயர்கல்வி, தர்மம்",
            "10-ஆம் பாவம் (கர்மம்) — தொழில், பதவி, சமூக கௌரவம்",
            "11-ஆம் பாவம் (லாபம்) — வருமானம், விருப்பங்கள், நண்பர்கள்",
            "12-ஆம் பாவம் (விரயம்) — மோட்சம், வெளிநாட்டு பயணம், தியானம்"
        ),
        LanguageCode.TE to listOf(
            "1వ భావం (తను) — వ్యక్తిత్వం, ఆరోగ్యం, జీవన దృక్పథం",
            "2వ భావం (ధన) — ధనం, కుటుంబం, వాక్కు, పొదుపు",
            "3వ భావం (సహజ) — ధైర్యం, సోదరులు, కమ్యూనికేషన్",
            "4వ భావం (సుఖ) — తల్లి, గృహం, మనశ్శాంతి, ఆస్తి",
            "5వ భావం (పుత్ర) — బుద్ధి, సృజనాత్మకత, సంతానం",
            "6వ భావం (రిపు) — సేవ, క్రమశిక్షణ, ఆరోగ్య శ్రద్ధ",
            "7వ భావం (కళత్ర) — వివాహం, జీవిత భాగస్వామి, వ్యాపార భాగస్వామ్యం",
            "8వ భావం (ఆయుః) — ఆయుర్దాయం, లోతైన మార్పు, పరిశోధన",
            "9వ భావం (ధర్మ) — భాగ్యం, గురువు, ఉన్నత విద్య, ప్రయాణాలు",
            "10వ భావం (కర్మ) — కెరీర్, కీర్తి, అధికారం, వృత్తి",
            "11వ భావం (లాభ) — ఆదాయం, లాభాలు, కోరికల నెరవేర్పు",
            "12వ భావం (వ్యయ) — మోక్షం, ఆధ్యాత్మికత, విదేశీ యానం"
        ),
        LanguageCode.MR to listOf(
            "१ले स्थान (तनु) — स्वतः, व्यक्तिमत्त्व, आरोग्य आणि दृष्टीकोन",
            "२रे स्थान (धन) — संपत्ती, कुटुंब, वाणी आणि बचत",
            "३रे स्थान (सहज) — धैर्य, भावंडे, संवाद आणि प्रयत्न",
            "४थे स्थान (सुख) — माता, घर, मनःशांती आणि मालमत्ता",
            "५वे स्थान (पुत्र) — बुद्धी, सर्जनशीलता, संतती आणि पूर्वपुण्य",
            "६वे स्थान (रिपू) — सेवा, शिस्त, आरोग्य आणि स्पर्धा",
            "७वे स्थान (कलत्र) — विवाह, जोडीदार आणि भागीदारी",
            "८वे स्थान (आयु) — दीर्घायुष्य, गूढ ज्ञान आणि परिवर्तन",
            "९वे स्थान (धर्म) — भाग्य, गुरू, उच्च शिक्षण आणि तीर्थयात्रा",
            "१०वे स्थान (कर्म) — करिअर, प्रतिष्ठा, अधिकार आणि कार्य",
            "११वे स्थान (लाभ) — नफा, उत्पन्न, इच्छापूर्ती आणि मित्र",
            "१२वे स्थान (व्यय) — मोक्ष, अध्यात्म, परदेश गमन आणि विश्रांती"
        ),
        LanguageCode.GU to listOf(
            "૧લો ભાવ (તનુ) — સ્વ, વ્યક્તિત્વ, આરોગ્ય અને દૃષ્ટિકોણ",
            "૨જો ભાવ (ધન) — સંપત્તિ, કુટુંબ, વાણી અને બચત",
            "૩જો ભાવ (સહજ) — હિંમત, ભાઈ-બહેન, સંવાદ અને પ્રયાસ",
            "૪થો ભાવ (સુખ) — માતા, ઘર, મનની શાંતિ અને વાહન",
            "૫મો ભાવ (પુત્ર) — બુદ્ધિ, સર્જનાત્મકતા, સંતાન અને પૂર્વ પુણ્ય",
            "૬ઠ્ઠો ભાવ (રિપુ) — સેવા, શિસ્ત, આરોગ્ય અને અવરોધ નિવારણ",
            "૭મો ભાવ (કલત્ર) — લગ્ન, જીવનસાથી અને ભાગીદારી",
            "૮મો ભાવ (આયુ) — આયુષ્ય, ગૂઢ જ્ઞાન અને પરિવર્તન",
            "૯મો ભાવ (ધર્મ) — ભાગ્ય, ગુરુ, ઉચ્ચ જ્ઞાન અને લાંબી યાત્રા",
            "૧૦મો ભાવ (કર્મ) — કારકિર્દી, પ્રતિષ્ઠા, સત્તા અને કર્મ",
            "૧૧મો ભાવ (લાભ) — આવક, લાભ, ઈચ્છાપૂર્તિ અને મિત્રો",
            "૧૨મો ભાવ (વ્યય) — મોક્ષ, આધ્યાત્મ, વિદેશ યાત્રા અને આરામ"
        ),
        LanguageCode.KN to listOf(
            "1ನೇ ಭಾವ (ತನು) — ವ್ಯಕ್ತಿತ್ವ, ಆರೋಗ್ಯ ಮತ್ತು ಜೀವನ ದೃಷ್ಟಿ",
            "2ನೇ ಭಾವ (ಧನ) — ಸಂಪತ್ತು, ಕುಟುಂಬ, ಮಾತು ಮತ್ತು ಉಳಿತಾಯ",
            "3ನೇ ಭಾವ (ಸಹಜ) — ಧೈರ್ಯ, ಸಹೋದರರು, ಸಂವಹನ ಮತ್ತು ಪ್ರಯತ್ನ",
            "4ನೇ ಭಾವ (ಸುಖ) — ತಾಯಿ, ಮನೆ, ಮನಃಶಾಂತಿ ಮತ್ತು ಆಸ್ತಿ",
            "5ನೇ ಭಾವ (ಪುತ್ರ) — ಬುದ್ಧಿ, ಸೃಜನಶೀಲತೆ, ಸಂತಾನ ಮತ್ತು ಪುಣ್ಯ",
            "6ನೇ ಭಾವ (ರಿಪು) — ಸೇವೆ, ಶಿಸ್ತು, ಆರೋಗ್ಯ ಮತ್ತು ಜಯ",
            "7ನೇ ಭಾವ (ಕಳತ್ರ) — ವಿವಾಹ, ಸಂಗಾತಿ ಮತ್ತು ಪಾಲುದಾರಿಕೆ",
            "8ನೇ ಭಾವ (ಆಯು) — ಆಯುಷ್ಯ, ಆಳವಾದ ರೂಪಾಂತರ ಮತ್ತು ಸಂಶೋಧನೆ",
            "9ನೇ ಭಾವ (ಧರ್ಮ) — ಭಾಗ್ಯ, ಗುರು, ಉನ್ನತ ಜ್ಞಾನ ಮತ್ತು ಪ್ರಯಾಣ",
            "10ನೇ ಭಾವ (ಕರ್ಮ) — ವೃತ್ತಿ, ಗೌರವ, ಅಧಿಕಾರ ಮತ್ತು ಕರ್ತವ್ಯ",
            "11ನೇ ಭಾವ (ಲಾಭ) — ಆದಾಯ, ಲಾಭ, ಆಸೆಗಳು ಮತ್ತು ಸ್ನೇಹಿತರು",
            "12ನೇ ಭಾವ (ವ್ಯಯ) — ಮೋಕ್ಷ, ಅಧ್ಯಾತ್ಮ, ವಿದೇಶ ಯಾನ ಮತ್ತು ವಿಶ್ರಾಂತಿ"
        ),
        LanguageCode.ML to listOf(
            "1-ാം ഭാവം (തനു) — വ്യക്തിത്വം, ആരോഗ്യം, ജീവിതവീക്ഷണം",
            "2-ാം ഭാവം (ധനം) — സമ്പത്ത്, കുടുംബം, വാക്ക്, സമ്പാദ്യം",
            "3-ാം ഭാവം (സഹജം) — ധൈര്യം, സഹോദരങ്ങൾ, ആശയവിനിമയം",
            "4-ാം ഭാവം (സുഖം) — അമ്മ, വീട്, മനസ്സമാധാനം, വാഹനം",
            "5-ാം ഭാവം (പുത്രം) — ബുദ്ധി, സർഗ്ഗാത്മകത, സന്താനം",
            "6-ാം ഭാവം (രിപു) — സേവനം, അച്ചടക്കം, ആരോഗ്യപരിപാലനം",
            "7-ാം ഭാവം (കളത്രം) — വിവാഹം, പങ്കാളി, വ്യാപാര പങ്കാളിത്തം",
            "8-ാം ഭാവം (ആയുസ്സ്) — ആയുസ്സ്, ആത്മീയ മാറ്റം, ഗവേഷണം",
            "9-ാം ഭാവം (ധർമ്മം) — ഭാഗ്യം, ഗുരു, ഉന്നതവിദ്യാഭ്യാസം",
            "10-ാം ഭാവം (കർമ്മം) — തൊഴിൽ, പദവി, പ്രശസ്തി",
            "11-ാം ഭാവം (ലാഭം) — വരുമാനം, ലാഭം, സുഹൃത്തുക്കൾ",
            "12-ാം ഭാവം (വ്യയം) — മോക്ഷം, ആത്മീയത, വിദേശയാത്ര"
        ),
        LanguageCode.PA to listOf(
            "ਪਹਿਲਾ ਭਾਵ (ਤਨੁ) — ਸ਼ਖਸੀਅਤ, ਸਿਹਤ ਅਤੇ ਜੀਵਨ ਦ੍ਰਿਸ਼ਟੀ",
            "ਦੂਜਾ ਭਾਵ (ਧਨ) — ਦੌਲਤ, ਪਰਿਵਾਰ, ਬਾਣੀ ਅਤੇ ਬੱਚਤ",
            "ਤੀਜਾ ਭਾਵ (ਸਹਜ) — ਹਿੰਮਤ, ਭੈਣ-ਭਰਾ, ਸੰਚਾਰ ਅਤੇ ਮਿਹਨਤ",
            "ਚੌਥਾ ਭਾਵ (ਸੁੱਖ) — ਮਾਤਾ, ਘਰ, ਮਨ ਦੀ ਸ਼ਾਂਤੀ ਅਤੇ ਜਾਇਦਾਦ",
            "ਪੰਜਵਾਂ ਭਾਵ (ਪੁੱਤਰ) — ਬੁੱਧੀ, ਰਚਨਾਤਮਕਤਾ, ਸੰਤਾਨ ਅਤੇ ਪੁੰਨ",
            "ਛੇਵਾਂ ਭਾਵ (ਰਿਪੁ) — ਸੇਵਾ, ਅਨੁਸ਼ਾਸਨ, ਸਿਹਤ ਅਤੇ ਸੰਘਰਸ਼",
            "ਸੱਤਵਾਂ ਭਾਵ (ਕਲਤਰ) — ਵਿਆਹ, ਜੀਵਨ ਸਾਥੀ ਅਤੇ ਭਾਈਵਾਲੀ",
            "ਅੱਠਵਾਂ ਭਾਵ (ਆਯੂ) — ਉਮਰ, ਗਹਿਰਾ ਬਦਲਾਅ ਅਤੇ ਗੁਪਤ ਗਿਆਨ",
            "ਨੌਵਾਂ ਭਾਵ (ਧਰਮ) — ਕਿਸਮਤ, ਗੁਰੂ, ਉੱਚ ਸਿੱਖਿਆ ਅਤੇ ਯਾਤਰਾ",
            "ਦਸਵਾਂ ਭਾਵ (ਕਰਮ) — ਕਰੀਅਰ, ਮਾਣ-ਸਨਮਾਨ ਅਤੇ ਅਧਿਕਾਰ",
            "ਗਿਆਰ੍ਹਵਾਂ ਭਾਵ (ਲਾਭ) — ਆਮਦਨ, ਲਾਭ, ਇੱਛਾਵਾਂ ਅਤੇ ਦੋਸਤ",
            "ਬਾਰ੍ਹਵਾਂ ਭਾਵ (ਵਿਅਯ) — ਮੋਕਸ਼, ਅਧਿਆਤਮਕਤਾ ਅਤੇ ਵਿਦੇਸ਼ ਯਾਤਰਾ"
        ),
        LanguageCode.OR to listOf(
            "୧ମ ଭାବ (ତନୁ) — ସ୍ୱୟଂ, ବ୍ୟକ୍ତିତ୍ୱ, ସ୍ୱାସ୍ଥ୍ୟ ଓ ଜୀବନଦୃଷ୍ଟି",
            "୨ୟ ଭାବ (ଧନ) — ଧନ, ପରିବାର, ବାଣୀ ଓ ସଞ୍ଚୟ",
            "୩ୟ ଭାବ (ସହଜ) — ସାହସ, ଭାଇଭଉଣୀ, ଯୋଗାଯୋଗ ଓ ଉଦ୍ୟମ",
            "୪ର୍ଥ ଭାବ (ସୁଖ) — ମାତା, ଗୃହ, ମାନସିକ ଶାନ୍ତି ଓ ସମ୍ପତ୍ତି",
            "୫ମ ଭାବ (ପୁତ୍ର) — ବୁଦ୍ଧି, ସୃଜନଶୀଳତା, ସନ୍ତାନ ଓ ପୂର୍ବପୁଣ୍ୟ",
            "୬ଷ୍ଠ ଭାବ (ରିପୁ) — ସେବା, ଶୃଙ୍ଖଳା, ସ୍ୱାସ୍ଥ୍ୟ ଓ ବାଧା ଜୟ",
            "୭ମ ଭାବ (କଳତ୍ର) — ବିବାହ, ଜୀବନସାଥୀ ଓ ସହଭାଗିତା",
            "୮ମ ଭାବ (ଆୟୁ) — ଆୟୁ, ଗଭୀର ପରିବର୍ତ୍ତନ ଓ ଗବେଷଣା",
            "୯ମ ଭାବ (ଧର୍ମ) — ଭାଗ୍ୟ, ଗୁରୁ, ଉଚ୍ଚ ଶିକ୍ଷା ଓ ଦୂରଯାତ୍ରା",
            "୧୦ମ ଭାବ (କର୍ମ) — କ୍ୟାରିଅର, ସମ୍ମାନ, ଅଧିକାର ଓ କର୍ମ",
            "୧୧ଶ ଭାବ (ଲାଭ) — ଆୟ, ଲାଭ, ଇଚ୍ଛାପୂର୍ତ୍ତି ଓ ବନ୍ଧୁ",
            "୧୨ଶ ଭାବ (ବ୍ୟୟ) — ମୋକ୍ଷ, ଆଧ୍ୟାତ୍ମିକତା, ବିଦେଶ ଯାତ୍ରା ଓ ବିଶ୍ରାମ"
        ),
        LanguageCode.AS to listOf(
            "১ম ভাৱ (তনু) — আত্মা, ব্যক্তিত্ব, স্বাস্থ্য আৰু দৃষ্টিভংগী",
            "২য় ভাৱ (ধন) — ধন, পৰিয়াল, বাণী আৰু সঞ্চয়",
            "৩য় ভাৱ (সহজ) — সাহস, ভাতৃ-ভগ্নী, যোগাযোগ আৰু প্ৰচেষ্টা",
            "৪ৰ্থ ভাৱ (সুখ) — মাতৃ, গৃহ, মানসিক শান্তি আৰু সম্পত্তি",
            "৫ম ভাৱ (পুত্ৰ) — বুদ্ধি, সৃজনশীলতা, সন্তান আৰু পূৰ্বপুণ্য",
            "৬ষ্ঠ ভাৱ (ৰিপু) — সেৱা, অনুশাসন, স্বাস্থ্য আৰু বাধা নিবাৰণ",
            "৭ম ভাৱ (কলত্ৰ) — বিবাহ, জীৱনসংগী আৰু অংশীদাৰিত্ব",
            "৮ম ভাৱ (আয়ু) — আয়ু, ৰূপান্তৰ আৰু গভীৰ জ্ঞান",
            "৯ম ভাৱ (ধৰ্ম) — ভাগ্য, গুৰু, উচ্চ জ্ঞান আৰু ভ্ৰমণ",
            "১০ম ভাৱ (কৰ্ম) — কেৰিয়াৰ, মৰ্যাদা, অধিকাৰ আৰু কৰ্ম",
            "১১শ ভাৱ (লাভ) — আয়, লাভ, আকাংক্ষা পূৰণ আৰু বন্ধু",
            "১২শ ভাৱ (ব্যয়) — মোক্ষ, আধ্যাত্মিকতা, বিদেশ ভ্ৰমণ আৰু জিৰণি"
        )
    )
}
