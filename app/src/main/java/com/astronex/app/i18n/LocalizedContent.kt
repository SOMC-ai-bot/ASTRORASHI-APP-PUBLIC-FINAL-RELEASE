package com.astronex.app.i18n

import com.astronex.app.model.AISpecialist
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NotificationItem

fun NotificationItem.localizedTitle(lang: LanguageCode): String = when (id) {
    "notif-1" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "आज चंद्रमा वृषभ राशि में प्रवेश कर रहे हैं"
        LanguageCode.HINGLISH -> "Aaj Moon Taurus mein pravesh kar raha hai"
        LanguageCode.BN -> "আজ চন্দ্র বৃষ রাশিতে প্রবেশ করছে"
        LanguageCode.TA -> "இன்று சந்திரன் ரிஷப ராசியில் நுழைகிறார்"
        LanguageCode.TE -> "నేడు చంద్రుడు వృషభ రాశిలోకి ప్రవేశిస్తున్నాడు"
        LanguageCode.MR -> "आज चंद्र वृषभ राशीत प्रवेश करत आहे"
        LanguageCode.GU -> "આજે ચંદ્ર વૃષભ રાશિમાં પ્રવેશ કરી રહ્યો છે"
        LanguageCode.KN -> "ಇಂದು ಚಂದ್ರ ವೃಷಭ ರಾಶಿಗೆ ಪ್ರವೇಶಿಸುತ್ತಿದ್ದಾನೆ"
        LanguageCode.ML -> "ഇന്ന് ചന്ദ്രൻ ഇടവം രാശിയിൽ പ്രവേശിക്കുന്നു"
        LanguageCode.PA -> "ਅੱਜ ਚੰਦਰਮਾ ਵ੍ਰਿਸ਼ਭ ਰਾਸ਼ੀ ਵਿੱਚ ਪ੍ਰਵੇਸ਼ ਕਰ ਰਿਹਾ ਹੈ"
        LanguageCode.OR -> "ଆଜି ଚନ୍ଦ୍ର ବୃଷ ରାଶିରେ ପ୍ରବେଶ କରୁଛନ୍ତି"
        LanguageCode.AS -> "আজি চন্দ্ৰ বৃষ ৰাশিত প্ৰৱেশ কৰিছে"
        LanguageCode.UR -> "آج چاند برج ثور میں داخل ہو رہا ہے"
        LanguageCode.AR -> "يدخل القمر برج الثور اليوم"
    }
    "notif-2" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "आपका दैनिक ब्रह्मांडीय संरेखण तैयार है"
        LanguageCode.HINGLISH -> "Aapka Daily Cosmic Alignment ready hai"
        LanguageCode.BN -> "আপনার দৈনিক মহাজাগতিক সারিবদ্ধতা প্রস্তুত"
        LanguageCode.TA -> "உங்கள் தினசரி பிரபஞ்ச சமநிலை தயாராக உள்ளது"
        LanguageCode.TE -> "మీ రోజువారీ విశ్వ సమతుల్యత సిద్ధంగా ఉంది"
        LanguageCode.MR -> "तुमचे दैनिक ब्रह्मांडीय संरेखन तयार आहे"
        LanguageCode.GU -> "તમારું દૈનિક બ્રહ્માંડીય સંતુલન તૈયાર છે"
        LanguageCode.KN -> "ನಿಮ್ಮ ದೈನಂದಿನ ಬ್ರಹ್ಮಾಂಡ ಸಮತೋಲನ ಸಿದ್ಧವಾಗಿದೆ"
        LanguageCode.ML -> "നിങ്ങളുടെ പ്രതിദിന പ്രപഞ്ച സന്തുലനം തയ്യാറാണ്"
        LanguageCode.PA -> "ਤੁਹਾਡਾ ਰੋਜ਼ਾਨਾ ਬ੍ਰਹਿਮੰਡੀ ਸੰਤੁਲਨ ਤਿਆਰ ਹੈ"
        LanguageCode.OR -> "ଆପଣଙ୍କ ଦୈନିକ ବ୍ରହ୍ମାଣ୍ଡୀୟ ସନ୍ତୁଳନ ପ୍ରସ୍ତୁତ"
        LanguageCode.AS -> "আপোনাৰ দৈনিক মহাজাগতিক ভাৰসাম্য সাজু হৈছে"
        LanguageCode.UR -> "آپ کا روزانہ کائناتی توازن تیار ہے"
        LanguageCode.AR -> "توازنك الكوني اليومي جاهز"
    }
    "notif-3" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "शुक्र और जन्म गुरु का शुभ त्रिकोण योग निकट है"
        LanguageCode.HINGLISH -> "Venus aur Natal Jupiter ka shubh yog ban raha hai"
        LanguageCode.BN -> "শুক্র ও জন্ম বৃহস্পতির শুভ ত্রিকোণ যোগ আসন্ন"
        LanguageCode.TA -> "சுக்கிரன் - குரு சுப திரிகோண பெயர்ச்சி நெருங்குகிறது"
        LanguageCode.TE -> "శుక్రుడు మరియు గురు శుభ త్రికోణ గోచారం సమీపిస్తోంది"
        LanguageCode.MR -> "शुक्र आणि जन्म गुरुचा शुभ त्रिकोण योग जवळ येत आहे"
        LanguageCode.GU -> "શુક્ર અને જન્મ ગુરુનો શુભ ત્રિકોણ યોગ નજીક છે"
        LanguageCode.KN -> "ಶುಕ್ರ ಮತ್ತು ಜನ್ಮ ಗುರುವಿನ ಶುಭ ತ್ರಿಕೋಣ ಯೋಗ ಸಮೀಪಿಸುತ್ತಿದೆ"
        LanguageCode.ML -> "ശുക്രനും ജന്മ വ്യാഴവും തമ്മിലുള്ള ശുഭ യോഗം അടുക്കുന്നു"
        LanguageCode.PA -> "ਸ਼ੁੱਕਰ ਅਤੇ ਜਨਮ ਗੁਰੂ ਦਾ ਸ਼ੁਭ ਤ੍ਰਿਕੋਣ ਯੋਗ ਨੇੜੇ ਹੈ"
        LanguageCode.OR -> "ଶୁକ୍ର ଓ ଜନ୍ମ ବୃହସ୍ପତିଙ୍କ ଶୁଭ ତ୍ରିକୋଣ ଯୋଗ ଆସୁଛି"
        LanguageCode.AS -> "শুক্ৰ আৰু জন্ম বৃহস্পতিৰ শুভ ত্ৰিকোণ যোগ ওচৰ চাপিছে"
        LanguageCode.UR -> "زہرہ اور مشتری کا مبارک تثلیث یوگ قریب آ رہا ہے"
        LanguageCode.AR -> "اقتراب اقتران الزهرة والمشتري الميمون"
    }
    else -> title
}

