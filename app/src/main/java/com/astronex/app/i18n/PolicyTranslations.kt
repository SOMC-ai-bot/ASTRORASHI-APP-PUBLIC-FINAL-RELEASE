package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode

/**
 * Complete 15-language legal, company, support, and detailed Privacy Policy texts
 * for all 7 CompanyPolicyTab views.
 */
object PolicyTranslations {

    fun body(tabId: String, lang: LanguageCode): String = when (tabId) {
        "about" -> aboutBody(lang)
        "contact" -> contactBody(lang)
        "privacy-request" -> privacyRequestBody(lang)
        "privacy-policy" -> privacyPolicyBody(lang)
        "terms-of-service" -> termsBody(lang)
        "refund-policy" -> refundBody(lang)
        else -> deliveryBody(lang)
    }

    private fun aboutBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "AstroRashi Technologies Pvt. Ltd. unites classical Parashari, Jaimini, and KP Vedic Jyotish with NASA JPL planetary ephemeris algorithms and 15-language AI consultation. Every Janam Kundli (D1/D9/D10), 36-Guna Ashtakoot Milan, Relationship Synastry matrix, Vimshottari Dasha roadmap, and Hindu Panchangam is calculated deterministically from exact birth coordinates and Lahiri (Chitra Paksha) Ayanamsa."
        LanguageCode.HI -> "AstroRashi Technologies Pvt. Ltd. पारंपरिक पराशरी, जैमिनी और के.पी. वैदिक ज्योतिष को NASA JPL खगोलीय गणना और 15 भाषाओं के AI परामर्श के साथ जोड़ता है। प्रत्येक जन्म कुंडली (D1/D9/D10), 36-गुण अष्टकूट मिलान, रिलेशनशिप सिनैस्ट्री, विंशोत्तरी दशा और दैनिक पंचांग लाहिड़ी (चित्र पक्ष) अयनांश से सटीक रूप से गणना किए जाते हैं।"
        LanguageCode.HINGLISH -> "AstroRashi Technologies Pvt. Ltd. classical Parashari, Jaimini aur KP Vedic Jyotish ko NASA JPL ephemeris accuracy aur 15-language AI guidance ke saath jodta hai. Har Janam Kundli (D1/D9/D10), 36-Guna Milan, Synastry aur Vimshottari Dasha exact coordinates se compute hoti hai."
        LanguageCode.BN -> "AstroRashi Technologies Pvt. Ltd. ধ্রুপদী পরাশরী, জৈমিনি ও কেপি বৈদিক জ্যোতিষকে NASA JPL জ্যোতির্বৈজ্ঞানিক গণনা ও ১৫টি ভাষার AI পরামর্শের সাথে যুক্ত করে। প্রতিটি জন্মকুণ্ডলী, ৩৬-গুণ অষ্টকূট মিলন ও বিংশোত্তরী দশা লাহিড়ী অয়নাংশ অনুসারে নির্ভুলভাবে গণনা করা হয়।"
        LanguageCode.TA -> "AstroRashi Technologies Pvt. Ltd. பாரம்பரிய பராசர, ஜைமினி மற்றும் KP வேத ஜோதிடத்தை NASA JPL வானியல் கணிப்பு மற்றும் 15 மொழி AI ஆலோசனையுடன் இணைக்கிறது. ஒவ்வொரு ஜாதகமும் 36-குண பொருத்தமும் லஹிரி அயனாம்சத்தில் துல்லியமாக கணக்கிடப்படுகின்றன."
        LanguageCode.TE -> "AstroRashi Technologies Pvt. Ltd. పరాశర, జైమిని మరియు KP వేద జ్యోతిషశాస్త్రాన్ని NASA JPL ఖగోళ గణనలు మరియు 15 భాషల AI మార్గదర్శనంతో మిళితం చేస్తుంది. ప్రతి జన్మ కుండలి, 36-గుణ మిలన్ మరియు వింశోత్తరి దశ ఖచ్చితంగా లెక్కించబడతాయి."
        LanguageCode.MR -> "AstroRashi Technologies Pvt. Ltd. पारंपरिक पराशरी, जैमिनी व केपी वैदिक ज्योतिषशास्त्राला NASA JPL खगोलीय गणित आणि १५ भाषांच्या AI मार्गदर्शनाशी जोडते. प्रत्येक जन्मकुंडली, ३६-गुण मिलन आणि दशा लाहिरी अयनांशानुसार अचूक काढल्या जातात."
        LanguageCode.GU -> "AstroRashi Technologies Pvt. Ltd. શાસ્ત્રીય પરાશરી, જૈમિની અને KP વૈદિક જ્યોતિષને NASA JPL ખગોળીય ગણતરી અને ૧૫ ભાષાના AI માર્ગદર્શન સાથે જોડે છે. દરેક જન્મકુંડળી, ૩૬-ગુણ મિલાન અને વિંશોત્તરી દશા સચોટ રીતે ગણવામાં આવે છે."
        LanguageCode.KN -> "AstroRashi Technologies Pvt. Ltd. ಪರಾಶರ, ಜೈಮಿನಿ ಮತ್ತು ಕೆಪಿ ವೈದಿಕ ಜ್ಯೋತಿಷ್ಯವನ್ನು NASA JPL ಖಗೋಳ ಗಣನೆ ಮತ್ತು 15 ಭಾಷೆಗಳ AI ಸಲಹೆಯೊಂದಿಗೆ ಸಂಯೋಜಿಸುತ್ತದೆ. ಪ್ರತಿಯೊಂದು ಕುಂಡಲಿ, 36-ಗುಣ ಮಿಲನ ಮತ್ತು ಮಹಾದಶಾ ನಿಖರವಾಗಿ ಲೆಕ್ಕಹಾಕಲ್ಪಡುತ್ತವೆ."
        LanguageCode.ML -> "AstroRashi Technologies Pvt. Ltd. പരാശര, ജൈമിനി, കെ.പി. വേദ ജ്യോതിഷത്തെ NASA JPL ജ്യോതിശാസ്ത്ര കണക്കുകളുമായും 15 ഭാഷകളിലെ AI ഉപദേശവുമായും സംയോജിപ്പിക്കുന്നു. ഓരോ ജാതകവും 36-ഗുണ പൊരുത്തവും കൃത്യമായി ഗണിക്കുന്നു."
        LanguageCode.PA -> "AstroRashi Technologies Pvt. Ltd. ਪਰਾਸ਼ਰੀ, ਜੈਮਿਨੀ ਅਤੇ ਕੇਪੀ ਵੈਦਿਕ ਜੋਤਿਸ਼ ਨੂੰ NASA JPL ਖਗੋਲ ਗਣਨਾਵਾਂ ਅਤੇ 15 ਭਾਸ਼ਾਵਾਂ ਦੀ AI ਸਲਾਹ ਨਾਲ ਜੋੜਦਾ ਹੈ। ਹਰ ਜਨਮ ਕੁੰਡਲੀ, 36-ਗੁਣ ਮਿਲਾਣ ਅਤੇ ਵਿੰਸ਼ੋਤਰੀ ਦਸ਼ਾ ਸਹੀ ਗਣਨਾ 'ਤੇ ਆਧਾਰਿਤ ਹਨ।"
        LanguageCode.OR -> "AstroRashi Technologies Pvt. Ltd. ପାରମ୍ପରିକ ପରାଶରୀ, ଜୈମିନୀ ଓ କେପି ବୈଦିକ ଜ୍ୟୋତିଷକୁ NASA JPL ଜ୍ୟୋତିର୍ବିଜ୍ଞାନ ଗଣନା ଓ ୧୫ଟି ଭାଷାର AI ପରାମର୍ଶ ସହ ଯୋଡ଼େ। ପ୍ରତ୍ୟେକ କୁଣ୍ଡଳୀ ଓ ୩୬-ଗୁଣ ମିଳନ ସଠିକ୍ ଭାବେ ଗଣନା ହୁଏ।"
        LanguageCode.AS -> "AstroRashi Technologies Pvt. Ltd.-এ শাস্ত্ৰীয় পৰাশৰী, জৈমিনী আৰু কেপি বৈদিক জ্যোতিষক NASA JPL জ্যোতিৰ্বৈজ্ঞানিক গণনা আৰু ১৫টা ভাষাৰ AI পৰামৰ্শৰ সৈতে সংযোগ কৰে। প্ৰতিটো কুণ্ডলী আৰু ৩৬-গুণ মিলন নিখুঁতভাৱে গণনা কৰা হয়।"
        LanguageCode.UR -> "AstroRashi Technologies Pvt. Ltd. کلاسیکل پراشری، جیمنی اور کے پی ویدک جیوتش کو NASA JPL کی فلکیاتی درستگی اور 15 زبانوں کے AI مشورے کے ساتھ یکجا کرتا ہے۔ ہر زائچہ، 36-گن میلان اور دشا ٹائم لائن درست حسابات سے تیار کی جاتی ہے۔"
        LanguageCode.AR -> "تجمع شركة AstroRashi Technologies بين علم الفلك الفيدي الكلاسيكي (باراشاري وجايميني وKP) وحسابات التقويم الفلكي NASA JPL والاستشارات الذكية بـ 15 لغة لتقديم خرائط ميلاد وتوافق 36 غونا وتقارير دقيقة."
    }

    private fun contactBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Support & Vedic Consultation Desk:\n• General & Billing Support: support@astrorashi.app\n• Data Protection & Privacy Officer: privacy@astrorashi.app\n• Registered Desk: Varanasi & Bengaluru, India\n• Response SLA: Within 24 business hours."
        LanguageCode.HI -> "सहायता एवं वैदिक परामर्श डेस्क:\n• सामान्य व बिलिंग सहायता: support@astrorashi.app\n• डेटा सुरक्षा एवं गोपनीयता अधिकारी: privacy@astrorashi.app\n• पंजीकृत कार्यालय: वाराणसी व बेंगलुरु, भारत\n• प्रतिक्रिया समय: 24 कार्य घंटों के भीतर।"
        LanguageCode.HINGLISH -> "Support & Vedic Consultation Desk:\n• General & Billing Support: support@astrorashi.app\n• Data Privacy Officer: privacy@astrorashi.app\n• Office: Varanasi & Bengaluru, India\n• Response SLA: 24 business hours ke andar."
        LanguageCode.BN -> "সহায়তা ও বৈদিক পরামর্শ ডেস্ক:\n• সাধারণ ও বিলিং সহায়তা: support@astrorashi.app\n• ডেটা সুরক্ষা কর্মকর্তা: privacy@astrorashi.app\n• অফিস: বারাণসী ও বেঙ্গালুরু, ভারত\n• উত্তর প্রদানের সময়: ২৪ কর্মঘণ্টার মধ্যে।"
        LanguageCode.TA -> "ஆதரவு & வேத ஆலோசனை மையம்:\n• பொது & கட்டண உதவி: support@astrorashi.app\n• தனியுரிமை அதிகாரி: privacy@astrorashi.app\n• அலுவலகம்: வாரணாசி & பெங்களூரு, இந்தியா\n• பதில் நேரம்: 24 வேலை மணி நேரத்திற்குள்."
        LanguageCode.TE -> "సహాయక & వేద సంప్రదింపుల కేంద్రం:\n• సాధారణ & బిల్లింగ్ సహాయం: support@astrorashi.app\n• డేటా గోప్యతా అధికారి: privacy@astrorashi.app\n• కార్యాలయం: వారణాసి & బెంగళూరు, భారత్\n• ప్రతిస్పందన సమయం: 24 పని గంటలలోపు."
        LanguageCode.MR -> "सहाय्य व वैदिक सल्ला कक्ष:\n• सामान्य व बिलिंग मदत: support@astrorashi.app\n• डेटा गोपनीयता अधिकारी: privacy@astrorashi.app\n• कार्यालय: वाराणसी व बेंगळुरू, भारत\n• प्रतिसाद वेळ: २४ कामाच्या तासांत."
        LanguageCode.GU -> "સહાય અને વૈદિક પરામર્શ ડેસ્ક:\n• સામાન્ય અને બિલિંગ સહાય: support@astrorashi.app\n• ડેટા ગોપનીયતા અધિકારી: privacy@astrorashi.app\n• કચેરી: વારાણસી અને બેંગલુરુ, ભારત\n• પ્રતિસાદ સમય: ૨૪ કામકાજના કલાકોમાં."
        LanguageCode.KN -> "ಬೆಂಬಲ ಮತ್ತು ವೈದಿಕ ಸಲಹಾ ಕೇಂದ್ರ:\n• ಸಾಮಾನ್ಯ ಮತ್ತು ಬಿಲ್ಲಿಂಗ್ ಬೆಂಬಲ: support@astrorashi.app\n• ಗೌಪ್ಯತಾ ಅಧಿಕಾರಿ: privacy@astrorashi.app\n• ಕಚೇರಿ: ವಾರಣಾಸಿ ಮತ್ತು ಬೆಂಗಳೂರು, ಭಾರತ\n• ಪ್ರತಿಕ್ರಿಯೆ ಸಮಯ: 24 ಕೆಲಸದ ಗಂಟೆಗಳಲ್ಲಿ."
        LanguageCode.ML -> "പിന്തുണ & വേദ കൺസൾട്ടേഷൻ ഡെസ്ക്:\n• പൊതുവായതും ബില്ലിംഗ് സഹായവും: support@astrorashi.app\n• ഡാറ്റാ പ്രൈവസി ഓഫീസർ: privacy@astrorashi.app\n• ഓഫീസ്: വാരണാസി & ബെംഗളൂരു, ഇന്ത്യ\n• മറുപടി സമയം: 24 പ്രവൃത്തി മണിക്കൂറിനുള്ളിൽ."
        LanguageCode.PA -> "ਸਹਾਇਤਾ ਅਤੇ ਵੈਦਿਕ ਸਲਾਹ ਡੈਸਕ:\n• ਆਮ ਅਤੇ ਬਿਲਿੰਗ ਸਹਾਇਤਾ: support@astrorashi.app\n• ਗੋਪਨੀਯਤਾ ਅਧਿਕਾਰੀ: privacy@astrorashi.app\n• ਦਫ਼ਤਰ: ਵਾਰਾਣਸੀ ਅਤੇ ਬੈਂਗਲੁਰੂ, ਭਾਰਤ\n• ਜਵਾਬ ਸਮਾਂ: 24 ਕੰਮਕਾਜੀ ਘੰਟਿਆਂ ਵਿੱਚ।"
        LanguageCode.OR -> "ସହାୟତା ଓ ବୈଦିକ ପରାମର୍ଶ ଡେସ୍କ:\n• ସାଧାରଣ ଓ ବିଲିଂ ସହାୟତା: support@astrorashi.app\n• ଡାଟା ଗୋପନୀୟତା ଅଧିକାରୀ: privacy@astrorashi.app\n• କାର୍ଯ୍ୟାଳୟ: ବାରାଣସୀ ଓ ବେଙ୍ଗାଲୁରୁ, ଭାରତ\n• ଉତ୍ତର ସମୟ: ୨୪ କାର୍ଯ୍ୟ ଘଣ୍ଟା ମଧ୍ୟରେ।"
        LanguageCode.AS -> "সহায়তা আৰু বৈদিক পৰামৰ্শ ডেস্ক:\n• সাধাৰণ আৰু বিলিং সহায়তা: support@astrorashi.app\n• গোপনীয়তা বিষয়া: privacy@astrorashi.app\n• কাৰ্যালয়: বাৰাণসী আৰু বেংগালুৰু, ভাৰত\n• সঁহাৰি সময়: ২৪ কৰ্মঘণ্টাৰ ভিতৰত।"
        LanguageCode.UR -> "سپورٹ اور ویدک مشاورتی ڈیسک:\n• عمومی و بلنگ سپورٹ: support@astrorashi.app\n• ڈیٹا پرائیویسی آفیسر: privacy@astrorashi.app\n• دفتر: وارانسی و بنگلورو، بھارت\n• جوابی وقت: 24 کاروباری گھنٹوں میں۔"
        LanguageCode.AR -> "مكتب الدعم والاستشارات الفيدية:\n• الدعم العام والفوترة: support@astrorashi.app\n• مسؤول حماية البيانات والخصوصية: privacy@astrorashi.app\n• المقر: فاراناسي وبنغالور، الهند\n• وقت الاستجابة: خلال 24 ساعة عمل."
    }

    private fun privacyRequestBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "Under GDPR, CCPA, and India's Digital Personal Data Protection (DPDP) Act 2023, you retain complete ownership of your account email, saved family birth profiles, generated dossiers, and consultation history. You may export or permanently erase all cloud records directly from Profile Settings or by contacting privacy@astrorashi.app."
        LanguageCode.HI -> "GDPR, CCPA और भारत के DPDP अधिनियम 2023 के अंतर्गत आपके खाता ईमेल, सहेजी गई पारिवारिक जन्म प्रोफ़ाइल, रिपोर्ट और परामर्श इतिहास पर आपका पूर्ण अधिकार है। आप प्रोफ़ाइल सेटिंग्स या privacy@astrorashi.app से कभी भी अपना पूरा क्लाउड डेटा निर्यात या स्थायी रूप से हटा सकते हैं।"
        LanguageCode.HINGLISH -> "GDPR, CCPA aur India DPDP Act 2023 ke tahat aapke account email, saved family birth profiles, reports aur consultation history par aapka poora adhikar hai. Aap Profile Settings ya privacy@astrorashi.app se apna data kabhi bhi export ya delete kar sakte hain."
        LanguageCode.BN -> "GDPR, CCPA এবং ভারতের DPDP আইন ২০২৩ অনুযায়ী আপনার অ্যাকাউন্ট ইমেল, পারিবারিক জন্মতথ্য এবং পরামর্শ ইতিহাসের ওপর আপনার সম্পূর্ণ অধিকার রয়েছে। প্রোফাইল সেটিংস বা privacy@astrorashi.app থেকে যেকোনো সময় ডেটা ডাউনলোড বা স্থায়ীভাবে মুছে ফেলতে পারেন।"
        LanguageCode.TA -> "GDPR, CCPA மற்றும் இந்திய DPDP சட்டம் 2023 ஆகியவற்றின் கீழ் உங்கள் கணக்கு மின்னஞ்சல், பிறப்பு விவரங்கள் மற்றும் உரையாடல்கள் மீது உங்களுக்கு முழு உரிமை உள்ளது. சுயவிவர அமைப்புகள் அல்லது privacy@astrorashi.app மூலம் எப்போது வேண்டுமானாலும் தரவைப் பதிவிறக்கலாம் அல்லது நிரந்தரமாக நீக்கலாம்."
        LanguageCode.TE -> "GDPR, CCPA మరియు భారత DPDP చట్టం 2023 ప్రకారం మీ ఖాతా, కుటుంబ జనన ప్రొఫైల్‌లు మరియు నివేదికలపై మీకు పూర్తి యాజమాన్యం ఉంటుంది. ప్రొఫైల్ సెట్టింగ్‌లు లేదా privacy@astrorashi.app ద్వారా మీ డేటాను ఎప్పుడైనా ఎగుమతి చేయవచ్చు లేదా శాశ్వతంగా తొలగించవచ్చు."
        LanguageCode.MR -> "GDPR, CCPA आणि भारत DPDP कायदा २०२३ अंतर्गत तुमच्या खात्याचा ईमेल, जतन केलेल्या जन्म प्रोफाइल्स आणि अहवालांवर तुमचा पूर्ण अधिकार आहे. प्रोफाइल सेटिंग्ज किंवा privacy@astrorashi.app वरून तुम्ही डेटा निर्यात किंवा कायमचा हटवू शकता."
        LanguageCode.GU -> "GDPR, CCPA અને ભારતના DPDP કાયદા ૨૦૨૩ હેઠળ તમારા ખાતા, જન્મ પ્રોફાઇલ્સ અને રિપોર્ટ્સ પર તમારો સંપૂર્ણ અધિકાર છે. તમે પ્રોફાઇલ સેટિંગ્સ અથવા privacy@astrorashi.app દ્વારા ગમે ત્યારે ડેટા નિકાસ કે કાયમી રીતે દૂર કરી શકો છો."
        LanguageCode.KN -> "GDPR, CCPA ಮತ್ತು ಭಾರತದ DPDP ಕಾಯಿದೆ 2023 ಅಡಿಯಲ್ಲಿ ನಿಮ್ಮ ಖಾತೆ, ಜನ್ಮ ಪ್ರೊಫೈಲ್‌ಗಳು ಮತ್ತು ವರದಿಗಳ ಮೇಲೆ ನಿಮಗೆ ಸಂಪೂರ್ಣ ಹಕ್ಕಿದೆ. ಪ್ರೊಫೈಲ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳು ಅಥವಾ privacy@astrorashi.app ಮೂಲಕ ನೀವು ಯಾವಾಗ ಬೇಕಾದರೂ ಡೇಟಾವನ್ನು ಅಳಿಸಬಹುದು."
        LanguageCode.ML -> "GDPR, CCPA, ഇന്ത്യൻ DPDP നിയമം 2023 എന്നിവ പ്രകാരം നിങ്ങളുടെ അക്കൗണ്ട്, ജാതക വിവരങ്ങൾ, ചാറ്റ് ചരിത്രം എന്നിവയിൽ നിങ്ങൾക്ക് പൂർണ്ണ ഉടമസ്ഥതയുണ്ട്. പ്രൊഫൈൽ സെట్టిംഗ്സ് അല്ലെങ്കിൽ privacy@astrorashi.app വഴി എപ്പോൾ വേണമെങ്കിലും ഡാറ്റ നീക്കം ചെയ്യാം."
        LanguageCode.PA -> "GDPR, CCPA ਅਤੇ ਭਾਰਤੀ DPDP ਐਕਟ 2023 ਅਧੀਨ ਤੁਹਾਡੇ ਖਾਤੇ, ਪਰਿਵਾਰਕ ਜਨਮ ਪ੍ਰੋਫਾਈਲਾਂ ਅਤੇ ਰਿਪੋਰਟਾਂ 'ਤੇ ਤੁਹਾਡਾ ਪੂਰਾ ਹੱਕ ਹੈ। ਤੁਸੀਂ ਪ੍ਰੋਫਾਈਲ ਸੈਟਿੰਗਜ਼ ਜਾਂ privacy@astrorashi.app ਰਾਹੀਂ ਕਿਸੇ ਵੀ ਸਮੇਂ ਆਪਣਾ ਡੇਟਾ ਹਟਾ ਸਕਦੇ ਹੋ।"
        LanguageCode.OR -> "GDPR, CCPA ଓ ଭାରତର DPDP ଆଇନ ୨୦୨୩ ଅନୁଯାୟୀ ଆପଣଙ୍କ ଆକାଉଣ୍ଟ, ଜନ୍ମ ପ୍ରୋଫାଇଲ୍ ଓ ରିପୋର୍ଟ ଉପରେ ଆପଣଙ୍କର ସମ୍ପୂର୍ଣ୍ଣ ମାଲିକାନା ଅଛି। ପ୍ରୋଫାଇଲ୍ ସେଟିଂସ୍ କିମ୍ବା privacy@astrorashi.app ମାଧ୍ୟମରେ ଡାଟା ବିଲୋପ କରିପାରିବେ।"
        LanguageCode.AS -> "GDPR, CCPA আৰু ভাৰতীয় DPDP আইন ২০২৩ অনুসৰি আপোনাৰ একাউণ্ট, জন্ম প্ৰফাইল আৰু প্ৰতিবেদনসমূহৰ ওপৰত আপোনাৰ সম্পূર્ણ অধিকাৰ আছে। প্ৰফাইল ছেটিংছ বা privacy@astrorashi.app ৰ পৰা যিকোনো সময়তে তথ্য মচি পেলাব পাৰিব।"
        LanguageCode.UR -> "GDPR، CCPA اور بھارت کے DPDP قانون 2023 کے تحت آپ کے اکاؤنٹ، پیدائشی پروفائلز اور رپورٹس پر آپ کا مکمل حق ہے۔ آپ پروفائل سیٹنگز یا privacy@astrorashi.app سے کسی بھی وقت اپنا ڈیٹا مستقل طور پر حذف کر سکتے ہیں۔"
        LanguageCode.AR -> "بموجب قوانين GDPR وCCPA وقانون حماية البيانات DPDP 2023، تحتفظ بالملكية الكاملة لحسابك وملفات الميلاد وسجل الاستشارات، ويمكنك تصديرها أو حذفها نهائياً في أي وقت عبر إعدادات الملف الشخصي أو privacy@astrorashi.app."
    }

    private fun privacyPolicyBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "AstroRashi Comprehensive Privacy Policy & Data Governance (Effective 2025–2026)\n\n" +
            "1. Scope & Privacy Philosophy: AstroRashi Technologies Pvt. Ltd. designs Vedic astrology tools with privacy-by-default. We collect only the minimum information required to calculate accurate charts, deliver synchronized reports, and process user-initiated consultations.\n\n" +
            "2. Information We Collect & Purpose:\n" +
            "• Birth Details (Name label, Birth Date, Time, Optional Gender, City/Coordinates, Timezone): Used strictly to compute sidereal/tropical planetary longitudes, Lagna/Navamsa charts, Ashtakoot 36-Guna Milan, Relationship Synastry, and Panchang timings.\n" +
            "• Account Identity (only when you sign in): Firebase Authentication email, display name, and UID to sync saved profiles, paid entitlements, and consultation logs.\n" +
            "• Location Search & Device Permissions: City queries use Android Geocoder or OpenStreetMap Nominatim strictly to resolve latitude/longitude/timezone; optional Microphone access is used solely during live Voice Consultations when initiated by you.\n\n" +
            "3. Zero-Persistence Guest Mode: You can explore free Vedic tools, charts, Panchang, and AI chat without logging in. AstroRashi never creates anonymous Firebase accounts and never persists Guest personal data or birth profiles on cloud servers.\n\n" +
            "4. AI Consultations & Expert Sessions: Prompts sent to AI specialists include only current chart context needed for your reading and are transmitted securely over HTTPS.\n\n" +
            "5. Advertising & Billing: Free-tier screens (excluding Profile and Store) display Google AdMob banners and controlled interstitials governed by User Messaging Platform (UMP) consent. Subscriptions and 1-on-1 consultations are billed solely via Google Play Billing; AstroRashi never stores raw card or UPI credentials.\n\n" +
            "6. Data Security, Retention & Deletion: Cloud records are encrypted in transit (TLS) and at rest in Firebase Firestore with strict owner-only rules. You can delete your account and all cloud records instantly in Profile Settings → Delete Account or via privacy@astrorashi.app."

        LanguageCode.HI -> "AstroRashi विस्तृत गोपनीयता नीति एवं डेटा सुरक्षा\n\n" +
            "1. गोपनीयता सिद्धांत: AstroRashi आपकी व्यक्तिगत पहचान, जन्म विवरण और ज्योतिषीय परामर्श को गोपनीय रखने के लिए प्रतिबद्ध है। हम आपका डेटा कभी नहीं बेचते।\n\n" +
            "2. एकत्रित जानकारी और उपयोग:\n" +
            "• जन्म विवरण (तिथि, समय, वैकल्पिक लिंग, जन्म शहर व निर्देशांक): केवल सटीक कुंडली, 36-गुण अष्टकूट मिलान, रिलेशनशिप सिनैस्ट्री और पंचांग गणना के लिए उपयोग किया जाता है।\n" +
            "• खाता विवरण (केवल साइन-इन के बाद): Firebase प्रमाणीकरण के माध्यम से केवल सहेजी गई प्रोफ़ाइल, सदस्यता और परामर्श इतिहास सिंक करने हेतु।\n" +
            "• स्थान खोज व माइक्रोफ़ोन: शहर खोजने हेतु जियोकोडिंग तथा लाइव वॉइस कॉल शुरू करने पर केवल आपकी अनुमति से माइक्रोफ़ोन का उपयोग होता है।\n\n" +
            "3. शून्य-सहेज अतिथि मोड (Guest Privacy): बिना लॉगिन उपयोग करने पर कोई गुमनाम Firebase खाता नहीं बनता और न ही अतिथि उपयोगकर्ता का व्यक्तिगत डेटा सर्वर पर सहेजा जाता है।\n\n" +
            "4. विज्ञापन एवं भुगतान: मुफ़्त उपयोगकर्ताओं को प्रोफ़ाइल और स्टोर के अलावा अन्य मॉड्यूल में UMP सहमति के अधीन Google AdMob विज्ञापन दिखते हैं। सभी भुगतान Google Play Billing द्वारा सुरक्षित होते हैं।\n\n" +
            "5. डेटा नियंत्रण व विलोपन: आप प्रोफ़ाइल सेटिंग्स या privacy@astrorashi.app के माध्यम से कभी भी अपना खाता और सारा क्लाउड डेटा स्थायी रूप से हटा सकते हैं।"

        LanguageCode.HINGLISH -> "AstroRashi Detailed Privacy Policy & Data Security\n\n" +
            "1. Humari Commitment: AstroRashi aapke birth details, charts aur chats ki privacy ko top priority deta hai. Aapka personal data kabhi becha nahi jaata.\n\n" +
            "2. Kya Data Use Hota Hai:\n" +
            "• Birth Details (Date, Time, Optional Gender, City/Coordinates): Sirf exact Vedic Kundli, 36-Guna Matching, Synastry aur Panchang calculation ke liye.\n" +
            "• Account Data (Sirf Login Ke Baad): Firebase Auth aur Firestore mein sirf aapke saved profiles aur active subscription sync karne ke liye.\n\n" +
            "3. Guest Mode Privacy: Bina login ke Guest users ka koi anonymous account nahi banta aur koi personal data cloud par save nahi hota.\n\n" +
            "4. Ads & Google Play Billing: Profile aur Store chhodkar Free screens par UMP consent ke saath Google AdMob ads dikhte hain. Payments sirf Google Play Billing se hote hain.\n\n" +
            "5. Delete Right: Aap Profile Settings → Delete Account ya privacy@astrorashi.app se apna data hamesha ke liye delete kar sakte hain."

        LanguageCode.BN -> "AstroRashi বিস্তারিত গোপনীয়তা নীতি ও ডেটা সুরক্ষা\n\n" +
            "১. নীতিমালা: AstroRashi আপনার জন্মতথ্য, কুষ্ঠি ও পরামর্শের গোপনীয়তা রক্ষা করে এবং কখনোই আপনার তথ্য বিক্রি করে না।\n\n" +
            "২. সংগৃহীত তথ্য ও ব্যবহার: জন্মতারিখ, সময়, ঐচ্ছিক লিঙ্গ এবং শহরের স্থানাঙ্ক কেবল নির্ভুল কুষ্ঠি, ৩৬-গুণ মিলন, সিন্যাস্ট্রি ও পঞ্জিকা গণনার জন্য ব্যবহৃত হয়। সাইন-ইন করার পরেই প্রোফাইল ও সদস্যপদ Firebase-এ সংরক্ষিত হয়।\n\n" +
            "৩. অতিথি মোডের সুরক্ষা: লগইন ছাড়া ব্যবহার করলে কোনো অজ্ঞাতনামা Firebase অ্যাকাউন্ট তৈরি হয় না এবং ব্যক্তিগত তথ্য সংরক্ষণ করা হয় না।\n\n" +
            "৪. বিজ্ঞাপন ও পেমেন্ট: প্রোফাইল ও স্টোর ব্যতীত ফ্রি মডিউলে UMP সম্মতির অধীনে AdMob বিজ্ঞাপন প্রদর্শিত হয় এবং পেমেন্ট Google Play Billing-এর মাধ্যমে সম্পন্ন হয়।\n\n" +
            "৫. মুছে ফেলার অধিকার: প্রোফাইল সেটিংস বা privacy@astrorashi.app থেকে যেকোনো সময় অ্যাকাউন্ট ও সমস্ত ক্লাউড ডেটা স্থায়ীভাবে মুছতে পারবেন।"

        LanguageCode.TA -> "AstroRashi விரிவான தனியுரிமைக் கொள்கை & தரவு பாதுகாப்பு\n\n" +
            "1. அர்ப்பணிப்பு: உங்கள் பிறப்புத் தகவல்கள், ஜாதகம் மற்றும் ஆலோசனைகளின் ரகசியத்தைப் பாதுகாப்பதில் நாங்கள் உறுதியாக உள்ளோம்.\n\n" +
            "2. சேகரிக்கப்படும் தரவு: பிறந்த தேதி, நேரம், விருப்பப் பாலினம் மற்றும் நகர அளவுருக்கள் துல்லியமான ஜாதகம், 36-குண பொருத்தம், சினாஸ்ட்ரி மற்றும் பஞ்சாங்க கணக்கீடுகளுக்கு மட்டுமே பயன்படுகின்றன. உள்நுழைந்த பிறகே சுயவிவரத் தரவு சேமிக்கப்படும்.\n\n" +
            "3. விருந்தினர் தனியுரிமை: உள்நுழையாமல் பயன்படுத்தும்போது எந்த தனிப்பட்ட தரவும் மேகக்கணி சேவையகத்தில் சேமிக்கப்படுவதில்லை.\n\n" +
            "4. விளம்பரங்கள் & கட்டணம்: சுயவிவரம் மற்றும் ஸ்டோர் தவிர இலவசப் பகுதிகளில் Google AdMob விளம்பரங்கள் தோன்றும்; கட்டணங்கள் Google Play Billing மூலம் மட்டுமே செயல்படும்.\n\n" +
            "5. நீக்கும் உரிமை: சுயவிவர அமைப்புகள் அல்லது privacy@astrorashi.app வழியாக எப்போது வேண்டுமானாலும் கணக்கை நிரந்தரமாக நீக்கலாம்."

        LanguageCode.TE -> "AstroRashi సమగ్ర గోప్యతా విధానం & డేటా భద్రత\n\n" +
            "1. నిబద్ధత: AstroRashi మీ వ్యక్తిగత వివరాలు, జాతకం మరియు సంభాషణలను గోప్యంగా ఉంచుతుంది మరియు ఎప్పుడూ విక్రయించదు.\n\n" +
            "2. సేకరించే సమాచారం: జనన తేదీ, సమయం, ఐచ్ఛిక లింగం మరియు నగర అక్షాంశాలు ఖచ్చితమైన కుండలి, 36-గుణ మిలన్, సినాస్ట్రీ మరియు పంచాంగ గణనల కోసమే ఉపయోగిస్తాము. సైన్ ఇన్ చేసిన తర్వాత మాత్రమే ప్రొఫైల్‌లు Firebase లో సేవ్ అవుతాయి.\n\n" +
            "3. అతిథి గోప్యత: లాగిన్ లేని వినియోగదారుల వ్యక్తిగత డేటాను సర్వర్‌లో సేవ్ చేయము.\n\n" +
            "4. ప్రకటనలు & బిల్లింగ్: ప్రొఫైల్ మరియు స్టోర్ మినహా ఉచిత విభాగాలలో Google AdMob ప్రకటనలు కనిపిస్తాయి. చెల్లింపులు Google Play Billing ద్వారా సురక్షితంగా జరుగుతాయి.\n\n" +
            "5. తొలగింపు హక్కు: ప్రొఫైల్ సెట్టింగ్‌లు లేదా privacy@astrorashi.app ద్వారా ఎప్పుడైనా ఖాతాను శాశ్వతంగా తొలగించవచ్చు."

        LanguageCode.MR -> "AstroRashi सविस्तर गोपनीयता धोरण व डेटा सुरक्षा\n\n" +
            "१. कटिबद्धता: AstroRashi तुमची वैयक्तिक माहिती, जन्मकुंडली आणि संभाषणे सुरक्षित ठेवते व डेटा कधीही विकत नाही.\n\n" +
            "२. संकलित माहिती: जन्मतारीख, वेळ, ऐच्छिक लिंग आणि जन्म ठिकाणाचे निर्देशांक केवळ अचूक कुंडली, ३६-गुण मिलन, सिनॅस्ट्री व पंचांग गणितासाठी वापरले जातात. साइन-इन केल्यानंतरच प्रोफाइल डेटा Firebase मध्ये जतन केला जातो.\n\n" +
            "३. अतिथी गोपनीयता: लॉगिनशिवाय वापरणाऱ्या अतिथींचा कोणताही वैयक्तिक डेटा सर्व्हरवर जतन होत नाही.\n\n" +
            "४. जाहिराती व पेमेंट: प्रोफाइल व स्टोअर वगळता मोफत विभागांमध्ये AdMob जाहिराती दिसतात आणि सर्व पेमेंट्स Google Play Billing द्वारे सुरक्षितपणे होतात.\n\n" +
            "५. डेटा हटवण्याचा अधिकार: प्रोफाइल सेटिंग्ज किंवा privacy@astrorashi.app वरून कधीही खाते कायमचे हटवता येते."

        LanguageCode.GU -> "AstroRashi વિગતવાર ગોપનીયતા નીતિ અને ડેટા સુરક્ષા\n\n" +
            "૧. પ્રતિબદ્ધતા: AstroRashi તમારી જન્મ વિગતો, કુંડળી અને પરામર્શની ગોપનીયતા જાળવે છે અને તમારો ડેટા ક્યારેય વેચતું નથી.\n\n" +
            "૨. એકત્રિત માહિતી: જન્મ તારીખ, સમય, વૈકલ્પિક જાતિ અને શહેરના કોઓર્ડિનેટ્સ માત્ર સચોટ કુંડળી, ૩૬-ગુણ મિલાન અને પંચાંગ ગણતરી માટે વપરાય છે. સાઇન ઇન કર્યા પછી જ પ્રોફાઇલ્સ Firebase માં સાચવવામાં આવે છે.\n\n" +
            "૩. અતિથિ ગોપનીયતા: લૉગિન વિના કોઈ અનામી ખાતું બનાવવામાં આવતું નથી કે વ્યક્તિગત ડેટા સર્વર પર સાચવાતો નથી.\n\n" +
            "૪. જાહેરાતો અને બિલિંગ: પ્રોફાઇલ અને સ્ટોર સિવાય મફત મોડ્યુલ્સમાં AdMob જાહેરાતો દર્શાવાય છે અને ચુકવણી Google Play Billing દ્વારા થાય છે.\n\n" +
            "૫. ડેટા દૂર કરવાનો અધિકાર: પ્રોફાઇલ સેટિંગ્સ અથવા privacy@astrorashi.app દ્વારા ગમે ત્યારે ખાતું કાયમ માટે કાઢી શકાય છે."

        LanguageCode.KN -> "AstroRashi ವಿವರವಾದ ಗೌಪ್ಯತಾ ನೀತಿ ಮತ್ತು ಡೇಟಾ ಭದ್ರತೆ\n\n" +
            "1. ಬದ್ಧತೆ: AstroRashi ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ, ಜಾತಕ ಮತ್ತು ಸಂಭಾಷಣೆಗಳನ್ನು ಸುರಕ್ಷಿತವಾಗಿಡುತ್ತದೆ ಮತ್ತು ಎಂದಿಗೂ ಮಾರಾಟ ಮಾಡುವುದಿಲ್ಲ.\n\n" +
            "2. ಸಂಗ್ರಹಿಸುವ ಮಾಹಿತಿ: ಜನ್ಮ ದಿನಾಂಕ, ಸಮಯ, ಐಚ್ಛಿಕ ಲಿಂಗ ಮತ್ತು ನಗರದ ನಿರ್ದೇಶಾಂಕಗಳನ್ನು ನಿಖರವಾದ ಕುಂಡಲಿ, 36-ಗುಣ ಮಿಲನ ಮತ್ತು ಪಂಚಾಂಗ ಲೆಕ್ಕಾಚಾರಗಳಿಗೆ ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ. ಸೈನ್ ಇನ್ ನಂತರ ಮಾತ್ರ ಪ್ರೊಫೈಲ್‌ಗಳು Firebase ನಲ್ಲಿ ಉಳಿಸಲ್ಪಡುತ್ತವೆ.\n\n" +
            "3. ಅತಿಥಿ ಗೌಪ್ಯತೆ: ಲಾಗಿನ್ ಇಲ್ಲದೆ ಬಳಸುವಾಗ ಯಾವುದೇ ವೈಯಕ್ತಿಕ ಡೇಟಾವನ್ನು ಸರ್ವರ್‌ನಲ್ಲಿ ಉಳಿಸಲಾಗುವುದಿಲ್ಲ.\n\n" +
            "4. ಜಾಹೀರಾತು ಮತ್ತು ಬಿಲ್ಲಿಂಗ್: ಪ್ರೊಫೈಲ್ ಮತ್ತು ಸ್ಟೋರ್ ಹೊರತುಪಡಿಸಿ ಉಚಿತ ವಿಭಾಗಗಳಲ್ಲಿ AdMob ಜಾಹೀರಾತುಗಳು ಕಾಣಿಸುತ್ತವೆ ಮತ್ತು ಪಾವತಿಗಳು Google Play Billing ಮೂಲಕ ನಡೆಯುತ್ತವೆ.\n\n" +
            "5. ಅಳಿಸುವ ಹಕ್ಕು: ಪ್ರೊಫೈಲ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳು ಅಥವಾ privacy@astrorashi.app ಮೂಲಕ ಖಾತೆಯನ್ನು ಶಾಶ್ವತವಾಗಿ ಅಳಿಸಬಹುದು."

        LanguageCode.ML -> "AstroRashi വിശദമായ സ്വകാര്യതാ നയവും ഡാറ്റാ സുരക്ഷയും\n\n" +
            "1. പ്രതിബദ്ധത: AstroRashi നിങ്ങളുടെ വ്യക്തിഗത വിവരങ്ങളും ജാതകവും സംഭാഷണങ്ങളും സുരക്ഷിതമായി സൂക്ഷിക്കുന്നു.\n\n" +
            "2. ശേഖരിക്കുന്ന വിവരങ്ങൾ: ജനനത്തീയതി, സമയം, ഐച്ഛിക ലിംഗം, സ്ഥലം എന്നിവ കൃത്യമായ ജാതക, 36-ഗുണ പൊരുത്ത, പഞ്ചാംഗ കണക്കുകൾക്കായി മാത്രമാണ് ഉപയോഗിക്കുന്നത്. സൈൻ ഇൻ ചെയ്ത ശേഷം മാത്രമേ പ്രൊഫൈലുകൾ Firebase-ൽ സൂക്ഷിക്കുകയുള്ളൂ.\n\n" +
            "3. അതിഥി സ്വകാര്യത: ലോഗിൻ ചെയ്യാതെ ഉപയോഗിക്കുമ്പോൾ വ്യക്തിഗത വിവരങ്ങളൊന്നും ക്ലൗഡിൽ സൂക്ഷിക്കുന്നില്ല.\n\n" +
            "4. പരസ്യങ്ങളും ബില്ലിംഗും: പ്രൊഫൈലും സ്റ്റോറും ഒഴികെ സൗജന്യ ഭാഗങ്ങളിൽ AdMob പരസ്യങ്ങൾ പ്രദർശിപ്പിക്കുന്നു; പേയ്‌മെന്റുകൾ Google Play Billing വഴി മാത്രമാണ്.\n\n" +
            "5. ഡാറ്റ നീക്കം ചെയ്യൽ: പ്രൊഫൈൽ സെറ്റിംഗ്സ് അല്ലെങ്കിൽ privacy@astrorashi.app വഴി എപ്പോൾ വേണമെങ്കിലും അക്കൗണ്ട് സ്ഥിരമായി നീക്കം ചെയ്യാം."

        LanguageCode.PA -> "AstroRashi ਵਿਸਤ੍ਰਿਤ ਗੋਪਨੀਯਤਾ ਨੀਤੀ ਅਤੇ ਡੇਟਾ ਸੁਰੱਖਿਆ\n\n" +
            "1. ਵਚਨਬੱਧਤਾ: AstroRashi ਤੁਹਾਡੇ ਜਨਮ ਵੇਰਵਿਆਂ, ਕੁੰਡਲੀ ਅਤੇ ਗੱਲਬਾਤ ਦੀ ਗੋਪਨੀਯਤਾ ਦੀ ਰੱਖਿਆ ਕਰਦਾ ਹੈ ਅਤੇ ਕਦੇ ਡੇਟਾ ਨਹੀਂ ਵੇਚਦਾ।\n\n" +
            "2. ਇਕੱਤਰ ਜਾਣਕਾਰੀ: ਜਨਮ ਮਿਤੀ, ਸਮਾਂ, ਵਿਕਲਪਿਕ ਲਿੰਗ ਅਤੇ ਸ਼ਹਿਰ ਦੇ ਨਿਰਦੇਸ਼ਾਂਕ ਸਿਰਫ਼ ਸਹੀ ਕੁੰਡਲੀ, 36-ਗੁਣ ਮਿਲਾਣ ਅਤੇ ਪੰਚਾਂਗ ਗਣਨਾ ਲਈ ਵਰਤੇ ਜਾਂਦੇ ਹਨ। ਸਾਈਨ ਇਨ ਤੋਂ ਬਾਅਦ ਹੀ ਪ੍ਰੋਫਾਈਲ Firebase ਵਿੱਚ ਸੁਰੱਖਿਅਤ ਹੁੰਦੇ ਹਨ।\n\n" +
            "3. ਮਹਿਮਾਨ ਗੋਪਨੀਯਤਾ: ਲੌਗਇਨ ਤੋਂ ਬਿਨਾਂ ਕੋਈ ਨਿੱਜੀ ਡੇਟਾ ਸਰਵਰ 'ਤੇ ਸੁਰੱਖਿਅਤ ਨਹੀਂ ਕੀਤਾ ਜਾਂਦਾ।\n\n" +
            "4. ਇਸ਼ਤਿਹਾਰ ਅਤੇ ਬਿਲਿੰਗ: ਪ੍ਰੋਫਾਈਲ ਅਤੇ ਸਟੋਰ ਤੋਂ ਇਲਾਵਾ ਮੁਫ਼ਤ ਭਾਗਾਂ ਵਿੱਚ Google AdMob ਵਿਗਿਆਪਨ ਦਿਖਦੇ ਹਨ ਅਤੇ ਭੁਗਤਾਨ Google Play Billing ਰਾਹੀਂ ਹੁੰਦੇ ਹਨ।\n\n" +
            "5. ਹਟਾਉਣ ਦਾ ਅਧਿਕਾਰ: ਪ੍ਰੋਫਾਈਲ ਸੈਟਿੰਗਜ਼ ਜਾਂ privacy@astrorashi.app ਰਾਹੀਂ ਕਿਸੇ ਵੀ ਸਮੇਂ ਖਾਤਾ ਮਿਟਾਇਆ ਜਾ ਸਕਦਾ ਹੈ।"

        LanguageCode.OR -> "AstroRashi ବିସ୍ତୃତ ଗୋପନୀୟତା ନୀତି ଓ ଡାଟା ସୁରକ୍ଷା\n\n" +
            "୧. ପ୍ରତିବଦ୍ଧତା: AstroRashi ଆପଣଙ୍କ ବ୍ୟକ୍ତିଗତ ତଥ୍ୟ, ଜନ୍ମ କୁଣ୍ଡଳୀ ଓ ପରାମର୍ଶକୁ ସୁରକ୍ଷିତ ରଖେ ଏବଂ କେବେ ବି ଡାଟା ବିକ୍ରି କରେ ନାହିଁ।\n\n" +
            "୨. ସଂଗୃହୀତ ତଥ୍ୟ: ଜନ୍ମ ତାରିଖ, ସମୟ, ବୈକଳ୍ପିକ ଲିଙ୍ଗ ଓ ସହର ନିର୍ଦ୍ଦେଶାଙ୍କ କେବଳ ସଠିକ୍ କୁଣ୍ଡଳୀ, ୩୬-ଗୁଣ ମିଳନ ଓ ପଞ୍ଜିକା ଗଣନା ପାଇଁ ବ୍ୟବହୃତ ହୁଏ। ସାଇନ୍ ଇନ୍ ପରେ ହିଁ ପ୍ରୋଫାଇଲ୍ Firebase ରେ ସଂରକ୍ଷିତ ହୁଏ।\n\n" +
            "୩. ଅତିଥି ଗୋପନୀୟତା: ଲଗଇନ୍ ବିନା କୌଣସି ବ୍ୟକ୍ତିଗତ ଡାଟା ସର୍ଭରରେ ସଂରକ୍ଷିତ ହୁଏ ନାହିଁ।\n\n" +
            "୪. ବିଜ୍ଞାପନ ଓ ବିଲିଂ: ପ୍ରୋଫାଇଲ୍ ଓ ଷ୍ଟୋର ବ୍ୟତୀତ ମାଗଣା ମଡ୍ୟୁଲରେ AdMob ବିଜ୍ଞାପନ ଦେଖାଯାଏ ଏବଂ ଦେୟ Google Play Billing ଦ୍ୱାରା ହୁଏ।\n\n" +
            "୫. ବିଲୋପ ଅଧିକାର: ପ୍ରୋଫାଇଲ୍ ସେଟିଂସ୍ କିମ୍ବା privacy@astrorashi.app ମାଧ୍ୟମରେ ଆକାଉଣ୍ଟ ସ୍ଥାୟୀ ଭାବେ ହଟାଇପାରିବେ।"

        LanguageCode.AS -> "AstroRashi বিতং গোপনীয়তা নীতি আৰু তথ্য সুৰক্ষা\n\n" +
            "১. প্ৰতিশ্ৰুতি: AstroRashi-এ আপোনাৰ জন্ম তথ্য, কুণ্ডলী আৰু পৰামৰ্শৰ গোপনীয়তা সুৰক্ষিত ৰাখে আৰু কেতিয়াও তথ্য বিক্ৰী নকৰে।\n\n" +
            "২. সংগৃহীত তথ্য: জন্ম তাৰিখ, সময়, ঐচ্ছিক লিংগ আৰু চহৰৰ স্থানাংক কেৱল নিখুঁত কুণ্ডলী, ৩৬-গুণ মিলন আৰু পঞ্জিকা গণনাৰ বাবে ব্যৱহাৰ কৰা হয়। ছাইন ইনৰ পিছতহে প্ৰফাইল Firebase ত সংৰক্ষিত হয়।\n\n" +
            "৩. অতিথি গোপনীয়তা: লগইন নকৰাকৈ ব্যৱহাৰ কৰিলে কোনো ব্যক্তিগত তথ্য চাৰ্ভাৰত সংৰক্ষণ কৰা নহয়।\n\n" +
            "৪. বিজ্ঞাপন আৰু বিলিং: প্ৰফাইল আৰু ষ্ট'ৰৰ বাহিৰে বিনামূলীয়া অংশত AdMob বিজ্ঞাপন দেখুওৱা হয় আৰু পেমেন্ট Google Play Billing ৰ জৰিয়তে হয়।\n\n" +
            "৫. মচি পেলোৱাৰ অধিকাৰ: প্ৰফাইল ছেটিংছ বা privacy@astrorashi.app ৰ জৰিয়তে একাউণ্ট স্থায়ীভাৱে মচি পেলাব পাৰিব।"

        LanguageCode.UR -> "AstroRashi تفصیلی رازداری کی پالیسی اور ڈیٹا تحفظ\n\n" +
            "1. عزم: AstroRashi آپ کی ذاتی معلومات، زائچہ اور مشوروں کی رازداری کی مکمل حفاظت کرتا ہے اور کبھی ڈیٹا فروخت نہیں کرتا۔\n\n" +
            "2. جمع کردہ معلومات: تاریخِ پیدائش، وقت، اختیاری جنس اور شہر کے نقاط صرف درست کنڈلی، 36-گن میلان، سناسٹری اور پنچانگ حسابات کے لیے استعمال ہوتے ہیں۔ سائن ان کے بعد ہی پروفائلز Firebase پر محفوظ کیے جاتے ہیں۔\n\n" +
            "3. مہمان رازداری: لاگ ان کے بغیر کوئی گمنام اکاؤنٹ نہیں بنتا اور نہ ہی ذاتی ڈیٹا سرور پر محفوظ ہوتا ہے۔\n\n" +
            "4. اشتہارات اور بلنگ: پروفائل اور اسٹور کے علاوہ مفت حصوں میں Google AdMob اشتہارات دکھائے جاتے ہیں اور ادائیگیاں Google Play Billing کے ذریعے محفوظ طریقے سے ہوتی ہیں۔\n\n" +
            "5. حذف کرنے کا حق: آپ پروفائل سیٹنگز یا privacy@astrorashi.app کے ذریعے کسی بھی وقت اپنا اکاؤنٹ اور کلاؤڈ ڈیٹا مستقل طور پر حذف کر سکتے ہیں۔"

        LanguageCode.AR -> "سياسة الخصوصية وحوكمة البيانات التفصيلية في AstroRashi\n\n" +
            "1. التزامنا بالخصوصية: تلتزم AstroRashi Technologies بحماية بيانات ميلادك وخرائطك الفلكية واستشاراتك، ولا تقوم ببيع بياناتك أبداً.\n\n" +
            "2. البيانات التي نجمعها والغرض منها: يُستخدم تاريخ الميلاد ووقته والجنس الاختياري وإحداثيات المدينة حصرياً لحساب خرائط الميلاد وتوافق 36 غونا وتحليل العلاقات والتقويم الفيدي. لا تُحفظ بيانات الحساب إلا بعد تسجيل الدخول.\n\n" +
            "3. خصوصية وضع الضيف: يمكن للزوار استخدام الميزات المجانية دون إنشاء حساب Firebase مجهول، ولا يتم حفظ أي بيانات شخصية للضيف على الخوادم.\n\n" +
            "4. الإعلانات والفوترة: تظهر إعلانات AdMob الخاضعة لموافقة UMP في الأقسام المجانية (باستثناء الملف الشخصي والمتجر)، وتتم المدفوعات عبر Google Play Billing فقط.\n\n" +
            "5. حقوق الحذف والأمان: تُحمى البيانات عبر تشفير TLS وقواعد Firestore، ويمكنك تصدير بياناتك أو حذف حسابك نهائياً في أي وقت من إعدادات الملف الشخصي أو عبر privacy@astrorashi.app."
    }

    private fun termsBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "By accessing AstroRashi, you acknowledge that all Vedic birth charts, Ashtakoot Milan scores, Synastry readings, AI responses, and expert consultations are provided for spiritual, cultural, and informational reflection. They do not constitute licensed medical, psychiatric, legal, or financial advice. Users must be 18+ or supervised for paid consultations."
        LanguageCode.HI -> "AstroRashi का उपयोग करके आप स्वीकार करते हैं कि सभी वैदिक कुंडली, अष्टकूट मिलान, सिनैस्ट्री, AI उत्तर और विशेषज्ञ परामर्श आध्यात्मिक, सांस्कृतिक और सूचनात्मक मार्गदर्शन के लिए हैं। ये चिकित्सा, कानूनी या वित्तीय सलाह का विकल्प नहीं हैं।"
        LanguageCode.HINGLISH -> "AstroRashi use karne par aap maante hain ki sabhi Vedic Kundli, Ashtakoot Milan, Synastry, AI answers aur expert consultations spiritual aur informational guidance ke liye hain — yeh medical, legal ya financial advice ka option nahi hain."
        LanguageCode.BN -> "AstroRashi ব্যবহার করে আপনি সম্মত হচ্ছেন যে সকল কুষ্ঠি, অষ্টকূট মিলন, সিন্যাস্ট্রি ও পরামর্শ আধ্যাত্মিক ও সাংস্কৃতিক দিকনির্দেশনার জন্য প্রদত্ত এবং চিকিৎসা, আইনি বা আর্থিক পরামর্শের বিকল্প নয়।"
        LanguageCode.TA -> "AstroRashi-ஐப் பயன்படுத்துவதன் மூலம் ஜாதகம், பொருத்தம் மற்றும் ஆலோசனைகள் ஆன்மீக மற்றும் கலாச்சார வழிகாட்டலுக்காக மட்டுமே என்பதை நீங்கள் ஒப்புக்கொள்கிறீர்கள்; இவை மருத்துவ, சட்ட அல்லது நிதி ஆலோசனைக்கு மாற்றல்ல."
        LanguageCode.TE -> "AstroRashi ఉపయోగించడం ద్వారా కుండలి, పొంతన మరియు సంప్రదింపులు ఆధ్యాత్మిక మరియు సమాచార మార్గదర్శనం కోసమే అని మీరు అంగీకరిస్తున్నారు; ఇవి వైద్య, న్యాయ లేదా ఆర్థిక సలహాలకు ప్రత్యామ్నాయం కావు."
        LanguageCode.MR -> "AstroRashi वापरून तुम्ही मान्य करता की सर्व कुंडली, गुण मिलन, सिनॅस्ट्री व सल्ले आध्यात्मिक आणि सांस्कृतिक मार्गदर्शनासाठी आहेत; ते वैद्यकीय, कायदेशीर किंवा आर्थिक सल्ल्याचा पर्याय नाहीत."
        LanguageCode.GU -> "AstroRashi નો ઉપયોગ કરીને તમે સ્વીકારો છો કે તમામ કુંડળી, મિલાન અને પરામર્શ આધ્યાત્મિક અને સાંસ્કૃતિક માર્ગદર્શન માટે છે; તે તબીબી, કાનૂની કે નાણાકીય સલાહનો વિકલ્પ નથી."
        LanguageCode.KN -> "AstroRashi ಬಳಸುವ ಮೂಲಕ ಎಲ್ಲಾ ಜಾತಕ, ಗುಣ ಮಿಲನ ಮತ್ತು ಸಲಹೆಗಳು ಆಧ್ಯಾತ್ಮಿಕ ಮತ್ತು ಮಾಹಿತಿ ಮಾರ್ಗದರ್ಶನಕ್ಕಾಗಿ ಮಾತ್ರ ಎಂಬುದನ್ನು ನೀವು ಒಪ್ಪುತ್ತೀರಿ; ಇವು ವೈದ್ಯಕೀಯ, ಕಾನೂನು ಅಥವಾ ಹಣಕಾಸಿನ ಸಲಹೆಗೆ ಪರ್ಯಾಯವಲ್ಲ."
        LanguageCode.ML -> "AstroRashi ഉപയോഗിക്കുന്നതിലൂടെ എല്ലാ ജാതക ഫലങ്ങളും പൊരുത്തവും ഉപദേശങ്ങളും ആത്മീയവും സാംസ്കാരികവുമായ മാർഗ്ഗനിർദ്ദേശത്തിന് മാത്രമാണെന്നും വൈദ്യ, നിയമ, സാമ്പത്തിക ഉപദേശങ്ങൾക്ക് പകരമല്ലെന്നും നിങ്ങൾ സമ്മതിക്കുന്നു."
        LanguageCode.PA -> "AstroRashi ਦੀ ਵਰਤੋਂ ਕਰਕੇ ਤੁਸੀਂ ਮੰਨਦੇ ਹੋ ਕਿ ਸਾਰੀਆਂ ਕੁੰਡਲੀਆਂ, ਮਿਲਾਣ ਅਤੇ ਸਲਾਹਾਂ ਅਧਿਆਤਮਕ ਅਤੇ ਜਾਣਕਾਰੀ ਮਾਰਗਦਰਸ਼ਨ ਲਈ ਹਨ ਅਤੇ ਡਾਕਟਰੀ, ਕਾਨੂੰਨੀ ਜਾਂ ਵਿੱਤੀ ਸਲਾਹ ਦਾ ਬਦਲ ਨਹੀਂ ਹਨ।"
        LanguageCode.OR -> "AstroRashi ବ୍ୟବହାର କରି ଆପଣ ସ୍ୱୀକାର କରୁଛନ୍ତି ଯେ ସମସ୍ତ କୁଣ୍ଡଳୀ, ମିଳନ ଓ ପରାମର୍ଶ ଆଧ୍ୟାତ୍ମିକ ଓ ସାଂସ୍କୃତିକ ମାର୍ଗଦର୍ଶନ ପାଇଁ ଏବଂ ଡାକ୍ତରୀ, ଆଇନଗତ କିମ୍ବା ଆର୍ଥିକ ପରାମର୍ଶର ବିକଳ୍ପ ନୁହେଁ।"
        LanguageCode.AS -> "AstroRashi ব্যৱহাৰ কৰি আপুনি সন্মত হয় যে সকলো কুণ্ডলী, মিলন আৰু পৰামৰ্শ আধ্যাত্মিক আৰু সাংস্কৃতিক নিৰ্দেশনাৰ বাবেহে, চিকিৎসা, আইনী বা বিত্তীয় পৰামৰ্শৰ বিকল্প নহয়।"
        LanguageCode.UR -> "AstroRashi استعمال کرتے ہوئے آپ تسلیم کرتے ہیں کہ تمام زائچے، کنڈلی میلان، سناسٹری اور مشورے صرف روحانی اور تعلیمی رہنمائی کے لیے ہیں اور طبی، قانونی یا مالی مشورے کا نعم البدل نہیں ہیں۔"
        LanguageCode.AR -> "باستخدامك لتطبيق AstroRashi، فإنك تقر بأن جميع الخرائط والتوافقات والاستشارات مقدمة للإرشاد الروحي والثقافي والمعرفي فقط، ولا تُغني عن الاستشارة الطبية أو القانونية أو المالية المتخصصة."
    }

    private fun refundBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "All AstroRashi subscriptions, one-time Ad-Free passes, and 1-on-1 Expert Consultation bookings are processed through Google Play Billing. Recurring subscriptions can be cancelled anytime in Google Play Store → Payments & Subscriptions; benefits remain active until the end of the paid billing cycle. Eligible refund requests follow Google Play's standard refund policy."
        LanguageCode.HI -> "सभी AstroRashi सदस्यताएँ, Ad-Free पास और विशेषज्ञ परामर्श Google Play Billing के माध्यम से संसाधित होते हैं। आवर्ती सदस्यता को Google Play Store सेटिंग्स से कभी भी रद्द किया जा सकता है और भुगतान अवधि के अंत तक लाभ सक्रिय रहते हैं।"
        LanguageCode.HINGLISH -> "Sabhi AstroRashi subscriptions, Ad-Free passes aur Expert bookings Google Play Billing ke through process hoti hain. Subscriptions Google Play Store se kabhi bhi cancel ho sakti hain aur billing cycle ke end tak active rehti hain."
        LanguageCode.BN -> "সকল AstroRashi সাবস্ক্রিপশন, বিজ্ঞাপনমুক্ত পাস এবং পরামর্শ বুকিং Google Play Billing-এর মাধ্যমে সম্পন্ন হয়। Google Play Store অ্যাকাউন্ট থেকে যেকোনো সময় সাবস্ক্রিপশন বাতিল করা যায় এবং বর্তমান বিলিং চক্র শেষ হওয়া পর্যন্ত সুবিধা সক্রিয় থাকে।"
        LanguageCode.TA -> "அனைத்து AstroRashi சந்தாக்கள், விளம்பரமில்லா பாஸ் மற்றும் ஆலோசனை முன்பதிவுகள் Google Play Billing மூலம் செயல்படுகின்றன. Google Play Store அமைப்புகளில் எப்போது வேண்டுமானாலும் சந்தாவை ரத்து செய்யலாம்."
        LanguageCode.TE -> "అన్ని AstroRashi సభ్యత్వాలు, ప్రకటన రహిత పాస్ మరియు సంప్రదింపు బుకింగ్‌లు Google Play Billing ద్వారా ప్రాసెస్ చేయబడతాయి. Google Play Store ఖాతా సెట్టింగ్‌ల నుండి ఎప్పుడైనా రద్దు చేయవచ్చు."
        LanguageCode.MR -> "सर्व AstroRashi सबस्क्रिप्शन्स, जाहिरातमुक्त पास आणि तज्ज्ञ बुकिंग्स Google Play Billing द्वारे प्रक्रिया केल्या जातात. Google Play Store मधून सबस्क्रिप्शन कधीही रद्द करता येते."
        LanguageCode.GU -> "તમામ AstroRashi સભ્યપદ, Ad-Free પાસ અને નિષ્ણાત બુકિંગ Google Play Billing દ્વારા પ્રોસેસ થાય છે. Google Play Store સેટિંગ્સમાંથી ગમે ત્યારે રદ કરી શકાય છે."
        LanguageCode.KN -> "ಎಲ್ಲಾ AstroRashi ಚಂದಾದಾರಿಕೆಗಳು ಮತ್ತು ಬುಕಿಂಗ್‌ಗಳು Google Play Billing ಮೂಲಕ ಪ್ರಕ್ರಿಯೆಗೊಳ್ಳುತ್ತವೆ. Google Play Store ಸೆಟ್ಟಿಂಗ್‌ಗಳಿಂದ ಯಾವಾಗ ಬೇಕಾದರೂ ರದ್ದುಗೊಳಿಸಬಹುದು."
        LanguageCode.ML -> "എല്ലാ AstroRashi സബ്സ്ക്രിപ്ഷനുകളും Ad-Free പാസും ബുക്കിംഗുകളും Google Play Billing വഴിയാണ് കൈകാര്യം ചെയ്യുന്നത്. Google Play Store വഴി എപ്പോൾ വേണമെങ്കിലും റദ്ദാക്കാം."
        LanguageCode.PA -> "ਸਾਰੀਆਂ AstroRashi ਮੈਂਬਰਸ਼ਿਪਾਂ ਅਤੇ ਬੁਕਿੰਗਾਂ Google Play Billing ਰਾਹੀਂ ਹੁੰਦੀਆਂ ਹਨ। Google Play Store ਸੈਟਿੰਗਜ਼ ਤੋਂ ਕਿਸੇ ਵੀ ਸਮੇਂ ਰੱਦ ਕੀਤਾ ਜਾ ਸਕਦਾ ਹੈ।"
        LanguageCode.OR -> "ସମସ୍ତ AstroRashi ସଦସ୍ୟତା ଓ ବୁକିଂ Google Play Billing ମାଧ୍ୟମରେ ହୁଏ। Google Play Store ସେଟିଂସ୍ ରୁ ଯେକୌଣସି ସମୟରେ ବାତିଲ୍ କରିହେବ।"
        LanguageCode.AS -> "সকলো AstroRashi ছাবস্ক্ৰিপশ্বন আৰু বুকিং Google Play Billing ৰ জৰিয়তে হয়। Google Play Store ছেটিংছৰ পৰা যিকোনো সময়তে বাতিল কৰিব পাৰি।"
        LanguageCode.UR -> "تمام AstroRashi سبسکرپشنز اور بکنگز Google Play Billing کے ذریعے عمل میں آتی ہیں۔ Google Play Store کی ترتیبات سے کسی بھی وقت منسوخ کیا جا سکتا ہے۔"
        LanguageCode.AR -> "تُعالج جميع اشتراكات AstroRashi وترقيات إزالة الإعلانات وجلسات الخبراء عبر Google Play Billing. يمكنك الإلغاء في أي وقت من إعدادات متجر Google Play وتستمر المزايا حتى نهاية فترة الفوترة الحالية."
    }

    private fun deliveryBody(lang: LanguageCode): String = when (lang) {
        LanguageCode.EN -> "AstroRashi is a 100% digital platform. Unlocked Premium features, Kundli Match Synastry dossiers, Life Insights PDF/Word downloads, and scheduled 1-on-1 consultation rooms are activated instantaneously inside the app upon confirmation. No physical shipping is required."
        LanguageCode.HI -> "AstroRashi एक पूर्णतः डिजिटल सेवा है। अनलॉक की गई प्रीमियम सुविधाएँ, कुंडली मिलान PDF डोजियर और परामर्श सत्र सत्यापन के तुरंत बाद ऐप में सक्रिय हो जाते हैं। किसी भौतिक डिलीवरी की आवश्यकता नहीं है।"
        LanguageCode.HINGLISH -> "AstroRashi ek 100% digital platform hai. Unlocked Premium features, Match PDF dossiers aur consultation rooms confirmation ke turant baad app mein activate ho jaate hain."
        LanguageCode.BN -> "AstroRashi সম্পূর্ণ ডিজিটাল প্ল্যাটফর্ম। প্রিমিয়াম সুবিধা, কুষ্ঠি ম্যাচ PDF এবং পরামর্শ কক্ষ নিশ্চিতকরণের সাথে সাথেই অ্যাপে সক্রিয় হয়।"
        LanguageCode.TA -> "AstroRashi ஒரு முழுமையான டிஜிட்டல் தளம். பிரீமியம் அம்சங்கள், ஜாதகப் பொருத்த PDF மற்றும் ஆலோசனை அறைகள் உறுதிப்படுத்தப்பட்ட உடனே செயலியில் செயல்படும்."
        LanguageCode.TE -> "AstroRashi పూర్తిగా డిజిటల్ వేదిక. ప్రీమియం ఫీచర్లు, PDF డాక్యుమెంట్లు మరియు సంప్రదింపు గదులు నిర్ధారణ అయిన వెంటనే యాప్‌లో యాక్టివేట్ అవుతాయి."
        LanguageCode.MR -> "AstroRashi हे पूर्णपणे डिजिटल व्यासपीठ आहे. प्रीमियम सुविधा, PDF अहवाल आणि सल्लामसलत कक्ष पुष्टीनंतर लगेच ॲपमध्ये सक्रिय होतात."
        LanguageCode.GU -> "AstroRashi સંપૂર્ણપણે ડિજિટલ પ્લેટફોર્મ છે. પ્રીમિયમ સુવિધાઓ, PDF ફાઇલો અને પરામર્શ સત્રો ચકાસણી પછી તરત જ એપમાં સક્રિય થાય છે."
        LanguageCode.KN -> "AstroRashi ಸಂಪೂರ್ಣವಾಗಿ ಡಿಜಿಟಲ್ ವೇದಿಕೆಯಾಗಿದೆ. ಪ್ರೀಮಿಯಂ ಸೌಲಭ್ಯಗಳು, PDF ವರದಿಗಳು ಮತ್ತು ಸಲಹಾ ಕೊಠಡಿಗಳು ದೃಢೀಕರಣದ ತಕ್ಷಣ ಆ್ಯಪ್‌ನಲ್ಲಿ ಸಕ್ರಿಯಗೊಳ್ಳುತ್ತವೆ."
        LanguageCode.ML -> "AstroRashi പൂർണ്ണമായും ഡിജിറ്റൽ പ്ലാറ്റ്‌ഫോമാണ്. പ്രീമിയം ഫീച്ചറുകളും PDF രേഖകളും കൺസൾട്ടേഷൻ മുറികളും സ്ഥിരീകരണത്തിന് ശേഷം ഉടൻ ആപ്പിൽ ലഭ്യമാകും."
        LanguageCode.PA -> "AstroRashi ਇੱਕ ਪੂਰੀ ਤਰ੍ਹਾਂ ਡਿਜੀਟਲ ਪਲੇਟਫਾਰਮ ਹੈ। ਪ੍ਰੀਮੀਅਮ ਸਹੂਲਤਾਂ, PDF ਰਿਪੋਰਟਾਂ ਅਤੇ ਸਲਾਹ ਸੈਸ਼ਨ ਪੁਸ਼ਟੀ ਤੋਂ ਤੁਰੰਤ ਬਾਅਦ ਐਪ ਵਿੱਚ ਸਰਗਰਮ ਹੋ ਜਾਂਦੇ ਹਨ।"
        LanguageCode.OR -> "AstroRashi ଏକ ସମ୍ପୂର୍ଣ୍ଣ ଡିଜିଟାଲ୍ ପ୍ଲାଟଫର୍ମ। ପ୍ରିମିୟମ୍ ସୁବିଧା, PDF ଡକ୍ୟୁମେଣ୍ଟ ଓ ପରାମର୍ଶ କକ୍ଷ ନିଶ୍ଚିତକରଣ ପରେ ତୁରନ୍ତ ଆପ୍‌ରେ ସକ୍ରିୟ ହୁଏ।"
        LanguageCode.AS -> "AstroRashi সম্পূৰ্ণ ডিজিটেল মঞ্চ। প্ৰিমিয়াম সুবিধা, PDF নথি আৰু পৰামৰ্শ কোঠাসমূহ নিশ্চিতকৰণৰ লগে লগে এপত সক্ৰিয় হয়।"
        LanguageCode.UR -> "AstroRashi ایک مکمل ڈیجیٹل پلیٹ فارم ہے۔ پریمیم خصوصیات، PDF رپورٹس اور مشاورتی سیشن تصدیق کے فوراً بعد ایپ میں فعال ہو جاتے ہیں۔"
        LanguageCode.AR -> "منصة AstroRashi رقمية بالكامل؛ حيث تُفعَّل مزايا العضوية وملفات PDF وغرف الاستشارة فورياً داخل التطبيق بمجرد التأكيد دون الحاجة لشحن مادي."
    }
}
