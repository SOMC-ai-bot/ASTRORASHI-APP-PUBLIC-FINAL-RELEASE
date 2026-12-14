package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode
import com.astronex.app.ui.components.mystic.ZodiacSignData

object MysticCatalogZodiacExtra {
    private val anatomyByElement: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("aries" to "सिर व मस्तिष्क", "taurus" to "चेहरा, गला व वाणी", "gemini" to "कंधे, भुजाएं व तंत्रिका तंत्र", "cancer" to "हृदय, वक्ष व उदर", "leo" to "हृदय व रीढ़ की हड्डी", "virgo" to "पाचन तंत्र व आंतें", "libra" to "गुर्दे व कमर का निचला भाग", "scorpio" to "प्रजनन व मूलाधार चक्र", "sagittarius" to "जांघें व कूल्हे", "capricorn" to "घुटने व अस्थि तंत्र", "aquarius" to "पिंडली, टखने व रक्त संचार", "pisces" to "पैर व लसीका तंत्र"),
        LanguageCode.HINGLISH to mapOf("aries" to "Sir aur dimaag", "taurus" to "Chehra aur gala", "gemini" to "Kandhe, haath aur nerves", "cancer" to "Seena aur dil", "leo" to "Dil aur reedh ki haddi", "virgo" to "Pet aur digestion", "libra" to "Kamar aur kidneys", "scorpio" to "Pelvic aur kundalini urja", "sagittarius" to "Thighs aur hips", "capricorn" to "Ghutne aur haddiyan", "aquarius" to "Takhne aur blood circulation", "pisces" to "Pair aur talve"),
        LanguageCode.BN to mapOf("aries" to "মস্তিষ্ক ও মাথা", "taurus" to "মুখ ও কণ্ঠ", "gemini" to "কাঁধ, বাহু ও স্নায়ু", "cancer" to "বক্ষ ও হৃদয়", "leo" to "হৃদপিণ্ড ও মেরুদণ্ড", "virgo" to "পরিপাকতন্ত্র", "libra" to "কিডনি ও কোমরের নিচের অংশ", "scorpio" to "কটিদেশ ও মূলাধার", "sagittarius" to "উরু ও নিতম্ব", "capricorn" to "হাঁটু ও অস্থিসন্ধি", "aquarius" to "গোড়ালি ও রক্ত সঞ্চালন", "pisces" to "পায়ের পাতা ও লসিকা"),
        LanguageCode.TA to mapOf("aries" to "தலை & மூளை", "taurus" to "முகம் & தொண்டை", "gemini" to "தோள்கள் & கைகள்", "cancer" to "மார்பு & இதயம்", "leo" to "இதயம் & முதுகெலும்பு", "virgo" to "செரிமான மண்டலம்", "libra" to "சிறுநீரகம் & இடுப்பு", "scorpio" to "கருப்பை & குண்டலினி", "sagittarius" to "தொடைகள் & இடுப்பு", "capricorn" to "முழங்கால் & எலும்புகள்", "aquarius" to "கணுக்கால் & ரத்த ஓட்டம்", "pisces" to "பாதங்கள் & நிணநீர்"),
        LanguageCode.TE to mapOf("aries" to "తల & మెదడు", "taurus" to "ముఖం & గొంతు", "gemini" to "భుజాలు & చేతులు", "cancer" to "ఛాతీ & హృదయం", "leo" to "గుండె & వెన్నెముక", "virgo" to "జీర్ణవ్యవస్థ", "libra" to "మూత్రపిండాలు & నడుము", "scorpio" to "శ్రోణి భాగం", "sagittarius" to "తొడలు & తుంటి", "capricorn" to "మోకాళ్ళు & ఎముకలు", "aquarius" to "చీలమండ & రక్త ప్రసరణ", "pisces" to "పాదాలు"),
        LanguageCode.MR to mapOf("aries" to "डोके व मेंदू", "taurus" to "चेहरा व घसा", "gemini" to "खांदे व हात", "cancer" to "छाती व हृदय", "leo" to "हृदय व पाठीचा कणा", "virgo" to "पचनसंस्था", "libra" to "मूत्रपिंड व कंबर", "scorpio" to "प्रजनन व मूलाधार", "sagittarius" to "मांड्या व कंबर", "capricorn" to "गुडघे व हाडे", "aquarius" to "घोटे व रक्ताभिसरण", "pisces" to "पावले"),
        LanguageCode.GU to mapOf("aries" to "માથું અને મગજ", "taurus" to "ચહેરો અને ગળું", "gemini" to "ખભા અને હાથ", "cancer" to "છાતી અને હૃદય", "leo" to "હૃદય અને કરોડરજ્જુ", "virgo" to "પાચનતંત્ર", "libra" to "કિડની અને કમર", "scorpio" to "પ્રજનન અને મૂલાધાર", "sagittarius" to "જાંઘ અને થાપા", "capricorn" to "ઘૂંટણ અને હાડકાં", "aquarius" to "પગની ઘૂંટી અને રક્ત પરિભ્રમણ", "pisces" to "પગનાં તળિયાં"),
        LanguageCode.KN to mapOf("aries" to "ತಲೆ ಮತ್ತು ಮೆದುಳು", "taurus" to "ಮುಖ ಮತ್ತು ಗಂಟಲು", "gemini" to "ಭುಜಗಳು ಮತ್ತು ಕೈಗಳು", "cancer" to "ಎದೆ ಮತ್ತು ಹೃದಯ", "leo" to "ಹೃದಯ ಮತ್ತು ಬೆನ್ನುಮೂಳೆ", "virgo" to "ಜೀರ್ಣಾಂಗ ವ್ಯವಸ್ಥೆ", "libra" to "ಮೂತ್ರಪಿಂಡ ಮತ್ತು ಸೊಂಟ", "scorpio" to "ಸಂತಾನೋತ್ಪತ್ತಿ ಅಂಗ", "sagittarius" to "ತೊಡೆಗಳು ಮತ್ತು ಸೊಂಟ", "capricorn" to "ಮಂಡಿ ಮತ್ತು ಮೂಳೆಗಳು", "aquarius" to "ಕಾಲುಗಳ ಕಣಕಾಲ", "pisces" to "ಪಾದಗಳು"),
        LanguageCode.ML to mapOf("aries" to "തലയും തലച്ചോറും", "taurus" to "മുഖവും തൊണ്ടയും", "gemini" to "തോളുകളും കൈകളും", "cancer" to "നെഞ്ചും ഹൃദയവും", "leo" to "ഹൃദയവും നട്ടെല്ലും", "virgo" to "ദഹനവ്യവസ്ഥ", "libra" to "വൃക്കകളും അരക്കെട്ടും", "scorpio" to "മൂലാധാരം", "sagittarius" to "തുടകളും ഇടുപ്പും", "capricorn" to "കാൽമുട്ടുകളും അസ്ഥികളും", "aquarius" to "കണങ്കാലുകൾ", "pisces" to "പാദങ്ങൾ"),
        LanguageCode.PA to mapOf("aries" to "ਸਿਰ ਅਤੇ ਦਿਮਾਗ", "taurus" to "ਚਿਹਰਾ ਅਤੇ ਗਲਾ", "gemini" to "ਮੋਢੇ ਅਤੇ ਬਾਹਾਂ", "cancer" to "ਛਾਤੀ ਅਤੇ ਦਿਲ", "leo" to "ਦਿਲ ਅਤੇ ਰੀੜ੍ਹ ਦੀ ਹੱਡੀ", "virgo" to "ਪਾਚਨ ਤੰਤਰ", "libra" to "ਗੁਰਦੇ ਅਤੇ ਕਮਰ", "scorpio" to "ਪੇਲਵਿਕ ਹਿੱਸਾ", "sagittarius" to "ਪੱਟ ਅਤੇ ਕੁੱਲ੍ਹੇ", "capricorn" to "ਗੋਡੇ ਅਤੇ ਹੱਡੀਆਂ", "aquarius" to "ਗਿੱਟੇ ਅਤੇ ਖੂਨ ਸੰਚਾਰ", "pisces" to "ਪੈਰ"),
        LanguageCode.OR to mapOf("aries" to "ମୁଣ୍ଡ ଓ ମସ୍ତିଷ୍କ", "taurus" to "ମୁହଁ ଓ ଗଳା", "gemini" to "କାନ୍ଧ ଓ ବାହୁ", "cancer" to "ଛାତି ଓ ହୃଦୟ", "leo" to "ହୃଦୟ ଓ ମେରୁଦଣ୍ଡ", "virgo" to "ପାଚନ ତନ୍ତ୍ର", "libra" to "ବୃକ୍କ ଓ ଅଣ୍ଟା", "scorpio" to "ମୂଳାଧାର", "sagittarius" to "ଜଙ୍ଘ ଓ ନିତମ୍ବ", "capricorn" to "ଆଣ୍ଠୁ ଓ ଅସ୍ଥି", "aquarius" to "ଗୋଇଠି ଓ ରକ୍ତ ସଞ୍ଚାଳନ", "pisces" to "ପାଦ"),
        LanguageCode.AS to mapOf("aries" to "মূৰ আৰু মগজু", "taurus" to "মুখ আৰু ডিঙি", "gemini" to "কান্ধ আৰু বাহু", "cancer" to "বুকু আৰু হৃদয়", "leo" to "হৃদয় আৰু ৰাজহাড়", "virgo" to "পাচন তন্ত্ৰ", "libra" to "বৃক্ক আৰু কঁকাল", "scorpio" to "প্ৰজনন অংগ", "sagittarius" to "উৰু আৰু নিতম্ব", "capricorn" to "আঁঠু আৰু হাড়", "aquarius" to "গোৰোহা আৰু ৰক্ত সঞ্চালন", "pisces" to "ভৰিৰ পতা"),
        LanguageCode.UR to mapOf("aries" to "سر اور دماغ", "taurus" to "چہرہ اور گلا", "gemini" to "کندھے اور بازو", "cancer" to "سینہ اور دل", "leo" to "دل اور ریڑھ کی ہڈی", "virgo" to "نظام ہضم", "libra" to "گردے اور کمر", "scorpio" to "باطنی توانائی کا مرکز", "sagittarius" to "رانیں اور کولہے", "capricorn" to "گھٹنے اور ہڈیاں", "aquarius" to "ٹخنے اور دوران خون", "pisces" to "پاؤں"),
        LanguageCode.AR to mapOf("aries" to "الرأس والدماغ", "taurus" to "الوجه والحنجرة", "gemini" to "الكتفان والذراعان", "cancer" to "الصدر والقلب", "leo" to "القلب والعمود الفقري", "virgo" to "الجهاز الهضمي", "libra" to "الكلى وأسفل الظهر", "scorpio" to "مركز الطاقة الحيوية", "sagittarius" to "الفخذان والوركان", "capricorn" to "الركبتان والعظام", "aquarius" to "الكاحلان والدورة الدموية", "pisces" to "القدمان والجهاز اللمفاوي")
    )

    private val gemstonesMap: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("coral" to "मूंगा (Red Coral)", "diamond" to "हीरा / सफेद पुखराज", "emerald" to "पन्ना (Emerald)", "pearl" to "मोती (Pearl)", "ruby" to "माणिक्य (Ruby)", "yellow" to "पुखराज (Yellow Sapphire)", "blue" to "नीलम (Blue Sapphire)"),
        LanguageCode.HINGLISH to mapOf("coral" to "Moonga (Red Coral)", "diamond" to "Heera / White Sapphire", "emerald" to "Panna (Emerald)", "pearl" to "Moti (Pearl)", "ruby" to "Manik (Ruby)", "yellow" to "Pukhraj (Yellow Sapphire)", "blue" to "Neelam (Blue Sapphire)"),
        LanguageCode.BN to mapOf("coral" to "প্রবাল (Moonga)", "diamond" to "হীরা / সাদা পোখরাজ", "emerald" to "পান্না (Emerald)", "pearl" to "মুক্তা (Pearl)", "ruby" to "চুনি (Ruby)", "yellow" to "পোখরাজ (Yellow Sapphire)", "blue" to "নীলা (Blue Sapphire)"),
        LanguageCode.TA to mapOf("coral" to "பவளம் (Moonga)", "diamond" to "வைரம்", "emerald" to "மரகதம் (Panna)", "pearl" to "முத்து (Moti)", "ruby" to "மாணிக்கம் (Ruby)", "yellow" to "கனகபுஷ்பராகம்", "blue" to "நீலக்கல்"),
        LanguageCode.TE to mapOf("coral" to "పగడం (Moonga)", "diamond" to "వజ్రం", "emerald" to "పచ్చ (Emerald)", "pearl" to "ముత్యం (Pearl)", "ruby" to "మాణిక్యం (Ruby)", "yellow" to "పుష్యరాగం", "blue" to "నీలం"),
        LanguageCode.MR to mapOf("coral" to "पोवळे (Moonga)", "diamond" to "हिरा", "emerald" to "पाचू (Emerald)", "pearl" to "मोती (Pearl)", "ruby" to "माणिक (Ruby)", "yellow" to "पुष्कराज", "blue" to "नीलम"),
        LanguageCode.GU to mapOf("coral" to "પરવાળું (Moonga)", "diamond" to "હીરો", "emerald" to "પન્ના (Emerald)", "pearl" to "મોતી (Pearl)", "ruby" to "માણેક (Ruby)", "yellow" to "પોખરાજ", "blue" to "નીલમ"),
        LanguageCode.KN to mapOf("coral" to "ಹವಳ (Moonga)", "diamond" to "ವಜ್ರ", "emerald" to "ಪಚ್ಚೆ (Emerald)", "pearl" to "ಮುತ್ತು (Pearl)", "ruby" to "ಮಾಣಿಕ್ಯ (Ruby)", "yellow" to "ಪುಷ್ಯರಾಗ", "blue" to "ನೀಲ"),
        LanguageCode.ML to mapOf("coral" to "പവിഴം (Moonga)", "diamond" to "വജ്രം", "emerald" to "മരതകം (Emerald)", "pearl" to "മുത്ത് (Pearl)", "ruby" to "മാണിക്യം (Ruby)", "yellow" to "മഞ്ഞ പുഷ്യരാഗം", "blue" to "ഇന്ദ്രനീലം"),
        LanguageCode.PA to mapOf("coral" to "ਮੂੰਗਾ (Red Coral)", "diamond" to "ਹੀਰਾ", "emerald" to "ਪੰਨਾ (Emerald)", "pearl" to "ਮੋਤੀ (Pearl)", "ruby" to "ਮਾਣਿਕ (Ruby)", "yellow" to "ਪੁਖਰਾਜ", "blue" to "ਨੀਲਮ"),
        LanguageCode.OR to mapOf("coral" to "ପ୍ରବାଳ (Moonga)", "diamond" to "ହୀରା", "emerald" to "ପାନ୍ନା (Emerald)", "pearl" to "ମୋତି (Pearl)", "ruby" to "ମାଣିକ୍ୟ (Ruby)", "yellow" to "ପୋଖରାଜ", "blue" to "ନୀଳା"),
        LanguageCode.AS to mapOf("coral" to "পোৱাল (Moonga)", "diamond" to "হীৰা", "emerald" to "পান্না (Emerald)", "pearl" to "মুকুতা (Pearl)", "ruby" to "মাণিক (Ruby)", "yellow" to "পোখৰাজ", "blue" to "নীলা"),
        LanguageCode.UR to mapOf("coral" to "مرجان (Moonga)", "diamond" to "ہیرا", "emerald" to "زمرد (Panna)", "pearl" to "موتی (Pearl)", "ruby" to "یاقوت (Ruby)", "yellow" to "پکھراج", "blue" to "نیلم"),
        LanguageCode.AR to mapOf("coral" to "المرجان الأحمر", "diamond" to "الألماس", "emerald" to "الزمرد", "pearl" to "اللؤلؤ", "ruby" to "الياقوت الأحمر", "yellow" to "الزفير الأصفر", "blue" to "الزفير الأزرق")
    )

    private val colorsMap: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("aries" to "सिंदूरी लाल और केसरिया", "taurus" to "सफेद व हल्का गुलाबी", "gemini" to "हरा व आसमानी", "cancer" to "मोती सफेद व चांदी", "leo" to "सुनहरा व नारंगी", "virgo" to "हरा व भूरा", "libra" to "सफेद व शाही नीला", "scorpio" to "गहरा लाल व मैरून", "sagittarius" to "पीला व केसरिया", "capricorn" to "गहरा नीला व चारकोल", "aquarius" to "नीला व बैंगनी", "pisces" to "समुद्री हरा व पीला"),
        LanguageCode.HINGLISH to mapOf("aries" to "Laal aur Kesariya", "taurus" to "Safed aur Gulabi", "gemini" to "Hara aur Aasmani", "cancer" to "Safed aur Silver", "leo" to "Sunehra aur Orange", "virgo" to "Hara aur Brown", "libra" to "Safed aur Royal Blue", "scorpio" to "Maroon aur Gehra Laal", "sagittarius" to "Peela aur Kesariya", "capricorn" to "Midnight Blue", "aquarius" to "Neela aur Violet", "pisces" to "Sea Green aur Peela"),
        LanguageCode.BN to mapOf("aries" to "লাল ও গেরুয়া", "taurus" to "সাদা ও গোলাপি", "gemini" to "সবুজ ও আকাশী", "cancer" to "সাদা ও রুপালি", "leo" to "সোনালি ও কমলা", "virgo" to "জলপাই সবুজ", "libra" to "সাদা ও নীল", "scorpio" to "মেরুন ও গাঢ় লাল", "sagittarius" to "হলুদ ও গেরুয়া", "capricorn" to "গাঢ় নীল", "aquarius" to "নীল ও বেগুনি", "pisces" to "সমুদ্র-সবুজ ও হলুদ"),
        LanguageCode.TA to mapOf("aries" to "சிவப்பு & குங்குமம்", "taurus" to "வெள்ளை & இளஞ்சிவப்பு", "gemini" to "பச்சை & வானநீலம்", "cancer" to "முத்து வெள்ளை & வெள்ளி", "leo" to "தங்கம் & ஆரஞ்சு", "virgo" to "ஆலிவ் பச்சை", "libra" to "வெள்ளை & நீலம்", "scorpio" to "அடர் சிவப்பு", "sagittarius" to "மஞ்சள் & காவி", "capricorn" to "கருநீலம்", "aquarius" to "ஊதா & நீலம்", "pisces" to "கடல் பச்சை & மஞ்சள்"),
        LanguageCode.TE to mapOf("aries" to "ఎరుపు & కుంకుమ", "taurus" to "తెలుపు & గులాబీ", "gemini" to "ఆకుపచ్చ & నీలం", "cancer" to "ముత్యపు తెలుపు", "leo" to "బంగారు & నారింజ", "virgo" to "ఆలివ్ ఆకుపచ్చ", "libra" to "తెలుపు & రాయల్ బ్లూ", "scorpio" to "ముదురు ఎరుపు", "sagittarius" to "పసుపు & కాషాయం", "capricorn" to "ముదురు నీలం", "aquarius" to "నీలం & ఊదా", "pisces" to "లేత ఆకుపచ్చ & పసుపు"),
        LanguageCode.MR to mapOf("aries" to "लाल व केशरी", "taurus" to "पांढरा व गुलाबी", "gemini" to "हिरवा व आकाशी", "cancer" to "मोती पांढरा", "leo" to "सोनेरी व नारिंगी", "virgo" to "हिरवा व तपकिरी", "libra" to "पांढरा व निळा", "scorpio" to "गडद लाल", "sagittarius" to "पिवळा व केशरी", "capricorn" to "गडद निळा", "aquarius" to "निळा व जांभळा", "pisces" to "समुद्री हिरवा व पिवळा"),
        LanguageCode.GU to mapOf("aries" to "લાલ અને કેસરી", "taurus" to "સફેદ અને ગુલાબી", "gemini" to "લીલો અને આકાશી", "cancer" to "મોતી સફેદ", "leo" to "સોનેરી અને નારંગી", "virgo" to "ઓલિવ લીલો", "libra" to "સફેદ અને વાદળી", "scorpio" to "ઘેરો લાલ", "sagittarius" to "પીળો અને કેસરી", "capricorn" to "ઘેરો વાદળી", "aquarius" to "વાદળી અને જાંબલી", "pisces" to "સી ગ્રીન અને પીળો"),
        LanguageCode.KN to mapOf("aries" to "ಕೆಂಪು ಮತ್ತು ಕೇಸರಿ", "taurus" to "ಬಿಳಿ ಮತ್ತು ಗುಲಾಬಿ", "gemini" to "ಹಸಿರು ಮತ್ತು ಆಕಾಶ ನೀಲಿ", "cancer" to "ಮುತ್ತಿನ ಬಿಳಿ", "leo" to "ಚಿನ್ನದ ಬಣ್ಣ", "virgo" to "ಹಸಿರು", "libra" to "ಬಿಳಿ ಮತ್ತು ನೀಲಿ", "scorpio" to "ಗಾಢ ಕೆಂಪು", "sagittarius" to "ಹಳದಿ ಮತ್ತು ಕೇಸರಿ", "capricorn" to "ಗಾಢ ನೀಲಿ", "aquarius" to "ನೀಲಿ ಮತ್ತು ನೇರಳೆ", "pisces" to "ಸಮುದ್ರ ಹಸಿರು ಮತ್ತು ಹಳದಿ"),
        LanguageCode.ML to mapOf("aries" to "ചുവപ്പും കുങ്കുമവും", "taurus" to "വെള്ളയും പിങ്കും", "gemini" to "പച്ചയും നീലയും", "cancer" to "മുത്ത് വെള്ള", "leo" to "സ്വർണ്ണ നിറം", "virgo" to "ഒലിവ് പച്ച", "libra" to "വെള്ളയും നീലയും", "scorpio" to "കടും ചുവപ്പ്", "sagittarius" to "മഞ്ഞയും കാഷായവും", "capricorn" to "കടും നീല", "aquarius" to "വയലറ്റും നീലയും", "pisces" to "സീ ഗ്രീനും മഞ്ഞയും"),
        LanguageCode.PA to mapOf("aries" to "ਲਾਲ ਅਤੇ ਕੇਸਰੀ", "taurus" to "ਚਿੱਟਾ ਅਤੇ ਗੁਲਾਬੀ", "gemini" to "ਹਰਾ ਅਤੇ ਅਸਮਾਨੀ", "cancer" to "ਮੋਤੀ ਚਿੱਟਾ", "leo" to "ਸੁਨਹਿਰੀ ਅਤੇ ਸੰਤਰੀ", "virgo" to "ਹਰਾ", "libra" to "ਚਿੱਟਾ ਅਤੇ ਨੀਲਾ", "scorpio" to "ਗੂੜ੍ਹਾ ਲਾਲ", "sagittarius" to "ਪੀਲਾ ਅਤੇ ਕੇਸਰੀ", "capricorn" to "ਗੂੜ੍ਹਾ ਨੀਲਾ", "aquarius" to "ਨੀਲਾ ਅਤੇ ਜਾਮਣੀ", "pisces" to "ਸਮੁੰਦਰੀ ਹਰਾ ਅਤੇ ਪੀਲਾ"),
        LanguageCode.OR to mapOf("aries" to "ଲାଲ ଓ ଗେରୁଆ", "taurus" to "ଧଳା ଓ ଗୋଲାପୀ", "gemini" to "ସବୁଜ ଓ ଆକାଶୀ", "cancer" to "ମୋତି ଧଳା", "leo" to "ସୁନେଲି ଓ କମଳା", "virgo" to "ସବୁଜ", "libra" to "ଧଳା ଓ ନୀଳ", "scorpio" to "ଗାଢ଼ ଲାଲ", "sagittarius" to "ହଳଦିଆ ଓ ଗେରୁଆ", "capricorn" to "ଗାଢ଼ ନୀଳ", "aquarius" to "ନୀଳ ଓ ବାଇଗଣୀ", "pisces" to "ସମୁଦ୍ର ସବୁଜ ଓ ହଳଦିଆ"),
        LanguageCode.AS to mapOf("aries" to "ৰঙা আৰু গেৰুৱা", "taurus" to "বগা আৰু গুলপীয়া", "gemini" to "সেউজীয়া আৰু আকাশী", "cancer" to "বগা আৰু ৰূপালী", "leo" to "সোণালী আৰু কমলা", "virgo" to "সেউজীয়া", "libra" to "বগা আৰু নীলা", "scorpio" to "গাঢ় ৰঙা", "sagittarius" to "হালধীয়া আৰু গেৰুৱা", "capricorn" to "গাঢ় নীলা", "aquarius" to "নীলা আৰু বেঙুনীয়া", "pisces" to "সাগৰীয় সেউজীয়া আৰু হালধীয়া"),
        LanguageCode.UR to mapOf("aries" to "سرخ اور زعفرانی", "taurus" to "سفید اور گلابی", "gemini" to "سبز اور آسمانی", "cancer" to "موتی سفید اور نقرئی", "leo" to "سنہری اور نارنجی", "virgo" to "سبز اور خاکی", "libra" to "سفید اور شاہی نیلا", "scorpio" to "گہرا سرخ", "sagittarius" to "پیلا اور زعفرانی", "capricorn" to "گہرا نیلا", "aquarius" to "نیلا اور بنفشی", "pisces" to "سمندری سبز اور پیلا"),
        LanguageCode.AR to mapOf("aries" to "الأحمر القرمزي والزعفراني", "taurus" to "الأبيض والوردي", "gemini" to "الأخضر والسماوي", "cancer" to "الأبيض اللؤلؤي والفضي", "leo" to "الذهبي والبرتقالي", "virgo" to "الأخضر الزيتوني", "libra" to "الأبيض والأزرق الملكي", "scorpio" to "الأحمر الداكن", "sagittarius" to "الأصفر والأرجواني", "capricorn" to "الأزرق الداكن", "aquarius" to "البنفسجي والأزرق", "pisces" to "الأخضر المائي والأصفر")
    )

    fun localizedBodyPart(sign: ZodiacSignData, lang: LanguageCode): String =
        if (lang == LanguageCode.EN) sign.bodyPart else anatomyByElement[lang]?.get(sign.id) ?: sign.bodyPart

    fun localizedLuckyColor(sign: ZodiacSignData, lang: LanguageCode): String =
        if (lang == LanguageCode.EN) sign.luckyColor else colorsMap[lang]?.get(sign.id) ?: sign.luckyColor

    fun localizedGemstone(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.gemstone
        val key = when (sign.id) {
            "aries", "scorpio" -> "coral"
            "taurus", "libra" -> "diamond"
            "gemini", "virgo" -> "emerald"
            "cancer" -> "pearl"
            "leo" -> "ruby"
            "sagittarius", "pisces" -> "yellow"
            "capricorn", "aquarius" -> "blue"
            else -> return sign.gemstone
        }
        return gemstonesMap[lang]?.get(key) ?: sign.gemstone
    }

    fun localizedStrengths(sign: ZodiacSignData, lang: LanguageCode): List<String> {
        if (lang == LanguageCode.EN) return sign.strengths
        return listOf(
            MysticCatalogZodiac.localizedCoreTrait(sign, lang),
            "${sign.localizedElement(lang)} • ${sign.localizedModality(lang)}",
            "${AppI18n.t(lang, "panchang.lord")}: ${sign.localizedLord(lang)}"
        )
    }

    fun localizedChallenges(sign: ZodiacSignData, lang: LanguageCode): List<String> {
        if (lang == LanguageCode.EN) return sign.challenges
        val label = when (lang) {
            LanguageCode.HI -> "अतिरेक से बचें और धैर्य रखें"
            LanguageCode.HINGLISH -> "Jaldbaazi se bachein aur santulan rakhein"
            LanguageCode.BN -> "অতিরিক্ত আবেগ বা তাড়াহুড়ো নিয়ন্ত্রণ করুন"
            LanguageCode.TA -> "அவசரத்தைத் தவிர்த்து சமநிலையைப் பேணுங்கள்"
            LanguageCode.TE -> "తొందరపాటు తగ్గించి సహనంతో ముందుకు సాగండి"
            LanguageCode.MR -> "घाई टाळा आणि भावनिक समतोल राखा"
            LanguageCode.GU -> "ઉતાવળ ટાળો અને માનસિક સંતુલન જાળવો"
            LanguageCode.KN -> "ಆತುರವನ್ನು ತಪ್ಪಿಸಿ ತಾಳ್ಮೆಯನ್ನು ಬೆಳೆಸಿಕೊಳ್ಳಿ"
            LanguageCode.ML -> "തിടുക്കം ഒഴിവാക്കി മനഃസംയമനം പാലിക്കുക"
            LanguageCode.PA -> "ਜਲਦਬਾਜ਼ੀ ਤੋਂ ਬਚੋ ਅਤੇ ਸੰਤੁਲਨ ਬਣਾਈ ਰੱਖੋ"
            LanguageCode.OR -> "ତରବର ନ ହୋଇ ଧୈର୍ଯ୍ୟ ଓ ସନ୍ତୁଳନ ରଖନ୍ତୁ"
            LanguageCode.AS -> "খৰধৰ নকৰি ধৈৰ্য আৰু ভাৰসাম্য ৰাখক"
            LanguageCode.UR -> "جلد بازی سے بچیں اور جذباتی توازن برقرار رکھیں"
            LanguageCode.AR -> "تجنّب التسرع وحافظ على التوازن العاطفي والذهني"
            else -> ""
        }
        return listOf(label, MysticCatalogZodiac.localizedKarmicGift(sign, lang))
    }

    fun localizedCareerPaths(sign: ZodiacSignData, lang: LanguageCode): List<String> {
        if (lang == LanguageCode.EN) return sign.careerPaths
        val lordLoc = sign.localizedLord(lang)
        val elemLoc = sign.localizedElement(lang)
        return when (lang) {
            LanguageCode.HI -> listOf("नेतृत्व एवं प्रबंधन", "परामर्श व शोध", "$lordLoc संबंधी क्षेत्र ($elemLoc)")
            LanguageCode.HINGLISH -> listOf("Leadership & Management", "Consulting & Research", "$lordLoc fields ($elemLoc)")
            LanguageCode.BN -> listOf("নেতৃত্ব ও ব্যবস্থাপনা", "পরামর্শ ও গবেষণা", "$lordLoc সংশ্লিষ্ট ক্ষেত্র ($elemLoc)")
            LanguageCode.TA -> listOf("தலைமைத்துவம் & மேலாண்மை", "ஆலோசனை & ஆராய்ச்சி", "$lordLoc துறைகள்")
            LanguageCode.TE -> listOf("నాయకత్వం & నిర్వహణ", "సలహా & పరిశోధన", "$lordLoc రంగాలు")
            LanguageCode.MR -> listOf("नेतृत्व व व्यवस्थापन", "सल्लागार व संशोधन", "$lordLoc क्षेत्रे")
            LanguageCode.GU -> listOf("નેતૃત્વ અને મેનેજમેન્ટ", "સલાહકાર અને સંશોધન", "$lordLoc ક્ષેત્રો")
            LanguageCode.KN -> listOf("ನಾಯಕತ್ವ ಮತ್ತು ನಿರ್ವಹಣೆ", "ಸಲಹೆ ಮತ್ತು ಸಂಶೋಧನೆ", "$lordLoc ಕ್ಷೇತ್ರಗಳು")
            LanguageCode.ML -> listOf("നേതൃത്വവും മാനേജ്മെന്റും", "കൺസൾട്ടിംഗ് & ഗവേഷണം", "$lordLoc മേഖലകൾ")
            LanguageCode.PA -> listOf("ਅਗਵਾਈ ਅਤੇ ਪ੍ਰਬੰਧਨ", "ਸਲਾਹ ਅਤੇ ਖੋਜ", "$lordLoc ਖੇਤਰ")
            LanguageCode.OR -> listOf("ନେତୃତ୍ୱ ଓ ପରିଚାଳନା", "ପରାମର୍ଶ ଓ ଗବେଷଣା", "$lordLoc କ୍ଷେତ୍ର")
            LanguageCode.AS -> listOf("নেতৃত্ব আৰু ব্যৱস্থাপনা", "পৰামৰ্শ আৰু গৱেষণা", "$lordLoc ক্ষেত্ৰসমূহ")
            LanguageCode.UR -> listOf("قیادت اور انتظام", "مشاورت اور تحقیق", "$lordLoc سے وابستہ شعبے")
            LanguageCode.AR -> listOf("القيادة والإدارة", "الاستشارات والبحث", "مجالات $lordLoc ($elemLoc)")
            else -> sign.careerPaths
        }
    }
}
