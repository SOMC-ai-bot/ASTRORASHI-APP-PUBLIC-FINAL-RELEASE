package com.astronex.app.i18n

import com.astronex.app.model.AISpecialist
import com.astronex.app.model.LanguageCode

fun AISpecialist.localizedBadge(lang: LanguageCode): String = when (id) {
    "spec-pandit-raghav" -> when (lang) {
        LanguageCode.EN -> badge
        LanguageCode.HI -> "सर्वाधिक लोकप्रिय"
        LanguageCode.HINGLISH -> "Sabse Popular"
        LanguageCode.BN -> "সর্বাধিক জনপ্রিয়"
        LanguageCode.TA -> "மிகவும் பிரபலம்"
        LanguageCode.TE -> "అత్యంత ప్రజాదరణ"
        LanguageCode.MR -> "सर्वाधिक लोकप्रिय"
        LanguageCode.GU -> "સૌથી લોકપ્રિય"
        LanguageCode.KN -> "ಅತ್ಯಂತ ಜನಪ್ರಿಯ"
        LanguageCode.ML -> "ഏറ്റവും പ്രചാരം"
        LanguageCode.PA -> "ਸਭ ਤੋਂ ਪ੍ਰਸਿੱਧ"
        LanguageCode.OR -> "ସବୁଠାରୁ ଲୋକପ୍ରିୟ"
        LanguageCode.AS -> "আটাইতকৈ জনপ্ৰিয়"
        LanguageCode.UR -> "سب سے مقبول"
        LanguageCode.AR -> "الأكثر شعبية"
    }
    "spec-meera-devi" -> when (lang) {
        LanguageCode.EN -> badge
        LanguageCode.HI -> "प्रेम और विवाह"
        LanguageCode.HINGLISH -> "Love & Shaadi"
        LanguageCode.BN -> "প্রেম ও বিবাহ"
        LanguageCode.TA -> "காதல் & திருமணம்"
        LanguageCode.TE -> "ప్రేమ & వివాహం"
        LanguageCode.MR -> "प्रेम व विवाह"
        LanguageCode.GU -> "પ્રેમ અને લગ્ન"
        LanguageCode.KN -> "ಪ್ರೇಮ ಮತ್ತು ವಿವಾಹ"
        LanguageCode.ML -> "പ്രണയവും വിവാഹവും"
        LanguageCode.PA -> "ਪਿਆਰ ਅਤੇ ਵਿਆਹ"
        LanguageCode.OR -> "ପ୍ରେମ ଓ ବିବାହ"
        LanguageCode.AS -> "প্ৰেম আৰু বিবাহ"
        LanguageCode.UR -> "محبت اور شادی"
        LanguageCode.AR -> "الحب والزواج"
    }
    "spec-tara-numerology" -> when (lang) {
        LanguageCode.EN -> badge
        LanguageCode.HI -> "त्वरित अंतर्दृष्टि"
        LanguageCode.HINGLISH -> "Tez Insights"
        LanguageCode.BN -> "দ্রুত বিশ্লেষণ"
        LanguageCode.TA -> "விரைவு பலன்கள்"
        LanguageCode.TE -> "వేగవంతమైన ఫలాలు"
        LanguageCode.MR -> "जलद मार्गदर्शन"
        LanguageCode.GU -> "ઝડપી માર્ગદર્શન"
        LanguageCode.KN -> "ತ್ವರಿತ ವಿಶ್ಲೇಷಣೆ"
        LanguageCode.ML -> "വേഗത്തിലുള്ള ഫലങ്ങൾ"
        LanguageCode.PA -> "ਤੇਜ਼ ਸੂਝ"
        LanguageCode.OR -> "ତ୍ୱରିତ ବିଶ୍ଳେଷଣ"
        LanguageCode.AS -> "দ্ৰুত বিশ্লেষণ"
        LanguageCode.UR -> "فوری بصیرت"
        LanguageCode.AR -> "رؤى سريعة"
    }
    else -> when (lang) {
        LanguageCode.EN -> badge
        LanguageCode.HI -> "गहन आध्यात्मिक"
        LanguageCode.HINGLISH -> "Deep Soul"
        LanguageCode.BN -> "গভীর আধ্যাত্মিক"
        LanguageCode.TA -> "ஆழ்ந்த ஆன்மீகம்"
        LanguageCode.TE -> "లోతైన ఆధ్యాత్మికం"
        LanguageCode.MR -> "गहन आध्यात्मिक"
        LanguageCode.GU -> "ગહન આધ્યાત્મિક"
        LanguageCode.KN -> "ಆಳವಾದ ಆಧ್ಯಾತ್ಮಿಕ"
        LanguageCode.ML -> "ആഴത്തിലുള്ള ആത്മീയം"
        LanguageCode.PA -> "ਡੂੰਘਾ ਅਧਿਆਤਮਕ"
        LanguageCode.OR -> "ଗଭୀର ଆଧ୍ୟାତ୍ମିକ"
        LanguageCode.AS -> "গভীৰ আধ্যাত্মিক"
        LanguageCode.UR -> "گہرا روحانی"
        LanguageCode.AR -> "تعمق روحي"
    }
}