fun NotificationItem.localizedMessage(lang: LanguageCode): String = when (id) {
    "notif-1" -> when (lang) {
        LanguageCode.EN -> message
        LanguageCode.HI -> "48 घंटे की यह स्थिर अवधि वित्तीय योजना और मानसिक विश्राम के लिए अत्यंत शुभ है।"
        LanguageCode.HINGLISH -> "48 hours ka yeh stable window financial planning aur rest ke liye bahut shubh hai."
        LanguageCode.BN -> "৪৮ ঘণ্টার এই স্থিতিশীল সময় অর্থনৈতিক পরিকল্পনা ও বিশ্রামের জন্য শুভ।"
        LanguageCode.TA -> "இந்த 48 மணி நேர நிலைத்தன்மை நிதித் திட்டமிடலுக்கும் ஓய்விற்கும் உகந்தது."
        LanguageCode.TE -> "ఈ 48 గంటల సమయం ఆర్థిక ప్రణాళిక మరియు విశ్రాంతికి ఎంతో అనుకూలంగా ఉంటుంది."
        LanguageCode.MR -> "हा ४८ तासांचा स्थिर काळ आर्थिक नियोजन आणि विश्रांतीसाठी अत्यंत शुभ आहे."
        LanguageCode.GU -> "આ ૪૮ કલાકનો સ્થિર સમય નાણાકીય આયોજન અને આરામ માટે શુભ છે."
        LanguageCode.KN -> "ಈ 48 ಗಂಟೆಗಳ ಸ್ಥಿರ ಅವಧಿ ಹಣಕಾಸು ಯೋಜನೆ ಮತ್ತು ವಿಶ್ರಾಂತಿಗೆ ಶುಭವಾಗಿದೆ."
        LanguageCode.ML -> "ഈ 48 മണിക്കൂർ സാമ്പത്തിക ആസൂത്രണത്തിനും വിശ്രമത്തിനും വളരെ അനുകൂലമാണ്."
        LanguageCode.PA -> "ਇਹ 48 ਘੰਟਿਆਂ ਦਾ ਸਮਾਂ ਵਿੱਤੀ ਯੋਜਨਾਬੰਦੀ ਅਤੇ ਆਰਾਮ ਲਈ ਬਹੁਤ ਸ਼ੁਭ ਹੈ।"
        LanguageCode.OR -> "ଏହି ୪୮ ଘଣ୍ଟାର ସ୍ଥିର ସମୟ ଆର୍ଥିକ ଯୋଜନା ଓ ବିଶ୍ରାମ ପାଇଁ ଶୁଭ ଅଟେ।"
        LanguageCode.AS -> "এই ৪৮ ঘণ্টাৰ স্থিৰ সময় আৰ্থিক পৰিকল্পনা আৰু জিৰণিৰ বাবে অতি শুভ।"
        LanguageCode.UR -> "48 گھنٹوں کا یہ متوازن وقت مالی منصوبہ بندی اور آرام کے لیے نہایت موزوں ہے۔"
        LanguageCode.AR -> "فترة هادئة لمدة 48 ساعة مثالية للتخطيط المالي والراحة."
    }
    "notif-2" -> when (lang) {
        LanguageCode.EN -> message
        LanguageCode.HI -> "फोकस स्कोर: ${LocaleUtils.formatPercent(88, lang)} • शुभ मुहूर्त: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.HINGLISH -> "Focus Score: ${LocaleUtils.formatPercent(88, lang)} • Shubh Muhurat: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.BN -> "ফোকাস স্কোর: ${LocaleUtils.formatPercent(88, lang)} • শুভ সময়: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.TA -> "கவன மதிப்பெண்: ${LocaleUtils.formatPercent(88, lang)} • சுப நேரம்: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.TE -> "ఫోకస్ స్కోర్: ${LocaleUtils.formatPercent(88, lang)} • శుభ సమయం: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.MR -> "फोकस गुण: ${LocaleUtils.formatPercent(88, lang)} • शुभ मुहूर्त: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.GU -> "ફોકસ સ્કોર: ${LocaleUtils.formatPercent(88, lang)} • શુભ સમય: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.KN -> "ಗಮನ ಸ್ಕೋರ್: ${LocaleUtils.formatPercent(88, lang)} • ಶುಭ ಸಮಯ: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.ML -> "ഫോക്കസ് സ്കോർ: ${LocaleUtils.formatPercent(88, lang)} • ശുഭ സമയം: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.PA -> "ਫੋਕਸ ਸਕੋਰ: ${LocaleUtils.formatPercent(88, lang)} • ਸ਼ੁਭ ਸਮਾਂ: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.OR -> "ଫୋକସ୍ ସ୍କୋର୍: ${LocaleUtils.formatPercent(88, lang)} • ଶୁଭ ସମୟ: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.AS -> "ফ'কাছ স্ক'ৰ: ${LocaleUtils.formatPercent(88, lang)} • শুভ সময়: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.UR -> "فوکس اسکور: ${LocaleUtils.formatPercent(88, lang)} • مبارک وقت: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
        LanguageCode.AR -> "مؤشر التركيز: ${LocaleUtils.formatPercent(88, lang)} • الوقت الميمون: ${LocaleUtils.formatTime("10:30", lang)} – ${LocaleUtils.formatTime("13:15", lang)}"
    }
    "notif-3" -> when (lang) {
        LanguageCode.EN -> message
        LanguageCode.HI -> "आपके नवम और प्रथम भाव को सक्रिय करने वाला 5-दिवसीय शुभ गोचर।"
        LanguageCode.HINGLISH -> "Aapke 9th aur 1st house ko activate karne wala 5-din ka shubh transit."
        LanguageCode.BN -> "আপনার নবম ও প্রথম ভাবকে সক্রিয়কারী ৫ দিনের শুভ গোচর।"
        LanguageCode.TA -> "உங்கள் 9 மற்றும் 1-ஆம் பாவங்களை செயல்படுத்தும் 5 நாள் சுப பெயர்ச்சி."
        LanguageCode.TE -> "మీ 9వ మరియు 1వ భావాలను సక్రియం చేసే 5 రోజుల శుభ గోచారం."
        LanguageCode.MR -> "तुमच्या नवम आणि प्रथम स्थानाला बळ देणारे ५ दिवसांचे शुभ गोचर."
        LanguageCode.GU -> "તમારા નવમા અને પ્રથમ ભાવને સક્રિય કરતું ૫ દિવસનું શુભ ગોચર."
        LanguageCode.KN -> "ನಿಮ್ಮ 9ನೇ ಮತ್ತು 1ನೇ ಭಾವವನ್ನು ಸಕ್ರಿಯಗೊಳಿಸುವ 5 ದಿನಗಳ ಶುಭ ಗೋಚಾರ."
        LanguageCode.ML -> "നിങ്ങളുടെ 9-ഉം 1-ഉം ഭാവങ്ങളെ ശക്തിപ്പെടുത്തുന്ന 5 ദിവസത്തെ ശുഭ ഗോചരം."
        LanguageCode.PA -> "ਤੁਹਾਡੇ ਨੌਵੇਂ ਅਤੇ ਪਹਿਲੇ ਭਾਵ ਨੂੰ ਸਰਗਰਮ ਕਰਨ ਵਾਲਾ 5 ਦਿਨਾਂ ਦਾ ਸ਼ੁਭ ਗੋਚਰ।"
        LanguageCode.OR -> "ଆପଣଙ୍କ ନବମ ଓ ପ୍ରଥମ ଭାବକୁ ସକ୍ରିୟ କରୁଥିବା ୫ ଦିନିଆ ଶୁଭ ଗୋଚର।"
        LanguageCode.AS -> "আপোনাৰ নৱম আৰু প্ৰথম ভাৱ সক্ৰিয় কৰা ৫ দিনীয়া শুভ গোচৰ।"
        LanguageCode.UR -> "آپ کے نویں اور پہلے خانے کو فعال کرنے والا 5 روزہ مبارک گوچر۔"
        LanguageCode.AR -> "عبور متناغم لمدة 5 أيام ينشّط البيتين التاسع والأول في خريطتك."
    }
    else -> message
}

