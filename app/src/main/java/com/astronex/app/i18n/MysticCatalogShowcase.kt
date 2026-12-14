package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode
import com.astronex.app.ui.components.mystic.ZodiacSignData

data class LocalizedConsultCardCopy(
    val badge: String,
    val title: String,
    val subtitle: String
)

data class LocalizedShowcaseCopy(
    val tabLabel: String,
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    val ctaLabel: String,
    val metricValue: String,
    val metricSub: String
)

data class LocalizedHoroscopeTexts(
    val summary: String,
    val love: String,
    val career: String,
    val finance: String,
    val health: String,
    val luckyWindow: String
)

object MysticCatalogShowcase {
    private val consultMap: Map<String, Map<LanguageCode, LocalizedConsultCardCopy>> = mapOf(
        "vedic" to mapOf(
            LanguageCode.HI to LocalizedConsultCardCopy("क्लासिक", "वैदिक महाज्योतिषी", "जन्म कुंडली, दशा व ग्रह विश्लेषण"),
            LanguageCode.HINGLISH to LocalizedConsultCardCopy("CLASSIC", "Vedic Master Astrologer", "Janam Kundli, Dasha aur grah reading"),
            LanguageCode.BN to LocalizedConsultCardCopy("ক্লাসিক", "বৈদিক মহাজ্যোতিষী", "জন্মকুষ্ঠি, দশা ও গ্রহ বিশ্লেষণ"),
            LanguageCode.TA to LocalizedConsultCardCopy("கிளாசிக்", "வேத ஜோதிட குரு", "ஜாதகம், தசை & கிரக ஆய்வு"),
            LanguageCode.TE to LocalizedConsultCardCopy("క్లాసిక్", "వేద జ్యోతిష ఆచార్య", "జన్మ కుండలి, దశ & గ్రహ ఫలితాలు"),
            LanguageCode.MR to LocalizedConsultCardCopy("क्लासिक", "वैदिक महाज्योतिषी", "जन्म कुंडली, दशा व ग्रह विश्लेषण"),
            LanguageCode.GU to LocalizedConsultCardCopy("ક્લાસિક", "વૈદિક જ્યોતિষ ગુરુ", "જન્મકુંડળી, દશા અને ગ્રહ વાંચન"),
            LanguageCode.KN to LocalizedConsultCardCopy("ಕ್ಲಾಸಿಕ್", "ವೇದ ಜ್ಯೋತಿಷ ಗುರು", "ಜನ್ಮ ಕುಂಡಲಿ, ದಶಾ ಮತ್ತು ಗ್ರಹ ವಿವರ"),
            LanguageCode.ML to LocalizedConsultCardCopy("ക്ലാസിക്", "വേദ ജ്യോതിഷ ഗുരു", "ജാതകം, ദശ, ഗ്രഹ വിശകലനം"),
            LanguageCode.PA to LocalizedConsultCardCopy("ਕਲਾਸਿਕ", "ਵੈਦਿਕ ਮਹਾਂ-ਜੋਤਸ਼ੀ", "ਜਨਮ ਕੁੰਡਲੀ, ਦਸ਼ਾ ਅਤੇ ਗ੍ਰਹਿ ਸਲਾਹ"),
            LanguageCode.OR to LocalizedConsultCardCopy("କ୍ଲାସିକ୍", "ବୈଦିକ ଜ୍ୟୋତିଷ ଆଚାର୍ଯ୍ୟ", "ଜନ୍ମ କୁଣ୍ଡଳୀ, ଦଶା ଓ ଗ୍ରହ ପଠନ"),
            LanguageCode.AS to LocalizedConsultCardCopy("ক্লাছিক", "বৈদিক জ্যোতিষ আচাৰ্য", "জন্ম কুণ্ডলী, দশা আৰু গ্ৰহ বিশ্লেষণ"),
            LanguageCode.UR to LocalizedConsultCardCopy("کلاسک", "ویدک ماسٹر نجومی", "جنم کنڈلی، دشا اور سیاروں کا جائزہ"),
            LanguageCode.AR to LocalizedConsultCardCopy("كلاسيك", "أستاذ الفلك الفيدي", "قراءة خريطة الميلاد وفترات الداشا والكواكب")
        ),
        "love" to mapOf(
            LanguageCode.HI to LocalizedConsultCardCopy("प्रेम", "प्रेम व संबंध ज्योतिषी", "सप्तम भाव, शुक्र, विवाह समय व तालमेल"),
            LanguageCode.HINGLISH to LocalizedConsultCardCopy("ROMANCE", "Love & Relationship Expert", "7th house, Venus, shaadi time aur bonding"),
            LanguageCode.BN to LocalizedConsultCardCopy("প্রেম", "প্রেম ও সম্পর্ক জ্যোতিষী", "সপ্তম ভাব, শুক্র ও বিবাহের শুভ সময়"),
            LanguageCode.TA to LocalizedConsultCardCopy("காதல்", "காதல் & உறவு ஜோதிடர்", "7-ஆம் பாவம், சுக்கிரன் & திருமண காலம்"),
            LanguageCode.TE to LocalizedConsultCardCopy("ప్రేమ", "ప్రేమ & వివాహ జ్యోతిష్యుడు", "7వ భావం, శుక్రుడు & వివాహ సమయం"),
            LanguageCode.MR to LocalizedConsultCardCopy("प्रेम", "प्रेम व नातेसंबंध तज्ज्ञ", "सप्तम स्थान, शुक्र व विवाह मुहूर्त"),
            LanguageCode.GU to LocalizedConsultCardCopy("પ્રેમ", "પ્રેમ અને સંબંધ જ્યોતિષી", "સપ્તમ ભાવ, શુક્ર અને લગ્ન સમય"),
            LanguageCode.KN to LocalizedConsultCardCopy("ಪ್ರೇಮ", "ಪ್ರೇಮ ಮತ್ತು ಸಂಬಂಧ ಜ್ಯೋತಿಷಿ", "7ನೇ ಭಾವ, ಶುಕ್ರ ಮತ್ತು ವಿವಾಹ ಕಾಲ"),
            LanguageCode.ML to LocalizedConsultCardCopy("പ്രണയം", "പ്രണയ-ബന്ധ ജ്യോതിഷി", "ഏഴാം ഭാവം, ശുക്രൻ, വിവാഹ സമയം"),
            LanguageCode.PA to LocalizedConsultCardCopy("ਪਿਆਰ", "ਪਿਆਰ ਅਤੇ ਰਿਸ਼ਤਾ ਜੋਤਸ਼ੀ", "ਸੱਤਵਾਂ ਭਾਵ, ਸ਼ੁੱਕਰ ਅਤੇ ਵਿਆਹ ਦਾ ਸਮਾਂ"),
            LanguageCode.OR to LocalizedConsultCardCopy("ପ୍ରେମ", "ପ୍ରେମ ଓ ସମ୍ପର୍କ ଜ୍ୟୋତିଷୀ", "ସପ୍ତମ ଭାବ, ଶୁକ୍ର ଓ ବିବାହ ସମୟ"),
            LanguageCode.AS to LocalizedConsultCardCopy("প্ৰেম", "প্ৰেম আৰু সম্পৰ্ক জ্যোতিষী", "সপ্তম ভাৱ, শুক্ৰ আৰু বিবাহ সময়"),
            LanguageCode.UR to LocalizedConsultCardCopy("رومان", "محبت اور رشتوں کے ماہر", "ساتواں خانہ، زہرہ، شادی کا وقت اور ہم آہنگی"),
            LanguageCode.AR to LocalizedConsultCardCopy("العلاقات", "مستشار الحب والزواج", "تحليل البيت السابع والزهرة وتوقيت الارتباط")
        ),
        "career" to mapOf(
            LanguageCode.HI to LocalizedConsultCardCopy("करियर", "करियर व धन ज्योतिषी", "दशम भाव, धन योग, पदोन्नति व वित्त"),
            LanguageCode.HINGLISH to LocalizedConsultCardCopy("CAREER", "Career & Wealth Expert", "10th house, Dhana yoga aur job growth"),
            LanguageCode.BN to LocalizedConsultCardCopy("কর্মজীবন", "কর্ম ও সম্পদ জ্যোতিষী", "দশম ভাব, ধন যোগ ও আর্থিক উন্নতি"),
            LanguageCode.TA to LocalizedConsultCardCopy("தொழில்", "தொழில் & செல்வ ஜோதிடர்", "10-ஆம் பாவம், தன யோகம் & பதவி உயர்வு"),
            LanguageCode.TE to LocalizedConsultCardCopy("కెరీర్", "కెరీర్ & ధన జ్యోతిష్యుడు", "10వ భావం, ధన యోగాలు & ఉద్యోగ అభివృద్ధి"),
            LanguageCode.MR to LocalizedConsultCardCopy("करिअर", "करिअर व धन ज्योतिषी", "दशम स्थान, धन योग व आर्थिक प्रगती"),
            LanguageCode.GU to LocalizedConsultCardCopy("કારકિર્દી", "કારકિર્દી અને ધન જ્યોતિષી", "દશમ ભાવ, ધન યોગ અને નોકਰੀ-વ્યવસાય"),
            LanguageCode.KN to LocalizedConsultCardCopy("ವೃತ್ತಿ", "ವೃತ್ತಿ ಮತ್ತು ಧನ ಜ್ಯೋತಿಷಿ", "10ನೇ ಭಾವ, ಧನ ಯೋಗ ಮತ್ತು ಪ್ರಗತಿ"),
            LanguageCode.ML to LocalizedConsultCardCopy("തൊഴിൽ", "തൊഴിൽ-സാമ്പത്തിക ജ്യോതിഷി", "പത്താം ഭാവം, ധനയോഗം, സാമ്പത്തിക വളർച്ച"),
            LanguageCode.PA to LocalizedConsultCardCopy("ਕਰੀਅਰ", "ਕਰੀਅਰ ਅਤੇ ਦੌਲਤ ਜੋਤਸ਼ੀ", "ਦਸਵਾਂ ਭਾਵ, ਧਨ ਯੋਗ ਅਤੇ ਤਰੱਕੀ"),
            LanguageCode.OR to LocalizedConsultCardCopy("କ୍ୟାରିଅର", "କ୍ୟାରିଅର ଓ ଧନ ଜ୍ୟୋତିଷୀ", "ଦଶମ ଭାବ, ଧନ ଯୋଗ ଓ ଆର୍ଥିକ ଉନ୍ନতি"),
            LanguageCode.AS to LocalizedConsultCardCopy("কেৰিয়াৰ", "কেৰিয়াৰ আৰু ধন জ্যোতিষী", "দশম ভাৱ, ধন যোগ আৰু আৰ্থিক উন্নতি"),
            LanguageCode.UR to LocalizedConsultCardCopy("کیریئر", "کیریئر اور دولت کے ماہر", "دسواں خانہ، دھن یوگ اور مالی ترقی"),
            LanguageCode.AR to LocalizedConsultCardCopy("المهنة", "خبير العمل والثروة", "البيت العاشر ويوغا الوفرة والنمو المهني")
        ),
        "match" to mapOf(
            LanguageCode.HI to LocalizedConsultCardCopy("मिलान", "कुंडली मिलान व विवाह", "36-गुण अष्टकूट, मंगल व अनुकूलता"),
            LanguageCode.HINGLISH to LocalizedConsultCardCopy("MATCHING", "Kundli Milan & Shaadi", "36-Guna Ashtakoot, Manglik aur compatibility"),
            LanguageCode.BN to LocalizedConsultCardCopy("মিলন", "কুষ্ঠি মিলন ও বিবাহ", "৩৬-গুণ অষ্টকূট, মঙ্গল ও সামঞ্জস্য"),
            LanguageCode.TA to LocalizedConsultCardCopy("பொருத்தம்", "ஜாதகப் பொருத்தம்", "36 குண அஷ்டகூடம், செவ்வாய் & ஒற்றுமை"),
            LanguageCode.TE to LocalizedConsultCardCopy("పొంతన", "కుండలి మిలన్ & వివాహం", "36-గుణ అష్టకూట, కుజ & పొంతన"),
            LanguageCode.MR to LocalizedConsultCardCopy("जुळवणी", "कुंडली मिलन व विवाह", "३६-गुण अष्टकूट, मंगळ व सुसंगती"),
            LanguageCode.GU to LocalizedConsultCardCopy("મિલાન", "કુંડળી મિલાન અને લગ્ન", "૩૬-ગુણ અષ્ટકૂટ, માંગલિક અને સુસંગતતા"),
            LanguageCode.KN to LocalizedConsultCardCopy("ಹೊಂದಾಣಿಕೆ", "ಕುಂಡಲಿ ಮಿಲನ ಮತ್ತು ವಿವಾಹ", "36-ಗುಣ ಅಷ್ಟಕೂಟ, ಕುಜ ಮತ್ತು ಹೊಂದಾಣಿಕೆ"),
            LanguageCode.ML to LocalizedConsultCardCopy("പൊരുത്തം", "ജാതക പൊരുത്തം", "36 ഗുണ അഷ്ടകൂടം, ചൊവ്വ, ദാമ്പത്യ പൊരുത്തം"),
            LanguageCode.PA to LocalizedConsultCardCopy("ਮਿਲਾਣ", "ਕੁੰਡਲੀ ਮਿਲਾਣ ਅਤੇ ਵਿਆਹ", "36-ਗੁਣ ਅਸ਼ਟਕੂਟ, ਮਾਂਗਲਿਕ ਅਤੇ ਅਨੁਕੂਲਤਾ"),
            LanguageCode.OR to LocalizedConsultCardCopy("ମିଳନ", "କୁଣ୍ଡଳୀ ମିଳନ ଓ ବିବାହ", "୩୬-ଗୁଣ ଅଷ୍ଟକୂଟ, ମଙ୍ଗଳ ଓ ସାମଞ୍ଜସ୍ୟ"),
            LanguageCode.AS to LocalizedConsultCardCopy("মিলন", "কুণ্ডলী মিলন আৰু বিবাহ", "৩৬-গুণ অষ্টকূট, মঙ্গল আৰু সামঞ্জস্য"),
            LanguageCode.UR to LocalizedConsultCardCopy("میلان", "کنڈلی میلان اور شادی", "36 گن اشٹ کوٹ، مانگلک اور مطابقت"),
            LanguageCode.AR to LocalizedConsultCardCopy("التوافق", "توافق الخرائط والزواج", "حساب 36 غونا أشتاكوت والتوازن الفلكي")
        ),
        "remedy" to mapOf(
            LanguageCode.HI to LocalizedConsultCardCopy("उपाय", "दोष व उपाय विशेषज्ञ", "साढ़ेसाती, मांगलिक, रत्न, मंत्र व दान"),
            LanguageCode.HINGLISH to LocalizedConsultCardCopy("REMEDIES", "Dosha & Upay Specialist", "Sade Sati, Manglik, ratna, mantra aur daan"),
            LanguageCode.BN to LocalizedConsultCardCopy("প্রতিকার", "দোষ ও প্রতিকার বিশেষজ্ঞ", "সাড়েসাতি, মঙ্গল, রত্ন, মন্ত্র ও দান"),
            LanguageCode.TA to LocalizedConsultCardCopy("பரிகாரம்", "தோஷ & பரிகார நிபுணர்", "சாடே சாதி, செவ்வாய், ரத்தினம் & மந்திரம்"),
            LanguageCode.TE to LocalizedConsultCardCopy("పరిహారం", "దోష & పరిహార నిపుణుడు", "సాడేసాతి, కుజ, రత్నాలు, మంత్రాలు & దానం"),
            LanguageCode.MR to LocalizedConsultCardCopy("उपाय", "दोष व उपाय तज्ज्ञ", "साडेसाती, मंगळ, रत्ने, मंत्र व दान"),
            LanguageCode.GU to LocalizedConsultCardCopy("ઉપાય", "દોષ અને ઉપાય નિષ્ણાત", "સાડાસાતી, માંગલિક, રત્ન, મંત્ર અને દાન"),
            LanguageCode.KN to LocalizedConsultCardCopy("ಪರಿಹಾರ", "ದೋಷ ಮತ್ತು ಪರಿಹಾರ ತಜ್ಞ", "ಸಾಡೇಸಾತಿ, ಕುಜ, ರತ್ನ, ಮಂತ್ರ ಮತ್ತು ದಾನ"),
            LanguageCode.ML to LocalizedConsultCardCopy("പരിഹാരം", "ദോഷ-പരിഹാര വിദഗ്ധൻ", "ശനി, ചൊവ്വ, രത്നം, മന്ത്രം, ദാനം"),
            LanguageCode.PA to LocalizedConsultCardCopy("ਉਪਾਅ", "ਦੋਸ਼ ਅਤੇ ਉਪਾਅ ਮਾਹਿਰ", "ਸਾੜ੍ਹਸਤੀ, ਮਾਂਗਲਿਕ, ਰਤਨ, ਮੰਤਰ ਅਤੇ ਦਾਨ"),
            LanguageCode.OR to LocalizedConsultCardCopy("ପ୍ରତিকার", "ଦୋଷ ଓ ପ୍ରତিকার ବିଶେଷଜ୍ଞ", "ସାଢ଼େସାତୀ, ମଙ୍ଗଳ, ରତ୍ନ, ମନ୍ତ୍ର ଓ ଦାନ"),
            LanguageCode.AS to LocalizedConsultCardCopy("প্ৰতিকাৰ", "দোষ আৰু প্ৰতিকাৰ বিশেষজ্ঞ", "সাৰেসাতী, মঙ্গল, ৰত্ন, মন্ত্ৰ আৰু দান"),
            LanguageCode.UR to LocalizedConsultCardCopy("تدابیر", "دوش اور تدابیر کے ماہر", "ساڑھ ستی، مانگلک، جواہرات، منتر اور صدقہ"),
            LanguageCode.AR to LocalizedConsultCardCopy("التوازن", "خبير العلاجات الفلكية", "توجيهات الأحجار والتأمل والعطاء للتوازن الكوكبي")
        )
    )

