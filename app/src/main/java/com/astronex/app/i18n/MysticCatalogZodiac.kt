package com.astronex.app.i18n

import com.astronex.app.model.LanguageCode
import com.astronex.app.ui.components.mystic.ZodiacSignData

object MysticCatalogZodiac {
    private val signIds = listOf(
        "aries", "taurus", "gemini", "cancer", "leo", "virgo",
        "libra", "scorpio", "sagittarius", "capricorn", "aquarius", "pisces"
    )

    private val coreTraitMaps: Map<LanguageCode, Map<String, String>> = mapOf(
        LanguageCode.HI to mapOf(
            "aries" to "निडर नेतृत्व, निर्णायक कर्म और अदम्य साहस।",
            "taurus" to "स्थायी समृद्धि, कलात्मक सौंदर्य और अटूट निष्ठा।",
            "gemini" to "बहुमुखी बुद्धि, वाक्पटुता और ज्ञान का तीव्र संश्लेषण।",
            "cancer" to "गहरी भावनात्मक समझ, संरक्षण और प्रबल अंतर्ज्ञान।",
            "leo" to "राजसी तेज, उदार हृदय और रचनात्मक आत्म-अभिव्यक्ति।",
            "virgo" to "सूक्ष्म विवेक, सेवा भावना और निपुण कार्यकुशलता।",
            "libra" to "न्यायप्रिय संतुलन, सौम्यता और कूटनीतिक कौशल।",
            "scorpio" to "गहन रूपांतरण, निडर गहराई और गुप्त अंतर्दृष्टि।",
            "sagittarius" to "दार्शनिक ज्ञान, धर्मनिष्ठ आशावाद और दूरदर्शी खोज।",
            "capricorn" to "धैर्यशील निर्माण, अनुशासन और कर्मठ अधिकार।",
            "aquarius" to "मानवतावादी दृष्टिकोण, नवाचार और सामूहिक चेतना।",
            "pisces" to "सार्वभौमिक करुणा, आध्यात्मिक गहराई और काव्यात्मक कल्पना।"
        ),
        LanguageCode.HINGLISH to mapOf(
            "aries" to "Nidar leadership, tez decision aur unstoppable himmat.",
            "taurus" to "Tikau samriddhi, kalatmak pasand aur pakki wafa.",
            "gemini" to "Tez buddhi, shaandar communication aur multi-talent.",
            "cancer" to "Gahri emotional samajh, parivar prem aur tez intuition.",
            "leo" to "Shahi tej, bada dil aur creative leadership.",
            "virgo" to "Barik parakh, seva bhaav aur perfection.",
            "libra" to "Balance, nyay aur charm ke saath rishte nibhana.",
            "scorpio" to "Gahri soch, strong willpower aur rahasyamayi samajh.",
            "sagittarius" to "Gyan, dharma, positive soch aur naye safar.",
            "capricorn" to "Anushasan, lambi planning aur mehnat se safalta.",
            "aquarius" to "Naye ideas, samaj seva aur alag soch.",
            "pisces" to "Karuna, adhyatmikta aur kalpana shakti."
        ),
        LanguageCode.BN to mapOf(
            "aries" to "নির্ভীক নেতৃত্ব, দৃঢ় পদক্ষেপ এবং অদম্য সাহস।",
            "taurus" to "স্থায়ী সমৃদ্ধি, নান্দনিক রুচি এবং অটুট বিশ্বস্ততা।",
            "gemini" to "বহুমুখী বুদ্ধি, বাগ্মিতা এবং দ্রুত জ্ঞান আহরণ।",
            "cancer" to "গভীর আবেগিক বুদ্ধিমত্তা, যত্নশীলতা এবং অন্তর্দৃষ্টি।",
            "leo" to "রাজকীয় তেজ, উদারতা এবং সৃজনশীল আত্মপ্রকাশ।",
            "virgo" to "তীক্ষ্ণ বিশ্লেষণ, সেবার মনোভাব এবং নিখুঁত দক্ষতা।",
            "libra" to "ন্যায়পরায়ণ ভারসাম্য, সম্পর্কের মাধুর্য এবং কূটনীতি।",
            "scorpio" to "গভীর রূপান্তর, প্রবল মানসিক শক্তি এবং সূক্ষ্ম অন্তর্দৃষ্টি।",
            "sagittarius" to "দার্শনিক প্রজ্ঞা, আশাবাদ এবং সত্যের অনুসন্ধান।",
            "capricorn" to "অবিচল অধ্যবসায়, শৃঙ্খলা এবং কর্মময় নেতৃত্ব।",
            "aquarius" to "মানবতাবাদী দৃষ্টিভঙ্গি, উদ্ভাবনী চিন্তা এবং স্বাধীনতা।",
            "pisces" to "সর্বজনীন করুণা, আধ্যাত্মিক গভীরতা এবং সৃজনশীল কল্পনা।"
        ),
        LanguageCode.TA to mapOf(
            "aries" to "அஞ்சாமை, துணிச்சலான செயல் மற்றும் தர்ம வீரம்.",
            "taurus" to "நிலையான வளம், கலை நயம் மற்றும் தளராத விசுவாசம்.",
            "gemini" to "பன்முக அறிவு, தெளிவான பேச்சு மற்றும் விரைவான புரிதல்.",
            "cancer" to "ஆழ்ந்த உணர்வு நுண்ணறிவு, பாசம் மற்றும் உள்ளுணர்வு.",
            "leo" to "அரச ஒளி, பெருந்தன்மை மற்றும் படைப்பாற்றல்.",
            "virgo" to "நுட்பமான பகுப்பாய்வு, சேவை மனப்பான்மை மற்றும் நேர்த்தி.",
            "libra" to "நடுநிலை நீதி, உறவு நயம் மற்றும் சமநிலை.",
            "scorpio" to "ஆழ்ந்த மாற்றம், அசைக்க முடியாத உறுதி மற்றும் உள்ளொளி.",
            "sagittarius" to "தத்துவ ஞானம், நன்னம்பிக்கை மற்றும் உயர்ந்த தேடல்.",
            "capricorn" to "பொறுமை, ஒழுக்கம் மற்றும் நீடித்த சாதனை.",
            "aquarius" to "மனிதநேயப் பார்வை, புதுமை மற்றும் சுயசிந்தனை.",
            "pisces" to "உலகளாவிய கருணை, ஆன்மீக ஆழம் மற்றும் கற்பனை வளம்."
        ),
        LanguageCode.TE to mapOf(
            "aries" to "నిర్భయమైన నాయకత్వం, వేగవంతమైన నిర్ణయాలు మరియు ధైర్యం.",
            "taurus" to "స్థిరమైన సంపద, కళాత్మక అభిరుచి మరియు నిబద్ధత.",
            "gemini" to "బహుముఖ ప్రజ్ఞ, వాక్చాతుర్యం మరియు విశ్లేషణ.",
            "cancer" to "లోతైన భావోద్వేగ మేధస్సు, ఆప్యాయత మరియు అంతర్దృష్టి.",
            "leo" to "రాజసం, ఉదార స్వభావం మరియు సృజనాత్మకత.",
            "virgo" to "నిశితమైన వివేచన, సేవాభావం మరియు నైపుణ్యం.",
            "libra" to "సమతుల్య న్యాయం, మృదుస్వభావం మరియు దౌత్యం.",
            "scorpio" to "లోతైన పరివర్తన, అచంచల సంకల్పం మరియు అంతర్జ్ఞానం.",
            "sagittarius" to "తాత్విక జ్ఞానం, ఆశావాదం మరియు ఉన్నత అన్వేషణ.",
            "capricorn" to "క్రమశిక్షణ, ఓర్పు మరియు దీర్ఘకాలిక విజయం.",
            "aquarius" to "మానవతావాద దృష్టి, నూతన ఆవిష్కరణలు మరియు స్వేచ్ఛా భావం.",
            "pisces" to "విశ్వవ్యాప్త కరుణ, ఆధ్యాత్మిక లోతు మరియు కల్పనా శక్తి."
        ),
        LanguageCode.MR to mapOf(
            "aries" to "निर्भीड नेतृत्व, निर्णायक कृती आणि अदम्य धैर्य.",
            "taurus" to "स्थिर समृद्धी, कलासक्त दृष्टी आणि अढळ निष्ठा.",
            "gemini" to "अष्टपैलू बुद्धिमत्ता, संवाद कौशल्य आणि चपळता.",
            "cancer" to "सखोल भावनिक जाण, संरक्षण आणि तीव्र अंतर्ज्ञान.",
            "leo" to "राजसी तेज, उदार मन आणि सर्जनशील अभिव्यक्ती.",
            "virgo" to "तीक्ष्ण विवेक, सेवाभाव आणि अचूक कार्यकौशल्य.",
            "libra" to "न्यायप्रिय समतोल, सौंदर्यदृष्टी आणि मुत्सद्देगिरी.",
            "scorpio" to "सखोल परिवर्तन, अढळ निश्चय आणि गूढ अंतर्दृष्टी.",
            "sagittarius" to "तत्त्वज्ञान, धर्मनिष्ठ आशावाद आणि दूरदृष्टी.",
            "capricorn" to "चिकाटी, शिस्त आणि दीर्घकालीन कर्तबगारी.",
            "aquarius" to "मानवतावादी दृष्टिकोन, नाविन्य आणि स्वतंत्र विचार.",
            "pisces" to "वैश्विक करुणा, आध्यात्मिक खोली आणि संवेदनशील कल्पना."
        ),
        LanguageCode.GU to mapOf(
            "aries" to "નિર્ભય નેતૃત્વ, નિર્ણાયક કર્મ અને અદમ્ય હિંમત.",
            "taurus" to "સ્થાયી સમૃદ્ધિ, કલાત્મક રુચિ અને અતૂટ વફાદારી.",
            "gemini" to "બહુમુખી બુદ્ધિ, વાક્ચાતુર્ય અને ઝડપી સમજ.",
            "cancer" to "ઊંડી ભાવનાત્મક સમજ, લાગણી અને અંતઃસ્ફુરણા.",
            "leo" to "રાજસી તેજ, ઉદાર હૃદય અને સર્જનાત્મકતા.",
            "virgo" to "સૂક્ષ્મ વિવેક, સેવાભાવ અને કુશળતા.",
            "libra" to "ન્યાયપ્રિય સંતુલન, સૌમ્યતા અને કૂટનીતિ.",
            "scorpio" to "ઊંડું પરિવર્તન, અડગ સંકલ્પ અને ગૂઢ સમજ.",
            "sagittarius" to "દાર્શનિક જ્ઞાન, આશાવાદ અને દૂરંદેશી.",
            "capricorn" to "ધૈર્ય, શિસ્ત અને કર્મઠ નેતૃત્વ.",
            "aquarius" to "માનવતાવાદી વિચાર, નવીનતા અને સ્વતંત્ર દૃષ્ટિ.",
            "pisces" to "સાર્વત્રિક કરુણા, આધ્યાત્મિક ઊંડાણ અને કલ્પનાશક્તિ."
        ),
        LanguageCode.KN to mapOf(
            "aries" to "ನಿರ್ಭೀತ ನಾಯಕತ್ವ, ನಿರ್ಣಾಯಕ ಕ್ರಿಯೆ ಮತ್ತು ಅಪಾರ ಧೈರ್ಯ.",
            "taurus" to "ಸ್ಥಿರ ಸಂಪತ್ತು, ಕಲಾತ್ಮಕ ಅಭಿರುಚಿ ಮತ್ತು ಅಚಲ ನಿಷ್ಠೆ.",
            "gemini" to "ಬಹುಮುಖ ಬುದ್ಧಿಮತ್ತೆ, ಸಂವಹನ ಕಲೆ ಮತ್ತು ಚುರುಕುತನ.",
            "cancer" to "ಆಳವಾದ ಭಾವನಾತ್ಮಕ ಬುದ್ಧಿ, ಪೋಷಣೆ ಮತ್ತು ಅಂತರ್ದೃಷ್ಟಿ.",
            "leo" to "ರಾಜತೇಜಸ್ಸು, ಉದಾರ ಹೃದಯ ಮತ್ತು ಸೃಜನಶೀಲತೆ.",
            "virgo" to "ಸೂಕ್ಷ್ಮ ವಿವೇಚನೆ, ಸೇವಾ ಮನೋಭಾವ ಮತ್ತು ಕೌಶಲ್ಯ.",
            "libra" to "ನ್ಯಾಯಸಮ್ಮತ ಸಮತೋಲನ, ಸೌಜನ್ಯ ಮತ್ತು ರಾಜತಾಂತ್ರಿಕತೆ.",
            "scorpio" to "ಆಳವಾದ ರೂಪಾಂತರ, ದೃಢ ಸಂಕಲ್ಪ ಮತ್ತು ಅಂತರ್ಜ್ಞಾನ.",
            "sagittarius" to "ತಾತ್ವಿಕ ಜ್ಞಾನ, ಆಶಾವಾದ ಮತ್ತು ಸತ್ಯಾನ್ವೇಷಣೆ.",
            "capricorn" to "ಶಿಸ್ತು, ತಾಳ್ಮೆ ಮತ್ತು ದೀರ್ಘಕಾಲೀನ ಸಾಧನೆ.",
            "aquarius" to "ಮಾನವತಾವಾದಿ ದೃಷ್ಟಿ, ನಾವೀನ್ಯತೆ ಮತ್ತು ಸ್ವತಂತ್ರ ಚಿಂತನೆ.",
            "pisces" to "ವಿಶ್ವಕರುಣೆ, ಆಧ್ಯಾತ್ಮಿಕ ಆಳ ಮತ್ತು ಕಲ್ಪನಾಶಕ್ತಿ."
        ),
        LanguageCode.ML to mapOf(
            "aries" to "നിർഭയമായ നേതൃത്വം, ഉറച്ച തീരുമാനം, ധൈര്യം.",
            "taurus" to "സ്ഥിരമായ ഐശ്വര്യം, കലാബോധം, വിശ്വസ്തത.",
            "gemini" to "ബഹുമുഖ ബുദ്ധി, ആശയവിനിമയ മികവ്, വേഗത.",
            "cancer" to "ആഴത്തിലുള്ള സഹാനുഭൂതി, കരുതൽ, ഉൾക്കാഴ്ച.",
            "leo" to "രാജകീയ തേജസ്സ്, ഉദാരത, സർഗ്ഗാത്മകത.",
            "virgo" to "സൂക്ഷ്മനിരീക്ഷണം, സേവനമനോഭാവം, കൃത്യത.",
            "libra" to "നീതിബോധം, സൗമ്യത, നയതന്ത്രജ്ഞത.",
            "scorpio" to "ആത്മീയ പരിവർത്തനം, നിശ്ചയദാർഢ്യം, ഉൾക്കരുത്ത്.",
            "sagittarius" to "തത്ത്വചിന്ത, ശുഭാപ്തിവിശ്വാസം, ജ്ഞാനാന്വേഷണം.",
            "capricorn" to "അച്ചടക്കം, ക്ഷമ, കഠിനാധ്വാനത്തിലൂടെയുള്ള വിജയം.",
            "aquarius" to "മനുഷ്യസ്നേഹം, നവീന ചിന്ത, സ്വതന്ത്ര വീക്ഷണം.",
            "pisces" to "അനുകമ്പ, ആത്മീയ ആഴം, ഭാവനാസമ്പന്നത."
        ),
        LanguageCode.PA to mapOf(
            "aries" to "ਨਿਡਰ ਅਗਵਾਈ, ਫੈਸਲਾਕੁੰਨ ਕਦਮ ਅਤੇ ਅਟੁੱਟ ਹੌਸਲਾ।",
            "taurus" to "ਸਥਾਈ ਖੁਸ਼ਹਾਲੀ, ਕਲਾਤਮਕ ਪਸੰਦ ਅਤੇ ਪੱਕੀ ਵਫ਼ਾਦਾਰੀ।",
            "gemini" to "ਬਹੁਪੱਖੀ ਬੁੱਧੀ, ਪ੍ਰਭਾਵਸ਼ਾਲੀ ਬੋਲਚਾਲ ਅਤੇ ਤੇਜ਼ ਸਮਝ।",
            "cancer" to "ਡੂੰਘੀ ਭਾਵਨਾਤਮਕ ਸਮਝ, ਸੰਭਾਲ ਅਤੇ ਅੰਤਰ-ਦ੍ਰਿਸ਼ਟੀ।",
            "leo" to "ਸ਼ਾਹੀ ਤੇਜ, ਖੁੱਲ੍ਹਾ ਦਿਲ ਅਤੇ ਰਚਨਾਤਮਕਤਾ।",
            "virgo" to "ਬਾਰੀਕ ਸਮਝ, ਸੇਵਾ ਭਾਵਨਾ ਅਤੇ ਕਾਰਜ ਕੁਸ਼ਲਤਾ।",
            "libra" to "ਨਿਆਂਪਸੰਦ ਸੰਤੁਲਨ, ਸਲੀਕਾ ਅਤੇ ਸਿਆਣਪ।",
            "scorpio" to "ਡੂੰਘਾ ਪਰਿਵਰਤਨ, ਮਜ਼ਬੂਤ ਇਰਾਦਾ ਅਤੇ ਅੰਦਰੂਨੀ ਸੂਝ।",
            "sagittarius" to "ਦਾਰਸ਼ਨਿਕ ਗਿਆਨ, ਧਾਰਮਿਕ ਆਸ਼ਾਵਾਦ ਅਤੇ ਦੂਰਅੰਦੇਸ਼ੀ।",
            "capricorn" to "ਅਨੁਸ਼ਾਸਨ, ਸਬਰ ਅਤੇ ਮਿਹਨਤ ਨਾਲ ਸਫਲਤਾ।",
            "aquarius" to "ਮਾਨਵਤਾਵਾਦੀ ਸੋਚ, ਨਵੀਨਤਾ ਅਤੇ ਆਜ਼ਾਦ ਖਿਆਲ।",
            "pisces" to "ਸਰਬੱਤ ਦਾ ਭਲਾ, ਅਧਿਆਤਮਕ ਡੂੰਘਾਈ ਅਤੇ ਕਲਪਨਾ ਸ਼ਕਤੀ।"
        ),
        LanguageCode.OR to mapOf(
            "aries" to "ନିର୍ଭୀକ ନେତୃତ୍ୱ, ଦୃଢ଼ କର୍ମ ଓ ଅଦମ୍ୟ ସାହସ।",
            "taurus" to "ସ୍ଥାୟୀ ସମୃଦ୍ଧି, ସୌନ୍ଦର୍ଯ୍ୟବୋଧ ଓ ଅଟଳ ବିଶ୍ୱସ୍ତତା।",
            "gemini" to "ବହୁମୁଖୀ ବୁଦ୍ଧି, ବାକ୍‌ଚାତୁରୀ ଓ ତ୍ୱରିତ ଜ୍ଞାନ ଗ୍ରହଣ।",
            "cancer" to "ଗଭୀର ଭାବନାତ୍ମକ ବୁଦ୍ଧି, ଯତ୍ନଶୀଳତା ଓ ଅନ୍ତର୍ଦୃଷ୍ଟି।",
            "leo" to "ରାଜକୀୟ ତେଜ, ଉଦାରତା ଓ ସୃଜନଶୀଳତା।",
            "virgo" to "ସୂକ୍ଷ୍ମ ବିଚାର, ସେବାଭାବ ଓ ନିପୁଣତା।",
            "libra" to "ନ୍ୟାୟପୂର୍ଣ୍ଣ ସନ୍ତୁଳନ, ସମ୍ପର୍କର ମାଧୁର୍ଯ୍ୟ ଓ କୂଟନୀତି।",
            "scorpio" to "ଗଭୀର ରୂପାନ୍ତରଣ, ଅଟଳ ସଂକଳ୍ପ ଓ ରହସ୍ୟବୋଧ।",
            "sagittarius" to "ଦାର୍ଶନିକ ପ୍ରଜ୍ଞା, ଆଶାବାଦ ଓ ସତ୍ୟାନ୍ୱେଷଣ।",
            "capricorn" to "ଶୃଙ୍ଖଳା, ଧୈର୍ଯ୍ୟ ଓ କର୍ମନିଷ୍ଠ ସଫଳତା।",
            "aquarius" to "ମାନବତାବାଦୀ ଦୃଷ୍ଟି, ନବସୃଜନ ଓ ସ୍ୱାଧୀନ ଚିନ୍ତା।",
            "pisces" to "ସାର୍ବଜନୀନ କରୁଣା, ଆଧ୍ୟାତ୍ମିକ ଗଭୀରତା ଓ କଳ୍ପନା ଶକ୍ତି।"
        ),
        LanguageCode.AS to mapOf(
            "aries" to "নিৰ্ভীক নেতৃত্ব, দৃঢ় পদক্ষেপ আৰু অদম্য সাহস।",
            "taurus" to "স্থায়ী সমৃদ্ধি, কলাত্মক ৰুচি আৰু অটুট নিষ্ঠা।",
            "gemini" to "বহুমুখী বুদ্ধি, বাকপটুতা আৰু তীক্ষ্ণ বোধশক্তি।",
            "cancer" to "গভীৰ আৱেগিক বুদ্ধিমত্তা, মৰম আৰু অন্তৰ্দৃষ্টি।",
            "leo" to "ৰাজকীয় তেজ, উদাৰ হৃদয় আৰু সৃজনশীলতা।",
            "virgo" to "সূক্ষ্ম বিচাৰ, সেৱাৰ মনোভাৱ আৰু দক্ষতা।",
            "libra" to "ন্যায়পৰায়ণ ভাৰসাম্য, সৌহাৰ্দ্য আৰু কূটনীতি।",
            "scorpio" to "গভীৰ ৰূপান্তৰ, অটল সংকল্প আৰু গভীৰ অন্তৰ্দৃষ্টি।",
            "sagittarius" to "দাৰ্শনিক জ্ঞান, আশাবাদ আৰু সত্য সন্ধান।",
            "capricorn" to "শৃংখলা, ধৈৰ্য আৰু নিষ্ঠাৱান কৰ্মদক্ষতা।",
            "aquarius" to "মানৱতাবাদী দৃষ্টি, উদ্ভাৱন আৰু স্বাধীন চিন্তা।",
            "pisces" to "সাৰ্বজনীন কৰুণা, আধ্যাত্মিক গভীৰতা আৰু কল্পনাশক্তি।"
        ),
        LanguageCode.UR to mapOf(
            "aries" to "بے خوف قیادت، فیصلہ کن عمل اور غیر متزلزل حوصلہ۔",
            "taurus" to "پائیدار خوشحالی، جمالیاتی ذوق اور مضبوط وفاداری۔",
            "gemini" to "ہمہ جہت ذہانت، مؤثر گفتگو اور تیز فہمی۔",
            "cancer" to "گہری جذباتی سمجھ، حفاظت اور مضبوط وجدان۔",
            "leo" to "شاہانہ وقار، کشادہ دلی اور تخلیقی اظہار۔",
            "virgo" to "باریک بینی، خدمت کا جذبہ اور مہارت۔",
            "libra" to "انصاف پسند توازن، نرمی اور سفارتی سمجھ۔",
            "scorpio" to "گہری تبدیلی، پختہ عزم اور باطنی بصیرت۔",
            "sagittarius" to "فلسفیانہ حکمت، مثبت امید اور حق کی تلاش۔",
            "capricorn" to "صبر، نظم و ضبط اور مستقل محنت سے کامیابی۔",
            "aquarius" to "انسان دوست نظر، جدت پسندی اور آزاد فکر۔",
            "pisces" to "عالمگیر ہمدردی، روحانی گہرائی اور تخلیقی تخیل۔"
        ),
        LanguageCode.AR to mapOf(
            "aries" to "روح ريادية شجاعة، وحسم في القرار، وشجاعة فطرية.",
            "taurus" to "بناء ثروة راسخة، وذوق جمالي، ووفاء لا يتزعزع.",
            "gemini" to "ذكاء متعدد المواهب، وفصاحة، وسرعة بديهة.",
            "cancer" to "ذكاء عاطفي عميق، ورعاية صادقة، وحدس قوي.",
            "leo" to "إشراق قيادي، وكرم نبيل، وتعبير إبداعي.",
            "virgo" to "دقة تحليلية، وإتقان مهني، وروح خدمة صادقة.",
            "libra" to "توازن عادل، ولباقة دبلوماسية، وانسجام في العلاقات.",
            "scorpio" to "تحول عميق، وإرادة صلبة، وبصيرة نافذة.",
            "sagittarius" to "حكمة فلسفية، وتفاؤل مستنير، ورؤية استكشافية.",
            "capricorn" to "انضباط رفيع، وصبر طويل، وبناء إرث مهني.",
            "aquarius" to "رؤية إنسانية، وابتكار علمي، واستقلالية فكرية.",
            "pisces" to "رحمة شاملة، وعمق روحي، وخيال إبداعي."
        )
    )

