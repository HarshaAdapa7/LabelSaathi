/* LabelSaathi Interactive Web MVP
 * Faithfully ports LabelSectionParser.kt and UiStrings.kt from the native Android repo.
 */
(() => {
  'use strict';

  const LOW_CONFIDENCE_THRESHOLD = 0.65;
  const STORAGE_HISTORY_KEY = 'labelsaathi_mvp_history_v1';
  const STORAGE_PREFS_KEY = 'labelsaathi_mvp_prefs_v1';

  // Exact localized UI copy from UiStrings.kt
  const UI_STRINGS = {
    en: {
      appName: 'LabelSaathi',
      tabScan: 'Scan', tabResult: 'Result', tabHistory: 'History', tabModels: 'Models',
      offlineReady: 'Offline Ready', offlineMode: 'Offline', onlineMode: 'Online',
      alignLabelHint: 'Hold the label flat inside the frame and tap Scan',
      captureLabel: 'Scan Label', pickPhoto: 'Gallery', contrastShort: 'Contrast',
      processingImage: 'Checking photo clarity…', readingText: 'Reading label text…',
      identifyingLanguage: 'Detecting language…', translatingLabel: 'Translating on device…',
      listenButton: 'Listen', stopButton: 'Stop Audio',
      originalTextLabel: 'Original text on label',
      scanAgain: 'Scan Another', confidenceLabel: 'Reading confidence',
      lowConfidenceWarning: 'Some words looked unclear. Please check the original label or scan again in brighter light.',
      medicalDisclaimerTitle: 'Safety Reminder',
      medicalDisclaimerBody: 'LabelSaathi translates visible text only and does not give medical advice. Always verify dosages, allergies, and instructions with a doctor or pharmacist.',
      spokenDisclaimerTe: 'దయచేసి మందుల మోతాదును మీ డాక్టర్ లేదా ఫార్మసిస్ట్ తో నిర్ధారించుకోండి.',
      spokenDisclaimerHi: 'कृपया दवा की खुराक और निर्देशों की पुष्टि अपने डॉक्टर या फार्मासिस्ट से करें।',
      historyTitle: 'Saved Scans', historySubtitle: 'Stored privately on this phone only',
      searchPlaceholder: 'Search medicine, food, or text…',
      filterAll: 'All', filterSaved: 'Saved',
      emptyHistoryTitle: 'No scanned labels yet',
      emptyHistoryBody: 'Point your camera at a medicine strip or food packet to read, translate, and listen offline.',
      clearAll: 'Clear All', deleteConfirmTitle: 'Remove all saved scans?',
      deleteConfirmBody: 'This deletes your local scan history from this browser.',
      cancel: 'Cancel', delete: 'Delete',
      modelsTitle: 'Language Packs', modelsSubtitle: 'Manage offline translation, speech voices, and readability',
      offlinePacksHeader: 'Offline Translation Models', voiceStatusHeader: 'Device Speech Voices (TTS)',
      preferencesHeader: 'Reading & Accessibility', uiLanguageTitle: 'App Display Language',
      speechSpeedTitle: 'Speaking Speed', autoSpeakTitle: 'Speak automatically after scan',
      autoSpeakSubtitle: 'Reads the translated label aloud when ready',
      largeTextTitle: 'Extra-large text', largeTextSubtitle: 'Increases readability across all screens',
      contrastBoostTitle: 'Boost label contrast before reading',
      contrastBoostSubtitle: 'Helpful for shiny strips or faint nutrition tables',
      speakDisclaimerTitle: 'Speak safety reminder',
      speakDisclaimerSubtitle: 'Adds a brief reminder to verify medicine dosages',
      privacyTitle: '100% On-Device & Private',
      privacyBody: 'Scanning, OCR, translation, speech, and scan history all stay on your phone. Internet is used only when you choose to download a language pack.',
      scriptNoteTitle: 'Script Support Note',
      scriptNoteBody: 'English (Latin) and Hindi (Devanagari) labels are recognized offline via ML Kit. Telugu-script OCR is planned as a future Tesseract add-on; English-to-Telugu and Hindi-to-Telugu translation are fully supported offline once packs are downloaded.',
      readyBadge: 'Ready Offline', notDownloadedBadge: 'Not Downloaded',
      downloadBtn: 'Download', removeBtn: 'Remove',
      teluguOcrNotice: 'Telugu printed script detected. ML Kit v2 currently focuses on Latin & Devanagari OCR; results may be partial.',
      sections: {
        title: 'Product Name', warnings: 'Warnings & Caution', dosage: 'Dosage & Usage',
        expiry_storage: 'Expiry & Storage', ingredients: 'Ingredients', nutrition: 'Nutrition Facts', other: 'Additional Text',
      },
      categories: { medicine: 'Medicine', food: 'Food', general: 'General' },
    },
    te: {
      appName: 'LabelSaathi',
      tabScan: 'స్కాన్', tabResult: 'ఫలితం', tabHistory: 'చరిత్ర', tabModels: 'భాషా ప్యాక్‌లు',
      offlineReady: 'ఆఫ్‌లైన్ సిద్ధం', offlineMode: 'ఆఫ్‌లైన్', onlineMode: 'ఆన్‌లైన్',
      alignLabelHint: 'లేబుల్‌ను ఫ్రేమ్‌లో సరిగ్గా ఉంచి స్కాన్ నొక్కండి',
      captureLabel: 'లేబుల్ స్కాన్ చేయండి', pickPhoto: 'గ్యాలరీ', contrastShort: 'స్పష్టత',
      processingImage: 'ఫోటో స్పష్టతను తనిఖీ చేస్తోంది…', readingText: 'లేబుల్ అక్షరాలను చదువుతోంది…',
      identifyingLanguage: 'భాషను గుర్తిస్తోంది…', translatingLabel: 'ఫోన్‌లో అనువాదం చేస్తోంది…',
      listenButton: 'వినండి', stopButton: 'ఆపండి',
      originalTextLabel: 'లేబుల్‌పై అసలు అక్షరాలు',
      scanAgain: 'మరొకటి స్కాన్ చేయండి', confidenceLabel: 'చదివిన ఖచ్చితత్వం',
      lowConfidenceWarning: 'కొన్ని పదాలు స్పష్టంగా లేవు. దయచేసి అసలు లేబుల్‌ను చూసుకోండి లేదా మంచి వెలుతురులో మళ్లీ స్కాన్ చేయండి.',
      medicalDisclaimerTitle: 'భద్రతా సూచన',
      medicalDisclaimerBody: 'LabelSaathi కేవలం లేబుల్‌పై ఉన్న అక్షరాలను అనువదిస్తుంది. మందుల మోతాదు మరియు అలర్జీల గురించి తప్పకుండా డాక్టర్ లేదా ఫార్మసిస్ట్‌ను సంప్రదించండి.',
      spokenDisclaimerTe: 'దయచేసి మందుల మోతాదును మీ డాక్టర్ లేదా ఫార్మసిస్ట్ తో నిర్ధారించుకోండి.',
      spokenDisclaimerHi: 'कृपया दवा की खुराक और निर्देशों की पुष्टि अपने डॉक्टर या फार्मासिस्ट से करें।',
      historyTitle: 'సేవ్ చేసిన స్కాన్‌లు', historySubtitle: 'ఈ ఫోన్‌లో మాత్రమే సురక్షితంగా నిల్వ చేయబడింది',
      searchPlaceholder: 'మందు లేదా ఆహార పేరు వెతకండి…',
      filterAll: 'అన్నీ', filterSaved: 'సేవ్ చేసినవి',
      emptyHistoryTitle: 'ఇంకా స్కాన్‌లు లేవు',
      emptyHistoryBody: 'మందుల ప్యాక్ లేదా ఆహార లేబుల్‌ను స్కాన్ చేసి తెలుగు లేదా హిందీలో వినండి.',
      clearAll: 'అన్నీ తొలగించు', deleteConfirmTitle: 'అన్ని స్కాన్‌లను తొలగించాలా?',
      deleteConfirmBody: 'ఈ బ్రౌజర్‌లోని స్కాన్ చరిత్ర మొత్తం తొలగించబడుతుంది.',
      cancel: 'రద్దు', delete: 'తొలగించు',
      modelsTitle: 'భాషా ప్యాక్‌లు', modelsSubtitle: 'ఆఫ్‌లైన్ అనువాదం, వాయిస్ మరియు స్పష్టత సెట్టింగ్‌లు',
      offlinePacksHeader: 'ఆఫ్‌లైన్ అనువాద మోడల్స్', voiceStatusHeader: 'వాయిస్ (TTS) స్థితి',
      preferencesHeader: 'చదవడం & సౌలభ్యం', uiLanguageTitle: 'యాప్ భాష',
      speechSpeedTitle: 'మాట్లాడే వేగం', autoSpeakTitle: 'స్కాన్ తర్వాత వెంటనే చదవండి',
      autoSpeakSubtitle: 'అనువాదం సిద్ధమైన వెంటనే వినిపిస్తుంది',
      largeTextTitle: 'పెద్ద అక్షరాలు', largeTextSubtitle: 'అన్ని స్క్రీన్‌లపై అక్షరాలు పెద్దగా కనిపిస్తాయి',
      contrastBoostTitle: 'లేబుల్ స్పష్టతను పెంచు',
      contrastBoostSubtitle: 'మెరిసే ప్యాకెట్లపై చదవడానికి సహాయపడుతుంది',
      speakDisclaimerTitle: 'భద్రతా సూచనను వినిపించు',
      speakDisclaimerSubtitle: 'మందుల మోతాదును నిర్ధారించుకోమని గుర్తు చేస్తుంది',
      privacyTitle: '100% ఫోన్‌లోనే & సురక్షితం',
      privacyBody: 'స్కానింగ్, OCR, అనువాదం, వాయిస్ మరియు చరిత్ర మొత్తం మీ ఫోన్‌లోనే జరుగుతాయి. డేటా బయటకు వెళ్లదు.',
      scriptNoteTitle: 'లిపి మద్దతు సమాచారం',
      scriptNoteBody: 'ఇంగ్లీష్ మరియు హిందీ లేబుళ్లను ఆఫ్‌లైన్‌లో చదవగలదు. ఇంగ్లీష్ నుండి తెలుగు మరియు హిందీ నుండి తెలుగు అనువాదం ఆఫ్‌లైన్‌లో అందుబాటులో ఉంది.',
      readyBadge: 'ఆఫ్‌లైన్ సిద్ధం', notDownloadedBadge: 'డౌన్‌లోడ్ కాలేదు',
      downloadBtn: 'డౌన్‌లోడ్', removeBtn: 'తొలగించు',
      teluguOcrNotice: 'తెలుగు అక్షరాలు కనిపించాయి. ప్రస్తుతం ML Kit v2 ఇంగ్లీష్ & హిందీ అక్షరాలకే ప్రాధాన్యత ఇస్తుంది.',
      sections: {
        title: 'వస్తువు పేరు', warnings: 'హెచ్చరికలు & జాగ్రత్తలు', dosage: 'మోతాదు & వాడే విధానం',
        expiry_storage: 'గడువు & నిల్వ', ingredients: 'పదార్థాలు', nutrition: 'పోషక విలువలు', other: 'ఇతర సమాచారం',
      },
      categories: { medicine: 'మందులు', food: 'ఆహారం', general: 'సాధారణం' },
    },
    hi: {
      appName: 'LabelSaathi',
      tabScan: 'स्कैन', tabResult: 'परिणाम', tabHistory: 'इतिहास', tabModels: 'भाषा पैक',
      offlineReady: 'ऑफ़लाइन तैयार', offlineMode: 'ऑफ़लाइन', onlineMode: 'ऑनलाइन',
      alignLabelHint: 'लेबल को फ्रेम के अंदर सीधा रखें और स्कैन दबाएं',
      captureLabel: 'लेबल स्कैन करें', pickPhoto: 'गैलरी', contrastShort: 'कंट्रास्ट',
      processingImage: 'फोटो की स्पष्टता जांच रहे हैं…', readingText: 'लेबल का टेक्स्ट पढ़ रहे हैं…',
      identifyingLanguage: 'भाषा पहचान रहे हैं…', translatingLabel: 'फ़ोन पर अनुवाद हो रहा है…',
      listenButton: 'सुनें', stopButton: 'रोकें',
      originalTextLabel: 'लेबल पर मूल टेक्स्ट',
      scanAgain: 'नया स्कैन', confidenceLabel: 'पढ़ने की स्पष्टता',
      lowConfidenceWarning: 'कुछ शब्द साफ नहीं दिखे। कृपया मूल लेबल जांचें या बेहतर रोशनी में दोबारा स्कैन करें।',
      medicalDisclaimerTitle: 'सुरक्षा सूचना',
      medicalDisclaimerBody: 'LabelSaathi केवल लेबल पर लिखा टेक्स्ट अनुवाद करता है। खुराक और एलर्जी के लिए हमेशा डॉक्टर या फार्मासिस्ट से सलाह लें।',
      spokenDisclaimerTe: 'దయచేసి మందుల మోతాదును మీ డాక్టర్ లేదా ఫార్మసిస్ట్ తో నిర్ధారించుకోండి.',
      spokenDisclaimerHi: 'कृपया दवा की खुराक और निर्देशों की पुष्टि अपने डॉक्टर या फार्मासिस्ट से करें।',
      historyTitle: 'सेव किए गए स्कैन', historySubtitle: 'केवल आपके फ़ोन में निजी रूप से सुरक्षित',
      searchPlaceholder: 'दवा, भोजन या टेक्स्ट खोजें…',
      filterAll: 'सभी', filterSaved: 'सेव किए',
      emptyHistoryTitle: 'अभी कोई स्कैन नहीं',
      emptyHistoryBody: 'किसी दवा या खाने के पैकेट को स्कैन करके अपनी भाषा में पढ़ें और सुनें।',
      clearAll: 'सभी हटाएं', deleteConfirmTitle: 'सभी सेव स्कैन हटाएं?',
      deleteConfirmBody: 'यह इस ब्राउज़र से आपका स्थानीय स्कैन इतिहास हटा देगा।',
      cancel: 'रद्द करें', delete: 'हटाएं',
      modelsTitle: 'भाषा पैक', modelsSubtitle: 'ऑफ़लाइन अनुवाद, आवाज़ और पढ़ने की सुविधा',
      offlinePacksHeader: 'ऑफ़लाइन अनुवाद मॉडल', voiceStatusHeader: 'फ़ोन की आवाज़ें (TTS)',
      preferencesHeader: 'पढ़ने और सुविधा सेटिंग्स', uiLanguageTitle: 'ऐप की भाषा',
      speechSpeedTitle: 'बोलने की गति', autoSpeakTitle: 'स्कैन के बाद अपने आप पढ़ें',
      autoSpeakSubtitle: 'अनुवाद तैयार होते ही बोलकर सुनाएगा',
      largeTextTitle: 'बड़े अक्षर', largeTextSubtitle: 'सभी स्क्रीन पर अक्षर बड़े दिखते हैं',
      contrastBoostTitle: 'लेबल कंट्रास्ट बढ़ाएं',
      contrastBoostSubtitle: 'चमकदार पैकेट या हल्के टेक्स्ट के लिए उपयोगी',
      speakDisclaimerTitle: 'सुरक्षा सूचना बोलकर सुनाएं',
      speakDisclaimerSubtitle: 'दवा की खुराक जांचने की याद दिलाता है',
      privacyTitle: '100% फ़ोन पर और निजी',
      privacyBody: 'स्कैनिंग, OCR, अनुवाद, आवाज़ और इतिहास सब आपके फ़ोन में ही रहते हैं।',
      scriptNoteTitle: 'लिपि समर्थन नोट',
      scriptNoteBody: 'अंग्रेजी और हिंदी लेबल ऑफ़लाइन पढ़े जाते हैं। पैक डाउनलोड होने के बाद ऑफ़लाइन अनुवाद काम करता है।',
      readyBadge: 'ऑफ़लाइन तैयार', notDownloadedBadge: 'डाउनलोड नहीं',
      downloadBtn: 'डाउनलोड', removeBtn: 'हटाएं',
      teluguOcrNotice: 'तेलुगु लिपि दिखी। ML Kit v2 मुख्य रूप से अंग्रेजी और हिंदी लिपि पढ़ता है।',
      sections: {
        title: 'उत्पाद का नाम', warnings: 'चेतावनी और सावधानी', dosage: 'खुराक और उपयोग',
        expiry_storage: 'समाप्ति और भंडारण', ingredients: 'सामग्री', nutrition: 'पोषण जानकारी', other: 'अन्य जानकारी',
      },
      categories: { medicine: 'दवा', food: 'भोजन', general: 'सामान्य' },
    },
  };

  // Exact port of LabelSectionParser.kt
  const SECTION_PRIORITY = {
    title: 0, warnings: 1, dosage: 2, expiry_storage: 3, ingredients: 4, nutrition: 5, other: 6,
  };
  const explicitHeaderPrefixes = [
    'warning', 'caution', 'danger', 'alert', 'precaution',
    'dosage', 'dose:', 'directions', 'how to use', 'usage:',
    'expiry', 'exp:', 'exp.', 'best before', 'use by', 'mfg:', 'mfd:',
    'ingredients', 'composition', 'nutrition', 'nutritional',
    'चेतावनी', 'सावधानी', 'खुराक', 'उपयोग', 'सामग्री', 'पोषण',
  ];
  const warningKeywords = [
    'warning', 'caution', 'keep out of reach', 'do not exceed', 'avoid',
    'danger', 'alert', 'allergy', 'allergen', 'contains', 'may cause',
    'consult', 'physician', 'doctor', 'side effect', 'overdose', 'not recommended',
    'for external use', 'pregnancy', 'pregnant', 'children', 'contraindication',
    'precaution', 'चेतावनी', 'सावधानी', 'बच्चों की पहुंच', 'डॉक्टर',
  ];
  const dosageKeywords = [
    'dosage', 'dose', 'direction', 'how to use', 'take ', 'tablet', 'capsule',
    'syrup', 'ml ', 'mg ', 'twice', 'once daily', 'thrice', 'after food',
    'before food', 'before meal', 'after meal', 'shake well', 'apply',
    'recommended usage', 'serving suggestion', 'usage', 'adults', ' खुराक',
    'उपयोग', 'सेवन', 'खाने के बाद', 'भोजन से पहले',
  ];
  const expiryStorageKeywords = [
    'exp', 'expiry', 'best before', 'use by', 'mfg', 'mfd', 'manufactured',
    'batch', 'lot', 'mrp', 'store in', 'cool', 'dry place', 'protect from light',
    'refrigerate', 'temperature', 'away from sunlight', 'tightly closed',
    'समाप्ति', 'निर्माण', 'ब्याच', 'ठंडी', 'सूखी जगह',
  ];
  const ingredientKeywords = [
    'ingredient', 'composition', 'each tablet contains', 'each film coated',
    'each 5ml contains', 'active ingredient', 'excipient', 'contains added',
    'artificial', 'flavour', 'flavor', 'preservative', 'colour', 'color',
    'सामग्री', 'घटक', 'मिश्रण',
  ];
  const nutritionKeywords = [
    'nutrition', 'nutritional', 'energy', 'kcal', 'calorie', 'protein',
    'carbohydrate', 'sugar', 'total fat', 'saturated', 'trans fat',
    'sodium', 'cholesterol', 'fiber', 'fibre', 'vitamin', 'calcium', 'iron',
    'per 100g', 'per serving', 'serving size', 'पोषण', 'ऊर्जा', 'प्रोटीन',
  ];
  const medicineIndicators = [
    'mg', 'tablet', 'capsule', 'syrup', 'dosage', 'dose', 'prescription',
    'rx', 'pharmacist', 'physician', 'paracetamol', 'ibuprofen', 'amoxicillin',
    'antibiotic', 'suspension', 'ointment', 'drops', 'ip ', 'bp ', 'usp',
    'manufactured by', 'schedule h', 'external use', 'दवा', 'गोली', 'कैप्सूल', 'खुराक',
  ];
  const foodIndicators = [
    'nutrition', 'kcal', 'calorie', 'protein', 'carbohydrate', 'sugar',
    'ingredients', 'veg', 'non-veg', 'fssai', 'best before', 'serving size',
    'total fat', 'sodium', 'snack', 'biscuit', 'flour', 'oil', 'spices',
    'gluten', 'dairy', 'milk', 'पोषण', 'सामग्री', 'खाद्य',
  ];

  function classifyLine(lower) {
    if (['warning', 'caution', 'danger', 'alert', 'precaution', 'चेतावनी', 'सावधानी'].some((k) => lower.startsWith(k))) return 'warnings';
    if (['dosage', 'dose:', 'directions', 'how to use', 'usage:', 'खुराक', 'उपयोग'].some((k) => lower.startsWith(k))) return 'dosage';
    if (['expiry', 'exp:', 'exp.', 'best before', 'use by', 'mfg:', 'mfd:', 'समाप्ति'].some((k) => lower.startsWith(k))) return 'expiry_storage';
    if (['ingredients', 'ingredient:', 'composition', 'सामग्री'].some((k) => lower.startsWith(k))) return 'ingredients';
    if (['nutrition', 'nutritional', 'पोषण'].some((k) => lower.startsWith(k))) return 'nutrition';

    if (warningKeywords.some((k) => lower.includes(k))) return 'warnings';
    if (dosageKeywords.some((k) => lower.includes(k))) return 'dosage';
    if (expiryStorageKeywords.some((k) => lower.includes(k))) return 'expiry_storage';
    if (ingredientKeywords.some((k) => lower.includes(k))) return 'ingredients';
    if (nutritionKeywords.some((k) => lower.includes(k))) return 'nutrition';
    return null;
  }

  function parseLabelSections(lines) {
    const cleaned = lines
      .map((l) => ({ ...l, text: l.text.trim() }))
      .filter((l) => l.text.length > 0);
    if (!cleaned.length) return [];

    const grouped = new Map();
    let active = null;

    cleaned.forEach((line, index) => {
      const lower = line.text.toLowerCase();
      const matched = classifyLine(lower);
      const startsExplicit = explicitHeaderPrefixes.some((p) => lower.startsWith(p));
      let target;
      if (index === 0 && line.text.length <= 64 && !startsExplicit) {
        target = 'title';
      } else if (matched) {
        active = matched;
        target = matched;
      } else if (active && active !== 'title') {
        target = active;
      } else {
        target = 'other';
      }
      if (!grouped.has(target)) grouped.set(target, []);
      grouped.get(target).push(line);
    });

    return Array.from(grouped.entries())
      .sort(([a], [b]) => SECTION_PRIORITY[a] - SECTION_PRIORITY[b])
      .map(([type, sectionLines]) => {
        const text = sectionLines.map((l) => l.text).join('\n');
        const avg = sectionLines.reduce((sum, l) => sum + l.confidence, 0) / sectionLines.length;
        return {
          type,
          originalText: text,
          averageConfidence: avg,
          isLowConfidence: avg < LOW_CONFIDENCE_THRESHOLD,
        };
      });
  }

  function detectCategory(fullText) {
    const lower = fullText.toLowerCase();
    const medScore = medicineIndicators.filter((k) => lower.includes(k)).length;
    const foodScore = foodIndicators.filter((k) => lower.includes(k)).length;
    if (medScore >= 2 && medScore >= foodScore) return 'medicine';
    if (foodScore >= 2) return 'food';
    if (medScore === 1 && foodScore === 0) return 'medicine';
    if (foodScore === 1 && medScore === 0) return 'food';
    return 'general';
  }

  function containsTeluguScript(text) {
    return /[\u0C00-\u0C7F]/.test(text);
  }

  // Realistic sample labels with human-checked Telugu & Hindi translations
  const SAMPLES = [
    {
      id: 'paracetamol',
      shortTitle: 'Paracetamol 500mg',
      subtitle: 'Medicine · EN → TE/HI',
      lines: [
        { text: 'Paracetamol Tablets IP 500mg', confidence: 0.94 },
        { text: 'Dosage: Take 1 tablet twice daily after food', confidence: 0.91 },
        { text: 'Warning: Keep out of reach of children', confidence: 0.88 },
        { text: 'Do not exceed stated dose', confidence: 0.86 },
        { text: 'Expiry: 11/2028 Store in a cool dry place', confidence: 0.92 },
        { text: 'Composition: Each tablet contains Paracetamol 500mg', confidence: 0.90 },
      ],
      translations: {
        te: {
          title: 'పారాసిటమాల్ టాబ్లెట్స్ IP 500mg',
          warnings: 'హెచ్చరిక: పిల్లలకు అందకుండా ఉంచండి.\nసూచించిన మోతాదు కంటే ఎక్కువ తీసుకోకండి.',
          dosage: 'మోతాదు: భోజనం తర్వాత రోజుకు రెండుసార్లు 1 టాబ్లెట్ తీసుకోండి.',
          expiry_storage: 'గడువు: 11/2028. చల్లని, పొడి ప్రదేశంలో నిల్వ చేయండి.',
          ingredients: 'కూర్పు: ప్రతి టాబ్లెట్‌లో పారాసిటమాల్ 500mg ఉంటుంది.',
        },
        hi: {
          title: 'पैरासिटामोल टैबलेट्स IP 500mg',
          warnings: 'चेतावनी: बच्चों की पहुंच से दूर रखें।\nनिर्धारित खुराक से अधिक न लें।',
          dosage: 'खुराक: भोजन के बाद दिन में दो बार 1 गोली लें।',
          expiry_storage: 'समाप्ति: 11/2028। ठंडी और सूखी जगह पर रखें।',
          ingredients: 'संरचना: प्रत्येक गोली में पैरासिटामोल 500mg है।',
        },
      },
    },
    {
      id: 'biscuit',
      shortTitle: 'Wheat Biscuits',
      subtitle: 'Food · Nutrition Facts',
      lines: [
        { text: 'Whole Wheat Digestive Biscuits', confidence: 0.95 },
        { text: 'Ingredients: Whole wheat flour, sugar, edible vegetable oil, milk solids', confidence: 0.90 },
        { text: 'Warning: Contains wheat and milk allergens', confidence: 0.89 },
        { text: 'Nutrition Facts (per 100g): Energy 460 kcal, Protein 7.5g, Sugar 18g, Sodium 320mg', confidence: 0.91 },
        { text: 'Best before: 06/2027 Store in an airtight container', confidence: 0.93 },
      ],
      translations: {
        te: {
          title: 'హోల్ వీట్ డైజెస్టివ్ బిస్కెట్లు',
          warnings: 'హెచ్చరిక: ఇందులో గోధుమ మరియు పాల అలర్జెన్‌లు ఉన్నాయి.',
          expiry_storage: 'ఉత్తమ వినియోగ గడువు: 06/2027. గాలి చొరబడని డబ్బాలో నిల్వ చేయండి.',
          ingredients: 'పదార్థాలు: గోధుమ పిండి, చక్కెర, తినదగిన వంట నూనె, పాల పదార్థాలు.',
          nutrition: 'పోషక విలువలు (100g కి): శక్తి 460 kcal, ప్రోటీన్ 7.5g, చక్కెర 18g, సోడియం 320mg.',
        },
        hi: {
          title: 'होल व्हीट डाइजेस्टिव बिस्कुट',
          warnings: 'चेतावनी: इसमें गेहूं और दूध के एलर्जेन मौजूद हैं।',
          expiry_storage: 'उपयोग की सर्वोत्तम तिथि: 06/2027। एयरटाइट डिब्बे में रखें।',
          ingredients: 'सामग्री: साबुत गेहूं का आटा, चीनी, वनस्पति तेल, दूध के ठोस पदार्थ।',
          nutrition: 'पोषण जानकारी (प्रति 100g): ऊर्जा 460 kcal, प्रोटीन 7.5g, चीनी 18g, सोडियम 320mg।',
        },
      },
    },
    {
      id: 'glare_syrup',
      shortTitle: 'Blurry Syrup Label',
      subtitle: 'Low-Confidence Demo',
      lines: [
        { text: 'Herbal Cough Syrup 100ml', confidence: 0.78 },
        { text: 'Dosage: Take 2* ml thrice daily after meal', confidence: 0.42 },
        { text: 'Warning: Consult doctor before use in children', confidence: 0.58 },
        { text: 'Expiry: 03/2027 Shake well before use', confidence: 0.82 },
      ],
      translations: {
        te: {
          title: 'హెర్బల్ దగ్గు సిరప్ 100ml',
          warnings: 'హెచ్చరిక: పిల్లలకు వాడే ముందు డాక్టర్‌ను సంప్రదించండి.',
          dosage: 'మోతాదు: భోజనం తర్వాత రోజుకు మూడుసార్లు 2* ml తీసుకోండి (అస్పష్టం — లేబుల్‌ను మళ్లీ చూడండి).',
          expiry_storage: 'గడువు: 03/2027. వాడే ముందు బాగా కులకండి.',
        },
        hi: {
          title: 'हर्बल कफ सिरप 100ml',
          warnings: 'चेतावनी: बच्चों में उपयोग से पहले डॉक्टर से सलाह लें।',
          dosage: 'खुराक: भोजन के बाद दिन में तीन बार 2* ml लें (अस्पष्ट — लेबल दोबारा जांचें)।',
          expiry_storage: 'समाप्ति: 03/2027। उपयोग से पहले अच्छी तरह हिलाएं।',
        },
      },
    },
    {
      id: 'hindi_label',
      shortTitle: 'Hindi OTC Strip',
      subtitle: 'Devanagari → TE/HI',
      lines: [
        { text: 'दर्द निवारक बाम 25g', confidence: 0.90 },
        { text: 'उपयोग: प्रभावित जगह पर हल्के हाथों से लगाएं', confidence: 0.87 },
        { text: 'सावधानी: बच्चों की पहुंच से दूर रखें। केवल बाहरी उपयोग', confidence: 0.89 },
        { text: 'समाप्ति: 09/2028 ठंडी सूखी जगह पर रखें', confidence: 0.92 },
      ],
      translations: {
        te: {
          title: 'నొప్పి నివారణ బామ్ 25g',
          warnings: 'జాగ్రత్త: పిల్లలకు అందకుండా ఉంచండి. బాహ్య వినియోగానికి మాత్రమే.',
          dosage: 'వాడే విధానం: ప్రభావిత భాగంలో మెల్లగా రాసుకోండి.',
          expiry_storage: 'గడువు: 09/2028. చల్లని, పొడి ప్రదేశంలో నిల్వ చేయండి.',
        },
        hi: {
          title: 'दर्द निवारक बाम 25g',
          warnings: 'सावधानी: बच्चों की पहुंच से दूर रखें। केवल बाहरी उपयोग।',
          dosage: 'उपयोग: प्रभावित जगह पर हल्के हाथों से लगाएं।',
          expiry_storage: 'समाप्ति: 09/2028। ठंडी सूखी जगह पर रखें।',
        },
      },
    },
  ];

  // App state
  const state = {
    uiLang: 'en',
    targetLang: 'te',
    isOnline: false,
    darkMode: false,
    selectedSampleId: SAMPLES[0].id,
    activeScreen: 'scan',
    currentScan: null,
    historyFilter: 'all',
    searchQuery: '',
    isSpeaking: false,
    slideIndex: 0,
    packs: { en: true, te: true, hi: true },
    prefs: {
      speed: 0.78,
      autoSpeak: false,
      largeText: false,
      contrastBoost: true,
      speakDisclaimer: true,
    },
    history: [],
  };

  function loadStorage() {
    try {
      const savedPrefs = JSON.parse(localStorage.getItem(STORAGE_PREFS_KEY) || 'null');
      if (savedPrefs) Object.assign(state.prefs, savedPrefs);
      const savedHistory = JSON.parse(localStorage.getItem(STORAGE_HISTORY_KEY) || 'null');
      if (Array.isArray(savedHistory)) state.history = savedHistory;
    } catch (_) {
      // ignore storage issues
    }
    if (!state.history.length) {
      // Seed one sample entry so History looks useful immediately
      state.history.push(buildScanRecord(SAMPLES[0], 'te', false, true));
    }
  }

  function saveStorage() {
    try {
      localStorage.setItem(STORAGE_PREFS_KEY, JSON.stringify(state.prefs));
      localStorage.setItem(STORAGE_HISTORY_KEY, JSON.stringify(state.history.slice(0, 40)));
    } catch (_) {}
  }

  function buildScanRecord(sample, targetLang, isCustom, isBookmarked = false) {
    const fullText = sample.lines.map((l) => l.text).join('\n');
    const sections = parseLabelSections(sample.lines).map((sec) => ({
      ...sec,
      translatedText: isCustom
        ? sec.originalText
        : (sample.translations[targetLang]?.[sec.type] || sec.originalText),
    }));
    const avgConfidence = sections.length
      ? sample.lines.reduce((s, l) => s + l.confidence, 0) / sample.lines.length
      : 1;
    const titleSec = sections.find((s) => s.type === 'title') || sections[0];
    return {
      id: Date.now() + Math.floor(Math.random() * 1000),
      title: titleSec ? titleSec.originalText.split('\n')[0].slice(0, 52) : 'Scanned Label',
      originalText: fullText,
      targetLanguageCode: targetLang,
      category: detectCategory(fullText),
      sections,
      averageConfidence: avgConfidence,
      isLowConfidence: sections.some((s) => s.isLowConfidence) || avgConfidence < LOW_CONFIDENCE_THRESHOLD,
      isBookmarked,
      isCustom,
      hasTelugu: containsTeluguScript(fullText),
      timestampMs: Date.now(),
    };
  }

  // DOM helper
  const $ = (id) => document.getElementById(id);

  function renderClock() {
    const now = new Date();
    $('statusTime').textContent = now.toTimeString().slice(0, 5);
  }

  function applyLocalization() {
    const s = UI_STRINGS[state.uiLang];
    $('appNameText').textContent = s.appName;
    $('navScanLabel').textContent = s.tabScan;
    $('navResultLabel').textContent = s.tabResult;
    $('navHistoryLabel').textContent = s.tabHistory;
    $('navModelsLabel').textContent = s.tabModels;
    $('networkBadge').textContent = state.isOnline ? s.onlineMode : s.offlineReady;
    $('connectivityLabel').textContent = state.isOnline ? s.onlineMode : s.offlineMode;
    $('connectivityToggle').classList.toggle('online', state.isOnline);
    $('alignLabelHint').textContent = s.alignLabelHint;
    $('captureLabelText').textContent = s.captureLabel;
    $('pickPhotoLabel').textContent = s.pickPhoto;
    $('contrastLabel').textContent = s.contrastShort;
    $('confidenceLabelText').textContent = s.confidenceLabel;
    $('lowConfidenceText').textContent = s.lowConfidenceWarning;
    $('medicalDisclaimerTitle').textContent = s.medicalDisclaimerTitle;
    $('medicalDisclaimerBody').textContent = s.medicalDisclaimerBody;
    $('scanAgainBtn').textContent = s.scanAgain;
    $('teluguOcrNoticeText').textContent = s.teluguOcrNotice;
    $('historyTitle').textContent = s.historyTitle;
    $('historySubtitle').textContent = s.historySubtitle;
    $('historySearch').placeholder = s.searchPlaceholder;
    $('filterAllBtn').textContent = s.filterAll;
    $('filterSavedBtn').textContent = s.filterSaved;
    $('clearHistoryBtn').textContent = s.clearAll;
    $('deleteConfirmTitle').textContent = s.deleteConfirmTitle;
    $('deleteConfirmBody').textContent = s.deleteConfirmBody;
    $('modalCancelBtn').textContent = s.cancel;
    $('modalConfirmBtn').textContent = s.delete;
    $('modelsTitle').textContent = s.modelsTitle;
    $('modelsSubtitle').textContent = s.modelsSubtitle;
    $('offlinePacksHeader').textContent = s.offlinePacksHeader;
    $('voiceStatusHeader').textContent = s.voiceStatusHeader;
    $('preferencesHeader').textContent = s.preferencesHeader;
    $('uiLanguageTitle').textContent = s.uiLanguageTitle;
    $('speechSpeedTitle').textContent = s.speechSpeedTitle;
    $('autoSpeakTitle').textContent = s.autoSpeakTitle;
    $('autoSpeakSubtitle').textContent = s.autoSpeakSubtitle;
    $('largeTextTitle').textContent = s.largeTextTitle;
    $('largeTextSubtitle').textContent = s.largeTextSubtitle;
    $('contrastBoostTitle').textContent = s.contrastBoostTitle;
    $('contrastBoostSubtitle').textContent = s.contrastBoostSubtitle;
    $('speakDisclaimerTitle').textContent = s.speakDisclaimerTitle;
    $('speakDisclaimerSubtitle').textContent = s.speakDisclaimerSubtitle;
    $('privacyTitle').textContent = s.privacyTitle;
    $('privacyBody').textContent = s.privacyBody;
    $('scriptNoteTitle').textContent = s.scriptNoteTitle;
    $('scriptNoteBody').textContent = s.scriptNoteBody;
    $('uiLangSelect').value = state.uiLang;

    document.querySelectorAll('[data-ui-lang]').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.uiLang === state.uiLang);
    });
    document.querySelectorAll('[data-target-lang]').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.targetLang === state.targetLang);
    });

    document.body.dataset.largeText = String(state.prefs.largeText);
    document.body.dataset.theme = state.darkMode ? 'dark' : 'light';
    $('themeToggle').textContent = state.darkMode ? '☀️' : '🌙';
    $('viewfinder').classList.toggle('contrast-boost', state.prefs.contrastBoost);
    $('contrastToggle').classList.toggle('active', state.prefs.contrastBoost);
    $('autoSpeakToggle').checked = state.prefs.autoSpeak;
    $('largeTextToggle').checked = state.prefs.largeText;
    $('contrastBoostSettingToggle').checked = state.prefs.contrastBoost;
    $('speakDisclaimerToggle').checked = state.prefs.speakDisclaimer;

    document.querySelectorAll('#speedSelector button').forEach((btn) => {
      btn.classList.toggle('active', Number(btn.dataset.speed) === state.prefs.speed);
    });

    renderSampleChips();
    renderResult();
    renderHistory();
    renderPacks();
    renderTtsStatus();
  }

  function switchScreen(screen) {
    state.activeScreen = screen;
    document.querySelectorAll('.app-screen').forEach((el) => {
      el.classList.toggle('active', el.id === `screen-${screen}`);
    });
    document.querySelectorAll('.nav-tab').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.screen === screen);
    });
    if (screen !== 'result') stopSpeech();
    if (screen === 'result') renderResult();
    if (screen === 'history') renderHistory();
    if (screen === 'models') {
      renderPacks();
      renderTtsStatus();
    }
  }

  function renderSampleChips() {
    const host = $('sampleChips');
    host.innerHTML = '';
    SAMPLES.forEach((sample) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `sample-chip${sample.id === state.selectedSampleId ? ' active' : ''}`;
      btn.innerHTML = `<strong>${escapeHtml(sample.shortTitle)}</strong><small>${escapeHtml(sample.subtitle)}</small>`;
      btn.addEventListener('click', () => {
        state.selectedSampleId = sample.id;
        $('uploadedPreview').hidden = true;
        $('qualityBanner').hidden = true;
        $('vfSamplePreview').hidden = false;
        $('vfPreviewTitle').textContent = sample.lines[0].text;
        $('vfPreviewText').textContent = sample.lines.slice(1, 3).map((l) => l.text).join(' · ');
        renderSampleChips();
      });
      host.appendChild(btn);
    });
  }

  async function runScanPipeline(sample, isCustom = false) {
    stopSpeech();
    const s = UI_STRINGS[state.uiLang];
    const laser = $('scanLaser');
    const status = $('pipelineStatus');
    const phaseText = $('pipelinePhaseText');
    const captureBtn = $('captureBtn');

    if (!state.packs[state.targetLang] && !isCustom) {
      $('qualityBanner').hidden = false;
      $('qualityBanner').textContent = `⚠ Offline ${state.targetLang === 'te' ? 'Telugu' : 'Hindi'} pack is removed. Re-download it in Models tab to translate.`;
      return;
    }

    captureBtn.disabled = true;
    laser.hidden = false;
    status.hidden = false;
    const steps = [s.processingImage, s.readingText, s.identifyingLanguage, s.translatingLabel];
    for (const label of steps) {
      phaseText.textContent = label;
      await new Promise((r) => setTimeout(r, 240));
    }

    laser.hidden = true;
    status.hidden = true;
    captureBtn.disabled = false;

    const record = buildScanRecord(sample, state.targetLang, isCustom, false);
    state.currentScan = record;
    state.history.unshift(record);
    saveStorage();
    switchScreen('result');

    if (state.prefs.autoSpeak) {
      speakCurrentResult();
    }
  }

  function renderResult() {
    const s = UI_STRINGS[state.uiLang];
    const record = state.currentScan || state.history[0];
    if (!record) return;
    state.currentScan = record;

    $('resultCategoryBadge').textContent = s.categories[record.category] || s.categories.general;
    $('resultTitle').textContent = record.title;
    $('resultBookmarkBtn').textContent = record.isBookmarked ? '★' : '☆';
    $('resultBookmarkBtn').classList.toggle('saved', record.isBookmarked);

    const pct = Math.round(record.averageConfidence * 100);
    $('confidenceValue').textContent = `${pct}%`;
    $('confidenceFill').style.width = `${pct}%`;
    $('confidenceFill').parentElement.classList.toggle('low', record.isLowConfidence);

    $('lowConfidenceBanner').hidden = !record.isLowConfidence;
    $('customNoteBanner').hidden = !record.isCustom;
    $('teluguOcrBanner').hidden = !record.hasTelugu;

    const langNative = record.targetLanguageCode === 'te' ? 'తెలుగు' : 'हिन्दी';
    $('listenBtnLabel').textContent = state.isSpeaking ? s.stopButton : `${s.listenButton} (${langNative})`;
    $('listenBtn').classList.toggle('speaking', state.isSpeaking);

    const list = $('sectionsList');
    list.innerHTML = '';
    record.sections.forEach((sec) => {
      const card = document.createElement('div');
      card.className = `section-card type-${sec.type}`;
      const secPct = Math.round(sec.averageConfidence * 100);
      const showOriginal = sec.translatedText !== sec.originalText;
      card.innerHTML = `
        <div class="section-card-head">
          <strong>${escapeHtml(s.sections[sec.type] || sec.type)}</strong>
          <span class="conf-chip">${secPct}%${sec.isLowConfidence ? ' ⚠' : ''}</span>
        </div>
        <p class="translated-line">${escapeHtml(sec.translatedText)}</p>
        ${showOriginal ? `<p class="original-line">${escapeHtml(sec.originalText)}</p>` : ''}
      `;
      list.appendChild(card);
    });
  }

  function renderHistory() {
    const s = UI_STRINGS[state.uiLang];
    const q = state.searchQuery.trim().toLowerCase();
    const filtered = state.history.filter((item) => {
      if (state.historyFilter === 'saved' && !item.isBookmarked) return false;
      if (!q) return true;
      return item.title.toLowerCase().includes(q) || item.originalText.toLowerCase().includes(q);
    });

    const host = $('historyList');
    host.innerHTML = '';
    if (!filtered.length) {
      host.innerHTML = `<div class="empty-state"><strong>${escapeHtml(s.emptyHistoryTitle)}</strong><p class="muted-sm">${escapeHtml(s.emptyHistoryBody)}</p></div>`;
      return;
    }

    filtered.forEach((item) => {
      const card = document.createElement('div');
      card.className = 'history-card';
      const timeStr = new Date(item.timestampMs).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      card.innerHTML = `
        <div class="history-card-top">
          <strong>${escapeHtml(item.title)}</strong>
          <span>${item.isBookmarked ? '★' : '☆'}</span>
        </div>
        <p>${escapeHtml(s.categories[item.category])} · ${item.targetLanguageCode.toUpperCase()} · ${Math.round(item.averageConfidence * 100)}% · ${timeStr}</p>
      `;
      card.addEventListener('click', () => {
        state.currentScan = item;
        switchScreen('result');
      });
      host.appendChild(card);
    });
  }

  function renderPacks() {
    const s = UI_STRINGS[state.uiLang];
    const meta = [
      { code: 'en', name: 'English', native: 'English', size: '30 MB' },
      { code: 'te', name: 'Telugu', native: 'తెలుగు', size: '32 MB' },
      { code: 'hi', name: 'Hindi', native: 'हिन्दी', size: '30 MB' },
    ];
    const host = $('packsList');
    host.innerHTML = '';
    meta.forEach((m) => {
      const ready = state.packs[m.code];
      const div = document.createElement('div');
      div.className = 'pack-card';
      div.innerHTML = `
        <div>
          <strong>${m.name} (${m.native})</strong>
          <small>~${m.size} · <span class="${ready ? 'badge-ready' : 'badge-missing'}">${ready ? s.readyBadge : s.notDownloadedBadge}</span></small>
        </div>
        <button type="button" class="btn-mini-secondary" data-pack="${m.code}">${ready ? s.removeBtn : s.downloadBtn}</button>
      `;
      div.querySelector('button').addEventListener('click', () => {
        state.packs[m.code] = !state.packs[m.code];
        renderPacks();
      });
      host.appendChild(div);
    });
  }

  function renderTtsStatus() {
    const host = $('ttsStatusList');
    host.innerHTML = '';
    const voices = 'speechSynthesis' in window ? window.speechSynthesis.getVoices() : [];
    const langs = [
      { label: 'Telugu (te-IN)', prefix: 'te' },
      { label: 'Hindi (hi-IN)', prefix: 'hi' },
      { label: 'English India (en-IN)', prefix: 'en' },
    ];
    langs.forEach((l) => {
      const found = voices.find((v) => v.lang.toLowerCase().startsWith(l.prefix));
      const div = document.createElement('div');
      div.className = 'tts-card';
      div.innerHTML = `
        <div>
          <strong>${l.label}</strong>
          <small>${found ? escapeHtml(found.name) : 'Browser fallback voice'}</small>
        </div>
        <span class="${found ? 'badge-ready' : 'badge-missing'}">${found ? 'Installed' : 'OS Check'}</span>
      `;
      host.appendChild(div);
    });
  }

  function stopSpeech() {
    if ('speechSynthesis' in window) window.speechSynthesis.cancel();
    state.isSpeaking = false;
    $('listenBtn')?.classList.remove('speaking');
    if (state.currentScan) {
      const s = UI_STRINGS[state.uiLang];
      const langNative = state.currentScan.targetLanguageCode === 'te' ? 'తెలుగు' : 'हिन्दी';
      if ($('listenBtnLabel')) $('listenBtnLabel').textContent = `${s.listenButton} (${langNative})`;
    }
  }

  function speakCurrentResult() {
    if (state.isSpeaking) {
      stopSpeech();
      return;
    }
    const record = state.currentScan;
    if (!record) return;
    const s = UI_STRINGS[state.uiLang];
    const feedback = $('ttsFeedback');

    if (!('speechSynthesis' in window)) {
      feedback.hidden = false;
      feedback.textContent = 'Web Speech API is not supported in this browser; Android uses native TextToSpeech.';
      return;
    }

    let spoken = record.sections.map((sec) => sec.translatedText).join('. ');
    if (state.prefs.speakDisclaimer && !record.isCustom) {
      spoken += `. ${record.targetLanguageCode === 'te' ? s.spokenDisclaimerTe : s.spokenDisclaimerHi}`;
    }

    const utter = new SpeechSynthesisUtterance(spoken);
    const targetPrefix = record.isCustom ? 'en' : record.targetLanguageCode;
    const voices = window.speechSynthesis.getVoices();
    const match = voices.find((v) => v.lang.toLowerCase().startsWith(targetPrefix));
    if (match) utter.voice = match;
    utter.lang = targetPrefix === 'te' ? 'te-IN' : targetPrefix === 'hi' ? 'hi-IN' : 'en-IN';
    utter.rate = state.prefs.speed;

    feedback.hidden = false;
    feedback.textContent = match
      ? `Speaking with browser voice: ${match.name} (${state.prefs.speed}×)`
      : `Speaking at ${state.prefs.speed}× (install OS ${utter.lang} voice for best pronunciation).`;

    state.isSpeaking = true;
    $('listenBtn').classList.add('speaking');
    $('listenBtnLabel').textContent = s.stopButton;

    utter.onend = utter.onerror = () => stopSpeech();
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(utter);
  }

  // Real client-side brightness / glare check on uploaded image (mirrors ImageQualityAnalyzer)
  function analyzeImageQuality(imgEl) {
    const canvas = document.createElement('canvas');
    const w = 120;
    const h = 120;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext('2d');
    ctx.drawImage(imgEl, 0, 0, w, h);
    const data = ctx.getImageData(0, 0, w, h).data;
    let sum = 0;
    let glarePixels = 0;
    const total = w * h;
    for (let i = 0; i < data.length; i += 4) {
      const lum = 0.299 * data[i] + 0.587 * data[i + 1] + 0.114 * data[i + 2];
      sum += lum;
      if (lum > 245) glarePixels++;
    }
    const avgBrightness = Math.round(sum / total);
    const glareRatio = glarePixels / total;
    const issues = [];
    if (avgBrightness < 65) issues.push('Low light detected — turn on flash.');
    if (glareRatio > 0.14) issues.push(`Bright glare detected (${Math.round(glareRatio * 100)}% clipped). Tilt slightly.`);
    const banner = $('qualityBanner');
    banner.hidden = false;
    banner.textContent = issues.length
      ? `ImageQualityAnalyzer: ${issues.join(' ')}`
      : `ImageQualityAnalyzer: Good clarity (brightness ${avgBrightness}/255, glare ${Math.round(glareRatio * 100)}%). Live OCR runs in the native Android app.`;
  }

  function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, (c) => (
      { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
    ));
  }

  // Pitch deck navigation
  function setSlide(idx) {
    const slides = document.querySelectorAll('.slide');
    state.slideIndex = (idx + slides.length) % slides.length;
    slides.forEach((el, i) => el.classList.toggle('active', i === state.slideIndex));
    $('slideCounter').textContent = `${state.slideIndex + 1} / ${slides.length}`;
    $('deckProgressBar').style.width = `${((state.slideIndex + 1) / slides.length) * 100}%`;
  }

  function bindEvents() {
    document.querySelectorAll('[data-ui-lang]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.uiLang = btn.dataset.uiLang;
        applyLocalization();
      });
    });
    $('uiLangSelect').addEventListener('change', (e) => {
      state.uiLang = e.target.value;
      applyLocalization();
    });

    document.querySelectorAll('[data-target-lang]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.targetLang = btn.dataset.targetLang;
        applyLocalization();
      });
    });

    $('themeToggle').addEventListener('click', () => {
      state.darkMode = !state.darkMode;
      applyLocalization();
    });

    $('connectivityToggle').addEventListener('click', () => {
      state.isOnline = !state.isOnline;
      applyLocalization();
    });

    document.querySelectorAll('.nav-tab').forEach((btn) => {
      btn.addEventListener('click', () => switchScreen(btn.dataset.screen));
    });

    $('captureBtn').addEventListener('click', () => {
      const sample = SAMPLES.find((x) => x.id === state.selectedSampleId) || SAMPLES[0];
      runScanPipeline(sample, false);
    });

    $('heroTrySample').addEventListener('click', () => {
      state.selectedSampleId = SAMPLES[0].id;
      document.getElementById('phoneFrame').scrollIntoView({ behavior: 'smooth', block: 'center' });
      switchScreen('scan');
      runScanPipeline(SAMPLES[0], false);
    });

    $('contrastToggle').addEventListener('click', () => {
      state.prefs.contrastBoost = !state.prefs.contrastBoost;
      saveStorage();
      applyLocalization();
    });

    $('openCustomTextBtn').addEventListener('click', () => {
      $('customDrawer').hidden = false;
    });
    $('closeCustomDrawer').addEventListener('click', () => {
      $('customDrawer').hidden = true;
    });
    $('parseCustomBtn').addEventListener('click', () => {
      const raw = $('customLabelInput').value.trim();
      if (!raw) return;
      const lines = raw.split(/\r?\n/).map((text) => ({ text, confidence: 0.92 }));
      $('customDrawer').hidden = true;
      runScanPipeline({ lines, translations: {} }, true);
    });

    $('photoUploadInput').addEventListener('change', (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        const img = $('uploadedPreview');
        img.src = reader.result;
        img.hidden = false;
        $('vfSamplePreview').hidden = true;
        img.onload = () => analyzeImageQuality(img);
      };
      reader.readAsDataURL(file);
    });

    $('resultBookmarkBtn').addEventListener('click', () => {
      if (!state.currentScan) return;
      state.currentScan.isBookmarked = !state.currentScan.isBookmarked;
      saveStorage();
      renderResult();
    });
    $('listenBtn').addEventListener('click', speakCurrentResult);
    $('copyResultBtn').addEventListener('click', async () => {
      if (!state.currentScan) return;
      const text = state.currentScan.sections.map((s) => s.translatedText).join('\n\n');
      try {
        await navigator.clipboard.writeText(text);
        $('ttsFeedback').hidden = false;
        $('ttsFeedback').textContent = 'Copied translated sections to clipboard.';
      } catch (_) {}
    });
    $('scanAgainBtn').addEventListener('click', () => switchScreen('scan'));

    $('historySearch').addEventListener('input', (e) => {
      state.searchQuery = e.target.value;
      renderHistory();
    });
    document.querySelectorAll('.filter-chip').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.historyFilter = btn.dataset.filter;
        document.querySelectorAll('.filter-chip').forEach((b) => b.classList.toggle('active', b === btn));
        renderHistory();
      });
    });

    $('clearHistoryBtn').addEventListener('click', () => { $('confirmModal').hidden = false; });
    $('modalCancelBtn').addEventListener('click', () => { $('confirmModal').hidden = true; });
    $('modalConfirmBtn').addEventListener('click', () => {
      state.history = [];
      state.currentScan = null;
      saveStorage();
      $('confirmModal').hidden = true;
      renderHistory();
    });

    document.querySelectorAll('#speedSelector button').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.prefs.speed = Number(btn.dataset.speed);
        saveStorage();
        applyLocalization();
      });
    });
    $('autoSpeakToggle').addEventListener('change', (e) => {
      state.prefs.autoSpeak = e.target.checked;
      saveStorage();
    });
    $('largeTextToggle').addEventListener('change', (e) => {
      state.prefs.largeText = e.target.checked;
      saveStorage();
      applyLocalization();
    });
    $('contrastBoostSettingToggle').addEventListener('change', (e) => {
      state.prefs.contrastBoost = e.target.checked;
      saveStorage();
      applyLocalization();
    });
    $('speakDisclaimerToggle').addEventListener('change', (e) => {
      state.prefs.speakDisclaimer = e.target.checked;
      saveStorage();
    });

    $('prevSlideBtn').addEventListener('click', () => setSlide(state.slideIndex - 1));
    $('nextSlideBtn').addEventListener('click', () => setSlide(state.slideIndex + 1));
    $('deckCard').addEventListener('keydown', (e) => {
      if (e.key === 'ArrowRight') setSlide(state.slideIndex + 1);
      if (e.key === 'ArrowLeft') setSlide(state.slideIndex - 1);
    });

    if ('speechSynthesis' in window) {
      window.speechSynthesis.onvoiceschanged = renderTtsStatus;
    }
  }

  loadStorage();
  renderClock();
  setInterval(renderClock, 30000);
  bindEvents();
  applyLocalization();
  setSlide(0);
})();