    fun consultCard(id: String, lang: LanguageCode): LocalizedConsultCardCopy? =
        consultMap[id]?.get(lang)

    private val slideMap: Map<String, Map<LanguageCode, LocalizedShowcaseCopy>> = mapOf(
        "matching" to mapOf(
            LanguageCode.HI to LocalizedShowcaseCopy("कुंडली मिलान", "कुंडली मिलान", "36-गुण मिलान व विवाह सिनैस्ट्री", "प्रामाणिक अष्टकूट 36-गुण स्कोर, मंगल दोष परिहार और रिलेशनशिप सिनैस्ट्री से वैवाहिक सामंजस्य जानें।", listOf("अष्टकूट 36-बिंदु तालिका", "मंगल व नाड़ी दोष जांच", "रिलेशनशिप सिनैस्ट्री"), "कुंडली मिलान करें", "36 गुण", "सटीकता"),
            LanguageCode.HINGLISH to LocalizedShowcaseCopy("Kundli Matching", "KUNDLI MATCHING", "36-Guna Milan & Marriage Synergy", "Ashtakoot 36-Guna scoring, Manglik cancellation aur Relationship Synastry ke saath vivah harmony dekhein.", listOf("Ashtakoot 36-Point Matrix", "Manglik & Nadi Check", "Relationship Synastry"), "Match Horoscopes Now", "36 Gunas", "ACCURACY"),
            LanguageCode.BN to LocalizedShowcaseCopy("কুষ্ঠি মিলন", "কুষ্ঠি মিলন", "৩৬-গুণ মিলন ও বিবাহ সিন্যাস্ট্রি", "প্রামাণিক অষ্টকূট ৩৬-গুণ গণনা, মঙ্গল পরিহার ও সিন্যাস্ট্রির মাধ্যমে দাম্পত্য সামঞ্জস্য যাচাই করুন।", listOf("অষ্টকূট ৩৬-পয়েন্ট ছক", "মঙ্গল ও নাড়ী দোষ পরীক্ষা", "সম্পর্ক সিন্যাস্ট্রি"), "কুষ্ঠি মিলান", "৩৬ গুণ", "নির্ভুলতা"),
            LanguageCode.TA to LocalizedShowcaseCopy("ஜாதகப் பொருத்தம்", "ஜாதகப் பொருத்தம்", "36-குண பொருத்தம் & உறவு ஆய்வு", "அஷ்டகூட 36-குண மதிப்பெண், செவ்வாய் நிவர்த்தி மற்றும் சினாஸ்ட்ரி மூலம் திருமண இணக்கத்தை அறியுங்கள்.", listOf("அஷ்டகூட 36-புள்ளி அட்டவணை", "செவ்வாய் & நாடி ஆய்வு", "உறவு சினாஸ்ட்ரி"), "பொருத்தம் பார்க்க", "36 குணங்கள்", "துல்லியம்"),
            LanguageCode.TE to LocalizedShowcaseCopy("కుండలి పొంతన", "కుండలి పొంతన", "36-గుణ మిలన్ & వివాహ పొంతన", "అష్టకూట 36-గుణ స్కోరు, కుజ దోష నివారణ మరియు సినాస్ట్రీ విశ్లేషణతో దాంపత్య పొంతన చూడండి.", listOf("అష్టకూట 36-పాయింట్లు", "కుజ & నాడీ పరిశీలన", "రిలేషన్‌షిప్ సినాస్ట్రీ"), "పొంతన చూడండి", "36 గుణాలు", "ఖచ్చితత్వం"),
            LanguageCode.MR to LocalizedShowcaseCopy("कुंडली मिलन", "कुंडली मिलन", "३६-गुण मिलन व विवाह सुसंगती", "अष्टकूट ३६-गुण, मंगळ परिहार आणि रिलेशनशिप सिनॅस्ट्रीद्वारे वैवाहिक सुसंवाद तपासा.", listOf("अष्टकूट ३६-गुण तक्ता", "मंगळ व नाडी तपासणी", "नातेसंबंध सिनॅस्ट्री"), "कुंडली जुळवा", "३६ गुण", "अचूकता"),
            LanguageCode.GU to LocalizedShowcaseCopy("કુંડળી મિલાન", "કુંડળી મિલાન", "૩૬-ગુણ મિલાન અને લગ્ન સિનેસ્ટ્રી", "અષ્ટકૂટ ૩૬-ગુણ, માંગલિક પરિહાર અને સિનેસ્ટ્રી સાથે વૈવાહિક સુમેળ જાણો.", listOf("અષ્ટકૂટ ૩૬-પોઇન્ટ", "માંગલિક અને નાડી તપાસ", "રિલેશનશિપ સિનેસ્ટ્રી"), "કુંડળી મિલાવો", "૩૬ ગુણ", "ચોકસાઈ"),
            LanguageCode.KN to LocalizedShowcaseCopy("ಕುಂಡಲಿ ಹೊಂದಾಣಿಕೆ", "ಕುಂಡಲಿ ಮಿಲನ", "36-ಗುಣ ಮಿಲನ ಮತ್ತು ವಿವಾಹ ಸಿನಾಸ್ಟ್ರಿ", "ಅಷ್ಟಕೂಟ 36-ಗುಣ ಸ್ಕೋರ್, ಕುಜ ಪರಿಹಾರ ಮತ್ತು ಸಿನಾಸ್ಟ್ರಿ ಮೂಲಕ ದಾಂಪತ್ಯ ಹೊಂದಾಣಿಕೆ ನೋಡಿ.", listOf("ಅಷ್ಟಕೂಟ 36-ಬಿಂದು ಪಟ್ಟಿ", "ಕುಜ & ನಾಡಿ ಪರೀಕ್ಷೆ", "ಸಂಬಂಧ ಸಿನಾಸ್ಟ್ರಿ"), "ಹೊಂದಾಣಿಕೆ ನೋಡಿ", "36 ಗುಣ", "ನಿಖರತೆ"),
            LanguageCode.ML to LocalizedShowcaseCopy("ജാതക പൊരുത്തം", "ജാതക പൊരുത്തം", "36-ഗുണ പൊരുത്തവും സിനാസ്ട്രിയും", "അഷ്ടകൂട 36-ഗുണ കണക്കും ചൊവ്വാദോഷ പരിഹാരവും ബന്ധ വിശകലനവും പരിശോധിക്കുക.", listOf("അഷ്ടകൂട 36-പോയിന്റ് പട്ടിക", "ചൊവ്വ & നാഡി പരിശോധന", "ബന്ധ സിനാസ്ട്രി"), "പൊരുത്തം നോക്കുക", "36 ഗുണം", "കൃത്യത"),
            LanguageCode.PA to LocalizedShowcaseCopy("ਕੁੰਡਲੀ ਮਿਲਾਣ", "ਕੁੰਡਲੀ ਮਿਲਾਣ", "36-ਗੁਣ ਮਿਲਾਣ ਅਤੇ ਵਿਆਹ ਸੂਝ", "ਅਸ਼ਟਕੂਟ 36-ਗੁਣ, ਮਾਂਗਲਿਕ ਰੱਦ ਨਿਯਮ ਅਤੇ ਸਿਨੈਸਟ੍ਰੀ ਨਾਲ ਵਿਆਹੁਤਾ ਮੇਲ ਦੇਖੋ।", listOf("ਅਸ਼ਟਕੂਟ 36-ਅੰਕ", "ਮਾਂਗਲਿਕ ਅਤੇ ਨਾੜੀ ਜਾਂਚ", "ਰਿਲੇਸ਼ਨਸ਼ਿਪ ਸਿਨੈਸਟ੍ਰੀ"), "ਕੁੰਡਲੀ ਮਿਲਾਓ", "36 ਗੁਣ", "ਸਟੀਕਤਾ"),
            LanguageCode.OR to LocalizedShowcaseCopy("କୁଣ୍ଡଳୀ ମିଳନ", "କୁଣ୍ଡଳୀ ମିଳନ", "୩୬-ଗୁଣ ମିଳନ ଓ ବିବାହ ସିନେଷ୍ଟ୍ରୀ", "ଅଷ୍ଟକୂଟ ୩୬-ଗୁଣ, ମଙ୍ଗଳ ପରିହାର ଓ ସିନେଷ୍ଟ୍ରୀ ଦ୍ୱାରା ବିବାହ ସାମଞ୍ଜସ୍ୟ ଦେଖନ୍ତୁ।", listOf("ଅଷ୍ଟକୂଟ ୩୬-ବିନ୍ଦୁ", "ମଙ୍ଗଳ ଓ ନାଡ଼ୀ ଯାଞ୍ଚ", "ସମ୍ପର୍କ ସିନେଷ୍ଟ୍ରୀ"), "କୁଣ୍ଡଳୀ ମିଳାନ୍ତୁ", "୩୬ ଗୁଣ", "ସଠିକତା"),
            LanguageCode.AS to LocalizedShowcaseCopy("কুণ্ডলী মিলন", "কুণ্ডলী মিলন", "৩৬-গুণ মিলন আৰু বিবাহ ছিনেষ্ট্ৰি", "অষ্টকূট ৩৬-গুণ, মঙ্গল পৰিহাৰ আৰু ছিনেষ্ট্ৰিৰ জৰিয়তে বৈবাহিক সামঞ্জস্য চাওক।", listOf("অষ্টকূট ৩৬-পইণ্ট", "মঙ্গল ও নাড়ী পৰীক্ষা", "সম্পৰ্ক ছিনেষ্ট্ৰি"), "কুণ্ডলী মিলাওক", "৩৬ গুণ", "সঠিকতা"),
            LanguageCode.UR to LocalizedShowcaseCopy("کنڈلی میلان", "کنڈلی میلان", "36 گن میلان اور ازدواجی ہم آہنگی", "اشٹ کوٹ 36 گن اسکور، مانگلک کی جانچ اور رشتہ سناسٹری کے ساتھ مطابقت دیکھیں۔", listOf("اشٹ کوٹ 36 پوائنٹس", "مانگلک اور ناڑی جانچ", "رشتہ سناسٹری"), "میلان دیکھیں", "36 گن", "درستگی"),
            LanguageCode.AR to LocalizedShowcaseCopy("توافق الخرائط", "توافق الخرائط", "توافق 36 غونا والتناغم الزوجي", "قيّم التناغم الزوجي عبر مصفوفة أشتاكوت من 36 نقطة وتحليل التوافق الفلكي.", listOf("مصفوفة 36 نقطة", "فحص مانجليك ونادي", "تحليل التناغم العاطفي"), "تحقق من التوافق", "36 نقطة", "دقة فلكية")
        ),
        "ai" to mapOf(
            LanguageCode.HI to LocalizedShowcaseCopy("AI वैदिक सलाहकार", "24/7 ज्योतिष AI", "अपने व्यक्तिगत वैदिक AI से कुछ भी पूछें", "अपने लग्न, चंद्र नक्षत्र और सक्रिय महादशा के आधार पर 15 भाषाओं में तुरंत सटीक उत्तर प्राप्त करें।", listOf("5 विशेषज्ञ व्यक्तित्व", "दशा-आधारित उत्तर", "15 भाषाओं का समर्थन"), "AI परामर्श शुरू करें", "24/7 लाइव", "तुरंत ज्योतिष"),
            LanguageCode.HINGLISH to LocalizedShowcaseCopy("AI Vedic Advisor", "24/7 JYOTISH AI", "Apne Personal Vedic AI se kuch bhi poochhein", "Apne Lagna, Moon Nakshatra aur active Mahadasha par aadharit turant jawab 15 languages mein paayein.", listOf("5 Specialist Personas", "Live Dasha Answers", "15 Languages"), "Start AI Chat", "24/7 Live", "INSTANT JYOTISH"),
            LanguageCode.BN to LocalizedShowcaseCopy("AI বৈদিক উপদেষ্টা", "২৪/৭ জ্যোতিষ AI", "আপনার ব্যক্তিগত বৈদিক AI-কে যা খুশি জিজ্ঞাসা করুন", "লগ্ন, নক্ষত্র ও বর্তমান দশা অনুযায়ী ১৫টি ভাষায় তাৎক্ষণিক উত্তর পান।", listOf("৫ বিশেষজ্ঞ চরিত্র", "দশা-ভিত্তিক উত্তর", "১৫টি ভাষা"), "AI চ্যাট শুরু করুন", "২৪/৭ লাইভ", "তাৎক্ষণিক"),
            LanguageCode.TA to LocalizedShowcaseCopy("AI வேத ஆலோசகர்", "24/7 ஜோதிட AI", "உங்கள் தனிப்பட்ட வேத AI-யிடம் எதையும் கேளுங்கள்", "லக்னம், நட்சத்திரம் மற்றும் தசைக்கேற்ப 15 மொழிகளில் உடனடி பதில் பெறுங்கள்.", listOf("5 நிபுணர் ஆளுமைகள்", "தசை அடிப்படையிலான பதில்", "15 மொழிகள்"), "AI உரையாடல் தொடங்கு", "24/7 நேரடி", "உடனடி"),
            LanguageCode.TE to LocalizedShowcaseCopy("AI వేద సలహాదారు", "24/7 జ్యోతిష AI", "మీ వ్యక్తిగత వేద AIని ఏదైనా అడగండి", "లగ్నం, నక్షత్రం మరియు దశ ఆధారంగా 15 భాషల్లో తక్షణ సమాధానాలు పొందండి.", listOf("5 నిపుణుల శైలులు", "దశ ఆధారిత జవాబులు", "15 భాషలు"), "AI చాట్ ప్రారంభించండి", "24/7 లైవ్", "తక్షణ జ్యోతిషం"),
            LanguageCode.MR to LocalizedShowcaseCopy("AI वैदिक सल्लागार", "२४/७ ज्योतिष AI", "तुमच्या वैयक्तिक वैदिक AI ला काहीही विचारा", "लग्न, चंद्र नक्षत्र आणि महादशेनुसार १५ भाषांमध्ये त्वरित उत्तरे मिळवा.", listOf("५ तज्ज्ञ व्यक्तिमत्त्वे", "दशा-आधारित उत्तरे", "१५ भाषा"), "AI सल्ला सुरू करा", "२४/७ लाइव्ह", "तात्काळ"),
            LanguageCode.GU to LocalizedShowcaseCopy("AI વૈદિક સલાહકાર", "૨૪/૭ જ્યોતિષ AI", "તમારા પર્સનલ વૈદિક AI ને કંઈપણ પૂછો", "લગ્ન, ચંદ્ર નક્ષત્ર અને મહાદશા મુજબ ૧૫ ભાષાઓમાં ત્વરિત જવાબ મેળવો.", listOf("૫ નિષ્ણાત", "દશા મુજબ જવાબ", "૧૫ ભાષાઓ"), "AI ચેટ શરૂ કરો", "૨૪/૭ લાઇવ", "ત્વરિત"),
            LanguageCode.KN to LocalizedShowcaseCopy("AI ವೇದ ಸಲಹೆಗಾರ", "24/7 ಜ್ಯೋತಿಷ್ಯ AI", "ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ವೇದ AI ಗೆ ಏನು ಬೇಕಾದರೂ ಕೇಳಿ", "ಲಗ್ನ, ನಕ್ಷತ್ರ ಮತ್ತು ದಶೆ ಆಧಾರದಲ್ಲಿ 15 ಭಾಷೆಗಳಲ್ಲಿ ತಕ್ಷಣ ಉತ್ತರ ಪಡೆಯಿರಿ.", listOf("5 ತಜ್ಞ ಶೈಲಿಗಳು", "ದಶಾ ಆಧಾರಿತ ಉತ್ತರ", "15 ಭಾಷೆಗಳು"), "AI ಚಾಟ್ ಆರಂಭಿಸಿ", "24/7 ಲೈವ್", "ತಕ್ಷಣ"),
            LanguageCode.ML to LocalizedShowcaseCopy("AI വേദ ഉപദേശകൻ", "24/7 ജ്യോതിഷ AI", "നിങ്ങളുടെ വ്യക്തിഗത AI ജ്യോതിഷിയോട് ചോദിക്കൂ", "ലഗ്നവും ദശയും അടിസ്ഥാനമാക്കി 15 ഭാഷകളിൽ ഉടനടി മറുപടി നേടൂ.", listOf("5 വിദഗ്ധർ", "ദശാധിഷ്ഠിത ഉത്തരം", "15 ഭാഷകൾ"), "AI ചാറ്റ് തുടങ്ങുക", "24/7 ലൈവ്", "ഉടനടി"),
            LanguageCode.PA to LocalizedShowcaseCopy("AI ਵੈਦਿਕ ਸਲਾਹਕਾਰ", "24/7 ਜੋਤਿਸ਼ AI", "ਆਪਣੇ ਨਿੱਜੀ ਵੈਦਿਕ AI ਨੂੰ ਕੁਝ ਵੀ ਪੁੱਛੋ", "ਲਗਨ, ਨਕਸ਼ੱਤਰ ਅਤੇ ਦਸ਼ਾ ਅਨੁਸਾਰ 15 ਭਾਸ਼ਾਵਾਂ ਵਿੱਚ ਤੁਰੰਤ ਜਵਾਬ ਲਓ।", listOf("5 ਮਾਹਿਰ ਸ਼ਖਸੀਅਤਾਂ", "ਦਸ਼ਾ ਅਧਾਰਤ ਜਵਾਬ", "15 ਭਾਸ਼ਾਵਾਂ"), "AI ਚੈਟ ਸ਼ੁਰੂ ਕਰੋ", "24/7 ਲਾਈਵ", "ਤੁਰੰਤ"),
            LanguageCode.OR to LocalizedShowcaseCopy("AI ବୈଦିକ ପରାମର୍ଶଦାତା", "୨୪/୭ ଜ୍ୟୋতিଷ AI", "ଆପଣଙ୍କ ବ୍ୟକ୍ତିଗତ ବୈଦିକ AI କୁ କିଛି ବି ପଚାରନ୍ତୁ", "ଲଗ୍ନ, ନକ୍ଷତ୍ର ଓ ଦଶା ଅନୁସାରେ ୧୫ଟି ଭାଷାରେ ତୁରନ୍ତ ଉତ୍ତର ପାଆନ୍ତୁ।", listOf("୫ ବିଶେଷଜ୍ଞ", "ଦଶା ଭିତ୍ତିକ ଉତ୍ତର", "୧୫ ଭାଷା"), "AI ଚାଟ୍ ଆରମ୍ଭ କରନ୍ତୁ", "୨୪/୭ ଲାଇଭ୍", "ତୁରନ୍ତ"),
            LanguageCode.AS to LocalizedShowcaseCopy("AI বৈদিক উপদেষ্টা", "২৪/৭ জ্যোতিষ AI", "আপোনাৰ ব্যক্তিগত বৈদিক AI-ক যিকোনো প্ৰশ্ন সোধক", "লগ্ন, নক্ষত্ৰ আৰু দশা অনুসৰি ১৫ টা ভাষাত তাৎক্ষণিক উত্তৰ পাওক।", listOf("৫ বিশেষজ্ঞ", "দশা-ভিত্তিক উত্তৰ", "১৫ ভাষা"), "AI চাট আৰম্ভ কৰক", "২৪/৭ লাইভ", "তাৎক্ষণিক"),
            LanguageCode.UR to LocalizedShowcaseCopy("AI ویدک مشیر", "24/7 جیوتش AI", "اپنے ذاتی AI نجومی سے کچھ بھی پوچھیں", "لگن، نکشتر اور دشا کی بنیاد پر 15 زبانوں میں فوری جواب پائیں۔", listOf("5 ماہر شخصیات", "دشا پر مبنی جوابات", "15 زبانیں"), "AI چیٹ شروع کریں", "24/7 لائیو", "فوری رہنمائی"),
            LanguageCode.AR to LocalizedShowcaseCopy("المستشار الفلكي الذكي", "ذكاء فلكي 24/7", "اسأل منجمك الشخصي الذكي في أي وقت", "إجابات فورية مرتبطة بطالعك ومنزلتك القمرية ودورة الداشا بـ 15 لغة.", listOf("5 تخصصات فلكية", "إجابات مرتبطة بالخريطة", "15 لغة"), "ابدأ المحادثة الذكية", "24/7 مباشر", "إرشاد فوري")
        )
    )