    private val karmicGiftSuffix: Map<LanguageCode, String> = mapOf(
        LanguageCode.HI to "उच्च चेतना के साथ अपने जन्मजात ग्रह गुणों को धर्म, सेवा और संतुलन में रूपांतरित करना।",
        LanguageCode.HINGLISH to "Apni natural planetary shaktiyon ko dharma, seva aur balance ke saath aage badhana.",
        LanguageCode.BN to "উচ্চতর সচেতনতার মাধ্যমে নিজস্ব গ্রহীয় শক্তিকে ধর্ম, সেবা ও ভারসাম্যে রূপান্তর করা।",
        LanguageCode.TA to "உயர்ந்த விழிப்புணர்வுடன் இயற்கையான கிரக ஆற்றலை தர்மம், சேவை மற்றும் சமநிலையில் வழிநடத்துதல்.",
        LanguageCode.TE to "ఉన్నత చైతన్యంతో సహజ గ్రహ శక్తులను ధర్మం, సేవ మరియు సమతుల్యత వైపు మళ్లించడం.",
        LanguageCode.MR to "उच्च जाणिवेसह आपल्या नैसर्गिक ग्रह शक्तीचे धर्म, सेवा आणि समतोलात रूपांतर करणे.",
        LanguageCode.GU to "ઉચ્ચ ચેતના સાથે પોતાની સહજ ગ્રહ શક્તિઓને ધર્મ, સેવા અને સંતુલનમાં રૂપાંતરિત કરવી.",
        LanguageCode.KN to "ಉನ್ನತ ಪ್ರಜ್ಞೆಯೊಂದಿಗೆ ಸಹಜ ಗ್ರಹ ಶಕ್ತಿಗಳನ್ನು ಧರ್ಮ, ಸೇವೆ ಮತ್ತು ಸಮತೋಲನಕ್ಕೆ ಬಳಸುವುದು.",
        LanguageCode.ML to "ഉയർന്ന ബോധത്തോടെ സഹജമായ ഗ്രഹശക്തികളെ ധർമ്മത്തിലും സേവനത്തിലും വിനിയോഗിക്കുക.",
        LanguageCode.PA to "ਉੱਚੀ ਚੇਤਨਾ ਨਾਲ ਆਪਣੀਆਂ ਕੁਦਰਤੀ ਗ੍ਰਹਿ ਸ਼ਕਤੀਆਂ ਨੂੰ ਧਰਮ, ਸੇਵਾ ਅਤੇ ਸੰਤੁਲਨ ਵਿੱਚ ਢਾਲਣਾ।",
        LanguageCode.OR to "ଉଚ୍ଚ ଚେତନା ସହିତ ନିଜର ସହଜାତ ଗ୍ରହ ଶକ୍ତିକୁ ଧର୍ମ, ସେବା ଓ ସନ୍ତୁଳନରେ ରୂପାନ୍ତର କରିବା।",
        LanguageCode.AS to "উচ্চ চেতনাৰে নিজৰ সহজাত গ্ৰহ শক্তিক ধৰ্ম, সেৱা আৰু ভাৰসাম্যত ৰূপান্তৰ কৰা।",
        LanguageCode.UR to "بلند شعور کے ساتھ اپنی فطری سیاروی طاقت کو حق، خدمت اور توازن میں ڈھالنا۔",
        LanguageCode.AR to "توجيه طاقاتك الفلكية الفطرية نحو الحكمة والخدمة والتوازن الروحي."
    )