fun NotificationItem.localizedTime(lang: LanguageCode): String = when (lang) {
    LanguageCode.EN -> time
    LanguageCode.HI -> when (time) {
        "20m ago" -> "20 मिनट पहले"
        "2h ago" -> "2 घंटे पहले"
        else -> "1 दिन पहले"
    }
    LanguageCode.HINGLISH -> when (time) {
        "20m ago" -> "20 min pehle"
        "2h ago" -> "2 ghante pehle"
        else -> "1 din pehle"
    }
    LanguageCode.BN -> when (time) {
        "20m ago" -> "২০ মিনিট আগে"
        "2h ago" -> "২ ঘণ্টা আগে"
        else -> "১ দিন আগে"
    }
    LanguageCode.TA -> when (time) {
        "20m ago" -> "20 நிமிடம் முன்"
        "2h ago" -> "2 மணி முன்"
        else -> "1 நாள் முன்"
    }
    LanguageCode.TE -> when (time) {
        "20m ago" -> "20 నిమిషాల క్రితం"
        "2h ago" -> "2 గంటల క్రితం"
        else -> "1 రోజు క్రితం"
    }
    LanguageCode.MR -> when (time) {
        "20m ago" -> "२० मिनिटांपूर्वी"
        "2h ago" -> "२ तासांपूर्वी"
        else -> "१ दिवसापूर्वी"
    }
    LanguageCode.GU -> when (time) {
        "20m ago" -> "૨૦ મિનિટ પહેલાં"
        "2h ago" -> "૨ કલાક પહેલાં"
        else -> "૧ દિવસ પહેલાં"
    }
    LanguageCode.KN -> when (time) {
        "20m ago" -> "20 ನಿಮಿಷಗಳ ಹಿಂದೆ"
        "2h ago" -> "2 ಗಂಟೆಗಳ ಹಿಂದೆ"
        else -> "1 ದಿನದ ಹಿಂದೆ"
    }
    LanguageCode.ML -> when (time) {
        "20m ago" -> "20 മിനിറ്റ് മുൻപ്"
        "2h ago" -> "2 മണിക്കൂർ മുൻപ്"
        else -> "1 ദിവസം മുൻപ്"
    }
    LanguageCode.PA -> when (time) {
        "20m ago" -> "20 ਮਿੰਟ ਪਹਿਲਾਂ"
        "2h ago" -> "2 ਘੰਟੇ ਪਹਿਲਾਂ"
        else -> "1 ਦਿਨ ਪਹਿਲਾਂ"
    }
    LanguageCode.OR -> when (time) {
        "20m ago" -> "୨୦ ମିନିଟ୍ ପୂର୍ବରୁ"
        "2h ago" -> "୨ ଘଣ୍ଟା ପୂର୍ବରୁ"
        else -> "୧ ଦିନ ପୂର୍ବରୁ"
    }
    LanguageCode.AS -> when (time) {
        "20m ago" -> "২০ মিনিট পূৰ্বে"
        "2h ago" -> "২ ঘণ্টা পূৰ্বে"
        else -> "১ দিন পূৰ্বে"
    }
    LanguageCode.UR -> when (time) {
        "20m ago" -> "20 منٹ پہلے"
        "2h ago" -> "2 گھنٹے پہلے"
        else -> "1 دن پہلے"
    }
    LanguageCode.AR -> when (time) {
        "20m ago" -> "منذ 20 دقيقة"
        "2h ago" -> "منذ ساعتين"
        else -> "منذ يوم واحد"
    }
}

