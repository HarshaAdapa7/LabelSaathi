package com.example.data.repository

import com.example.data.model.*

object FirstAidRepository {

    val firstAidVideos = listOf(
        FirstAidVideo(
            id = "cpr_masterclass",
            title = mapOf(
                AppLanguage.ENGLISH to "Adult CPR & Life Support Tutorial",
                AppLanguage.TELUGU to "సీపీఆర్ (CPR) ప్రాణరక్షణ విధానం",
                AppLanguage.HINDI to "वयस्क सीपीआर (CPR) जीवन रक्षा तकनीक"
            ),
            duration = "4:30 min",
            youtubeVideoId = "M4ACYp75vnQ",
            description = mapOf(
                AppLanguage.ENGLISH to "Learn hands-only CPR and rescue breathing step-by-step for cardiac arrest emergencies.",
                AppLanguage.TELUGU to "గుండె ఆగిపోయినప్పుడు ప్రాణాలు కాపాడే చేతుల ఒత్తిడి CPR విధానం.",
                AppLanguage.HINDI to "कार्डियक अरेस्ट की स्थिति में जीवन रक्षक सीपीआर तकनीक का पूरा गाइड।"
            ),
            category = FirstAidCategory.CRITICAL_LIFE_SAVING
        ),
        FirstAidVideo(
            id = "choking_relief",
            title = mapOf(
                AppLanguage.ENGLISH to "Choking Relief & Heimlich Maneuver",
                AppLanguage.TELUGU to "గొంతులో అడ్డుపడినప్పుడు హైమ్లిక్ పద్ధతి",
                AppLanguage.HINDI to "दम घुटने पर हेमलिच पैंतरेबाजी (Heimlich)"
            ),
            duration = "3:45 min",
            youtubeVideoId = "VbmwI-1o9gA",
            description = mapOf(
                AppLanguage.ENGLISH to "How to clear blocked airways for choking adults, children, and conscious victims.",
                AppLanguage.TELUGU to "శ్వాసనాళంలో ఆహారం లేదా వస్తువులు అడ్డుపడినప్పుడు తక్షణ రక్షణ చర్యలు.",
                AppLanguage.HINDI to "गले में कुछ अटकने पर श्वसन नली को खोलने की तत्काल विधि।"
            ),
            category = FirstAidCategory.CRITICAL_LIFE_SAVING
        ),
        FirstAidVideo(
            id = "severe_bleeding",
            title = mapOf(
                AppLanguage.ENGLISH to "Severe Bleeding & Wound Control",
                AppLanguage.TELUGU to "తీవ్ర రక్తస్రావం ఆపే విధానం & కట్టు కట్టడం",
                AppLanguage.HINDI to "गंभीर रक्तस्राव नियंत्रण और पट्टी बांधना"
            ),
            duration = "4:15 min",
            youtubeVideoId = "NxO5LvgKJm4",
            description = mapOf(
                AppLanguage.ENGLISH to "Direct pressure, elevation, and wound dressing techniques to prevent hemorrhagic shock.",
                AppLanguage.TELUGU to "రక్తస్రావాన్ని త్వరగా అదుపు చేసే ఒత్తిడి మరియు డ్రెస్సింగ్ పద్ధతులు.",
                AppLanguage.HINDI to "खून बहना रोकने और शॉक से बचाने के लिए दबाव और बैंडेज के तरीके।"
            ),
            category = FirstAidCategory.TRAUMA_BLEEDING
        ),
        FirstAidVideo(
            id = "burns_treatment",
            title = mapOf(
                AppLanguage.ENGLISH to "Burn Treatment & Cooling Protocol",
                AppLanguage.TELUGU to "కాలిన గాయాలకు సరైన ప్రథమ చికిత్స",
                AppLanguage.HINDI to "जलने के घावों का सही प्राथमिक उपचार"
            ),
            duration = "3:30 min",
            youtubeVideoId = "1fT2pL7WjFw",
            description = mapOf(
                AppLanguage.ENGLISH to "The 20-minute cool running water rule, covering burns, and avoiding dangerous home remedies.",
                AppLanguage.TELUGU to "చల్లటి నీటితో 20 నిమిషాల రక్షణ మరియు ఇన్ఫెక్షన్ నివారణ సూచనలు.",
                AppLanguage.HINDI to "20 मिनट तक ठंडे पानी का इस्तेमाल और गलत घरेलू नुस्खों से बचने के नियम।"
            ),
            category = FirstAidCategory.ENVIRONMENTAL_BURNS
        ),
        FirstAidVideo(
            id = "snake_bite_protocol",
            title = mapOf(
                AppLanguage.ENGLISH to "Snake Bite Emergency Protocol (India)",
                AppLanguage.TELUGU to "పాము కాటు అత్యవసర ప్రథమ చికిత్స (భారతదేశం)",
                AppLanguage.HINDI to "सांप के काटने पर प्राथमिक उपचार (भारत)"
            ),
            duration = "5:10 min",
            youtubeVideoId = "QZJd-x-o4oM",
            description = mapOf(
                AppLanguage.ENGLISH to "Limb immobilization, keeping calm, and rapid transport to hospital with anti-snake venom.",
                AppLanguage.TELUGU to "కాటు వేసిన అవయవాన్ని కదల్చకుండా ఉంచడం మరియు తక్షణ ఆసుపత్రి చేరిక.",
                AppLanguage.HINDI to "काटे गए अंग को स्थिर रखना और एंटी-वेनम के लिए बिना देरी अस्पताल पहुंचना।"
            ),
            category = FirstAidCategory.BITES_POISONS
        ),
        FirstAidVideo(
            id = "fracture_splinting",
            title = mapOf(
                AppLanguage.ENGLISH to "Bone Fractures & R.I.C.E Protocol",
                AppLanguage.TELUGU to "ఎముకల విరుపు & స్ప్లింట్ కట్టడం",
                AppLanguage.HINDI to "हड्डी टूटना और आर.आई.सी.ई (RICE) तकनीक"
            ),
            duration = "3:55 min",
            youtubeVideoId = "gE4Jqf2Z6R4",
            description = mapOf(
                AppLanguage.ENGLISH to "How to immobilize fractured bones, support joints, and manage acute sprains safely.",
                AppLanguage.TELUGU to "విరిగిన ఎముకలను కదలకుండా ఉంచడం మరియు నొప్పిని తగ్గించే పద్ధతులు.",
                AppLanguage.HINDI to "टूटी हड्डियों को स्थिर करना और सूजन व दर्द कम करने के उपाय।"
            ),
            category = FirstAidCategory.TRAUMA_BLEEDING
        ),
        FirstAidVideo(
            id = "stroke_detection",
            title = mapOf(
                AppLanguage.ENGLISH to "Stroke Recognition & F.A.S.T Action",
                AppLanguage.TELUGU to "పక్షవాతం లక్షణాలు & FAST పద్ధతి",
                AppLanguage.HINDI to "ब्रेन स्ट्रोक की पहचान और FAST नियम"
            ),
            duration = "3:20 min",
            youtubeVideoId = "P_4b2n5r_9g",
            description = mapOf(
                AppLanguage.ENGLISH to "Identify Face, Arm, and Speech warning signs to save brain function within golden hour.",
                AppLanguage.TELUGU to "ముఖం వాలడం, చేతి బలహీనత, మాట తడబడటం గుర్తించి తక్షణమే స్పందించండి.",
                AppLanguage.HINDI to "चेहरा झुकना, हाथ में कमजोरी और बोली में लड़खड़ाहट पहचानकर तुरंत सहायता लें।"
            ),
            category = FirstAidCategory.MEDICAL_EMERGENCIES
        ),
        FirstAidVideo(
            id = "seizure_aid",
            title = mapOf(
                AppLanguage.ENGLISH to "Seizure & Epilepsy Safety Management",
                AppLanguage.TELUGU to "ఫిట్స్ (మూర్ఛ) వచ్చినప్పుడు సురక్షిత చర్యలు",
                AppLanguage.HINDI to "दौरे (मिर्गी) आने पर सुरक्षा और प्राथमिक उपचार"
            ),
            duration = "3:40 min",
            youtubeVideoId = "fK1n7Y9wR8Q",
            description = mapOf(
                AppLanguage.ENGLISH to "Protecting the head, turning victim on side recovery position, and avoiding mouth objects.",
                AppLanguage.TELUGU to "తలకి గాయం కాకుండా కాపాడటం, ప్రక్కకు తిప్పడం మరియు ప్రమాదకర పద్ధతులు నివారించడం.",
                AppLanguage.HINDI to "सिर की सुरक्षा, करवट दिलाना और मुंह में कुछ भी डालने से बचना।"
            ),
            category = FirstAidCategory.MEDICAL_EMERGENCIES
        )
    )

