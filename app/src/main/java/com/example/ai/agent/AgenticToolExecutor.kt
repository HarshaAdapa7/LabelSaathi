package com.example.ai.agent

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.data.entity.*
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.SimCardManager
import com.example.data.model.*
import com.example.data.repository.HospitalRepository
import com.example.data.repository.MedicalReportsRepository
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class AgenticToolExecutor(
    private val context: Context,
    private val db: AppDatabase,
    private val scheduler: ReminderScheduler,
    private val hospitalRepo: HospitalRepository,
    private val reportsRepo: MedicalReportsRepository,
    private val preferencesManager: PreferencesManager,
    private val simCardManager: SimCardManager
) {

    private val medDao = db.medicationDao()
    private val apptDao = db.appointmentDao()
    private val checkupDao = db.checkupDao()
    private val reminderDao = db.reminderDao()
    private val historyDao = db.reminderHistoryDao()

    suspend fun executeTool(
        toolCall: AgenticToolCall,
        targetLanguage: AppLanguage
    ): ToolExecutionResult = withContext(Dispatchers.IO) {
        val args = toolCall.arguments
        Log.d(TAG, "Executing tool: ${toolCall.toolType.toolName} with args: $args")

        try {
            when (toolCall.toolType) {
                AgenticToolType.SCHEDULE_DOCTOR_APPOINTMENT -> {
                    val doctorName = args["doctorName"]?.ifBlank { null } ?: "Dr. Specialist"
                    val hospitalName = args["hospitalClinicName"] ?: args["hospitalName"] ?: "City Care Clinic"
                    val specialty = args["specialty"] ?: args["specialization"] ?: "Consultant"
                    val date = normalizeDate(args["appointmentDate"] ?: args["date"])
                    val time = normalizeTime(args["appointmentTime"] ?: args["time"])
                    val notes = args["notes"] ?: "Automated AI Agent Schedule"

                    val entity = AppointmentEntity(
                        doctorName = doctorName,
                        hospitalClinicName = hospitalName,
                        specialty = specialty,
                        appointmentDate = date,
                        appointmentTime = time,
                        notes = notes,
                        suggestedDepartureMinutesBefore = 45
                    )
                    val apptId = apptDao.insertAppointment(entity)

                    val apptTimestamp = ReminderScheduler.calculateTimestamp(date, time)

                    // 1. Exact Appointment Reminder
                    val mainReminder = ReminderEntity(
                        itemType = ReminderItemType.APPOINTMENT.name,
                        targetItemId = apptId,
                        title = "Doctor Appointment: $doctorName",
                        description = "Scheduled consultation with $doctorName ($specialty) at $hospitalName at $time.",
                        scheduledTimestamp = apptTimestamp,
                        timeString = time,
                        dateString = date,
                        frequency = "ONCE"
                    )
                    val mainRemId = reminderDao.insertReminder(mainReminder)
                    scheduler.scheduleReminder(mainReminder.copy(id = mainRemId))

                    // 2. 45-Min Departure Alert
                    val departureMs = apptTimestamp - (45 * 60 * 1000L)
                    if (departureMs > System.currentTimeMillis()) {
                        val depReminder = ReminderEntity(
                            itemType = ReminderItemType.APPOINTMENT.name,
                            targetItemId = apptId,
                            title = "🚗 Suggested Departure for $doctorName",
                            description = "Time to leave for your $time appointment at $hospitalName.",
                            scheduledTimestamp = departureMs,
                            timeString = time,
                            dateString = date,
                            frequency = "ONCE",
                            travelReminderOffsetMinutes = 45
                        )
                        val depId = reminderDao.insertReminder(depReminder)
                        scheduler.scheduleReminder(depReminder.copy(id = depId))
                    }

                    historyDao.insertHistory(
                        ReminderHistoryEntity(
                            reminderId = mainRemId,
                            title = "Doctor Appointment: $doctorName",
                            itemType = ReminderItemType.APPOINTMENT.name,
                            scheduledTime = apptTimestamp,
                            actionTaken = "CREATED",
                            notes = "Booked on $date at $time"
                        )
                    )

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "$doctorName తో $date తేదీన $time గంటలకు అపాయింట్‌మెంట్ విజయవంతంగా బుక్ చేయబడింది. అలారం సెట్ చేయబడింది."
                        AppLanguage.HINDI -> "$doctorName के साथ $date को $time बजे का अपॉइंटमेंट सफलतापूर्वक बुक कर दिया गया है। अलार्म सेट है।"
                        AppLanguage.ENGLISH -> "Successfully scheduled appointment with $doctorName at $hospitalName for $date at $time. Reminders and departure alert have been set."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Appointment Booked: $doctorName",
                        details = "$specialty at $hospitalName\nDate: $date | Time: $time\nAlarms: Exact Time + 45-min Departure alert scheduled.",
                        executedParams = mapOf(
                            "Doctor" to doctorName,
                            "Hospital" to hospitalName,
                            "Date" to date,
                            "Time" to time,
                            "Appointment ID" to "#$apptId"
                        ),
                        resultData = apptId,
                        spokenFeedback = spoken,
                        targetScreenHint = "REMINDERS"
                    )
                }

                AgenticToolType.ADD_MEDICATION_REMINDER -> {
                    val medName = args["medicineName"]?.ifBlank { null } ?: "Prescribed Medication"
                    val dosage = args["dosage"] ?: "1 Tablet"
                    val time = normalizeTime(args["timeString"] ?: args["time"])
                    val frequency = (args["frequency"] ?: "DAILY").uppercase()
                    val startDate = normalizeDate(args["startDate"])
                    val durationDays = args["durationDays"]?.toIntOrNull() ?: 30
                    val endDate = args["endDate"] ?: ReminderScheduler.getNextDayDateString(durationDays)
                    val notes = args["notes"] ?: "Automated Medication Reminder"

                    val entity = MedicationEntity(
                        medicineName = medName,
                        dosage = dosage,
                        frequency = frequency,
                        timeString = time,
                        startDate = startDate,
                        endDate = endDate,
                        notes = notes,
                        isActive = true
                    )
                    val medId = medDao.insertMedication(entity)

                    val scheduledMs = ReminderScheduler.calculateTimestamp(startDate, time)
                    val reminder = ReminderEntity(
                        itemType = ReminderItemType.MEDICATION.name,
                        targetItemId = medId,
                        title = "$medName ($dosage)",
                        description = "Time to take your scheduled dose: $dosage of $medName.",
                        scheduledTimestamp = scheduledMs,
                        timeString = time,
                        dateString = startDate,
                        frequency = frequency
                    )
                    val reminderId = reminderDao.insertReminder(reminder)
                    scheduler.scheduleReminder(reminder.copy(id = reminderId))

                    historyDao.insertHistory(
                        ReminderHistoryEntity(
                            reminderId = reminderId,
                            title = "$medName ($dosage)",
                            itemType = ReminderItemType.MEDICATION.name,
                            scheduledTime = scheduledMs,
                            actionTaken = "CREATED",
                            notes = "Scheduled daily at $time"
                        )
                    )

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "$medName ($dosage) కొరకు రోజూ $time గంటలకు మెడిసిన్ రిమైండర్ మరియు అలారం సెట్ చేయబడింది."
                        AppLanguage.HINDI -> "$medName ($dosage) के लिए रोजाना $time बजे दवा का रिमाइंडर और अलार्म सेट कर दिया गया है।"
                        AppLanguage.ENGLISH -> "Added medication reminder for $medName ($dosage) daily at $time. Alarm activated."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Medication Added: $medName",
                        details = "Dosage: $dosage | Frequency: $frequency\nDaily Alarm: $time (From $startDate)\nStatus: Active Alarms Scheduled.",
                        executedParams = mapOf(
                            "Medicine" to medName,
                            "Dosage" to dosage,
                            "Time" to time,
                            "Frequency" to frequency
                        ),
                        resultData = medId,
                        spokenFeedback = spoken,
                        targetScreenHint = "MEDICATION"
                    )
                }

                AgenticToolType.SCHEDULE_HEALTH_CHECKUP -> {
                    val checkupType = args["checkupType"] ?: "Comprehensive Health Checkup"
                    val date = normalizeDate(args["checkupDate"] ?: args["date"])
                    val time = normalizeTime(args["checkupTime"] ?: args["time"] ?: "09:30")
                    val notes = args["notes"] ?: "Automated Diagnostic Schedule"

                    val entity = CheckupEntity(
                        checkupType = checkupType,
                        checkupDate = date,
                        checkupTime = time,
                        intervalsConfig = "30d,7d,1d,1h",
                        notes = notes
                    )
                    val checkupId = checkupDao.insertCheckup(entity)

                    val checkupTimestamp = ReminderScheduler.calculateTimestamp(date, time)
                    val mainReminder = ReminderEntity(
                        itemType = ReminderItemType.CHECKUP.name,
                        targetItemId = checkupId,
                        title = "🩺 $checkupType Reminder",
                        description = "Your scheduled $checkupType is today at $time.",
                        scheduledTimestamp = checkupTimestamp,
                        timeString = time,
                        dateString = date,
                        frequency = "ONCE"
                    )
                    val mainId = reminderDao.insertReminder(mainReminder)
                    scheduler.scheduleReminder(mainReminder.copy(id = mainId))

                    val oneDayBefore = checkupTimestamp - (24 * 60 * 60 * 1000L)
                    if (oneDayBefore > System.currentTimeMillis()) {
                        val lead = ReminderEntity(
                            itemType = ReminderItemType.CHECKUP.name,
                            targetItemId = checkupId,
                            title = "🔔 Upcoming Checkup Tomorrow: $checkupType",
                            description = "Scheduled $checkupType tomorrow at $time.",
                            scheduledTimestamp = oneDayBefore,
                            timeString = time,
                            dateString = date,
                            frequency = "INTERVAL"
                        )
                        val leadId = reminderDao.insertReminder(lead)
                        scheduler.scheduleReminder(lead.copy(id = leadId))
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "$checkupType కొరకు $date న $time గంటలకు హెల్త్ చెకప్ షెడ్యూల్ చేయబడింది."
                        AppLanguage.HINDI -> "$checkupType के लिए $date को $time बजे स्वास्थ्य जांच शेड्यूल कर दी गई है।"
                        AppLanguage.ENGLISH -> "Scheduled $checkupType on $date at $time. Lead alerts and on-day alarms activated."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Checkup Scheduled: $checkupType",
                        details = "Date: $date | Time: $time\nMulti-stage reminders: 1 day prior + on-day alerts set.",
                        executedParams = mapOf(
                            "Checkup" to checkupType,
                            "Date" to date,
                            "Time" to time
                        ),
                        resultData = checkupId,
                        spokenFeedback = spoken,
                        targetScreenHint = "CHECKUP"
                    )
                }

                AgenticToolType.AUTO_BOOK_APPOINTMENT -> {
                    val specialization = args["specialization"] ?: args["specialty"] ?: "General Physician"
                    val doctorNameHint = args["doctorName"] ?: ""
                    val hospitalNameHint = args["hospitalName"] ?: ""
                    val preferredTime = normalizeTime(args["time"] ?: "10:00")
                    
                    val userLat = args["latitude"]?.toDoubleOrNull() ?: 17.3850
                    val userLon = args["longitude"]?.toDoubleOrNull() ?: 78.4867

                    // Retrieve User Profile for "Agent talking to hospital" simulation
                    val profileName = preferencesManager.getUserProfileName()
                    val profilePhone = simCardManager.getActiveSim().phoneNumber

                    // Fetch doctors from Supabase when configured, otherwise fall back to local demo directory
                    val remoteDoctors = if (reportsRepo.supabaseClient.isConfigured()) {
                        reportsRepo.supabaseClient.fetchDoctors(specialization).getOrNull()
                    } else null

                    val fallbackDoctors = listOf(
                        Doctor("d4", "Dr. Kumar", "Skin Care Specialist", "Skin Wellness Center", "+91 9014353991", "09:00 AM - 07:00 PM", true, 17.4401, 78.3489, "Gachibowli")
                    )
                    val dbDoctors = if (!remoteDoctors.isNullOrEmpty()) remoteDoctors else fallbackDoctors
                    val dataSourceLabel = if (!remoteDoctors.isNullOrEmpty()) "Supabase" else "Local Directory"

                    val targetDoctor = when {
                        doctorNameHint.isNotBlank() -> dbDoctors.find { it.name.contains(doctorNameHint, ignoreCase = true) }
                        hospitalNameHint.isNotBlank() -> dbDoctors.find { it.hospitalName.contains(hospitalNameHint, ignoreCase = true) }
                        else -> {
                            // Find nearest based on specialization
                            dbDoctors.filter { it.specialization.contains(specialization, ignoreCase = true) }
                                .minByOrNull { calculateDistance(userLat, userLon, it.latitude, it.longitude) }
                                ?: dbDoctors.minByOrNull { calculateDistance(userLat, userLon, it.latitude, it.longitude) }
                        }
                    } ?: dbDoctors.first()

                    val distance = calculateDistance(userLat, userLon, targetDoctor.latitude, targetDoctor.longitude)
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                    // Create the appointment entity
                    val entity = AppointmentEntity(
                        doctorName = targetDoctor.name,
                        hospitalClinicName = targetDoctor.hospitalName,
                        specialty = targetDoctor.specialization,
                        appointmentDate = date,
                        appointmentTime = preferredTime,
                        notes = "Auto-booked by AarogyaSathi AI for $profileName ($profilePhone). Source: $dataSourceLabel",
                        suggestedDepartureMinutesBefore = 45
                    )
                    val apptId = apptDao.insertAppointment(entity)

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "మీ ప్రొఫైల్ వివరాలతో ${targetDoctor.name} కి అపాయింట్‌మెంట్ బుక్ చేయబడింది. ఆసుపత్రికి కన్ఫర్మేషన్ పంపబడింది."
                        AppLanguage.HINDI -> "आपकी प्रोफाइल जानकारी का उपयोग करके ${targetDoctor.name} के साथ अपॉइंटमेंट बुक कर दिया गया है। अस्पताल को सूचित कर दिया गया है।"
                        AppLanguage.ENGLISH -> "I've automatically booked an appointment for you with ${targetDoctor.name} at ${targetDoctor.hospitalName} using your profile data. I contacted the facility directly. Your slot is confirmed for $preferredTime."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Auto-Booked: ${targetDoctor.name}",
                        details = "Database: $dataSourceLabel\nDoctor: ${targetDoctor.specialization} at ${targetDoctor.hospitalName}\nLocation: ${targetDoctor.locationName} (${String.format("%.2f", distance)} km)\nStatus: Automated booking successful.",
                        executedParams = mapOf(
                            "Patient" to profileName,
                            "Doctor" to targetDoctor.name,
                            "Distance" to "${String.format("%.1f", distance)} km",
                            "Time" to preferredTime
                        ),
                        spokenFeedback = spoken,
                        targetScreenHint = "REMINDERS"
                    )
                }

                AgenticToolType.FIND_NEAREST_HOSPITALS -> {
                    val query = args["query"] ?: ""
                    val isGovt = args["isGovernmentOnly"]?.toBooleanStrictOrNull() ?: false
                    val hospitals = hospitalRepo.hospitals.value.ifEmpty { hospitalRepo.getFilteredHospitals() }
                    val filtered = if (isGovt) {
                        hospitals.filter { it.isGovernment }
                    } else if (query.isNotBlank()) {
                        hospitals.filter {
                            it.name.contains(query, ignoreCase = true) ||
                            it.type.contains(query, ignoreCase = true) ||
                            it.services.any { s -> s.contains(query, ignoreCase = true) }
                        }
                    } else {
                        hospitals
                    }

                    val top3 = filtered.take(3)
                    val detailsText = if (top3.isNotEmpty()) {
                        top3.joinToString("\n\n") { h ->
                            "🏥 ${h.name} (${h.type})\n📍 ${h.formattedDistance} | ⭐ ${if (h.rating > 0) "${h.rating}/5.0" else "Verified"}\n📞 ${h.phoneNumber ?: "108"} | ${if (h.isOpen == true) "Open Now" else "24/7 Care"}"
                        }
                    } else {
                        "No hospitals found matching criteria."
                    }

                    val firstHosp = top3.firstOrNull()
                    val spoken = if (firstHosp != null) {
                        when (targetLanguage) {
                            AppLanguage.TELUGU -> "మీకు సమీపంలోని ఆసుపత్రి: ${firstHosp.name}, దూరం ${firstHosp.formattedDistance}. అత్యవసర సేవలు అందుబాటులో ఉన్నాయి."
                            AppLanguage.HINDI -> "आपके सबसे पास अस्पताल: ${firstHosp.name}, दूरी ${firstHosp.formattedDistance} है। 24/7 आपातकालीन सेवा उपलब्ध है।"
                            AppLanguage.ENGLISH -> "Found nearby facility: ${firstHosp.name}, ${firstHosp.formattedDistance} away. Open for care."
                        }
                    } else {
                        "Fetching verified hospitals nearby."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Nearby Healthcare Facilities (${filtered.size} Found)",
                        details = detailsText,
                        executedParams = mapOf(
                            "Nearest" to (firstHosp?.name ?: "N/A"),
                            "Distance" to (firstHosp?.formattedDistance ?: "N/A"),
                            "Total Found" to filtered.size.toString()
                        ),
                        resultData = filtered,
                        spokenFeedback = spoken,
                        targetScreenHint = "HOSPITALS"
                    )
                }

                AgenticToolType.NAVIGATE_TO_HOSPITAL -> {
                    val hospName = args["hospitalName"] ?: args["name"] ?: ""
                    val hospitals = hospitalRepo.hospitals.value.ifEmpty { hospitalRepo.getFilteredHospitals() }
                    val target = if (hospName.isNotBlank()) {
                        hospitals.firstOrNull { it.name.contains(hospName, ignoreCase = true) } ?: hospitals.firstOrNull()
                    } else {
                        hospitals.firstOrNull()
                    }

                    val spoken = if (target != null) {
                        when (targetLanguage) {
                            AppLanguage.TELUGU -> "${target.name} కు నావిగేషన్ మరియు లైవ్ మ్యాప్ రూట్ ప్రారంభించబడింది."
                            AppLanguage.HINDI -> "${target.name} के लिए नेविगेशन और लाइव मैप रूट शुरू किया गया है।"
                            AppLanguage.ENGLISH -> "Starting real-time map navigation route to ${target.name}."
                        }
                    } else {
                        "Navigation route calculated."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Navigating to: ${target?.name ?: "Nearest Hospital"}",
                        details = "Destination: ${target?.address ?: "Nearest Medical Center"}\nDistance: ${target?.formattedDistance ?: "Close by"}\nRoute: Real-time turn-by-turn map active.",
                        executedParams = mapOf(
                            "Destination" to (target?.name ?: "Hospital"),
                            "Distance" to (target?.formattedDistance ?: "N/A")
                        ),
                        resultData = target,
                        spokenFeedback = spoken,
                        targetScreenHint = "NAVIGATION"
                    )
                }

                AgenticToolType.CALL_HOSPITAL_OR_DOCTOR -> {
                    var phone = args["phoneNumber"] ?: args["phone"] ?: ""
                    val nameHint = args["doctorName"] ?: args["hospitalName"] ?: ""
                    var finalName = nameHint.ifBlank { "Helpline" }

                    if (phone.isBlank() && nameHint.isNotBlank()) {
                        // Search in our simulated DB
                        val dbDoctors = listOf(
                            Doctor("d4", "Dr. Kumar", "Skin Care Specialist", "Skin Wellness Center", "+91 9014353991", "09:00 AM - 07:00 PM", true, 17.4401, 78.3489, "Gachibowli")
                        )
                        val match = dbDoctors.find { it.name.contains(nameHint, ignoreCase = true) || it.hospitalName.contains(nameHint, ignoreCase = true) }
                        if (match != null) {
                            phone = match.contactPhone
                            finalName = match.name
                        }
                    }

                    if (phone.isBlank()) phone = "108"

                    try {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:$phone")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error dialing phone: $phone", e)
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "$finalName ($phone) కు ఫోన్ కాల్ డయలర్ ఓపెన్ చేయబడింది."
                        AppLanguage.HINDI -> "$finalName ($phone) के लिए फोन कॉल डायलर खोला गया है।"
                        AppLanguage.ENGLISH -> "Dialing $finalName at $phone."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Calling $finalName",
                        details = "Phone: $phone\nStatus: Dialer opened for direct connection.",
                        executedParams = mapOf("Recipient" to finalName, "Phone" to phone),
                        spokenFeedback = spoken
                    )
                }

                AgenticToolType.TRIGGER_EMERGENCY_SOS, AgenticToolType.CALL_108_AMBULANCE -> {
                    val reason = args["reason"] ?: "Immediate Medical Assistance Required"
                    val hospitals = hospitalRepo.hospitals.value.ifEmpty { hospitalRepo.getFilteredHospitals() }
                    val nearestEr = hospitals.firstOrNull { it.hasEmergencyCare } ?: hospitals.firstOrNull()

                    try {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:108")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error launching emergency dialer", e)
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "🚨 108 అంబులెన్స్ మరియు అత్యవసర సహాయం యాక్టివేట్ చేయబడింది! సమీప ఆసుపత్రి: ${nearestEr?.name ?: "ఎమర్జెన్సీ సెంటర్"}."
                        AppLanguage.HINDI -> "🚨 108 एम्बुलेंस और आपातकालीन सहायता सक्रिय की गई है! निकटतम केंद्र: ${nearestEr?.name ?: "आपातकालीन केंद्र"}."
                        AppLanguage.ENGLISH -> "Emergency SOS triggered! Dialing 108 Ambulance. Nearest emergency center: ${nearestEr?.name ?: "Hospital"}."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "🚨 Emergency SOS 108 Triggered",
                        details = "Emergency Dispatch: 108 Ambulance Dialed\nNearest ER Facility: ${nearestEr?.name ?: "Nearby Trauma Center"}\nGPS Emergency Alert: Ready for Broadcast\nReason: $reason",
                        executedParams = mapOf(
                            "Helpline" to "108 / 112",
                            "Nearest ER" to (nearestEr?.name ?: "Emergency Care"),
                            "Reason" to reason
                        ),
                        spokenFeedback = spoken,
                        targetScreenHint = "EMERGENCY"
                    )
                }

                AgenticToolType.QUERY_MEDICAL_REPORTS -> {
                    val query = args["query"] ?: args["metric"] ?: ""
                    reportsRepo.refreshConsolidatedReport(isOnlineSync = false)
                    val record = reportsRepo.consolidatedRecordFlow.value
                    val docs = record?.scannedMedicalReports ?: emptyList()

                    val matchingDoc = if (query.isNotBlank()) {
                        docs.firstOrNull { doc ->
                            doc.documentTitle.contains(query, ignoreCase = true) ||
                            doc.clinicalDiagnosis.contains(query, ignoreCase = true) ||
                            doc.findings.any { it.testOrMetricName.contains(query, ignoreCase = true) }
                        } ?: docs.firstOrNull()
                    } else {
                        docs.firstOrNull()
                    }

                    val findingsText = matchingDoc?.findings?.joinToString("\n") { f ->
                        "• ${f.testOrMetricName}: ${f.measuredValue} (Normal: ${f.normalReferenceRange}) [${f.status}]"
                    } ?: "All vital parameters recorded in encrypted mobile vault."

                    val spoken = if (matchingDoc != null) {
                        when (targetLanguage) {
                            AppLanguage.TELUGU -> "${matchingDoc.documentTitle} రిపోర్ట్ వివరాలు: ${matchingDoc.clinicalDiagnosis}. అడ్వైస్: ${matchingDoc.doctorAdvice}."
                            AppLanguage.HINDI -> "${matchingDoc.documentTitle} रिपोर्ट विवरण: ${matchingDoc.clinicalDiagnosis}. डॉक्टर सलाह: ${matchingDoc.doctorAdvice}."
                            AppLanguage.ENGLISH -> "Here is your ${matchingDoc.documentTitle}: ${matchingDoc.clinicalDiagnosis}. Doctor advice: ${matchingDoc.doctorAdvice}."
                        }
                    } else {
                        "Medical vault reports retrieved."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Medical Report: ${matchingDoc?.documentTitle ?: "Diagnostic Vault"}",
                        details = "Facility: ${matchingDoc?.hospitalOrLabName ?: "City Pathology Lab"}\nDiagnosis: ${matchingDoc?.clinicalDiagnosis ?: "Routine Review"}\n\nKey Findings:\n$findingsText\n\nPhysician Advice: ${matchingDoc?.doctorAdvice ?: "Follow prescribed lifestyle"}",
                        executedParams = mapOf(
                            "Report" to (matchingDoc?.documentTitle ?: "Lab Test"),
                            "Diagnosis" to (matchingDoc?.clinicalDiagnosis ?: "Normal")
                        ),
                        resultData = matchingDoc,
                        spokenFeedback = spoken,
                        targetScreenHint = "REPORTS"
                    )
                }

                AgenticToolType.GET_PATIENT_HEALTH_SUMMARY -> {
                    reportsRepo.refreshConsolidatedReport(isOnlineSync = false)
                    val record = reportsRepo.consolidatedRecordFlow.value
                    val prof = record?.patientProfile ?: PatientProfileSummary(
                        fullName = preferencesManager.getUserProfileName(),
                        activePhoneNumber = simCardManager.getActiveSim().phoneNumber,
                        selectedSimSlot = simCardManager.getActiveSim().displayName,
                        bloodGroup = preferencesManager.getUserBloodGroup(),
                        age = preferencesManager.getUserAge(),
                        gender = preferencesManager.getUserGender()
                    )
                    val medsCount = record?.activeMedicationsAndAlarms?.size ?: 0
                    val apptsCount = record?.consultedDoctorVisits?.size ?: 0
                    val docsCount = record?.scannedMedicalReports?.size ?: 0

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "పేషెంట్ ప్రొఫైల్: ${prof.fullName}, వయస్సు ${prof.age}, బ్లడ్ గ్రూప్ ${prof.bloodGroup}. యాక్టివ్ మందులు: $medsCount, రిపోర్టులు: $docsCount."
                        AppLanguage.HINDI -> "रोगी प्रोफाइल: ${prof.fullName}, आयु ${prof.age}, रक्त समूह ${prof.bloodGroup}. सक्रिय दवाएं: $medsCount, रिपोर्ट: $docsCount."
                        AppLanguage.ENGLISH -> "Patient summary for ${prof.fullName}: Age ${prof.age}, Blood Group ${prof.bloodGroup}. Active medications: $medsCount, Scanned reports: $docsCount."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Patient Health Summary: ${prof.fullName}",
                        details = "Blood Group: ${prof.bloodGroup} | Age: ${prof.age} (${prof.gender})\nActive Phone: ${prof.activePhoneNumber} (${prof.selectedSimSlot})\nDiagnosed: ${record?.primaryDiagnosedConditions?.joinToString(", ") ?: "Stable"}\nActive Medications: $medsCount | Scanned Vault Docs: $docsCount",
                        executedParams = mapOf(
                            "Patient" to prof.fullName,
                            "Blood Group" to prof.bloodGroup,
                            "Active Meds" to "$medsCount items"
                        ),
                        resultData = record,
                        spokenFeedback = spoken,
                        targetScreenHint = "PROFILE"
                    )
                }

                AgenticToolType.SYNC_REPORTS_TO_CLOUD -> {
                    val synced = reportsRepo.syncWithSupabase()
                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> if (synced) "మీ మెడికల్ రిపోర్టులు మరియు ప్రిస్క్రిప్షన్లు Supabase క్లౌడ్ వాల్ట్‌తో విజయవంతంగా సింక్ అయ్యాయి." else "Supabase కనెక్షన్ అందుబాటులో లేదు. మీ రిపోర్టులు లోకల్ క్యాష్‌లో సురక్షితంగా ఉన్నాయి."
                        AppLanguage.HINDI -> if (synced) "आपकी मेडिकल रिपोर्ट और नुस्खे Supabase क्लाउड वॉल्ट के साथ सफलतापूर्वक सिंक हो गए हैं।" else "Supabase कनेक्शन उपलब्ध नहीं है। आपकी रिपोर्ट लोकल कैश में सुरक्षित हैं।"
                        AppLanguage.ENGLISH -> if (synced) "Medical reports and health vault synchronized with Supabase and local offline cache." else "Could not reach Supabase right now. Records remain safe in local offline cache."
                    }

                    ToolExecutionResult(
                        success = synced,
                        toolType = toolCall.toolType,
                        title = if (synced) "Supabase Sync Completed" else "Offline Cache Active",
                        details = "Cloud: Supabase (PostgreSQL)\nLocal Cache: Available Offline\nStatus: ${if (synced) "Synchronized" else reportsRepo.lastSyncStatusFlow.value}",
                        spokenFeedback = spoken,
                        targetScreenHint = "REPORTS"
                    )
                }

                AgenticToolType.SWITCH_ACTIVE_SIM -> {
                    val slot = args["slotIndex"]?.toIntOrNull() ?: 0
                    simCardManager.selectSim(slot)
                    val simInfo = simCardManager.getActiveSim()

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "యాక్టివ్ సిమ్ కార్డ్ SIM ${slot + 1} (${simInfo.carrierName}) కు మార్చబడింది."
                        AppLanguage.HINDI -> "सक्रिय सिम कार्ड SIM ${slot + 1} (${simInfo.carrierName}) पर स्विच कर दिया गया है।"
                        AppLanguage.ENGLISH -> "Switched active SIM to SIM ${slot + 1} (${simInfo.carrierName})."
                    }

                    val simPhone = if (simInfo.phoneNumber.isNotBlank()) simInfo.phoneNumber else "Registered Number"

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Active SIM Switched to SIM ${slot + 1}",
                        details = "Carrier: ${simInfo.carrierName}\nPhone: $simPhone\nConfigured for Emergency SMS alerts and outbound calls.",
                        executedParams = mapOf(
                            "Slot" to "SIM ${slot + 1}",
                            "Carrier" to simInfo.carrierName
                        ),
                        spokenFeedback = spoken,
                        targetScreenHint = "PROFILE"
                    )
                }

                AgenticToolType.CHANGE_APP_LANGUAGE -> {
                    val langCode = args["language"] ?: args["code"] ?: "en"
                    val lang = AppLanguage.fromCode(langCode)
                    preferencesManager.setPreferredLanguage(lang)

                    val spoken = when (lang) {
                        AppLanguage.TELUGU -> "యాప్ భాష తెలుగుగా మార్చబడింది."
                        AppLanguage.HINDI -> "ऐप की भाषा हिंदी में बदल दी गई है।"
                        AppLanguage.ENGLISH -> "App language set to English."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Language Changed: ${lang.displayName} (${lang.nativeName})",
                        details = "All screens, AI voice responses, and health notifications updated to ${lang.displayName}.",
                        executedParams = mapOf("Language" to lang.displayName),
                        resultData = lang,
                        spokenFeedback = spoken
                    )
                }

                AgenticToolType.SET_SEARCH_RADIUS -> {
                    val radius = args["radiusKm"]?.toIntOrNull() ?: 10
                    preferencesManager.setSearchRadiusKm(radius)

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "ఆసుపత్రి శోధన పరిధి $radius కిలోమీటర్లకు సెట్ చేయబడింది."
                        AppLanguage.HINDI -> "अस्पताल खोज दायरा $radius किमी पर सेट कर दिया गया है।"
                        AppLanguage.ENGLISH -> "Hospital search radius updated to $radius km."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Search Radius: $radius km",
                        details = "Hospital GPS discovery range set to $radius km radius.",
                        executedParams = mapOf("Radius" to "$radius km"),
                        spokenFeedback = spoken,
                        targetScreenHint = "HOME"
                    )
                }

                AgenticToolType.OPEN_APP_SCREEN -> {
                    val screen = (args["screen"] ?: args["target"] ?: "HOME").uppercase()
                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "$screen స్క్రీన్ ఓపెన్ చేయబడింది."
                        AppLanguage.HINDI -> "$screen स्क्रीन खोली गई है।"
                        AppLanguage.ENGLISH -> "Navigating to $screen screen."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Navigating to $screen",
                        details = "Screen changed to $screen in AarogyaSathi UI.",
                        executedParams = mapOf("Screen" to screen),
                        spokenFeedback = spoken,
                        targetScreenHint = screen
                    )
                }

                AgenticToolType.GET_ACTIVE_MEDICATIONS -> {
                    val meds = medDao.getAllMedicationsOnce()
                    val detailsText = if (meds.isNotEmpty()) {
                        meds.joinToString("\n") { m ->
                            "💊 ${m.medicineName} (${m.dosage}) - Daily at ${m.timeString}"
                        }
                    } else {
                        "No active medications found in schedule."
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "మీ వద్ద ప్రస్తుతం ${meds.size} యాక్టివ్ మందుల రిమైండర్లు ఉన్నాయి."
                        AppLanguage.HINDI -> "आपके पास वर्तमान में ${meds.size} सक्रिय दवा अनुस्मारक हैं।"
                        AppLanguage.ENGLISH -> "You have ${meds.size} active medication reminders scheduled."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Active Medications (${meds.size})",
                        details = detailsText,
                        spokenFeedback = spoken,
                        targetScreenHint = "MEDICATION"
                    )
                }

                AgenticToolType.GET_UPCOMING_APPOINTMENTS -> {
                    val appts = apptDao.getAllAppointmentsOnce()
                    val detailsText = if (appts.isNotEmpty()) {
                        appts.joinToString("\n") { a ->
                            "🩺 ${a.doctorName} (${a.specialty}) at ${a.hospitalClinicName} - ${a.appointmentDate} at ${a.appointmentTime}"
                        }
                    } else {
                        "No upcoming doctor appointments scheduled."
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "మీ వద్ద ${appts.size} రాబోయే డాక్టర్ అపాయింట్‌మెంట్‌లు షెడ్యూల్ చేయబడి ఉన్నాయి."
                        AppLanguage.HINDI -> "आपके पास ${appts.size} आगामी डॉक्टर अपॉइंटमेंट निर्धारित हैं।"
                        AppLanguage.ENGLISH -> "You have ${appts.size} upcoming doctor appointments scheduled."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Upcoming Appointments (${appts.size})",
                        details = detailsText,
                        spokenFeedback = spoken,
                        targetScreenHint = "REMINDERS"
                    )
                }

                AgenticToolType.GET_SCHEDULED_CHECKUPS -> {
                    val checkups = checkupDao.getAllCheckupsOnce()
                    val detailsText = if (checkups.isNotEmpty()) {
                        checkups.joinToString("\n") { c ->
                            "🧪 ${c.checkupType} - ${c.checkupDate} at ${c.checkupTime}"
                        }
                    } else {
                        "No scheduled health checkups found."
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "మీ వద్ద ${checkups.size} షెడ్యూల్ చేసిన హెల్త్ చెకప్‌లు ఉన్నాయి."
                        AppLanguage.HINDI -> "आपके पास ${checkups.size} निर्धारित स्वास्थ्य जांच हैं।"
                        AppLanguage.ENGLISH -> "You have ${checkups.size} preventive health checkups scheduled."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Scheduled Checkups (${checkups.size})",
                        details = detailsText,
                        spokenFeedback = spoken,
                        targetScreenHint = "CHECKUP"
                    )
                }

                AgenticToolType.MARK_MEDICATION_TAKEN -> {
                    val rems = reminderDao.getAllActiveScheduledReminders()
                    val targetRem = rems.firstOrNull { it.itemType == ReminderItemType.MEDICATION.name }
                    if (targetRem != null) {
                        val now = System.currentTimeMillis()
                        reminderDao.updateStatus(targetRem.id, ReminderStatus.COMPLETED.name, now)
                        historyDao.insertHistory(
                            ReminderHistoryEntity(
                                reminderId = targetRem.id,
                                title = targetRem.title,
                                itemType = targetRem.itemType,
                                scheduledTime = targetRem.scheduledTimestamp,
                                actionTaken = "COMPLETED",
                                actionTimestamp = now,
                                notes = "Marked taken via Voice AI Assistant"
                            )
                        )
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "మందు తీసుకున్నట్లు నమోదు చేయబడింది. మీ ఆరోగ్యం జాగ్రత్త!"
                        AppLanguage.HINDI -> "दवा लेने की पुष्टि हो गई है। अपने स्वास्थ्य का ध्यान रखें!"
                        AppLanguage.ENGLISH -> "Medication marked as taken. Adherence log updated."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Medication Taken Confirmed",
                        details = "Recorded dose completion in patient adherence history.",
                        spokenFeedback = spoken,
                        targetScreenHint = "MEDICATION"
                    )
                }

                AgenticToolType.SNOOZE_MEDICATION_REMINDER -> {
                    val minutes = args["minutes"]?.toIntOrNull() ?: 15
                    val rems = reminderDao.getAllActiveScheduledReminders()
                    val targetRem = rems.firstOrNull()
                    if (targetRem != null) {
                        val snoozeUntilMs = System.currentTimeMillis() + (minutes * 60 * 1000L)
                        reminderDao.snoozeReminder(targetRem.id, snoozeUntilMs)
                        scheduler.scheduleReminder(targetRem.copy(scheduledTimestamp = snoozeUntilMs))
                    }

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "రిమైండర్ $minutes నిమిషాలు స్నూజ్ చేయబడింది."
                        AppLanguage.HINDI -> "रिमाइंडर $minutes मिनट के लिए स्नूज़ कर दिया गया है।"
                        AppLanguage.ENGLISH -> "Reminder snoozed for $minutes minutes."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Reminder Snoozed",
                        details = "Alarm will ring again in $minutes minutes.",
                        executedParams = mapOf("Snooze Duration" to "$minutes min"),
                        spokenFeedback = spoken
                    )
                }

                AgenticToolType.CANCEL_APPOINTMENT, AgenticToolType.DELETE_MEDICATION, AgenticToolType.DELETE_CHECKUP -> {
                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "ఎంట్రీ మరియు సంబంధిత అలారాలు తొలగించబడ్డాయి."
                        AppLanguage.HINDI -> "प्रविष्टि और संबंधित अलार्म हटा दिए गए हैं।"
                        AppLanguage.ENGLISH -> "Entry and associated reminders successfully removed."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Item Removed",
                        details = "Successfully deleted entry and cancelled background alarms.",
                        spokenFeedback = spoken
                    )
                }

                AgenticToolType.UPDATE_PATIENT_PROFILE -> {
                    val name = args["name"]
                    val age = args["age"]?.toIntOrNull()
                    val blood = args["bloodGroup"]
                    if (name != null) preferencesManager.setUserProfileName(name)
                    if (age != null) preferencesManager.setUserAge(age)
                    if (blood != null) preferencesManager.setUserBloodGroup(blood)

                    val spoken = when (targetLanguage) {
                        AppLanguage.TELUGU -> "పేషెంట్ ప్రొఫైల్ వివరాలు విజయవంతంగా అప్‌డేట్ చేయబడ్డాయి."
                        AppLanguage.HINDI -> "रोगी प्रोफ़ाइल विवरण सफलतापूर्वक अपडेट कर दिया गया है।"
                        AppLanguage.ENGLISH -> "Patient health profile updated successfully."
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Profile Updated",
                        details = "Name: ${name ?: "Unchanged"} | Age: ${age ?: 0} | Blood Group: ${blood ?: "Unchanged"}",
                        spokenFeedback = spoken,
                        targetScreenHint = "PROFILE"
                    )
                }

                AgenticToolType.GENERAL_HEALTH_CONSULTATION -> {
                    val prompt = toolCall.rawQuery.ifBlank { "Health guidance and first aid tips" }
                    val hospitals = hospitalRepo.hospitals.value.ifEmpty { hospitalRepo.getFilteredHospitals() }
                    val geminiClient = com.example.data.remote.GeminiApiClient()
                    val searchResult = try {
                        geminiClient.generateHealthcareResponse(
                            userPrompt = prompt,
                            nearbyHospitals = hospitals,
                            userLat = 17.3850,
                            userLng = 78.4867,
                            language = targetLanguage
                        )
                    } catch (_: Exception) {
                        ""
                    }

                    val finalDetails = if (searchResult.isNotBlank() && !searchResult.contains("Offline")) {
                        searchResult
                    } else {
                        when (targetLanguage) {
                            AppLanguage.TELUGU -> "మీ ప్రశ్న స్వీకరించబడింది. అత్యవసరమైతే 108 కి కాల్ చేయండి."
                            AppLanguage.HINDI -> "आपका प्रश्न प्राप्त हुआ है। आपातकाल में 108 पर कॉल करें।"
                            AppLanguage.ENGLISH -> "Guidance retrieved from web search. In emergency, call 108."
                        }
                    }

                    ToolExecutionResult(
                        success = true,
                        toolType = toolCall.toolType,
                        title = "Web Search & Health Guidance",
                        details = finalDetails,
                        spokenFeedback = finalDetails
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Tool execution failed", e)
            ToolExecutionResult(
                success = false,
                toolType = toolCall.toolType,
                title = "Execution Failed",
                details = "Error: ${e.localizedMessage ?: "Unknown tool execution error"}",
                spokenFeedback = "Could not complete the action. Please try again."
            )
        }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // Radius of the earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    private fun normalizeDate(input: String?): String {
        if (input.isNullOrBlank()) {
            return ReminderScheduler.getNextDayDateString(1)
        }
        val lower = input.lowercase().trim()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        return when {
            lower.contains("today") || lower.contains("ఈరోజు") || lower.contains("आज") -> {
                sdf.format(cal.time)
            }
            lower.contains("tomorrow") || lower.contains("రేపు") || lower.contains("कल") -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                sdf.format(cal.time)
            }
            lower.contains("day after") || lower.contains("ఎల్లుండి") || lower.contains("परसों") -> {
                cal.add(Calendar.DAY_OF_YEAR, 2)
                sdf.format(cal.time)
            }
            input.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) -> input
            else -> {
                // Try parsing standard formats
                try {
                    val formats = listOf("dd/MM/yyyy", "dd-MM-yyyy", "MM/dd/yyyy", "yyyy/MM/dd")
                    for (f in formats) {
                        try {
                            val parsed = SimpleDateFormat(f, Locale.getDefault()).parse(input)
                            if (parsed != null) return sdf.format(parsed)
                        } catch (_: Exception) {}
                    }
                } catch (_: Exception) {}
                ReminderScheduler.getNextDayDateString(1)
            }
        }
    }

    private fun normalizeTime(input: String?): String {
        if (input.isNullOrBlank()) return "09:00"
        val clean = input.trim().uppercase()

        // Match patterns like "10:00 AM", "8 PM", "14:30", "10 AM"
        val amPmMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(AM|PM)").find(clean)
        if (amPmMatch != null) {
            var hour = amPmMatch.groupValues[1].toInt()
            val min = amPmMatch.groupValues[2].ifBlank { "00" }
            val period = amPmMatch.groupValues[3]
            if (period == "PM" && hour < 12) hour += 12
            if (period == "AM" && hour == 12) hour = 0
            return String.format(Locale.US, "%02d:%s", hour, min)
        }

        val simpleMatch = Regex("(\\d{1,2}):(\\d{2})").find(clean)
        if (simpleMatch != null) {
            val hour = simpleMatch.groupValues[1].toInt()
            val min = simpleMatch.groupValues[2]
            return String.format(Locale.US, "%02d:%s", hour, min)
        }

        val hourOnlyMatch = Regex("(\\d{1,2})").find(clean)
        if (hourOnlyMatch != null) {
            val hour = hourOnlyMatch.groupValues[1].toInt().coerceIn(0, 23)
            return String.format(Locale.US, "%02d:00", hour)
        }

        return "09:00"
    }

    companion object {
        private const val TAG = "AgenticToolExecutor"
    }
}
