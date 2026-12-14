package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * 15-language domain lookup tables for Nakshatras, Tithis, Nitya Yogas, Karanas,
 * Choghadiya, Gowri Panchangam, Special Yogas, Family Relations, and 12 Bhava House Themes.
 */
internal object LocaleDomainTables {

    val nakshatras: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Ashwini" to "अश्विनी", "Bharani" to "भरणी", "Krittika" to "कृत्तिका", "Rohini" to "रोहिणी",
            "Mrigashira" to "मृगशिरा", "Ardra" to "आर्द्रा", "Punarvasu" to "पुनर्वसु", "Pushya" to "पुष्य",
            "Ashlesha" to "आश्लेषा", "Magha" to "मघा", "Purva Phalguni" to "पूर्वाफाल्गुनी",
            "Uttara Phalguni" to "उत्तराफाल्गुनी", "Hasta" to "हस्त", "Chitra" to "चित्रा", "Swati" to "स्वाति",
            "Vishakha" to "विशाखा", "Anuradha" to "अनुराधा", "Jyeshtha" to "ज्येष्ठा", "Mula" to "मूल",
            "Purva Ashadha" to "पूर्वाषाढ़ा", "Uttara Ashadha" to "उत्तराषाढ़ा", "Shravana" to "श्रवण",
            "Dhanishta" to "धनिष्ठा", "Shatabhisha" to "शतभिषा", "Purva Bhadrapada" to "पूर्वाभाद्रपद",
            "Uttara Bhadrapada" to "उत्तराभाद्रपद", "Revati" to "रेवती"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Ashwini" to "Ashwini", "Bharani" to "Bharani", "Krittika" to "Krittika", "Rohini" to "Rohini",
            "Mrigashira" to "Mrigashira", "Ardra" to "Ardra", "Punarvasu" to "Punarvasu", "Pushya" to "Pushya",
            "Ashlesha" to "Ashlesha", "Magha" to "Magha", "Purva Phalguni" to "Purva Phalguni",
            "Uttara Phalguni" to "Uttara Phalguni", "Hasta" to "Hasta", "Chitra" to "Chitra", "Swati" to "Swati",
            "Vishakha" to "Vishakha", "Anuradha" to "Anuradha", "Jyeshtha" to "Jyeshtha", "Mula" to "Mool",
            "Purva Ashadha" to "Purva Ashadha", "Uttara Ashadha" to "Uttara Ashadha", "Shravana" to "Shravan",
            "Dhanishta" to "Dhanishtha", "Shatabhisha" to "Shatabhisha", "Purva Bhadrapada" to "Purva Bhadrapada",
            "Uttara Bhadrapada" to "Uttara Bhadrapada", "Revati" to "Revati"
        ),
        LanguageCode.BN to mapOf(
            "Ashwini" to "অশ্বিনী", "Bharani" to "ভরণী", "Krittika" to "কৃত্তিকা", "Rohini" to "রোহিণী",
            "Mrigashira" to "মৃগশিরা", "Ardra" to "আর্দ্রা", "Punarvasu" to "পুনর্বসু", "Pushya" to "পুষ্যা",
            "Ashlesha" to "অশ্লেষা", "Magha" to "মঘা", "Purva Phalguni" to "পূর্বফল্গুনী",
            "Uttara Phalguni" to "উত্তরফল্গুনী", "Hasta" to "হস্তা", "Chitra" to "চিত্রা", "Swati" to "স্বাতী",
            "Vishakha" to "বিশাখা", "Anuradha" to "অনুরাধা", "Jyeshtha" to "জ্যেষ্ঠা", "Mula" to "মূলা",
            "Purva Ashadha" to "পূর্বাষাঢ়া", "Uttara Ashadha" to "উত্তরাষাঢ়া", "Shravana" to "শ্রবণা",
            "Dhanishta" to "ধনিষ্ঠা", "Shatabhisha" to "শতভিষা", "Purva Bhadrapada" to "পূর্বভাদ্রপদ",
            "Uttara Bhadrapada" to "উত্তরভাদ্রপদ", "Revati" to "রেবতী"
        ),
        LanguageCode.TA to mapOf(
            "Ashwini" to "அஸ்வினி", "Bharani" to "பரணி", "Krittika" to "கார்த்திகை", "Rohini" to "ரோகிணி",
            "Mrigashira" to "மிருகசீரிஷம்", "Ardra" to "திருவாதிரை", "Punarvasu" to "புனர்பூசம்", "Pushya" to "பூசம்",
            "Ashlesha" to "ஆயில்யம்", "Magha" to "மகம்", "Purva Phalguni" to "பூரம்",
            "Uttara Phalguni" to "உத்திரம்", "Hasta" to "ஹஸ்தம்", "Chitra" to "சித்திரை", "Swati" to "சுவாதி",
            "Vishakha" to "விசாகம்", "Anuradha" to "அனுஷம்", "Jyeshtha" to "கேட்டை", "Mula" to "மூலம்",
            "Purva Ashadha" to "பூராடம்", "Uttara Ashadha" to "உத்திராடம்", "Shravana" to "திருவோணம்",
            "Dhanishta" to "அவிட்டம்", "Shatabhisha" to "சதயம்", "Purva Bhadrapada" to "பூரட்டாதி",
            "Uttara Bhadrapada" to "உத்திரட்டாதி", "Revati" to "ரேவதி"
        ),
        LanguageCode.TE to mapOf(
            "Ashwini" to "అశ్విని", "Bharani" to "భరణి", "Krittika" to "కృత్తిక", "Rohini" to "రోహిణి",
            "Mrigashira" to "మృగశిర", "Ardra" to "ఆర్ద్ర", "Punarvasu" to "పునర్వసు", "Pushya" to "పుష్యమి",
            "Ashlesha" to "ఆశ్లేష", "Magha" to "మఖ", "Purva Phalguni" to "పుబ్బ",
            "Uttara Phalguni" to "ఉత్తర", "Hasta" to "హస్త", "Chitra" to "చిత్త", "Swati" to "స్వాతి",
            "Vishakha" to "విశాఖ", "Anuradha" to "అనూరాధ", "Jyeshtha" to "జ్యేష్ఠ", "Mula" to "మూల",
            "Purva Ashadha" to "పూర్వాషాఢ", "Uttara Ashadha" to "ఉత్తరాషాఢ", "Shravana" to "శ్రవణం",
            "Dhanishta" to "ధనిష్ఠ", "Shatabhisha" to "శతభిషం", "Purva Bhadrapada" to "పూర్వాభాద్ర",
            "Uttara Bhadrapada" to "ఉత్తరాభాద్ర", "Revati" to "రేవతి"
        ),
        LanguageCode.MR to mapOf(
            "Ashwini" to "अश्विनी", "Bharani" to "भरणी", "Krittika" to "कृत्तिका", "Rohini" to "रोहिणी",
            "Mrigashira" to "मृगशीर्ष", "Ardra" to "आर्द्रा", "Punarvasu" to "पुनर्वसू", "Pushya" to "पुष्य",
            "Ashlesha" to "आश्लेषा", "Magha" to "मघा", "Purva Phalguni" to "पूर्वा फाल्गुनी",
            "Uttara Phalguni" to "उत्तरा फाल्गुनी", "Hasta" to "हस्त", "Chitra" to "चित्रा", "Swati" to "स्वाती",
            "Vishakha" to "विशाखा", "Anuradha" to "अनुराधा", "Jyeshtha" to "ज्येष्ठा", "Mula" to "मूळ",
            "Purva Ashadha" to "पूर्वाषाढा", "Uttara Ashadha" to "उत्तराषाढा", "Shravana" to "श्रवण",
            "Dhanishta" to "धनिष्ठा", "Shatabhisha" to "शततारका", "Purva Bhadrapada" to "पूर्वा भाद्रपदा",
            "Uttara Bhadrapada" to "उत्तरा भाद्रपदा", "Revati" to "रेवती"
        ),
        LanguageCode.GU to mapOf(
            "Ashwini" to "અશ્વિની", "Bharani" to "ભરણી", "Krittika" to "કૃત્તિકા", "Rohini" to "રોહિણી",
            "Mrigashira" to "મૃગશીર્ષ", "Ardra" to "આર્દ્રા", "Punarvasu" to "પુનર્વસુ", "Pushya" to "પુષ્ય",
            "Ashlesha" to "આશ્લેષા", "Magha" to "મઘા", "Purva Phalguni" to "પૂર્વા ફાલ્ગુની",
            "Uttara Phalguni" to "ઉત્તરા ફાલ્ગુની", "Hasta" to "હસ્ત", "Chitra" to "ચિત્રા", "Swati" to "સ્વાતિ",
            "Vishakha" to "વિશાખા", "Anuradha" to "અનુરાધા", "Jyeshtha" to "જ્યેષ્ઠા", "Mula" to "મૂળ",
            "Purva Ashadha" to "પૂર્વાષાઢા", "Uttara Ashadha" to "ઉત્તરાષાઢા", "Shravana" to "શ્રવણ",
            "Dhanishta" to "ધનિષ્ઠા", "Shatabhisha" to "શતભિષા", "Purva Bhadrapada" to "પૂર્વા ભાદ્રપદા",
            "Uttara Bhadrapada" to "ઉત્તરા ભાદ્રપદા", "Revati" to "રેવતી"
        ),
        LanguageCode.KN to mapOf(
            "Ashwini" to "ಅಶ್ವಿನಿ", "Bharani" to "ಭರಣಿ", "Krittika" to "ಕೃತ್ತಿಕಾ", "Rohini" to "ರೋಹಿಣಿ",
            "Mrigashira" to "ಮೃಗಶಿರ", "Ardra" to "ಆರ್ದ್ರಾ", "Punarvasu" to "ಪುನರ್ವಸು", "Pushya" to "ಪುಷ್ಯ",
            "Ashlesha" to "ಆಶ್ಲೇಷ", "Magha" to "ಮಘಾ", "Purva Phalguni" to "ಪೂರ್ವ ಫಾಲ್ಗುಣಿ",
            "Uttara Phalguni" to "ಉತ್ತರ ಫಾಲ್ಗುಣಿ", "Hasta" to "ಹಸ್ತ", "Chitra" to "ಚಿತ್ರಾ", "Swati" to "ಸ್ವಾತಿ",
            "Vishakha" to "ವಿಶಾಖ", "Anuradha" to "ಅನುರಾಧ", "Jyeshtha" to "ಜ್ಯೇಷ್ಠ", "Mula" to "ಮೂಲ",
            "Purva Ashadha" to "ಪೂರ್ವಾಷಾಢ", "Uttara Ashadha" to "ಉತ್ತರಾಷಾಢ", "Shravana" to "ಶ್ರವಣ",
            "Dhanishta" to "ಧನಿಷ್ಠ", "Shatabhisha" to "ಶತಭಿಷ", "Purva Bhadrapada" to "ಪೂರ್ವಾಭಾದ್ರ",
            "Uttara Bhadrapada" to "ಉತ್ತರಾಭಾದ್ರ", "Revati" to "ರೇವತಿ"
        ),
        LanguageCode.ML to mapOf(
            "Ashwini" to "അശ്വതി", "Bharani" to "ഭരണി", "Krittika" to "കാർത്തിക", "Rohini" to "രോഹിണി",
            "Mrigashira" to "മകയിരം", "Ardra" to "തിരുവാതിര", "Punarvasu" to "പുണർതം", "Pushya" to "പൂയം",
            "Ashlesha" to "ആയില്യം", "Magha" to "മകം", "Purva Phalguni" to "പൂരം",
            "Uttara Phalguni" to "ഉത്രം", "Hasta" to "അത്തം", "Chitra" to "ചിത്തിര", "Swati" to "ചോതി",
            "Vishakha" to "വിശാഖം", "Anuradha" to "അനിഴം", "Jyeshtha" to "തൃക്കേട്ട", "Mula" to "മൂലം",
            "Purva Ashadha" to "പൂരാടം", "Uttara Ashadha" to "ഉത്രാടം", "Shravana" to "തിരുവോണം",
            "Dhanishta" to "അവിട്ടം", "Shatabhisha" to "ചതയം", "Purva Bhadrapada" to "പൂരുരുട്ടാതി",
            "Uttara Bhadrapada" to "ഉത്തൃട്ടാതി", "Revati" to "രേവതി"
        ),
        LanguageCode.PA to mapOf(
            "Ashwini" to "ਅਸ਼ਵਨੀ", "Bharani" to "ਭਰਣੀ", "Krittika" to "ਕ੍ਰਿਤਿਕਾ", "Rohini" to "ਰੋਹਿਣੀ",
            "Mrigashira" to "ਮ੍ਰਿਗਸ਼ਿਰਾ", "Ardra" to "ਆਰਦਰਾ", "Punarvasu" to "ਪੁਨਰਵਸੂ", "Pushya" to "ਪੁਸ਼ਯ",
            "Ashlesha" to "ਆਸ਼ਲੇਸ਼ਾ", "Magha" to "ਮਘਾ", "Purva Phalguni" to "ਪੂਰਵਾ ਫਾਲਗੁਨੀ",
            "Uttara Phalguni" to "ਉੱਤਰਾ ਫਾਲਗੁਨੀ", "Hasta" to "ਹਸਤ", "Chitra" to "ਚਿਤਰਾ", "Swati" to "ਸਵਾਤੀ",
            "Vishakha" to "ਵਿਸ਼ਾਖਾ", "Anuradha" to "ਅਨੁਰਾਧਾ", "Jyeshtha" to "ਜਯੇਸ਼ਠਾ", "Mula" to "ਮੂਲ",
            "Purva Ashadha" to "ਪੂਰਵਾਸ਼ਾਢਾ", "Uttara Ashadha" to "ਉੱਤਰਾਸ਼ਾਢਾ", "Shravana" to "ਸ਼੍ਰਵਣ",
            "Dhanishta" to "ਧਨਿਸ਼ਠਾ", "Shatabhisha" to "ਸ਼ਤਭਿਸ਼ਾ", "Purva Bhadrapada" to "ਪੂਰਵਾ ਭਾਦਰਪਦਾ",
            "Uttara Bhadrapada" to "ਉੱਤਰਾ ਭਾਦਰਪਦਾ", "Revati" to "ਰੇਵਤੀ"
        ),
        LanguageCode.OR to mapOf(
            "Ashwini" to "ଅଶ୍ୱିନୀ", "Bharani" to "ଭରଣୀ", "Krittika" to "କୃତ୍ତିକା", "Rohini" to "ରୋହିଣୀ",
            "Mrigashira" to "ମୃଗଶିରା", "Ardra" to "ଆର୍ଦ୍ରା", "Punarvasu" to "ପୁନର୍ବସୁ", "Pushya" to "ପୁଷ୍ୟା",
            "Ashlesha" to "ଅଶ୍ଳେଷା", "Magha" to "ମଘା", "Purva Phalguni" to "ପୂର୍ବା ଫାଲ୍‌ଗୁନୀ",
            "Uttara Phalguni" to "ଉତ୍ତରା ଫାଲ୍‌ଗୁନୀ", "Hasta" to "ହସ୍ତା", "Chitra" to "ଚିତ୍ରା", "Swati" to "ସ୍ୱାତୀ",
            "Vishakha" to "ବିଶାଖା", "Anuradha" to "ଅନୁରାଧା", "Jyeshtha" to "ଜ୍ୟେଷ୍ଠା", "Mula" to "ମୂଳା",
            "Purva Ashadha" to "ପୂର୍ବାଷାଢ଼ା", "Uttara Ashadha" to "ଉତ୍ତରାଷାଢ଼ା", "Shravana" to "ଶ୍ରବଣା",
            "Dhanishta" to "ଧନିଷ୍ଠା", "Shatabhisha" to "ଶତଭିଷା", "Purva Bhadrapada" to "ପୂର୍ବଭାଦ୍ରପଦ",
            "Uttara Bhadrapada" to "ଉତ୍ତରଭାଦ୍ରପଦ", "Revati" to "ରେବତୀ"
        ),
        LanguageCode.AS to mapOf(
            "Ashwini" to "অশ্বিনী", "Bharani" to "ভৰণী", "Krittika" to "কৃত্তিকা", "Rohini" to "ৰোহিণী",
            "Mrigashira" to "মৃগশিৰা", "Ardra" to "আৰ্দ্ৰা", "Punarvasu" to "পুনৰ্বসু", "Pushya" to "পুষ্যা",
            "Ashlesha" to "অশ্লেষা", "Magha" to "মঘা", "Purva Phalguni" to "পূৰ্বফাল্গুনী",
            "Uttara Phalguni" to "উত্তৰফাল্গুনী", "Hasta" to "হস্তা", "Chitra" to "চিত্ৰা", "Swati" to "স্বাতী",
            "Vishakha" to "বিশাখা", "Anuradha" to "অনুৰাধা", "Jyeshtha" to "জ্যেষ্ঠা", "Mula" to "মূলা",
            "Purva Ashadha" to "পূৰ্বাষাঢ়া", "Uttara Ashadha" to "উত্তৰাষাঢ়া", "Shravana" to "শ্ৰৱণা",
            "Dhanishta" to "ধনিষ্ঠা", "Shatabhisha" to "শতভিষা", "Purva Bhadrapada" to "পূৰ্বভাদ্ৰপদ",
            "Uttara Bhadrapada" to "উত্তৰভাদ্ৰপদ", "Revati" to "ৰেৱতী"
        ),
        LanguageCode.UR to mapOf(
            "Ashwini" to "اشونی", "Bharani" to "بھرنی", "Krittika" to "کرتیکا", "Rohini" to "روہنی",
            "Mrigashira" to "مرگ شرا", "Ardra" to "آردرا", "Punarvasu" to "پونرو سو", "Pushya" to "پشیا",
            "Ashlesha" to "اشلیشا", "Magha" to "مگھا", "Purva Phalguni" to "پوروا پھالگنی",
            "Uttara Phalguni" to "اترا پھالگنی", "Hasta" to "ہست", "Chitra" to "چترا", "Swati" to "سواتی",
            "Vishakha" to "وشاکھا", "Anuradha" to "انورادھا", "Jyeshtha" to "جیشٹھا", "Mula" to "مول",
            "Purva Ashadha" to "پوروا اشاڑھا", "Uttara Ashadha" to "اترا اشاڑھا", "Shravana" to "شرون",
            "Dhanishta" to "دھنشٹھا", "Shatabhisha" to "شت بھشا", "Purva Bhadrapada" to "پوروا بھادرپد",
            "Uttara Bhadrapada" to "اترا بھادرپد", "Revati" to "ریوتی"
        ),
        LanguageCode.AR to mapOf(
            "Ashwini" to "أشويني", "Bharani" to "بهاراني", "Krittika" to "كريتيكا", "Rohini" to "روهيني",
            "Mrigashira" to "مريغاشيرا", "Ardra" to "أردرا", "Punarvasu" to "بونارفاسو", "Pushya" to "بوشيا",
            "Ashlesha" to "أشليشا", "Magha" to "ماغا", "Purva Phalguni" to "بورفا فالغوني",
            "Uttara Phalguni" to "أوتارا فالغوني", "Hasta" to "هاستا", "Chitra" to "تشيترا", "Swati" to "سواتي",
            "Vishakha" to "فيشاكها", "Anuradha" to "أنورادها", "Jyeshtha" to "جييشتها", "Mula" to "مولا",
            "Purva Ashadha" to "بورفا أشادها", "Uttara Ashadha" to "أوتارا أشادها", "Shravana" to "شرافانا",
            "Dhanishta" to "دهانيشتا", "Shatabhisha" to "شاتابيشا", "Purva Bhadrapada" to "بورفا بهادرابادا",
            "Uttara Bhadrapada" to "أوتارا بهادرابادا", "Revati" to "ريفاتي"
        )
    )

    val tithiBases: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Pratipada" to "प्रतिपदा", "Dwitiya" to "द्वितीया", "Tritiya" to "तृतीया", "Chaturthi" to "चतुर्थी",
            "Panchami" to "पंचमी", "Shashthi" to "षष्ठी", "Saptami" to "सप्तमी", "Ashtami" to "अष्टमी",
            "Navami" to "नवमी", "Dashami" to "दशमी", "Ekadashi" to "एकादशी", "Dwadashi" to "द्वादशी",
            "Trayodashi" to "त्रयोदशी", "Chaturdashi" to "चतुर्दशी", "Purnima" to "पूर्णिमा", "Amavasya" to "अमावस्या"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Pratipada" to "Pratipada", "Dwitiya" to "Dwitiya", "Tritiya" to "Tritiya", "Chaturthi" to "Chaturthi",
            "Panchami" to "Panchami", "Shashthi" to "Shashthi", "Saptami" to "Saptami", "Ashtami" to "Ashtami",
            "Navami" to "Navami", "Dashami" to "Dashami", "Ekadashi" to "Ekadashi", "Dwadashi" to "Dwadashi",
            "Trayodashi" to "Trayodashi", "Chaturdashi" to "Chaturdashi", "Purnima" to "Purnima", "Amavasya" to "Amavasya"
        ),
        LanguageCode.BN to mapOf(
            "Pratipada" to "প্রতিপদ", "Dwitiya" to "দ্বিতীয়া", "Tritiya" to "তৃতীয়া", "Chaturthi" to "চতুর্থী",
            "Panchami" to "পঞ্চমী", "Shashthi" to "ষষ্ঠী", "Saptami" to "সপ্তমী", "Ashtami" to "অষ্টমী",
            "Navami" to "নবমী", "Dashami" to "দশমী", "Ekadashi" to "একাদশী", "Dwadashi" to "দ্বাদশী",
            "Trayodashi" to "ত্রয়োদশী", "Chaturdashi" to "চতুর্দশী", "Purnima" to "পূর্ণিমা", "Amavasya" to "অমাবস্যা"
        ),
        LanguageCode.TA to mapOf(
            "Pratipada" to "பிரதமை", "Dwitiya" to "துவிதியை", "Tritiya" to "திருதியை", "Chaturthi" to "சதுர்த்தி",
            "Panchami" to "பஞ்சமி", "Shashthi" to "சஷ்டி", "Saptami" to "சப்தமி", "Ashtami" to "அஷ்டமி",
            "Navami" to "நவமி", "Dashami" to "தசமி", "Ekadashi" to "ஏகாதசி", "Dwadashi" to "துவாதசி",
            "Trayodashi" to "திரயோதசி", "Chaturdashi" to "சதுர்த்தசி", "Purnima" to "பௌர்ணமி", "Amavasya" to "அமாவாசை"
        ),
        LanguageCode.TE to mapOf(
            "Pratipada" to "పాడ్యమి", "Dwitiya" to "విదియ", "Tritiya" to "తదియ", "Chaturthi" to "చవితి",
            "Panchami" to "పంచమి", "Shashthi" to "షష్ఠి", "Saptami" to "సప్తమి", "Ashtami" to "అష్టమి",
            "Navami" to "నవమి", "Dashami" to "దశమి", "Ekadashi" to "ఏకాదశి", "Dwadashi" to "ద్వాదశి",
            "Trayodashi" to "త్రయోదశి", "Chaturdashi" to "చతుర్దశి", "Purnima" to "పూర్ణిమ", "Amavasya" to "అమావాస్య"
        ),
        LanguageCode.MR to mapOf(
            "Pratipada" to "प्रतिपदा", "Dwitiya" to "द्वितीया", "Tritiya" to "तृतीया", "Chaturthi" to "चतुर्थी",
            "Panchami" to "पंचमी", "Shashthi" to "षष्ठी", "Saptami" to "सप्तमी", "Ashtami" to "अष्टमी",
            "Navami" to "नवमी", "Dashami" to "दशमी", "Ekadashi" to "एकादशी", "Dwadashi" to "द्वादशी",
            "Trayodashi" to "त्रयोदशी", "Chaturdashi" to "चतुर्दशी", "Purnima" to "पौर्णिमा", "Amavasya" to "अमावस्या"
        ),
        LanguageCode.GU to mapOf(
            "Pratipada" to "પડવો", "Dwitiya" to "બીજ", "Tritiya" to "ત્રીજ", "Chaturthi" to "ચોથ",
            "Panchami" to "પાંચમ", "Shashthi" to "છઠ્ઠ", "Saptami" to "સાતમ", "Ashtami" to "આઠમ",
            "Navami" to "નોમ", "Dashami" to "દશમ", "Ekadashi" to "અગિયારસ", "Dwadashi" to "બારસ",
            "Trayodashi" to "તેરસ", "Chaturdashi" to "ચૌદશ", "Purnima" to "પૂનમ", "Amavasya" to "અમાસ"
        ),
        LanguageCode.KN to mapOf(
            "Pratipada" to "ಪಾಡ್ಯ", "Dwitiya" to "ಬಿದಿಗೆ", "Tritiya" to "ತದಿಗೆ", "Chaturthi" to "ಚತುರ್ಥಿ",
            "Panchami" to "ಪಂಚಮಿ", "Shashthi" to "ಷಷ್ಠಿ", "Saptami" to "ಸಪ್ತಮಿ", "Ashtami" to "ಅಷ್ಟಮಿ",
            "Navami" to "ನವಮಿ", "Dashami" to "ದಶಮಿ", "Ekadashi" to "ಏಕಾದಶಿ", "Dwadashi" to "ದ್ವಾದಶಿ",
            "Trayodashi" to "ತ್ರಯೋದಶಿ", "Chaturdashi" to "ಚತುರ್ದಶಿ", "Purnima" to "ಹುಣ್ಣಿಮೆ", "Amavasya" to "ಅಮಾವಾಸ್ಯೆ"
        ),
        LanguageCode.ML to mapOf(
            "Pratipada" to "പ്രതിപദം", "Dwitiya" to "ദ്വിതീയ", "Tritiya" to "തൃതീയ", "Chaturthi" to "ചതുർത്ഥി",
            "Panchami" to "പഞ്ചമി", "Shashthi" to "ഷഷ്ഠി", "Saptami" to "സപ്തമി", "Ashtami" to "അഷ്ടമി",
            "Navami" to "നവമി", "Dashami" to "ദശമി", "Ekadashi" to "ഏകാദശി", "Dwadashi" to "ദ്വാദശി",
            "Trayodashi" to "ത്രയോദശി", "Chaturdashi" to "ചതുർദ്ദശി", "Purnima" to "പൗർണ്ണമി", "Amavasya" to "അമാവാസി"
        ),
        LanguageCode.PA to mapOf(
            "Pratipada" to "ਪ੍ਰਤਿਪਦਾ", "Dwitiya" to "ਦਵਿਤੀਆ", "Tritiya" to "ਤ੍ਰਿਤੀਆ", "Chaturthi" to "ਚਤੁਰਥੀ",
            "Panchami" to "ਪੰਚਮੀ", "Shashthi" to "ਸ਼ਸ਼ਠੀ", "Saptami" to "ਸਪਤਮੀ", "Ashtami" to "ਅਸ਼ਟਮੀ",
            "Navami" to "ਨੌਮੀ", "Dashami" to "ਦਸਮੀ", "Ekadashi" to "ਏਕਾਦਸ਼ੀ", "Dwadashi" to "ਦਵਾਦਸ਼ੀ",
            "Trayodashi" to "ਤ੍ਰਯੋਦਸ਼ੀ", "Chaturdashi" to "ਚਤੁਰਦਸ਼ੀ", "Purnima" to "ਪੂਰਨਮਾਸ਼ੀ", "Amavasya" to "ਮੱਸਿਆ"
        ),
        LanguageCode.OR to mapOf(
            "Pratipada" to "ପ୍ରତିପଦା", "Dwitiya" to "ଦ୍ୱିତୀୟା", "Tritiya" to "ତୃତୀୟା", "Chaturthi" to "ଚତୁର୍ଥୀ",
            "Panchami" to "ପଞ୍ଚମୀ", "Shashthi" to "ଷଷ୍ଠୀ", "Saptami" to "ସପ୍ତମୀ", "Ashtami" to "ଅଷ୍ଟମୀ",
            "Navami" to "ନବମୀ", "Dashami" to "ଦଶମୀ", "Ekadashi" to "ଏକାଦଶୀ", "Dwadashi" to "ଦ୍ୱାଦଶୀ",
            "Trayodashi" to "ତ୍ରୟୋଦଶୀ", "Chaturdashi" to "ଚତୁର୍ଦ୍ଦଶୀ", "Purnima" to "ପୂର୍ଣ୍ଣିମା", "Amavasya" to "ଅମାବାସ୍ୟା"
        ),
        LanguageCode.AS to mapOf(
            "Pratipada" to "প্ৰতিপদ", "Dwitiya" to "দ্বিতীয়া", "Tritiya" to "তৃতীয়া", "Chaturthi" to "চতুৰ্থী",
            "Panchami" to "পঞ্চমী", "Shashthi" to "ষষ্ঠী", "Saptami" to "সপ্তমী", "Ashtami" to "অষ্টমী",
            "Navami" to "নৱমী", "Dashami" to "দশমী", "Ekadashi" to "একাদশী", "Dwadashi" to "দ্বাদশী",
            "Trayodashi" to "ত্ৰয়োদশী", "Chaturdashi" to "চতুৰ্দশী", "Purnima" to "পূৰ্ণিমা", "Amavasya" to "অমাৱস্যা"
        ),
        LanguageCode.UR to mapOf(
            "Pratipada" to "پرتی پدا", "Dwitiya" to "دویتیا", "Tritiya" to "ترتیا", "Chaturthi" to "چترتھی",
            "Panchami" to "پنچمی", "Shashthi" to "ششتھی", "Saptami" to "سپتمی", "Ashtami" to "اشٹمی",
            "Navami" to "نومی", "Dashami" to "دشمی", "Ekadashi" to "ایکادشی", "Dwadashi" to "دوادشی",
            "Trayodashi" to "تریودشی", "Chaturdashi" to "چتردشی", "Purnima" to "پورنیما", "Amavasya" to "اماوسیا"
        ),
        LanguageCode.AR to mapOf(
            "Pratipada" to "براتيبادا", "Dwitiya" to "دفيتيا", "Tritiya" to "تريتيا", "Chaturthi" to "تشاتورثي",
            "Panchami" to "بانتشامي", "Shashthi" to "شاشتي", "Saptami" to "سابتامي", "Ashtami" to "أشتامي",
            "Navami" to "نافامي", "Dashami" to "داشامي", "Ekadashi" to "إيكاداشي", "Dwadashi" to "دفاداشي",
            "Trayodashi" to "ترايوداشي", "Chaturdashi" to "تشاتورداشي", "Purnima" to "اكتمال القمر (بورنيما)", "Amavasya" to "المحاق (أمافاسيا)"
        )
    )

    val choghadiyaNames: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("Amrit" to "अमृत", "Shubh" to "शुभ", "Labh" to "लाभ", "Char" to "चर", "Udveg" to "उद्वेग", "Kaal" to "काल", "Rog" to "रोग"),
        LanguageCode.HINGLISH to mapOf("Amrit" to "Amrit", "Shubh" to "Shubh", "Labh" to "Labh", "Char" to "Char", "Udveg" to "Udveg", "Kaal" to "Kaal", "Rog" to "Rog"),
        LanguageCode.BN to mapOf("Amrit" to "অমৃত", "Shubh" to "শুভ", "Labh" to "লাভ", "Char" to "চর", "Udveg" to "উদ্বেগ", "Kaal" to "কাল", "Rog" to "রোগ"),
        LanguageCode.TA to mapOf("Amrit" to "அமிர்தம்", "Shubh" to "சுபம்", "Labh" to "லாபம்", "Char" to "சரம்", "Udveg" to "உத்வேகம்", "Kaal" to "காலம்", "Rog" to "ரோகம்"),
        LanguageCode.TE to mapOf("Amrit" to "అమృతం", "Shubh" to "శుభం", "Labh" to "లాభం", "Char" to "చరం", "Udveg" to "ఉద్వేగం", "Kaal" to "కాలం", "Rog" to "రోగం"),
        LanguageCode.MR to mapOf("Amrit" to "अमृत", "Shubh" to "शुभ", "Labh" to "लाभ", "Char" to "चर", "Udveg" to "उद्वेग", "Kaal" to "काळ", "Rog" to "रोग"),
        LanguageCode.GU to mapOf("Amrit" to "અમૃત", "Shubh" to "શુભ", "Labh" to "લાભ", "Char" to "ચર", "Udveg" to "ઉદ્વેગ", "Kaal" to "કાળ", "Rog" to "રોગ"),
        LanguageCode.KN to mapOf("Amrit" to "ಅಮೃತ", "Shubh" to "ಶುಭ", "Labh" to "ಲಾಭ", "Char" to "ಚರ", "Udveg" to "ಉದ್ವೇಗ", "Kaal" to "ಕಾಲ", "Rog" to "ರೋಗ"),
        LanguageCode.ML to mapOf("Amrit" to "അമൃതം", "Shubh" to "ശുഭം", "Labh" to "ലാഭം", "Char" to "ചരം", "Udveg" to "ഉദ്വേഗം", "Kaal" to "കാലം", "Rog" to "രോഗം"),
        LanguageCode.PA to mapOf("Amrit" to "ਅੰਮ੍ਰਿਤ", "Shubh" to "ਸ਼ੁਭ", "Labh" to "ਲਾਭ", "Char" to "ਚਰ", "Udveg" to "ਉਦਵੇਗ", "Kaal" to "ਕਾਲ", "Rog" to "ਰੋਗ"),
        LanguageCode.OR to mapOf("Amrit" to "ଅମୃତ", "Shubh" to "ଶୁଭ", "Labh" to "ଲାଭ", "Char" to "ଚର", "Udveg" to "ଉଦ୍‌ବେଗ", "Kaal" to "କାଳ", "Rog" to "ରୋଗ"),
        LanguageCode.AS to mapOf("Amrit" to "অমৃত", "Shubh" to "শুভ", "Labh" to "লাভ", "Char" to "চৰ", "Udveg" to "উদ্বেগ", "Kaal" to "কাল", "Rog" to "ৰোগ"),
        LanguageCode.UR to mapOf("Amrit" to "امرت", "Shubh" to "شبھ", "Labh" to "لابھ", "Char" to "چر", "Udveg" to "ادویگ", "Kaal" to "کال", "Rog" to "روگ"),
        LanguageCode.AR to mapOf("Amrit" to "أمريت (رحيق)", "Shubh" to "شوبھ (ميمون)", "Labh" to "لابھ (ربح)", "Char" to "تشار (حركة)", "Udveg" to "أودفيغ (قلق)", "Kaal" to "كال (عائق)", "Rog" to "روغ (توتر)")
    )

    val gowriNames: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("Uthi" to "उथी", "Amirdha" to "अमृता", "Labha" to "लाभा", "Sugam" to "सुखम्", "Dhana" to "धना", "Roga" to "रोगा", "Visha" to "विषा", "Sorah" to "शोरा"),
        LanguageCode.TA to mapOf("Uthi" to "உத்தி", "Amirdha" to "அமிர்தம்", "Labha" to "லாபம்", "Sugam" to "சுகம்", "Dhana" to "தனம்", "Roga" to "ரோகம்", "Visha" to "விஷம்", "Sorah" to "சோரம்"),
        LanguageCode.TE to mapOf("Uthi" to "ఉత్తి", "Amirdha" to "అమృతం", "Labha" to "లాభం", "Sugam" to "సుఖం", "Dhana" to "ధనం", "Roga" to "రోగం", "Visha" to "విషం", "Sorah" to "శోర"),
        LanguageCode.KN to mapOf("Uthi" to "ಉತ್ತಿ", "Amirdha" to "ಅಮೃತ", "Labha" to "ಲಾಭ", "Sugam" to "ಸುಖ", "Dhana" to "ಧನ", "Roga" to "ರೋಗ", "Visha" to "ವಿಷ", "Sorah" to "ಶೋರ"),
        LanguageCode.ML to mapOf("Uthi" to "ഉത്തി", "Amirdha" to "അമൃതം", "Labha" to "ലാഭം", "Sugam" to "സുഖം", "Dhana" to "ധനം", "Roga" to "രോഗം", "Visha" to "വിഷം", "Sorah" to "ശോര"),
        LanguageCode.BN to mapOf("Uthi" to "উথি", "Amirdha" to "অমৃতা", "Labha" to "লাভা", "Sugam" to "সুখম", "Dhana" to "ধনা", "Roga" to "রোগা", "Visha" to "বিষা", "Sorah" to "শোরা"),
        LanguageCode.MR to mapOf("Uthi" to "उथी", "Amirdha" to "अमृता", "Labha" to "लाभा", "Sugam" to "सुखम", "Dhana" to "धना", "Roga" to "रोगा", "Visha" to "विषा", "Sorah" to "शोरा"),
        LanguageCode.GU to mapOf("Uthi" to "ઉથી", "Amirdha" to "અમૃતા", "Labha" to "લાભા", "Sugam" to "સુગમ", "Dhana" to "ધના", "Roga" to "રોગા", "Visha" to "વિષા", "Sorah" to "શોરા"),
        LanguageCode.PA to mapOf("Uthi" to "ਉਥੀ", "Amirdha" to "ਅਮ੍ਰਿਤਾ", "Labha" to "ਲਾਭਾ", "Sugam" to "ਸੁਗਮ", "Dhana" to "ਧਨਾ", "Roga" to "ਰੋਗਾ", "Visha" to "ਵਿਸ਼ਾ", "Sorah" to "ਸ਼ੋਰਾ"),
        LanguageCode.OR to mapOf("Uthi" to "ଉଥି", "Amirdha" to "ଅମୃତା", "Labha" to "ଲାଭା", "Sugam" to "ସୁଖମ", "Dhana" to "ଧନା", "Roga" to "ରୋଗା", "Visha" to "ବିଷା", "Sorah" to "ଶୋରା"),
        LanguageCode.AS to mapOf("Uthi" to "উথি", "Amirdha" to "অমৃতা", "Labha" to "লাভা", "Sugam" to "সুখম", "Dhana" to "ধনা", "Roga" to "ৰোগা", "Visha" to "বিষা", "Sorah" to "শোৰা"),
        LanguageCode.UR to mapOf("Uthi" to "اوتھی", "Amirdha" to "امرتا", "Labha" to "لابھا", "Sugam" to "سگم", "Dhana" to "دھنا", "Roga" to "روگا", "Visha" to "وشا", "Sorah" to "شورا"),
        LanguageCode.AR to mapOf("Uthi" to "أوثي", "Amirdha" to "أميردها", "Labha" to "لابها", "Sugam" to "سوغام", "Dhana" to "دهانا", "Roga" to "روغا", "Visha" to "فيشا", "Sorah" to "سورا")
    )

    val karanas: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("Bava" to "बव", "Balava" to "बालव", "Kaulava" to "कौलव", "Taitila" to "तैतिल", "Gara" to "गर", "Vanija" to "वणिज", "Vishti (Bhadra)" to "विष्टि (भद्रा)", "Kintughna" to "किंस्तुघ्न", "Shakuni" to "शकुनि", "Chatushpada" to "चतुष्पद", "Naga" to "नाग"),
        LanguageCode.BN to mapOf("Bava" to "বব", "Balava" to "বালব", "Kaulava" to "কৌলব", "Taitila" to "তৈতিল", "Gara" to "গর", "Vanija" to "বণিক", "Vishti (Bhadra)" to "বিষ্টি (ভদ্রা)", "Kintughna" to "কিন্তুঘ্ন", "Shakuni" to "শকুনি", "Chatushpada" to "চতুষ্পদ", "Naga" to "নাগ"),
        LanguageCode.TA to mapOf("Bava" to "பவம்", "Balava" to "பாலவம்", "Kaulava" to "கௌலவம்", "Taitila" to "தைதுலம்", "Gara" to "கரசை", "Vanija" to "வணிசை", "Vishti (Bhadra)" to "பத்திரை (விஷ்டி)", "Kintughna" to "கிம்ஸ்துக்னம்", "Shakuni" to "சகுனி", "Chatushpada" to "சதுஷ்பாதம்", "Naga" to "நாகவம்"),
        LanguageCode.TE to mapOf("Bava" to "బవ", "Balava" to "బాలవ", "Kaulava" to "కౌలవ", "Taitila" to "తైతుల", "Gara" to "గరజ", "Vanija" to "వణిజ", "Vishti (Bhadra)" to "విష్టి (భద్ర)", "Kintughna" to "కింస్తుఘ్న", "Shakuni" to "శకుని", "Chatushpada" to "చతుష్పాద", "Naga" to "నాగవ"),
        LanguageCode.MR to mapOf("Bava" to "बव", "Balava" to "बालव", "Kaulava" to "कौलव", "Taitila" to "तैतिल", "Gara" to "गर", "Vanija" to "वणिज", "Vishti (Bhadra)" to "विष्टी (भद्रा)", "Kintughna" to "किंस्तुघ्न", "Shakuni" to "शकुनी", "Chatushpada" to "चतुष्पाद", "Naga" to "नाग"),
        LanguageCode.GU to mapOf("Bava" to "બવ", "Balava" to "બાલવ", "Kaulava" to "કૌલવ", "Taitila" to "તૈતિલ", "Gara" to "ગર", "Vanija" to "વણિજ", "Vishti (Bhadra)" to "વિષ્ટિ (ભદ્રા)", "Kintughna" to "કિંસ્તુઘ્ન", "Shakuni" to "શકુનિ", "Chatushpada" to "ચતુષ્પદ", "Naga" to "નાગ"),
        LanguageCode.KN to mapOf("Bava" to "ಬವ", "Balava" to "ಬಾಲವ", "Kaulava" to "ಕೌಲವ", "Taitila" to "ತೈತಿಲ", "Gara" to "ಗರ", "Vanija" to "ವಣಿಜ", "Vishti (Bhadra)" to "ವಿಷ್ಟಿ (ಭದ್ರಾ)", "Kintughna" to "ಕಿಂಸ್ತುಘ್ನ", "Shakuni" to "ಶಕುನಿ", "Chatushpada" to "ಚತುಷ್ಪದ", "Naga" to "ನಾಗ"),
        LanguageCode.ML to mapOf("Bava" to "ബവം", "Balava" to "ബാലവം", "Kaulava" to "കൗലവം", "Taitila" to "തൈതിലം", "Gara" to "ഗരം", "Vanija" to "വണിജം", "Vishti (Bhadra)" to "വിഷ്ടി (ഭദ്ര)", "Kintughna" to "കിംസ്തുഘ്നം", "Shakuni" to "ശകുനി", "Chatushpada" to "ചതുഷ്പദം", "Naga" to "നാഗം"),
        LanguageCode.PA to mapOf("Bava" to "ਬਵ", "Balava" to "ਬਾਲਵ", "Kaulava" to "ਕੌਲਵ", "Taitila" to "ਤੈਤਿਲ", "Gara" to "ਗਰ", "Vanija" to "ਵਣਿਜ", "Vishti (Bhadra)" to "ਵਿਸ਼ਟੀ (ਭਦ੍ਰਾ)", "Kintughna" to "ਕਿੰਸਤੁਘਨ", "Shakuni" to "ਸ਼ਕੁਨੀ", "Chatushpada" to "ਚਤੁਸ਼ਪਦ", "Naga" to "ਨਾਗ"),
        LanguageCode.OR to mapOf("Bava" to "ବବ", "Balava" to "ବାଲବ", "Kaulava" to "କୌଲବ", "Taitila" to "ତୈତିଳ", "Gara" to "ଗର", "Vanija" to "ବଣିଜ", "Vishti (Bhadra)" to "ବିଷ୍ଟି (ଭଦ୍ରା)", "Kintughna" to "କିଂସ୍ତୁଘ୍ନ", "Shakuni" to "ଶକୁନି", "Chatushpada" to "ଚତୁଷ୍ପଦ", "Naga" to "ନାଗ"),
        LanguageCode.AS to mapOf("Bava" to "বৱ", "Balava" to "বালৱ", "Kaulava" to "কৌলৱ", "Taitila" to "তৈতিল", "Gara" to "গৰ", "Vanija" to "ৱণিজ", "Vishti (Bhadra)" to "ৱিষ্টি (ভদ্ৰা)", "Kintughna" to "কিংস্তুঘ্ন", "Shakuni" to "শকুনি", "Chatushpada" to "চতুষ্পদ", "Naga" to "নাগ"),
        LanguageCode.UR to mapOf("Bava" to "بو", "Balava" to "بالو", "Kaulava" to "کولو", "Taitila" to "تیتل", "Gara" to "گر", "Vanija" to "ونج", "Vishti (Bhadra)" to "وشتی (بھدرا)", "Kintughna" to "کستگھن", "Shakuni" to "شکنی", "Chatushpada" to "چتش پد", "Naga" to "ناگ"),
        LanguageCode.AR to mapOf("Bava" to "بافا", "Balava" to "بالافا", "Kaulava" to "كولافا", "Taitila" to "تايتيلا", "Gara" to "غارا", "Vanija" to "فانيجا", "Vishti (Bhadra)" to "فيشتي (بهادرا)", "Kintughna" to "كينتوغنا", "Shakuni" to "شاكوني", "Chatushpada" to "تشاتوشبادا", "Naga" to "ناغا")
    )

    val specialYogas: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "Sarvartha Siddhi Yoga" to "सर्वार्थ सिद्धि योग",
            "Amrit Siddhi Yoga" to "अमृत सिद्धि योग",
            "Ravi Yoga" to "रवि योग",
            "Guru Pushya Yoga" to "गुरु पुष्य योग",
            "Ekadashi Fasting" to "एकादशी व्रत"
        ),
        LanguageCode.HINGLISH to mapOf(
            "Sarvartha Siddhi Yoga" to "Sarvartha Siddhi Yoga",
            "Amrit Siddhi Yoga" to "Amrit Siddhi Yoga",
            "Ravi Yoga" to "Ravi Yoga",
            "Guru Pushya Yoga" to "Guru Pushya Yoga",
            "Ekadashi Fasting" to "Ekadashi Vrat"
        ),
        LanguageCode.BN to mapOf(
            "Sarvartha Siddhi Yoga" to "সর্বার্থ সিদ্ধি যোগ",
            "Amrit Siddhi Yoga" to "অমৃত সিদ্ধি যোগ",
            "Ravi Yoga" to "রবি যোগ",
            "Guru Pushya Yoga" to "গুরু পুষ্যা যোগ",
            "Ekadashi Fasting" to "একাদশী ব্রত"
        ),
        LanguageCode.TA to mapOf(
            "Sarvartha Siddhi Yoga" to "சர்வார்த்த சித்தி யோகம்",
            "Amrit Siddhi Yoga" to "அமிர்த சித்தி யோகம்",
            "Ravi Yoga" to "ரவி யோகம்",
            "Guru Pushya Yoga" to "குரு பூச யோகம்",
            "Ekadashi Fasting" to "ஏகாதசி விரதம்"
        ),
        LanguageCode.TE to mapOf(
            "Sarvartha Siddhi Yoga" to "సర్వార్థ సిద్ధి యోగం",
            "Amrit Siddhi Yoga" to "అమృత సిద్ధి యోగం",
            "Ravi Yoga" to "రవి యోగం",
            "Guru Pushya Yoga" to "గురు పుష్యమి యోగం",
            "Ekadashi Fasting" to "ఏకాదశి వ్రతం"
        ),
        LanguageCode.MR to mapOf(
            "Sarvartha Siddhi Yoga" to "सर्वार्थ सिद्धी योग",
            "Amrit Siddhi Yoga" to "अमृत सिद्धी योग",
            "Ravi Yoga" to "रवि योग",
            "Guru Pushya Yoga" to "गुरुपुष्यामृत योग",
            "Ekadashi Fasting" to "एकादशी व्रत"
        ),
        LanguageCode.GU to mapOf(
            "Sarvartha Siddhi Yoga" to "સર્વાર્થ સિદ્ધિ યોગ",
            "Amrit Siddhi Yoga" to "અમૃત સિદ્ધિ યોગ",
            "Ravi Yoga" to "રવિ યોગ",
            "Guru Pushya Yoga" to "ગુરુ પુષ્ય યોગ",
            "Ekadashi Fasting" to "અગિયારસ વ્રત"
        ),
        LanguageCode.KN to mapOf(
            "Sarvartha Siddhi Yoga" to "ಸರ್ವಾರ್ಥ ಸಿದ್ಧಿ ಯೋಗ",
            "Amrit Siddhi Yoga" to "ಅಮೃತ ಸಿದ್ಧಿ ಯೋಗ",
            "Ravi Yoga" to "ರವಿ ಯೋಗ",
            "Guru Pushya Yoga" to "ಗುರು ಪುಷ್ಯ ಯೋಗ",
            "Ekadashi Fasting" to "ಏಕಾದಶಿ ವ್ರತ"
        ),
        LanguageCode.ML to mapOf(
            "Sarvartha Siddhi Yoga" to "സർവ്വാർത്ഥ സിദ്ധി യോഗം",
            "Amrit Siddhi Yoga" to "അമൃത സിദ്ധി യോഗം",
            "Ravi Yoga" to "രവി യോഗം",
            "Guru Pushya Yoga" to "ഗുരു പൂയം യോഗം",
            "Ekadashi Fasting" to "ഏകാദശി വ്രതം"
        ),
        LanguageCode.PA to mapOf(
            "Sarvartha Siddhi Yoga" to "ਸਰਵਾਰਥ ਸਿੱਧੀ ਯੋਗ",
            "Amrit Siddhi Yoga" to "ਅੰਮ੍ਰਿਤ ਸਿੱਧੀ ਯੋਗ",
            "Ravi Yoga" to "ਰਵੀ ਯੋਗ",
            "Guru Pushya Yoga" to "ਗੁਰੂ ਪੁਸ਼ਯ ਯੋਗ",
            "Ekadashi Fasting" to "ਏਕਾਦਸ਼ੀ ਵਰਤ"
        ),
        LanguageCode.OR to mapOf(
            "Sarvartha Siddhi Yoga" to "ସର୍ବାର୍ଥ ସିଦ୍ଧି ଯୋଗ",
            "Amrit Siddhi Yoga" to "ଅମୃତ ସିଦ୍ଧି ଯୋଗ",
            "Ravi Yoga" to "ରବି ଯୋଗ",
            "Guru Pushya Yoga" to "ଗୁରୁ ପୁଷ୍ୟା ଯୋଗ",
            "Ekadashi Fasting" to "ଏକାଦଶୀ ବ୍ରତ"
        ),
        LanguageCode.AS to mapOf(
            "Sarvartha Siddhi Yoga" to "সৰ্বাৰ্থ সিদ্ধি যোগ",
            "Amrit Siddhi Yoga" to "অমৃত সিদ্ধি যোগ",
            "Ravi Yoga" to "ৰবি যোগ",
            "Guru Pushya Yoga" to "গুৰু পুষ্যা যোগ",
            "Ekadashi Fasting" to "একাদশী ব্ৰত"
        ),
        LanguageCode.UR to mapOf(
            "Sarvartha Siddhi Yoga" to "سروارتھ سدھی یوگ",
            "Amrit Siddhi Yoga" to "امرت سدھی یوگ",
            "Ravi Yoga" to "روی یوگ",
            "Guru Pushya Yoga" to "گرو پشیا یوگ",
            "Ekadashi Fasting" to "ایکادشی برت"
        ),
        LanguageCode.AR to mapOf(
            "Sarvartha Siddhi Yoga" to "سارفارثا سيدهي يوغا",
            "Amrit Siddhi Yoga" to "أمريت سيدهي يوغا",
            "Ravi Yoga" to "رافي يوغا",
            "Guru Pushya Yoga" to "غورو بوشيا يوغا",
            "Ekadashi Fasting" to "صيام إيكاداشي"
        )
    )

    val relations: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf("Self" to "स्वयं", "Me" to "मैं", "Partner" to "साथी / जीवनसाथी", "Spouse" to "जीवनसाथी", "Sibling" to "भाई / बहन", "Parent" to "माता / पिता", "Child" to "संतान", "Friend" to "मित्र", "Other" to "अन्य"),
        LanguageCode.HINGLISH to mapOf("Self" to "Self", "Me" to "Main", "Partner" to "Partner", "Spouse" to "Spouse", "Sibling" to "Sibling", "Parent" to "Parent", "Child" to "Child", "Friend" to "Friend", "Other" to "Other"),
        LanguageCode.BN to mapOf("Self" to "নিজ", "Me" to "আমি", "Partner" to "সঙ্গী", "Spouse" to "জীবনসঙ্গী", "Sibling" to "ভাই / বোন", "Parent" to "মা / বাবা", "Child" to "সন্তান", "Friend" to "বন্ধু", "Other" to "অন্যান্য"),
        LanguageCode.TA to mapOf("Self" to "சுயம்", "Me" to "நான்", "Partner" to "துணை", "Spouse" to "வாழ்க்கைத் துணை", "Sibling" to "சகோதரன் / சகோதரி", "Parent" to "பெற்றோர்", "Child" to "குழந்தை", "Friend" to "நண்பர்", "Other" to "மற்றவை"),
        LanguageCode.TE to mapOf("Self" to "స్వయం", "Me" to "నేను", "Partner" to "భాగస్వామి", "Spouse" to "జీవిత భాగస్వామి", "Sibling" to "సోదరుడు / సోదరి", "Parent" to "తల్లిదండ్రులు", "Child" to "సంతానం", "Friend" to "స్నేహితుడు", "Other" to "ఇతర"),
        LanguageCode.MR to mapOf("Self" to "स्वतः", "Me" to "मी", "Partner" to "जोडीदार", "Spouse" to "जीवनसाथी", "Sibling" to "भावंडे", "Parent" to "आई / वडील", "Child" to "अपत्य", "Friend" to "मित्र", "Other" to "इतर"),
        LanguageCode.GU to mapOf("Self" to "સ્વયં", "Me" to "હું", "Partner" to "સાથી", "Spouse" to "જીવનસાથી", "Sibling" to "ભાઈ / બહેન", "Parent" to "માતા / પિતા", "Child" to "સંતાન", "Friend" to "મિત્ર", "Other" to "અન્ય"),
        LanguageCode.KN to mapOf("Self" to "ಸ್ವಯಂ", "Me" to "ನಾನು", "Partner" to "ಸಂಗಾತಿ", "Spouse" to "ಜೀವನ ಸಂಗಾತಿ", "Sibling" to "ಸಹೋದರ / ಸಹೋದರಿ", "Parent" to "ಪೋಷಕರು", "Child" to "ಮಗು", "Friend" to "ಸ್ನೇಹಿತ", "Other" to "ಇತರ"),
        LanguageCode.ML to mapOf("Self" to "സ്വയം", "Me" to "ഞാൻ", "Partner" to "പങ്കാളി", "Spouse" to "ജീവിതപങ്കാളി", "Sibling" to "സഹോദരൻ / സഹോദരി", "Parent" to "മാതാപിതാക്കൾ", "Child" to "കുട്ടി", "Friend" to "സുഹൃത്ത്", "Other" to "മറ്റുള്ളവ"),
        LanguageCode.PA to mapOf("Self" to "ਖੁਦ", "Me" to "ਮੈਂ", "Partner" to "ਸਾਥੀ", "Spouse" to "ਜੀਵਨ ਸਾਥੀ", "Sibling" to "ਭੈਣ / ਭਰਾ", "Parent" to "ਮਾਤਾ / ਪਿਤਾ", "Child" to "ਬੱਚਾ", "Friend" to "ਦੋਸਤ", "Other" to "ਹੋਰ"),
        LanguageCode.OR to mapOf("Self" to "ସ୍ୱୟଂ", "Me" to "ମୁଁ", "Partner" to "ସାଥୀ", "Spouse" to "ଜୀବନସାଥୀ", "Sibling" to "ଭାଇ / ଭଉଣୀ", "Parent" to "ମାତା / ପିତା", "Child" to "ସନ୍ତାନ", "Friend" to "ବନ୍ଧୁ", "Other" to "ଅନ୍ୟାନ୍ୟ"),
        LanguageCode.AS to mapOf("Self" to "স্বয়ং", "Me" to "মই", "Partner" to "সংগী", "Spouse" to "জীৱন সংগী", "Sibling" to "ভাতৃ / ভগ্নী", "Parent" to "মাতৃ / পিতৃ", "Child" to "সন্তান", "Friend" to "বন্ধু", "Other" to "অন্যান্য"),
        LanguageCode.UR to mapOf("Self" to "خود", "Me" to "میں", "Partner" to "ساتھی", "Spouse" to "شریکِ حیات", "Sibling" to "بھائی / بہن", "Parent" to "والدین", "Child" to "اولاد", "Friend" to "دوست", "Other" to "دیگر"),
        LanguageCode.AR to mapOf("Self" to "الذات", "Me" to "أنا", "Partner" to "الشريك", "Spouse" to "الزوج / الزوجة", "Sibling" to "الأخ / الأخت", "Parent" to "الوالدان", "Child" to "الابن / الابنة", "Friend" to "صديق", "Other" to "أخرى")
    )

    val houseThemeSuffix: Map<LanguageCode, List<String>> = mapOf(
        LanguageCode.HI to listOf(
            "प्रथम भाव — तनु, व्यक्तित्व, स्वास्थ्य और जीवन-दृष्टि",
            "द्वितीय भाव — धन, कुटुंब, वाणी और संचित संपत्ति",
            "तृतीय भाव — पराक्रम, भाई-बहन, संवाद और प्रयास",
            "चतुर्थ भाव — सुख, माता, घर, भूमि और वाहन",
            "पंचम भाव — बुद्धि, रचनात्मकता, संतान और पूर्व पुण्य",
            "षष्ठ भाव — सेवा, अनुशासन, रोग और शत्रु शमन",
            "सप्तम भाव — विवाह, साझेदारी और सार्वजनिक संबंध",
            "अष्टम भाव — आयु, गूढ़ ज्ञान, रूपांतरण और साझा धन",
            "नवम भाव — धर्म, भाग्य, गुरु और उच्च ज्ञान",
            "दशम भाव — कर्म, करियर, प्रतिष्ठा और अधिकार",
            "एकादश भाव — लाभ, आय, इच्छापूर्ति और मित्र मंडल",
            "द्वादश भाव — व्यय, मोक्ष, आध्यात्म और विदेश यात्रा"
        ),
        LanguageCode.UR to listOf(
            "پہلا خانہ — شخصیت، صحت اور زندگی کا نقطۂ نظر",
            "دوسرا خانہ — دولت، خاندان اور گفتگو",
            "تیسرا خانہ — ہمت، بہن بھائی اور ابلاغ",
            "چوتھا خانہ — گھر، والدہ، سکون اور جائیداد",
            "پانچواں خانہ — ذہانت، تخلیق اور اولاد",
            "چھٹا خانہ — خدمت، صحت اور روزمرہ نظم و ضبط",
            "ساتواں خانہ — شادی، شراکت داری اور تعلقات",
            "آٹھواں خانہ — عمر، باطنی علم اور تبدیلی",
            "نواں خانہ — خوش بختی، حکمت اور طویل سفر",
            "دسواں خانہ — کیریئر، وقار اور اختیار",
            "گیارہواں خانہ — منافع، آمدنی اور سماجی حلقہ",
            "بارہواں خانہ — روحانیت، بیرون ملک اور باطنی سکون"
        ),
        LanguageCode.AR to listOf(
            "البيت الأول — الذات والشخصية والصحة والانطلاقة",
            "البيت الثاني — المال والعائلة والحديث والمدخرات",
            "البيت الثالث — الشجاعة والإخوة والتواصل والمبادرة",
            "البيت الرابع — المنزل والأم والسلام الداخلي والممتلكات",
            "البيت الخامس — الذكاء والإبداع والأبناء والبركة",
            "البيت السادس — الخدمة والانضباط اليومي والشفاء",
            "البيت السابع — الزواج والشراكات والعقود",
            "البيت الثامن — العمر والتحول العميق والموارد المشتركة",
            "البيت التاسع — الحكمة والحظ والسفر البعيد",
            "البيت العاشر — المهنة والسلطة والمكانة العامة",
            "البيت الحادي عشر — المكاسب والطموحات والشبكات",
            "البيت الثاني عشر — الروحانية والانعتاق والأسفار البعيدة"
        )
    )
}