fun AISpecialist.localizedTitle(lang: LanguageCode): String = when (id) {
    "spec-pandit-raghav" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "वैदिक ज्योतिष और कुंडली आचार्य"
        LanguageCode.HINGLISH -> "Vedic Jyotish & Kundli Master"
        LanguageCode.BN -> "বৈদিক জ্যোতিষ ও কুষ্ঠি আচার্য"
        LanguageCode.TA -> "வேத ஜோதிடம் மற்றும் ஜாதக ஆச்சாரியார்"
        LanguageCode.TE -> "వేద జ్యోతిషం & కుండలి ఆచార్య"
        LanguageCode.MR -> "वैदिक ज्योतिष आणि कुंडली तज्ज्ञ"
        LanguageCode.GU -> "વૈદિક જ્યોતિષ અને કુંડળી આચાર્ય"
        LanguageCode.KN -> "ವೈದಿಕ ಜ್ಯೋತಿಷ್ಯ ಮತ್ತು ಕುಂಡಲಿ ಆಚಾರ್ಯ"
        LanguageCode.ML -> "വേദ ജ്യോതിഷ & ജാതക ആചാര്യൻ"
        LanguageCode.PA -> "ਵੈਦਿਕ ਜੋਤਿਸ਼ ਅਤੇ ਕੁੰਡਲੀ ਮਾਹਰ"
        LanguageCode.OR -> "ବୈଦିକ ଜ୍ୟୋତିଷ ଓ କୁଣ୍ଡଳୀ ଆଚାର୍ଯ୍ୟ"
        LanguageCode.AS -> "বৈদিক জ্যোতিষ আৰু কুণ্ডলী আচাৰ্য"
        LanguageCode.UR -> "ویدک جیوتش اور کنڈلی ماہر"
        LanguageCode.AR -> "أستاذ الجيوتيش الفيدي وخريطة الميلاد"
    }
    "spec-meera-devi" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "प्रेम, विवाह और सिनैस्ट्री मार्गदर्शक"
        LanguageCode.HINGLISH -> "Relationship, Shaadi aur Synastry Guide"
        LanguageCode.BN -> "সম্পর্ক, বিবাহ ও সিন্যাস্ট্রি বিশেষজ্ঞ"
        LanguageCode.TA -> "உறவு, திருமணம் மற்றும் பொருத்த வழிகாட்டி"
        LanguageCode.TE -> "ప్రేమ, వివాహం & సినాస్ట్రీ నిపుణురాలు"
        LanguageCode.MR -> "प्रेम, विवाह आणि नातेसंबंध मार्गदर्शक"
        LanguageCode.GU -> "પ્રેમ, લગ્ન અને સિનેસ્ટ્રી માર્ગદર્શક"
        LanguageCode.KN -> "ಸಂಬಂಧ, ವಿವಾಹ ಮತ್ತು ಸಿನಾಸ್ಟ್ರಿ ಮಾರ್ಗದರ್ಶಕ"
        LanguageCode.ML -> "ബന്ധം, വിവാഹം & പൊരുത്ത മാർഗ്ഗദർശി"
        LanguageCode.PA -> "ਰਿਸ਼ਤੇ, ਵਿਆਹ ਅਤੇ ਸਿਨੈਸਟ੍ਰੀ ਮਾਹਰ"
        LanguageCode.OR -> "ସମ୍ପର୍କ, ବିବାହ ଓ ସିନେଷ୍ଟ୍ରୀ ମାର୍ଗଦର୍ଶକ"
        LanguageCode.AS -> "সম্পৰ্ক, বিবাহ আৰু ছিনেষ্ট্ৰি বিশেষজ্ঞ"
        LanguageCode.UR -> "محبت، شادی اور سناسٹری گائیڈ"
        LanguageCode.AR -> "مرشدة العلاقات والزواج والتوافق الفلكي"
    }
    "spec-tara-numerology" -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "वैदिक अंकशास्त्र और टैरो विशेषज्ञ"
        LanguageCode.HINGLISH -> "Vedic Numerology & Tarot Oracle"
        LanguageCode.BN -> "বৈদিক সংখ্যাতত্ত্ব ও ট্যারো বিশেষজ্ঞ"
        LanguageCode.TA -> "வேத எண் கணிதம் மற்றும் டாரோட் நிபுணர்"
        LanguageCode.TE -> "వేద సంఖ్యాశాస్త్రం & టారో నిపుణురాలు"
        LanguageCode.MR -> "वैदिक अंकशास्त्र आणि टॅरो तज्ज्ञ"
        LanguageCode.GU -> "વૈદિક અંકશાસ્ત્ર અને ટેરો ઓરેકલ"
        LanguageCode.KN -> "ವೈದಿಕ ಸಂಖ್ಯಾಶಾಸ್ತ್ರ ಮತ್ತು ಟ್ಯಾರೋ ತಜ್ಞೆ"
        LanguageCode.ML -> "വേദ സംഖ്യാശാസ്ത്ര & ടാരോട്ട് വിദഗ്ധ"
        LanguageCode.PA -> "ਵੈਦਿਕ ਅੰਕ ਵਿਗਿਆਨ ਅਤੇ ਟੈਰੋ ਮਾਹਰ"
        LanguageCode.OR -> "ବୈଦିକ ଅଙ୍କ ଜ୍ୟୋତିଷ ଓ ଟାରୋ ବିଶେଷଜ୍ଞ"
        LanguageCode.AS -> "বৈদিক সংখ্যা জ্যোতিষ আৰু টেৰ' বিশেষজ্ঞ"
        LanguageCode.UR -> "ویدک علم الاعداد اور ٹیرو ماہر"
        LanguageCode.AR -> "خبيرة علم الأعداد الفيدي والتاروت"
    }
    else -> when (lang) {
        LanguageCode.EN -> title
        LanguageCode.HI -> "नक्षत्र, पूर्वजन्म और आध्यात्मिक गुरु"
        LanguageCode.HINGLISH -> "Nakshatra, Past Life & Spiritual Coach"
        LanguageCode.BN -> "নক্ষত্র, কর্মফল ও আধ্যাত্মিক গুরু"
        LanguageCode.TA -> "நட்சத்திரம், கர்மா மற்றும் ஆன்மீக குரு"
        LanguageCode.TE -> "నక్షత్రం, కర్మ & ఆధ్యాత్మిక గురువు"
        LanguageCode.MR -> "नक्षत्र, कर्म आणि आध्यात्मिक मार्गदर्शक"
        LanguageCode.GU -> "નક્ષત્ર, કર્મ અને આધ્યાત્મિક ગુરુ"
        LanguageCode.KN -> "ನಕ್ಷತ್ರ, ಕರ್ಮ ಮತ್ತು ಆಧ್ಯಾತ್ಮಿಕ ಗುರು"
        LanguageCode.ML -> "നക്ഷത്രം, കർമ്മം & ആത്മീയ ഗുരു"
        LanguageCode.PA -> "ਨਕਸ਼ੱਤਰ, ਕਰਮ ਅਤੇ ਅਧਿਆਤਮਕ ਗੁਰੂ"
        LanguageCode.OR -> "ନକ୍ଷତ୍ର, କର୍ମ ଓ ଆଧ୍ୟାତ୍ମିକ ଗୁରୁ"
        LanguageCode.AS -> "নক্ষত্ৰ, কৰ্ম আৰু আধ্যাত্মিক গুৰু"
        LanguageCode.UR -> "نکشتر، کرم اور روحانی مرشد"
        LanguageCode.AR -> "مرشد النكشترا والكارما والمسار الروحي"
    }
}

