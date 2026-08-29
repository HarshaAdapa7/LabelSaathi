package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class ExtractedFinding(
    val testOrMetricName: String,
    val measuredValue: String,
    val normalReferenceRange: String,
    val status: String // "NORMAL", "ATTENTION", "HIGH", "LOW"
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("testOrMetricName", testOrMetricName)
            put("measuredValue", measuredValue)
            put("normalReferenceRange", normalReferenceRange)
            put("status", status)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): ExtractedFinding {
            return ExtractedFinding(
                testOrMetricName = json.optString("testOrMetricName", ""),
                measuredValue = json.optString("measuredValue", ""),
                normalReferenceRange = json.optString("normalReferenceRange", ""),
                status = json.optString("status", "NORMAL")
            )
        }
    }
}

data class ScannedMedicalDoc(
    val id: String,
    val documentTitle: String,
    val category: String, // "LAB_REPORT", "PRESCRIPTION", "RADIOLOGY_SCAN", "DISCHARGE_SUMMARY"
    val hospitalOrLabName: String,
    val prescribingDoctor: String,
    val extractionDate: String,
    val ocrConfidencePercent: Float = 98.5f,
    val documentScanUrl: String = "",
    val clinicalDiagnosis: String,
    val findings: List<ExtractedFinding> = emptyList(),
    val doctorAdvice: String,
    val rawExtractedText: String = ""
) {
    fun toJson(): JSONObject {
        val json = JSONObject().apply {
            put("id", id)
            put("documentTitle", documentTitle)
            put("category", category)
            put("hospitalOrLabName", hospitalOrLabName)
            put("prescribingDoctor", prescribingDoctor)
            put("extractionDate", extractionDate)
            put("ocrConfidencePercent", ocrConfidencePercent.toDouble())
            put("documentScanUrl", documentScanUrl)
            put("clinicalDiagnosis", clinicalDiagnosis)
            put("doctorAdvice", doctorAdvice)
            put("rawExtractedText", rawExtractedText)
            val findingsArray = JSONArray()
            findings.forEach { findingsArray.put(it.toJson()) }
            put("findings", findingsArray)
        }
        return json
    }

    companion object {
        fun fromJson(json: JSONObject): ScannedMedicalDoc {
            val findingsList = mutableListOf<ExtractedFinding>()
            val findingsArray = json.optJSONArray("findings")
            if (findingsArray != null) {
                for (i in 0 until findingsArray.length()) {
                    findingsArray.optJSONObject(i)?.let {
                        findingsList.add(ExtractedFinding.fromJson(it))
                    }
                }
            }
            return ScannedMedicalDoc(
                id = json.optString("id", ""),
                documentTitle = json.optString("documentTitle", ""),
                category = json.optString("category", "LAB_REPORT"),
                hospitalOrLabName = json.optString("hospitalOrLabName", ""),
                prescribingDoctor = json.optString("prescribingDoctor", ""),
                extractionDate = json.optString("extractionDate", ""),
                ocrConfidencePercent = json.optDouble("ocrConfidencePercent", 98.5).toFloat(),
                documentScanUrl = json.optString("documentScanUrl", ""),
                clinicalDiagnosis = json.optString("clinicalDiagnosis", ""),
                findings = findingsList,
                doctorAdvice = json.optString("doctorAdvice", ""),
                rawExtractedText = json.optString("rawExtractedText", "")
            )
        }
    }
}

data class ReportMedicationItem(
    val medicineName: String,
    val dosage: String,
    val frequency: String,
    val diseaseOrCondition: String,
    val isActiveReminder: Boolean
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("medicineName", medicineName)
            put("dosage", dosage)
            put("frequency", frequency)
            put("diseaseOrCondition", diseaseOrCondition)
            put("isActiveReminder", isActiveReminder)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): ReportMedicationItem {
            return ReportMedicationItem(
                medicineName = json.optString("medicineName", ""),
                dosage = json.optString("dosage", ""),
                frequency = json.optString("frequency", ""),
                diseaseOrCondition = json.optString("diseaseOrCondition", ""),
                isActiveReminder = json.optBoolean("isActiveReminder", true)
            )
        }
    }
}

data class ReportDoctorAppointmentItem(
    val doctorName: String,
    val hospitalName: String,
    val specialization: String,
    val date: String,
    val diseaseOrReasonConsulted: String,
    val doctorNotes: String
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("doctorName", doctorName)
            put("hospitalName", hospitalName)
            put("specialization", specialization)
            put("date", date)
            put("diseaseOrReasonConsulted", diseaseOrReasonConsulted)
            put("doctorNotes", doctorNotes)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): ReportDoctorAppointmentItem {
            return ReportDoctorAppointmentItem(
                doctorName = json.optString("doctorName", ""),
                hospitalName = json.optString("hospitalName", ""),
                specialization = json.optString("specialization", ""),
                date = json.optString("date", ""),
                diseaseOrReasonConsulted = json.optString("diseaseOrReasonConsulted", ""),
                doctorNotes = json.optString("doctorNotes", "")
            )
        }
    }
}