fun AISpecialist.localizedSpecialty(lang: LanguageCode): String = when (id) {
    "spec-pandit-raghav" -> when (lang) {
        LanguageCode.EN -> specialty
        LanguageCode.HI -> "कुंडली, करियर और दशा समय"
        LanguageCode.HINGLISH -> "Kundli, Career aur Dasha Timing"
        LanguageCode.BN -> "কুষ্ঠি, কর্মজীবন ও দশা সময়"
        LanguageCode.TA -> "ஜாதகம், தொழில் & தசா காலம்"
        LanguageCode.TE -> "కుండలి, కెరీర్ & దశా సమయం"
        LanguageCode.MR -> "कुंडली, करिअर व दशा काळ"
        LanguageCode.GU -> "કુંડળી, કારકિર્દી અને દશા સમય"
        LanguageCode.KN -> "ಕುಂಡಲಿ, ವೃತ್ತಿ ಮತ್ತು ದಶಾ ಸಮಯ"
        LanguageCode.ML -> "ജാതകം, തൊഴിൽ & ദശാ സമയം"
        LanguageCode.PA -> "ਕੁੰਡਲੀ, ਕਰੀਅਰ ਅਤੇ ਦਸ਼ਾ ਸਮਾਂ"
        LanguageCode.OR -> "କୁଣ୍ଡଳୀ, କ୍ୟାରିଅର ଓ ଦଶା ସମୟ"
        LanguageCode.AS -> "কুণ্ডলী, কেৰিয়াৰ আৰু দশা সময়"
        LanguageCode.UR -> "کنڈلی، کیریئر اور دشا وقت"
        LanguageCode.AR -> "خريطة الميلاد والمهنة وتوقيت الداشا"
    }
    "spec-meera-devi" -> when (lang) {
        LanguageCode.EN -> specialty
        LanguageCode.HI -> "विवाह, प्रेम और गुण मिलान"
        LanguageCode.HINGLISH -> "Shaadi, Love aur Gun Milan"
        LanguageCode.BN -> "বিবাহ, প্রেম ও গুণ মিলন"
        LanguageCode.TA -> "திருமணம், காதல் & குணப் பொருத்தம்"
        LanguageCode.TE -> "వివాహం, ప్రేమ & గుణ మిలన్"
        LanguageCode.MR -> "विवाह, प्रेम व गुण मिलन"
        LanguageCode.GU -> "લગ્ન, પ્રેમ અને ગુણ મિલાન"
        LanguageCode.KN -> "ವಿವಾಹ, ಪ್ರೇಮ ಮತ್ತು ಗುಣ ಮಿಲನ"
        LanguageCode.ML -> "വിവാഹം, പ്രണയം & ഗുണ പൊരുത്തം"
        LanguageCode.PA -> "ਵਿਆਹ, ਪਿਆਰ ਅਤੇ ਗੁਣ ਮਿਲਾਣ"
        LanguageCode.OR -> "ବିବାହ, ପ୍ରେମ ଓ ଗୁଣ ମିଳନ"
        LanguageCode.AS -> "বিবাহ, প্ৰেম আৰু গুণ মিলন"
        LanguageCode.UR -> "شادی، محبت اور گن میلان"
        LanguageCode.AR -> "الزواج والعلاقات وتوافق 36 غونا"
    }
    "spec-tara-numerology" -> when (lang) {
        LanguageCode.EN -> specialty
        LanguageCode.HI -> "अंकशास्त्र, नाम और शुभ तिथियाँ"
        LanguageCode.HINGLISH -> "Numerology, Naam aur Lucky Dates"
        LanguageCode.BN -> "সংখ্যাতত্ত্ব, নাম ও শুভ তারিখ"
        LanguageCode.TA -> "எண் கணிதம், பெயர் & சுப தேதிகள்"
        LanguageCode.TE -> "సంఖ్యాశాస్త్రం, పేరు & శుభ తేదీలు"
        LanguageCode.MR -> "अंकशास्त्र, नाव व शुभ तारखा"
        LanguageCode.GU -> "અંકશાસ્ત્ર, નામ અને શુભ તારીખો"
        LanguageCode.KN -> "ಸಂಖ್ಯಾಶಾಸ್ತ್ರ, ಹೆಸರು ಮತ್ತು ಶುಭ ದಿನಾಂಕ"
        LanguageCode.ML -> "സംഖ്യാശാസ്ത്രം, പേര് & ശുഭ തീയതികൾ"
        LanguageCode.PA -> "ਅੰਕ ਵਿਗਿਆਨ, ਨਾਮ ਅਤੇ ਸ਼ੁਭ ਤਰੀਕਾਂ"
        LanguageCode.OR -> "ଅଙ୍କ ଜ୍ୟୋତିଷ, ନାମ ଓ ଶୁଭ ତାରିଖ"
        LanguageCode.AS -> "সংখ্যা জ্যোতিষ, নাম আৰু শুভ তাৰিখ"
        LanguageCode.UR -> "علم الاعداد، نام اور مبارک تاریخیں"
        LanguageCode.AR -> "الأعداد والأسماء والتواريخ الميمونة"
    }
    else -> when (lang) {
        LanguageCode.EN -> specialty
        LanguageCode.HI -> "राहु-केतु, उपाय और धर्म"
        LanguageCode.HINGLISH -> "Rahu-Ketu, Upay aur Dharma"
        LanguageCode.BN -> "রাহু-কেতু, প্রতিকার ও ধর্ম"
        LanguageCode.TA -> "ராகு-கேது, பரிகாரம் & தர்மம்"
        LanguageCode.TE -> "రాహు-కేతు, పరిహారాలు & ధర్మం"
        LanguageCode.MR -> "राहू-केतू, उपाय व धर्म"
        LanguageCode.GU -> "રાહુ-કેતુ, ઉપાય અને ધર્મ"
        LanguageCode.KN -> "ರಾಹು-ಕೇತು, ಪರಿಹಾರ ಮತ್ತು ಧರ್ಮ"
        LanguageCode.ML -> "രാഹു-കേതു, പരിഹാരങ്ങൾ & ധർമ്മം"
        LanguageCode.PA -> "ਰਾਹੂ-ਕੇਤੂ, ਉਪਾਅ ਅਤੇ ਧਰਮ"
        LanguageCode.OR -> "ରାହୁ-କେତୁ, ପ୍ରତିକାର ଓ ଧର୍ମ"
        LanguageCode.AS -> "ৰাহু-কেতু, প্ৰতিকাৰ আৰু ধৰ্ম"
        LanguageCode.UR -> "راہو-کیتو، تدابیر اور دھرم"
        LanguageCode.AR -> "راهو-كيتو والعلاجات ومسار الروح"
    }
}