fun AISpecialist.localizedTagline(lang: LanguageCode): String = when (lang) {
    LanguageCode.EN -> tagline
    LanguageCode.HI -> when (id) {
        "spec-pandit-raghav" -> "गहन पराशरी और जैमिनी कुंडली विश्लेषण, दशा समय और कर्मिक उपाय"
        "spec-meera-devi" -> "अष्टकूट मिलान, सप्तम भाव व नवांश (D9) अनुकूलता और प्रेम उपचार"
        "spec-tara-numerology" -> "चैल्डियन व मूलांक/भाग्यांक कंपन, नाम सुधार और दैनिक मार्गदर्शन"
        else -> "राहु-केतु अक्ष, आत्मकारक जीवन उद्देश्य और दशा रूपांतरण"
    }
    LanguageCode.HINGLISH -> when (id) {
        "spec-pandit-raghav" -> "Deep Parashari & Jaimini birth chart analysis, Dasha timing & upay"
        "spec-meera-devi" -> "Ashtakoot Milan, 7th house Navamsa (D9) compatibility & love guidance"
        "spec-tara-numerology" -> "Mulank/Bhagyank vibration alignment, name correction & daily advice"
        else -> "Rahu-Ketu nodal axis, Atmakaraka soul purpose & Dasha insights"
    }
    LanguageCode.BN -> when (id) {
        "spec-pandit-raghav" -> "গভীর পরাশরী ও জৈমিনি কুষ্ঠি বিশ্লেষণ, দশা সময় ও কর্মফল প্রতিকার"
        "spec-meera-devi" -> "অষ্টকূট মিলন, সপ্তম ভাব ও নবাংশ (D9) সামঞ্জস্য ও প্রেম পরামর্শ"
        "spec-tara-numerology" -> "মূলাঙ্ক ও ভাগ্যাঙ্ক বিশ্লেষণ, নামের কম্পন সংশোধন ও দৈনিক দিশা"
        else -> "রাহু-কেতু অক্ষ, আত্মকারক জীবন উদ্দেশ্য ও আধ্যাত্মিক দশা বিশ্লেষণ"
    }
    LanguageCode.TA -> when (id) {
        "spec-pandit-raghav" -> "ஆழமான பராசர & ஜைமினி ஜாதக ஆய்வு, தசா காலம் & பரிகாரங்கள்"
        "spec-meera-devi" -> "அஷ்டகூட பொருத்தம், 7-ஆம் பாவ நவாம்சம் (D9) & காதல் வழிகாட்டல்"
        "spec-tara-numerology" -> "எண் கணித அதிர்வு, பெயர் திருத்தம் & தினசரி வழிகாட்டல்"
        else -> "ராகு-கேது அச்சு, ஆத்மகாரகர் நோக்கம் & ஆன்மீக மாற்றம்"
    }
    LanguageCode.TE -> when (id) {
        "spec-pandit-raghav" -> "లోతైన పరాశర & జైమిని కుండలి విశ్లేషణ, దశా కాలం & పరిహారాలు"
        "spec-meera-devi" -> "అష్టకూట మిలన్, 7వ భావ నవాంశ (D9) పొంతన & ప్రేమ సలహా"
        "spec-tara-numerology" -> "సంఖ్యాశాస్త్ర ప్రకంపనలు, పేరు సవరణ & రోజువారీ మార్గదర్శనం"
        else -> "రాహు-కేతు అక్షం, ఆత్మకారక జీవన ఉద్దేశ్యం & ఆధ్యాత్మిక దశలు"
    }
    LanguageCode.MR -> when (id) {
        "spec-pandit-raghav" -> "सखोल पराशरी व जैमिनी कुंडली विश्लेषण, दशा काळ आणि उपाय"
        "spec-meera-devi" -> "अष्टकूट मिलन, सप्तम स्थान व नवांश (D9) अनुकूलता आणि प्रेम मार्गदर्शन"
        "spec-tara-numerology" -> "मूलांक व भाग्यांक स्पंदन, नाव दुरुस्ती आणि दैनिक सल्ला"
        else -> "राहु-केतु अक्ष, आत्मकारक जीवन उद्देश आणि आध्यात्मिक परिवर्तन"
    }
    LanguageCode.GU -> when (id) {
        "spec-pandit-raghav" -> "ઊંડું પરાશરી અને જૈમિની કુંડળી વિશ્લેષણ, દશા સમય અને ઉપાય"
        "spec-meera-devi" -> "અષ્ટકૂટ મિલાન, સપ્તમ ભાવ નવાંશ (D9) સુસંગતતા અને પ્રેમ માર્ગદર્શન"
        "spec-tara-numerology" -> "મૂળાંક અને ભાગ્યાંક સ્પંદન, નામ સુધારણા અને દૈનિક માર્ગદર્શન"
        else -> "રાહુ-કેતુ અક્ષ, આત્મકારક જીવન હેતુ અને આધ્યાત્મિક દશા"
    }
    LanguageCode.KN -> when (id) {
        "spec-pandit-raghav" -> "ಆಳವಾದ ಪರಾಶರ & ಜೈಮಿನಿ ಕುಂಡಲಿ ವಿಶ್ಲೇಷಣೆ, ದಶಾ ಸಮಯ ಮತ್ತು ಪರಿಹಾರ"
        "spec-meera-devi" -> "ಅಷ್ಟಕೂಟ ಮಿಲನ, 7ನೇ ಭಾವ ನವಾಂಶ (D9) ಹೊಂದಾಣಿಕೆ & ಪ್ರೇಮ ಮಾರ್ಗದರ್ಶನ"
        "spec-tara-numerology" -> "ಸಂಖ್ಯಾಶಾಸ್ತ್ರ ಕಂಪನ, ಹೆಸರು ತಿದ್ದುಪಡಿ & ದೈನಂದಿನ ಮಾರ್ಗದರ್ಶನ"
        else -> "ರಾಹು-ಕೇತು ಅಕ್ಷ, ಆತ್ಮಕಾರಕ ಜೀವನ ಉದ್ದೇಶ & ದಶಾ ಪರಿವರ್ತನೆ"
    }
    LanguageCode.ML -> when (id) {
        "spec-pandit-raghav" -> "പരാശര & ജൈമിനി ജാതക വിശകലനം, ദശാ കാലവും പരിഹാരങ്ങളും"
        "spec-meera-devi" -> "അഷ്ടകൂട പൊരുത്തം, 7-ആം ഭാവ നവാംശം (D9) പൊരുത്തവും പ്രണയ ഉപദേശവും"
        "spec-tara-numerology" -> "സംഖ്യാശാസ്ത്ര കമ്പനം, പേര് തിരുത്തൽ & പ്രതിദിന മാർഗ്ഗനിർദ്ദേശം"
        else -> "രാഹു-കേതു അക്ഷം, ആത്മകാരക ജീവിത ലക്ഷ്യം & ആത്മീയ മാറ്റങ്ങൾ"
    }
    LanguageCode.PA -> when (id) {
        "spec-pandit-raghav" -> "ਡੂੰਘਾ ਪਰਾਸ਼ਰੀ ਅਤੇ ਜੈਮਿਨੀ ਕੁੰਡਲੀ ਵਿਸ਼ਲੇਸ਼ਣ, ਦਸ਼ਾ ਸਮਾਂ ਅਤੇ ਉਪਾਅ"
        "spec-meera-devi" -> "ਅਸ਼ਟਕੂਟ ਮਿਲਾਣ, ਸੱਤਵੇਂ ਭਾਵ ਨਵਾਂਸ਼ (D9) ਅਨੁਕੂਲਤਾ ਅਤੇ ਪ੍ਰੇਮ ਸਲਾਹ"
        "spec-tara-numerology" -> "ਮੂਲਾਂਕ/ਭਾਗਿਆਂਕ ਤਰੰਗਾਂ, ਨਾਮ ਸੁਧਾਰ ਅਤੇ ਰੋਜ਼ਾਨਾ ਮਾਰਗਦਰਸ਼ਨ"
        else -> "ਰਾਹੂ-ਕੇਤੂ ਧੁਰਾ, ਆਤਮਕਾਰਕ ਜੀਵਨ ਉਦੇਸ਼ ਅਤੇ ਦਸ਼ਾ ਪਰਿਵਰਤਨ"
    }
    LanguageCode.OR -> when (id) {
        "spec-pandit-raghav" -> "ଗଭୀର ପରାଶରୀ ଓ ଜୈମିନୀ କୁଣ୍ଡଳୀ ବିଶ୍ଳେଷଣ, ଦଶା ସମୟ ଓ ପ୍ରତିକାର"
        "spec-meera-devi" -> "ଅଷ୍ଟକୂଟ ମିଳନ, ସପ୍ତମ ଭାବ ନବାଂଶ (D9) ସାମଞ୍ଜସ୍ୟ ଓ ପ୍ରେମ ମାର୍ଗଦର୍ଶନ"
        "spec-tara-numerology" -> "ମୂଳାଙ୍କ/ଭାଗ୍ୟାଙ୍କ କମ୍ପନ, ନାମ ସଂଶୋଧନ ଓ ଦୈନିକ ପରାମର୍ଶ"
        else -> "ରାହୁ-କେତୁ ଅକ୍ଷ, ଆତ୍ମକାରକ ଜୀବନ ଉଦ୍ଦେଶ୍ୟ ଓ ଆଧ୍ୟାत्मିକ ଦଶା"
    }
    LanguageCode.AS -> when (id) {
        "spec-pandit-raghav" -> "গভীৰ পৰাশৰী ও জৈমিনী কুণ্ডলী বিশ্লেষণ, দশা সময় ও প্ৰতিকাৰ"
        "spec-meera-devi" -> "অষ্টকূট মিলন, সপ্তম ভাৱ নৱাংশ (D9) সামঞ্জস্য ও প্ৰেম পৰামৰ্শ"
        "spec-tara-numerology" -> "মূলাংক/ভাগ্যাংক কম্পন, নাম সংশোধন ও দৈনিক নিৰ্দেশনা"
        else -> "ৰাহু-কেতু অক্ষ, আত্মকাৰক জীৱন উদ্দেশ্য ও আধ্যাত্মিক দশা"
    }
    LanguageCode.UR -> when (id) {
        "spec-pandit-raghav" -> "پراشری اور جیمنی زائچہ کا گہرا تجزیہ، دشا وقت اور کرم کی تدابیر"
        "spec-meera-devi" -> "اشٹ کوٹ میلان، ساتویں خانے اور نوامش (D9) کی ہم آہنگی اور محبت کی رہنمائی"
        "spec-tara-numerology" -> "علم الاعداد کے ارتعاشات، نام کی اصلاح اور روزانہ رہنمائی"
        else -> "راہو-کیتو محور، آتما کارک روحانی مقصد اور دشا کی تبدیلی"
    }
    LanguageCode.AR -> when (id) {
        "spec-pandit-raghav" -> "تحليل معمق لخريطة الميلاد وتوقيت فترات الداشا والعلاجات الفيدية"
        "spec-meera-devi" -> "حساب أشتاكوت ميلان وتوافق البيت السابع ونافامسا (D9) والعلاقات"
        "spec-tara-numerology" -> "توافق أرقام المصير وتصحيح ذبذبة الاسم والإرشاد اليومي"
        else -> "محور راهو-كيتو وهدف الروح (أتاماكاراكا) والتحولات الكرمية"
    }
}

