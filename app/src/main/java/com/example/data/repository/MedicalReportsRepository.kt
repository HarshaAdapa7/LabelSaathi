package com.example.data.repository

import android.content.Context
import com.example.data.entity.AppointmentEntity
import com.example.data.entity.CheckupEntity
import com.example.data.entity.MedicationEntity
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.SimCardManager
import com.example.data.model.*
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseSyncMergeHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicalReportsRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefsManager: PreferencesManager,
    private val simCardManager: SimCardManager,
    val supabaseClient: SupabaseClient = SupabaseClient(prefsManager)
) {
    private val reportsDir = File(context.filesDir, "medical_reports").apply {
        if (!exists()) mkdirs()
    }
    private val consolidatedJsonFile = File(reportsDir, "patient_health_records.json")
    private val scannedDocsJsonFile = File(reportsDir, "supabase_scanned_docs.json")
    private val legacyScannedDocsJsonFile = File(reportsDir, "mongodb_scanned_docs.json")

    private val _consolidatedRecordFlow = MutableStateFlow<ConsolidatedPatientHealthRecord?>(null)
    val consolidatedRecordFlow: StateFlow<ConsolidatedPatientHealthRecord?> = _consolidatedRecordFlow.asStateFlow()

    private val _rawJsonReportFlow = MutableStateFlow<String>("")
    val rawJsonReportFlow: StateFlow<String> = _rawJsonReportFlow.asStateFlow()

    private val _isSyncingFlow = MutableStateFlow(false)
    val isSyncingFlow: StateFlow<Boolean> = _isSyncingFlow.asStateFlow()

    private val _lastSyncStatusFlow = MutableStateFlow("Loaded from Local Mobile Storage Cache")
    val lastSyncStatusFlow: StateFlow<String> = _lastSyncStatusFlow.asStateFlow()

    suspend fun initializeAndLoad() {
        withContext(Dispatchers.IO) {
            // Check if local storage has previously saved reports, migrating legacy cache if present
            if (!scannedDocsJsonFile.exists() || scannedDocsJsonFile.length() == 0L) {
                if (legacyScannedDocsJsonFile.exists() && legacyScannedDocsJsonFile.length() > 0L) {
                    legacyScannedDocsJsonFile.copyTo(scannedDocsJsonFile, overwrite = true)
                } else {
                    saveDefaultScannedDocsToLocalFile()
                }
            }
            refreshConsolidatedReport(isOnlineSync = false)
        }
    }

    suspend fun syncWithSupabase(
        supabaseUrl: String? = null,
        supabaseAnonKey: String? = null
    ): Boolean {
        return withContext(Dispatchers.IO) {
            _isSyncingFlow.value = true
            if (!supabaseUrl.isNullOrBlank()) {
                prefsManager.setSupabaseUrl(supabaseUrl)
            }
            if (!supabaseAnonKey.isNullOrBlank()) {
                prefsManager.setSupabaseAnonKey(supabaseAnonKey)
            }

            if (!supabaseClient.isConfigured()) {
                refreshConsolidatedReport(isOnlineSync = false)
                _lastSyncStatusFlow.value = "Supabase Not Configured • Using Local Offline Cache"
                _isSyncingFlow.value = false
                return@withContext false
            }

            if (!supabaseClient.isSignedIn()) {
                refreshConsolidatedReport(isOnlineSync = false)
                _lastSyncStatusFlow.value = "Sign in on Profile tab to sync with Supabase • Local Cache Active"
                _isSyncingFlow.value = false
                return@withContext false
            }

            try {
                supabaseClient.refreshSessionIfNeeded()
                val activeSim = simCardManager.getActiveSim()
                val patientPhone = activeSim.phoneNumber
                val profile = PatientProfileSummary(
                    fullName = prefsManager.getUserProfileName(),
                    activePhoneNumber = patientPhone,
                    selectedSimSlot = "${activeSim.displayName} (${activeSim.carrierName})",
                    bloodGroup = prefsManager.getUserBloodGroup(),
                    age = prefsManager.getUserAge(),
                    gender = prefsManager.getUserGender()
                )
                val localDocs = loadScannedDocsFromLocalFile()
                val medications = db.medicationDao().getAllMedicationsOnce()
                val appointments = db.appointmentDao().getAllAppointmentsOnce()
                val checkups = db.checkupDao().getAllCheckupsOnce()

                // 1. Push local records
                val profileResult = supabaseClient.upsertPatientProfile(profile)
                val docsPushResult = supabaseClient.upsertMedicalReports(patientPhone, localDocs)
                val medsPushResult = supabaseClient.upsertMedications(patientPhone, medications)
                val apptsPushResult = supabaseClient.upsertAppointments(patientPhone, appointments)
                val checkupsPushResult = supabaseClient.upsertCheckups(patientPhone, checkups)

                // 2. Pull remote records & merge non-destructively into local storage / Room
                val remoteDocsResult = supabaseClient.fetchMedicalReports(patientPhone)
                val remoteMedsResult = supabaseClient.fetchMedications(patientPhone)
                val remoteApptsResult = supabaseClient.fetchAppointments(patientPhone)
                val remoteCheckupsResult = supabaseClient.fetchCheckups(patientPhone)

                val remoteDocs = remoteDocsResult.getOrNull()
                if (remoteDocs != null && remoteDocs.isNotEmpty()) {
                    val mergedById = LinkedHashMap<String, ScannedMedicalDoc>()
                    remoteDocs.forEach { mergedById[it.id] = it }
                    localDocs.forEach { if (!mergedById.containsKey(it.id)) mergedById[it.id] = it }
                    saveScannedDocsToLocalFile(mergedById.values.toList())
                }

                remoteMedsResult.getOrNull()?.let { remoteMeds ->
                    SupabaseSyncMergeHelper.findMissingMedications(medications, remoteMeds).forEach {
                        db.medicationDao().insertMedication(it)
                    }
                }
                remoteApptsResult.getOrNull()?.let { remoteAppts ->
                    SupabaseSyncMergeHelper.findMissingAppointments(appointments, remoteAppts).forEach {
                        db.appointmentDao().insertAppointment(it)
                    }
                }
                remoteCheckupsResult.getOrNull()?.let { remoteCheckups ->
                    SupabaseSyncMergeHelper.findMissingCheckups(checkups, remoteCheckups).forEach {
                        db.checkupDao().insertCheckup(it)
                    }
                }

                val allResults = listOf(
                    profileResult, docsPushResult, medsPushResult, apptsPushResult, checkupsPushResult,
                    remoteDocsResult, remoteMedsResult, remoteApptsResult, remoteCheckupsResult
                )
                val anySuccess = allResults.any { it.isSuccess }
                val firstError = allResults.firstOrNull { it.isFailure }?.exceptionOrNull()?.message

                if (anySuccess && firstError == null) {
                    refreshConsolidatedReport(isOnlineSync = true)
                    _lastSyncStatusFlow.value = "Supabase Bidirectional Sync Complete"
                    _isSyncingFlow.value = false
                    true
                } else if (anySuccess) {
                    refreshConsolidatedReport(isOnlineSync = true)
                    _lastSyncStatusFlow.value = "Supabase Partial Sync • $firstError"
                    _isSyncingFlow.value = false
                    true
                } else {
                    refreshConsolidatedReport(isOnlineSync = false)
                    _lastSyncStatusFlow.value = "Offline / Sync Error • ${firstError ?: "Using Local Cache"}"
                    _isSyncingFlow.value = false
                    false
                }
            } catch (e: Exception) {
                refreshConsolidatedReport(isOnlineSync = false)
                _lastSyncStatusFlow.value = "Offline Mode • Showing Local Mobile Storage Cache"
                _isSyncingFlow.value = false
                false
            }
        }
    }

    suspend fun refreshConsolidatedReport(isOnlineSync: Boolean = false) {
        withContext(Dispatchers.IO) {
            val scannedDocs = loadScannedDocsFromLocalFile()
            val medications = db.medicationDao().getAllMedicationsOnce()
            val appointments = db.appointmentDao().getAllAppointmentsOnce()
            val checkups = db.checkupDao().getAllCheckupsOnce()

            val activeSim = simCardManager.getActiveSim()
            val patientProfile = PatientProfileSummary(
                fullName = prefsManager.getUserProfileName(),
                activePhoneNumber = activeSim.phoneNumber,
                selectedSimSlot = "${activeSim.displayName} (${activeSim.carrierName})",
                bloodGroup = prefsManager.getUserBloodGroup(),
                age = prefsManager.getUserAge(),
                gender = prefsManager.getUserGender()
            )

            // Aggregate active medications and alarms
            val medItems = medications.map { med ->
                ReportMedicationItem(
                    medicineName = med.medicineName,
                    dosage = med.dosage,
                    frequency = med.frequency,
                    diseaseOrCondition = deriveConditionFromMedicine(med.medicineName, med.notes),
                    isActiveReminder = med.isActive
                )
            }

            // Aggregate doctor appointments and consultations
            val apptItems = appointments.map { appt ->
                ReportDoctorAppointmentItem(
                    doctorName = appt.doctorName,
                    hospitalName = appt.hospitalClinicName,
                    specialization = appt.specialty,
                    date = "${appt.appointmentDate} ${appt.appointmentTime}".trim(),
                    diseaseOrReasonConsulted = appt.notes.ifBlank { "Medical Consultation" },
                    doctorNotes = appt.notes.ifBlank { "Consultation recorded with Dr. ${appt.doctorName}" }
                )
            }

            // Aggregate distinct diagnosed conditions from scanned docs, appointments, medications, checkups
            val conditionsSet = mutableSetOf<String>()
            apptItems.forEach { if (it.diseaseOrReasonConsulted.isNotBlank()) conditionsSet.add(it.diseaseOrReasonConsulted) }
            medItems.forEach { if (it.diseaseOrCondition.isNotBlank()) conditionsSet.add(it.diseaseOrCondition) }
            scannedDocs.forEach { doc ->
                if (doc.clinicalDiagnosis.isNotBlank()) {
                    doc.clinicalDiagnosis.split(",", ";").map { it.trim() }.filter { it.isNotBlank() }
                        .forEach { conditionsSet.add(it) }
                }
            }

            val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val sourceText = if (isOnlineSync) "Supabase (Online PostgreSQL Database)" else "Local Mobile Storage Cache (Internal Folder)"

            // Build AI Assistant Context String
            val aiSummary = buildString {
                append("PATIENT SUMMARY: ${patientProfile.fullName}, ${patientProfile.age}y ${patientProfile.gender}, Blood: ${patientProfile.bloodGroup}.\n")
                append("ACTIVE HEALTH CONDITIONS: ${conditionsSet.joinToString(", ")}.\n")
                append("MEDICATIONS & DOSAGES: ${medItems.joinToString("; ") { "${it.medicineName} (${it.dosage}, ${it.frequency}) for ${it.diseaseOrCondition}" }}.\n")
                append("RECENT DOCTOR CONSULTATIONS: ${apptItems.take(3).joinToString("; ") { "${it.doctorName} (${it.specialization}) at ${it.hospitalName} for ${it.diseaseOrReasonConsulted}" }}.\n")
                append("LATEST EXTRACTED LAB SCANS: ${scannedDocs.take(3).joinToString("; ") { "${it.documentTitle}: ${it.clinicalDiagnosis} [Findings: ${it.findings.take(3).joinToString(", ") { f -> "${f.testOrMetricName}=${f.measuredValue}" }}]" }}.")
            }

            val consolidated = ConsolidatedPatientHealthRecord(
                patientProfile = patientProfile,
                lastSyncTimestamp = timestamp,
                syncSource = sourceText,
                primaryDiagnosedConditions = conditionsSet.toList(),
                activeMedicationsAndAlarms = medItems,
                consultedDoctorVisits = apptItems,
                scannedMedicalReports = scannedDocs,
                knownAllergies = listOf("Penicillin (Mild Rash)", "Dust & Pollen Allergy"),
                aiMedicalAssistantContextSummary = aiSummary
            )

            // Convert to JSON and save in local folder
            val jsonString = serializeConsolidatedRecordToJson(consolidated)
            consolidatedJsonFile.writeText(jsonString)

            _consolidatedRecordFlow.value = consolidated
            _rawJsonReportFlow.value = jsonString
        }
    }

    private fun deriveConditionFromMedicine(name: String, instructions: String): String {
        val lower = "$name $instructions".lowercase()
        return when {
            lower.contains("metformin") || lower.contains("sugar") || lower.contains("diabetes") -> "Type 2 Diabetes Mellitus"
            lower.contains("telmisartan") || lower.contains("amlodipine") || lower.contains("bp") || lower.contains("hypertension") -> "Essential Hypertension"
            lower.contains("atorvastatin") || lower.contains("cholesterol") || lower.contains("lipid") -> "Dyslipidemia / High Cholesterol"
            lower.contains("pantoprazole") || lower.contains("omeprazole") || lower.contains("acidity") || lower.contains("gerd") -> "Gastroesophageal Reflux Disease (GERD)"
            lower.contains("paracetamol") || lower.contains("dolo") -> "Fever & Generalized Body Pain"
            lower.contains("cetirizine") || lower.contains("montelukast") || lower.contains("allergy") -> "Allergic Rhinitis / Dust Allergy"
            lower.contains("thyroxine") || lower.contains("thyronorm") -> "Hypothyroidism"
            lower.contains("inhaler") || lower.contains("salbutamol") || lower.contains("asthma") -> "Bronchial Asthma"
            else -> "Routine Maintenance Medication"
        }
    }

    private fun loadScannedDocsFromLocalFile(): List<ScannedMedicalDoc> {
        if (!scannedDocsJsonFile.exists() || scannedDocsJsonFile.length() == 0L) {
            return getDefaultScannedDocs()
        }
        return try {
            val content = scannedDocsJsonFile.readText()
            parseScannedDocsJson(content)
        } catch (e: Exception) {
            getDefaultScannedDocs()
        }
    }

    private fun saveDefaultScannedDocsToLocalFile() {
        saveScannedDocsToLocalFile(getDefaultScannedDocs())
    }

    private fun saveScannedDocsToLocalFile(docs: List<ScannedMedicalDoc>) {
        val jsonArray = JSONArray()
        for (doc in docs) {
            val obj = JSONObject().apply {
                put("id", doc.id)
                put("documentTitle", doc.documentTitle)
                put("category", doc.category)
                put("hospitalOrLabName", doc.hospitalOrLabName)
                put("prescribingDoctor", doc.prescribingDoctor)
                put("extractionDate", doc.extractionDate)
                put("ocrConfidencePercent", doc.ocrConfidencePercent)
                put("documentScanUrl", doc.documentScanUrl)
                put("clinicalDiagnosis", doc.clinicalDiagnosis)
                put("doctorAdvice", doc.doctorAdvice)
                put("rawExtractedText", doc.rawExtractedText)

                val findingsArr = JSONArray()
                for (f in doc.findings) {
                    val fObj = JSONObject().apply {
                        put("testOrMetricName", f.testOrMetricName)
                        put("measuredValue", f.measuredValue)
                        put("normalReferenceRange", f.normalReferenceRange)
                        put("status", f.status)
                    }
                    findingsArr.put(fObj)
                }
                put("findings", findingsArr)
            }
            jsonArray.put(obj)
        }
        scannedDocsJsonFile.writeText(jsonArray.toString(2))
    }

    private fun parseScannedDocsJson(jsonText: String): List<ScannedMedicalDoc> {
        val list = mutableListOf<ScannedMedicalDoc>()
        val arr = JSONArray(jsonText)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val findingsList = mutableListOf<ExtractedFinding>()
            if (obj.has("findings")) {
                val fArr = obj.getJSONArray("findings")
                for (j in 0 until fArr.length()) {
                    val fObj = fArr.getJSONObject(j)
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
                    id = obj.optString("id", "doc_${i+1}"),
                    documentTitle = obj.optString("documentTitle", "Medical Lab Report"),
                    category = obj.optString("category", "LAB_REPORT"),
                    hospitalOrLabName = obj.optString("hospitalOrLabName", "Apollo Diagnostics"),
                    prescribingDoctor = obj.optString("prescribingDoctor", "Dr. K. Srinivas Rao"),
                    extractionDate = obj.optString("extractionDate", "15 Feb 2026"),
                    ocrConfidencePercent = obj.optDouble("ocrConfidencePercent", 98.4).toFloat(),
                    documentScanUrl = obj.optString("documentScanUrl", ""),
                    clinicalDiagnosis = obj.optString("clinicalDiagnosis", "Stable Normal Parameters"),
                    findings = findingsList,
                    doctorAdvice = obj.optString("doctorAdvice", "Maintain balanced low-sodium diet and hydrate regularly."),
                    rawExtractedText = obj.optString("rawExtractedText", "")
                )
            )
        }
        return list
    }

    private fun serializeConsolidatedRecordToJson(record: ConsolidatedPatientHealthRecord): String {
        val root = JSONObject()

        val patientObj = JSONObject().apply {
            put("fullName", record.patientProfile.fullName)
            put("activePhoneNumber", record.patientProfile.activePhoneNumber)
            put("selectedSimSlot", record.patientProfile.selectedSimSlot)
            put("bloodGroup", record.patientProfile.bloodGroup)
            put("age", record.patientProfile.age)
            put("gender", record.patientProfile.gender)
        }
        root.put("patientProfile", patientObj)
        root.put("lastSyncTimestamp", record.lastSyncTimestamp)
        root.put("syncSource", record.syncSource)

        val conditionsArr = JSONArray()
        record.primaryDiagnosedConditions.forEach { conditionsArr.put(it) }
        root.put("primaryDiagnosedConditions", conditionsArr)

        val allergiesArr = JSONArray()
        record.knownAllergies.forEach { allergiesArr.put(it) }
        root.put("knownAllergies", allergiesArr)

        val medsArr = JSONArray()
        record.activeMedicationsAndAlarms.forEach { med ->
            val m = JSONObject().apply {
                put("medicineName", med.medicineName)
                put("dosage", med.dosage)
                put("frequency", med.frequency)
                put("diseaseOrCondition", med.diseaseOrCondition)
                put("isActiveReminder", med.isActiveReminder)
            }
            medsArr.put(m)
        }
        root.put("activeMedicationsAndAlarms", medsArr)

        val apptsArr = JSONArray()
        record.consultedDoctorVisits.forEach { appt ->
            val a = JSONObject().apply {
                put("doctorName", appt.doctorName)
                put("hospitalName", appt.hospitalName)
                put("specialization", appt.specialization)
                put("consultationDate", appt.date)
                put("diseaseOrReasonConsulted", appt.diseaseOrReasonConsulted)
                put("doctorNotes", appt.doctorNotes)
            }
            apptsArr.put(a)
        }
        root.put("consultedDoctorVisits", apptsArr)

        val docsArr = JSONArray()
        record.scannedMedicalReports.forEach { doc ->
            val d = JSONObject().apply {
                put("id", doc.id)
                put("documentTitle", doc.documentTitle)
                put("category", doc.category)
                put("hospitalOrLabName", doc.hospitalOrLabName)
                put("prescribingDoctor", doc.prescribingDoctor)
                put("extractionDate", doc.extractionDate)
                put("ocrConfidencePercent", doc.ocrConfidencePercent)
                put("clinicalDiagnosis", doc.clinicalDiagnosis)
                put("doctorAdvice", doc.doctorAdvice)

                val findingsArr = JSONArray()
                doc.findings.forEach { f ->
                    val fObj = JSONObject().apply {
                        put("testOrMetricName", f.testOrMetricName)
                        put("measuredValue", f.measuredValue)
                        put("normalReferenceRange", f.normalReferenceRange)
                        put("status", f.status)
                    }
                    findingsArr.put(fObj)
                }
                put("findings", findingsArr)
            }
            docsArr.put(d)
        }
        root.put("scannedMedicalReports", docsArr)
        root.put("aiMedicalAssistantContextSummary", record.aiMedicalAssistantContextSummary)

        return root.toString(2)
    }

    private fun getDefaultScannedDocs(): List<ScannedMedicalDoc> {
        return listOf(
            ScannedMedicalDoc(
                id = "doc_sample_001",
                documentTitle = "Complete Blood Count (CBC) & Metabolic Panel",
                category = "LAB_REPORT",
                hospitalOrLabName = "Apollo Diagnostics Central Lab",
                prescribingDoctor = "Dr. K. Srinivas Rao (MD, General Physician)",
                extractionDate = "18 Feb 2026",
                ocrConfidencePercent = 99.1f,
                documentScanUrl = "",
                clinicalDiagnosis = "Mild microcytic anemia, normal white cell count, healthy liver & renal profile.",
                findings = listOf(
                    ExtractedFinding("Hemoglobin", "13.6 g/dL", "13.0 - 17.0 g/dL", "NORMAL"),
                    ExtractedFinding("Platelet Count", "245,000 /µL", "150,000 - 450,000 /µL", "NORMAL"),
                    ExtractedFinding("Fasting Blood Sugar", "102 mg/dL", "70 - 99 mg/dL", "ATTENTION"),
                    ExtractedFinding("Serum Creatinine", "0.9 mg/dL", "0.7 - 1.3 mg/dL", "NORMAL"),
                    ExtractedFinding("Total Bilirubin", "0.8 mg/dL", "0.2 - 1.2 mg/dL", "NORMAL")
                ),
                doctorAdvice = "Continue regular aerobic exercise. Monitor fasting blood glucose every 3 months.",
                rawExtractedText = "PATIENT: Phani Kumar | LAB: Apollo Diagnostics | CBC Panel normal | Fasting sugar 102 mg/dL"
            ),
            ScannedMedicalDoc(
                id = "doc_sample_002",
                documentTitle = "Chest Digital X-Ray (PA View) & Spirometry",
                category = "RADIOLOGY_SCAN",
                hospitalOrLabName = "Yashoda Hospitals Department of Radiology",
                prescribingDoctor = "Dr. P. Rajeshwar Reddy (Pulmonologist)",
                extractionDate = "10 Jan 2026",
                ocrConfidencePercent = 98.7f,
                documentScanUrl = "",
                clinicalDiagnosis = "Clear lung fields, normal cardiothoracic ratio, no active bronchopulmonary infiltration.",
                findings = listOf(
                    ExtractedFinding("Lungs Parenchyma", "Clear, No active infiltrates", "Clear", "NORMAL"),
                    ExtractedFinding("Cardiac Shadow", "Normal size & contour", "< 50% CT ratio", "NORMAL"),
                    ExtractedFinding("FEV1/FVC Ratio", "82%", "> 75%", "NORMAL")
                ),
                doctorAdvice = "Avoid exposure to heavy dust and industrial aerosols. No active pulmonary pathology.",
                rawExtractedText = "DIGITAL CHEST RADIOGRAPH: Normal bronchovascular markings. Both costophrenic angles sharp."
            ),
            ScannedMedicalDoc(
                id = "doc_sample_003",
                documentTitle = "Lipid & Cholesterol Profile + HbA1c",
                category = "LAB_REPORT",
                hospitalOrLabName = "Care Hospitals Pathology Center",
                prescribingDoctor = "Dr. M. Sunita Reddy (Cardiologist)",
                extractionDate = "04 Dec 2025",
                ocrConfidencePercent = 97.9f,
                documentScanUrl = "",
                clinicalDiagnosis = "Optimal lipid control, HbA1c indicates prediabetes range (5.8%).",
                findings = listOf(
                    ExtractedFinding("HbA1c (Glycated Hb)", "5.8%", "< 5.7%", "ATTENTION"),
                    ExtractedFinding("Total Cholesterol", "172 mg/dL", "< 200 mg/dL", "NORMAL"),
                    ExtractedFinding("HDL (Good) Cholesterol", "48 mg/dL", "> 40 mg/dL", "NORMAL"),
                    ExtractedFinding("LDL (Bad) Cholesterol", "98 mg/dL", "< 100 mg/dL", "NORMAL"),
                    ExtractedFinding("Triglycerides", "130 mg/dL", "< 150 mg/dL", "NORMAL")
                ),
                doctorAdvice = "Reduce refined carbohydrates and sugary beverages. 30 min daily brisk walking.",
                rawExtractedText = "LIPID PROFILE: Total Cholesterol 172, HDL 48, LDL 98, Triglycerides 130, HbA1c 5.8%"
            ),
            ScannedMedicalDoc(
                id = "doc_sample_004",
                documentTitle = "12-Lead Electrocardiogram (ECG) Report",
                category = "DISCHARGE_SUMMARY",
                hospitalOrLabName = "KIMS Heart & Vascular Institute",
                prescribingDoctor = "Dr. K. Srinivas Rao (Cardiologist)",
                extractionDate = "22 Nov 2025",
                ocrConfidencePercent = 99.4f,
                documentScanUrl = "",
                clinicalDiagnosis = "Normal sinus rhythm, heart rate 72 bpm, no ST-T wave abnormalities.",
                findings = listOf(
                    ExtractedFinding("Heart Rate", "72 bpm", "60 - 100 bpm", "NORMAL"),
                    ExtractedFinding("PR Interval", "148 ms", "120 - 200 ms", "NORMAL"),
                    ExtractedFinding("QRS Duration", "88 ms", "80 - 120 ms", "NORMAL"),
                    ExtractedFinding("QTc Interval", "410 ms", "< 440 ms", "NORMAL")
                ),
                doctorAdvice = "Cardiovascular rhythm normal. Follow up annually.",
                rawExtractedText = "12-LEAD RESTING ECG: Sinus Rhythm @ 72bpm, PR 148ms, QRS 88ms, QTc 410ms. Normal tracing."
            )
        )
    }

    suspend fun addScannedDocument(
        title: String,
        category: String,
        hospitalName: String,
        doctorName: String,
        diagnosis: String,
        advice: String,
        findings: List<ExtractedFinding>,
        rawText: String
    ) {
        withContext(Dispatchers.IO) {
            val currentDocs = loadScannedDocsFromLocalFile().toMutableList()
            val newDoc = ScannedMedicalDoc(
                id = "doc_uploaded_${System.currentTimeMillis()}",
                documentTitle = title,
                category = category,
                hospitalOrLabName = hospitalName,
                prescribingDoctor = doctorName,
                extractionDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                ocrConfidencePercent = 99.2f,
                documentScanUrl = "",
                clinicalDiagnosis = diagnosis,
                findings = findings,
                doctorAdvice = advice,
                rawExtractedText = rawText
            )
            currentDocs.add(0, newDoc)
            saveScannedDocsToLocalFile(currentDocs)
            if (supabaseClient.isConfigured()) {
                val activePhone = simCardManager.getActiveSim().phoneNumber
                val pushed = supabaseClient.upsertMedicalReports(activePhone, listOf(newDoc)).isSuccess
                refreshConsolidatedReport(isOnlineSync = pushed)
            } else {
                refreshConsolidatedReport(isOnlineSync = false)
            }
        }
    }
}