    fun slideCopy(id: String, lang: LanguageCode): LocalizedShowcaseCopy? {
        if (lang == LanguageCode.EN) return null
        val explicit = slideMap[id]?.get(lang)
        if (explicit != null) return explicit
        return when (id) {
            "panchang" -> LocalizedShowcaseCopy(
                tabLabel = AppI18n.t(lang, "nav.panchang"),
                badge = AppI18n.t(lang, "nav.panchang"),
                title = AppI18n.t(lang, "panchang.title"),
                description = AppI18n.t(lang, "panchang.subtitle"),
                highlights = listOf(AppI18n.t(lang, "panchang.rahu_kaal"), AppI18n.t(lang, "panchang.choghadiya"), AppI18n.t(lang, "panchang.hora")),
                ctaLabel = AppI18n.t(lang, "nav.panchang"),
                metricValue = "5",
                metricSub = AppI18n.t(lang, "panchang.complete_daily")
            )
            "reports" -> LocalizedShowcaseCopy(
                tabLabel = AppI18n.t(lang, "nav.reports"),
                badge = AppI18n.t(lang, "reports.all_10"),
                title = AppI18n.t(lang, "reports.title"),
                description = AppI18n.t(lang, "reports.subtitle"),
                highlights = listOf(AppI18n.t(lang, "reports.all_10"), AppI18n.t(lang, "charts.tab_dasha"), AppI18n.t(lang, "reports.export_pdf")),
                ctaLabel = AppI18n.t(lang, "reports.generate_view"),
                metricValue = "10",
                metricSub = AppI18n.t(lang, "reports.export_pdf")
            )
            "charts" -> LocalizedShowcaseCopy(
                tabLabel = AppI18n.t(lang, "nav.charts"),
                badge = AppI18n.t(lang, "charts.vedic_sidereal"),
                title = AppI18n.t(lang, "charts.title"),
                description = AppI18n.t(lang, "charts.ayanamsa_lahiri"),
                highlights = listOf("${AppI18n.t(lang, "charts.north")} / ${AppI18n.t(lang, "charts.south")}", AppI18n.t(lang, "charts.tab_d9"), AppI18n.t(lang, "charts.tab_ashtakavarga")),
                ctaLabel = AppI18n.t(lang, "home.explore_birth_chart"),
                metricValue = "16",
                metricSub = AppI18n.t(lang, "charts.vedic_sidereal")
            )
            else -> null
        }
    }