    fun localizedMonth(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.month
        val num = (signIds.indexOf(sign.id).takeIf { it >= 0 } ?: 0) + 1
        return "${AppI18n.t(lang, "charts.house")} $num • ${LocaleUtils.translateSign(sign.name, lang)}"
    }

    fun localizedDates(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.dates
        val baseDates = listOf(
            "03-21" to "04-19", "04-20" to "05-20", "05-21" to "06-20", "06-21" to "07-22",
            "07-23" to "08-22", "08-23" to "09-22", "09-23" to "10-22", "10-23" to "11-21",
            "11-22" to "12-21", "12-22" to "01-19", "01-20" to "02-18", "02-19" to "03-20"
        ).getOrElse(signIds.indexOf(sign.id).coerceAtLeast(0)) { "03-21" to "04-19" }
        val start = LocaleUtils.formatDate("2025-${baseDates.first}", lang).replace("2025", "").trim(',', ' ')
        val end = LocaleUtils.formatDate("2025-${baseDates.second}", lang).replace("2025", "").trim(',', ' ')
        return "$start – $end"
    }

    fun localizedCoreTrait(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.coreTrait
        return coreTraitMaps[lang]?.get(sign.id) ?: sign.coreTrait
    }

    fun localizedKarmicGift(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.karmicGift
        val core = localizedCoreTrait(sign, lang)
        val suffix = karmicGiftSuffix[lang] ?: return sign.karmicGift
        return "$core $suffix"
    }