object CompanyFooterCopy {
    fun brandDesc1(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "AstroRashi is an advanced AI astrologer for Vedic and Western astrology. Ask about career, marriage, health or money and get answers from your own birth chart, in 15 languages."
        LanguageCode.HI -> "AstroRashi वैदिक और पाश्चात्य ज्योतिष के लिए एक उन्नत AI ज्योतिषी है। करियर, विवाह, स्वास्थ्य या धन के बारे में पूछें और 15 भाषाओं में अपनी जन्म कुंडली से सटीक उत्तर प्राप्त करें।"
        LanguageCode.HINGLISH -> "AstroRashi Vedic aur Western astrology ke liye ek advanced AI astrologer hai. Career, shaadi, health ya paisa ke baare mein poochhein aur apni birth chart se 15 languages mein jawab paayein."
        LanguageCode.BN -> "AstroRashi হলো বৈদিক এবং পাশ্চাত্য জ্যোতিষশাস্ত্রের একটি উন্নত AI জ্যোতিষী। কর্মজীবন, বিবাহ, স্বাস্থ্য বা অর্থ সম্পর্কে জিজ্ঞাসা করুন এবং ১৫টি ভাষায় আপনার নিজের জন্মকুণ্ডলী থেকে উত্তর পান।"
        LanguageCode.TA -> "AstroRashi என்பது வேத மற்றும் மேற்கத்திய ஜோதிடத்திற்கான மேம்பட்ட AI ஜோதிடர். தொழில், திருமணம், ஆரோக்கியம் அல்லது நிதி குறித்து 15 மொழிகளில் உங்கள் ஜாதக அடிப்படையில் பதில் பெறுங்கள்."
        LanguageCode.TE -> "AstroRashi వేద మరియు పాశ్చాత్య జ్యోతిషశాస్త్రం కోసం ఆధునిక AI జ్యోతిష్యుడు. కెరీర్, వివాహం, ఆరోగ్యం లేదా ఆర్థిక విషయాలపై 15 భాషలలో మీ జన్మ కుండలి నుండి సమాధానాలు పొందండి."
        LanguageCode.MR -> "AstroRashi हा वैदिक आणि पाश्चात्य ज्योतिषशास्त्रासाठी प्रगत AI ज्योतिषी आहे. करिअर, विवाह, आरोग्य किंवा आर्थिक विषयांवर १५ भाषांमध्ये तुमच्या जन्मकुंडलीनुसार अचूक उत्तरे मिळवा."
        LanguageCode.GU -> "AstroRashi એ વૈદિક અને પાશ્ચાત્ય જ્યોતિષ માટે અદ્યતન AI જ્યોતિષી છે. કારકિર્દી, લગ્ન, આરોગ્ય કે નાણાં વિશે ૧૫ ભાષાઓમાં તમારી જન્મકુંડળી મુજબ જવાબો મેળવો."
        LanguageCode.KN -> "AstroRashi ವೈದಿಕ ಮತ್ತು ಪಾಶ್ಚಾತ್ಯ ಜ್ಯೋತಿಷ್ಯಕ್ಕಾಗಿ ಆಧುನಿಕ AI ಜ್ಯೋತಿಷಿಯಾಗಿದೆ. ವೃತ್ತಿ, ವಿವಾಹ, ಆರೋಗ್ಯ ಅಥವಾ ಹಣಕಾಸಿನ ಬಗ್ಗೆ 15 ಭಾಷೆಗಳಲ್ಲಿ ನಿಮ್ಮ ಜನ್ಮ ಕುಂಡಲಿಯಿಂದ ಉತ್ತರ ಪಡೆಯಿರಿ."
        LanguageCode.ML -> "വേദ, പാശ്ചാത്യ ജ്യോതിഷത്തിനുള്ള നൂതന AI ജ്യോതിഷിയാണ് AstroRashi. തൊഴിൽ, വിവാഹം, ആരോഗ്യം, സാമ്പത്തികം എന്നിവയെക്കുറിച്ച് 15 ഭാഷകളിൽ നിങ്ങളുടെ ജാതകപ്രകാരം മറുപടി നേടൂ."
        LanguageCode.PA -> "AstroRashi ਵੈਦਿਕ ਅਤੇ ਪੱਛਮੀ ਜੋਤਿਸ਼ ਲਈ ਇੱਕ ਉੱਨਤ AI ਜੋਤਸ਼ੀ ਹੈ। ਕਰੀਅਰ, ਵਿਆਹ, ਸਿਹਤ ਜਾਂ ਪੈਸੇ ਬਾਰੇ ਪੁੱਛੋ ਅਤੇ 15 ਭਾਸ਼ਾਵਾਂ ਵਿੱਚ ਆਪਣੀ ਜਨਮ ਕੁੰਡਲੀ ਤੋਂ ਜਵਾਬ ਪ੍ਰਾਪਤ ਕਰੋ।"
        LanguageCode.OR -> "AstroRashi ବୈଦିକ ଓ ପାଶ୍ଚାତ୍ୟ ଜ୍ୟୋତିଷ ପାଇଁ ଏକ ଉନ୍ନତ AI ଜ୍ୟୋତିଷୀ। କ୍ୟାରିଅର, ବିବାହ, ସ୍ୱାସ୍ଥ୍ୟ କିମ୍ବା ଅର୍ଥ ବିଷୟରେ ୧୫ଟି ଭାଷାରେ ଆପଣଙ୍କ ଜନ୍ମ କୁଣ୍ଡଳୀରୁ ଉତ୍ତର ପାଆନ୍ତୁ।"
        LanguageCode.AS -> "AstroRashi বৈদিক আৰু পাশ্চাত্য জ্যোতিষৰ বাবে এক উন্নত AI জ্যোতিষী। কেৰিয়াৰ, বিবাহ, স্বাস্থ্য বা অৰ্থৰ বিষয়ে সোধক আৰু ১৫ টা ভাষাত আপোনাৰ জন্ম কুণ্ডলীৰ পৰা উত্তৰ লাভ কৰক।"
        LanguageCode.UR -> "AstroRashi ویدک اور مغربی علم نجوم کے لیے ایک جدید AI نجومی ہے۔ کیریئر، شادی، صحت یا دولت کے بارے میں پوچھیں اور 15 زبانوں میں اپنے زائچے سے جواب پائیں۔"
        LanguageCode.AR -> "AstroRashi هو منجم ذكي متطور للتنجيم الفيدي والغربي. اسأل عن العمل أو الزواج أو الصحة أو المال واحصل على إجابات من خريطة ميلادك بـ 15 لغة."
    }