fun AISpecialist.localizedExperience(lang: LanguageCode): String = when (id) {
    "spec-pandit-raghav" -> when (lang) {
        LanguageCode.EN -> experience
        LanguageCode.HI -> "28+ वर्ष वैदिक परंपरा"
        LanguageCode.HINGLISH -> "28+ Saal Vedic Parampara"
        LanguageCode.BN -> "২৮+ বছর বৈদিক পরম্পরা"
        LanguageCode.TA -> "28+ ஆண்டு வேத மரபு"
        LanguageCode.TE -> "28+ ఏళ్ల వేద సంప్రదాయం"
        LanguageCode.MR -> "२८+ वर्षे वैदिक परंपरा"
        LanguageCode.GU -> "૨૮+ વર્ષ વૈદિક પરંપરા"
        LanguageCode.KN -> "28+ ವರ್ಷ ವೈದಿಕ ಪರಂಪರೆ"
        LanguageCode.ML -> "28+ വർഷം വേദ പാരമ്പര്യം"
        LanguageCode.PA -> "28+ ਸਾਲ ਵੈਦਿਕ ਪਰੰਪਰਾ"
        LanguageCode.OR -> "୨୮+ ବର୍ଷ ବୈଦିକ ପରମ୍ପରା"
        LanguageCode.AS -> "২৮+ বছৰ বৈদিক পৰম্পৰা"
        LanguageCode.UR -> "28+ سال ویدک روایت"
        LanguageCode.AR -> "أكثر من 28 عاماً في التراث الفيدي"
    }
    "spec-meera-devi" -> when (lang) {
        LanguageCode.EN -> experience
        LanguageCode.HI -> "19+ वर्ष संबंध ज्योतिष"
        LanguageCode.HINGLISH -> "19+ Saal Relationship Jyotish"
        LanguageCode.BN -> "১৯+ বছর সম্পর্ক জ্যোতিষ"
        LanguageCode.TA -> "19+ ஆண்டு உறவு ஜோதிடம்"
        LanguageCode.TE -> "19+ ఏళ్ల సంబంధాల జ్యోతిషం"
        LanguageCode.MR -> "१९+ वर्षे नातेसंबंध ज्योतिष"
        LanguageCode.GU -> "૧૯+ વર્ષ સંબંધ જ્યોતિષ"
        LanguageCode.KN -> "19+ ವರ್ಷ ಸಂಬಂಧ ಜ್ಯೋತಿಷ್ಯ"
        LanguageCode.ML -> "19+ വർഷം ബന്ധ ജ്യോതിഷം"
        LanguageCode.PA -> "19+ ਸਾਲ ਰਿਸ਼ਤੇ ਜੋਤਿਸ਼"
        LanguageCode.OR -> "୧୯+ ବର୍ଷ ସମ୍ପର୍କ ଜ୍ୟୋତିଷ"
        LanguageCode.AS -> "১৯+ বছৰ সম্পৰ্ক জ্যোতিষ"
        LanguageCode.UR -> "19+ سال تعلقات کا جیوتش"
        LanguageCode.AR -> "أكثر من 19 عاماً في فلك العلاقات"
    }
    "spec-tara-numerology" -> when (lang) {
        LanguageCode.EN -> experience
        LanguageCode.HI -> "15+ वर्ष गूढ़ विज्ञान"
        LanguageCode.HINGLISH -> "15+ Saal Esoteric Sciences"
        LanguageCode.BN -> "১৫+ বছর গূঢ় বিজ্ঞান"
        LanguageCode.TA -> "15+ ஆண்டு மர்ம சாஸ்திரம்"
        LanguageCode.TE -> "15+ ఏళ్ల నిగూఢ శాస్త్రం"
        LanguageCode.MR -> "१५+ वर्षे गूढ शास्त्र"
        LanguageCode.GU -> "૧૫+ વર્ષ ગૂઢ વિજ્ઞાન"
        LanguageCode.KN -> "15+ ವರ್ಷ ಗೂಢ ಶಾಸ್ತ್ರ"
        LanguageCode.ML -> "15+ വർഷം നിഗൂഢ ശാസ്ത്രം"
        LanguageCode.PA -> "15+ ਸਾਲ ਗੁਪਤ ਵਿਗਿਆਨ"
        LanguageCode.OR -> "୧୫+ ବର୍ଷ ଗୂଢ଼ ବିଜ୍ଞାନ"
        LanguageCode.AS -> "১৫+ বছৰ গূঢ় বিজ্ঞান"
        LanguageCode.UR -> "15+ سال باطنی علوم"
        LanguageCode.AR -> "أكثر من 15 عاماً في علوم الأعداد"
    }
    else -> when (lang) {
        LanguageCode.EN -> experience
        LanguageCode.HI -> "वैदिक निरयण संग्रह"
        LanguageCode.HINGLISH -> "Vedic Sidereal Archive"
        LanguageCode.BN -> "বৈদিক নিরয়ণ সংগ্রহ"
        LanguageCode.TA -> "வேத நிரயண ஆவணம்"
        LanguageCode.TE -> "వేద నిరయణ సంగ్రహం"
        LanguageCode.MR -> "वैदिक निरयण संग्रह"
        LanguageCode.GU -> "વૈદિક નિરયણ સંગ્રહ"
        LanguageCode.KN -> "ವೈದಿಕ ನಿರಯಣ ಸಂಗ್ರಹ"
        LanguageCode.ML -> "വേദ നിരയണ ശേഖരം"
        LanguageCode.PA -> "ਵੈਦਿਕ ਨਿਰਯਣ ਸੰਗ੍ਰਹਿ"
        LanguageCode.OR -> "ବୈଦିକ ନିରୟଣ ସଂଗ୍ରହ"
        LanguageCode.AS -> "বৈদিক নিৰয়ণ সংগ্ৰহ"
        LanguageCode.UR -> "ویدک سیدریل آرکائیو"
        LanguageCode.AR -> "الأرشيف الفيدي السماوي"
    }
}

