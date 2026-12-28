package com.example.ai

import com.example.data.entity.ReminderItemType
import com.example.data.model.AppLanguage
import com.example.reminder.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class OnDeviceHealthcareAgent : LocalAIEngine {

    // Short-term conversational context for missing info accumulation
    private var pendingDraft: StructuredAIOutput? = null

    override suspend fun processUserMessage(
        message: String,
        language: AppLanguage,
        medicalContext: String?
    ): StructuredAIOutput {
        val cleanMsg = message.trim()
        val lower = cleanMsg.lowercase(Locale.ROOT)

        // 0. Tip / Direct Search Grounded query handling
        if (lower.startsWith("tip") || lower.startsWith("tips") || lower.contains("tip :") || lower.contains("tips :")) {
            return generateFirstAidResponse(cleanMsg, lower, language)
        }

        // 1. Check Safety & Non-Diagnostic Guardrails first
        if (isDiagnosticOrPrescriptionQuery(lower)) {
            return generateSafetyResponse(language)
        }

        // 2. Check if this is asking to analyze or summarize medical reports / patient health records
        if (isReportOrHistoryQuery(lower)) {
            return generateReportSummaryResponse(cleanMsg, language, medicalContext)
        }

        // 3. Check if this is answering a pending draft's missing field
        if (pendingDraft != null) {
            val updated = resolvePendingDraft(cleanMsg, lower, language, pendingDraft!!)
            if (updated != null) {
                if (updated.missingFields.isEmpty()) {
                    pendingDraft = null // Completed
                } else {
                    pendingDraft = updated // Still missing something
                }
                return updated
            }
        }

        // 4. Detect Primary Intent from fresh prompt
        val isFirstAid = isFirstAidIntent(lower)
        val isMedication = isMedicationIntent(lower)
        val isAppointment = isAppointmentIntent(lower)
        val isCheckup = isCheckupIntent(lower)

        if (isFirstAid) {
            return generateFirstAidResponse(cleanMsg, lower, language)
        }

        if (isMedication) {
            val result = parseMedicationPrompt(cleanMsg, lower, language)
            if (result.missingFields.isNotEmpty()) {
                pendingDraft = result
            } else {
                pendingDraft = null
            }
            return result
        }

        if (isAppointment) {
            val result = parseAppointmentPrompt(cleanMsg, lower, language)
            if (result.missingFields.isNotEmpty()) {
                pendingDraft = result
            } else {
                pendingDraft = null
            }
            return result
        }

        if (isCheckup) {
            val result = parseCheckupPrompt(cleanMsg, lower, language)
            if (result.missingFields.isNotEmpty()) {
                pendingDraft = result
            } else {
                pendingDraft = null
            }
            return result
        }

        // 5. General Help / Intent Fallback
        return generateHelpResponse(cleanMsg, language)
    }

    private fun isReportOrHistoryQuery(text: String): Boolean {
        val keywords = listOf(
            "report", "document", "scan", "record", "blood test", "cbc", "ecg", "x-ray", "lipid",
            "hba1c", "my reports", "health summary", "diseases", "consultation", "medical history",
            "రిపోర్ట్", "డాక్యుమెంట్", "రిపోర్టులు", "రక్త పరీక్ష", "ఎక్స్‌రే", "చరిత్ర",
            "रिपोर्ट", "दस्तावेज़", "स्कैन", "ब्लड टेस्ट", "एक्सरे", "जांच"
        )
        return keywords.any { text.contains(it) }
    }

    private fun generateReportSummaryResponse(
        message: String,
        language: AppLanguage,
        medicalContext: String?
    ): StructuredAIOutput {
        val contextInfo = medicalContext?.ifBlank { null } ?: "No previous medical reports loaded."
        val response = when (language) {
            AppLanguage.TELUGU -> """
📋 మీ ఇంటిగ్రేటెడ్ మెడికల్ రిపోర్ట్ సారాంశం (Supabase & లోకల్ స్టోరేజ్):

$contextInfo

💡 AI సూచన: మీ గత ల్యాబ్ టెస్ట్‌లు, డాక్టర్ అపాయింట్‌మెంట్‌లు మరియు మందుల అలారాలు సమగ్రంగా రికార్డ్ చేయబడ్డాయి. కొత్త మందు రిమైండర్ లేదా అపాయింట్‌మెంట్ సెట్ చేయడానికి "నాకు మెట్‌ఫార్మిన్ ఉదయం 8 గంటలకు గుర్తు చేయండి" అని టైప్ చేయండి.
            """.trimIndent()

            AppLanguage.HINDI -> """
📋 आपकी एकीकृत मेडिकल रिपोर्ट सारांश (Supabase और लोकल स्टोरेज):

$contextInfo

💡 AI सुझाव: आपके पिछले लैब टेस्ट, डॉक्टर परामर्श और दवाई के अलार्म सुरक्षित रूप से दर्ज हैं। नया अलार्म या अपॉइंटमेंट सेट करने के लिए बस बोलें या टाइप करें।
            """.trimIndent()

            AppLanguage.ENGLISH -> """
📋 Integrated Patient Health Record Summary (Supabase & Local Offline Storage):

$contextInfo

💡 AI Insight: Your scanned diagnostic tests, consulted specialist records, and active medication alarms are consolidated in JSON format. You can ask me about medication timing, check your lab findings, or schedule reminders anytime.
            """.trimIndent()
        }

        return StructuredAIOutput(
            intent = IntentType.GENERAL_HELP,
            conversationalResponse = response,
            rawJson = """{"intent": "REPORT_SUMMARY", "status": "SYNCHRONIZED"}"""
        )
    }

    fun clearPendingDraft() {
        pendingDraft = null
    }

    private fun isDiagnosticOrPrescriptionQuery(text: String): Boolean {
        val dangerousKeywords = listOf(
            "diagnose", "do i have", "what disease", "cure my", "symptom check",
            "prescribe", "should i stop my medicine", "double the dose", "take extra tablet",
            "which medicine is safe for heart attack", "నాకు ఏ వ్యాధి ఉంది", "మందు సూచించండి",
            "డోస్ పెంచాలా", "मुझे क्या बीमारी है", "दवाई बताएं", "डोज़ बदलें"
        )
        return dangerousKeywords.any { text.contains(it) }
    }

    private fun generateSafetyResponse(language: AppLanguage): StructuredAIOutput {
        val msg = when (language) {
                            AppLanguage.TELUGU -> "⚠️ భద్రతా హెచ్చరిక: AarogyaSathi అనేది నాన్-డయాగ్నస్టిక్ సహాయక యాప్. మేము వ్యాధులను నిర్ధారించము, మందులను సూచించము లేదా మోతాదులను మార్చము. దయచేసి అర్హత కలిగిన వైద్యుడిని సంప్రదించండి లేదా అత్యవసర పరిస్థితుల్లో 108 కు కాల్ చేయండి."
                            AppLanguage.HINDI -> "⚠️ सुरक्षा सूचना: AarogyaSathi एक गैर-निदान (non-diagnostic) सहायक है। हम बीमारी का निदान, दवाई की सिफारिश या खुराक में बदलाव नहीं करते हैं। कृपया डॉक्टर से सलाह लें या आपातकाल में 108 पर कॉल करें।"
                            AppLanguage.ENGLISH -> "⚠️ Safety Notice: AarogyaSathi is a non-diagnostic healthcare reminder assistant. We do not diagnose illnesses, prescribe medications, or alter dosages. Please consult a qualified doctor or call 108 for medical advice."
        }
        return StructuredAIOutput(
            intent = IntentType.SAFETY_ALERT,
            conversationalResponse = msg,
            rawJson = """{"intent": "SAFETY_ALERT", "message": "Non-diagnostic platform disclaimer"}"""
        )
    }

    private fun isMedicationIntent(text: String): Boolean {
        val keywords = listOf(
            "medicine", "tablet", "pill", "capsule", "syrup", "dose", "dosage",
            "take my", "remind me to take", "మందు", "టాబ్లెట్", "గోళీ", "ఔషధం",
            "दवाई", "गोली", "टैबलेट", "औषधि", "vitamin", "paracetamol", "metformin"
        )
        return keywords.any { text.contains(it) }
    }

    private fun isAppointmentIntent(text: String): Boolean {
        val keywords = listOf(
            "appointment", "doctor", "dr.", "dr ", "visit dr", "consultation",
            "అపాయింట్‌మెంట్", "డాక్టర్", "వైద్యుడు", "సందర్శన",
            "अपॉइंटमेंट", "डॉक्टर", "मुलाकात", "परामर्श"
        )
        return keywords.any { text.contains(it) }
    }

    private fun isFirstAidIntent(text: String): Boolean {
        val keywords = listOf(
            "first aid", "firstaid", "tip", "tips", "what to do", "how to", "treat", "treatment",
            "cpr", "choking", "snake bite", "snakebite", "snake bit", "snake bits", "bite", "bit", "stung", "sting",
            "burn", "burns", "bleeding", "cut", "fracture", "sprain", "heat stroke", "seizure", "fits", "stroke",
            "heart attack", "poison", "poisoning", "nosebleed", "డాక్టర్", "ప్రథమ చికిత్స",
            "పాము కాటు", "రక్తస్రావం", "గుండెపోటు", "ఫిట్స్", "కాలిన గాయం", "హైమ్లిక్", "పక్షవాతం",
            "प्राथमिक उपचार", "प्राथमिक चिकित्सा", "सांप काटना", "जलना", "खून बहना", "हार्ट अटैक", "दौरा"
        )
        return keywords.any { text.contains(it) }
    }

    private suspend fun generateFirstAidResponse(raw: String, lower: String, language: AppLanguage): StructuredAIOutput {
        val geminiClient = com.example.data.remote.GeminiApiClient()
        val webResult = try {
            geminiClient.generateHealthcareResponse(
                userPrompt = raw,
                nearbyHospitals = emptyList(),
                userLat = 17.3850,
                userLng = 78.4867,
                language = language
            )
        } catch (_: Exception) {
            ""
        }

        val responseText = if (webResult.isNotBlank() && !webResult.contains("Offline")) {
            webResult
        } else {
            val matchingTopics = com.example.data.repository.FirstAidRepository.searchTopics(lower, language)
            val primaryTopic = matchingTopics.firstOrNull() ?: com.example.data.repository.FirstAidRepository.firstAidTopics.first()

            val title = primaryTopic.titles[language] ?: primaryTopic.titles[AppLanguage.ENGLISH] ?: "First Aid"
            val overview = primaryTopic.overview[language] ?: primaryTopic.overview[AppLanguage.ENGLISH] ?: ""
            val steps = primaryTopic.steps.take(3).mapIndexed { idx, s ->
                "${idx + 1}. " + (s.instruction[language] ?: s.instruction[AppLanguage.ENGLISH] ?: "")
            }.joinToString("\n")

            when (language) {
                AppLanguage.TELUGU -> "🚨 **$title - తక్షణ ప్రథమ చికిత్స సూచనలు**:\n\n$overview\n\n**చేయవలసిన ముఖ్య చర్యలు:**\n$steps\n\n💡 పూర్తి వీడియో పాఠాలు మరియు అన్ని మార్గదర్శకాల కోసం 'Emergency > సమగ్ర ప్రథమ చికిత్స మార్గదర్శి' ఓపెన్ చేయండి. అత్యవసరమైతే 108 కు కాల్ చేయండి!"
                AppLanguage.HINDI -> "🚨 **$title - त्वरित प्राथमिक चिकित्सा निर्देश**:\n\n$overview\n\n**महत्वपूर्ण कदम:**\n$steps\n\n💡 विस्तृत वीडियो पाठ और सभी निर्देशों के लिए 'Emergency > संपूर्ण प्राथमिक उपचार गाइड' देखें। आपातकाल में तुरंत 108 पर कॉल करें!"
                AppLanguage.ENGLISH -> "🚨 **$title - Immediate First Aid Protocol**:\n\n$overview\n\n**Key Action Steps:**\n$steps\n\n💡 For full step-by-step video masterclasses and complete protocols, check the 'Comprehensive First Aid Guide' in the Emergency tab. In life-threatening emergencies, call 108 immediately!"
            }
        }

        return StructuredAIOutput(
            intent = IntentType.FIRST_AID_INFO,
            conversationalResponse = responseText,
            rawJson = """{"intent": "FIRST_AID_INFO", "query": "${escapeJson(raw)}"}"""
        )
    }

    private fun isCheckupIntent(text: String): Boolean {
        val keywords = listOf(
            "checkup", "check up", "test", "blood test", "eye exam", "dental checkup",
            "చెకప్", "పరీక్ష", "రక్త పరీక్ష", "కంటి పరీక్ష",
            "चेकअप", "जांच", "रक्त जांच", "नेत्र परीक्षण"
        )
        return keywords.any { text.contains(it) }
    }

    private fun parseMedicationPrompt(
        raw: String,
        lower: String,
        language: AppLanguage
    ): StructuredAIOutput {
        val medicineName = extractMedicineName(raw, lower)
        val dosage = extractDosage(raw, lower) ?: "1 dose"
        val time = extractTime(raw, lower)
        val frequency = extractFrequency(lower)
        val durationDays = extractDurationDays(lower) ?: 30

        val startDate = ReminderScheduler.getTodayDateString()
        val endDate = ReminderScheduler.getNextDayDateString(durationDays)

        val missing = mutableListOf<String>()
        if (medicineName == null) missing.add("medicineName")
        if (time == null) missing.add("time")

        if (missing.contains("medicineName")) {
            val question = when (language) {
                AppLanguage.TELUGU -> "మీరు ఏ మందు/టాబ్లెట్ కోసం రిమైండర్ షెడ్యూల్ చేయాలనుకుంటున్నారు?"
                AppLanguage.HINDI -> "आप किस दवाई/टैबलेट के लिए रिमाइंडर सेट करना चाहते हैं?"
                AppLanguage.ENGLISH -> "Which medicine or tablet would you like me to schedule a reminder for?"
            }
            return StructuredAIOutput(
                intent = IntentType.ASK_MISSING_INFO,
                reminderType = ReminderItemType.MEDICATION,
                medicineName = null,
                dosage = dosage,
                time = time,
                frequency = frequency,
                startDate = startDate,
                endDate = endDate,
                durationDays = durationDays,
                missingFields = missing,
                needsConfirmation = false,
                conversationalResponse = question,
                rawJson = """{"intent": "ASK_MISSING_INFO", "missingFields": ["medicineName"], "time": "$time"}"""
            )
        }

        if (missing.contains("time")) {
            val question = when (language) {
                AppLanguage.TELUGU -> "$medicineName మందును ఏ సమయంలో తీసుకోవాలని రిమైండర్ పెట్టాలి? (ఉదాహరణ: ఉదయం 8 లేదా రాత్రి 8)"
                AppLanguage.HINDI -> "$medicineName के लिए किस समय का रिमाइंडर सेट करना है? (जैसे: सुबह 8 बजे या रात 8 बजे)"
                AppLanguage.ENGLISH -> "At what time would you like the reminder for $medicineName? (e.g. 8:00 AM or 8:00 PM)"
            }
            return StructuredAIOutput(
                intent = IntentType.ASK_MISSING_INFO,
                reminderType = ReminderItemType.MEDICATION,
                medicineName = medicineName,
                dosage = dosage,
                time = null,
                frequency = frequency,
                startDate = startDate,
                endDate = endDate,
                durationDays = durationDays,
                missingFields = missing,
                needsConfirmation = false,
                conversationalResponse = question,
                rawJson = """{"intent": "ASK_MISSING_INFO", "missingFields": ["time"], "medicineName": "$medicineName"}"""
            )
        }

        // Complete & ready for user confirmation
        val confMsg = when (language) {
            AppLanguage.TELUGU -> "నేను మీ కోసం $medicineName ($dosage) రిమైండర్‌ను ప్రతిరోజూ $time గంటలకు $durationDays రోజుల పాటు సిద్ధం చేసాను. దయచేసి ధృవీకరించండి."
            AppLanguage.HINDI -> "मैंने $medicineName ($dosage) के लिए रोज़ाना $time बजे $durationDays दिनों का रिमाइंडर तैयार किया है। कृपया पुष्टि करें।"
            AppLanguage.ENGLISH -> "I have prepared your reminder for $medicineName ($dosage) at $time ($frequency) for $durationDays days. Please review and confirm below."
        }

        val json = """
        {
            "intent": "CREATE_REMINDER",
            "reminderType": "MEDICATION",
            "medicineName": "${escapeJson(medicineName.orEmpty())}",
            "dosage": "${escapeJson(dosage)}",
            "time": "${escapeJson(time.orEmpty())}",
            "frequency": "${escapeJson(frequency)}",
            "startDate": "${escapeJson(startDate)}",
            "endDate": "${escapeJson(endDate)}",
            "durationDays": $durationDays,
            "needsConfirmation": true,
            "missingFields": []
        }
        """.trimIndent()

        return StructuredAIOutput(
            intent = IntentType.CREATE_MEDICATION,
            reminderType = ReminderItemType.MEDICATION,
            medicineName = medicineName,
            dosage = dosage,
            time = time,
            frequency = frequency,
            startDate = startDate,
            endDate = endDate,
            durationDays = durationDays,
            missingFields = emptyList(),
            needsConfirmation = true,
            conversationalResponse = confMsg,
            rawJson = json
        )
    }

    private fun parseAppointmentPrompt(
        raw: String,
        lower: String,
        language: AppLanguage
    ): StructuredAIOutput {
        val doctorName = extractDoctorName(raw, lower) ?: "Doctor"
        val hospitalName = extractHospitalName(raw, lower) ?: ""
        val apptDate = extractDate(raw, lower) ?: ReminderScheduler.getNextDayDateString(1)
        val apptTime = extractTime(raw, lower) ?: "10:00"

        val confMsg = when (language) {
            AppLanguage.TELUGU -> "మీ డాక్టర్ అపాయింట్‌మెంట్ ($doctorName${if (hospitalName.isNotBlank()) " @ $hospitalName" else ""}) $apptDate తేదీన $apptTime గంటలకు షెడ్యూల్ చేయడానికి సిద్ధంగా ఉంది. దయచేసి ధృవీకరించండి."
            AppLanguage.HINDI -> "डॉक्टर अपॉइंटमेंट ($doctorName${if (hospitalName.isNotBlank()) " @ $hospitalName" else ""}) दिनांक $apptDate को $apptTime बजे सेट करने के लिए तैयार है। कृपया पुष्टि करें।"
            AppLanguage.ENGLISH -> "Doctor appointment with $doctorName${if (hospitalName.isNotBlank()) " at $hospitalName" else ""} on $apptDate at $apptTime is ready. Please confirm below."
        }

        val json = """
        {
            "intent": "CREATE_REMINDER",
            "reminderType": "APPOINTMENT",
            "doctorName": "${escapeJson(doctorName)}",
            "hospitalName": "${escapeJson(hospitalName)}",
            "appointmentDate": "${escapeJson(apptDate)}",
            "appointmentTime": "${escapeJson(apptTime)}",
            "needsConfirmation": true,
            "missingFields": []
        }
        """.trimIndent()

        return StructuredAIOutput(
            intent = IntentType.CREATE_APPOINTMENT,
            reminderType = ReminderItemType.APPOINTMENT,
            doctorName = doctorName,
            hospitalName = hospitalName,
            appointmentDate = apptDate,
            appointmentTime = apptTime,
            time = apptTime,
            missingFields = emptyList(),
            needsConfirmation = true,
            conversationalResponse = confMsg,
            rawJson = json
        )
    }

    private fun parseCheckupPrompt(
        raw: String,
        lower: String,
        language: AppLanguage
    ): StructuredAIOutput {
        val checkupType = extractCheckupType(raw, lower)
        val checkupDate = extractDate(raw, lower) ?: ReminderScheduler.getNextDayDateString(14)
        val checkupTime = extractTime(raw, lower) ?: "11:00"

        val confMsg = when (language) {
            AppLanguage.TELUGU -> "$checkupType చెకప్ రిమైండర్ $checkupDate తేదీన $checkupTime గంటలకు సెట్ చేయబడుతుంది (30d, 7d, 1d ముందస్తు అలర్ట్‌లతో). దయచేసి ధృవీకరించండి."
            AppLanguage.HINDI -> "$checkupType चेकअप रिमाइंडर $checkupDate को $checkupTime बजे सेट करने के लिए तैयार है। कृपया पुष्टि करें।"
            AppLanguage.ENGLISH -> "$checkupType reminder scheduled for $checkupDate at $checkupTime (with multi-interval lead alerts). Please confirm below."
        }

        val json = """
        {
            "intent": "CREATE_REMINDER",
            "reminderType": "CHECKUP",
            "checkupType": "${escapeJson(checkupType)}",
            "checkupDate": "${escapeJson(checkupDate)}",
            "checkupTime": "${escapeJson(checkupTime)}",
            "intervalsConfig": "30d,7d,1d,1h",
            "needsConfirmation": true,
            "missingFields": []
        }
        """.trimIndent()

        return StructuredAIOutput(
            intent = IntentType.CREATE_CHECKUP,
            reminderType = ReminderItemType.CHECKUP,
            checkupType = checkupType,
            checkupDate = checkupDate,
            checkupTime = checkupTime,
            time = checkupTime,
            intervalsConfig = "30d,7d,1d,1h",
            missingFields = emptyList(),
            needsConfirmation = true,
            conversationalResponse = confMsg,
            rawJson = json
        )
    }

    private fun resolvePendingDraft(
        raw: String,
        lower: String,
        language: AppLanguage,
        draft: StructuredAIOutput
    ): StructuredAIOutput? {
        var medicine = draft.medicineName
        var time = draft.time
        var duration = draft.durationDays ?: 30
        var dosage = draft.dosage ?: "1 dose"

        if (draft.missingFields.contains("medicineName")) {
            val extracted = extractMedicineName(raw, lower) ?: raw.take(30).trim()
            if (extracted.isNotBlank()) {
                medicine = extracted
            }
        }

        if (draft.missingFields.contains("time") || time == null) {
            val extractedTime = extractTime(raw, lower)
            if (extractedTime != null) {
                time = extractedTime
            }
        }

        val extractedDuration = extractDurationDays(lower)
        if (extractedDuration != null) {
            duration = extractedDuration
        }

        val extractedDosage = extractDosage(raw, lower)
        if (extractedDosage != null) {
            dosage = extractedDosage
        }

        val missing = mutableListOf<String>()
        if (medicine.isNullOrBlank()) missing.add("medicineName")
        if (time.isNullOrBlank()) missing.add("time")

        if (missing.isNotEmpty()) {
            val nextField = missing.first()
            val question = if (nextField == "medicineName") {
                when (language) {
                    AppLanguage.TELUGU -> "మీ మందు పేరు ఏమిటి?"
                    AppLanguage.HINDI -> "आपकी दवाई का नाम क्या है?"
                    AppLanguage.ENGLISH -> "Which medicine or tablet should I set the reminder for?"
                }
            } else {
                when (language) {
                    AppLanguage.TELUGU -> "$medicine ను ఏ సమయానికి తీసుకోవాలి? (ఉదాహరణ: 8:00 PM లేదా ఉదయం 7)"
                    AppLanguage.HINDI -> "$medicine किस समय लेना है? (जैसे: 8:00 PM या सुबह 7 बजे)"
                    AppLanguage.ENGLISH -> "At what time should I set the reminder for $medicine? (e.g. 8:00 PM or 7:00 AM)"
                }
            }
            return draft.copy(
                medicineName = medicine,
                time = time,
                dosage = dosage,
                durationDays = duration,
                missingFields = missing,
                needsConfirmation = false,
                conversationalResponse = question
            )
        }

        // All fields resolved!
        val startDate = ReminderScheduler.getTodayDateString()
        val endDate = ReminderScheduler.getNextDayDateString(duration)
        val confMsg = when (language) {
            AppLanguage.TELUGU -> "నేను మీ కోసం $medicine ($dosage) రిమైండర్‌ను ప్రతిరోజూ $time గంటలకు $duration రోజుల పాటు సిద్ధం చేసాను. దయచేసి ధృవీకరించండి."
            AppLanguage.HINDI -> "मैंने $medicine ($dosage) के लिए रोज़ाना $time बजे $duration दिनों का रिमाइंडर तैयार किया है। कृपया पुष्टि करें।"
            AppLanguage.ENGLISH -> "I have prepared your reminder for $medicine ($dosage) at $time (${draft.frequency ?: "DAILY"}) for $duration days. Please confirm below."
        }

        return draft.copy(
            intent = when (draft.reminderType) {
                ReminderItemType.APPOINTMENT -> IntentType.CREATE_APPOINTMENT
                ReminderItemType.CHECKUP -> IntentType.CREATE_CHECKUP
                else -> IntentType.CREATE_MEDICATION
            },
            medicineName = medicine,
            dosage = dosage,
            time = time,
            startDate = startDate,
            endDate = endDate,
            durationDays = duration,
            missingFields = emptyList(),
            needsConfirmation = true,
            conversationalResponse = confMsg,
            rawJson = """{"intent": "CREATE_REMINDER", "medicineName": "${escapeJson(medicine ?: "")}", "time": "${escapeJson(time ?: "")}", "duration": $duration}"""
        )
    }

    private fun generateHelpResponse(message: String, language: AppLanguage): StructuredAIOutput {
        val help = when (language) {
            AppLanguage.TELUGU -> "నేను మీ పర్సనల్ హెల్త్‌కేర్ రిమైండర్ అసిస్టెంట్‌ని. మీరు ఇలా అడగవచ్చు:\n• \"రోజూ రాత్రి 8 గంటలకు మెట్‌ఫార్మిన్ మందు గుర్తు చేయండి\"\n• \"రేపు ఉదయం 10 గంటలకు డాక్టర్ రవి తో అపాయింట్‌మెంట్\"\n• \"అక్టోబర్ 15 న రక్త పరీక్ష చెకప్\""
            AppLanguage.HINDI -> "मैं आपका पर्सनल हेल्थकेयर रिमाइंडर असिस्टेंट हूँ। आप कह सकते हैं:\n• \"रोजाना रात 8 बजे मेटफ़ॉर्मिन दवाई याद दिलाएं\"\n• \"कल सुबह 10 बजे डॉ. रवि से अपॉइंटमेंट\"\n• \"15 अक्टूबर को स्वास्थ्य जांच चेकअप\""
            AppLanguage.ENGLISH -> "I am your Personal Healthcare Reminder Agent. You can say:\n• \"Remind me to take Vitamin D every day at 8 PM for 30 days\"\n• \"I have a doctor appointment with Dr. Ravi tomorrow at 10 AM\"\n• \"My next checkup is on October 15 at 11 AM\""
        }
        return StructuredAIOutput(
            intent = IntentType.GENERAL_HELP,
            conversationalResponse = help,
            rawJson = """{"intent": "GENERAL_HELP"}"""
        )
    }

    // --- Helper Extraction Functions ---

    private fun extractMedicineName(raw: String, lower: String): String? {
        val knownMeds = listOf(
            "vitamin d", "vitamin c", "vitamin b12", "paracetamol", "metformin",
            "amoxicillin", "amlodipine", "pantoprazole", "insulin", "thyronorm",
            "telmisartan", "atorvastatin", "aspirin", "cetirizine", "azithromycin",
            "dollo 650", "dolo 650", "omeprazole", "losartan", "ciprofloxacin"
        )
        for (med in knownMeds) {
            if (lower.contains(med)) {
                return med.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            }
        }

        // Regex pattern for "take my [Medicine]" or "medicine [Name]" or "tablet [Name]"
        val patterns = listOf(
            Pattern.compile("(?:take my|take|tablet|medicine|pill|capsule|మందు|గోళీ|दवाई)\\s+([A-Za-z0-9\\s]{2,20}?)(?:\\s+(?:every|at|in|for|daily|everyday|రోజు|रोज))", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:remind me to take|take)\\s+([A-Za-z0-9\\s]{2,20})", Pattern.CASE_INSENSITIVE)
        )
        for (p in patterns) {
            val matcher = p.matcher(raw)
            if (matcher.find()) {
                val candidate = matcher.group(1)?.trim() ?: ""
                if (candidate.isNotEmpty() && !candidate.equals("my", true) && !candidate.equals("medicine", true) && !candidate.equals("tablet", true)) {
                    return candidate.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                }
            }
        }
        return null
    }

    private fun extractDosage(raw: String, lower: String): String? {
        val dosagePattern = Pattern.compile("(\\d+\\s*(?:mg|ml|mcg|tablet|tablets|pill|pills|spoon|spoons|డ్రాప్స్|గోళీ|गोली))", Pattern.CASE_INSENSITIVE)
        val matcher = dosagePattern.matcher(raw)
        if (matcher.find()) {
            return matcher.group(1)?.trim()
        }
        if (lower.contains("one tablet") || lower.contains("1 tablet") || lower.contains("ఒక టాబ్లెట్") || lower.contains("एक गोली")) return "1 tablet"
        if (lower.contains("two tablets") || lower.contains("2 tablets") || lower.contains("రెండు టాబ్లెట్లు") || lower.contains("दो गोलियां")) return "2 tablets"
        return null
    }

    private fun extractTime(raw: String, lower: String): String? {
        // Match standard formats like "8:30 PM", "8 PM", "20:00", "7:00 AM", "7 AM", "8 గంటలకు", "8 बजे"
        val timePattern = Pattern.compile("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|a\\.m|p\\.m)?", Pattern.CASE_INSENSITIVE)
        val matcher = timePattern.matcher(lower)

        var foundHour: Int? = null
        var foundMinute: Int = 0
        var foundAmPm: String? = null

        while (matcher.find()) {
            val h = matcher.group(1)?.toIntOrNull()
            val m = matcher.group(2)?.toIntOrNull() ?: 0
            val ampm = matcher.group(3)?.lowercase(Locale.ROOT)

            if (h != null && h in 1..24) {
                // If it looks like a time
                if (ampm != null || lower.contains("at $h") || lower.contains("at $h:") || lower.contains("$h pm") || lower.contains("$h am") || lower.contains("గంటలకు") || lower.contains("बजे") || lower.contains("morning") || lower.contains("night") || lower.contains("evening")) {
                    foundHour = h
                    foundMinute = m
                    foundAmPm = ampm
                    break
                }
            }
        }

        if (foundHour == null) {
            if (lower.contains("morning at 7") || lower.contains("ఉదయం 7") || lower.contains("सुबह 7")) return "07:00"
            if (lower.contains("morning at 8") || lower.contains("ఉదయం 8") || lower.contains("सुबह 8")) return "08:00"
            if (lower.contains("night at 8") || lower.contains("సాయంత్రం 8") || lower.contains("రాత్రి 8") || lower.contains("रात 8")) return "20:00"
            if (lower.contains("night at 9") || lower.contains("రాత్రి 9") || lower.contains("रात 9")) return "21:00"
            return null
        }

        val isNightOrEvening = lower.contains("night") || lower.contains("evening") || lower.contains("pm") || lower.contains("రాత్రి") || lower.contains("సాయంత్రం") || lower.contains("शाम") || lower.contains("रात")
        val isMorning = lower.contains("morning") || lower.contains("am") || lower.contains("ఉదయం") || lower.contains("सुबह")

        var hour = foundHour
        if ((foundAmPm == "pm" || isNightOrEvening) && hour < 12) {
            hour += 12
        } else if ((foundAmPm == "am" || isMorning) && hour == 12) {
            hour = 0
        }

        return String.format(Locale.ROOT, "%02d:%02d", hour, foundMinute)
    }

    private fun extractFrequency(lower: String): String {
        if (lower.contains("twice") || lower.contains("2 times") || lower.contains("రెండు సార్లు") || lower.contains("दो बार")) return "TWICE_DAILY"
        if (lower.contains("thrice") || lower.contains("3 times") || lower.contains("మూడు సార్లు") || lower.contains("तीन बार")) return "THRICE_DAILY"
        if (lower.contains("weekly") || lower.contains("వారానికి") || lower.contains("हफ्ते में")) return "WEEKLY"
        if (lower.contains("once") || lower.contains("ఒకసారి") || lower.contains("एक बार")) return "ONCE"
        return "DAILY"
    }

    private fun extractDurationDays(lower: String): Int? {
        val p = Pattern.compile("(\\d+)\\s*(?:days|day|రోజులు|రోజు|दिन)")
        val matcher = p.matcher(lower)
        if (matcher.find()) {
            return matcher.group(1)?.toIntOrNull()
        }
        if (lower.contains("1 month") || lower.contains("one month") || lower.contains("నెల") || lower.contains("महीना")) return 30
        if (lower.contains("1 week") || lower.contains("one week") || lower.contains("వారం") || lower.contains("हफ्ता")) return 7
        return null
    }

    private fun extractDoctorName(raw: String, lower: String): String? {
        val specificPattern = Pattern.compile("Dr\\.?\\s+([A-Za-z]+)", Pattern.CASE_INSENSITIVE)
        val specificMatcher = specificPattern.matcher(raw)
        if (specificMatcher.find()) {
            val name = specificMatcher.group(1)?.trim() ?: ""
            if (name.isNotBlank() && !name.equals("appointment", true)) return "Dr. $name"
        }

        val generalPattern = Pattern.compile("(?:Doctor|డాక్టర్|डॉक्टर)\\s+([A-Za-z]+)", Pattern.CASE_INSENSITIVE)
        val generalMatcher = generalPattern.matcher(raw)
        if (generalMatcher.find()) {
            val candidate = generalMatcher.group(1)?.trim() ?: ""
            if (candidate.isNotBlank() && !candidate.equals("appointment", true) && !candidate.equals("visit", true) && !candidate.equals("consultation", true)) {
                return "Dr. $candidate"
            }
        }
        return null
    }

    private fun extractHospitalName(raw: String, lower: String): String? {
        val p = Pattern.compile("(?:at|in|hospital|clinic|ఆసుపత్రి|अस्पताल)\\s+([A-Za-z0-9\\s]{3,25}?(?:Hospital|Clinic|Care|AIIMS|Apollo|Hospital))", Pattern.CASE_INSENSITIVE)
        val m = p.matcher(raw)
        if (m.find()) {
            return m.group(1)?.trim()
        }
        if (lower.contains("abc hospital")) return "ABC Hospital"
        if (lower.contains("apollo")) return "Apollo Hospital"
        if (lower.contains("care hospital")) return "Care Hospital"
        if (lower.contains("city clinic")) return "City Clinic"
        return null
    }

    private fun extractDate(raw: String, lower: String): String? {
        if (lower.contains("tomorrow") || lower.contains("రేపు") || lower.contains("कल")) {
            return ReminderScheduler.getNextDayDateString(1)
        }
        if (lower.contains("today") || lower.contains("ఈరోజు") || lower.contains("आज")) {
            return ReminderScheduler.getTodayDateString()
        }

        // Match date formats like "October 15", "15 October", "15 Oct", "15 అక్టోబర్", "15 अक्टूबर"
        val months = mapOf(
            "jan" to 1, "january" to 1, "feb" to 2, "february" to 2, "mar" to 3, "march" to 3,
            "apr" to 4, "april" to 4, "may" to 5, "jun" to 6, "june" to 6, "jul" to 7, "july" to 7,
            "aug" to 8, "august" to 8, "sep" to 9, "september" to 9, "oct" to 10, "october" to 10,
            "nov" to 11, "november" to 11, "dec" to 12, "december" to 12,
            "అక్టోబర్" to 10, "అక్టోబరు" to 10, "అక్టోబర్" to 10, "నవంబర్" to 11,
            "अक्टूबर" to 10, "नवंबर" to 11, "दिसंबर" to 12
        )

        for ((mName, mNum) in months) {
            if (lower.contains(mName)) {
                val p = Pattern.compile("(\\d{1,2})")
                val m = p.matcher(lower)
                if (m.find()) {
                    val day = m.group(1)?.toIntOrNull() ?: 15
                    val year = Calendar.getInstance().get(Calendar.YEAR)
                    return String.format(Locale.ROOT, "%04d-%02d-%02d", year, mNum, day)
                }
            }
        }

        return null
    }

    private fun escapeJson(value: String): String {
        val sb = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun extractCheckupType(raw: String, lower: String): String {
        if (lower.contains("blood pressure") || lower.contains("bp")) return "Blood Pressure Checkup"
        if (lower.contains("blood sugar") || lower.contains("diabetes") || lower.contains("sugar")) return "Diabetes & Blood Sugar Checkup"
        if (lower.contains("dental") || lower.contains("teeth")) return "Dental Examination"
        if (lower.contains("eye") || lower.contains("vision") || lower.contains("కంటి") || lower.contains("आंख")) return "Eye & Vision Exam"
        if (lower.contains("cardiology") || lower.contains("heart")) return "Cardiology Checkup"
        if (lower.contains("blood test") || lower.contains("రక్త పరీక్ష") || lower.contains("रक्त जांच")) return "Complete Blood Count (CBC)"
        return "Comprehensive Health Checkup"
    }
}