data class PatientProfileSummary(
    val fullName: String,
    val activePhoneNumber: String,
    val selectedSimSlot: String,
    val bloodGroup: String,
    val age: Int,
    val gender: String
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("fullName", fullName)
            put("activePhoneNumber", activePhoneNumber)
            put("selectedSimSlot", selectedSimSlot)
            put("bloodGroup", bloodGroup)
            put("age", age)
            put("gender", gender)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): PatientProfileSummary {
            return PatientProfileSummary(
                fullName = json.optString("fullName", ""),
                activePhoneNumber = json.optString("activePhoneNumber", ""),
                selectedSimSlot = json.optString("selectedSimSlot", ""),
                bloodGroup = json.optString("bloodGroup", ""),
                age = json.optInt("age", 0),
                gender = json.optString("gender", "")
            )
        }
    }
}

data class ConsolidatedPatientHealthRecord(
    val patientProfile: PatientProfileSummary,
    val lastSyncTimestamp: String,
    val syncSource: String, // "MongoDB Atlas (Online)" or "Local Mobile Storage Cache (Offline)"
    val primaryDiagnosedConditions: List<String>,
    val activeMedicationsAndAlarms: List<ReportMedicationItem>,
    val consultedDoctorVisits: List<ReportDoctorAppointmentItem>,
    val scannedMedicalReports: List<ScannedMedicalDoc>,
    val knownAllergies: List<String>,
    val aiMedicalAssistantContextSummary: String
) {
    fun toJson(): JSONObject {
        val root = JSONObject().apply {
            put("patientProfile", patientProfile.toJson())
            put("lastSyncTimestamp", lastSyncTimestamp)
            put("syncSource", syncSource)

            val condArr = JSONArray()
            primaryDiagnosedConditions.forEach { condArr.put(it) }
            put("primaryDiagnosedConditions", condArr)

            val medsArr = JSONArray()
            activeMedicationsAndAlarms.forEach { medsArr.put(it.toJson()) }
            put("activeMedicationsAndAlarms", medsArr)

            val apptsArr = JSONArray()
            consultedDoctorVisits.forEach { apptsArr.put(it.toJson()) }
            put("consultedDoctorVisits", apptsArr)

            val docsArr = JSONArray()
            scannedMedicalReports.forEach { docsArr.put(it.toJson()) }
            put("scannedMedicalReports", docsArr)

            val allergiesArr = JSONArray()
            knownAllergies.forEach { allergiesArr.put(it) }
            put("knownAllergies", allergiesArr)

            put("aiMedicalAssistantContextSummary", aiMedicalAssistantContextSummary)
        }
        return root
    }

    companion object {
        fun fromJson(json: JSONObject): ConsolidatedPatientHealthRecord {
            val patientProfile = json.optJSONObject("patientProfile")?.let {
                PatientProfileSummary.fromJson(it)
            } ?: PatientProfileSummary("", "", "", "", 0, "")

            val condList = mutableListOf<String>()
            json.optJSONArray("primaryDiagnosedConditions")?.let { arr ->
                for (i in 0 until arr.length()) condList.add(arr.optString(i))
            }

            val medList = mutableListOf<ReportMedicationItem>()
            json.optJSONArray("activeMedicationsAndAlarms")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { medList.add(ReportMedicationItem.fromJson(it)) }
                }
            }

            val apptList = mutableListOf<ReportDoctorAppointmentItem>()
            json.optJSONArray("consultedDoctorVisits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { apptList.add(ReportDoctorAppointmentItem.fromJson(it)) }
                }
            }

            val docsList = mutableListOf<ScannedMedicalDoc>()
            json.optJSONArray("scannedMedicalReports")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { docsList.add(ScannedMedicalDoc.fromJson(it)) }
                }
            }

            val allergyList = mutableListOf<String>()
            json.optJSONArray("knownAllergies")?.let { arr ->
                for (i in 0 until arr.length()) allergyList.add(arr.optString(i))
            }

            return ConsolidatedPatientHealthRecord(
                patientProfile = patientProfile,
                lastSyncTimestamp = json.optString("lastSyncTimestamp", ""),
                syncSource = json.optString("syncSource", "Local Mobile Storage Cache"),
                primaryDiagnosedConditions = condList,
                activeMedicationsAndAlarms = medList,
                consultedDoctorVisits = apptList,
                scannedMedicalReports = docsList,
                knownAllergies = allergyList,
                aiMedicalAssistantContextSummary = json.optString("aiMedicalAssistantContextSummary", "")
            )
        }
    }
}
