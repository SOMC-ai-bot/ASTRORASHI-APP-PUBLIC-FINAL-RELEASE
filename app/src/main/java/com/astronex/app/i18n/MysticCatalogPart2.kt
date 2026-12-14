package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode
import com.astronex.app.model.ReportCatalogueItem
import com.astronex.app.ui.screens.VedicToolItem

private data class ReportLocaleEntry(
    val title: String,
    val desc: String
)

private val reportEntries: Map<String, Map<LanguageCode, ReportLocaleEntry>> = mapOf(
    "life-insights" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("जीवन अंतर्दृष्टि व ब्रह्मांडीय ब्लूप्रिंट", "लग्न, चंद्र, षड्बल, सभी 12 भाव, D9, D10, SAV, KP, 120-वर्षीय दशा और जैमिनी उपायों का 10-अध्यायी पूर्ण डोजियर।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Life Insights & Cosmic Blueprint", "Lagna, Moon, Shadbala, 12 houses, D9, D10, SAV, KP aur 120-year Dasha ka 10-chapter Master Dossier."),
        LanguageCode.BN to ReportLocaleEntry("জীবন অন্তর্দৃষ্টি ও মহাজাগতিক ব্লুপ্রিন্ট", "লগ্ন, চন্দ্র, ষড়বল, ১২টি ভাব, D9, D10, SAV, KP এবং ১২০ বছরের দশা সহ ১০-অধ্যায়ের সম্পূর্ণ ডসিয়ার।"),
        LanguageCode.TA to ReportLocaleEntry("வாழ்க்கை நுண்ணறிவு & பிரபஞ்ச வரைபடம்", "லக்னம், சந்திரன், ஷட்பலம், 12 பாவங்கள், D9, D10 மற்றும் 120-ஆண்டு தசா அடங்கிய 10-அத்தியாய முழு அறிக்கை."),
        LanguageCode.TE to ReportLocaleEntry("జీవన అంతర్దృష్టి & విశ్వ బ్లూప్రింట్", "లగ్నం, చంద్రుడు, షడ్బలం, 12 భావాలు, D9, D10 మరియు 120-ఏళ్ల దశలతో 10-అధ్యాయాల పూర్తి నివేదిక."),
        LanguageCode.MR to ReportLocaleEntry("जीवन अंतर्दृष्टी व ब्रह्मांडीय आराखडा", "लग्न, चंद्र, षड्बल, १२ स्थाने, D9, D10, SAV आणि १२०-वर्षांची दशा यांचा १०-प्रकरणांचा संपूर्ण अहवाल."),
        LanguageCode.GU to ReportLocaleEntry("જીવન અંતર્દૃષ્ટિ અને બ્રહ્માંડીય બ્લુપ્રિન્ટ", "લગ્ન, ચંદ્ર, ષડ્બળ, ૧૨ ભાવ, D9, D10 અને ૧૨૦-વર્ષની દશા સાથેનો ૧૦-પ્રકરણનો સંપૂર્ણ રિપોર્ટ."),
        LanguageCode.KN to ReportLocaleEntry("ಜೀವನ ಒಳನೋಟ ಮತ್ತು ಬ್ರಹ್ಮಾಂಡ ನಕ್ಷೆ", "ಲಗ್ನ, ಚಂದ್ರ, ಷಡ್ಬಲ, 12 ಭಾವಗಳು, D9, D10 ಮತ್ತು 120 ವರ್ಷಗಳ ದಶಾ ಒಳಗೊಂಡ 10-ಅಧ್ಯಾಯದ ವರದಿ."),
        LanguageCode.ML to ReportLocaleEntry("ജീവിത ദർശനവും പ്രപഞ്ച ബ്ലൂപ്രിന്റും", "ലഗ്നം, ചന്ദ്രൻ, ഷഡ്ബലം, 12 ഭാവങ്ങൾ, D9, D10, 120 വർഷത്തെ ദശ എന്നിവ ഉൾപ്പെടുന്ന 10-അധ്യായ റിപ്പോർട്ട്."),
        LanguageCode.PA to ReportLocaleEntry("ਜੀਵਨ ਸੂਝ ਅਤੇ ਬ੍ਰਹਿਮੰਡੀ ਬਲੂਪ੍ਰਿੰਟ", "ਲਗਨ, ਚੰਦਰਮਾ, ਸ਼ਡਬਲ, 12 ਭਾਵ, D9, D10 ਅਤੇ 120-ਸਾਲਾ ਦਸ਼ਾ ਵਾਲੀ 10-ਅਧਿਆਏ ਦੀ ਪੂਰੀ ਰਿਪੋਰਟ।"),
        LanguageCode.OR to ReportLocaleEntry("ଜୀବନ ଅନ୍ତର୍ଦୃଷ୍ଟି ଓ ବ୍ରହ୍ମାଣ୍ଡ ବ୍ଲୁପ୍ରିଣ୍ଟ", "ଲଗ୍ନ, ଚନ୍ଦ୍ର, ଷଡ଼୍‌ବଳ, ୧୨ ଭାବ, D9, D10 ଏବଂ ୧୨୦-ବର୍ଷୀୟ ଦଶା ସହ ୧୦-ଅଧ୍ୟାୟର ସମ୍ପୂର୍ଣ୍ଣ ରିପୋର୍ଟ।"),
        LanguageCode.AS to ReportLocaleEntry("জীৱন অন্তৰ্দৃষ্টি আৰু মহাজাগতিক ব্লুপ্ৰিণ্ট", "লগ্ন, চন্দ্ৰ, ষড়বল, ১২টা ভাৱ, D9, D10 আৰু ১২০-বছৰীয়া দশাৰ ১০-অধ্যায়ৰ সম্পূৰ্ণ ৰিপ'ৰ্ট।"),
        LanguageCode.UR to ReportLocaleEntry("زندگی کی بصیرت اور کائناتی بلیو پرنٹ", "لگن، چاند، شدبل، 12 خانوں، D9، D10 اور 120 سالہ دشا پر مشتمل 10 ابواب کی مکمل دستاویز۔"),
        LanguageCode.AR to ReportLocaleEntry("رؤى الحياة والمخطط الكوني الشامل", "ملف شامل من 10 فصول يحلل الطالع والقمر وجميع البيوت الـ 12 وD9 وD10 وفترة 120 عاماً.")
    ),
    "love-marriage" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("प्रेम, विवाह व संबंध नियति", "सप्तम भाव, शुक्र, नवांश D9, उपपद लग्न, मंगल दोष और विवाह समय का 5-अध्यायी विश्लेषण।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Love, Marriage & Relational Destiny", "7th house, Venus, D9 Navamsa, Upapada Lagna aur shaadi ke shubh samay ka 5-chapter analysis."),
        LanguageCode.BN to ReportLocaleEntry("প্রেম, বিবাহ ও সম্পর্কের নিয়তি", "সপ্তম ভাব, শুক্র, নবাংশ D9, উপপদ লগ্ন ও বিবাহ সময়ের ৫-অধ্যায়ের বিশ্লেষণ।"),
        LanguageCode.TA to ReportLocaleEntry("காதல், திருமணம் & உறவு விதி", "7-ஆம் பாவம், சுக்கிரன், D9 நவாம்சம், செவ்வாய் நிலை மற்றும் திருமண காலம் குறித்த 5-அத்தியாய ஆய்வு."),
        LanguageCode.TE to ReportLocaleEntry("ప్రేమ, వివాహం & సంబంధాల విధి", "7వ భావం, శుక్రుడు, D9 నవాంశ, కుజ పరిశీలన మరియు వివాహ సమయ 5-అధ్యాయాల విశ్లేషణ."),
        LanguageCode.MR to ReportLocaleEntry("प्रेम, विवाह व नातेसंबंध नियती", "सप्तम स्थान, शुक्र, नवांश D9, उपपद लग्न आणि विवाह काळाचे ५-प्रकरणांचे विश्लेषण."),
        LanguageCode.GU to ReportLocaleEntry("પ્રેમ, લગ્ન અને સંબંધ ભાગ્ય", "સપ્તમ ભાવ, શુક્ર, નવાંશ D9, ઉપપદ લગ્ન અને લગ્ન સમયનું ૫-પ્રકરણનું વિશ્લેષણ."),
        LanguageCode.KN to ReportLocaleEntry("ಪ್ರೀತಿ, ವಿವಾಹ ಮತ್ತು ಸಂಬಂಧ ಭವಿಷ್ಯ", "7ನೇ ಭಾವ, ಶುಕ್ರ, ನವಾಂಶ D9 ಮತ್ತು ವಿವಾಹ ಕಾಲದ 5-ಅಧ್ಯಾಯಗಳ ವಿಶ್ಲೇಷಣೆ."),
        LanguageCode.ML to ReportLocaleEntry("പ്രണയം, വിവാഹം & ബന്ധ വിധി", "ഏഴാം ഭാവം, ശുക്രൻ, നവാംശം D9, വിവാഹ സമയം എന്നിവയുടെ 5-അധ്യായ വിശകലനം."),
        LanguageCode.PA to ReportLocaleEntry("ਪਿਆਰ, ਵਿਆਹ ਅਤੇ ਰਿਸ਼ਤਿਆਂ ਦੀ ਤਕਦੀਰ", "ਸੱਤਵੇਂ ਭਾਵ, ਸ਼ੁੱਕਰ, ਨਵਾਂਸ਼ D9 ਅਤੇ ਵਿਆਹ ਦੇ ਸਮੇਂ ਦਾ 5-ਅਧਿਆਏ ਦਾ ਵਿਸ਼ਲੇਸ਼ਣ।"),
        LanguageCode.OR to ReportLocaleEntry("ପ୍ରେମ, ବିବାହ ଓ ସମ୍ପର୍କ ଭାଗ୍ୟ", "ସପ୍ତମ ଭାବ, ଶୁକ୍ର, ନବାଂଶ D9 ଓ ବିବାହ ସମୟର ୫-ଅଧ୍ୟାୟ ବିଶ୍ଳେଷଣ।"),
        LanguageCode.AS to ReportLocaleEntry("প্ৰেম, বিবাহ আৰু সম্পৰ্কৰ ভাগ্য", "সপ্তম ভাৱ, শুক্ৰ, নৱাংশ D9 আৰু বিবাহ সময়ৰ ৫-অধ্যায়ৰ বিশ্লেষণ।"),
        LanguageCode.UR to ReportLocaleEntry("محبت، شادی اور تعلقات کا مقدر", "ساتویں خانے، زہرہ، D9 نوامش، مانگلک اور شادی کے وقت کا 5 ابواب پر مشتمل تجزیہ۔"),
        LanguageCode.AR to ReportLocaleEntry("الحب والزواج ومصير العلاقات", "تحليل من 5 فصول للبيت السابع والزهرة وD9 وأوقات الزواج وتناغم الشريك.")
    ),
    "career-wealth" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("करियर, धर्म व आर्थिक समृद्धि", "दशमांश D10, द्वितीय/एकादश धन भाव, षड्बल और पदोन्नति दशा का 5-अध्यायी ब्लूप्रिंट।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Career, Dharma & Financial Abundance", "Dasamsa D10 career blueprint, Dhana Bhavas, Shadbala aur promotion Dasha ka 5-chapter report."),
        LanguageCode.BN to ReportLocaleEntry("কর্মজীবন, ধর্ম ও অর্থনৈতিক সমৃদ্ধি", "দশমাংশ D10, দ্বিতীয় ও একাদশ ধন ভাব এবং পদোন্নতির দশা সময়ের ৫-অধ্যায়ের প্রতিবেদন।"),
        LanguageCode.TA to ReportLocaleEntry("தொழில், தர்மம் & பொருளாதார வளம்", "தசாம்சம் D10, 2/11 தன பாவங்கள் மற்றும் தசா கால தொழில் வளர்ச்சிக்கான 5-அத்தியாய ஆய்வு."),
        LanguageCode.TE to ReportLocaleEntry("కెరీర్, ధర్మం & ఆర్థిక సమృద్ధి", "దశాంశ D10 వృత్తి బ్లూప్రింట్, ధన భావాలు మరియు దశా కాల ఫలితాల 5-అధ్యాయాల నివేదిక."),
        LanguageCode.MR to ReportLocaleEntry("करिअर, धर्म व आर्थिक समृद्धी", "दशमांश D10, धन स्थान, षड्बल आणि प्रगतीच्या दशा काळाचे ५-प्रकरणांचे विश्लेषण."),
        LanguageCode.GU to ReportLocaleEntry("કારકિર્દી, ધર્મ અને આર્થિક સમૃદ્ધિ", "દશમાંશ D10, ધન ભાવ, ષડ્બળ અને દશા સમયનું ૫-પ્રકરણનું બ્લુપ્રિન્ટ."),
        LanguageCode.KN to ReportLocaleEntry("ವೃತ್ತಿ, ಧರ್ಮ ಮತ್ತು ಆರ್ಥಿಕ ಸಮೃದ್ಧಿ", "ದಶಾಂಶ D10 ವೃತ್ತಿ ನಕ್ಷೆ, ಧನ ಭಾವಗಳು ಮತ್ತು ದಶಾ ಕಾಲದ 5-ಅಧ್ಯಾಯಗಳ ವರದಿ."),
        LanguageCode.ML to ReportLocaleEntry("തൊഴിൽ, ധർമ്മം & സാമ്പത്തിക സമൃദ്ധി", "ദശാംശം D10, ധനഭാവങ്ങൾ, ദശാ കാലങ്ങൾ എന്നിവയുടെ 5-അധ്യായ കരിയർ ബ്ലൂപ്രിന്റ്."),
        LanguageCode.PA to ReportLocaleEntry("ਕਰੀਅਰ, ਧਰਮ ਅਤੇ ਆਰਥਿਕ ਖੁਸ਼ਹਾਲੀ", "ਦਸ਼ਾਂਸ਼ D10, ਧਨ ਭਾਵ, ਸ਼ਡਬਲ ਅਤੇ ਤਰੱਕੀ ਦੀ ਦਸ਼ਾ ਦਾ 5-ਅਧਿਆਏ ਦਾ ਬਲੂਪ੍ਰਿੰਟ।"),
        LanguageCode.OR to ReportLocaleEntry("କ୍ୟାରିଅର, ଧର୍ମ ଓ ଆର୍ଥିକ ସମୃଦ୍ଧି", "ଦଶମାଂଶ D10, ଧନ ଭାବ ଓ ଉନ୍ନତି ଦଶାର ୫-ଅଧ୍ୟାୟ ବ୍ଲୁପ୍ରିଣ୍ଟ।"),
        LanguageCode.AS to ReportLocaleEntry("কেৰিয়াৰ, ধৰ্ম আৰু আৰ্থিক সমৃদ্ধি", "দশমাংশ D10, ধন ভাৱ আৰু পদোন্নতি দশাৰ ৫-অধ্যায়ৰ ব্লুপ্ৰিণ্ট।"),
        LanguageCode.UR to ReportLocaleEntry("کیریئر، دھرم اور مالی خوشحالی", "دشامشا D10، دولت کے خانوں، شدبل اور ترقی کے ادوار کا 5 ابواب کا خاکہ۔"),
        LanguageCode.AR to ReportLocaleEntry("المسار المهني والوفرة المالية", "مخطط من 5 فصول لمسيرة العمل D10 وبيوت الثروة وتوقيت الترقيات.")
    ),
    "dosha-remedial" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("पूर्ण दोष एवं उपाय परीक्षण", "कालसर्प, शनि साढ़ेसाती, मंगल भंग, पितृ दोष और संतुलित वैदिक उपायों की 5-अध्यायी जांच।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Complete Dosha & Remedial Audit", "Kaal Sarp, Shani Sade Sati, Mangal Bhanga, Pitra Dosha aur balanced upayon ka 5-chapter audit."),
        LanguageCode.BN to ReportLocaleEntry("সম্পূর্ণ দোষ ও প্রতিকার পরীক্ষা", "কালসর্প, শনি সাড়েসাতি, মঙ্গল ভঙ্গ, পিতৃ দোষ ও সুষম প্রতিকারের ৫-অধ্যায়ের বিশ্লেষণ।"),
        LanguageCode.TA to ReportLocaleEntry("முழு தோஷ & பரிகார ஆய்வு", "கால சர்ப்பம், சனி சாடே சாதி, செவ்வாய் நிவர்த்தி மற்றும் பரிகாரங்களின் 5-அத்தியாய ஆய்வு."),
        LanguageCode.TE to ReportLocaleEntry("పూర్తి దోష & పరిహార పరీక్ష", "కాలసర్ప, శని సాడేసాతి, కుజ భంగ మరియు పితృ దోషాల 5-అధ్యాయాల పరిశీలన."),
        LanguageCode.MR to ReportLocaleEntry("संपूर्ण दोष व उपाय परीक्षण", "कालसर्प, साडेसाती, मंगळ भंग, पितृदोष आणि शास्त्रीय उपायांची ५-प्रकरणांची तपासणी."),
        LanguageCode.GU to ReportLocaleEntry("સંપૂર્ણ દોષ અને ઉપાય પરીક્ષણ", "કાલસર્પ, સાડાસાતી, મંગળ ભંગ, પિતૃ દોષ અને સંતુલિત ઉપાયોનું ૫-પ્રકરણનું ઓડિટ."),
        LanguageCode.KN to ReportLocaleEntry("ಸಂಪೂರ್ಣ ದೋಷ ಮತ್ತು ಪರಿಹಾರ ಪರೀಕ್ಷೆ", "ಕಾಲಸರ್ಪ, ಶನಿ ಸಾಡೇಸಾತಿ, ಕುಜ ಭಂಗ ಮತ್ತು ಪಿತೃ ದೋಷಗಳ 5-ಅಧ್ಯಾಯಗಳ ವಿಶ್ಲೇಷಣೆ."),
        LanguageCode.ML to ReportLocaleEntry("സമ്പൂർണ്ണ ദോഷ & പരിഹാര പരിശോധന", "കാളസർപ്പ, ശനി സാഡേസാതി, ചൊവ്വാദോഷ പരിശോധനയും സന്തുലിത പരിഹാരങ്ങളും."),
        LanguageCode.PA to ReportLocaleEntry("ਪੂਰਾ ਦੋਸ਼ ਅਤੇ ਉਪਾਅ ਆਡਿਟ", "ਕਾਲ ਸਰਪ, ਸ਼ਨੀ ਸਾੜ੍ਹਸਤੀ, ਮਾਂਗਲਿਕ ਭੰਗ, ਪਿਤਰ ਦੋਸ਼ ਅਤੇ ਸੰਤੁਲਿਤ ਉਪਾਵਾਂ ਦੀ 5-ਅਧਿਆਏ ਜਾਂਚ।"),
        LanguageCode.OR to ReportLocaleEntry("ସମ୍ପୂର୍ଣ୍ଣ ଦୋଷ ଓ ପ୍ରତিকার ପରୀକ୍ଷା", "କାଳସର୍ପ, ଶନି ସାଢ଼େସାତୀ, ମଙ୍ଗଳ ଭଙ୍ଗ, ପିତୃ ଦୋଷ ଓ ପ୍ରତିକାରର ୫-ଅଧ୍ୟାୟ ବିଶ୍ଳେଷଣ।"),
        LanguageCode.AS to ReportLocaleEntry("সম্পূৰ্ণ দোষ আৰু প্ৰতিকাৰ পৰীক্ষা", "কালসৰ্প, শনি সাৰেসাতী, মঙ্গল ভংগ, পিতৃ দোষ আৰু প্ৰতিকাৰৰ ৫-অধ্যায়ৰ পৰীক্ষা।"),
        LanguageCode.UR to ReportLocaleEntry("مکمل دوش اور تدابیر کا جائزہ", "کال سرپ، شنی ساڑھ ستی، مانگلک، پتر دوش اور متوازن روحانی تدابیر کا 5 ابواب کا جائزہ۔"),
        LanguageCode.AR to ReportLocaleEntry("تدقيق العوامل الفلكية والعلاجات", "تقييم من 5 فصول لكال ساربا وزحل ومانجليك مع توصيات وتوازنات فلكية متزنة.")
    ),
    "vimshottari-timeline" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("120-वर्षीय विंशोत्तरी दशा समयरेखा", "सभी 9 महादशाओं, सक्रिय अंतर्दशा, प्रत्यंतर दशा और दशा संधि का 5-अध्यायी क्रमबद्ध विवरण।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("120-Year Vimshottari Dasha Timeline", "Sabhi 9 Mahadashas, active Antardashas aur Dasha Sandhi ka 5-chapter roadmap."),
        LanguageCode.BN to ReportLocaleEntry("১২০ বছরের বিংশোত্তরী দশা সময়রেখা", "৯টি মহাদশা, সক্রিয় অন্তর্দশা, প্রত্যন্তর্দশা এবং দশা সন্ধির ৫-অধ্যায়ের ধারাবাহিক বিশ্লেষণ।"),
        LanguageCode.TA to ReportLocaleEntry("120-ஆண்டு விம்ஷோத்தரி தசா காலவரிசை", "9 மகாதசைகள், அந்தர்தசைகள் மற்றும் தசா சந்தி காலங்களின் 5-அத்தியாய முழு விவரம்."),
        LanguageCode.TE to ReportLocaleEntry("120-సంవత్సరాల వింశోత్తరి దశ కాలక్రమం", "9 మహాదశలు, అంతర్దశలు మరియు దశా సంధి కాలాల 5-అధ్యాయాల విశ్లేషణ."),
        LanguageCode.MR to ReportLocaleEntry("१२०-वर्षांची विंशोत्तरी दशा कालरेषा", "सर्व ९ महादशा, सक्रिय अंतर्दशा आणि दशा संधी यांचे ५-प्रकरणांचे क्रमबद्ध विश्लेषण."),
        LanguageCode.GU to ReportLocaleEntry("૧૨૦-વર્ષની વિંશોત્તરી દશા સમયરેખા", "તમામ ૯ મહાદશા, અંતર્દશા અને દશા સંધિનું ૫-પ્રકરણનું ક્રમબદ્ધ વિશ્લેષણ."),
        LanguageCode.KN to ReportLocaleEntry("120-ವರ್ಷದ ವಿಂಶೋತ್ತರಿ ದಶಾ ಕಾಲರೇಖೆ", "ಎಲ್ಲಾ 9 ಮಹಾದಶೆಗಳು, ಅಂತರ್ದಶೆಗಳು ಮತ್ತು ದಶಾ ಸಂಧಿಗಳ 5-ಅಧ್ಯಾಯಗಳ ವಿವರಣೆ."),
        LanguageCode.ML to ReportLocaleEntry("120-വർഷത്തെ വിംശോത്തരി ദശാ കാലരേഖ", "9 മഹാദശകൾ, അന്തർദശകൾ, ദശാസന്ധി എന്നിവയുടെ 5-അധ്യായ വിശദീകരണം."),
        LanguageCode.PA to ReportLocaleEntry("120-ਸਾਲਾ ਵਿੰਸ਼ੋਤਰੀ ਦਸ਼ਾ ਸਮਾਂ-ਰੇਖਾ", "ਸਾਰੀਆਂ 9 ਮਹਾਂਦਸ਼ਾਵਾਂ, ਅੰਤਰਦਸ਼ਾਵਾਂ ਅਤੇ ਦਸ਼ਾ ਸੰਧੀ ਦਾ 5-ਅਧਿਆਏ ਦਾ ਵੇਰਵਾ।"),
        LanguageCode.OR to ReportLocaleEntry("୧୨୦-ବର୍ଷୀୟ ବିଂଶୋତ୍ତରୀ ଦଶା ସମୟସୀମା", "ସମସ୍ତ ୯ ମହାଦଶା, ଅନ୍ତର୍ଦଶା ଓ ଦଶା ସନ୍ଧିର ୫-ଅଧ୍ୟାୟ ବିଶ୍ଳେଷଣ।"),
        LanguageCode.AS to ReportLocaleEntry("১২০-বছৰীয়া বিংশোত্তৰী দশা সময়ৰেখা", "সকলো ৯ মহাদশা, অন্তৰ্দশা আৰু দশা সন্ধিৰ ৫-অধ্যায়ৰ ক্ৰমিক বিশ্লেষণ।"),
        LanguageCode.UR to ReportLocaleEntry("120 سالہ ونشوتری دشا ٹائم لائن", "تمام 9 مہا دشاؤں، انتر دشاؤں اور دشا ساندھی کا 5 ابواب پر مشتمل سلسلہ وار نقشہ۔"),
        LanguageCode.AR to ReportLocaleEntry("الجدول الزمني لفترة داشا (120 عاماً)", "تحليل تسلسلي من 5 فصول لجميع الدورات التسع الكبرى والفرعية.")
    ),
    "gemstones-mantras" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("रत्न, रुद्राक्ष व पवित्र मंत्र", "त्रिकोण रत्न मार्गदर्शन, सावधानियां, रुद्राक्ष चयन और इष्ट देवता मंत्र साधना (4 अध्याय)।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Gemstones, Rudraksha & Sacred Mantras", "Trikona Ratna guidance, safety rules, Rudraksha aur personal Ishta Devata mantra (4 chapters)."),
        LanguageCode.BN to ReportLocaleEntry("রত্ন, রুদ্রাক্ষ ও পবিত্র মন্ত্র", "ত্রিকোণ রত্ন নির্দেশনা, সতর্কতা, রুদ্রাক্ষ ও ইষ্ট দেবতা মন্ত্রের ৪-অধ্যায়ের নির্দেশিকা।"),
        LanguageCode.TA to ReportLocaleEntry("ரத்தினங்கள், ருத்ராட்சம் & மந்திரங்கள்", "திரிகோண ரத்தினப் பரிந்துரை, ருத்ராட்சம் மற்றும் இஷ்ட தெய்வ மந்திர சாதனை (4 அத்தியாயங்கள்)."),
        LanguageCode.TE to ReportLocaleEntry("రత్నాలు, రుద్రాక్ష & పవిత్ర మంత్రాలు", "త్రికోణ రత్న సూచనలు, జాగ్రత్తలు, రుద్రాక్ష మరియు ఇష్ట దేవతా మంత్ర సాధన (4 అధ్యాయాలు)."),
        LanguageCode.MR to ReportLocaleEntry("रत्ने, रुद्राक्ष व पवित्र मंत्र", "त्रिकोण रत्न मार्गदर्शन, सावधगिरी, रुद्राक्ष आणि इष्ट देवता मंत्र साधना (४ प्रकरणे)."),
        LanguageCode.GU to ReportLocaleEntry("રત્નો, રુદ્રાક્ષ અને પવિત્ર મંત્રો", "ત્રિકોણ રત્ન માર્ગદર્શન, સાવચેતી, રુદ્રાક્ષ અને ઇષ્ટ દેવતા મંત્ર સાધના (૪ પ્રકરણ)."),
        LanguageCode.KN to ReportLocaleEntry("ರತ್ನಗಳು, ರುದ್ರಾಕ್ಷಿ ಮತ್ತು ಪವಿತ್ರ ಮಂತ್ರಗಳು", "ತ್ರಿಕೋನ ರತ್ನ ಮಾರ್ಗದರ್ಶನ, ಎಚ್ಚರಿಕೆಗಳು, ರುದ್ರಾಕ್ಷಿ ಮತ್ತು ಇಷ್ಟ ದೇವತಾ ಮಂತ್ರಗಳು (4 ಅಧ್ಯಾಯಗಳು)."),
        LanguageCode.ML to ReportLocaleEntry("രത്നങ്ങൾ, രുദ്രാക്ഷം & പുണ്യമന്ത്രങ്ങൾ", "ത്രികോണ രത്ന നിർദ്ദേശം, രുദ്രാക്ഷം, ഇഷ്ടദേവതാ മന്ത്രങ്ങൾ (4 അധ്യായങ്ങൾ)."),
        LanguageCode.PA to ReportLocaleEntry("ਰਤਨ, ਰੁਦਰਾਕਸ਼ ਅਤੇ ਪਵਿੱਤਰ ਮੰਤਰ", "ਤ੍ਰਿਕੋਣ ਰਤਨ ਸੇਧ, ਸਾਵਧਾਨੀਆਂ, ਰੁਦਰਾਕਸ਼ ਅਤੇ ਇਸ਼ਟ ਦੇਵਤਾ ਮੰਤਰ ਸਾਧਨਾ (4 ਅਧਿਆਏ)।"),
        LanguageCode.OR to ReportLocaleEntry("ରତ୍ନ, ରୁଦ୍ରାକ୍ଷ ଓ ପବିତ୍ର ମନ୍ତ୍ର", "ତ୍ରିକୋଣ ରତ୍ନ ପରାମର୍ଶ, ସତର୍କତା, ରୁଦ୍ରାକ୍ଷ ଓ ଇଷ୍ଟ ଦେବତା ମନ୍ତ୍ର ସାଧନା (୪ ଅଧ୍ୟାୟ)।"),
        LanguageCode.AS to ReportLocaleEntry("ৰত্ন, ৰুদ্ৰাক্ষ আৰু পবিত্ৰ মন্ত্ৰ", "ত্ৰিকোণ ৰত্ন নিৰ্দেশনা, সাৱধানতা, ৰুদ্ৰাক্ষ আৰু ইষ্ট দেৱতা মন্ত্ৰ সাধনা (৪ অধ্যায়)।"),
        LanguageCode.UR to ReportLocaleEntry("جواہرات، رودراکشا اور مقدس منتر", "تریکون رتن کی رہنمائی، احتیاطی تدابیر، رودراکشا اور روحانی منتر سادھنا (4 ابواب)۔"),
        LanguageCode.AR to ReportLocaleEntry("الأحجار الكريمة والتناغمات الروحية", "إرشادات من 4 فصول حول الأحجار المناسبة والتأملات المتوافقة مع الطالع.")
    ),
    "varshphala" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("वर्षफल (वार्षिक सूर्य कुंडली)", "ताजिक वार्षिक कुंडली, मुंथा भाव, वर्षेश्वर स्थिति और त्रैमासिक रणनीति (4 अध्याय)।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Varshphala (Annual Solar Return)", "Tajika annual chart, Muntha house, Varshesha outlook aur quarterly strategy (4 chapters)."),
        LanguageCode.BN to ReportLocaleEntry("বর্ষফল (বার্ষিক সূর্য কুষ্ঠি)", "তাজিক বার্ষিক কুষ্ঠি, মুন্থা ভাব, বর্ষেশ্বর ও ত্রৈমাসিক কৌশল (৪ অধ্যায়)।"),
        LanguageCode.TA to ReportLocaleEntry("வர்ஷபலம் (ஆண்டு சூரிய பலன்)", "தாஜிக ஆண்டு ஜாதகம், முன்தா நிலை, வர்ஷேசர் மற்றும் காலாண்டு வழிகாட்டி (4 அத்தியாயங்கள்)."),
        LanguageCode.TE to ReportLocaleEntry("వర్షఫలం (వార్షిక సూర్య కుండలి)", "తాజిక వార్షిక చక్రం, ముంథా భావం, వర్షేశ్వర ఫలితం మరియు త్రైమాసిక వ్యూహం (4 అధ్యాయాలు)."),
        LanguageCode.MR to ReportLocaleEntry("वर्षफल (वार्षिक सूर्य कुंडली)", "ताजिक वार्षिक कुंडली, मुंथा स्थान, वर्षेश्वर आणि त्रैमासिक नियोजन (४ प्रकरणे)."),
        LanguageCode.GU to ReportLocaleEntry("વર્ષફળ (વાર્ષિક સૂર્ય કુંડળી)", "તાજિક વાર્ષિક કુંડળી, મુંથા ભાવ, વર્ષેશ અને ત્રિમાસિક વ્યૂહરચના (૪ પ્રકરણ)."),
        LanguageCode.KN to ReportLocaleEntry("ವರ್ಷಫಲ (ವಾರ್ಷಿಕ ಸೂರ್ಯ ಕುಂಡಲಿ)", "ತಾಜಿಕ ವಾರ್ಷಿಕ ಜಾತಕ, ಮುಂಥಾ ಭಾವ, ವರ್ಷೇಶ ಮತ್ತು ತ್ರೈಮಾಸಿಕ ಯೋಜನೆ (4 ಅಧ್ಯಾಯಗಳು)."),
        LanguageCode.ML to ReportLocaleEntry("വർഷഫലം (വാർഷിക സൗര ജാതകം)", "താജിക വാർഷിക ജാതകം, മുന്ത ഭാവം, വർഷేశ്വര ഫലം എന്നിവ (4 അധ്യായങ്ങൾ)."),
        LanguageCode.PA to ReportLocaleEntry("ਵਰਸ਼ਫਲ (ਸਾਲਾਨਾ ਸੂਰਜ ਕੁੰਡਲੀ)", "ਤਾਜਿਕ ਸਾਲਾਨਾ ਕੁੰਡਲੀ, ਮੁੰਥਾ ਭਾਵ, ਵਰਸ਼ੇਸ਼ ਅਤੇ ਤਿਮਾਹੀ ਰਣਨੀਤੀ (4 ਅਧਿਆਏ)।"),
        LanguageCode.OR to ReportLocaleEntry("ବର୍ଷଫଳ (ବାର୍ଷିକ ସୂର୍ଯ୍ୟ କୁଣ୍ଡଳୀ)", "ତାଜିକ ବାର୍ଷିକ କୁଣ୍ଡଳୀ, ମୁନ୍ଥା ଭାବ ଓ ତ୍ରୈମାସିକ ଯୋଜਨਾ (୪ ଅଧ୍ୟାୟ)।"),
        LanguageCode.AS to ReportLocaleEntry("বৰ্ষফল (বাৰ্ষিক সূৰ্য কুণ্ডলী)", "তাজিক বাৰ্ষিক কুণ্ডলী, মুন্থা ভাৱ, বৰ্ষেশ্বৰ আৰু ত্ৰিমাসিক পৰিকল্পনা (৪ অধ্যায়)।"),
        LanguageCode.UR to ReportLocaleEntry("ورش پھل (سالانہ شمسی زائچہ)", "تاجک سالانہ زائچہ، منتھا خانہ، ورشیش اور سہ ماہی منصوبہ بندی (4 ابواب)۔"),
        LanguageCode.AR to ReportLocaleEntry("فارشافالا (التقرير الشمسي السنوي)", "تقييم سنوي من 4 فصول لحركة الشمس السنوية وموقع مونثا واستراتيجية الفصول.")
    ),
    "transits" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("ग्रह गोचर पूर्वानुमान", "शनि, बृहस्पति, राहु, केतु, तारा बल और 337-बिंदु SAV पर आधारित 5-अध्यायी गोचर फल।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Planetary Transits (Gochar) Forecast", "Saturn, Jupiter, Rahu, Ketu gochar, Tara Bala aur SAV points ka 5-chapter forecast."),
        LanguageCode.BN to ReportLocaleEntry("গ্রহ গোচর পূর্বাভাস", "শনি, বৃহস্পতি, রাহু-কেতু গোচর, তারা বল ও SAV বিন্দুর ৫-অধ্যায়ের বিশ্লেষণ।"),
        LanguageCode.TA to ReportLocaleEntry("கிரக பெயர்ச்சி (கோச்சார) பலன்கள்", "சனி, குரு, ராகு, கேது பெயர்ச்சி, தாரா பலம் மற்றும் SAV ஆய்வு (5 அத்தியாயங்கள்)."),
        LanguageCode.TE to ReportLocaleEntry("గ్రహ గోచార ఫలాలు", "శని, గురు, రాహు, కేతు గోచారం, తారాబలం మరియు SAV ఆధారిత 5-అధ్యాయాల అంచనా."),
        LanguageCode.MR to ReportLocaleEntry("ग्रह गोचर अंदाज", "शनी, गुरू, राहू, केतू गोचर, ताराबल आणि SAV बिंदूंवर आधारित ५-प्रकरणांचा अहवाल."),
        LanguageCode.GU to ReportLocaleEntry("ગ્રહ ગોચર આગાહી", "શનિ, ગુરુ, રાહુ, કેતુ ગોચર, તારા બળ અને SAV પર આધારિત ૫-પ્રકરણનો રિપોર્ટ."),
        LanguageCode.KN to ReportLocaleEntry("ಗ್ರಹ ಗೋಚಾರ ಭವಿಷ್ಯ", "ಶನಿ, ಗುರು, ರಾಹು, ಕೇತು ಗೋಚಾರ, ತಾರಾ ಬಲ ಮತ್ತು SAV ಆಧಾರಿತ 5-ಅಧ್ಯಾಯಗಳ ವರದಿ."),
        LanguageCode.ML to ReportLocaleEntry("ഗ്രഹ ഗോചര പ്രവചനം", "ശനി, വ്യാഴം, രാഹു, കേതു ഗോചരങ്ങളും താരാബലവും ഉൾപ്പെടുന്ന 5-അധ്യായ വിശകലനം."),
        LanguageCode.PA to ReportLocaleEntry("ਗ੍ਰਹਿ ਗੋਚਰ ਭਵਿੱਖਬਾਣੀ", "ਸ਼ਨੀ, ਗੁਰੂ, ਰਾਹੂ, ਕੇਤੂ ਗੋਚਰ, ਤਾਰਾ ਬਲ ਅਤੇ SAV ਅੰਕਾਂ ਦਾ 5-ਅਧਿਆਏ ਦਾ ਵਿਸ਼ਲੇਸ਼ਣ।"),
        LanguageCode.OR to ReportLocaleEntry("ଗ୍ରହ ଗୋଚର ପୂର୍ବାନୁମାନ", "ଶନି, ବୃହସ୍ପତି, ରାହୁ, କେତୁ ଗୋଚର, ତାରା ବଳ ଓ SAV ଆଧାରିତ ୫-ଅଧ୍ୟାୟ ରିପୋର୍ଟ।"),
        LanguageCode.AS to ReportLocaleEntry("গ্ৰহ গোচৰ পূৰ্বাভাস", "শনি, বৃহস্পতি, ৰাহু, কেতু গোচৰ, তাৰা বল আৰু SAV-ৰ ৫-অধ্যায়ৰ ফলাফল।"),
        LanguageCode.UR to ReportLocaleEntry("سیاروں کی گردش (گوچر) کی پیشگوئی", "زحل، مشتری، راہو، کیتو، تارا بل اور SAV نکات پر مبنی 5 ابواب کی گوچر رپورٹ۔"),
        LanguageCode.AR to ReportLocaleEntry("توقعات عبور الكواكب (غوتشار)", "تقييم من 5 فصول لعبور زحل والمشتري وراهو وكيتو مع تصفية البيندو الفلكية.")
    ),
    "ashtakoot-matching" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("अष्टकूट 36-गुण अनुकूलता रिपोर्ट", "जन्म नक्षत्र सिनैस्ट्री, 8-कूट तालिका, नाड़ी/भकूट/मंगल जांच और नवांश समन्वय (4 अध्याय)।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Ashtakoot 36-Point Compatibility Report", "Janma Nakshatra synastry, 8-Koota breakdown, Nadi/Bhakoot/Mangal checks (4 chapters)."),
        LanguageCode.BN to ReportLocaleEntry("অষ্টকূট ৩৬-পয়েন্ট সামঞ্জস্য প্রতিবেদন", "জন্ম নক্ষত্র সিন্যাস্ট্রি, ৮-কূট বিশ্লেষণ, নাড়ী/ভকূট/মঙ্গল ও নবাংশ মিল (৪ অধ্যায়)।"),
        LanguageCode.TA to ReportLocaleEntry("அஷ்டகூட 36-புள்ளி பொருத்த அறிக்கை", "ஜன்ம நட்சத்திர பொருத்தம், 8-கூட ஆய்வு, நாடி/செவ்வாய் பரிசோதனை (4 அத்தியாயங்கள்)."),
        LanguageCode.TE to ReportLocaleEntry("అష్టకూట 36-పాయింట్ల అనుకూలత నివేదిక", "జన్మ నక్షత్ర పొంతన, 8-కూట విశ్లేషణ, నాడీ/భకూట/కుజ తనిఖీలు (4 అధ్యాయాలు)."),
        LanguageCode.MR to ReportLocaleEntry("अष्टकूट ३६-गुण अनुकूलता अहवाल", "जन्म नक्षत्र जुळवणी, ८-कूट विश्लेषण, नाडी/भकूट/मंगळ तपासणी आणि नवांश (४ प्रकरणे)."),
        LanguageCode.GU to ReportLocaleEntry("અષ્ટકૂટ ૩૬-ગુણ સુસંગતતા રિપોર્ટ", "જન્મ નક્ષત્ર સિનેસ્ટ્રી, ૮-કૂટ વિશ્લેષણ, નાડી/ભકૂટ/મંગળ તપાસ (૪ પ્રકરણ)."),
        LanguageCode.KN to ReportLocaleEntry("ಅಷ್ಟಕೂಟ 36-ಗುಣ ಹೊಂದಾಣಿಕೆ ವರದಿ", "ಜನ್ಮ ನಕ್ಷತ್ರ ಸಿನಾಸ್ಟ್ರಿ, 8-ಕೂಟ ವಿವರ ಮತ್ತು ನಾಡಿ/ಭಕೂಟ/ಕುಜ ಪರೀಕ್ಷೆ (4 ಅಧ್ಯಾಯಗಳು)."),
        LanguageCode.ML to ReportLocaleEntry("അഷ്ടകൂട 36-പോയിന്റ് പൊരുത്ത റിപ്പോർട്ട്", "ജന്മനക്ഷത്ര പൊരുത്തം, 8-കൂട വിശകലനം, നാഡി/ചൊവ്വാ പരിശോധന (4 അധ്യായങ്ങൾ)."),
        LanguageCode.PA to ReportLocaleEntry("ਅਸ਼ਟਕੂਟ 36-ਗੁਣ ਅਨੁਕੂਲਤਾ ਰਿਪੋਰਟ", "ਜਨਮ ਨਕਸ਼ੱਤਰ ਸਿਨੈਸਟ੍ਰੀ, 8-ਕੂਟ ਵੇਰਵਾ, ਨਾੜੀ/ਭਕੂਟ/ਮੰਗਲ ਜਾਂਚ (4 ਅਧਿਆਏ)।"),
        LanguageCode.OR to ReportLocaleEntry("ଅଷ୍ଟକୂଟ ୩୬-ଗୁଣ ସାମଞ୍ଜସ୍ୟ ରିପୋର୍ଟ", "ଜନ୍ମ ନକ୍ଷତ୍ର ସିନେଷ୍ଟ୍ରୀ, ୮-କୂଟ ବିଶ୍ଳେଷଣ ଓ ନାଡ଼ୀ/ମଙ୍ଗଳ ଯାଞ୍ଚ (୪ ଅଧ୍ୟାୟ)।"),
        LanguageCode.AS to ReportLocaleEntry("অষ্টকূট ৩৬-গুণ সামঞ্জস্য প্ৰতিবেদন", "জন্ম নক্ষত্ৰ ছিনেষ্ট্ৰি, ৮-কূট বিশ্লেষণ আৰু নাড়ী/মঙ্গল পৰীক্ষা (৪ অধ্যায়)।"),
        LanguageCode.UR to ReportLocaleEntry("اشٹ کوٹ 36 پوائنٹ مطابقت رپورٹ", "نکشتر ہم آہنگی، 8 کوٹ تجزیہ، ناڑی/بھکوٹ/منگل کی جانچ اور نوامش تطابق (4 ابواب)۔"),
        LanguageCode.AR to ReportLocaleEntry("تقرير توافق أشتاكوت من 36 نقطة", "تحليل من 4 فصول لتناغم المنازل القمرية والكوتا الثمانية وتطابق نافامسا.")
    ),
    "numerology-grid" to mapOf(
        LanguageCode.HI to ReportLocaleEntry("अंकशास्त्र ब्लूप्रिंट व लो शू ग्रिड", "मूलांक, भाग्यांक, कुआ अंक, नाम कंपन और 3x3 लो शू ग्रिड तल का 4-अध्यायी विश्लेषण।"),
        LanguageCode.HINGLISH to ReportLocaleEntry("Numerology Blueprint & Lo Shu Grid", "Mulank, Bhagyank, Kua Number, Chaldean name vibration aur Lo Shu grid (4 chapters)."),
        LanguageCode.BN to ReportLocaleEntry("সংখ্যাতত্ত্ব ব্লুপ্রিন্ট ও লো শু গ্রিড", "মূলাঙ্ক, ভাগ্যাঙ্ক, কুয়া সংখ্যা, নামের কম্পন এবং ৩x৩ লো শু গ্রিড বিশ্লেষণ (৪ অধ্যায়)।"),
        LanguageCode.TA to ReportLocaleEntry("எண் கணித வரைபடம் & லோ ஷு கட்டம்", "மூல எண், விதி எண், குவா எண், பெயர் அதிர்வு மற்றும் 3x3 லோ ஷு கட்டம் (4 அத்தியாயங்கள்)."),
        LanguageCode.TE to ReportLocaleEntry("సంఖ్యాశాస్త్ర బ్లూప్రింట్ & లో షు గ్రిడ్", "మూలాంక, భాగ్యాంక, కువా సంఖ్య, పేరు ప్రకంపన మరియు 3x3 లో షు గ్రిడ్ (4 అధ్యాయాలు)."),
        LanguageCode.MR to ReportLocaleEntry("अंकशास्त्र आराखडा व लो शू ग्रिड", "मूलांक, भाग्यांक, कुआ अंक, नाव स्पंदन आणि ३x३ लो शू ग्रिड विश्लेषण (४ प्रकरणे)."),
        LanguageCode.GU to ReportLocaleEntry("અંકશાસ્ત્ર બ્લુપ્રિન્ટ અને લો શુ ગ્રીડ", "મૂળાંક, ભાગ્યાંક, કુઆ નંબર, નામ સ્પંદન અને ૩x૩ લો શુ ગ્રીડ (૪ પ્રકરણ)."),
        LanguageCode.KN to ReportLocaleEntry("ಸಂಖ್ಯಾಶಾಸ್ತ್ರ ನಕ್ಷೆ ಮತ್ತು ಲೋ ಶು ಗ್ರಿಡ್", "ಮೂಲಾಂಕ, ಭಾಗ್ಯಾಂಕ, ಕುವಾ ಸಂಖ್ಯೆ, ಹೆಸರು ಕಂಪನ ಮತ್ತು 3x3 ಲೋ ಶು ಗ್ರಿಡ್ (4 ಅಧ್ಯಾಯಗಳು)."),
        LanguageCode.ML to ReportLocaleEntry("സംഖ്യാശാസ്ത്ര ബ്ലൂപ്രിന്റും ലോ ഷു ഗ്രിഡും", "മൂലാംഗം, ഭാഗ്യാംഗം, നാമ കമ്പനം, 3x3 ലോ ഷു ഗ്രിഡ് എന്നിവ (4 അധ്യായങ്ങൾ)."),
        LanguageCode.PA to ReportLocaleEntry("ਅੰਕ ਵਿਗਿਆਨ ਬਲੂਪ੍ਰਿੰਟ ਅਤੇ ਲੋ ਸ਼ੂ ਗਰਿੱਡ", "ਮੂਲਾਂਕ, ਭਾਗਿਆਂਕ, ਕੁਆ ਨੰਬਰ, ਨਾਮ ਤਰੰਗਾਂ ਅਤੇ 3x3 ਲੋ ਸ਼ੂ ਗਰਿੱਡ (4 ਅਧਿਆਏ)।"),
        LanguageCode.OR to ReportLocaleEntry("ଅଙ୍କ ଜ୍ୟୋତିଷ ବ୍ଲୁପ୍ରିଣ୍ଟ ଓ ଲୋ ଶୁ ଗ୍ରିଡ୍", "ମୂଳାଙ୍କ, ଭାଗ୍ୟାଙ୍କ, କୁଆ ସଂଖ୍ୟା, ନାମ କମ୍ପନ ଓ ୩x୩ ଲୋ ଶୁ ଗ୍ରିଡ୍ (୪ ଅଧ୍ୟାୟ)।"),
        LanguageCode.AS to ReportLocaleEntry("সংখ্যা জ্যোতিষ ব্লুপ্ৰিণ্ট আৰু ল' শু গ্ৰিড", "মূলাংক, ভাগ্যাংক, কুৱা সংখ্যা, নাম কম্পন আৰু ৩x৩ ল' শু গ্ৰিড (৪ অধ্যায়)।"),
        LanguageCode.UR to ReportLocaleEntry("علم الاعداد بلیو پرنٹ اور لو شو گرڈ", "مولانک، بھاگیانک، کوا نمبر، نام کے ارتعاش اور 3x3 لو شو گرڈ کا 4 ابواب کا تجزیہ۔"),
        LanguageCode.AR to ReportLocaleEntry("مخطط علم الأعداد وشبكة لو شو", "تحليل من 4 فصول لأرقام الميلاد والمصير وذبذبة الاسم ومربعات لو شو التسعة.")
    )
)