    fun brandDesc2(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Free Calendar, kundli matching and 33+ astrology calculators, all built on precise astronomical calculations. Your birth details are never sold."
        LanguageCode.HI -> "निःशुल्क कैलेंडर, कुंडली मिलान और 33+ ज्योतिष कैलकुलेटर, सभी सटीक खगोलीय गणनाओं पर आधारित। आपके जन्म विवरण कभी बेचे नहीं जाते।"
        LanguageCode.HINGLISH -> "Free Calendar, kundli matching aur 33+ astrology calculators, sab precise astronomical calculations par aadharit. Aapka birth data kabhi becha nahi jaata."
        LanguageCode.BN -> "বিনামূল্যে ক্যালেন্ডার, কুষ্ঠি মিলন এবং ৩৩+ জ্যোতিষ ক্যালকুলেটর—সবই নির্ভুল জ্যোতির্বৈজ্ঞানিক গণনার ওপর ভিত্তি করে। আপনার জন্মতথ্য কখনো বিক্রি করা হয় না।"
        LanguageCode.TA -> "இலவச நாட்காட்டி, ஜாதகப் பொருத்தம் மற்றும் 33+ கணிப்பான்கள் துல்லிய வானியல் கணக்கீடுகளின் அடிப்படையில் உருவாக்கப்பட்டவை. உங்கள் பிறப்புத் தரவு எப்போதும் பாதுகாப்பானது."
        LanguageCode.TE -> "ఉచిత క్యాలెండర్, కుండలి పొంతన మరియు 33+ జ్యోతిష క్యాలిక్యులేటర్లు ఖచ్చితమైన ఖగోళ గణనలపై ఆధారపడి ఉంటాయి. మీ జనన వివరాలు ఎప్పుడూ విక్రయించబడవు."
        LanguageCode.MR -> "मोफत दिनदर्शिका, कुंडली मिलन आणि ३३+ ज्योतिष गणकयंत्रे अचूक खगोलीय गणितावर आधारित आहेत. तुमची जन्ममाहिती कधीही विकली जात नाही."
        LanguageCode.GU -> "મફત કેલેન્ડર, કુંડળી મિલાન અને ૩૩+ જ્યોતિષ કેલ્ક્યુલેટર સચોટ ખગોળીય ગણતરી પર આધારિત છે. તમારી જન્મ માહિતી ક્યારેય વેચવામાં આવતી નથી."
        LanguageCode.KN -> "ಉಚಿತ ಕ್ಯಾಲೆಂಡರ್, ಕುಂಡಲಿ ಹೊಂದಾಣಿಕೆ ಮತ್ತು 33+ ಜ್ಯೋತಿಷ್ಯ ಕ್ಯಾಲ್ಕುಲೇಟರ್‌ಗಳು ನಿಖರ ಖಗೋಳ ಗಣನೆಗಳ ಮೇಲೆ ಆಧಾರಿತವಾಗಿವೆ. ನಿಮ್ಮ ಜನ್ಮ ವಿವರಗಳನ್ನು ಎಂದಿಗೂ ಮಾರಾಟ ಮಾಡಲಾಗುವುದಿಲ್ಲ."
        LanguageCode.ML -> "സൗജന്യ കലണ്ടർ, ജാതക പൊരുത്തം, 33+ ജ്യോതിഷ കാൽക്കുലേറ്ററുകൾ എന്നിവ കൃത്യമായ ജ്യോതിശാസ്ത്ര കണക്കുകളിൽ അധിഷ്ഠിതമാണ്. നിങ്ങളുടെ വിവരങ്ങൾ സുരക്ഷിതമാണ്."
        LanguageCode.PA -> "ਮੁਫ਼ਤ ਕੈਲੰਡਰ, ਕੁੰਡਲੀ ਮਿਲਾਣ ਅਤੇ 33+ ਜੋਤਿਸ਼ ਕੈਲਕੁਲੇਟਰ ਸਹੀ ਖਗੋਲ ਗਣਨਾਵਾਂ 'ਤੇ ਆਧਾਰਿਤ ਹਨ। ਤੁਹਾਡੇ ਜਨਮ ਵੇਰਵੇ ਕਦੇ ਨਹੀਂ ਵੇਚੇ ਜਾਂਦੇ।"
        LanguageCode.OR -> "ମାଗଣା ପଞ୍ଜିକା, କୁଣ୍ଡଳୀ ମିଳନ ଏବଂ ୩୩+ ଜ୍ୟୋତିଷ କ୍ୟାଲକୁଲେଟର ସଠିକ୍ ଜ୍ୟୋତିର୍ବିଜ୍ଞାନ ଗଣନା ଉପରେ ଆଧାରିତ। ଆପଣଙ୍କ ଜନ୍ମ ତଥ୍ୟ କେବେ ବି ବିକ୍ରି ହୁଏ ନାହିଁ।"
        LanguageCode.AS -> "বিনামূলীয়া কেলেণ্ডাৰ, কুণ্ডলী মিলন আৰু ৩৩+ জ্যোতিষ কেলকুলেটৰ নিখুঁত জ্যোতিৰ্বৈজ্ঞানিক গণনাৰ ওপৰত আধাৰিত। আপোনাৰ জন্ম তথ্য কেতিয়াও বিক্ৰী কৰা নহয়।"
        LanguageCode.UR -> "مفت کیلنڈر، کنڈلی میلان اور 33+ علم نجوم کیلکولیٹر دقیق فلکیاتی حسابات پر مبنی ہیں۔ آپ کی پیدائشی معلومات کبھی فروخت نہیں کی جاتیں۔"
        LanguageCode.AR -> "تقويم فيدي مجاني، وتوافق خرائط الميلاد، وأكثر من 33 حاسبة فلكية دقيقة. بيانات ميلادك محفوظة ولا يتم بيعها أبداً."
    }

