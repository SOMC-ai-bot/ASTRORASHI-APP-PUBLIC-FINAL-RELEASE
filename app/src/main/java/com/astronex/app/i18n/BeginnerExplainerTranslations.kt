package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * Localized headings and labels across all 15 supported languages for the beginner-friendly
 * Birth Chart Explained section, Analysis Suite guides, and Daily Panchang explanations.
 */
object BeginnerExplainerTranslations {

    fun chartExplainedTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "आपकी जन्म कुंडली की सरल व्याख्या"
        LanguageCode.HINGLISH -> "AAPKI BIRTH CHART KI SARAL VYAKHYA"
        LanguageCode.BN -> "আপনার জন্মকুণ্ডলীর সহজ ব্যাখ্যা"
        LanguageCode.TA -> "உங்கள் ஜாதகத்தின் எளிய விளக்கம்"
        LanguageCode.TE -> "మీ జన్మ కుండలి సులభమైన వివరణ"
        LanguageCode.MR -> "तुमच्या जन्मपत्रिकेचे सोपे स्पष्टीकरण"
        LanguageCode.GU -> "તમારી જન્મકુંડળીની સરળ સમજૂતી"
        LanguageCode.KN -> "ನಿಮ್ಮ ಜಾತಕದ ಸರಳ ವಿವರಣೆ"
        LanguageCode.ML -> "നിങ്ങളുടെ ജാതകത്തിന്റെ ലളിതമായ വിവരണം"
        LanguageCode.PA -> "ਤੁਹਾਡੀ ਜਨਮ ਕੁੰਡਲੀ ਦੀ ਸਰਲ ਵਿਆਖਿਆ"
        LanguageCode.OR -> "ଆପଣଙ୍କ ଜନ୍ମକୁଣ୍ଡଳୀର ସରଳ ବ୍ୟାଖ୍ୟା"
        LanguageCode.AS -> "আপোনাৰ জন্মকুণ্ডলীৰ সহজ ব্যাখ্যা"
        LanguageCode.UR -> "آپ کے زائچے کی آسان وضاحت"
        LanguageCode.AR -> "شرح خريطة ميلادك بأسلوب بسيط"
        LanguageCode.EN -> "YOUR BIRTH CHART EXPLAINED"
    }

    fun chartExplainedSubtitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "शुरुआती लोगों के लिए आपकी वास्तविक गणना पर आधारित सरल मार्गदर्शिका।"
        LanguageCode.HINGLISH -> "Beginners ke liye aapke actual chart data par based simple guide."
        LanguageCode.BN -> "নতুনদের জন্য আপনার আসল কুণ্ডলী গণনার ওপর ভিত্তি করে সহজ গাইড।"
        LanguageCode.TA -> "தொடக்கநிலை பயனர்களுக்கான உங்கள் உண்மையான ஜாதகத்தின் எளிய வழிகாட்டி."
        LanguageCode.TE -> "కొత్తవారి కోసం మీ అసలు కుండలి ఆధారంగా సులభమైన మార్గదర్శి."
        LanguageCode.MR -> "नवशिक्यांसाठी तुमच्या वास्तविक कुंडलीवर आधारित सोपे मार्गदर्शन."
        LanguageCode.GU -> "શરૂઆત કરનારાઓ માટે તમારી સાચી કુંડળી આધારિત સરળ માર્ગદર્શિકા."
        LanguageCode.KN -> "ಹೊಸಬರಿಗಾಗಿ ನಿಮ್ಮ ನಿಜವಾದ ಜಾತಕ ಆಧಾರಿತ ಸರಳ ಮಾರ್ಗದರ್ಶಿ."
        LanguageCode.ML -> "തുടക്കക്കാർക്കായി നിങ്ങളുടെ യഥാർത്ഥ ജാതകം അടിസ്ഥാനമാക്കിയ ലളിതമായ ഗൈഡ്."
        LanguageCode.PA -> "ਸ਼ੁਰੂਆਤ ਕਰਨ ਵਾਲਿਆਂ ਲਈ ਤੁਹਾਡੀ ਅਸਲ ਕੁੰਡਲੀ 'ਤੇ ਆਧਾਰਿਤ ਸਰਲ ਗਾਈਡ।"
        LanguageCode.OR -> "ନୂଆମାନଙ୍କ ପାଇଁ ଆପଣଙ୍କ ପ୍ରକୃତ କୁଣ୍ଡଳୀ ଆଧାରିତ ସରଳ ମାର୍ଗଦର୍ଶିକା।"
        LanguageCode.AS -> "নতুনসকলৰ বাবে আপোনাৰ প্ৰকৃত কুণ্ডলীৰ ওপৰত ভিত্তি কৰি সহজ গাইড।"
        LanguageCode.UR -> "مبتدئین کے لیے آپ کے اصل زائچے پر مبنی آسان رہنما۔"
        LanguageCode.AR -> "دليل مبسط مبني على حسابات خريطة ميلادك الفعلية للمبتدئين."
        LanguageCode.EN -> "A plain-language guide based on your actual calculated birth chart."
    }

    fun traditionalDisclaimer(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "नोट: ये व्याख्याएँ पारंपरिक ज्योतिष मान्यताओं पर आधारित हैं, वैज्ञानिक रूप से प्रमाणित तथ्य नहीं हैं।"
        LanguageCode.HINGLISH -> "Note: Yeh traditional astrology interpretations hain, scientifically proven facts nahi."
        LanguageCode.BN -> "দ্রষ্টব্য: এই ব্যাখ্যাগুলো প্রচলিত জ্যোতিষ বিশ্বাসের ওপর ভিত্তি করে, বৈজ্ঞানিকভাবে প্রমাণিত তথ্য নয়।"
        LanguageCode.TA -> "குறிப்பு: இவை பாரம்பரிய ஜோதிட விளக்கங்கள் மட்டுமே; அறிவியல் பூர்வமான உண்மைகள் அல்ல."
        LanguageCode.TE -> "గమనిక: ఇవి సాంప్రదాయ జ్యోతిష్య వివరణలు మాత్రమే; శాస్త్రీయంగా నిరూపించబడిన వాస్తవాలు కావు."
        LanguageCode.MR -> "टीप: ही पारंपरिक ज्योतिषीय स्पष्टीकरणे आहेत, वैज्ञानिकदृष्ट्या सिद्ध तथ्ये नाहीत."
        LanguageCode.GU -> "નોંધ: આ પરંપરાગત જ્યોતિષ અર્થઘટન છે, વૈજ્ઞાનિક રીતે સાબિત તથ્યો નથી."
        LanguageCode.KN -> "ಗಮನಿಸಿ: ಇವು ಸಾಂಪ್ರದಾಯಿಕ ಜ್ಯೋತಿಷ್ಯ ವ್ಯಾಖ್ಯಾನಗಳು, ವೈಜ್ಞಾನಿಕವಾಗಿ ಸಾಬೀತಾದ ಸತ್ಯಗಳಲ್ಲ."
        LanguageCode.ML -> "കുറിപ്പ്: ഇവ പരമ്പരാഗത ജ്യോതിഷ വ്യാഖ്യാനങ്ങളാണ്, ശാസ്ത്രീയമായി തെളിയിക്കപ്പെട്ട വസ്തുതകളല്ല."
        LanguageCode.PA -> "ਨੋਟ: ਇਹ ਪਰੰਪਰਾਗਤ ਜੋਤਿਸ਼ ਵਿਆਖਿਆਵਾਂ ਹਨ, ਵਿਗਿਆਨਕ ਤੌਰ 'ਤੇ ਸਾਬਤ ਤੱਥ ਨਹੀਂ ਹਨ।"
        LanguageCode.OR -> "ସୂଚନା: ଏଗୁଡ଼ିକ ପାରମ୍ପରିକ ଜ୍ୟୋତିଷ ବ୍ୟାଖ୍ୟା, ବୈଜ୍ଞାନିକ ଭାବରେ ପ୍ରମାଣିତ ତଥ୍ୟ ନୁହେଁ।"
        LanguageCode.AS -> "টোকা: এইবোৰ পৰম্পৰাগত জ্যোতিষ ব্যাখ্যা, বৈজ্ঞানিকভাৱে প্ৰমাণিত তথ্য নহয়।"
        LanguageCode.UR -> "نوٹ: یہ روایتی علمِ نجوم کی تشریحات ہیں، سائنسی طور پر ثابت شدہ حقائق نہیں۔"
        LanguageCode.AR -> "ملاحظة: هذه تفسيرات تقليدية في علم التنجيم وليست حقائق مثبتة علميًا."
        LanguageCode.EN -> "Note: These are traditional astrology interpretations for reflection, not scientifically proven facts."
    }

    fun sectionSummaryTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "A. संपूर्ण कुंडली सारांश"
        LanguageCode.HINGLISH -> "A. Overall Birth Chart Summary"
        LanguageCode.BN -> "A. সম্পূর্ণ কুণ্ডলীর সারসংক্ষেপ"
        LanguageCode.TA -> "A. முழு ஜாதக சுருக்கம்"
        LanguageCode.TE -> "A. పూర్తి కుండలి సారాంశం"
        LanguageCode.MR -> "A. संपूर्ण कुंडली सारांश"
        LanguageCode.GU -> "A. સંપૂર્ણ કુંડળી સારાંશ"
        LanguageCode.KN -> "A. ಒಟ್ಟಾರೆ ಜಾತಕ ಸಾರಾಂಶ"
        LanguageCode.ML -> "A. സമ്പൂർണ്ണ ജാതക സംഗ്രഹം"
        LanguageCode.PA -> "A. ਕੁੱਲ ਕੁੰਡਲੀ ਸਾਰ"
        LanguageCode.OR -> "A. ସମ୍ପୂର୍ଣ୍ଣ କୁଣ୍ଡଳୀ ସାରାଂଶ"
        LanguageCode.AS -> "A. সম্পূৰ্ণ কুণ্ডলীৰ সাৰাংশ"
        LanguageCode.UR -> "A. زائچے کا مجموعی خلاصہ"
        LanguageCode.AR -> "A. ملخص خريطة الميلاد"
        LanguageCode.EN -> "A. Overall Birth Chart Summary"
    }

    fun sectionHousesTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "B. आपके भावों (Houses) को समझें"
        LanguageCode.HINGLISH -> "B. Apne Houses Ko Samjhein"
        LanguageCode.BN -> "B. আপনার ভাবগুলো (Houses) বুঝুন"
        LanguageCode.TA -> "B. உங்கள் பாவங்களைப் (Houses) புரிந்து கொள்ளுங்கள்"
        LanguageCode.TE -> "B. మీ భావాలను (Houses) అర్థం చేసుకోండి"
        LanguageCode.MR -> "B. तुमची स्थाने (Houses) समजून घ्या"
        LanguageCode.GU -> "B. તમારા ભાવો (Houses) સમજો"
        LanguageCode.KN -> "B. ನಿಮ್ಮ ಭಾವಗಳನ್ನು (Houses) ಅರ್ಥಮಾಡಿಕೊಳ್ಳಿ"
        LanguageCode.ML -> "B. നിങ്ങളുടെ ഭാവങ്ങൾ (Houses) മനസ്സിലാക്കുക"
        LanguageCode.PA -> "B. ਆਪਣੇ ਘਰਾਂ (Houses) ਨੂੰ ਸਮਝੋ"
        LanguageCode.OR -> "B. ଆପଣଙ୍କ ଭାବଗୁଡ଼ିକୁ (Houses) ବୁଝନ୍ତୁ"
        LanguageCode.AS -> "B. আপোনাৰ ভাৱসমূহ (Houses) বুজক"
        LanguageCode.UR -> "B. اپنے خانوں (Houses) کو سمجھیں"
        LanguageCode.AR -> "B. فهم بيوت خريطتك"
        LanguageCode.EN -> "B. Understanding Your Houses"
    }

    fun sectionPlanetsTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "C. ग्रहों की स्थिति का सरल अर्थ"
        LanguageCode.HINGLISH -> "C. Grahon Ki Sthiti Ka Simple Matlab"
        LanguageCode.BN -> "C. গ্রহের অবস্থানের সহজ অর্থ"
        LanguageCode.TA -> "C. கிரக நிலைகளின் எளிய அர்த்தம்"
        LanguageCode.TE -> "C. గ్రహ స్థితుల సులభమైన అర్థం"
        LanguageCode.MR -> "C. ग्रहांच्या स्थितीचा सोपा अर्थ"
        LanguageCode.GU -> "C. ગ્રહોની સ્થિતિનો સરળ અર્થ"
        LanguageCode.KN -> "C. ಗ್ರಹ ಸ್ಥಾನಗಳ ಸರಳ ಅರ್ಥ"
        LanguageCode.ML -> "C. ഗ്രഹനിലകളുടെ ലളിതമായ അർത്ഥം"
        LanguageCode.PA -> "C. ਗ੍ਰਹਿਆਂ ਦੀ ਸਥਿਤੀ ਦਾ ਸਰਲ ਅਰਥ"
        LanguageCode.OR -> "C. ଗ୍ରହ ସ୍ଥିତିର ସରଳ ଅର୍ଥ"
        LanguageCode.AS -> "C. গ্ৰহৰ অৱস্থানৰ সহজ অৰ্থ"
        LanguageCode.UR -> "C. سیاروں کی پوزیشن کا آسان مطلب"
        LanguageCode.AR -> "C. تفسير مواقع الكواكب"
        LanguageCode.EN -> "C. Planetary Placement Interpretation"
    }

    fun sectionObservationsTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "D. कुंडली के महत्वपूर्ण अवलोकन"
        LanguageCode.HINGLISH -> "D. Important Chart Observations"
        LanguageCode.BN -> "D. কুণ্ডলীর গুরুত্বপূর্ণ পর্যবেক্ষণ"
        LanguageCode.TA -> "D. முக்கிய ஜாதகக் குறிப்புகள்"
        LanguageCode.TE -> "D. ముఖ్యమైన కుండలి పరిశీలనలు"
        LanguageCode.MR -> "D. महत्त्वाची कुंडली निरीक्षणे"
        LanguageCode.GU -> "D. મહત્વના કુંડળી અવલોકનો"
        LanguageCode.KN -> "D. ಪ್ರಮುಖ ಜಾತಕ ಅವಲೋಕನಗಳು"
        LanguageCode.ML -> "D. പ്രധാന ജാതക നിരീക്ഷണങ്ങൾ"
        LanguageCode.PA -> "D. ਮਹੱਤਵਪੂਰਨ ਕੁੰਡਲੀ ਨਿਰੀਖਣ"
        LanguageCode.OR -> "D. ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ କୁଣ୍ଡଳୀ ପର୍ଯ୍ୟବେକ୍ଷଣ"
        LanguageCode.AS -> "D. গুৰুত্বপূৰ্ণ কুণ্ডলী পৰ্যবেক্ষণ"
        LanguageCode.UR -> "D. زائچے کے اہم مشاہدات"
        LanguageCode.AR -> "D. ملاحظات مهمة في الخريطة"
        LanguageCode.EN -> "D. Important Chart Observations"
    }

    fun sectionTakeawaysTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "E. मुख्य निष्कर्ष (सरल सारांश)"
        LanguageCode.HINGLISH -> "E. Simple Key Takeaways"
        LanguageCode.BN -> "E. সহজ মূল সারাংশ"
        LanguageCode.TA -> "E. எளிய முக்கியக் கருத்துக்கள்"
        LanguageCode.TE -> "E. సులభమైన ముఖ్య అంశాలు"
        LanguageCode.MR -> "E. सोपे मुख्य निष्कर्ष"
        LanguageCode.GU -> "E. સરળ મુખ્ય મુદ્દાઓ"
        LanguageCode.KN -> "E. ಸರಳ ಪ್ರಮುಖ ಅಂಶಗಳು"
        LanguageCode.ML -> "E. ലളിതമായ പ്രധാന പോയിന്റുകൾ"
        LanguageCode.PA -> "E. ਸਰਲ ਮੁੱਖ ਨੁਕਤੇ"
        LanguageCode.OR -> "E. ସରଳ ମୁଖ୍ୟ ବିଷୟବସ୍ତୁ"
        LanguageCode.AS -> "E. সহজ মূল সাৰকথা"
        LanguageCode.UR -> "E. آسان اہم نکات"
        LanguageCode.AR -> "E. خلاصة سريعة ومبسطة"
        LanguageCode.EN -> "E. Simple Key Takeaways"
    }

    fun technicalResultLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "तकनीकी परिणाम:"
        LanguageCode.HINGLISH -> "TECHNICAL RESULT:"
        LanguageCode.BN -> "প্রযুক্তিগত ফলাফল:"
        LanguageCode.TA -> "கணக்கீட்டு முடிவு:"
        LanguageCode.TE -> "గణన ఫలితం:"
        LanguageCode.MR -> "तांत्रिक निकाल:"
        LanguageCode.GU -> "ટેકનિકલ પરિણામ:"
        LanguageCode.KN -> "ತಾಂತ್ರಿಕ ಫಲಿತಾಂಶ:"
        LanguageCode.ML -> "സാങ്കേതിക ഫലം:"
        LanguageCode.PA -> "ਤਕਨੀਕੀ ਨਤੀਜਾ:"
        LanguageCode.OR -> "ଯାନ୍ତ୍ରିକ ଫଳାଫଳ:"
        LanguageCode.AS -> "কাৰিকৰী ফলাফল:"
        LanguageCode.UR -> "تکنیکی نتیجہ:"
        LanguageCode.AR -> "النتيجة الحسابية:"
        LanguageCode.EN -> "TECHNICAL RESULT:"
    }

    fun simpleMeaningLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "सरल अर्थ:"
        LanguageCode.HINGLISH -> "SIMPLE MEANING:"
        LanguageCode.BN -> "সহজ অর্থ:"
        LanguageCode.TA -> "எளிய அர்த்தம்:"
        LanguageCode.TE -> "సులభమైన అర్థం:"
        LanguageCode.MR -> "सोपा अर्थ:"
        LanguageCode.GU -> "સરળ અર્થ:"
        LanguageCode.KN -> "ಸರಳ ಅರ್ಥ:"
        LanguageCode.ML -> "ലളിതമായ അർത്ഥം:"
        LanguageCode.PA -> "ਸਰਲ ਅਰਥ:"
        LanguageCode.OR -> "ସରଳ ଅର୍ଥ:"
        LanguageCode.AS -> "সহজ অৰ্থ:"
        LanguageCode.UR -> "آسان مطلب:"
        LanguageCode.AR -> "المعنى البسيط:"
        LanguageCode.EN -> "SIMPLE MEANING:"
    }

    fun whyItMattersLabel(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "यह क्यों मायने रखता है:"
        LanguageCode.HINGLISH -> "WHY IT MATTERS:"
        LanguageCode.BN -> "এটি কেন গুরুত্বপূর্ণ:"
        LanguageCode.TA -> "இது ஏன் முக்கியம்:"
        LanguageCode.TE -> "ఇది ఎందుకు ముఖ్యం:"
        LanguageCode.MR -> "हे का महत्त्वाचे आहे:"
        LanguageCode.GU -> "આ શા માટે મહત્વનું છે:"
        LanguageCode.KN -> "ಇದು ಏಕೆ ಮುಖ್ಯ:"
        LanguageCode.ML -> "ഇത് എന്തുകൊണ്ട് പ്രധാനമാണ്:"
        LanguageCode.PA -> "ਇਹ ਕਿਉਂ ਮਹੱਤਵਪੂਰਨ ਹੈ:"
        LanguageCode.OR -> "ଏହା କାହିଁକି ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ:"
        LanguageCode.AS -> "এইটো কিয় গুৰুত্বপূৰ্ণ:"
        LanguageCode.UR -> "یہ کیوں اہم ہے:"
        LanguageCode.AR -> "لماذا يهمك هذا:"
        LanguageCode.EN -> "WHY IT MATTERS:"
    }

    fun panchangTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "दैनिक कैलेंडर – अपना दिन समझें"
        LanguageCode.HINGLISH -> "DAILY CALENDAR – APNA DIN SAMJHEIN"
        LanguageCode.BN -> "দৈনিক ক্যালেন্ডার – আপনার দিন বুঝুন"
        LanguageCode.TA -> "தினசரி நாட்காட்டி – உங்கள் நாளைப் புரிந்துகொள்ளுங்கள்"
        LanguageCode.TE -> "దైనందిన క్యాలెండర్ – మీ రోజును అర్థం చేసుకోండి"
        LanguageCode.MR -> "दैनिक दिनदर्शिका – तुमचा दिवस समजून घ्या"
        LanguageCode.GU -> "દૈનિક કેલેન્ડર – તમારો દિવસ સમજો"
        LanguageCode.KN -> "ದೈನಂದಿನ ಕ್ಯಾಲೆಂಡರ್ – ನಿಮ್ಮ ದಿನವನ್ನು ಅರ್ಥಮಾಡಿಕೊಳ್ಳಿ"
        LanguageCode.ML -> "ദൈനംദിന കലണ്ടർ – നിങ്ങളുടെ ദിവസം മനസ്സിലാക്കുക"
        LanguageCode.PA -> "ਰੋਜ਼ਾਨਾ ਕੈਲੰਡਰ – ਆਪਣਾ ਦਿਨ ਸਮਝੋ"
        LanguageCode.OR -> "ଦୈନିକ କ୍ୟାଲେଣ୍ଡର – ଆପଣଙ୍କ ଦିନ ବୁଝନ୍ତୁ"
        LanguageCode.AS -> "দৈনিক কেলেণ্ডাৰ – আপোনাৰ দিনটো বুজক"
        LanguageCode.UR -> "روزانہ کیلنڈر – اپنا دن سمجھیں"
        LanguageCode.AR -> "التقويم اليومي – افهم يومك"
        LanguageCode.EN -> "DAILY CALENDAR – UNDERSTAND YOUR DAY"
    }

    fun panchangMeaningTitle(lang: LanguageCode): String = when (lang) {
        LanguageCode.HI -> "आज के कैलेंडर का सरल अर्थ क्या है?"
        LanguageCode.HINGLISH -> "AAJ KE CALENDAR KA SIMPLE MATLAB KYA HAI?"
        LanguageCode.BN -> "আজকের ক্যালেন্ডারের সহজ অর্থ কী?"
        LanguageCode.TA -> "இன்றைய நாட்காட்டியின் அர்த்தம் என்ன?"
        LanguageCode.TE -> "నేటి క్యాలెండర్ అర్థం ఏమిటి?"
        LanguageCode.MR -> "आजच्या दिनदर्शिकेचा अर्थ काय आहे?"
        LanguageCode.GU -> "આજના કેલેન્ડરનો અર્થ શું છે?"
        LanguageCode.KN -> "ಇಂದಿನ ಕ್ಯಾಲೆಂಡರ್ ಅರ್ಥವೇನು?"
        LanguageCode.ML -> "ഇന്നത്തെ കലണ്ടറിന്റെ അർത്ഥമെന്ത്?"
        LanguageCode.PA -> "ਅੱਜ ਦੇ ਕੈਲੰਡਰ ਦਾ ਕੀ ਅਰਥ ਹੈ?"
        LanguageCode.OR -> "ଆଜିର କ୍ୟାଲେଣ୍ଡରର ଅର୍ଥ କ'ଣ?"
        LanguageCode.AS -> "আজিৰ কেলেণ্ডাৰৰ অৰ্থ কি?"
        LanguageCode.UR -> "آج کے کیلنڈر کا مطلب کیا ہے؟"
        LanguageCode.AR -> "ماذا يعني تقويم اليوم؟"
        LanguageCode.EN -> "WHAT DOES TODAY'S CALENDAR MEAN?"
    }
}
