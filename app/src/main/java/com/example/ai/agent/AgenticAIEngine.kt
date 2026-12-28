package com.example.ai.agent

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.remote.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

data class AgenticAIResponse(
    val toolCall: AgenticToolCall,
    val executionResult: ToolExecutionResult,
    val reasoningChain: List<String>,
    val conversationalReply: String,
    val rawJson: String = ""
)

class AgenticAIEngine(
    private val toolExecutor: AgenticToolExecutor
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(GeminiGenerateRequest::class.java)
    private val responseAdapter = moshi.adapter(GeminiGenerateResponse::class.java)

    suspend fun processSpeechToAgenticAction(
        spokenText: String,
        targetLanguage: AppLanguage,
        latitude: Double? = null,
        longitude: Double? = null
    ): AgenticAIResponse = withContext(Dispatchers.IO) {
        val cleanInput = spokenText.trim()
        Log.d(TAG, "Processing speech to action: '$cleanInput' in language: ${targetLanguage.displayName}")

        // 1. Try Gemini LLM Reasoning with Structured Function Calling
        val apiKey = try {
            BuildConfig::class.java.getField("GEMINI_API_KEY").get(null) as? String ?: ""
        } catch (_: Exception) {
            ""
        }

        var toolCall: AgenticToolCall? = null
        var reasoningChain = mutableListOf<String>()
        var conversationalText = ""

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val systemPrompt = buildSystemPrompt(targetLanguage)
                val userPrompt = """
                    Current Date: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}
                    User Location: $latitude, $longitude
                    User Query (in spoken natural language): "$cleanInput"
                    Selected App Language: ${targetLanguage.displayName} (${targetLanguage.code})
                    
                    Identify the exact tool to call, extract all arguments cleanly, translate if needed, and respond strictly in JSON matching the schema.
                    If the user wants to book an appointment with "nearest doctor", pass the user location to the tool.
                """.trimIndent()

                val payload = GeminiGenerateRequest(
                    contents = listOf(
                        GeminiContent(
                            role = "user",
                            parts = listOf(GeminiPart(text = userPrompt))
                        )
                    ),
                    systemInstruction = GeminiContent(
                        parts = listOf(GeminiPart(text = systemPrompt))
                    ),
                    generationConfig = GeminiGenConfig(temperature = 0.2f, maxOutputTokens = 800)
                )

                val jsonBody = requestAdapter.toJson(payload)
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent")
                    .addHeader("x-goog-api-key", apiKey)
                    .post(jsonBody.toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string() ?: ""

                if (response.isSuccessful) {
                    val parsed = responseAdapter.fromJson(responseBody)
                    val reply = parsed?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                    val extractedJson = extractJsonBlock(reply)
                    if (extractedJson.isNotBlank()) {
                        val rootJson = JSONObject(extractedJson)
                        val toolName = rootJson.optString("tool", "")
                        val toolType = AgenticToolType.fromName(toolName)
                        val argsObj = rootJson.optJSONObject("arguments")
                        val argsMap = mutableMapOf<String, String>()
                        if (argsObj != null) {
                            val keys = argsObj.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                argsMap[k] = argsObj.optString(k, "")
                            }
                        }

                        val steps = rootJson.optJSONArray("reasoningSteps")
                        if (steps != null) {
                            for (i in 0 until steps.length()) {
                                reasoningChain.add(steps.getString(i))
                            }
                        }

                        conversationalText = rootJson.optString("conversationalResponse", "")
                        toolCall = AgenticToolCall(
                            toolType = toolType,
                            arguments = argsMap,
                            confidence = 0.98f,
                            rawQuery = cleanInput,
                            detectedLanguage = targetLanguage
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Gemini API call error: ${e.message}, falling back to On-Device NLP", e)
            }
        }

        // 2. Offline / Fallback Smart Multilingual Agentic Parser
        if (toolCall == null) {
            val fallbackResult = parseMultilingualCommandOnDevice(cleanInput, targetLanguage)
            toolCall = fallbackResult.first
            reasoningChain = fallbackResult.second.toMutableList()
            conversationalText = fallbackResult.third
        }

        // 3. Execute Tool via AgenticToolExecutor
        val executionResult = toolExecutor.executeTool(toolCall, targetLanguage)

        // Enhance conversational reply with execution result if needed
        val finalReply = if (conversationalText.isNotBlank()) {
            conversationalText
        } else {
            executionResult.spokenFeedback
        }

        AgenticAIResponse(
            toolCall = toolCall,
            executionResult = executionResult,
            reasoningChain = reasoningChain,
            conversationalReply = finalReply
        )
    }

    private fun buildSystemPrompt(targetLanguage: AppLanguage): String {
        return """
            You are the AarogyaSathi Agentic AI System. You have full autonomous capability to control all features of the application using tools.
            
            AVAILABLE TOOLS:
            1. schedule_doctor_appointment: { "doctorName": string, "hospitalClinicName": string, "specialty": string, "appointmentDate": "YYYY-MM-DD", "appointmentTime": "HH:mm", "notes": string }
            2. add_medication_reminder: { "medicineName": string, "dosage": string, "timeString": "HH:mm", "frequency": "DAILY"|"TWICE_DAILY"|"WEEKLY", "startDate": "YYYY-MM-DD", "durationDays": int }
            3. schedule_health_checkup: { "checkupType": string, "checkupDate": "YYYY-MM-DD", "checkupTime": "HH:mm", "notes": string }
            4. find_nearest_hospitals: { "query": string, "isGovernmentOnly": boolean, "radiusKm": int }
            5. navigate_to_hospital: { "hospitalName": string }
            6. call_hospital_or_doctor: { "hospitalName": string, "phoneNumber": string }
            7. trigger_emergency_sos: { "reason": string }
            8. call_108_ambulance: {}
            9. query_medical_reports: { "query": string, "metric": string }
            10. get_patient_health_summary: {}
            11. sync_reports_to_cloud: {}
            12. switch_active_sim: { "slotIndex": 0 | 1 }
            13. change_app_language: { "language": "en" | "te" | "hi" }
            14. open_app_screen: { "screen": "HOME" | "HOSPITALS" | "MAP" | "MEDICATION" | "REMINDERS" | "REPORTS" | "PROFILE" | "SETTINGS" | "EMERGENCY" }
            15. get_active_medications: {}
            16. get_upcoming_appointments: {}
            17. get_scheduled_checkups: {}
            18. mark_medication_taken: {}
            19. snooze_medication_reminder: { "minutes": int }
            20. general_health_consultation: { "prompt": string }
            21. auto_book_appointment: { "doctorName": string, "hospitalName": string, "specialization": string, "time": "HH:mm", "latitude": float, "longitude": float }

            OUTPUT STRICT JSON ONLY with this exact structure:
            {
              "tool": "<tool_name>",
              "arguments": { ... },
              "reasoningSteps": [
                "1. Understood user command in <language>",
                "2. Selected tool <tool_name>",
                "3. Extracted parameters: ..."
              ],
              "conversationalResponse": "<A warm, polite response strictly in ${targetLanguage.displayName} (${targetLanguage.nativeName}) confirming the action was executed>"
            }
        """.trimIndent()
    }

    private fun extractJsonBlock(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) return trimmed
        val codeBlockMatch = Regex("```(?:json)?\\s*([\\s\\S]*?)\\s*```").find(trimmed)
        if (codeBlockMatch != null) return codeBlockMatch.groupValues[1].trim()
        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1)
        }
        return ""
    }

    private fun parseMultilingualCommandOnDevice(
        query: String,
        targetLanguage: AppLanguage
    ): Triple<AgenticToolCall, List<String>, String> {
        val lower = query.lowercase().trim()
        val steps = mutableListOf<String>()
        steps.add("Analyzing voice command: \"$query\"")

        // 0. TIP / DIRECT SEARCH GROUNDED GUIDANCE
        if (lower.startsWith("tip") || lower.startsWith("tips") || lower.contains("tip :") || lower.contains("tips :")) {
            steps.add("Identified Tip / Search Grounded Guidance Query -> Routing to General Health Consultation")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.GENERAL_HEALTH_CONSULTATION,
                arguments = mapOf("prompt" to query),
                confidence = 0.99f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 1. EMERGENCY SOS / 108
        if (lower.contains("emergency") || lower.contains("108") || lower.contains("112") ||
            lower.contains("sos") || lower.contains("అత్యవసరం") || lower.contains("ఆపద") ||
            lower.contains("आपातकाल") || lower.contains("एम्बुलेंस") || lower.contains("ambulance") ||
            lower.contains("heart attack") || lower.contains("గుండెపోటు") || lower.contains("హార్ట్ ఎటాక్")
        ) {
            steps.add("Detected Emergency Critical Keyword -> Routing to Emergency Dispatch 108")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.TRIGGER_EMERGENCY_SOS,
                arguments = mapOf("reason" to query),
                confidence = 0.99f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 2. APPOINTMENT SCHEDULING VS BOOKING
        if (lower.contains("appointment") || lower.contains("అపాయింట్‌మెంట్") || lower.contains("అపాయింట్మెంట్") ||
            lower.contains("అపాయింట్‌") || lower.contains("అపాయింట్") || lower.contains("अपॉइंटमेंट") || lower.contains("बुक") ||
            (lower.contains("doctor") && (lower.contains("book") || lower.contains("schedule") || lower.contains("కలవాలి") || lower.contains("చూపించాలి") || lower.contains("చూడాలి")))
        ) {
            val isBooking = lower.contains("book") || lower.contains("booking") || lower.contains("బుక్") || lower.contains("बुक")
            val doctor = extractDoctorName(query)
            val hospital = extractHospitalName(query)
            val specialty = extractSpecialty(query)
            val date = extractDate(query)
            val time = extractTime(query)

            if (isBooking) {
                steps.add("Identified Intent: Book an appointment (Auto Book with Patient Profile)")
                val tool = AgenticToolCall(
                    toolType = AgenticToolType.AUTO_BOOK_APPOINTMENT,
                    arguments = mapOf(
                        "doctorName" to doctor,
                        "hospitalName" to hospital,
                        "specialization" to specialty,
                        "time" to time,
                        "date" to date
                    ),
                    confidence = 0.96f,
                    rawQuery = query,
                    detectedLanguage = targetLanguage
                )
                return Triple(tool, steps, "")
            } else {
                steps.add("Identified Intent: Add a reminder for doctor appointment")
                val tool = AgenticToolCall(
                    toolType = AgenticToolType.SCHEDULE_DOCTOR_APPOINTMENT,
                    arguments = mapOf(
                        "doctorName" to doctor,
                        "hospitalClinicName" to hospital,
                        "specialty" to specialty,
                        "appointmentDate" to date,
                        "appointmentTime" to time,
                        "notes" to "Scheduled via Agentic AI Voice Command"
                    ),
                    confidence = 0.95f,
                    rawQuery = query,
                    detectedLanguage = targetLanguage
                )
                return Triple(tool, steps, "")
            }
        }

        // 3. MEDICATION REMINDER
        if (lower.contains("medicine") || lower.contains("medication") || lower.contains("tablet") ||
            lower.contains("pill") || lower.contains("మందు") || lower.contains("మాత్ర") ||
            lower.contains("టాబ్లెట్") || lower.contains("దవా") || lower.contains("दवा") ||
            lower.contains("गोली") || (lower.contains("reminder") && !lower.contains("checkup")) ||
            lower.contains("అలారం") || lower.contains("अलार्म")
        ) {
            steps.add("Identified Intent: Add Medication Reminder & Alarm")
            val medicine = extractMedicineName(query)
            val dosage = extractDosage(query)
            val time = extractTime(query)
            val freq = if (lower.contains("twice") || lower.contains("రెండుసార్లు") || lower.contains("दो बार")) "TWICE_DAILY" else "DAILY"

            steps.add("Extracted: Medicine=$medicine, Dosage=$dosage, Daily Time=$time, Frequency=$freq")

            val tool = AgenticToolCall(
                toolType = AgenticToolType.ADD_MEDICATION_REMINDER,
                arguments = mapOf(
                    "medicineName" to medicine,
                    "dosage" to dosage,
                    "timeString" to time,
                    "frequency" to freq,
                    "startDate" to SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                ),
                confidence = 0.95f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 4. HEALTH CHECKUP / LAB TEST
        if (lower.contains("checkup") || lower.contains("test") || lower.contains("చెకప్") ||
            lower.contains("పరీక్ష") || lower.contains("బ్లడ్ టెస్ట్") || lower.contains("రక్త పరీక్ష") ||
            lower.contains("जांच") || lower.contains("चेकअप") || lower.contains("टेस्ट") ||
            lower.contains("hba1c") || lower.contains("mri") || lower.contains("ecg") || lower.contains("x-ray")
        ) {
            steps.add("Identified Intent: Schedule Health Checkup / Lab Investigation")
            val checkupType = extractCheckupType(query)
            val date = extractDate(query)
            val time = extractTime(query)

            steps.add("Extracted: Checkup=$checkupType, Date=$date, Time=$time")

            val tool = AgenticToolCall(
                toolType = AgenticToolType.SCHEDULE_HEALTH_CHECKUP,
                arguments = mapOf(
                    "checkupType" to checkupType,
                    "checkupDate" to date,
                    "checkupTime" to time
                ),
                confidence = 0.95f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 5. QUERY MEDICAL REPORTS
        if (lower.contains("report") || lower.contains("రిపోర్ట్") || lower.contains("రిపోర్టు") ||
            lower.contains("డాక్యుమెంట్") || lower.contains("रिपोर्ट") || lower.contains("sugar") ||
            lower.contains("షుగర్") || lower.contains("షుగరు") || lower.contains("బీపీ") ||
            lower.contains("bp") || lower.contains("cholesterol") || lower.contains("కొలెస్ట్రాల్")
        ) {
            steps.add("Identified Intent: Query Medical Reports & Scanned Vault")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.QUERY_MEDICAL_REPORTS,
                arguments = mapOf("query" to query),
                confidence = 0.94f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 6. FIND NEAREST HOSPITALS / NAVIGATION
        if (lower.contains("hospital") || lower.contains("clinic") || lower.contains("ఆసుపత్రి") ||
            lower.contains("హాస్పిటల్") || lower.contains("అస్పత్రి") || lower.contains("अस्पताल") ||
            lower.contains("दावाखाना") || lower.contains("route") || lower.contains("దారి") ||
            lower.contains("రస్తా") || lower.contains("రాస్తా") || lower.contains("రా మార్గం") || lower.contains("नक्शा")
        ) {
            val isGovt = lower.contains("govt") || lower.contains("government") || lower.contains("ప్రభుత్వ") || lower.contains("सरकारी")
            val isNavigate = lower.contains("navigate") || lower.contains("route") || lower.contains("directions") || lower.contains("తీసుకెళ్ళు") || lower.contains("దారి చూడు") || lower.contains("रास्ता")

            val toolType = if (isNavigate) AgenticToolType.NAVIGATE_TO_HOSPITAL else AgenticToolType.FIND_NEAREST_HOSPITALS
            steps.add("Identified Intent: ${toolType.toolName} (Government=$isGovt)")

            val tool = AgenticToolCall(
                toolType = toolType,
                arguments = mapOf(
                    "query" to query,
                    "isGovernmentOnly" to isGovt.toString()
                ),
                confidence = 0.93f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 7. CALL HOSPITAL OR DOCTOR
        if (lower.contains("call") || lower.contains("dial") || lower.contains("ఫోన్ చేయి") ||
            lower.contains("కాల్ చేయి") || lower.contains("డయల్ చేయి") || lower.contains("ఫొన్") ||
            lower.contains("కాల్") || lower.contains("ఫోన్") || lower.contains("कॉल") ||
            lower.contains("डायल") || lower.contains("फोन")
        ) {
            steps.add("Identified Intent: Call Hospital or Doctor")
            val name = extractDoctorName(query).replace("Dr. ", "")
            steps.add("Target Name Extracted: $name")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.CALL_HOSPITAL_OR_DOCTOR,
                arguments = mapOf("doctorName" to name, "hospitalName" to name),
                confidence = 0.96f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 8. SIM SWITCHING
        if (lower.contains("sim") || lower.contains("సిమ్") || lower.contains("సిం") || lower.contains("सिम")) {
            val slot = if (lower.contains("2") || lower.contains("రెండవ") || lower.contains("दूसरा")) 1 else 0
            steps.add("Identified Intent: Switch Active SIM to SIM ${slot + 1}")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.SWITCH_ACTIVE_SIM,
                arguments = mapOf("slotIndex" to slot.toString()),
                confidence = 0.96f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 8. SCREEN NAVIGATION
        if (lower.contains("open") || lower.contains("తెరువు") || lower.contains("చూపించు") || lower.contains("खोलो")) {
            val targetScreen = when {
                lower.contains("profile") || lower.contains("ప్రొఫైల్") || lower.contains("प्रोफ़ाइल") -> "PROFILE"
                lower.contains("report") || lower.contains("రిపోర్ట్") || lower.contains("रिपोर्ट") -> "REPORTS"
                lower.contains("map") || lower.contains("మ్యాప్") || lower.contains("नक्शा") -> "MAP"
                lower.contains("medication") || lower.contains("మందులు") || lower.contains("दवाएं") -> "MEDICATION"
                lower.contains("appointment") || lower.contains("reminder") || lower.contains("రిమైండర్") -> "REMINDERS"
                lower.contains("emergency") || lower.contains("అత్యవసరం") || lower.contains("आपातकाल") -> "EMERGENCY"
                lower.contains("setting") || lower.contains("సెట్టింగ్") || lower.contains("सेटिंग") -> "SETTINGS"
                else -> "HOME"
            }
            steps.add("Identified Intent: Direct Screen Navigation to $targetScreen")
            val tool = AgenticToolCall(
                toolType = AgenticToolType.OPEN_APP_SCREEN,
                arguments = mapOf("screen" to targetScreen),
                confidence = 0.95f,
                rawQuery = query,
                detectedLanguage = targetLanguage
            )
            return Triple(tool, steps, "")
        }

        // 9. GENERAL CONSULTATION / DEFAULT
        steps.add("General Health Triage & Guidance")
        val tool = AgenticToolCall(
            toolType = AgenticToolType.GENERAL_HEALTH_CONSULTATION,
            arguments = mapOf("prompt" to query),
            confidence = 0.90f,
            rawQuery = query,
            detectedLanguage = targetLanguage
        )
        return Triple(tool, steps, "")
    }

    private fun extractDoctorName(text: String): String {
        val drPattern = Regex("(?:Dr\\.?|Doctor|డాక్టర్|डॉक्टर)\\s+([A-Za-z\\u0C00-\\u0C7F\\u0900-\\u097F]+(?:\\s+[A-Za-z\\u0C00-\\u0C7F\\u0900-\\u097F]+)?)", RegexOption.IGNORE_CASE)
        val match = drPattern.find(text)
        return if (match != null) {
            "Dr. " + match.groupValues[1].replace(Regex("^(?:Dr\\.?|Doctor)\\s*", RegexOption.IGNORE_CASE), "").trim()
        } else {
            "Unknown"
        }
    }

    private fun extractHospitalName(text: String): String {
        val hospPattern = Regex("([A-Za-z\\u0C00-\\u0C7F\\u0900-\\u097F]+(?:\\s+[A-Za-z\\u0C00-\\u0C7F\\u0900-\\u097F]+)?)\\s+(?:Hospital|Clinic|Care|హాస్పిటల్|ఆసుపత్రి|अस्पताल)", RegexOption.IGNORE_CASE)
        val match = hospPattern.find(text)
        return if (match != null) {
            "${match.groupValues[1].trim()} Hospital"
        } else {
            "Unknown"
        }
    }

    private fun extractSpecialty(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("cardio") || lower.contains("గుండె") || lower.contains("हृदय") -> "Cardiologist"
            lower.contains("ortho") || lower.contains("ఎముకల") || lower.contains("हड्डी") -> "Orthopedist"
            lower.contains("derma") || lower.contains("చర్మ") || lower.contains("त्वचा") || lower.contains("skin") -> "Dermatologist"
            lower.contains("pedia") || lower.contains("పిల్లల") || lower.contains("बाल") -> "Pediatrician"
            lower.contains("neuro") || lower.contains("నరాల") || lower.contains("न्यूरो") -> "Neurologist"
            lower.contains("gynec") || lower.contains("స్త్రీల") || lower.contains("महिला") -> "Gynecologist"
            lower.contains("dental") || lower.contains("దంత") || lower.contains("दांत") -> "Dentist"
            lower.contains("eye") || lower.contains("కంటి") || lower.contains("नेत्र") -> "Ophthalmologist"
            else -> "Unknown"
        }
    }

    private fun extractMedicineName(text: String): String {
        val medPattern = Regex("(?:medicine|tablet|pill|మందు|మాత్ర|दवा|గోలీ|for)\\s+([A-Za-z0-9\\-]+)", RegexOption.IGNORE_CASE)
        val match = medPattern.find(text)
        if (match != null && match.groupValues[1].length > 2) {
            return match.groupValues[1].trim().replaceFirstChar { it.uppercase() }
        }
        val words = text.split(" ")
        for (w in words) {
            if (w.lowercase() in listOf("metformin", "paracetamol", "telmisartan", "atorvastatin", "pantoprazole", "amoxicillin", "cetirizine", "azithromycin", "insulin", "aspirin")) {
                return w.replaceFirstChar { it.uppercase() }
            }
        }
        return "Metformin 500mg"
    }

    private fun extractDosage(text: String): String {
        val mgPattern = Regex("(\\d+\\s*(?:mg|ml|mcg|tablets?|మాత్రలు?|గోలీ))", RegexOption.IGNORE_CASE)
        val match = mgPattern.find(text)
        return match?.groupValues?.get(1)?.trim() ?: "1 Tablet"
    }

    private fun extractCheckupType(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("sugar") || lower.contains("షుగర్") || lower.contains("मधुमेह") -> "Fasting & Post-Prandial Blood Sugar Test"
            lower.contains("blood") || lower.contains("రక్త") || lower.contains("रक्त") -> "Complete Blood Count (CBC) Panel"
            lower.contains("thyroid") || lower.contains("థైరాయిడ్") || lower.contains("थायराइड") -> "Thyroid Profile (T3, T4, TSH)"
            lower.contains("lipid") || lower.contains("cholesterol") || lower.contains("కొలెస్ట్రాల్") -> "Complete Lipid Profile"
            lower.contains("ecg") || lower.contains("ఈసీజీ") -> "12-Lead Electrocardiogram (ECG)"
            lower.contains("kidney") || lower.contains("మూత్రపిండాల") || lower.contains("गुर्दे") -> "Renal Function Test (RFT/KFT)"
            lower.contains("liver") || lower.contains("కాలేయ") || lower.contains("लिवर") -> "Liver Function Panel (LFT)"
            else -> "Full Body Preventive Health Checkup"
        }
    }

    private fun extractDate(text: String): String {
        val lower = text.lowercase()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        return when {
            lower.contains("today") || lower.contains("ఈరోజు") || lower.contains("आज") -> sdf.format(cal.time)
            lower.contains("tomorrow") || lower.contains("రేపు") || lower.contains("कल") -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                sdf.format(cal.time)
            }
            lower.contains("day after") || lower.contains("ఎల్లుండి") || lower.contains("परसों") -> {
                cal.add(Calendar.DAY_OF_YEAR, 2)
                sdf.format(cal.time)
            }
            lower.contains("next week") || lower.contains("వచ్చే వారం") || lower.contains("अगले हफ्ते") -> {
                cal.add(Calendar.DAY_OF_YEAR, 7)
                sdf.format(cal.time)
            }
            else -> {
                val explicit = Regex("(\\d{4}-\\d{2}-\\d{2})").find(text)
                if (explicit != null) explicit.groupValues[1] else "Unknown"
            }
        }
    }

    private fun extractTime(text: String): String {
        val clean = text.trim()
        val amPmMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(?:AM|PM|am|pm|గంటలకు|బజే|बजे)", RegexOption.IGNORE_CASE).find(clean)
        if (amPmMatch != null) {
            var hour = amPmMatch.groupValues[1].toInt()
            val min = amPmMatch.groupValues[2].ifBlank { "00" }
            val isPm = clean.contains("PM", ignoreCase = true) || clean.contains("సాయంత్రం", ignoreCase = true) || clean.contains("शाम", ignoreCase = true)
            if (isPm && hour < 12) hour += 12
            return String.format(Locale.US, "%02d:%s", hour, min)
        }

        val numOnly = Regex("(\\d{1,2})\\s*(?:గంటలకు|బజే|बजे|o'clock|hours?)", RegexOption.IGNORE_CASE).find(clean)
        if (numOnly != null) {
            val hour = numOnly.groupValues[1].toInt().coerceIn(0, 23)
            return String.format(Locale.US, "%02d:00", hour)
        }

        return "Unknown"
    }

    companion object {
        private const val TAG = "AgenticAIEngine"
    }
}