    fun getTheAppTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "GET THE APP"
        LanguageCode.HI -> "ऐप प्राप्त करें"
        LanguageCode.HINGLISH -> "APP DOWNLOAD KAREIN"
        LanguageCode.BN -> "অ্যাপ ডাউনলোড করুন"
        LanguageCode.TA -> "செயலியைப் பெறுங்கள்"
        LanguageCode.TE -> "యాప్ పొందండి"
        LanguageCode.MR -> "ॲप मिळवा"
        LanguageCode.GU -> "એપ મેળવો"
        LanguageCode.KN -> "ಆ್ಯಪ್ ಪಡೆಯಿರಿ"
        LanguageCode.ML -> "ആപ്പ് നേടൂ"
        LanguageCode.PA -> "ਐਪ ਪ੍ਰਾਪਤ ਕਰੋ"
        LanguageCode.OR -> "ଆପ୍ ପାଆନ୍ତୁ"
        LanguageCode.AS -> "এপ ডাউনলোড কৰক"
        LanguageCode.UR -> "ایپ حاصل کریں"
        LanguageCode.AR -> "احصل على التطبيق"
    }

    fun productHeading(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "PRODUCT"
        LanguageCode.HI -> "उत्पाद"
        LanguageCode.HINGLISH -> "PRODUCT"
        LanguageCode.BN -> "প্রোডাক্ট"
        LanguageCode.TA -> "தயாரிப்புகள்"
        LanguageCode.TE -> "ఉత్పత్తులు"
        LanguageCode.MR -> "उत्पादने"
        LanguageCode.GU -> "ઉત્પાદનો"
        LanguageCode.KN -> "ಉತ್ಪನ್ನ"
        LanguageCode.ML -> "ഉൽപ്പന്നം"
        LanguageCode.PA -> "ਉਤਪਾਦ"
        LanguageCode.OR -> "ଉତ୍ପାଦ"
        LanguageCode.AS -> "উৎপাদ"
        LanguageCode.UR -> "پروڈکٹ"
        LanguageCode.AR -> "المنتج"
    }

    fun freeToolsHeading(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "FREE TOOLS"
        LanguageCode.HI -> "निःशुल्क टूल"
        LanguageCode.HINGLISH -> "FREE TOOLS"
        LanguageCode.BN -> "বিনামূল্যে টুলস"
        LanguageCode.TA -> "இலவச கருவிகள்"
        LanguageCode.TE -> "ఉచిత సాధనాలు"
        LanguageCode.MR -> "मोफत साधने"
        LanguageCode.GU -> "મફત સાધનો"
        LanguageCode.KN -> "ಉಚಿತ ಸಾಧನಗಳು"
        LanguageCode.ML -> "സൗജന്യ ടൂളുകൾ"
        LanguageCode.PA -> "ਮੁਫ਼ਤ ਟੂਲ"
        LanguageCode.OR -> "ମାଗଣା ଟୁଲ୍ସ"
        LanguageCode.AS -> "বিনামূলীয়া সঁজুলি"
        LanguageCode.UR -> "مفت ٹولز"
        LanguageCode.AR -> "أدوات مجانية"
    }

    fun companyHeading(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "COMPANY"
        LanguageCode.HI -> "कंपनी"
        LanguageCode.HINGLISH -> "COMPANY"
        LanguageCode.BN -> "কোম্পানি"
        LanguageCode.TA -> "நிறுவனம்"
        LanguageCode.TE -> "కంపెనీ"
        LanguageCode.MR -> "कंपनी"
        LanguageCode.GU -> "કંપની"
        LanguageCode.KN -> "ಕಂಪನಿ"
        LanguageCode.ML -> "കമ്പനി"
        LanguageCode.PA -> "ਕੰਪਨੀ"
        LanguageCode.OR -> "କମ୍ପାନୀ"
        LanguageCode.AS -> "কোম্পানী"
        LanguageCode.UR -> "کمپنی"
        LanguageCode.AR -> "الشركة"
    }

    fun copyright(lang: LanguageCode, year: Int): String = when (lang) {
        LanguageCode.EN -> "© $year AstroRashi Technologies Pvt. Ltd. All rights reserved."
        LanguageCode.HI -> "© $year AstroRashi Technologies Pvt. Ltd. सर्वाधिकार सुरक्षित।"
        LanguageCode.HINGLISH -> "© $year AstroRashi Technologies Pvt. Ltd. Sabhi adhikar surakshit."
        LanguageCode.BN -> "© $year AstroRashi Technologies Pvt. Ltd. সর্বস্বত্ব সংরক্ষিত।"
        LanguageCode.TA -> "© $year AstroRashi Technologies Pvt. Ltd. அனைத்து உரிமைகளும் பாதுகாக்கப்பட்டவை."
        LanguageCode.TE -> "© $year AstroRashi Technologies Pvt. Ltd. అన్ని హక్కులు ప్రత్యేకించబడ్డాయి."
        LanguageCode.MR -> "© $year AstroRashi Technologies Pvt. Ltd. सर्व हक्क राखीव."
        LanguageCode.GU -> "© $year AstroRashi Technologies Pvt. Ltd. સર્વ હક અનામત."
        LanguageCode.KN -> "© $year AstroRashi Technologies Pvt. Ltd. ಎಲ್ಲಾ ಹಕ್ಕುಗಳು ಕಾಯ್ದಿರಿಸಿವೆ."
        LanguageCode.ML -> "© $year AstroRashi Technologies Pvt. Ltd. എല്ലാ അവകാശങ്ങളും നിക്ഷിപ്തം."
        LanguageCode.PA -> "© $year AstroRashi Technologies Pvt. Ltd. ਸਾਰੇ ਹੱਕ ਰਾਖਵੇਂ ਹਨ।"
        LanguageCode.OR -> "© $year AstroRashi Technologies Pvt. Ltd. ସମସ୍ତ ଅଧିକାର ସଂରକ୍ଷିତ।"
        LanguageCode.AS -> "© $year AstroRashi Technologies Pvt. Ltd. সকলো অধিকাৰ সংৰক্ষিত।"
        LanguageCode.UR -> "© $year AstroRashi Technologies Pvt. Ltd. جملہ حقوق محفوظ ہیں۔"
        LanguageCode.AR -> "© $year AstroRashi Technologies Pvt. Ltd. جميع الحقوق محفوظة."
    }

    fun policyBody(tabId: String, lang: LanguageCode): String =
        PolicyTranslations.body(tabId, lang)
}