fun AISpecialist.localizedSampleQuestions(lang: LanguageCode): List<String> = when (lang) {
    LanguageCode.EN -> sampleQuestions
    LanguageCode.HI -> when (id) {
        "spec-pandit-raghav" -> listOf(
            "मेरी महादशा के अनुसार करियर में बड़ी सफलता कब मिलेगी?",
            "मेरे लग्न के लिए कौन-सा रत्न या मंत्र सबसे शुभ है?",
            "दशमेश की स्थिति नौकरी या व्यापार किसके लिए अनुकूल है?"
        )
        "spec-meera-devi" -> listOf(
            "मेरे सप्तम भाव के अनुसार जीवनसाथी में कौन-से गुण होंगे?",
            "मेरी कुंडली में शुक्र प्रेम और भावनात्मक संतुलन को कैसे प्रभावित करते हैं?",
            "विवाह के लिए सबसे अनुकूल ग्रह समय कब है?"
        )
        "spec-tara-numerology" -> listOf(
            "मेरी जन्मतिथि के अनुसार इस महीने मेरे शुभ अंक और तिथियाँ क्या हैं?",
            "क्या मेरे वर्तमान नाम का कंपन मेरे भाग्यांक से मेल खाता है?",
            "आज के ग्रह गोचर का मेरे लिए मुख्य संदेश क्या है?"
        )
        else -> listOf(
            "मेरी कुंडली में राहु और केतु का कर्मिक पाठ क्या है?",
            "मेरा जन्म नक्षत्र मेरे गहरे जीवन उद्देश्य के बारे में क्या बताता है?",
            "शनि (शनि देव) की चुनौतियों को शांति और अनुशासन से कैसे पार करें?"
        )
    }
    LanguageCode.HINGLISH -> when (id) {
        "spec-pandit-raghav" -> listOf(
            "Meri Mahadasha ke hisaab se career breakthrough kab hoga?",
            "Mere Lagna ke liye kaun sa gemstone ya mantra sabse shubh hai?",
            "Mera 10th house Lord job ya business mein kya dikhata hai?"
        )
        "spec-meera-devi" -> listOf(
            "Mere 7th house ke hisaab se life partner mein kya qualities hongi?",
            "Meri kundli mein Venus love aur emotional needs ko kaise shape karta hai?",
            "Shaadi ke liye sabse favorable planetary window kab hai?"
        )
        "spec-tara-numerology" -> listOf(
            "Meri birth date ke hisaab se is mahine lucky dates aur numbers kya hain?",
            "Kya mere current name ki vibration mere destiny number se aligned hai?",
            "Aaj ke planetary transit ka mere liye spiritual message kya hai?"
        )
        else -> listOf(
            "Meri kundli mein Rahu aur Ketu ka karmic lesson kya hai?",
            "Mera birth Nakshatra mere deeper life purpose ke baare mein kya batata hai?",
            "Saturn (Shani) ke challenges ko discipline ke saath kaise handle karein?"
        )
    }
    LanguageCode.UR -> when (id) {
        "spec-pandit-raghav" -> listOf(
            "میری مہا دشا کے مطابق کیریئر میں بڑی کامیابی کب ملے گی؟",
            "میرے لگن کے لیے کون سا نگینہ یا وظیفہ سب سے مبارک ہے؟",
            "دسویں خانے کا حاکم ملازمت یا کاروبار کس کی طرف اشارہ کرتا ہے؟"
        )
        "spec-meera-devi" -> listOf(
            "ساتویں خانے کے مطابق شریکِ حیات میں کون سی خوبیاں ہوں گی؟",
            "زہرہ میری محبت اور جذباتی ضروریات پر کیا اثر ڈالتا ہے؟",
            "شادی کے لیے سب سے موزوں سیاروی وقت کون سا ہے؟"
        )
        "spec-tara-numerology" -> listOf(
            "میری تاریخِ پیدائش کے مطابق اس ماہ میرے خوش بخت اعداد کیا ہیں؟",
            "کیا میرے نام کا ارتعاش میرے نمبرِ مقدر سے ہم آہنگ ہے؟",
            "آج کے سیاروی گوچر کا میرے لیے کیا روحانی پیغام ہے؟"
        )
        else -> listOf(
            "میرے زائچے میں راہو اور کیتو کا کرمی سبق کیا ہے؟",
            "میرا پیدائشی نکشتر زندگی کے مقصد کے بارے میں کیا بتاتا ہے؟",
            "زحل (شنی) کی آزمائشوں کو صبر اور نظم سے کیسے طے کروں؟"
        )
    }
    LanguageCode.AR -> when (id) {
        "spec-pandit-raghav" -> listOf(
            "متى سيحدث التحول المهني الكبير وفقاً لفترة المهاداشا الخاصة بي؟",
            "ما هي الأحجار الكريمة أو الأذكار الأنسب لطالعي؟",
            "ماذا يشير حاكم البيت العاشر بشأن العمل الحر مقابل الوظيفة؟"
        )
        "spec-meera-devi" -> listOf(
            "ما الصفات التي يبرزها البيت السابع في شريك حياتي؟",
            "كيف يؤثر كوكب الزهرة في خريطتي على مشاعري وعلاقاتي؟",
            "ما هي أفضل فترة فلكية ميمونة للزواج؟"
        )
        "spec-tara-numerology" -> listOf(
            "ما هي أرقامي وتواريخي المحظوظة هذا الشهر حسب تاريخ ميلادي؟",
            "هل يتوافق اهتزاز اسمي الحالي مع رقم مسار حياتي؟",
            "ما الرسالة الروحية لعبور الكواكب اليوم في خريطتي؟"
        )
        else -> listOf(
            "ما هو الدرس الكرمي لموقعي راهو وكيتو في خريطتي؟",
            "ماذا يكشف نكشترا الميلاد عن رسالتي العميقة في الحياة؟",
            "كيف أتعامل مع تحديات زحل بحكمة وانضباط وهدوء؟"
        )
    }
    else -> sampleQuestions.map { q ->
        when {
            q.contains("career breakthrough", true) -> "${AppI18n.t(lang, "dashboard.mahadasha_lord")} • ${AppI18n.t(lang, "home.horoscope_tab_career")}"
            q.contains("gemstones", true) -> "${AppI18n.t(lang, "home.lucky_gemstone")} & ${AppI18n.t(lang, "ai.mode_remedy")}"
            q.contains("10th house", true) -> LocaleUtils.translateHouseTheme(10, lang)
            q.contains("7th house", true) -> LocaleUtils.translateHouseTheme(7, lang)
            q.contains("Venus", true) -> "${LocaleUtils.translatePlanet("Venus", lang)} • ${AppI18n.t(lang, "home.horoscope_tab_love")}"
            q.contains("marriage", true) -> AppI18n.t(lang, "ai.mode_love")
            q.contains("lucky dates", true) -> "${AppI18n.t(lang, "home.lucky_window")} • ${AppI18n.t(lang, "tools.cat_numerology")}"
            q.contains("name vibration", true) -> AppI18n.t(lang, "tools.cat_numerology")
            q.contains("today's planetary transit", true) -> AppI18n.t(lang, "dashboard.active_transits")
            q.contains("Rahu and Ketu", true) -> "${LocaleUtils.translatePlanet("Rahu", lang)} / ${LocaleUtils.translatePlanet("Ketu", lang)}"
            q.contains("birth Nakshatra", true) -> AppI18n.t(lang, "dashboard.birth_nakshatra")
            else -> "${LocaleUtils.translatePlanet("Saturn", lang)} • ${AppI18n.t(lang, "ai.mode_remedy")}"
        }
    }
}
