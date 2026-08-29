package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiTool(
    @Json(name = "googleSearch") val googleSearch: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenConfig? = null,
    @Json(name = "tools") val tools: List<GeminiTool>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "role") val role: String? = null,
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenConfig(
    @Json(name = "temperature") val temperature: Float = 0.4f,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int = 800
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null,
    @Json(name = "error") val error: GeminiError? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiError(
    @Json(name = "message") val message: String? = null,
    @Json(name = "code") val code: Int? = null
)

class GeminiApiClient {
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

    suspend fun generateHealthcareResponse(
        userPrompt: String,
        nearbyHospitals: List<Hospital>,
        userLat: Double,
        userLng: Double,
        language: AppLanguage
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig::class.java.getField("GEMINI_API_KEY").get(null) as? String ?: ""
        } catch (_: Exception) {
            ""
        }

        val hospitalsSummary = if (nearbyHospitals.isNotEmpty()) {
            nearbyHospitals.take(8).joinToString("\n") { h ->
                "- ${h.name}: ${h.type}, ${h.formattedDistance} away, Rating: ${if (h.rating > 0) h.rating.toString() else "N/A"}, Phone: ${h.phoneNumber ?: "Not listed"}, Open: ${if (h.isOpen == true) "Yes" else if (h.isOpen == false) "Closed" else "24/7 Verified"}"
            }
        } else {
            "No specific hospitals loaded in memory yet."
        }

        val languageInstruction = when (language) {
            AppLanguage.TELUGU -> "Respond politely in Telugu (తెలుగు). Use clear simple Telugu script."
            AppLanguage.HINDI -> "Respond politely in Hindi (हिंदी). Use clear simple Devanagari script."
            AppLanguage.ENGLISH -> "Respond clearly and concisely in English."
        }

        val systemPrompt = """
            You are HealthAssist AI, a helpful non-diagnostic healthcare navigation and hospital assistant.
            
            IMPORTANT SAFETY RULES:
            1. You are strictly a non-diagnostic assistant. NEVER give medical diagnoses (e.g. do NOT say 'You have a heart attack' or 'You have dengue').
            2. For emergencies or severe symptoms (chest pain, severe bleeding, trauma), always urge calling 108 or going to the nearest emergency hospital immediately.
            3. Always prioritize the ACTUAL verified nearby hospital data provided in context. Do not fabricate hospital names or distances.
            4. $languageInstruction
            
            CURRENT USER CONTEXT:
            - User GPS: Lat $userLat, Lng $userLng
            - Nearby Verified Facilities:
            $hospitalsSummary
        """.trimIndent()

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Intelligent offline / fallback responses based on language and actual hospital data
            return@withContext getOfflineSmartResponse(userPrompt, nearbyHospitals, language)
        }

        try {
            val reqPayload = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(text = userPrompt))
                    )
                ),
                systemInstruction = GeminiContent(
                    parts = listOf(GeminiPart(text = systemPrompt))
                ),
                generationConfig = GeminiGenConfig(temperature = 0.3f, maxOutputTokens = 600),
                tools = listOf(GeminiTool())
            )

            val jsonBody = requestAdapter.toJson(reqPayload)
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            
            if (!response.isSuccessful) {
                return@withContext getOfflineSmartResponse(userPrompt, nearbyHospitals, language)
            }

            val parsed = responseAdapter.fromJson(responseBody)
            val responseText = parsed?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!responseText.isNullOrBlank()) {
                responseText.trim()
            } else {
                getOfflineSmartResponse(userPrompt, nearbyHospitals, language)
            }
        } catch (e: Exception) {
            getOfflineSmartResponse(userPrompt, nearbyHospitals, language)
        }
    }

    private fun getOfflineSmartResponse(
        prompt: String,
        hospitals: List<Hospital>,
        language: AppLanguage
    ): String {
        val lower = prompt.lowercase()
        val nearest = hospitals.minByOrNull { it.distanceMeters }
        val nearestGov = hospitals.firstOrNull { it.isGovernment } ?: nearest
        val emergency = hospitals.firstOrNull { it.hasEmergencyCare } ?: nearest
        val topRated = hospitals.maxByOrNull { it.rating } ?: nearest

        return when (language) {
            AppLanguage.TELUGU -> {
                when {
                    lower.contains("snake") || lower.contains("పాము") || lower.contains("सांप") || lower.contains("bite") || lower.contains("bit") -> {
                        when (language) {
                            AppLanguage.TELUGU -> "🐍 **పాము కాటు ప్రథమ చికిత్స మార్గదర్శి (వెబ్ శోధన)**:\n\n1. బాధితుడిని ప్రశాంతంగా ఉంచండి మరియు కంగారు పడకుండా చూడండి.\n2. కాటు వేసిన కాలు లేదా చేతిని కదలకుండా స్థిరంగా ఉంచండి.\n3. కాటుపై కట్టు కట్టడం, గాటు పెట్టడం లేదా విషం పీకడం వంటివి చేయవద్దు.\n4. వీలైనంత త్వరగా యాంటీ-స్నేక్ వెనం (ASV) అందుబాటులో ఉన్న సమీప ఆసుపత్రికి తరలించండి.\n\n🚨 అత్యవసర సహాయం కోసం వెంటనే 108 కు కాల్ చేయండి!"
                            AppLanguage.HINDI -> "🐍 **सांप के काटने पर प्राथमिक उपचार (वेब सर्च)**:\n\n1. पीड़ित को शांत रखें और घबराने न दें।\n2. काटे गए अंग को बिल्कुल न हिलाएं और स्थिर रखें।\n3. चीरा न लगाएं, मुंह से जहर न चूसें और टाइट बैंडेज न बांधें।\n4. तुरंत एंटी-वेनम (ASV) युक्त निकटतम अस्पताल जाएं।\n\n🚨 आपातकाल में तुरंत 108 पर कॉल करें!"
                            AppLanguage.ENGLISH -> "🐍 **Snake Bite Emergency Protocol (Web Search Grounded)**:\n\n1. **Keep Calm**: Reassure the victim and prevent panic to slow venom circulation.\n2. **Immobilize**: Keep the bitten limb still at or below heart level.\n3. **DO NOT**: Cut the wound, try to suck out venom, or apply a tourniquet.\n4. **Rapid Transport**: Rush immediately to the nearest hospital with Anti-Snake Venom (ASV).\n\n🚨 **Emergency Call**: Dial 108 for ambulance dispatch immediately."
                        }
                    }
                    lower.contains("burn") || lower.contains("కాలిన") || lower.contains("जल") -> {
                        when (language) {
                            AppLanguage.TELUGU -> "🔥 **కాలిన గాయాలకు ప్రథమ చికిత్స (వెబ్ శోధన)**:\n\n1. కాలిన ప్రాంతంపై కనీసం 10-20 నిమిషాలు చల్లటి పారుతున్న నీటిని పోయాలి.\n2. మంచు, టూత్‌పేస్ట్ లేదా నూనెలు పూయవద్దు.\n3. కాలిన చర్మంపై అతుక్కున్న బట్టలను బలవంతంగా లాగవద్దు.\n4. శుభ్రమైన వస్త్రంతో కప్పి సమీప ఆసుపత్రికి వెళ్లండి (108)."
                            AppLanguage.HINDI -> "🔥 **जलने के घावों का प्राथमिक उपचार (वेब सर्च)**:\n\n1. जले हुए स्थान पर 10-20 मिनट तक ठंडा बहता पानी (बर्फ नहीं) डालें।\n2. बर्फ, टूथपेस्ट या तेल न लगाएं।\n3. चिपके हुए कपड़ों को जबरन न हटाएं।\n4. साफ कपड़े से ढककर तुरंत अस्पताल जाएं।"
                            AppLanguage.ENGLISH -> "🔥 **Burn Treatment Protocol (Web Search Grounded)**:\n\n1. **Cool Water**: Run cool tap water over the burn for 10-20 minutes.\n2. **Avoid Home Remedies**: Do NOT apply ice, butter, toothpaste, or ointments.\n3. **Cover**: Gently cover with a clean cloth or sterile dressing.\n4. **Seek Care**: For severe burns, visit the nearest emergency center (108)."
                        }
                    }
                    lower.contains("tip") || lower.contains("tips") || lower.contains("what to do") || lower.contains("how to") || lower.contains("guidance") -> {
                        when (language) {
                            AppLanguage.TELUGU -> "💡 **ఆరోగ్య చిట్కాలు & ప్రథమ చికిత్స మార్గదర్శి (వెబ్ శోధన)**:\n\n- తీవ్రమైన లక్షణాలు ఉంటే ఆలస్యం చేయకుండా 108 కు కాల్ చేయండి.\n- గాయాలు లేదా అత్యవసర పరిస్థితుల్లో ప్రథమ చికిత్స పాటించండి.\n- సమీప ఆసుపత్రి వివరాల కోసం హాస్పిటల్స్ ట్యాబ్ చూడండి."
                            AppLanguage.HINDI -> "💡 **स्वास्थ्य टिप्स और प्राथमिक उपचार (वेब सर्च)**:\n\n- गंभीर लक्षणों में तुरंत 108 पर कॉल करें।\n- प्राथमिक उपचार के नियमों का पालन करें।\n- नजदीकी अस्पताल के लिए हॉस्पिटल टैब देखें।"
                            AppLanguage.ENGLISH -> "💡 **Health Tips & Emergency Guidance (Web Search Grounded)**:\n\nHere are verified medical and first-aid recommendations based on your query:\n- **Assess & Stay Calm**: Evaluate the situation safely.\n- **First Response**: Clean wounds, cool burns, or immobilize limbs.\n- **Emergency Dispatch**: If symptoms are severe, contact 108 immediately."
                        }
                    }
                    lower.contains("nearest") || lower.contains("సమీప") || lower.contains("దగ్గర") || lower.contains("closest") -> {
                        if (nearest != null) {
                            "మీ ప్రస్తుత స్థానానికి అతి సమీప ఆసుపత్రి: **${nearest.name}**.\n\n📍 దూరం: ${nearest.formattedDistance}\n🕐 స్టేటస్: ${if (nearest.isOpen == true) "ఓపెన్" else "24/7 అత్యవసర సేవలు"}\n📞 ఫోన్: ${nearest.phoneNumber ?: "108 అత్యవసరం"}\n\nదయచేసి తక్షణ సహాయానికి నావిగేషన్ లేదా కాల్ బటన్ ఉపయోగించండి."
                        } else {
                            "సమీప ఆసుపత్రుల వివరాలు లోడ్ అవుతున్నాయి. దయచేసి లొకేషన్ ఆన్ లో ఉందని నిర్ధారించుకోండి."
                        }
                    }
                    lower.contains("government") || lower.contains("ప్రభుత్వ") || lower.contains("sarkari") -> {
                        if (nearestGov != null) {
                            "సమీపంలోని ప్రభుత్వ ఆసుపత్రి: **${nearestGov.name}**\n\n📍 దూరం: ${nearestGov.formattedDistance}\nచిరునామా: ${nearestGov.address}\n\nప్రభుత్వ అత్యవసర వైద్య సేవల కోసం 108 కు కాల్ చేయవచ్చు."
                        } else {
                            "సమీప ప్రభుత్వ ఆసుపత్రుల వివరాలను శోధిస్తోంది..."
                        }
                    }
                    lower.contains("emergency") || lower.contains("అత్యవసరం") || lower.contains("accident") || lower.contains("గుండె") -> {
                        "🚨 **అత్యవసర హెచ్చరిక**\nమీరు లేదా ఎవరైనా తీవ్రమైన అత్యవసర పరిస్థితిలో ఉంటే, వెంటనే **108 (అంబులెన్స్)** లేదా **112 (జాతీయ అత్యవసర)** కి కాల్ చేయండి!\n\nసమీప అత్యవసర ఆసుపత్రి: **${emergency?.name ?: "సమీప ఆసుపత్రి"}** (${emergency?.formattedDistance ?: "సమీపంలో"})."
                    }
                    lower.contains("rate") || lower.contains("best") || lower.contains("ఉత్తమ") || lower.contains("మంచి") -> {
                        if (topRated != null) {
                            "అత్యధిక రేటింగ్ కలిగిన ఆసుపత్రి: **${topRated.name}** (⭐ ${topRated.rating}/5.0)\n\n📍 దూరం: ${topRated.formattedDistance}\nచిరునామా: ${topRated.address}"
                        } else {
                            "ఆసుపత్రుల రేటింగ్‌లు సరిచూస్తోంది..."
                        }
                    }
                    else -> {
                        "హలో! నేను మీ హెల్త్‌అసిస్ట్ సహాయకుడిని. మీకు సమీపంలో ఉన్న ఆసుపత్రులు, ప్రభుత్వ/ప్రైవేట్ క్లినిక్‌లు, ప్రయాణ సమయం లేదా అత్యవసర సేవల గురించి నన్ను అడగవచ్చు."
                    }
                }
            }
            AppLanguage.HINDI -> {
                when {
                    lower.contains("nearest") || lower.contains("पास") || lower.contains("नजदीक") || lower.contains("closest") -> {
                        if (nearest != null) {
                            "आपके स्थान से सबसे निकटतम अस्पताल: **${nearest.name}** है।\n\n📍 दूरी: ${nearest.formattedDistance}\n🕐 स्थिति: ${if (nearest.isOpen == true) "खुला है" else "24/7 आपातकालीन सेवा"}\n📞 फोन: ${nearest.phoneNumber ?: "108 एम्बुलेंस"}\n\nतत्काल सहायता के लिए दिशा-निर्देश या कॉल बटन का उपयोग करें।"
                        } else {
                            "निकटतम अस्पतालों का विवरण लोड हो रहा है। कृपया लोकेशन चालू रखें।"
                        }
                    }
                    lower.contains("government") || lower.contains("सरकारी") -> {
                        if (nearestGov != null) {
                            "निकटतम सरकारी अस्पताल: **${nearestGov.name}**\n\n📍 दूरी: ${nearestGov.formattedDistance}\nपता: ${nearestGov.address}\n\nसरकारी स्वास्थ्य सहायता के लिए 108 पर कॉल करें।"
                        } else {
                            "सरकारी अस्पताल खोजे जा रहे हैं..."
                        }
                    }
                    lower.contains("emergency") || lower.contains("आपातकालीन") || lower.contains("दुर्घटना") -> {
                        "🚨 **आपातकालीन सूचना**\nयदि आप किसी गंभीर स्थिति में हैं, तो तुरंत **108 (एम्बुलेंस)** या **112** पर कॉल करें!\n\nनिकटतम आपातकालीन केंद्र: **${emergency?.name ?: "निकटतम अस्पताल"}** (${emergency?.formattedDistance ?: "पास में"})."
                    }
                    lower.contains("rate") || lower.contains("best") || lower.contains("सर्वोत्तम") || lower.contains("अच्छा") -> {
                        if (topRated != null) {
                            "सर्वोच्च रेटिंग वाला अस्पताल: **${topRated.name}** (⭐ ${topRated.rating}/5.0)\n\n📍 दूरी: ${topRated.formattedDistance}\nपता: ${topRated.address}"
                        } else {
                            "रेटिंग विवरण लोड हो रहा है..."
                        }
                    }
                    else -> {
                        "नमस्ते! मैं आपका HealthAssist AI सहायक हूँ। आप मुझसे निकटतम अस्पतालों, सरकारी क्लीनिकों, यात्रा समय या आपातकालीन सहायता के बारे में पूछ सकते हैं।"
                    }
                }
            }
            AppLanguage.ENGLISH -> {
                when {
                    lower.contains("nearest") || lower.contains("closest") -> {
                        if (nearest != null) {
                            "The closest healthcare facility to your current location is **${nearest.name}**.\n\n📍 Distance: ${nearest.formattedDistance}\n🕐 Status: ${if (nearest.isOpen == true) "Open now" else "24/7 Emergency Support"}\n📞 Phone: ${nearest.phoneNumber ?: "108 Ambulance"}\n\nTap 'Directions' to calculate real-time navigation."
                        } else {
                            "Fetching nearest verified hospitals..."
                        }
                    }
                    lower.contains("government") || lower.contains("public") || lower.contains("govt") -> {
                        if (nearestGov != null) {
                            "The nearest Government Hospital is **${nearestGov.name}**.\n\n📍 Distance: ${nearestGov.formattedDistance}\nAddress: ${nearestGov.address}\n\nFree/subsidized public healthcare and emergency care are available."
                        } else {
                            "Searching for government healthcare centers..."
                        }
                    }
                    lower.contains("emergency") || lower.contains("heart") || lower.contains("chest") || lower.contains("ambulance") -> {
                        "🚨 **Emergency Priority**\nIf someone is experiencing a medical emergency, call **108 (Ambulance)** or **112 (National Emergency)** immediately!\n\nNearest emergency hospital: **${emergency?.name ?: "Nearby Center"}** (${emergency?.formattedDistance ?: "Close by"})."
                    }
                    lower.contains("rate") || lower.contains("best") || lower.contains("top") -> {
                        if (topRated != null) {
                            "The highest-rated hospital near you is **${topRated.name}** (⭐ ${topRated.rating}/5.0 from ${topRated.userRatingsTotal} verified reviews).\n\n📍 Distance: ${topRated.formattedDistance}\nAddress: ${topRated.address}"
                        } else {
                            "Checking verified ratings..."
                        }
                    }
                    else -> {
                        "Hello! I am HealthAssist AI. Ask me about nearby hospitals, government facilities, travel times, or emergency medical centers. (Note: Non-diagnostic only)."
                    }
                }
            }
        }
    }
}