    fun horoscopeTexts(sign: ZodiacSignData, timeframe: String, lang: LanguageCode): LocalizedHoroscopeTexts? {
        if (lang == LanguageCode.EN) return null
        val signLoc = sign.localizedName(lang)
        val lordLoc = sign.localizedLord(lang)
        val elemLoc = sign.localizedElement(lang)
        val tfLabel = when (timeframe) {
            "Today" -> AppI18n.t(lang, "home.timeframe_today")
            "Weekly" -> AppI18n.t(lang, "home.timeframe_weekly")
            else -> AppI18n.t(lang, "home.timeframe_monthly")
        }
        val windowStr = "${LocaleUtils.formatTime("10:15", lang)} – ${LocaleUtils.formatTime("12:45", lang)}"
        return when (lang) {
            LanguageCode.HI -> LocalizedHoroscopeTexts(
                summary = "$tfLabel के लिए $signLoc ($elemLoc तत्व) का चंद्र गोचर स्वामी ग्रह $lordLoc के साथ शुभ तालमेल बना रहा है, जिससे स्पष्टता और निर्णायक प्रगति मिलेगी।",
                love = "सप्तम भाव में सौम्य दृष्टि से संवाद मधुर रहेगा और पारिवारिक सामंजस्य बढ़ेगा।",
                career = "$lordLoc के प्रभाव से नेतृत्व क्षमता निखरेगी; महत्वपूर्ण कार्य शुभ मुहूर्त में करें।",
                finance = "आय और व्यय में संतुलन रहेगा; दीर्घकालिक बचत पर ध्यान देना लाभकारी रहेगा।",
                health = "तात्त्विक संतुलन और नियमित प्राणायाम से ऊर्जा व मानसिक शांति बनी रहेगी।",
                luckyWindow = windowStr
            )
            LanguageCode.HINGLISH -> LocalizedHoroscopeTexts(
                summary = "$tfLabel ke liye $signLoc ($elemLoc) par $lordLoc ki shubh drishti hai, jo clarity aur positive momentum dega.",
                love = "Rishton mein samajh aur emotional warmth badhegi; khulkar baat karein.",
                career = "Kaam mein focus aur recognition milegi; zaroori meetings shubh time mein rakhein.",
                finance = "Paison ka flow steady rahega; impulsive kharche se bachein.",
                health = "Halki exercise aur meditation se energy high rahegi.",
                luckyWindow = windowStr
            )
            LanguageCode.BN -> LocalizedHoroscopeTexts(
                summary = "$tfLabel সময়ে $signLoc রাশির ($elemLoc তত্ত্ব) অধিপতি $lordLoc শুভ প্রভাব দিচ্ছে, যা স্বচ্ছতা ও উন্নতি আনবে।",
                love = "সম্পর্কে আন্তরিকতা ও পারস্পরিক বোঝাপড়া বৃদ্ধি পাবে।",
                career = "কর্মক্ষেত্রে নতুন সুযোগ ও দায়িত্বশীল সাফল্য আসবে।",
                finance = "আর্থিক ভারসাম্য বজায় থাকবে এবং সঞ্চয়ের সুযোগ তৈরি হবে।",
                health = "পর্যাপ্ত বিশ্রাম ও প্রাণায়ামে মন ও শরীর সতেজ থাকবে।",
                luckyWindow = windowStr
            )
            LanguageCode.TA -> LocalizedHoroscopeTexts(
                summary = "$tfLabel காலத்தில் $signLoc ராசிக்கு அதிபதி $lordLoc நல்லிணக்கத்தைத் தந்து தெளிவான முன்னேற்றத்தை அருள்வார்.",
                love = "உறவுகளில் அன்பும் பரஸ்பர புரிதலும் மேம்படும்.",
                career = "தொழிலில் சீரான வளர்ச்சியும் புதிய அங்கீகாரமும் கிடைக்கும்.",
                finance = "நிதி நிலைமை சீராக இருக்கும்; திட்டமிட்ட சேமிப்பு நன்மை தரும்.",
                health = "யோகா மற்றும் அமைதியான ஓய்வு உடல் நலத்தைக் காக்கும்.",
                luckyWindow = windowStr
            )
            LanguageCode.TE -> LocalizedHoroscopeTexts(
                summary = "$tfLabel లో $signLoc రాశికి అధిపతి $lordLoc శుభ బలాన్ని అందించి స్పష్టమైన పురోగతిని ఇస్తుంది.",
                love = "బంధాలలో ఆప్యాయత మరియు పరస్పర అవగాహన పెరుగుతాయి.",
                career = "వృత్తిపరంగా మంచి అవకాశాలు మరియు గుర్తింపు లభిస్తాయి.",
                finance = "ఆర్థిక స్థిరత్వం కొనసాగుతుంది; ఆలోచించి పెట్టుబడి పెట్టండి.",
                health = "సరైన విశ్రాంతి మరియు ధ్యానం ద్వారా ఉత్సాహం పెరుగుతుంది.",
                luckyWindow = windowStr
            )
            LanguageCode.MR -> LocalizedHoroscopeTexts(
                summary = "$tfLabel साठी $signLoc राशीच्या स्वामी $lordLoc च्या शुभ योगामुळे स्पष्टता आणि सकारात्मक प्रगती लाभेल.",
                love = "नातेसंबंधात संवाद व सौहार्द वाढेल.",
                career = "कामात एकाग्रता आणि वरिष्ठांकडून कौतुक लाभेल.",
                finance = "आर्थिक नियोजन स्थिर राहील; अनावश्यक खर्च टाळा.",
                health = "योग व प्राणायामामुळे शारीरिक व मानसिक ऊर्जा उत्तम राहील.",
                luckyWindow = windowStr
            )
            LanguageCode.GU -> LocalizedHoroscopeTexts(
                summary = "$tfLabel દરમિયાન $signLoc રાશિ પર સ્વામી $lordLoc ની શુભ કૃપા રહેશે, જેનાથી સ્પષ્ટતા અને પ્રગતિ થશે.",
                love = "સંબંધોમાં પ્રેમ અને સુમેળ વધશે.",
                career = "કારકિર્દીમાં સકારાત્મક તકો અને સફળતા મળશે.",
                finance = "નાણાકીય સ્થિતિ સંતુલિત રહેશે અને બચત વધશે.",
                health = "ધ્યાન અને સંતુલિત આહારથી સ્વાસ્થ્ય ઉત્તમ રહેશે.",
                luckyWindow = windowStr
            )
            LanguageCode.KN -> LocalizedHoroscopeTexts(
                summary = "$tfLabel ಅವಧಿಯಲ್ಲಿ $signLoc ರಾಶಿಗೆ ಅಧಿಪತಿ $lordLoc ಶುಭ ಬಲ ನೀಡಲಿದ್ದು, ಸ್ಪಷ್ಟತೆ ಮತ್ತು ಪ್ರಗತಿ ದೊರೆಯಲಿದೆ.",
                love = "ಸಂಬಂಧಗಳಲ್ಲಿ ವಿಶ್ವಾಸ ಮತ್ತು ಪ್ರೀತಿ ಹೆಚ್ಚಾಗುತ್ತದೆ.",
                career = "ವೃತ್ತಿಯಲ್ಲಿ ಹೊಸ ಅವಕಾಶಗಳು ಮತ್ತು ಯಶಸ್ಸು ಸಿಗುತ್ತದೆ.",
                finance = "ಆರ್ಥಿಕ ಸ್ಥಿತಿ ಸ್ಥಿರವಾಗಿರುತ್ತದೆ; ಹೂಡಿಕೆಗೆ ಉತ್ತಮ ಸಮಯ.",
                health = "ಧ್ಯಾನ ಮತ್ತು ವಿಶ್ರಾಂತಿಯಿಂದ ಆರೋಗ್ಯ ಉತ್ತಮವಾಗಿರುತ್ತದೆ.",
                luckyWindow = windowStr
            )
            LanguageCode.ML -> LocalizedHoroscopeTexts(
                summary = "$tfLabel കാലയളവിൽ $signLoc രാശിക്ക് അധിപനായ $lordLoc ശുഭഫലങ്ങളും വ്യക്തതയും നൽകുന്നു.",
                love = "ബന്ധങ്ങളിൽ സ്നേഹവും പരസ്പര ധാരണയും വർദ്ധിക്കും.",
                career = "തൊഴിൽ മേഖലയിൽ മികച്ച അവസരങ്ങളും അംഗീകാരവും ലഭിക്കും.",
                finance = "സാമ്പത്തിക നില ഭദ്രമായിരിക്കും; മിതവ്യയം പാലിക്കുക.",
                health = "വിശ്രമവും യോഗയും ഉന്മേഷവും സമാധാനവും നൽകും.",
                luckyWindow = windowStr
            )
            LanguageCode.PA -> LocalizedHoroscopeTexts(
                summary = "$tfLabel ਦੌਰਾਨ $signLoc ਰਾਸ਼ੀ 'ਤੇ ਸੁਆਮੀ $lordLoc ਦੀ ਸ਼ੁਭ ਕਿਰਪਾ ਨਾਲ ਸਪਸ਼ਟਤਾ ਅਤੇ ਤਰੱਕੀ ਮਿਲੇਗੀ।",
                love = "ਰਿਸ਼ਤਿਆਂ ਵਿੱਚ ਪਿਆਰ ਅਤੇ ਆਪਸੀ ਸਮਝ ਵਧੇਗੀ।",
                career = "ਕੰਮਕਾਜ ਵਿੱਚ ਚੰਗੇ ਮੌਕੇ ਅਤੇ ਸਫਲਤਾ ਪ੍ਰਾਪਤ ਹੋਵੇਗੀ।",
                finance = "ਵਿੱਤੀ ਹਾਲਤ ਸੰਤੁਲਿਤ ਰਹੇਗੀ; ਬੇਲੋੜੇ ਖਰਚੇ ਤੋਂ ਬਚੋ।",
                health = "ਧਿਆਨ ਅਤੇ ਹਲਕੀ ਕਸਰਤ ਨਾਲ ਸਿਹਤ ਤੰਦਰੁਸਤ ਰਹੇਗੀ।",
                luckyWindow = windowStr
            )
            LanguageCode.OR -> LocalizedHoroscopeTexts(
                summary = "$tfLabel ସମୟରେ $signLoc ରାଶି ପାଇଁ ଅଧିପତି $lordLoc ଶୁଭ ଫଳ ଓ ସ୍ପଷ୍ଟତା ପ୍ରଦାନ କରିବେ।",
                love = "ସମ୍ପର୍କରେ ପ୍ରେମ ଓ ବୁଝାମଣା ବୃଦ୍ଧি ପାଇବ।",
                career = "କର୍ମକ୍ଷେତ୍ରରେ ନୂତନ ସୁଯୋଗ ଓ ସଫଳତା ମିଳିବ।",
                finance = "ଆର୍ଥିକ ସ୍ଥିତି ସ୍ଥିର ରହିବ; ସଞ୍ଚୟରେ ଧ୍ୟାନ ଦିଅନ୍ତୁ।",
                health = "ପ୍ରାଣାୟାମ ଓ ବିଶ୍ରାମ ଦ୍ୱାରା ସ୍ୱାସ୍ଥ୍ୟ ଉତ୍ତମ ରହିବ।",
                luckyWindow = windowStr
            )
            LanguageCode.AS -> LocalizedHoroscopeTexts(
                summary = "$tfLabel সময়ত $signLoc ৰাশিৰ অধিপতি $lordLoc-ৰ শুভ প্ৰভাৱত স্পষ্টতা আৰু উন্নতি লাভ কৰিব।",
                love = "সম্পৰ্কত মৰম আৰু পাৰস্পৰিক বুজাপৰা বাঢ়িব।",
                career = "কৰ্মক্ষেত্ৰত নতুন সুযোগ আৰু স্বীকৃতি লাভ কৰিব।",
                finance = "আৰ্থিক অৱস্থা সুস্থিৰ থাকিব; সঞ্চয়ৰ প্ৰতি মনোযোগ দিয়ক।",
                health = "প্ৰাণায়াম আৰু জিৰণিয়ে শৰীৰ আৰু মন সতেজ ৰাখিব।",
                luckyWindow = windowStr
            )
            LanguageCode.UR -> LocalizedHoroscopeTexts(
                summary = "$tfLabel کے لیے $signLoc برج پر حاکم سیارہ $lordLoc کا مبارک اثر وضاحت اور مثبت پیش رفت لائے گا۔",
                love = "تعلقات میں محبت اور باہمی ہم آہنگی بڑھے گی۔",
                career = "پیشہ ورانہ میدان میں نئے مواقع اور کامیابی ملے گی۔",
                finance = "مالی صورتحال متوازن رہے گی؛ سوچ سمجھ کر سرمایہ کاری کریں۔",
                health = "مراقبہ اور آرام سے جسمانی و ذہنی توانائی بحال رہے گی۔",
                luckyWindow = windowStr
            )
            LanguageCode.AR -> LocalizedHoroscopeTexts(
                summary = "خلال هذه الفترة ($tfLabel)، ينسجم العبور الفلكي مع برج $signLoc وحاكمه $lordLoc ليمنحك صفاءً واندفاعاً إيجابياً.",
                love = "تزداد المودة والتفاهم المتبادل في العلاقات العاطفية والعائلية.",
                career = "تركيز متزايد وفرص مهنية واعدة؛ استثمر الأوقات الميمونة للقرارات المهمة.",
                finance = "استقرار مالي متزن مع أفضلية للتخطيط طويل المدى.",
                health = "التأمل والتنفس المتوازن يعززان طاقتك الحيوية وهدوءك.",
                luckyWindow = windowStr
            )
            else -> null
        }
    }
}