    fun localizedDeepArticle(sign: ZodiacSignData, lang: LanguageCode): String {
        if (lang == LanguageCode.EN) return sign.deepArticle
        val signLoc = sign.localizedName(lang)
        val lordLoc = sign.localizedLord(lang)
        val elemLoc = sign.localizedElement(lang)
        val traitLoc = localizedCoreTrait(sign, lang)
        val nakLoc = sign.nakshatras.split(",").map { part ->
            val clean = part.substringBefore("(").trim()
            LocaleUtils.translateNakshatra(clean, lang)
        }.joinToString(" • ")

        return when (lang) {
            LanguageCode.HI -> "$signLoc (${sign.sanskrit}) वैदिक राशिचक्र की एक महत्वपूर्ण $elemLoc तत्व राशि है, जिसके स्वामी $lordLoc हैं।\n\nइस राशि में मुख्य रूप से $nakLoc नक्षत्र समाहित हैं। मुख्य गुण: $traitLoc\n\nआध्यात्मिक साधना: अपने स्वामी ग्रह $lordLoc के बीज मंत्र का नियमित जप मानसिक स्पष्टता और जीवन में संतुलन लाता है।"
            LanguageCode.HINGLISH -> "$signLoc Vedic Rashi Chakra ki ek shaktishali $elemLoc element rashi hai jiske swami $lordLoc hain.\n\nIs rashi mein $nakLoc nakshatra aate hain. Mukhya visheshata: $traitLoc\n\nUpay: $lordLoc ke mantra ka rozana jaap jeevan mein sthirta aur safalta deta hai."
            LanguageCode.BN -> "$signLoc (${sign.sanskrit}) বৈদিক রাশিচক্রের একটি প্রভাবশালী $elemLoc তত্ত্বের রাশি, যার অধিপতি $lordLoc।\n\nএই রাশির অন্তর্গত নক্ষত্রসমূহ হলো: $nakLoc। মূল বৈশিষ্ট্য: $traitLoc\n\nআধ্যাত্মিক পথ: অধিপতি গ্রহ $lordLoc-এর মন্ত্র জপ জীবনে শান্তি ও সমৃদ্ধি আনে।"
            LanguageCode.TA -> "$signLoc வேத ராசி சக்கரத்தில் $elemLoc தத்துவத்தைக் கொண்ட ராசியாகும்; இதன் அதிபதி $lordLoc.\n\nஇதில் $nakLoc நட்சத்திரங்கள் அடங்கியுள்ளன. முக்கிய இயல்பு: $traitLoc\n\nஆன்மீக வழிகாட்டல்: $lordLoc மந்திரத்தை தினமும் ஜபிப்பது மன அமைதியையும் வெற்றியையும் தரும்."
            LanguageCode.TE -> "$signLoc వేద రాశిచక్రంలో $elemLoc తత్వం గల రాశి; దీనికి అధిపతి $lordLoc.\n\nఇందులో $nakLoc నక్షత్రాలు ఉంటాయి. ప్రధాన లక్షణం: $traitLoc\n\nఆధ్యాత్మిక సాధన: $lordLoc మంత్ర జపం జీవితంలో సమతుల్యతను మరియు శుభ ఫలితాలను ఇస్తుంది."
            LanguageCode.MR -> "$signLoc ही वैदिक राशिचक्रातील एक प्रभावी $elemLoc तत्त्वाची राशी असून तिचे स्वामी $lordLoc आहेत.\n\nया राशीत $nakLoc नक्षत्रे येतात. मुख्य गुणवैशिष्ट्य: $traitLoc\n\nसाधना: $lordLoc यांच्या मंत्राचा नियमित जप जीवनात स्थैर्य आणि यश देतो."
            LanguageCode.GU -> "$signLoc વૈદિક રાશિચક્રની $elemLoc તત્ત્વની પ્રભાવશાળી રાશિ છે, જેના સ્વામી $lordLoc છે.\n\nઆ રાશિમાં $nakLoc નક્ષત્રોનો સમાવેશ થાય છે. મુખ્ય વિશેષતા: $traitLoc\n\nસાધના: $lordLoc ના મંત્રનો નિયમિત જાપ જીવનમાં સુખ અને સંતુલન લાવે છે."
            LanguageCode.KN -> "$signLoc ವೈದಿಕ ರಾಶಿಚಕ್ರದ $elemLoc ತತ್ವದ ಪ್ರಮುಖ ರಾಶಿಯಾಗಿದ್ದು, ಇದರ ಅಧಿಪತಿ $lordLoc.\n\nಈ ರಾಶಿಯಲ್ಲಿ $nakLoc ನಕ್ಷತ್ರಗಳು ಸೇರಿವೆ. ಪ್ರಮುಖ ಗುಣ: $traitLoc\n\nಸಾಧನೆ: $lordLoc ಮಂತ್ರ ಪಠಣವು ಮಾನಸಿಕ ಶಾಂತಿ ಮತ್ತು ಪ್ರಗತಿಯನ್ನು ನೀಡುತ್ತದೆ."
            LanguageCode.ML -> "$signLoc വേദ രാശിചക്രത്തിലെ $elemLoc തത്ത്വമുള്ള പ്രധാന രാശിയാണ്; ഇതിന്റെ അധിപൻ $lordLoc ആണ്.\n\nഈ രാശിയിൽ $nakLoc നക്ഷത്രങ്ങൾ ഉൾപ്പെടുന്നു. പ്രധാന സ്വഭാവം: $traitLoc\n\nസാധന: $lordLoc മന്ത്രജപം ജീവിതത്തിൽ സമാധാനവും വിജയവും നൽകുന്നു."
            LanguageCode.PA -> "$signLoc ਵੈਦਿਕ ਰਾਸ਼ੀ ਚੱਕਰ ਦੀ ਇੱਕ ਸ਼ਕਤੀਸ਼ਾਲੀ $elemLoc ਤੱਤ ਦੀ ਰਾਸ਼ੀ ਹੈ, ਜਿਸ ਦੇ ਸੁਆਮੀ $lordLoc ਹਨ।\n\nਇਸ ਵਿੱਚ $nakLoc ਨਕਸ਼ੱਤਰ ਆਉਂਦੇ ਹਨ। ਮੁੱਖ ਗੁਣ: $traitLoc\n\nਸਾਧਨਾ: $lordLoc ਦੇ ਮੰਤਰ ਦਾ ਨਿਯਮਿਤ ਜਾਪ ਜੀਵਨ ਵਿੱਚ ਸੰਤੁਲਨ ਅਤੇ ਤਰੱਕੀ ਲਿਆਉਂਦਾ ਹੈ।"
            LanguageCode.OR -> "$signLoc ବୈଦିକ ରାଶିଚକ୍ରର ଏକ ପ୍ରଭାବଶାଳୀ $elemLoc ତତ୍ତ୍ୱ ରାଶି ଅଟେ, ଯାହାର ଅଧିପତି $lordLoc।\n\nଏଥିରେ $nakLoc ନକ୍ଷତ୍ର ଅନ୍ତର୍ଭୁକ୍ତ। ମୂଳ ଗୁଣ: $traitLoc\n\nସାଧନା: $lordLoc ଙ୍କ ମନ୍ତ୍ର ଜପ ଜୀବନରେ ଶାନ୍ତି ଓ ସଫଳତା ଆଣେ।"
            LanguageCode.AS -> "$signLoc বৈদিক ৰাশিচক্ৰৰ এটা শক্তিশালী $elemLoc তত্ত্বৰ ৰাশি, যাৰ অধিপতি $lordLoc।\n\nইয়াত $nakLoc নক্ষত্ৰ অন্তৰ্ভুক্ত। মূল গুণ: $traitLoc\n\nসাধনা: $lordLoc ৰ মন্ত্ৰ জপে জীৱনলৈ শান্তি আৰু সমৃদ্ধি কঢ়িয়াই আনে।"
            LanguageCode.UR -> "$signLoc ویدک دائرۃ البروج کا ایک اہم $elemLoc عنصر کا برج ہے جس کا حاکم سیارہ $lordLoc ہے۔\n\nاس برج میں $nakLoc نکشتر شامل ہیں۔ بنیادی خوبی: $traitLoc\n\nروحانی رہنمائی: روزانہ توازن، ذکر اور صبر آپ کی توانائی کو نکھارتے ہیں۔"
            LanguageCode.AR -> "$signLoc هو برج فيدي مهم ينتمي إلى عنصر $elemLoc، ويحكمه كوكب $lordLoc.\n\nيشمل المنازل النجمية: $nakLoc. السمة الأساسية: $traitLoc\n\nالتوجيه الروحي: التأمل اليومي وتكرار الأوراد المتناغمة مع $lordLoc يعزز السلام الداخلي والنجاح."
            else -> sign.deepArticle
        }
    }
}