    val firstAidTopics = listOf(
        // 1. CPR & CARDIAC ARREST
        FirstAidTopic(
            id = "cpr",
            category = FirstAidCategory.CRITICAL_LIFE_SAVING,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "M4ACYp75vnQ",
            titles = mapOf(
                AppLanguage.ENGLISH to "CPR & Cardiac Arrest (Adult & Child)",
                AppLanguage.TELUGU to "కార్డియోపల్మోనరీ పునరుజ్జీవనం (CPR)",
                AppLanguage.HINDI to "सीपीआर और कार्डियक अरेस्ट (CPR)"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Life-saving chest compressions when breathing or heartbeat stops",
                AppLanguage.TELUGU to "గుండె స్పందన లేదా శ్వాస ఆగిపోయినప్పుడు చేసే ప్రాణరక్షణ ప్రక్రియ",
                AppLanguage.HINDI to "सांस या दिल की धड़कन रुकने पर जीवन रक्षक छाती संपीड़न"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Cardiac arrest occurs when the heart suddenly stops pumping blood. Immediate Hands-Only CPR can double or triple a victim's chance of survival until 108 emergency teams arrive.",
                AppLanguage.TELUGU to "గుండె అకస్మాత్తుగా రక్తం పంప్ చేయడం ఆపివేసినప్పుడు కార్డియాక్ అరెస్ట్ సంభవిస్తుంది. వెంటనే ఇచ్చే CPR రోగి ప్రాణాలను కాపాడే అవకాశాన్ని 3 రెట్లు పెంచుతుంది.",
                AppLanguage.HINDI to "कार्डियक अरेस्ट में दिल अचानक धड़कना बंद कर देता है। तुरंत दिया गया सीपीआर मरीज के जीवित बचने की संभावना को दो से तीन गुना बढ़ा देता है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Sudden collapse and complete unresponsiveness",
                    "No breathing or only abnormal gasping / agonal breathing",
                    "No detectable pulse in neck (carotid) within 10 seconds",
                    "Skin turning pale, bluish, or grayish"
                ),
                AppLanguage.TELUGU to listOf(
                    "అకస్మాత్తుగా స్పృహ కోల్పోయి పడిపోవడం",
                    "శ్వాస ఆడకపోవడం లేదా వింతగా మూలగడం",
                    "మెడ వద్ద నాడి స్పందన లేకపోవడం (10 సెకన్లలో)",
                    "చర్మం నీలిరంగు లేదా పాలిపోయిన రంగులోకి మారడం"
                ),
                AppLanguage.HINDI to listOf(
                    "अचानक गिरना और पूरी तरह से बेहोश हो जाना",
                    "सांस का बिल्कुल न चलना या केवल अजीब घरघराहट होना",
                    "गर्दन की नाड़ी (पल्स) 10 सेकंड में न मिलना",
                    "त्वचा का नीला या पीला पड़ना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Check Safety & Responsiveness",
                        AppLanguage.TELUGU to "రక్షణ మరియు స్పృహను పరీక్షించండి",
                        AppLanguage.HINDI to "सुरक्षा और होश की जांच करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Ensure the scene is safe. Tap the person firmly on both shoulders and shout loudly: 'Are you okay?'.",
                        AppLanguage.TELUGU to "పరిసరాలు సురక్షితంగా ఉన్నాయో లేదో చూడండి. భుజాలను గట్టిగా తట్టి 'మీరు బాగున్నారా?' అని గట్టిగా అడగండి.",
                        AppLanguage.HINDI to "सुनिश्चित करें कि जगह सुरक्षित है। कंधों को थपथपाएं और जोर से पूछें: 'क्या आप ठीक हैं?'।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Call 108 / 112 Immediately",
                        AppLanguage.TELUGU to "వెంటనే 108 / 112 కి కాల్ చేయండి",
                        AppLanguage.HINDI to "तुरंत 108 या 112 पर कॉल करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If no response and no normal breathing, call 108 immediately or point to a specific bystander to call and get an AED if available.",
                        AppLanguage.TELUGU to "స్పందన లేకుంటే వెంటనే 108 కి కాల్ చేయండి లేదా దగ్గరలోని వారిని కాల్ చేయమని ఆదేశించండి.",
                        AppLanguage.HINDI to "यदि कोई प्रतिक्रिया नहीं है, तो तुरंत 108 पर कॉल करें या किसी को एम्बुलेंस बुलाने को कहें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Position Hands on Center of Chest",
                        AppLanguage.TELUGU to "ఛాతీ మధ్యలో చేతులను ఉంచండి",
                        AppLanguage.HINDI to "छाती के बीच में हाथ रखें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Place the heel of one hand on the center of the chest (lower half of sternum). Interlock fingers with your other hand. Keep your elbows locked and straight.",
                        AppLanguage.TELUGU to "ఒక అరచేతి మడమను ఛాతీ మధ్యభాగంలో ఉంచండి. రెండవ చేతి వేళ్లను మొదటి చేతితో కలపండి. మోచేతులను వంచకుండా నిటారుగా ఉంచండి.",
                        AppLanguage.HINDI to "छाती के बीच में अपनी एक हथेली रखें और दूसरी हथेली की उंगलियों को उसमें फंसाएं। अपनी कोहनियों को बिल्कुल सीधा रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 4,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Push Hard & Fast (100 - 120 beats/min)",
                        AppLanguage.TELUGU to "వేగంగా మరియు బలంగా నొక్కండి (నిమిషానికి 100-120 సార్లు)",
                        AppLanguage.HINDI to "तेज और गहरा दबाएं (100 से 120 प्रति मिनट)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Compress at least 2 inches (5 cm) deep at a rhythm of 100-120 bpm (to the beat of 'Stayin' Alive'). Allow complete chest recoil between each push. Do not stop until emergency medics arrive or person regains consciousness.",
                        AppLanguage.TELUGU to "ఛాతీని కనీసం 2 అంగుళాలు (5 సెం.మీ) లోతుగా నొక్కండి. నిమిషానికి 100 నుండి 120 సార్లు వేగంగా ఒత్తండి. ప్రతి ఒత్తిడి తర్వాత ఛాతీ సాధారణ స్థితికి రావడానికి అనుమతించండి.",
                        AppLanguage.HINDI to "छाती को कम से कम 2 इंच (5 सेमी) गहरा दबाएं। गति 100-120 संपीड़न प्रति मिनट होनी चाहिए। हर दबाव के बाद छाती को पूरी तरह ऊपर आने दें।"
                    ),
                    caution = mapOf(
                        AppLanguage.ENGLISH to "If trained, give 2 rescue breaths after every 30 chest compressions. If untrained, continue continuous Hands-Only CPR without stopping.",
                        AppLanguage.TELUGU to "శిక్షణ పొందినట్లయితే ప్రతి 30 ఒత్తిళ్లకు 2 శ్వాసలు ఇవ్వండి. శిక్షణ లేకుంటే నిరంతరాయంగా చేతులతో CPR మాత్రమే చేయండి.",
                        AppLanguage.HINDI to "प्रशिक्षित होने पर हर 30 संपीड़न के बाद 2 सांसें दें। अप्रशिक्षित होने पर केवल लगातार छाती दबाते रहें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Place patient on a firm, flat ground/floor immediately",
                    "Lock your elbows and use your upper body weight to push down",
                    "Allow the chest to fully rise back up between compressions",
                    "Switch rescuers every 2 minutes if tired to maintain compression depth"
                ),
                AppLanguage.TELUGU to listOf(
                    "రోగిని వెంటనే గట్టి, సమాంతర నేలపై పడుకోబెట్టండి",
                    "శరీర బరువును ఉపయోగించి మోచేతులను తిన్నగా ఉంచి నొక్కండి",
                    "ప్రతి ఒత్తిడి తర్వాత ఛాతీ పూర్తిగా పైకి వచ్చేలా చూడండి",
                    "అలసిపోతే ప్రతి 2 నిమిషాలకు వేరొకరి సహాయం తీసుకోండి"
                ),
                AppLanguage.HINDI to listOf(
                    "मरीज को तुरंत किसी सख्त और समतल फर्श पर लिटाएं",
                    "शरीर के ऊपरी वजन का उपयोग करते हुए कोहनियां सीधी रखकर दबाएं",
                    "हर दबाव के बाद छाती को पूरा ऊपर आने दें",
                    "थक जाने पर हर 2 मिनट में दूसरे व्यक्ति से मदद लें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT place the victim on a soft bed or sofa while doing CPR",
                    "DO NOT stop compressions for more than 10 seconds",
                    "DO NOT hesitate to act - broken ribs can heal, but brain death occurs in 4-6 minutes without oxygen",
                    "DO NOT splash water or try to feed liquids to an unresponsive person"
                ),
                AppLanguage.TELUGU to listOf(
                    "రోగిని మృదువైన పరుపు లేదా సోఫాపై ఉంచి CPR చేయవద్దు",
                    "10 సెకన్లకు మించి CPR ఆపవద్దు",
                    "స్పృహ లేని వ్యక్తి ముఖంపై నీళ్లు చల్లడం లేదా నీరు తాగించడం చేయవద్దు",
                    "సందేహించకుండా వెంటనే CPR ప్రారంభించండి"
                ),
                AppLanguage.HINDI to listOf(
                    "नरम गद्दे या सोफे पर लिटाकर सीपीआर कभी न दें",
                    "10 सेकंड से अधिक समय के लिए संपीड़न न रोकें",
                    "बेहोश व्यक्ति के मुंह में पानी या कोई तरल पदार्थ न डालें",
                    "हिचकिचाएं नहीं - ऑक्सीजन की कमी से 4-6 मिनट में मस्तिष्क को गंभीर नुकसान हो सकता है"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 / 112 immediately the second unresponsiveness and abnormal breathing is detected.",
                AppLanguage.TELUGU to "స్పృహ లేకపోవడం మరియు శ్వాస ఆడకపోవడం గమనించిన క్షణమే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "व्यक्ति के बेहोश होने और सांस न लेने का पता चलते ही तुरंत 108 पर कॉल करें।"
            )
        ),

        // 2. CHOKING & HEIMLICH MANEUVER
        FirstAidTopic(
            id = "choking",
            category = FirstAidCategory.CRITICAL_LIFE_SAVING,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "VbmwI-1o9gA",
            titles = mapOf(
                AppLanguage.ENGLISH to "Choking & Heimlich Maneuver",
                AppLanguage.TELUGU to "గొంతులో అడ్డుపడటం (హైమ్లిక్ పద్ధతి)",
                AppLanguage.HINDI to "दम घुटना और हेमलिच तकनीक"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Dislodging objects stuck in the airway to prevent suffocation",
                AppLanguage.TELUGU to "శ్వాసనాళంలో ఆహారం లేదా వస్తువులు అడ్డుపడినప్పుడు చేసే తక్షణ రక్షణ",
                AppLanguage.HINDI to "सांस की नली में फंसी वस्तु को बाहर निकालकर जान बचाना"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Choking occurs when a piece of food or foreign object blocks the trachea. If the victim cannot cough, speak, or breathe, oxygen to the brain is cut off and urgent intervention is required.",
                AppLanguage.TELUGU to "ఆహారం లేదా ఇతర వస్తువులు శ్వాసనాళానికి అడ్డుపడినప్పుడు గాలి ఆడక ప్రాణాపాయం కలుగుతుంది. వ్యక్తి దగ్గలేకపోతే లేదా మాట్లాడలేకపోతే వెంటనే హైమ్లిక్ ప్రక్రియ చేయాలి.",
                AppLanguage.HINDI to "जब कोई भोजन या वस्तु सांस की नली में फंस जाती है, तो सांस पूरी तरह रुक जाती है। तत्काल सहायता न मिलने पर व्यक्ति बेहोश हो सकता है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Universal sign: hands clutched tightly around the throat",
                    "Inability to speak, cry, or cough forcefully",
                    "High-pitched wheezing sounds when attempting to breathe",
                    "Skin, lips, and fingernails turning blue/purple (cyanosis)"
                ),
                AppLanguage.TELUGU to listOf(
                    "చేతులను మెడ చుట్టూ పట్టుకుని గిలగిలలాడటం",
                    "మాట్లాడలేకపోవడం లేదా గట్టిగా దగ్గలేకపోవడం",
                    "శ్వాస పీల్చుకునేటప్పుడు ఈల వంటి వింత శబ్దం రావడం",
                    "పెదవులు, గోళ్లు నీలిరంగులోకి మారడం"
                ),
                AppLanguage.HINDI to listOf(
                    "गले को दोनों हाथों से पकड़ना (चोकिंग का मुख्य संकेत)",
                    "बोलने, रोने या जोर से खांसने में असमर्थता",
                    "सांस लेते समय सीटी जैसी आवाज आना",
                    "होंठ और चेहरे का रंग नीला पड़ना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Encourage Hard Coughing",
                        AppLanguage.TELUGU to "గట్టిగా దగ్గమని చెప్పండి",
                        AppLanguage.HINDI to "मरीज को जोर से खांसने को कहें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If the victim can cough or speak, encourage them to keep coughing forcefully. Do not slap their back while they are coughing.",
                        AppLanguage.TELUGU to "వ్యక్తి మాట్లాడగలిగితే లేదా దగ్గగలిగితే మరింత గట్టిగా దగ్గమని చెప్పండి.",
                        AppLanguage.HINDI to "यदि व्यक्ति खांस पा रहा है, तो उसे लगातार खांसने के लिए प्रोत्साहित करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Deliver 5 Firm Back Blows",
                        AppLanguage.TELUGU to "వీపుపై 5 సార్లు గట్టిగా కొట్టండి",
                        AppLanguage.HINDI to "पीठ पर 5 बार थपथपाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Lean the person slightly forward. Support their chest with one hand and deliver 5 sharp blows between their shoulder blades using the heel of your hand.",
                        AppLanguage.TELUGU to "వ్యక్తిని కొద్దిగా ముందుకు వంచి, ఒక చేత్తో ఛాతీని పట్టుకుని, అరచేతి మడమతో భుజాల మధ్య వీపుపై 5 సార్లు గట్టిగా తట్టండి.",
                        AppLanguage.HINDI to "व्यक्ति को आगे झुकाएं और अपनी हथेली के निचले हिस्से से दोनों कंधों के बीच पीठ पर 5 बार जोरदार प्रहार करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Perform 5 Abdominal Thrusts (Heimlich)",
                        AppLanguage.TELUGU to "5 సార్లు పొత్తికడుపును పైకి ఒత్తండి (హైమ్లిక్)",
                        AppLanguage.HINDI to "पेट पर 5 बार ऊपर की ओर दबाव दें (हेमलिच)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Stand behind the person, wrap your arms around their waist. Make a fist with one hand and place the thumb side just above the navel (belly button). Grasp your fist with your other hand and make a quick, upward and inward thrust.",
                        AppLanguage.TELUGU to "వ్యక్తి వెనుక నిలబడి నడుము చుట్టూ చేతులు వేయండి. ఒక చేత్తో పిడికిలి చేసి బొడ్డుకు కొద్దిగా పైభాగంలో ఉంచండి. రెండవ చేత్తో పిడికిలిని పట్టుకుని వేగంగా లోపలికి మరియు పైకి నెట్టండి.",
                        AppLanguage.HINDI to "पीछे से पकड़ें, नाभि के ठीक ऊपर मुट्ठी रखें और दूसरी हथेली से पकड़कर तेजी से अंदर और ऊपर की ओर झटका दें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 4,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Repeat 5 & 5 Until Cleared or Unresponsive",
                        AppLanguage.TELUGU to "వస్తువు బయటకు వచ్చే వరకు పునరావృతం చేయండి",
                        AppLanguage.HINDI to "राहत मिलने तक 5-5 का चक्र दोहराएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Alternate between 5 back blows and 5 abdominal thrusts until the blockage is dislodged. If the person loses consciousness, lower them gently to the floor and start CPR immediately.",
                        AppLanguage.TELUGU to "వస్తువు బయటకు వచ్చే వరకు 5 వీపు దెబ్బలు, 5 కడుపు ఒత్తిళ్లు కొనసాగించండి. స్పృహ కోల్పోతే వెంటనే నేలపై పడుకోబెట్టి CPR మొదలుపెట్టండి.",
                        AppLanguage.HINDI to "जब तक रुकावट दूर न हो, 5 बार पीठ पर और 5 बार पेट पर दबाव का चक्र दोहराएं। बेहोश होने पर तुरंत सीपीआर शुरू करें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Act immediately if the victim cannot speak, cough, or breathe",
                    "For pregnant women or obese persons: do chest thrusts on the breastbone instead of abdominal thrusts",
                    "For infants under 1 year: use 5 back slaps and 5 two-finger chest thrusts while supporting head facing downward"
                ),
                AppLanguage.TELUGU to listOf(
                    "రోగి మాట్లాడలేకపోతే వెంటనే స్పందించండి",
                    "గర్భిణీ స్త్రీలకు కడుపుపై కాకుండా ఛాతీ మధ్యభాగంలో ఒత్తిడి ఇవ్వండి",
                    "1 సంవత్సరం లోపు శిశువులకు తలను క్రిందికి వంచి 2 వేళ్లతో ఛాతీపై ఒత్తండి"
                ),
                AppLanguage.HINDI to listOf(
                    "यदि व्यक्ति आवाज नहीं निकाल पा रहा है तो तुरंत कार्रवाई करें",
                    "गर्भवती महिलाओं के लिए पेट के बजाय छाती की हड्डी पर दबाव दें",
                    "1 वर्ष से छोटे शिशुओं के लिए सिर नीचे रखकर 2 उंगलियों से छाती दबाएं"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT do a blind finger sweep inside the mouth as it can push the object deeper",
                    "DO NOT give water or drinks to a choking person",
                    "DO NOT slap the back if the person is still able to cough forcefully"
                ),
                AppLanguage.TELUGU to listOf(
                    "గొంతు లోపలికి చేతి వేళ్లు పెట్టి వెతకవద్దు (వస్తువు మరింత లోపలికి జారవచ్చు)",
                    "గొంతు పట్టిన వారికి నీరు లేదా ద్రవాలు తాగించవద్దు",
                    "వ్యక్తి స్వయంగా దగ్గుతున్నప్పుడు వీపుపై కొట్టవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "मुंह के अंदर बिना देखे उंगली न डालें, इससे वस्तु और अंदर जा सकती है",
                    "गला घुट रहे व्यक्ति को कभी पानी न पिलाएं",
                    "यदि मरीज खुद खांस पा रहा है तो बीच में न रोकें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 if the object cannot be dislodged within 1 minute or if the victim collapses.",
                AppLanguage.TELUGU to "1 నిమిషంలో వస్తువు బయటకు రాకపోయినా లేదా రోగి స్పృహ కోల్పోయినా వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "यदि 1 मिनट में रुकावट न खुले या मरीज बेहोश हो जाए तो तुरंत 108 पर कॉल करें।"
            )
        ),

        // 3. SEVERE BLEEDING & WOUNDS
        FirstAidTopic(
            id = "bleeding",
            category = FirstAidCategory.TRAUMA_BLEEDING,
            priority = FirstAidPriority.HIGH,
            youtubeVideoId = "NxO5LvgKJm4",
            titles = mapOf(
                AppLanguage.ENGLISH to "Severe Bleeding & Hemorrhage Control",
                AppLanguage.TELUGU to "తీవ్ర రక్తస్రావం & గాయాల కట్టు",
                AppLanguage.HINDI to "गंभीर रक्तस्राव और घाव प्रबंधन"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Controlling heavy blood loss and preventing traumatic shock",
                AppLanguage.TELUGU to "రక్తస్రావాన్ని త్వరగా ఆపి ప్రాణాలు కాపాడే డ్రెస్సింగ్ విధానం",
                AppLanguage.HINDI to "अत्यधिक खून बहने से रोकना और शॉक से बचाना"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Severe arterial or venous bleeding can lead to fatal hypovolemic shock within minutes. Continuous direct pressure with clean cloth or sterile dressing is the single most effective intervention.",
                AppLanguage.TELUGU to "తీవ్రమైన రక్తస్రావం వలన కొన్ని నిమిషాల్లోనే ప్రాణాపాయం కలగవచ్చు. శుభ్రమైన గుడ్డతో స్థిరంగా ఒత్తిడి ఉంచడం అత్యంత ముఖ్యమైన ప్రథమ చికిత్స.",
                AppLanguage.HINDI to "गंभीर रक्तस्राव से कुछ ही मिनटों में मरीज की हालत नाजुक हो सकती है। साफ कपड़े से लगातार सीधा दबाव बनाना सबसे महत्वपूर्ण उपाय है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Spurting bright red blood (arterial) or continuous flowing dark red blood (venous)",
                    "Soaking through multiple bandages or clothes rapidly",
                    "Dizziness, confusion, cold clammy skin, rapid weak pulse",
                    "Loss of consciousness due to low blood pressure"
                ),
                AppLanguage.TELUGU to listOf(
                    "రక్తం చిమ్మడం లేదా వేగంగా కారడం",
                    "బట్టలు లేదా పట్టీలు త్వరగా రక్తంతో తడిసిపోవడం",
                    "తలతిరగడం, శరీరం చల్లబడటం, నాడి బలహీనపడటం",
                    "రక్తపోటు పడిపోయి స్పృహ కోల్పోవడం"
                ),
                AppLanguage.HINDI to listOf(
                    "खून का तेजी से फव्वारे की तरह या लगातार बहना",
                    "पट्टियों का तेजी से खून से भीग जाना",
                    "चक्कर आना, ठंडा पसीना और तेज कमजोर नाड़ी",
                    "रक्तचाप गिरने से बेहोशी छाना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Apply Firm Direct Pressure",
                        AppLanguage.TELUGU to "గాయంపై గట్టిగా ఒత్తిడి ఉంచండి",
                        AppLanguage.HINDI to "घाव पर सीधा और मजबूत दबाव बनाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Place a sterile gauze pad or clean cloth directly over the wound. Press down firmly with both hands without letting go.",
                        AppLanguage.TELUGU to "గాయంపై శుభ్రమైన గుడ్డ లేదా గాజుగుడ్డ ఉంచి రెండు చేతులతో గట్టిగా నొక్కి పట్టుకోండి.",
                        AppLanguage.HINDI to "घाव पर साफ कपड़ा या गॉज रखें और दोनों हाथों से बिना छोड़े लगातार दबाएं।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Elevate Above Heart Level (If No Fracture)",
                        AppLanguage.TELUGU to "గుండె ఎత్తు కంటే పైకి ఎత్తండి",
                        AppLanguage.HINDI to "अंग को दिल के स्तर से ऊपर उठाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If the wound is on an arm or leg and no bone is broken, raise the injured limb above the level of the victim's heart to reduce blood flow.",
                        AppLanguage.TELUGU to "ఎముక విరగకపోతే గాయపడిన చేయి లేదా కాలును గుండె ఎత్తు కంటే పైకి ఎత్తండి.",
                        AppLanguage.HINDI to "यदि हड्डी नहीं टूटी है, तो घायल हाथ या पैर को दिल की ऊंचाई से ऊपर उठाएं।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Add More Layers (Never Remove Soaked Cloth)",
                        AppLanguage.TELUGU to "మరిన్ని గుడ్డలు పైనే వేయండి (కింద ఉన్నది తీయవద్దు)",
                        AppLanguage.HINDI to "और कपड़ा ऊपर रखें (भीगा हुआ न हटाएं)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If blood seeps through, do NOT remove the first dressing (as this tears developing clots). Place fresh dressings on top and keep pressing firmly.",
                        AppLanguage.TELUGU to "రక్తం పైకి వస్తే మొదటి గుడ్డను తీయవద్దు. దానిపైనే మరో శుభ్రమైన గుడ్డను వేసి మరింత గట్టిగా నొక్కండి.",
                        AppLanguage.HINDI to "यदि खून रिसने लगे, तो पहली पट्टी न हटाएं। उसके ऊपर और कपड़ा रखकर दबाव जारी रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 4,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Treat for Shock & Keep Warm",
                        AppLanguage.TELUGU to "శరీరాన్ని వెచ్చగా ఉంచి కాళ్లు పైకి ఎత్తండి",
                        AppLanguage.HINDI to "शॉक से बचाएं और शरीर गर्म रखें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Lay the person down flat, elevate their legs by 12 inches (30 cm), and cover them with a blanket to maintain core body temperature.",
                        AppLanguage.TELUGU to "రోగిని వెల్లకిలా పడుకోబెట్టి కాళ్లను 1 అడుగు ఎత్తులో ఉంచండి. దుప్పటి కప్పి వెచ్చగా ఉంచండి.",
                        AppLanguage.HINDI to "मरीज को लिटाएं, पैरों को 12 इंच ऊपर उठाएं और कंबल से ढककर रखें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Wear gloves or use a plastic barrier if available to prevent infection",
                    "Maintain continuous pressure for at least 10-15 minutes without lifting to check",
                    "Secure with a pressure bandage once bleeding slows"
                ),
                AppLanguage.TELUGU to listOf(
                    "వీలైతే చేతులకు గ్లౌజులు ధరించండి",
                    "కనీసం 10-15 నిమిషాల పాటు చేతిని తీయకుండా ఒత్తిడి ఉంచండి",
                    "రక్తస్రావం తగ్గిన తర్వాత గట్టిగా కట్టు కట్టండి"
                ),
                AppLanguage.HINDI to listOf(
                    "संक्रमण से बचने के लिए साफ दस्ताने या प्लास्टिक का उपयोग करें",
                    "कम से कम 10-15 मिनट तक बिना हटाए लगातार दबाकर रखें",
                    "खून का बहाव कम होने पर मजबूत पट्टी बांधें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT remove embedded objects (knives, glass, metal) - bandage around them firmly",
                    "DO NOT apply turmeric, coffee powder, mud, or unverified powders to open wounds",
                    "DO NOT use a makeshift tourniquet unless trained and limb amputation/life-threatening bleed cannot be stopped"
                ),
                AppLanguage.TELUGU to listOf(
                    "శరీరంలో దిగబడిన కత్తులు, గాజు ముక్కలను బయటకు లాగవద్దు (చుట్టూ కట్టు కట్టండి)",
                    "గాయంపై పసుపు, కాఫీ పొడి లేదా మట్టి వేయవద్దు",
                    "సరైన శిక్షణ లేకుండా తాడు లేదా వైర్లతో గట్టిగా బిగించవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "शरीर में धंसी वस्तु (चाकू, कांच) को बाहर न खींचें, उसके चारों तरफ पट्टी बांधें",
                    "घाव पर हल्दी, कॉफी पाउडर या मिट्टी कभी न लगाएं",
                    "बिना प्रशिक्षण के पतले तार या रस्सी से अंग को बहुत कसकर न बांधें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 immediately if bleeding is heavy, pulsing, or does not stop after 10 minutes of direct pressure.",
                AppLanguage.TELUGU to "10 నిమిషాల ఒత్తిడి తర్వాత కూడా రక్తస్రావం ఆగకపోతే వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "यदि 10 मिनट के सीधे दबाव के बाद भी खून न रुके या तेजी से बह रहा हो तो तुरंत 108 पर कॉल करें।"
            )
        ),

        // 4. BURNS & SCALDS
        FirstAidTopic(
            id = "burns",
            category = FirstAidCategory.ENVIRONMENTAL_BURNS,
            priority = FirstAidPriority.HIGH,
            youtubeVideoId = "1fT2pL7WjFw",
            titles = mapOf(
                AppLanguage.ENGLISH to "Burns & Scalds (Thermal & Chemical)",
                AppLanguage.TELUGU to "కాలిన గాయాలు (మంటలు & రసాయనాలు)",
                AppLanguage.HINDI to "जलने और झुलसने पर प्राथमिक उपचार"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Immediate cooling and infection protection for skin burns",
                AppLanguage.TELUGU to "కాలిన చర్మాన్ని చల్లబరచడం మరియు ఇన్ఫెక్షన్ నివారణ",
                AppLanguage.HINDI to "जली हुई त्वचा को ठंडा करना और संक्रमण से बचाव"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Burns damage skin tissues and can range from 1st-degree (redness) to 3rd-degree (full thickness). The critical first aid rule is running cool (not ice-cold) tap water for a full 20 minutes.",
                AppLanguage.TELUGU to "కాలిన గాయాలు చర్మ కణాలను దెబ్బతీస్తాయి. కాలిన భాగాన్ని వెంటనే 20 నిమిషాల పాటు సాధారణ చల్లటి ప్రవహించే నీటి కింద ఉంచడం అత్యంత ప్రధానం.",
                AppLanguage.HINDI to "जलने पर त्वचा के ऊतकों को गंभीर नुकसान होता है। सबसे पहला और जरूरी कदम है कम से कम 20 मिनट तक सामान्य ठंडे बहते पानी से धोना।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "1st Degree: Red, painful, dry skin (mild sunburn)",
                    "2nd Degree: Blisters, intense pain, deep red or splotchy skin",
                    "3rd Degree: Charred black or white waxy skin, numbness due to nerve damage"
                ),
                AppLanguage.TELUGU to listOf(
                    "మొదటి దశ: చర్మం ఎర్రబడటం, తీవ్ర మంట మరియు నొప్పి",
                    "రెండవ దశ: నీటి బొబ్బలు (బొబ్బలు), తీవ్ర నొప్పి",
                    "మూడవ దశ: చర్మం నల్లగా మారడం లేదా నరాల దెబ్బతినడం వలన స్పర్శ లేకపోవడం"
                ),
                AppLanguage.HINDI to listOf(
                    "प्रथम श्रेणी: लालिमा, जलन और तेज दर्द",
                    "द्वितीय श्रेणी: छाले (फफोले) पड़ना और गंभीर दर्द",
                    "तृतीय श्रेणी: त्वचा का सफेद या काला पड़ना और सुन्न हो जाना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Cool Under Running Water for 20 Minutes",
                        AppLanguage.TELUGU to "20 నిమిషాలు చల్లటి ప్రవహించే నీటిలో ఉంచండి",
                        AppLanguage.HINDI to "20 मिनट तक बहते ठंडे पानी से ठंडा करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Hold the burned area immediately under cool, gentle running tap water for at least 20 minutes. This stops the burning process in deeper skin layers.",
                        AppLanguage.TELUGU to "కాలిన భాగాన్ని వెంటనే కనీసం 20 నిమిషాల పాటు సాధారణ చల్లటి కుళాయి నీటి కింద ఉంచండి. ఇది లోపలి పొరలు కాలిపోకుండా ఆపుతుంది.",
                        AppLanguage.HINDI to "जले हुए हिस्से को तुरंत कम से कम 20 मिनट के लिए नल के सामान्य ठंडे पानी के नीचे रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Remove Constrictive Items Gently",
                        AppLanguage.TELUGU to "ఉంగరాలు, వాచీలను జాగ్రత్తగా తీసివేయండి",
                        AppLanguage.HINDI to "अंगूठियां और गहने तुरंत निकालें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Quickly and gently remove rings, watches, belts, or tight clothing before the area starts swelling. Do NOT remove clothes stuck to the burn.",
                        AppLanguage.TELUGU to "వాపు రాకముందే ఉంగరాలు, గాజులు, వాచీలను తొలగించండి. చర్మానికి అతుక్కుపోయిన బట్టలను బలవంతంగా లాగవద్దు.",
                        AppLanguage.HINDI to "सूजन आने से पहले अंगूठी, घड़ी या तंग कपड़े तुरंत उतारें। त्वचा से चिपके कपड़े को जबरदस्ती न खींचें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Cover with Sterile Non-Stick Dressing or Cling Wrap",
                        AppLanguage.TELUGU to "శుభ్రమైన గుడ్డ లేదా ప్లాస్టిక్ క్లింగ్ ర్యాప్‌తో కప్పండి",
                        AppLanguage.HINDI to "साफ नॉन-स्टिक पट्टी या प्लास्टिक रैप से ढकें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Cover loosely with clean, non-fluffy sterile gauze or clean plastic food wrap to prevent air exposure and contamination.",
                        AppLanguage.TELUGU to "గాలి తగలకుండా మరియు ఇన్ఫెక్షన్ రాకుండా శుభ్రమైన ప్లాస్టిక్ క్లింగ్ ఫిల్మ్ లేదా నాన్-స్టిక్ గాజుగుడ్డతో వదులుగా కప్పండి.",
                        AppLanguage.HINDI to "संक्रमण और हवा के संपर्क से बचाने के लिए साफ प्लास्टिक रैप या गॉज से ढीले ढंग से ढकें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Cool with gentle running tap water (15°C - 25°C)",
                    "Keep the patient calm and offer small sips of water if conscious and unburned orally",
                    "Seek immediate hospital care for burns larger than the patient's palm, on face, hands, or groin"
                ),
                AppLanguage.TELUGU to listOf(
                    "సాధారణ ప్రవహించే చల్లని నీటిని మాత్రమే ఉపయోగించండి",
                    "చేతి అరచేయి కంటే పెద్ద గాయాలు లేదా ముఖంపై కాలినప్పుడు వెంటనే ఆసుపత్రికి తీసుకెళ్లండి"
                ),
                AppLanguage.HINDI to listOf(
                    "केवल सामान्य बहते पानी से ही ठंडा करें",
                    "हथेली से बड़े घाव, चेहरे, हाथ या जोड़ों पर जलने पर तुरंत डॉक्टर को दिखाएं"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT apply ice or freezing ice-water (causes tissue necrosis/frostbite)",
                    "DO NOT pop or burst blisters (they act as a natural sterile biological bandage)",
                    "DO NOT apply toothpaste, butter, ghee, oil, raw eggs, or turmeric",
                    "DO NOT use fluffy cotton wool that can stick to the raw wound"
                ),
                AppLanguage.TELUGU to listOf(
                    "మంచుగడ్డలు (ఐస్) లేదా అతి చల్లని నీరు వేయవద్దు (కణాలు చనిపోతాయి)",
                    "నీటి బొబ్బలను పగలగొట్టవద్దు",
                    "టూత్‌పేస్ట్, వెన్న, నూనె, గుడ్లు లేదా పసుపు పూయవద్దు",
                    "గాయానికి అతుక్కుపోయే పత్తి (దూది) వాడవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "बर्फ या बहुत ठंडे पानी का इस्तेमाल न करें (ऊतक नष्ट हो सकते हैं)",
                    "छालों या फफोलों को कभी न फोड़ें",
                    "टूथपेस्ट, मक्खन, तेल या हल्दी जैसी चीजें कभी न लगाएं",
                    "घाव पर चिपकने वाली रुई का इस्तेमाल न करें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 for burns on face, neck, groin, major joints, chemical burns, electrical burns, or third-degree burns.",
                AppLanguage.TELUGU to "ముఖం, మెడ, మర్మాంగాలు, రసాయనాలు లేదా కరెంట్ షాక్ వలన కాలినప్పుడు వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "चेहरे, गर्दन, रसायनों या बिजली के झटके से जलने पर तुरंत 108 पर कॉल करें।"
            )
        ),

        // 5. SNAKE BITE & VENOMOUS CREATURES
        FirstAidTopic(
            id = "snake_bite",
            category = FirstAidCategory.BITES_POISONS,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "QZJd-x-o4oM",
            titles = mapOf(
                AppLanguage.ENGLISH to "Snake Bite Emergency Protocol (India)",
                AppLanguage.TELUGU to "పాము కాటు అత్యవసర ప్రథమ చికిత్స",
                AppLanguage.HINDI to "सांप के काटने पर प्राथमिक उपचार"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Proper immobilization and rapid transport for Anti-Snake Venom (ASV)",
                AppLanguage.TELUGU to "కాటు వేసిన భాగాన్ని కదల్చకుండా ఉంచి యాంటీ-వినమ్ కోసం ఆసుపత్రి చేరిక",
                AppLanguage.HINDI to "काटे गए अंग को स्थिर रखना और एंटी-वेनम के लिए अस्पताल पहुंचना"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "India accounts for significant snakebite emergencies (Big 4: Russell's Viper, Saw-scaled Viper, Spectacled Cobra, Common Krait). The only medical cure is Polyvalent Anti-Snake Venom (ASV) administered in a hospital.",
                AppLanguage.TELUGU to "భారతదేశంలో పాము కాటుకు గురైనప్పుడు సరైన సమయంలో యాంటీ-స్నేక్ వీనం (ASV) మాత్రమే ప్రాణాలను కాపాడుతుంది. బాధితుడిని కంగారు పెట్టకుండా ఆసుపత్రికి చేర్చడం ముఖ్యం.",
                AppLanguage.HINDI to "भारत में जहरीले सांपों (कोबरा, करैत, रसेल वाइपर) के काटने पर केवल एंटी-स्नेक वेनम (ASV) ही जान बचा सकता है। मरीज को शांत रखना और बिना देरी अस्पताल ले जाना जरूरी है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Pair of distinct puncture fang marks with localized swelling and severe pain",
                    "Rapid swelling spreading up the bitten limb",
                    "Bleeding from bite site, gums, or nose (Viper hemotoxic venom)",
                    "Drooping eyelids (ptosis), slurred speech, difficulty swallowing, paralysis (Cobra/Krait neurotoxic venom)"
                ),
                AppLanguage.TELUGU to listOf(
                    "రెండు పంటి గాట్లు, విపరీతమైన నొప్పి మరియు వాపు",
                    "గాయం నుండి రక్తం కారడం",
                    "కనురెప్పలు వాలిపోవడం, మాట్లాడలేకపోవడం, మత్తుగా ఉండటం (న్యూరోటాక్సిన్)",
                    "శ్వాస తీసుకోవడంలో తీవ్ర ఇబ్బంది"
                ),
                AppLanguage.HINDI to listOf(
                    "सांप के दांतों के दो निशान, तेज दर्द और तेजी से बढ़ती सूजन",
                    "काटे गए स्थान या मसूड़ों से खून बहना",
                    "पलकें झुकना, बोलने में दिक्कत, सांस लेने में तकलीफ (कोबरा/करैत का जहर)"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Keep Calm & Reassure the Victim",
                        AppLanguage.TELUGU to "బాధితుడిని ప్రశాంతంగా ఉంచండి",
                        AppLanguage.HINDI to "मरीज को शांत रखें और घबराने न दें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Panic increases heart rate and speeds up venom spread through the lymphatic system. Reassure the victim that most snake bites are treatable.",
                        AppLanguage.TELUGU to "భయపడితే గుండె వేగం పెరిగి విషం శరీరంలోకి త్వరగా వ్యాపిస్తుంది. ప్రశాంతంగా ఉండమని ధైర్యం చెప్పండి.",
                        AppLanguage.HINDI to "घबराहट से दिल की धड़कन तेज होती है और जहर तेजी से फैलता है। मरीज को शांत और स्थिर रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Immobilize the Bitten Limb with a Splint",
                        AppLanguage.TELUGU to "కాటు వేసిన అవయవాన్ని కదల్చకుండా ఉంచండి",
                        AppLanguage.HINDI to "काटे गए अंग को बिल्कुल न हिलने दें (स्प्लिंट लगाएं)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Immobilize the bitten leg or arm using a rigid splint or stick and wrap loosely with broad bandage (like treating a fractured bone). Keep the limb at or below heart level.",
                        AppLanguage.TELUGU to "గాయపడిన చేయి లేదా కాలును కర్ర సహాయంతో కదలకుండా కట్టు కట్టండి (ఎముక విరిగినప్పుడు కట్టినట్లు). గుండె కంటే క్రింది భాగంలో ఉంచండి.",
                        AppLanguage.HINDI to "लकड़ी या स्प्लिंट का उपयोग करके अंग को स्थिर करें ताकि मांसपेशियां न हिलें। अंग को दिल के स्तर से नीचे रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Remove Rings, Bangles & Tight Shoes",
                        AppLanguage.TELUGU to "ఉంగరాలు, గాజులు, బూట్లు వెంటనే తీసివేయండి",
                        AppLanguage.HINDI to "अंगूठी, कड़े और जूते तुरंत निकालें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Rapid swelling will occur. Remove all constrictive jewelry immediately before circulation is cut off.",
                        AppLanguage.TELUGU to "వాపు వేగంగా పెరుగుతుంది కాబట్టి ఉంగరాలు, పాదరక్షలు మరియు బిగుతైన వస్తువులను వెంటనే తొలగించండి.",
                        AppLanguage.HINDI to "तेजी से होने वाली सूजन को देखते हुए सभी अंगूठियां, गहने और तंग कपड़े तुरंत उतारें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 4,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Transport on Stretcher Directly to Hospital",
                        AppLanguage.TELUGU to "వెంటనే రోగిని మోసుకెళ్లి ఆసుపత్రికి చేర్చండి",
                        AppLanguage.HINDI to "मरीज को बिना चलाए सीधे अस्पताल ले जाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Do not let the victim walk or run. Carry the patient and rush to the nearest government or equipped hospital with Anti-Snake Venom (ASV).",
                        AppLanguage.TELUGU to "బాధితుడిని నడవనివ్వవద్దు. మోసుకుంటూ వాహనంలో సమీపంలోని ప్రభుత్వ లేదా ASV ఉన్న ఆసుపత్రికి చేర్చండి.",
                        AppLanguage.HINDI to "मरीज को बिल्कुल पैदल न चलने दें। वाहन से तुरंत नजदीकी एंटी-वेनम वाले अस्पताल ले जाएं।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Note the snake's color, head shape, or markings if safe (DO NOT try to catch the snake)",
                    "Keep the bitten limb below heart level",
                    "Rush to a facility with ventilator and ASV support"
                ),
                AppLanguage.TELUGU to listOf(
                    "వీలైతే పాము రంగు లేదా ఆకారాన్ని గమనించండి (పామును పట్టుకోవడానికి ప్రయత్నించవద్దు)",
                    "కాటు వేసిన భాగాన్ని గుండె కంటే తక్కువ ఎత్తులో ఉంచండి"
                ),
                AppLanguage.HINDI to listOf(
                    "सुरक्षित दूरी से सांप का रंग या रूप याद रखें (पकड़ने की कोशिश न करें)",
                    "अंग को दिल के स्तर से नीचे और बिल्कुल स्थिर रखें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT cut the bite site with blades or make incisions",
                    "DO NOT attempt to suck out venom with mouth or suction devices",
                    "DO NOT tie tight arterial tourniquets/ropes (causes gangrene and limb loss)",
                    "DO NOT apply electrical shocks, ice, herbal pastes, or black snake stones",
                    "DO NOT waste time with traditional faith healers or mantrikas"
                ),
                AppLanguage.TELUGU to listOf(
                    "బ్లేడులతో గాయాన్ని కోయవద్దు",
                    "నోటితో విషాన్ని పీల్చడానికి ప్రయత్నించవద్దు",
                    "తాడులతో లేదా వైర్లతో గట్టిగా బిగించి కట్టవద్దు (రక్త ప్రసరణ ఆగి కాలు/చేయి తీసివేయాల్సి రావచ్చు)",
                    "నాటు వైద్యులు లేదా మంత్రగాళ్ల వద్దకు వెళ్లి సమయం వృధా చేయవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "ब्लेड से चीरा कभी न लगाएं",
                    "मुंह से जहर चूसने की कोशिश बिल्कुल न करें",
                    "कसकर रस्सी या तार न बांधें (इससे अंग में गैंग्रीन होकर काटना पड़ सकता है)",
                    "झाड़-फूंक या तांत्रिकों के चक्कर में कीमती समय बर्बाद न करें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 immediately for an ambulance with life support while preparing the patient for transport.",
                AppLanguage.TELUGU to "పాము కాటు వేసిన వెంటనే 108 కి కాల్ చేసి అత్యవసర అంబులెన్స్ పిలవండి.",
                AppLanguage.HINDI to "सांप काटने की स्थिति में तुरंत 108 पर कॉल करें और नजदीकी बड़े अस्पताल जाएं।"
            )
        ),

        // 6. HEART ATTACK & CHEST PAIN
        FirstAidTopic(
            id = "heart_attack",
            category = FirstAidCategory.MEDICAL_EMERGENCIES,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "P_4b2n5r_9g",
            titles = mapOf(
                AppLanguage.ENGLISH to "Heart Attack & Angina Protocol",
                AppLanguage.TELUGU to "గుండెపోటు (హార్ట్ ఎటాక్) ప్రథమ చికిత్స",
                AppLanguage.HINDI to "दिल का दौरा (हार्ट अटैक) प्राथमिक उपचार"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Recognizing myocardial infarction and administering emergency aspirin",
                AppLanguage.TELUGU to "గుండెపోటు లక్షణాలు గుర్తించడం మరియు ఆస్పిరిన్ మాత్ర సహాయం",
                AppLanguage.HINDI to "हार्ट अटैक के लक्षण पहचानना और आपातकालीन एस्पिरिन"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "A heart attack happens when blood flow to a part of the heart muscle is blocked. Early recognition and immediate rest in the 'W position' can preserve heart muscle and save lives.",
                AppLanguage.TELUGU to "గుండె కండరాలకు రక్త ప్రసరణ ఆగిపోయినప్పుడు గుండెపోటు వస్తుంది. రోగిని విశ్రాంతి స్థితిలో ఉంచి వెంటనే ఆసుపత్రికి చేర్చడం ప్రాణాధారం.",
                AppLanguage.HINDI to "हार्ट अटैक तब होता है जब हृदय की मांसपेशियों तक रक्त का प्रवाह रुक जाता है। सही समय पर आराम की स्थिति और दवा से जान बचाई जा सकती है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Crushing chest pain, pressure, heaviness, or burning sensation behind the breastbone",
                    "Pain radiating to left shoulder, arm, neck, jaw, back, or upper stomach",
                    "Shortness of breath, cold sweat, nausea, dizziness, extreme anxiety"
                ),
                AppLanguage.TELUGU to listOf(
                    "ఛాతీ మధ్యలో బండరాయి పెట్టినట్లు బరువుగా లేదా తీవ్ర నొప్పిగా ఉండటం",
                    "నొప్పి ఎడమ చేయి, భుజం, మెడ, దవడ లేదా వీపుకు పాకడం",
                    "ఆయాసం, చల్లని చెమటలు పట్టడం, కళ్లు తిరగడం, వాంతులు వచ్చే భావన"
                ),
                AppLanguage.HINDI to listOf(
                    "छाती में भारीपन, तेज दर्द, दबाव या जलन महसूस होना",
                    "दर्द का बाएं हाथ, कंधे, गर्दन, जबड़े या पीठ तक फैलना",
                    "सांस फूलना, ठंडा पसीना, चक्कर और उल्टी जैसा लगना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Call 108 Immediately",
                        AppLanguage.TELUGU to "వెంటనే 108 కి కాల్ చేయండి",
                        AppLanguage.HINDI to "तुरंत 108 पर कॉल करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Every minute counts in opening blocked coronary arteries. Request an ALS (Advanced Life Support) ambulance with ECG capability.",
                        AppLanguage.TELUGU to "ప్రతి నిమిషం ఎంతో విలువైంది. వెంటనే 108 అత్యవసర అంబులెన్స్‌కు సమాచారం ఇవ్వండి.",
                        AppLanguage.HINDI to "हर एक मिनट कीमती है। तुरंत ईसीजी और लाइफ सपोर्ट वाली एम्बुलेंस के लिए 108 पर कॉल करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Sit the Person in the 'W' Position",
                        AppLanguage.TELUGU to "'W' ఆకారంలో కూర్చోబెట్టండి",
                        AppLanguage.HINDI to "'W' स्थिति में आराम से बैठाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Have the person sit on the floor leaning back against a wall with their knees bent. This 'W' position relieves pressure and workload on the heart.",
                        AppLanguage.TELUGU to "రోగిని గోడకు ఆనించి కూర్చోబెట్టి మోకాళ్లను పైకి మడచండి ('W' ఆకారం). ఇది గుండెపై భారాన్ని తగ్గిస్తుంది.",
                        AppLanguage.HINDI to "मरीज को जमीन पर दीवार के सहारे बैठाएं और घुटने मोड़कर रखें। इससे दिल पर दबाव कम होता है।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Administer Chewable Aspirin (300 mg)",
                        AppLanguage.TELUGU to "ఆస్పిరిన్ మాత్ర (300 mg) నమిలి మింగనివ్వండి",
                        AppLanguage.HINDI to "एस्पिरिन (300 mg) चबाकर लेने को कहें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If the patient is conscious and not allergic to aspirin, give one 300 mg uncoated aspirin tablet to chew slowly (chewing absorbs faster than swallowing).",
                        AppLanguage.TELUGU to "రోగి స్పృహలో ఉండి, ఆస్పిరిన్ ఎలర్జీ లేకపోతే 300 mg ఆస్పిరిన్ మాత్రను నమిలి మింగనివ్వండి.",
                        AppLanguage.HINDI to "यदि मरीज होश में है और एलर्जी नहीं है, तो 300 मिलीग्राम एस्पिरिन चबाकर लेने को कहें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Loosen tight collar, tie, belt, and clothing",
                    "Keep patient completely calm and still - no walking",
                    "Be ready to perform CPR if the patient collapses and stops breathing"
                ),
                AppLanguage.TELUGU to listOf(
                    "బిగుతైన దుస్తులను వదులు చేయండి",
                    "రోగిని అస్సలు నడవనివ్వవద్దు",
                    "స్పృహ కోల్పోతే వెంటనే CPR మొదలుపెట్టడానికి సిద్ధంగా ఉండండి"
                ),
                AppLanguage.HINDI to listOf(
                    "कपड़े, कॉलर या बेल्ट को ढीला करें",
                    "मरीज को बिल्कुल शांत रखें और चलने न दें",
                    "सांस रुकने पर तुरंत सीपीआर शुरू करने के लिए तैयार रहें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT let the person drive themselves to the hospital",
                    "DO NOT give aspirin if they have active stomach ulcers or severe bleeding",
                    "DO NOT ignore chest pain assuming it is just acidity/gas"
                ),
                AppLanguage.TELUGU to listOf(
                    "రోగిని స్వయంగా వాహనం నడపనివ్వవద్దు",
                    "గ్యాస్ లేదా అసిడిటీ అని నిర్లక్ష్యం చేయవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "मरीज को खुद गाड़ी चलाकर अस्पताल न जाने दें",
                    "छाती के दर्द को केवल गैस या बदहजमी समझकर अनदेखा न करें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 immediately at the onset of chest discomfort lasting more than 5 minutes.",
                AppLanguage.TELUGU to "5 నిమిషాలకు మించి ఛాతీ నొప్పి ఉంటే వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "5 मिनट से अधिक समय तक छाती में दर्द रहने पर तुरंत 108 पर कॉल करें।"
            )
        ),

        // 7. STROKE & BRAIN ATTACK (FAST PROTOCOL)
        FirstAidTopic(
            id = "stroke_fast",
            category = FirstAidCategory.MEDICAL_EMERGENCIES,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "P_4b2n5r_9g",
            titles = mapOf(
                AppLanguage.ENGLISH to "Stroke & Brain Attack (F.A.S.T Protocol)",
                AppLanguage.TELUGU to "పక్షవాతం (బ్రైన్ స్ట్రోక్ - FAST సూత్రం)",
                AppLanguage.HINDI to "ब्रेन स्ट्रोक (FAST नियम)"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Face, Arm, Speech, Time test for rapid clot-busting hospital treatment",
                AppLanguage.TELUGU to "ముఖం, చేయి, మాటలలో తేడాను గుర్తించి గోల్డెన్ అవర్‌లో ఆసుపత్రి చేరిక",
                AppLanguage.HINDI to "चेहरा, हाथ और बोली की जांच कर गोल्डन ऑवर में इलाज"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "A stroke occurs when blood supply to part of the brain is interrupted or reduced. Getting the victim to a stroke-ready hospital within the 4.5-hour golden window can reverse paralysis with thrombolysis.",
                AppLanguage.TELUGU to "మెదడుకు రక్త ప్రసరణ ఆగిపోయినప్పుడు స్ట్రోక్ వస్తుంది. 4.5 గంటల లోపు (గోల్డెన్ అవర్) ఆసుపత్రికి చేరిస్తే పక్షవాతం రాకుండా నివారించవచ్చు.",
                AppLanguage.HINDI to "ब्रेन स्ट्रोक में मस्तिष्क को खून की आपूर्ति बाधित होती है। 4.5 घंटे के भीतर अस्पताल पहुंचने पर मरीज को लकवे से बचाया जा सकता है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "F - Face Drooping: One side of the face droops or feels numb when smiling",
                    "A - Arm Weakness: One arm drifts downward when raising both arms",
                    "S - Speech Difficulty: Slurred words, inability to speak, or incomprehensible speech",
                    "T - Time to Call 108: Note the exact time symptoms first started"
                ),
                AppLanguage.TELUGU to listOf(
                    "F - ముఖం: నవ్వినప్పుడు ముఖం ఒకవైపుకు వంగిపోవడం",
                    "A - చేతులు: రెండు చేతులు ఎత్తినప్పుడు ఒక చేయి క్రిందికి జారిపోవడం",
                    "S - మాట: మాట తడబడటం లేదా మాట్లాడలేకపోవడం",
                    "T - సమయం: వెంటనే 108 కి కాల్ చేయడం మరియు సమయాన్ని గుర్తించడం"
                ),
                AppLanguage.HINDI to listOf(
                    "F - Face (चेहरा): हंसने पर चेहरे का एक तरफ झुक जाना",
                    "A - Arm (हाथ): दोनों हाथ उठाने पर एक हाथ का नीचे गिरना",
                    "S - Speech (बोली): बोलने में लड़खड़ाहट या आवाज न निकलना",
                    "T - Time (समय): तुरंत 108 पर कॉल करें और समय नोट करें"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Perform the FAST Assessment",
                        AppLanguage.TELUGU to "FAST పరీక్ష చేయండి",
                        AppLanguage.HINDI to "FAST जांच करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Ask the person to smile (check face symmetry), raise both arms (check weakness), and repeat a simple sentence like 'The sky is blue' (check speech).",
                        AppLanguage.TELUGU to "వ్యక్తిని నవ్వమని, రెండు చేతులు పైకి ఎత్తమని మరియు ఒక సాధారణ వాక్యాన్ని పలకమని అడగండి.",
                        AppLanguage.HINDI to "मरीज को मुस्कुराने, दोनों हाथ उठाने और एक सरल वाक्य बोलने को कहें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Call 108 & Note Exact Onset Time",
                        AppLanguage.TELUGU to "108 కి కాల్ చేసి సమయాన్ని నమోదు చేయండి",
                        AppLanguage.HINDI to "108 पर कॉल करें और समय लिखें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Call 108 immediately. Report 'Suspected Stroke' and inform them of the exact minute symptoms began (crucial for clot-dissolving medications).",
                        AppLanguage.TELUGU to "వెంటనే 108 కి కాల్ చేసి లక్షణాలు మొదలైన సమయాన్ని వైద్యులకు చెప్పండి.",
                        AppLanguage.HINDI to "तुरंत 108 पर कॉल करें और लक्षण शुरू होने का सटीक समय डॉक्टरों को बताएं।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Position with Head Slightly Elevated",
                        AppLanguage.TELUGU to "తలను కొద్దిగా ఎత్తులో ఉంచి పడుకోబెట్టండి",
                        AppLanguage.HINDI to "सिर को थोड़ा ऊंचा करके लिटाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Lay the person down with head and shoulders slightly elevated on pillows. If unresponsive or vomiting, turn them into the side recovery position.",
                        AppLanguage.TELUGU to "రోగి తల కింద దిండు ఉంచి ప్రశాంతంగా పడుకోబెట్టండి. వాంతులు అవుతుంటే ప్రక్కకు తిప్పండి.",
                        AppLanguage.HINDI to "सिर के नीचे तकिया लगाकर लिटाएं। उल्टी होने पर एक करवट में लिटाएं।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Reassure the patient and keep them comfortable and warm",
                    "Record the exact time symptoms started",
                    "Take all current medications/prescriptions along to the hospital"
                ),
                AppLanguage.TELUGU to listOf(
                    "రోగికి ధైర్యం చెప్పండి",
                    "లక్షణాలు మొదలైన ఖచ్చితమైన సమయాన్ని గుర్తుంచుకోండి",
                    "రోగి వాడే మందుల చీటీని వెంట తీసుకెళ్లండి"
                ),
                AppLanguage.HINDI to listOf(
                    "मरीज को ढांढस बंधाएं",
                    "लक्षण शुरू होने का समय नोट रखें",
                    "मरीज की दवाओं की पर्ची साथ रखें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT give aspirin or blood thinners (if stroke is hemorrhagic, aspirin causes fatal bleeding)",
                    "DO NOT give food, water, or medication by mouth (swallowing muscles may be paralyzed)",
                    "DO NOT wait to see if symptoms improve on their own"
                ),
                AppLanguage.TELUGU to listOf(
                    "ఆస్పిరిన్ మాత్ర ఇవ్వవద్దు (మెదడులో రక్తస్రావం అయితే ఇది ప్రాణాంతకం కావచ్చు)",
                    "నోటి ద్వారా నీరు, ఆహారం లేదా మాత్రలు ఇవ్వవద్దు (మింగే కండరాలు పనిచేయవు)"
                ),
                AppLanguage.HINDI to listOf(
                    "एस्पिरिन कभी न दें (ब्रेन हेमरेज होने पर यह घातक हो सकती है)",
                    "मुंह से पानी, भोजन या कोई दवा बिल्कुल न दें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 instantly at the very first sign of face, arm, or speech weakness.",
                AppLanguage.TELUGU to "ముఖం, చేయి లేదా మాటలో ఏ చిన్న తేడా కనిపించినా వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "चेहरे, हाथ या बोली में कोई भी कमजोरी दिखते ही तुरंत 108 पर कॉल करें।"
            )
        ),

        // 8. SEIZURES & EPILEPSY
        FirstAidTopic(
            id = "seizures",
            category = FirstAidCategory.MEDICAL_EMERGENCIES,
            priority = FirstAidPriority.HIGH,
            youtubeVideoId = "fK1n7Y9wR8Q",
            titles = mapOf(
                AppLanguage.ENGLISH to "Seizures & Epilepsy Management",
                AppLanguage.TELUGU to "ఫిట్స్ / మూర్ఛ (సీజర్స్) ప్రథమ చికిత్స",
                AppLanguage.HINDI to "दौरे और मिर्गी (सीजर) प्राथमिक उपचार"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Protecting the head, airway safety, and recovery position",
                AppLanguage.TELUGU to "తలకి గాయం కాకుండా కాపాడటం మరియు రికవరీ పొజిషన్",
                AppLanguage.HINDI to "सिर की सुरक्षा और करवट दिलाकर सांस की नली खुली रखना"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "A seizure is a sudden surge of electrical activity in the brain causing convulsions, jerking, and loss of awareness. The main goal is protecting the person from physical injury until the seizure ends naturally.",
                AppLanguage.TELUGU to "మెదడులో అసాధారణ విద్యుత్ ప్రవాహం వల్ల శరీరంలో వణుకు మరియు స్పృహ కోల్పోవడం జరుగుతుంది. రోగికి దెబ్బలు తగలకుండా రక్షించడం ప్రధానం.",
                AppLanguage.HINDI to "मस्तिष्क में अचानक विद्युत तरंगों के बढ़ने से शरीर में झटके लगते हैं। मरीज को चोट लगने से बचाना ही सबसे मुख्य प्राथमिक उपचार है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Sudden collapse with body stiffening followed by rhythmic violent jerking",
                    "Frothing at the mouth or teeth clenching",
                    "Eyes rolling upward, loss of bladder/bowel control",
                    "Deep sleep, confusion, or headache after the seizure (post-ictal state)"
                ),
                AppLanguage.TELUGU to listOf(
                    "అకస్మాత్తుగా పడిపోయి శరీరం బిగుసుకుపోవడం మరియు కాళ్లు చేతులు కొట్టుకోవడం",
                    "నోటి నుండి నురుగు రావడం లేదా పళ్లు కొరకడం",
                    "కనుగుడ్లు పైకి తిరగడం",
                    "ఫిట్స్ ఆగిన తర్వాత తీవ్ర అలసట లేదా అయోమయం"
                ),
                AppLanguage.HINDI to listOf(
                    "अचानक गिरना, शरीर में ऐंठन और हाथ-पैरों में तेज झटके आना",
                    "मुंह से झाग निकलना और दांत भींचना",
                    "आंखें ऊपर की ओर चढ़ना",
                    "दौरा रुकने के बाद भ्रम या गहरी नींद आना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Clear the Area & Protect the Head",
                        AppLanguage.TELUGU to "పరిసరాలను ఖాళీ చేసి తల కింద మెత్తని గుడ్డ ఉంచండి",
                        AppLanguage.HINDI to "आसपास की चीजें हटाएं और सिर के नीचे नरम कपड़ा रखें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Move sharp furniture, hard objects, and glass away. Place a folded jacket, cushion, or soft cloth under their head to prevent head injury.",
                        AppLanguage.TELUGU to "చుట్టూ ఉన్న పదునైన వస్తువులను తొలగించండి. తల నేలకు తగలకుండా తల కింద దిండు లేదా మడిచిన బట్టను ఉంచండి.",
                        AppLanguage.HINDI to "नुकीली चीजें हटाएं और सिर को चोट से बचाने के लिए नीचे मुड़ा हुआ कपड़ा रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Time the Seizure Duration",
                        AppLanguage.TELUGU to "ఫిట్స్ సమయాన్ని గమనించండి",
                        AppLanguage.HINDI to "दौरे का समय नोट करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Look at your watch or phone. If the active jerking lasts longer than 5 minutes, call 108 immediately (Status Epilepticus).",
                        AppLanguage.TELUGU to "ఫిట్స్ ఎన్ని నిమిషాలు వస్తుందో చూడండి. 5 నిమిషాలకు మించితే వెంటనే 108 కి కాల్ చేయండి.",
                        AppLanguage.HINDI to "दौरे का समय देखें। यदि दौरा 5 मिनट से अधिक चले तो तुरंत 108 पर कॉल करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Turn into Side Recovery Position Once Jerking Stops",
                        AppLanguage.TELUGU to "వణుకు తగ్గాక ప్రక్కకు తిప్పండి (రికవరీ పొజిషన్)",
                        AppLanguage.HINDI to "झटके रुकने पर करवट में लिटाएं (रिकवरी स्थिति)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Gently roll the person onto their side. Tilt the chin up slightly so saliva and vomit can drain out and airway stays completely clear.",
                        AppLanguage.TELUGU to "రోగిని ఒక వైపుకు తిప్పి గడ్డం పైకి ఎత్తండి. లాలాజలం లేదా వాంతి బయటకు పోయి శ్వాస సరిగ్గా ఆడుతుంది.",
                        AppLanguage.HINDI to "मरीज को करवट दिलाएं और ठोड़ी ऊपर रखें ताकि मुंह का लार या उल्टी बाहर निकल सके।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Loosen tight neck ties, collars, or scarves",
                    "Stay with the person until they are fully awake and oriented",
                    "Speak calmly and reassuringly when they regain consciousness"
                ),
                AppLanguage.TELUGU to listOf(
                    "మెడ చుట్టూ ఉన్న బట్టలను వదులు చేయండి",
                    "రోగికి స్పృహ వచ్చే వరకు తోడుగా ఉండండి"
                ),
                AppLanguage.HINDI to listOf(
                    "गले के कपड़े ढीले करें",
                    "मरीज के पूरी तरह होश में आने तक उसके पास रहें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT put keys, metal objects, or onions in their hands (popular Indian myth with zero medical effect)",
                    "DO NOT put fingers, spoons, or wooden sticks into their mouth (can break teeth or choke them)",
                    "DO NOT forcibly restrain their arms or legs during convulsions",
                    "DO NOT give water or medicine until completely alert"
                ),
                AppLanguage.TELUGU to listOf(
                    "చేతిలో తాళంచెవులు, ఇనుప ముక్కలు లేదా ఉల్లిపాయలు పెట్టవద్దు (ఇది కేవలం అపోహ మాత్రమే)",
                    "నోట్లో చెంచాలు, వేళ్లు లేదా కర్రలు పెట్టవద్దు (పళ్లు విరిగి గొంతులో పడవచ్చు)",
                    "చేతులు కాళ్లు కదలకుండా బలవంతంగా అదిమి పట్టుకోవద్దు",
                    "పూర్తిగా స్పృహ వచ్చే వరకు నీళ్లు తాగించవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "हाथ में चाबी, लोहा या प्याज न थमाएं (यह अंधविश्वास है)",
                    "मुंह में चम्मच, उंगली या कपड़ा डालने की कोशिश बिल्कुल न करें",
                    "मरीज के हाथ-पैरों को जबरदस्ती दबाकर न रोकें",
                    "पूरी तरह होश में आने से पहले पानी न पिलाएं"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 if the seizure lasts >5 minutes, another seizure starts immediately, the person is pregnant, or if breathing does not recover.",
                AppLanguage.TELUGU to "ఫిట్స్ 5 నిమిషాల కంటే ఎక్కువ సమయం ఉన్నా లేదా వరుసగా వస్తున్నా వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "यदि दौरा 5 मिनट से अधिक चले, मरीज गर्भवती हो या सांस न आए तो तुरंत 108 पर कॉल करें।"
            )
        ),

        // 9. FRACTURES, SPRAINS & R.I.C.E
        FirstAidTopic(
            id = "fractures",
            category = FirstAidCategory.TRAUMA_BLEEDING,
            priority = FirstAidPriority.HIGH,
            youtubeVideoId = "gE4Jqf2Z6R4",
            titles = mapOf(
                AppLanguage.ENGLISH to "Bone Fractures, Sprains & Dislocations",
                AppLanguage.TELUGU to "ఎముకల విరుపు & బెణుకులు (RICE విధానం)",
                AppLanguage.HINDI to "हड्डी टूटना और मोच (R.I.C.E नियम)"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Immobilization, splinting, and Rest-Ice-Compression-Elevation protocol",
                AppLanguage.TELUGU to "విరిగిన ఎముకలను కదలకుండా ఉంచడం మరియు నొప్పి నివారణ",
                AppLanguage.HINDI to "अंग को स्थिर रखना और सूजन व दर्द कम करने के उपाय"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Fractures and severe sprains require immediate stabilization to prevent bone fragments from piercing blood vessels or nerves. The R.I.C.E method reduces swelling and soft tissue damage.",
                AppLanguage.TELUGU to "ఎముక విరిగినప్పుడు లేదా కీలు బెణికినప్పుడు నరాలు దెబ్బతినకుండా కదలకుండా ఉంచడం ముఖ్యం. R.I.C.E పద్ధతి వాపును తగ్గిస్తుంది.",
                AppLanguage.HINDI to "हड्डी टूटने या मोच आने पर नसें सुरक्षित रखने के लिए अंग को स्थिर करना जरूरी है। R.I.C.E तकनीक सूजन घटाती है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Intense pain and inability to bear weight or move the limb",
                    "Visible deformity, unnatural angle, or bone protruding through skin (open fracture)",
                    "Rapid swelling, bruising, and tenderness to touch",
                    "Grating or grinding sensation (crepitus) on movement"
                ),
                AppLanguage.TELUGU to listOf(
                    "తీవ్రమైన నొప్పి మరియు కదల్చలేకపోవడం",
                    "ఎముక వంకరపోవడం లేదా చర్మం చీల్చుకుని బయటకు రావడం",
                    "వేగంగా వాపు రావడం మరియు ఎర్రబడటం"
                ),
                AppLanguage.HINDI to listOf(
                    "अत्यधिक दर्द और वजन सहन न कर पाना",
                    "अंग का टेढ़ा दिखना या हड्डी का बाहर निकलना",
                    "तेजी से सूजन और नीला पड़ना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "R - Rest & Immobilize the Area",
                        AppLanguage.TELUGU to "R - విశ్రాంతి & కదలకుండా ఉంచడం",
                        AppLanguage.HINDI to "R - आराम और स्थिर रखना"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Stop all activity immediately. Support the injured bone in the exact position found using splints or rolled magazines.",
                        AppLanguage.TELUGU to "కదలికలను వెంటనే ఆపివేయండి. చెక్క ముక్క లేదా పేపర్ చుట్టతో ఎముక కదలకుండా కట్టు కట్టండి.",
                        AppLanguage.HINDI to "सभी हलचल रोकें। लकड़ी या गत्ते की मदद से अंग को उसी स्थिति में सहारा दें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "I - Ice Application for Sprains (Wrapped in Cloth)",
                        AppLanguage.TELUGU to "I - మంచుగడ్డల కాపడం (గుడ్డలో చుట్టి)",
                        AppLanguage.HINDI to "I - बर्फ की सिकाई (कपड़े में लपेटकर)"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Apply an ice pack wrapped in a thin towel for 15-20 minutes every 2 hours to reduce pain and swelling. Never apply ice directly to bare skin.",
                        AppLanguage.TELUGU to "టవల్‌లో చుట్టిన మంచుగడ్డలతో 15-20 నిమిషాలు కాపడం పెట్టండి.",
                        AppLanguage.HINDI to "तौलिए में लपेटकर 15-20 मिनट तक बर्फ की सिकाई करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "C - Compress & E - Elevate",
                        AppLanguage.TELUGU to "C - కట్టు కట్టడం & E - పైకి ఎత్తడం",
                        AppLanguage.HINDI to "C - हल्की पट्टी & E - ऊपर उठाना"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Wrap with an elastic crepe bandage snugly (not too tight). Elevate the limb on pillows above heart level to drain fluid and reduce swelling.",
                        AppLanguage.TELUGU to "క్రేప్ బ్యాండేజ్‌తో వదులుగా కట్టు కట్టి, కాళ్లను లేదా చేతిని దిండుపై ఎత్తుగా ఉంచండి.",
                        AppLanguage.HINDI to "क्रेप बैंडेज से पट्टी बांधें और अंग को दिल की ऊंचाई से ऊपर रखें।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Check circulation in fingers/toes after splinting (warmth and pink color)",
                    "Cover open fracture wounds with sterile gauze",
                    "Get an X-ray evaluation promptly"
                ),
                AppLanguage.TELUGU to listOf(
                    "కట్టు కట్టిన తర్వాత వేళ్లలో రక్త ప్రసరణ సరిగ్గా ఉందో లేదో చూడండి",
                    "వెంటనే ఎక్స్-రే కోసం ఆసుపత్రికి వెళ్లండి"
                ),
                AppLanguage.HINDI to listOf(
                    "पट्टी बांधने के बाद उंगलियों में गर्माहट और खून का दौरा जांचें",
                    "एक्स-रे के लिए तुरंत अस्पताल जाएं"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT attempt to straighten or push crooked bones back into place",
                    "DO NOT massage injured fractures or sprains with hot oils (worsens internal bleeding)",
                    "DO NOT test if you can walk on a broken foot"
                ),
                AppLanguage.TELUGU to listOf(
                    "వంకరైన ఎముకలను బలవంతంగా సరిచేయడానికి లాగవద్దు",
                    "వేడి నూనెలతో గట్టిగా మసాజ్ చేయవద్దు (లోపల రక్తస్రావం ఎక్కువవుతుంది)"
                ),
                AppLanguage.HINDI to listOf(
                    "टेढ़ी हड्डी को खुद सीधा करने की कोशिश कभी न करें",
                    "गर्म तेल से मालिश बिल्कुल न करें (सूजन और खून का रिसाव बढ़ सकता है)"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 if bone is piercing through skin, pelvic/thigh bone is fractured, or victim cannot be moved safely.",
                AppLanguage.TELUGU to "ఎముక బయటకు వచ్చినప్పుడు లేదా తుంటి/తొడ ఎముక విరిగినప్పుడు 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "हड्डी चमड़ी फाड़कर बाहर आ जाए या जांघ/कमर की हड्डी टूटे तो 108 पर कॉल करें।"
            )
        ),

        // 10. HEAT STROKE & DEHYDRATION
        FirstAidTopic(
            id = "heat_stroke",
            category = FirstAidCategory.ENVIRONMENTAL_BURNS,
            priority = FirstAidPriority.HIGH,
            youtubeVideoId = "1fT2pL7WjFw",
            titles = mapOf(
                AppLanguage.ENGLISH to "Heat Stroke & Extreme Heat Exhaustion",
                AppLanguage.TELUGU to "వడదెబ్బ (హీట్ స్ట్రోక్) ప్రథమ చికిత్స",
                AppLanguage.HINDI to "लू लगना और हीट स्ट्रोक प्राथमिक उपचार"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Rapid body cooling for critical hyperthermia (>40°C / 104°F)",
                AppLanguage.TELUGU to "శరీర ఉష్ణోగ్రతను తగ్గించి ప్రాణాలు కాపాడే విధానం",
                AppLanguage.HINDI to "शरीर का अत्यधिक तापमान तेजी से कम करने के उपाय"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Heat stroke is a medical emergency where the body loses ability to regulate core temperature, soaring above 40°C (104°F). Immediate aggressive cooling is essential to prevent permanent brain damage.",
                AppLanguage.TELUGU to "ఎండ తీవ్రత వల్ల శరీర ఉష్ణోగ్రత 104°F కి మించి పెరిగినప్పుడు మెదడు మరియు అవయవాలు దెబ్బతింటాయి. వెంటనే చల్లబరచడం అత్యంత అవసరం.",
                AppLanguage.HINDI to "हीट स्ट्रोक में शरीर का तापमान 104°F (40°C) से ऊपर चला जाता है। तुरंत शरीर को ठंडा न करने पर मस्तिष्क को नुकसान हो सकता है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "High body temperature (>104°F / 40°C)",
                    "Hot, red, dry skin (sweating has completely stopped) or heavy sweating",
                    "Confusion, agitation, slurred speech, delirium, or loss of consciousness",
                    "Rapid pounding pulse and throbbing headache"
                ),
                AppLanguage.TELUGU to listOf(
                    "శరీరం విపరీతంగా వేడెక్కడం (104°F కంటే ఎక్కువ)",
                    "చర్మం ఎర్రబడి పొడిగా మారడం (చెమటలు ఆగిపోవడం)",
                    "తలతిరగడం, మతిస్థిమితం తప్పడం, స్పృహ కోల్పోవడం"
                ),
                AppLanguage.HINDI to listOf(
                    "शरीर का बहुत तेज तापमान (104°F से अधिक)",
                    "त्वचा का लाल और सूखा होना (पसीना बंद होना)",
                    "भ्रम, चक्कर आना और बेहोशी छाना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Move to Cool Shade / AC Room Immediately",
                        AppLanguage.TELUGU to "వెంటనే చల్లని నీడ లేదా AC గదిలోకి తరలించండి",
                        AppLanguage.HINDI to "तुरंत ठंडी छाया या एसी वाले कमरे में ले जाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Get the victim out of direct sunlight into a cool, air-conditioned or shaded room. Remove excess clothing.",
                        AppLanguage.TELUGU to "ఎండ నుండి తీసి నీడ లేదా గాలి వీచే ప్రదేశంలో ఉంచండి. అదనపు దుస్తులను తొలగించండి.",
                        AppLanguage.HINDI to "धूप से हटाकर छायादार हवादार स्थान पर रखें। अतिरिक्त कपड़े उतारें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Cool Body with Cold Water & Wet Towels",
                        AppLanguage.TELUGU to "చల్లటి నీటితో తడిపి ఫ్యాన్ గాలి పెట్టండి",
                        AppLanguage.HINDI to "ठंडे पानी की पट्टियां रखें और पंखा चलाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Spray cool water over the body and fan vigorously. Place ice packs wrapped in towels on neck, armpits, and groin where major blood vessels run.",
                        AppLanguage.TELUGU to "శరీరంపై చల్లటి నీరు చల్లి ఫ్యాన్ వేయండి. మెడ, చంకలు మరియు తొడల మధ్య మంచుగడ్డల గుడ్డలను ఉంచండి.",
                        AppLanguage.HINDI to "शरीर पर ठंडा पानी छिड़कें और पंखा चलाएं। गर्दन, कांख और जांघों पर ठंडी पट्टियां रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Provide Oral Rehydration (ORS) If Alert",
                        AppLanguage.TELUGU to "స్పృహలో ఉంటే ORS లేదా మజ్జిగ తాగించండి",
                        AppLanguage.HINDI to "होश में होने पर ओआरएस (ORS) या पानी पिलाएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If fully awake and swallowing normally, give sips of ORS (Oral Rehydration Salts), coconut water, or cool water.",
                        AppLanguage.TELUGU to "పూర్తి స్పృహలో ఉంటే కొబ్బరి నీళ్లు, ORS ద్రావణం లేదా చల్లని నీరు కొద్దికొద్దిగా తాగించండి.",
                        AppLanguage.HINDI to "यदि मरीज पूरी तरह होश में है, तो ओआरएस, नारियल पानी या सादा पानी घूंट-घूंट पिलाएं।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Fan continuously to promote evaporative cooling",
                    "Monitor breathing and consciousness continuously"
                ),
                AppLanguage.TELUGU to listOf(
                    "శరీరం చల్లబడేలా ఫ్యాన్ గాలి వేస్తూ ఉండండి",
                    "రోగి శ్వాసను నిరంతరం గమనించండి"
                ),
                AppLanguage.HINDI to listOf(
                    "लगातार पंखे से हवा करें ताकि तापमान गिरे",
                    "सांस और होश पर लगातार नजर रखें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT give caffeinated or alcoholic drinks",
                    "DO NOT force fluids if the person is confused or drowsy (can enter lungs)",
                    "DO NOT give paracetamol/aspirin (heat stroke is environmental, not bacterial fever)"
                ),
                AppLanguage.TELUGU to listOf(
                    "మత్తుగా ఉన్నప్పుడు బలవంతంగా నీరు తాగించవద్దు",
                    "పారాసిటమాల్ లేదా ఆస్పిరిన్ మాత్రలు వేయవద్దు (ఇది జ్వరం కాదు)"
                ),
                AppLanguage.HINDI to listOf(
                    "बेहोशी या उनींदापन में जबरदस्ती पानी न पिलाएं",
                    "पैरासिटामोल दवा न दें (यह सामान्य बुखार नहीं है)"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 immediately if the person is confused, vomiting, or has lost consciousness.",
                AppLanguage.TELUGU to "రోగి స్పృహ కోల్పోయినా లేదా వాంతులు చేసుకుంటున్నా వెంటనే 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "मरीज के बेहोश होने, भ्रमित होने या उल्टी होने पर तुरंत 108 पर कॉल करें।"
            )
        ),

        // 11. NOSEBLEEDS (EPISTAXIS)
        FirstAidTopic(
            id = "nosebleed",
            category = FirstAidCategory.EVERYDAY_INJURIES,
            priority = FirstAidPriority.MODERATE,
            youtubeVideoId = "NxO5LvgKJm4",
            titles = mapOf(
                AppLanguage.ENGLISH to "Nosebleeds (Epistaxis Proper Technique)",
                AppLanguage.TELUGU to "ముక్కు నుండి రక్తం కారడం (ఎపిస్టాక్సిస్)",
                AppLanguage.HINDI to "नकसीर फूटना (नाक से खून बहना)"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "Forward lean and pinching soft nostrils to arrest nasal bleeding",
                AppLanguage.TELUGU to "ముందుకు వంగి ముక్కును నొక్కిపట్టి రక్తాన్ని ఆపే సరైన పద్ధతి",
                AppLanguage.HINDI to "आगे झुककर नाक दबाने की सही प्राथमिक तकनीक"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Most nosebleeds arise from Kiesselbach's plexus in the anterior nasal septum due to dry air, heat, or trauma. Leaning forward and pinching the soft part of the nose stops 90% of bleeds.",
                AppLanguage.TELUGU to "వేడి లేదా దెబ్బల వల్ల ముక్కులోని సున్నితమైన రక్తనాళాలు పగిలి రక్తం కారుతుంది. ముందుకు వంగి ముక్కును నొక్కి పట్టుకోవడం ద్వారా దీనిని ఆపవచ్చు.",
                AppLanguage.HINDI to "गर्मी या चोट के कारण नाक की नसों से खून बहने लगता है। सिर आगे झुकाकर नाक दबाने से खून तुरंत रुक जाता है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Blood trickling or flowing from one or both nostrils",
                    "Blood draining down the back of the throat"
                ),
                AppLanguage.TELUGU to listOf(
                    "ముక్కు రంధ్రాల నుండి రక్తం కారడం",
                    "రక్తం గొంతులోకి జారడం"
                ),
                AppLanguage.HINDI to listOf(
                    "नाक से लगातार खून टपकना या बहना"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Sit Upright & Lean Forward",
                        AppLanguage.TELUGU to "నిటారుగా కూర్చుని కొద్దిగా ముందుకు వంగండి",
                        AppLanguage.HINDI to "सीधे बैठें और थोड़ा आगे झुकें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Sit up and lean slightly forward. Breathing through mouth prevents blood from flowing down the airway and into the stomach.",
                        AppLanguage.TELUGU to "తల పైకి ఎత్తకుండా కొద్దిగా ముందుకు వంగి నోటి ద్వారా శ్వాస తీసుకోండి.",
                        AppLanguage.HINDI to "गर्दन पीछे न करें, आगे झुकें ताकि खून गले में न जाए और मुंह से सांस लें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Pinch the Soft Part of Nose for 10-15 Mins",
                        AppLanguage.TELUGU to "ముక్కు మెత్తటి భాగాన్ని 10-15 నిమిషాలు గట్టిగా నొక్కిపట్టండి",
                        AppLanguage.HINDI to "नाक के नरम हिस्से को 10-15 मिनट तक दबाकर रखें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Use thumb and index finger to firmly pinch both nostrils shut against the nasal septum. Hold continuously for a full 10-15 minutes without releasing.",
                        AppLanguage.TELUGU to "బొటనవేలు, చూపుడు వేలితో ముక్కు రెండు రంధ్రాలను 10-15 నిమిషాల పాటు విడువకుండా నొక్కి పట్టుకోండి.",
                        AppLanguage.HINDI to "अंगूठे और उंगली से नाक के दोनों नथुनों को 10-15 मिनट तक लगातार दबाकर रखें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Apply Cold Pack to Bridge of Nose",
                        AppLanguage.TELUGU to "ముక్కుపై మంచుగడ్డతో కాపడం పెట్టండి",
                        AppLanguage.HINDI to "नाक की हड्डी पर बर्फ की सिकाई करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Apply an ice pack to the bridge of the nose and back of neck to constrict blood vessels.",
                        AppLanguage.TELUGU to "ముక్కు పైభాగంపై మంచుగడ్డ ఉంచితే రక్తనాళాలు సంకోచించి రక్తం త్వరగా ఆగుతుంది.",
                        AppLanguage.HINDI to "नाक पर बर्फ लगाने से रक्त वाहिकाएं सिकुड़ती हैं और खून बंद होता है।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Spit out any blood that collects in mouth (swallowing blood irritates stomach and induces vomiting)",
                    "Rest quietly for a few hours after bleeding stops"
                ),
                AppLanguage.TELUGU to listOf(
                    "గొంతులోకి వచ్చే రక్తాన్ని మింగకుండా ఉమ్మివేయండి",
                    "రక్తం ఆగిన తర్వాత కొద్దిసేపు విశ్రాంతి తీసుకోండి"
                ),
                AppLanguage.HINDI to listOf(
                    "मुंह में आने वाले खून को थूक दें, निगलें नहीं",
                    "खून रुकने के बाद आराम करें"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT tilt the head backward (causes choking or vomiting from swallowed blood)",
                    "DO NOT blow your nose or pick nose for several hours after bleeding stops",
                    "DO NOT stuff tissues or cotton deep inside nostrils"
                ),
                AppLanguage.TELUGU to listOf(
                    "తలను వెనక్కి వంచవద్దు (రక్తం గొంతులోకి వెళ్లి వాంతులు కావచ్చు)",
                    "ముక్కు లోపల పత్తి లేదా గుడ్డలను బలవంతంగా దూర్చవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "सिर को पीछे की ओर बिल्कुल न झुकाएं",
                    "नाक में रुई या कपड़ा ठूंसने की कोशिश न करें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Seek medical care if nosebleed continues for >20 minutes, follows a heavy head injury, or causes dizziness.",
                AppLanguage.TELUGU to "20 నిమిషాల తర్వాత కూడా రక్తం ఆగకపోయినా లేదా తలకు బలమైన దెబ్బ తగిలినప్పుడు ఆసుపత్రికి వెళ్లండి.",
                AppLanguage.HINDI to "20 मिनट बाद भी खून न रुकने या सिर में गंभीर चोट के बाद नकसीर फूटने पर डॉक्टर को दिखाएं।"
            )
        ),

        // 12. POISONING & CHEMICAL INGESTION
        FirstAidTopic(
            id = "poisoning",
            category = FirstAidCategory.BITES_POISONS,
            priority = FirstAidPriority.CRITICAL,
            youtubeVideoId = "QZJd-x-o4oM",
            titles = mapOf(
                AppLanguage.ENGLISH to "Poisoning & Chemical Ingestion",
                AppLanguage.TELUGU to "విషపదార్థాలు & పురుగుమందులు తాగినప్పుడు",
                AppLanguage.HINDI to "विषाक्तता और जहरीले पदार्थ निगलने पर"
            ),
            subtitles = mapOf(
                AppLanguage.ENGLISH to "National Poison Helpline 1800-116-117 and toxic safety protocols",
                AppLanguage.TELUGU to "జాతీయ విష నియంత్రణ విభాగం 1800-116-117 సూచనలు",
                AppLanguage.HINDI to "राष्ट्रीय विष नियंत्रण हेल्पलाइन 1800-116-117 और सुरक्षा उपाय"
            ),
            overview = mapOf(
                AppLanguage.ENGLISH to "Accidental or intentional ingestion of pesticides, cleaning acids, or poisonous plants requires emergency medical care. Inducing vomiting is dangerous as corrosive chemicals can burn the esophagus twice.",
                AppLanguage.TELUGU to "పురుగుమందులు, యాసిడ్లు లేదా విషపదార్థాలు తాగినప్పుడు వాంతులు చేయించడం అత్యంత ప్రమాదకరం. వెంటనే ఆసుపత్రికి తరలించాలి.",
                AppLanguage.HINDI to "कीटनाशक, तेजाब या विषैली चीजें निगलने पर मरीज को उल्टी कराना खतरनाक हो सकता है। तुरंत अस्पताल ले जाना ही सही उपाय है।"
            ),
            symptoms = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Burns, chemical smell, or redness around mouth and lips",
                    "Excessive salivation, vomiting, abdominal cramps, diarrhea",
                    "Difficulty breathing, pinpoint or dilated pupils, seizures, loss of consciousness"
                ),
                AppLanguage.TELUGU to listOf(
                    "నోటి చుట్టూ రసాయనాల వాసన లేదా కాలిన గుర్తులు",
                    "విపరీతమైన లాలాజలం, కడుపునొప్పి, వాంతులు",
                    "శ్వాస తీసుకోవడంలో ఇబ్బంది, స్పృహ కోల్పోవడం"
                ),
                AppLanguage.HINDI to listOf(
                    "मुंह के आसपास जलन या रासायनिक गंध",
                    "अत्यधिक लार, उल्टी और पेट में तेज दर्द",
                    "सांस में तकलीफ और बेहोशी"
                )
            ),
            steps = listOf(
                FirstAidStep(
                    stepNumber = 1,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Identify the Substance & Call 108 / Poison Helpline",
                        AppLanguage.TELUGU to "పదార్థాన్ని గుర్తించి 108 / 1800-116-117 కి కాల్ చేయండి",
                        AppLanguage.HINDI to "जहर की पहचान करें और 108 पर तुरंत कॉल करें"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Secure the bottle, container, or plant sample to show emergency doctors. Call 108 or National Poison Info Centre (1800-116-117 / 011-26589391).",
                        AppLanguage.TELUGU to "తాsteady తాగిన మందు డబ్బా లేదా బాటిల్‌ను వైద్యులకు చూపించడానికి భద్రపరచండి. వెంటనే 108 కి కాల్ చేయండి.",
                        AppLanguage.HINDI to "जहर की बोतल या डिब्बा डॉक्टरों को दिखाने के लिए साथ रखें और तुरंत 108 पर कॉल करें।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 2,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Rinse Mouth with Water (If Alert)",
                        AppLanguage.TELUGU to "స్పృహలో ఉంటే నోటిని నీటితో కడగండి",
                        AppLanguage.HINDI to "होश में होने पर मुंह को पानी से कुल्ला कराएं"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "Gently rinse their mouth with water to clear residual poison. If on skin or eyes, flush with running water for 15 minutes.",
                        AppLanguage.TELUGU to "నోట్లోని విషపు అవశేషాలను నీటితో కడిగి ఉమ్మివేయించండి.",
                        AppLanguage.HINDI to "मुंह में लगे विषैले पदार्थ को पानी से साफ कराएं।"
                    )
                ),
                FirstAidStep(
                    stepNumber = 3,
                    title = mapOf(
                        AppLanguage.ENGLISH to "Place in Side Recovery Position",
                        AppLanguage.TELUGU to "ప్రక్కకు తిప్పి పడుకోబెట్టండి",
                        AppLanguage.HINDI to "करवट में लिटाएं ताकि उल्टी गले में न अटके"
                    ),
                    instruction = mapOf(
                        AppLanguage.ENGLISH to "If unconscious or drowsy, lay them on their left side so the airway remains clear if they vomit.",
                        AppLanguage.TELUGU to "స్పృహ కోల్పోతే ఎడమ వైపుకు తిప్పి పడుకోబెట్టండి.",
                        AppLanguage.HINDI to "मरीज को बाईं करवट लिटाएं ताकि उल्टी आने पर सांस की नली बंद न हो।"
                    )
                )
            ),
            dos = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Bring the exact chemical bottle, medicine strip, or plant sample to hospital",
                    "Keep patient calm and monitor airway and breathing"
                ),
                AppLanguage.TELUGU to listOf(
                    "విషపు డబ్బా లేదా లేబుల్‌ను ఆసుపత్రికి వెంట తీసుకెళ్లండి"
                ),
                AppLanguage.HINDI to listOf(
                    "दवा या कीटनाशक का डिब्बा अस्पताल साथ ले जाएं"
                )
            ),
            donts = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "DO NOT induce vomiting using salt water, mustard, or fingers (acids cause severe throat burns on way up)",
                    "DO NOT give milk, raw eggs, or charcoal unless explicitly directed by a poison center",
                    "DO NOT give anything by mouth if the person is semi-conscious"
                ),
                AppLanguage.TELUGU to listOf(
                    "ఉప్పునీరు లేదా వేళ్లు పెట్టి బలవంతంగా వాంతి చేయించవద్దు (యాసిడ్లు గొంతును మరింత కాల్చివేస్తాయి)",
                    "పాలు లేదా పచ్చి గుడ్లు తాగించవద్దు"
                ),
                AppLanguage.HINDI to listOf(
                    "नमक का पानी पिलाकर या उंगली डालकर उल्टी कराने की कोशिश न करें",
                    "दूध या कच्चा अंडा पिलाने की गलती न करें"
                )
            ),
            whenToCall108 = mapOf(
                AppLanguage.ENGLISH to "Call 108 immediately for any suspected chemical, pesticide, or overdose ingestion.",
                AppLanguage.TELUGU to "పురుగుమందులు లేదా విషపదార్థాలు తాగినప్పుడు క్షణం ఆలస్యం చేయకుండా 108 కి కాల్ చేయండి.",
                AppLanguage.HINDI to "जहरीली वस्तु निगलने पर बिना देरी तुरंत 108 पर कॉल करें।"
            )
        )
    )

    fun getTopicsByCategory(category: FirstAidCategory): List<FirstAidTopic> {
        return if (category == FirstAidCategory.ALL) {
            firstAidTopics
        } else {
            firstAidTopics.filter { it.category == category }
        }
    }

    fun searchTopics(query: String, language: AppLanguage): List<FirstAidTopic> {
        if (query.isBlank()) return firstAidTopics
        val q = query.trim().lowercase()
        return firstAidTopics.filter { topic ->
            val title = topic.titles[language]?.lowercase() ?: ""
            val subtitle = topic.subtitles[language]?.lowercase() ?: ""
            val overview = topic.overview[language]?.lowercase() ?: ""
            val idMatch = topic.id.contains(q, ignoreCase = true)
            title.contains(q) || subtitle.contains(q) || overview.contains(q) || idMatch
        }
    }
}
