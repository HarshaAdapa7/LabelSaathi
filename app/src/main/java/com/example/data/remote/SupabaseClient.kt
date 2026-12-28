package com.example.data.remote

import com.example.BuildConfig
import com.example.data.entity.AppointmentEntity
import com.example.data.entity.CheckupEntity
import com.example.data.entity.MedicationEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SecureSessionStore
import com.example.data.model.Doctor
import com.example.data.model.ExtractedFinding
import com.example.data.model.PatientProfileSummary
import com.example.data.model.ScannedMedicalDoc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class SupabaseSession(
    val accessToken: String,
    val email: String,
    val userId: String = "",
    val refreshToken: String = "",
    val expiresAtMs: Long = 0L
)

class SupabaseClient(
    private val prefsManager: PreferencesManager,
    private val sessionStore: SecureSessionStore? = null
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var currentSession: SupabaseSession? = sessionStore?.loadSession()

    private val _currentUserEmail = MutableStateFlow<String?>(currentSession?.email)
    val currentUserEmail: StateFlow<String?> = _currentUserEmail.asStateFlow()

    fun isSignedIn(): Boolean = !currentSession?.accessToken.isNullOrBlank() || !currentSession?.refreshToken.isNullOrBlank()

    fun getCurrentUserId(): String = currentSession?.userId.orEmpty()

    fun getSupabaseUrl(): String {
        val saved = prefsManager.getSupabaseUrl().trim()
        val raw = if (saved.isNotBlank()) saved else readBuildConfigString("SUPABASE_URL")
        return raw.trim().trimEnd('/')
    }

    fun getSupabaseAnonKey(): String {
        val saved = prefsManager.getSupabaseAnonKey().trim()
        return if (saved.isNotBlank()) saved else readBuildConfigString("SUPABASE_ANON_KEY").trim()
    }

    fun isConfigured(): Boolean {
        val url = getSupabaseUrl()
        val key = getSupabaseAnonKey()
        return url.startsWith("https://") &&
            !url.contains("YOUR_SUPABASE_URL") &&
            key.isNotBlank() &&
            !key.contains("YOUR_SUPABASE_ANON_KEY")
    }

    fun signOut() {
        currentSession = null
        _currentUserEmail.value = null
        sessionStore?.clearSession()
    }

    private fun saveActiveSession(session: SupabaseSession) {
        currentSession = session
        _currentUserEmail.value = session.email
        sessionStore?.saveSession(session)
    }

    private fun parseSessionFromAuthJson(obj: JSONObject, fallbackEmail: String = ""): SupabaseSession? {
        val token = obj.optString("access_token")
        if (token.isBlank()) return null
        val refreshToken = obj.optString("refresh_token")
        val expiresInSec = obj.optLong("expires_in", 3600L)
        val expiresAtMs = System.currentTimeMillis() + (expiresInSec * 1000L)
        val userObj = obj.optJSONObject("user")
        val email = userObj?.optString("email").orEmpty().ifBlank { fallbackEmail }
        val userId = userObj?.optString("id").orEmpty().ifBlank { obj.optString("id") }
        return SupabaseSession(
            accessToken = token,
            email = email,
            userId = userId,
            refreshToken = refreshToken,
            expiresAtMs = expiresAtMs
        )
    }

    suspend fun refreshSessionIfNeeded(): Result<Unit> = withContext(Dispatchers.IO) {
        val session = currentSession ?: return@withContext Result.failure(IllegalStateException("Not signed in"))
        if (!SupabaseSyncMergeHelper.isTokenExpiringSoon(session.expiresAtMs)) {
            return@withContext Result.success(Unit)
        }
        if (session.refreshToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Session expired; please sign in again"))
        }
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase not configured"))
        }
        try {
            val payload = JSONObject().apply {
                put("refresh_token", session.refreshToken)
            }
            val request = Request.Builder()
                .url("${getSupabaseUrl()}/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", getSupabaseAnonKey())
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    signOut()
                    return@withContext Result.failure(IllegalStateException("Session refresh failed (${response.code})"))
                }
                val refreshed = parseSessionFromAuthJson(JSONObject(body), session.email)
                    ?: return@withContext Result.failure(IllegalStateException("Invalid refresh response"))
                saveActiveSession(refreshed)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readBuildConfigString(fieldName: String): String {
        return try {
            BuildConfig::class.java.getField(fieldName).get(null) as? String ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun baseRequestBuilder(url: String): Request.Builder {
        val apiKey = getSupabaseAnonKey()
        val builder = Request.Builder()
            .url(url)
            .addHeader("apikey", apiKey)
            .addHeader("Accept", "application/json")
        currentSession?.accessToken?.takeIf { it.isNotBlank() }?.let { jwt ->
            builder.addHeader("Authorization", "Bearer $jwt")
        }
        return builder
    }

    suspend fun signInWithEmailPassword(email: String, password: String): Result<SupabaseSession> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase URL/Key not configured"))
            }
            try {
                val payload = JSONObject().apply {
                    put("email", email.trim())
                    put("password", password)
                }
                val request = Request.Builder()
                    .url("${getSupabaseUrl()}/auth/v1/token?grant_type=password")
                    .addHeader("apikey", getSupabaseAnonKey())
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val msg = try {
                            JSONObject(body).optString("error_description")
                                .ifBlank { JSONObject(body).optString("msg", "Authentication failed (${response.code})") }
                        } catch (_: Exception) {
                            "Authentication failed (${response.code})"
                        }
                        return@withContext Result.failure(IllegalStateException(msg))
                    }
                    val session = parseSessionFromAuthJson(JSONObject(body), email.trim())
                        ?: return@withContext Result.failure(IllegalStateException("Missing access token in response"))
                    saveActiveSession(session)
                    Result.success(session)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun signUpWithEmailPassword(email: String, password: String): Result<String> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase URL/Key not configured"))
            }
            try {
                val payload = JSONObject().apply {
                    put("email", email.trim())
                    put("password", password)
                }
                val request = Request.Builder()
                    .url("${getSupabaseUrl()}/auth/v1/signup")
                    .addHeader("apikey", getSupabaseAnonKey())
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val msg = try {
                            JSONObject(body).optString("msg")
                                .ifBlank { JSONObject(body).optString("error_description", "Sign up failed (${response.code})") }
                        } catch (_: Exception) {
                            "Sign up failed (${response.code})"
                        }
                        return@withContext Result.failure(IllegalStateException(msg))
                    }
                    val session = parseSessionFromAuthJson(JSONObject(body), email.trim())
                    if (session != null) {
                        saveActiveSession(session)
                        Result.success("Account created and signed in as ${email.trim()}.")
                    } else {
                        Result.success("Account created! Please verify your email (${email.trim()}) before signing in.")
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun testConnection(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase URL/Key not configured"))
        }
        try {
            val request = baseRequestBuilder("${getSupabaseUrl()}/rest/v1/doctors?select=id&limit=1")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalStateException("Supabase returned HTTP ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertPatientProfile(profile: PatientProfileSummary): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val payload = JSONObject().apply {
                    put("phone_number", profile.activePhoneNumber)
                    put("full_name", profile.fullName)
                    put("selected_sim_slot", profile.selectedSimSlot)
                    put("blood_group", profile.bloodGroup)
                    put("age", profile.age)
                    put("gender", profile.gender)
                }
                postUpsert("patient_profiles", "phone_number", payload.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun upsertMedicalReports(
        patientPhone: String,
        docs: List<ScannedMedicalDoc>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase not configured"))
        }
        if (docs.isEmpty()) return@withContext Result.success(Unit)
        try {
            val arr = JSONArray()
            for (doc in docs) {
                val findingsArr = JSONArray()
                doc.findings.forEach { f ->
                    findingsArr.put(
                        JSONObject().apply {
                            put("testOrMetricName", f.testOrMetricName)
                            put("measuredValue", f.measuredValue)
                            put("normalReferenceRange", f.normalReferenceRange)
                            put("status", f.status)
                        }
                    )
                }
                arr.put(
                    JSONObject().apply {
                        put("id", doc.id)
                        put("patient_phone", patientPhone)
                        put("document_title", doc.documentTitle)
                        put("category", doc.category)
                        put("hospital_or_lab_name", doc.hospitalOrLabName)
                        put("prescribing_doctor", doc.prescribingDoctor)
                        put("extraction_date", doc.extractionDate)
                        put("ocr_confidence_percent", doc.ocrConfidencePercent.toDouble())
                        put("document_scan_url", doc.documentScanUrl)
                        put("clinical_diagnosis", doc.clinicalDiagnosis)
                        put("findings", findingsArr)
                        put("doctor_advice", doc.doctorAdvice)
                        put("raw_extracted_text", doc.rawExtractedText)
                    }
                )
            }
            postUpsert("medical_reports", "id", arr.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchMedicalReports(patientPhone: String): Result<List<ScannedMedicalDoc>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val encodedPhone = URLEncoder.encode(patientPhone, "UTF-8")
                val url = "${getSupabaseUrl()}/rest/v1/medical_reports?patient_phone=eq.$encodedPhone&order=updated_at.desc"
                val request = baseRequestBuilder(url).get().build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                    }
                    val arr = JSONArray(body)
                    val list = mutableListOf<ScannedMedicalDoc>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val findingsList = mutableListOf<ExtractedFinding>()
                        val fArr = obj.optJSONArray("findings")
                        if (fArr != null) {
                            for (j in 0 until fArr.length()) {
                                val fObj = fArr.optJSONObject(j) ?: continue
                                findingsList.add(
                                    ExtractedFinding(
                                        testOrMetricName = fObj.optString("testOrMetricName"),
                                        measuredValue = fObj.optString("measuredValue"),
                                        normalReferenceRange = fObj.optString("normalReferenceRange"),
                                        status = fObj.optString("status", "NORMAL")
                                    )
                                )
                            }
                        }
                        list.add(
                            ScannedMedicalDoc(
                                id = obj.optString("id"),
                                documentTitle = obj.optString("document_title"),
                                category = obj.optString("category", "LAB_REPORT"),
                                hospitalOrLabName = obj.optString("hospital_or_lab_name"),
                                prescribingDoctor = obj.optString("prescribing_doctor"),
                                extractionDate = obj.optString("extraction_date"),
                                ocrConfidencePercent = obj.optDouble("ocr_confidence_percent", 98.5).toFloat(),
                                documentScanUrl = obj.optString("document_scan_url"),
                                clinicalDiagnosis = obj.optString("clinical_diagnosis"),
                                findings = findingsList,
                                doctorAdvice = obj.optString("doctor_advice"),
                                rawExtractedText = obj.optString("raw_extracted_text")
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun upsertMedications(
        patientPhone: String,
        meds: List<MedicationEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase not configured"))
        }
        if (meds.isEmpty()) return@withContext Result.success(Unit)
        try {
            val arr = JSONArray()
            for (med in meds) {
                arr.put(
                    JSONObject().apply {
                        put("id", "${patientPhone}_med_${med.id}")
                        put("patient_phone", patientPhone)
                        put("medicine_name", med.medicineName)
                        put("dosage", med.dosage)
                        put("frequency", med.frequency)
                        put("time_string", med.timeString)
                        put("start_date", med.startDate)
                        put("end_date", med.endDate)
                        put("notes", med.notes)
                        put("is_active", med.isActive)
                    }
                )
            }
            postUpsert("medications", "id", arr.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertAppointments(
        patientPhone: String,
        appts: List<AppointmentEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase not configured"))
        }
        if (appts.isEmpty()) return@withContext Result.success(Unit)
        try {
            val arr = JSONArray()
            for (appt in appts) {
                arr.put(
                    JSONObject().apply {
                        put("id", "${patientPhone}_appt_${appt.id}")
                        put("patient_phone", patientPhone)
                        put("doctor_name", appt.doctorName)
                        put("specialty", appt.specialty)
                        put("hospital_clinic_name", appt.hospitalClinicName)
                        put("appointment_date", appt.appointmentDate)
                        put("appointment_time", appt.appointmentTime)
                        put("patient_name", appt.patientName)
                        put("patient_location", appt.patientLocation)
                        put("disease_description", appt.diseaseDescription)
                        put("notes", appt.notes)
                        put("status", appt.status)
                        put("is_completed", appt.isCompleted)
                    }
                )
            }
            postUpsert("appointments", "id", arr.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertCheckups(
        patientPhone: String,
        checkups: List<CheckupEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase not configured"))
        }
        if (checkups.isEmpty()) return@withContext Result.success(Unit)
        try {
            val arr = JSONArray()
            for (checkup in checkups) {
                arr.put(
                    JSONObject().apply {
                        put("id", "${patientPhone}_checkup_${checkup.id}")
                        put("patient_phone", patientPhone)
                        put("checkup_type", checkup.checkupType)
                        put("doctor_name", checkup.doctorName)
                        put("hospital_clinic_name", checkup.hospitalClinicName)
                        put("checkup_date", checkup.checkupDate)
                        put("checkup_time", checkup.checkupTime)
                        put("intervals_config", checkup.intervalsConfig)
                        put("notes", checkup.notes)
                        put("is_completed", checkup.isCompleted)
                    }
                )
            }
            postUpsert("checkups", "id", arr.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchMedications(patientPhone: String): Result<List<MedicationEntity>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val encodedPhone = URLEncoder.encode(patientPhone, "UTF-8")
                val url = "${getSupabaseUrl()}/rest/v1/medications?patient_phone=eq.$encodedPhone&order=updated_at.desc"
                val request = baseRequestBuilder(url).get().build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                    }
                    val arr = JSONArray(body)
                    val list = mutableListOf<MedicationEntity>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            MedicationEntity(
                                id = 0L,
                                medicineName = obj.optString("medicine_name"),
                                dosage = obj.optString("dosage", "1 dose"),
                                frequency = obj.optString("frequency", "DAILY"),
                                timeString = obj.optString("time_string", "08:00"),
                                startDate = obj.optString("start_date"),
                                endDate = obj.optString("end_date"),
                                notes = obj.optString("notes"),
                                isActive = obj.optBoolean("is_active", true)
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchAppointments(patientPhone: String): Result<List<AppointmentEntity>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val encodedPhone = URLEncoder.encode(patientPhone, "UTF-8")
                val url = "${getSupabaseUrl()}/rest/v1/appointments?patient_phone=eq.$encodedPhone&order=updated_at.desc"
                val request = baseRequestBuilder(url).get().build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                    }
                    val arr = JSONArray(body)
                    val list = mutableListOf<AppointmentEntity>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            AppointmentEntity(
                                id = 0L,
                                doctorName = obj.optString("doctor_name"),
                                specialty = obj.optString("specialty"),
                                hospitalClinicName = obj.optString("hospital_clinic_name"),
                                appointmentDate = obj.optString("appointment_date"),
                                appointmentTime = obj.optString("appointment_time"),
                                patientName = obj.optString("patient_name"),
                                patientPhone = obj.optString("patient_phone"),
                                patientLocation = obj.optString("patient_location"),
                                diseaseDescription = obj.optString("disease_description"),
                                notes = obj.optString("notes"),
                                status = obj.optString("status", "PENDING"),
                                isCompleted = obj.optBoolean("is_completed", false)
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchCheckups(patientPhone: String): Result<List<CheckupEntity>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val encodedPhone = URLEncoder.encode(patientPhone, "UTF-8")
                val url = "${getSupabaseUrl()}/rest/v1/checkups?patient_phone=eq.$encodedPhone&order=updated_at.desc"
                val request = baseRequestBuilder(url).get().build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                    }
                    val arr = JSONArray(body)
                    val list = mutableListOf<CheckupEntity>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            CheckupEntity(
                                id = 0L,
                                checkupType = obj.optString("checkup_type"),
                                doctorName = obj.optString("doctor_name"),
                                hospitalClinicName = obj.optString("hospital_clinic_name"),
                                checkupDate = obj.optString("checkup_date"),
                                checkupTime = obj.optString("checkup_time"),
                                intervalsConfig = obj.optString("intervals_config", "30d,7d,1d,1h"),
                                notes = obj.optString("notes"),
                                isCompleted = obj.optBoolean("is_completed", false)
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchDoctors(specialization: String? = null): Result<List<Doctor>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext Result.failure(IllegalStateException("Supabase not configured"))
            }
            try {
                val filter = if (!specialization.isNullOrBlank()) {
                    val enc = URLEncoder.encode("*$specialization*", "UTF-8")
                    "?specialization=ilike.$enc&is_available=eq.true"
                } else {
                    "?is_available=eq.true"
                }
                val request = baseRequestBuilder("${getSupabaseUrl()}/rest/v1/doctors$filter")
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                    }
                    val arr = JSONArray(body)
                    val list = mutableListOf<Doctor>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            Doctor(
                                id = obj.optString("id"),
                                name = obj.optString("name"),
                                specialization = obj.optString("specialization"),
                                hospitalName = obj.optString("hospital_name"),
                                contactPhone = obj.optString("contact_phone"),
                                availableHours = obj.optString("available_hours", "09:00 AM - 05:00 PM"),
                                isVerified = obj.optBoolean("is_available", true),
                                latitude = obj.optDouble("latitude", 0.0),
                                longitude = obj.optDouble("longitude", 0.0),
                                locationName = obj.optString("location_name")
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun postUpsert(table: String, conflictColumn: String, jsonBody: String): Result<Unit> {
        val url = "${getSupabaseUrl()}/rest/v1/$table?on_conflict=$conflictColumn"
        val request = baseRequestBuilder(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
            .post(jsonBody.toRequestBody(jsonMediaType))
            .build()
        client.newCall(request).execute().use { response ->
            return if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errBody = response.body?.string().orEmpty()
                Result.failure(IllegalStateException("Supabase $table HTTP ${response.code}: $errBody"))
            }
        }
    }
}