fun ReportCatalogueItem.localizedTitle(lang: LanguageCode): String =
    reportEntries[id]?.get(lang)?.title ?: title

fun ReportCatalogueItem.localizedDescription(lang: LanguageCode): String =
    reportEntries[id]?.get(lang)?.desc ?: description

fun ReportCatalogueItem.localizedCategory(lang: LanguageCode): String = when (category) {
    "Core Blueprints" -> AppI18n.t(lang, "reports.cat_core")
    "Love & Marriage" -> AppI18n.t(lang, "reports.cat_love")
    "Timelines & Transits" -> AppI18n.t(lang, "reports.cat_timelines")
    "Doshas & Remedies" -> AppI18n.t(lang, "reports.cat_doshas")
    else -> category
}

fun ReportCatalogueItem.localizedPriceLabel(lang: LanguageCode): String {
    if (lang == LanguageCode.EN) return priceLabel
    return if (isFree) AppI18n.t(lang, "tools.free_badge") else AppI18n.t(lang, "common.premium_only")
}

fun VedicToolItem.localizedCategory(lang: LanguageCode): String = when (category) {
    "Timing & Dashas" -> AppI18n.t(lang, "tools.cat_timing")
    "Doshas & Karma" -> AppI18n.t(lang, "tools.cat_doshas")
    "Remedies & Stones" -> AppI18n.t(lang, "tools.cat_remedies")
    "Numerology & Names" -> AppI18n.t(lang, "tools.cat_numerology")
    "Advanced Jyotish" -> AppI18n.t(lang, "tools.cat_advanced")
    else -> category
}

fun VedicToolItem.localizedTitle(lang: LanguageCode): String =
    if (lang == LanguageCode.EN) title else (MysticCatalogToolsPart1.title(id, lang) ?: MysticCatalogToolsPart2.title(id, lang) ?: title)

fun VedicToolItem.localizedDescription(lang: LanguageCode): String =
    if (lang == LanguageCode.EN) description else (MysticCatalogToolsPart1.desc(id, lang) ?: MysticCatalogToolsPart2.desc(id, lang) ?: description)

fun VedicToolItem.localizedBadge(lang: LanguageCode): String {
    if (lang == LanguageCode.EN) return badge
    return if (isFree) AppI18n.t(lang, "tools.free_badge") else AppI18n.t(lang, "tools.pro_badge")
}
