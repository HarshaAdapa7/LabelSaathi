package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.*
import com.example.data.entity.*
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.SimCardInfo
import com.example.data.local.SimCardManager
import com.example.data.model.*
import com.example.data.remote.GeminiApiClient
import com.example.data.repository.*
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    HOME("Home"),
    DOCTORS("Doctors"),
    ASSISTANT("AI"),
    EMERGENCY("Emergency"),
    PROFILE("Profile")
}

enum class SubScreen {
    MEDICATIONS,
    APPOINTMENTS,
    CHECKUPS,
    REMINDERS_TIMELINE,
    FIRST_AID_GUIDE,
    YOUR_REPORTS,
    SETTINGS,
    DOCTOR_PORTAL,
    NOTIFICATIONS
}

enum class AssistantMode {
    REMINDER_AGENT,
    HOSPITAL_LOCATOR
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val prefsManager = PreferencesManager(application)
    private val geminiClient = GeminiApiClient()
    val reminderScheduler = ReminderScheduler(application)
    val toolExecutor = ToolExecutor(application, db, reminderScheduler)
    val localAiAgent = OnDeviceHealthcareAgent()

    val routesRepository = RoutesRepository(application)
    val locationRepository = LocationRepository(application, viewModelScope)
    val hospitalRepository = HospitalRepository(application, db.hospitalDao(), viewModelScope)
    val transportRepository = TransportRepository(application, viewModelScope)

    val medicationRepository = MedicationRepository(db.medicationDao())
    val appointmentRepository = AppointmentRepository(db.appointmentDao())
    val checkupRepository = CheckupRepository(db.checkupDao())
    val reminderRepository = ReminderRepository(db.reminderDao(), db.reminderHistoryDao(), reminderScheduler)
    val notificationDao = db.notificationDao()
    val apptDao = db.appointmentDao()

    val notifications: StateFlow<List<NotificationEntity>> = notificationDao.getAllNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Doctor Login State
    private val _isDoctorLoggedIn = MutableStateFlow(false)
    val isDoctorLoggedIn: StateFlow<Boolean> = _isDoctorLoggedIn.asStateFlow()

    private val _doctorUsername = MutableStateFlow("")
    val doctorUsername: StateFlow<String> = _doctorUsername.asStateFlow()

    fun loginDoctorWithSupabase(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            onResult(false, "Please enter your email and password.")
            return
        }
        if (!supabaseClient.isConfigured()) {
            onResult(false, "Supabase is not configured. Add SUPABASE_URL and SUPABASE_ANON_KEY in .env or Reports settings.")
            return
        }
        viewModelScope.launch {
            val result = supabaseClient.signInWithEmailPassword(cleanEmail, password)
            result.onSuccess { session ->
                _isDoctorLoggedIn.value = true
                _doctorUsername.value = session.email
                onResult(true, null)
            }.onFailure { err ->
                onResult(false, err.message ?: "Invalid credentials. Please try again.")
            }
        }
    }

    fun logoutDoctor() {
        supabaseClient.signOut()
        _isDoctorLoggedIn.value = false
        _doctorUsername.value = ""
    }

    fun bookAppointmentRequest(
        doctorName: String,
        hospitalName: String,
        patientName: String,
        patientPhone: String,
        patientLocation: String,
        diseaseDescription: String,
        date: String = ReminderScheduler.getTodayDateString(),
        time: String = "10:00"
    ) {
        viewModelScope.launch {
            val appt = AppointmentEntity(
                doctorName = doctorName,
                hospitalClinicName = hospitalName,
                appointmentDate = date,
                appointmentTime = time,
                patientName = patientName,
                patientPhone = patientPhone,
                patientLocation = patientLocation,
                diseaseDescription = diseaseDescription,
                status = "PENDING"
            )
            apptDao.insertAppointment(appt)
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "Appointment Request Submitted",
                    message = "Your request with Dr. $doctorName ($hospitalName) has been sent successfully."
                )
            )
        }
    }

    fun updateAppointmentStatus(appointmentId: Long, newStatus: String) {
        viewModelScope.launch {
            val list = apptDao.getAllAppointmentsOnce()
            val appt = list.find { it.id == appointmentId }
            if (appt != null) {
                val updated = appt.copy(status = newStatus)
                apptDao.updateAppointment(updated)
                val notifTitle = if (newStatus == "ACCEPTED") "Appointment Accepted!" else "Appointment Rejected"
                val notifMsg = if (newStatus == "ACCEPTED") {
                    "Dr. ${appt.doctorName} has accepted your appointment request for ${appt.appointmentDate} at ${appt.appointmentTime}."
                } else {
                    "Dr. ${appt.doctorName} has declined your appointment request."
                }
                notificationDao.insertNotification(
                    NotificationEntity(
                        title = notifTitle,
                        message = notifMsg
                    )
                )
            }
        }
    }

    // SIM Card, Profile & Supabase Client Management
    private val secureSessionStore = com.example.data.local.SecureSessionStore(application)
    val supabaseClient = com.example.data.remote.SupabaseClient(prefsManager, secureSessionStore)
    val simCardManager = SimCardManager(application, prefsManager)
    val medicalReportsRepository = MedicalReportsRepository(application, db, prefsManager, simCardManager, supabaseClient)

    private val _availableSims = MutableStateFlow<List<SimCardInfo>>(emptyList())
    val availableSims: StateFlow<List<SimCardInfo>> = _availableSims.asStateFlow()

    private val _activeSim = MutableStateFlow<SimCardInfo>(simCardManager.getActiveSim())
    val activeSim: StateFlow<SimCardInfo> = _activeSim.asStateFlow()

    private val _userProfileName = MutableStateFlow(prefsManager.getUserProfileName())
    val userProfileName: StateFlow<String> = _userProfileName.asStateFlow()

    private val _userBloodGroup = MutableStateFlow(prefsManager.getUserBloodGroup())
    val userBloodGroup: StateFlow<String> = _userBloodGroup.asStateFlow()

    private val _userAge = MutableStateFlow(prefsManager.getUserAge())
    val userAge: StateFlow<Int> = _userAge.asStateFlow()

    private val _userGender = MutableStateFlow(prefsManager.getUserGender())
    val userGender: StateFlow<String> = _userGender.asStateFlow()

    // Medical Reports & Supabase Sync State
    val supabaseUserEmail: StateFlow<String?> = supabaseClient.currentUserEmail
    val consolidatedReport: StateFlow<ConsolidatedPatientHealthRecord?> = medicalReportsRepository.consolidatedRecordFlow
    val rawJsonReport: StateFlow<String> = medicalReportsRepository.rawJsonReportFlow
    val isReportSyncing: StateFlow<Boolean> = medicalReportsRepository.isSyncingFlow
    val reportSyncStatus: StateFlow<String> = medicalReportsRepository.lastSyncStatusFlow

    // Language & Onboarding
    val language: StateFlow<AppLanguage> = prefsManager.languageFlow
    private val _isLanguageOnboarded = MutableStateFlow(prefsManager.isLanguageOnboarded())
    val isLanguageOnboarded: StateFlow<Boolean> = _isLanguageOnboarded.asStateFlow()

    // Theme Preference (SYSTEM, LIGHT, DARK)
    val themeMode: StateFlow<String> = prefsManager.themeFlow

    fun setThemeMode(mode: String) {
        prefsManager.setThemeMode(mode)
    }

    // Navigation & Tabs
    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _currentSubScreen = MutableStateFlow<SubScreen?>(null)
    val currentSubScreen: StateFlow<SubScreen?> = _currentSubScreen.asStateFlow()

    // Assistant Mode
    private val _assistantMode = MutableStateFlow(AssistantMode.REMINDER_AGENT)
    val assistantMode: StateFlow<AssistantMode> = _assistantMode.asStateFlow()

    // Selected Hospital for Detail View / Navigation
    private val _selectedHospital = MutableStateFlow<Hospital?>(null)
    val selectedHospital: StateFlow<Hospital?> = _selectedHospital.asStateFlow()

    // Active Route
    private val _routeInfo = MutableStateFlow<RouteInfo?>(null)
    val routeInfo: StateFlow<RouteInfo?> = _routeInfo.asStateFlow()

    private val _isCalculatingRoute = MutableStateFlow(false)
    val isCalculatingRoute: StateFlow<Boolean> = _isCalculatingRoute.asStateFlow()

    // AI Assistant Chat Messages
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    // Pending AI Proposal for Confirmation Card in Chat
    private val _pendingProposal = MutableStateFlow<StructuredAIOutput?>(null)
    val pendingProposal: StateFlow<StructuredAIOutput?> = _pendingProposal.asStateFlow()

    // Location State
    val currentLocation: StateFlow<LocationData> = locationRepository.currentLocation
    val isLiveLocationActive: StateFlow<Boolean> = locationRepository.isLiveLocationActive
    val isUpdatingHospitals: StateFlow<Boolean> = locationRepository.isUpdating

    // Filters & Radius
    val selectedFilter: StateFlow<HospitalFilter> = hospitalRepository.selectedFilter
    val searchQuery: StateFlow<String> = hospitalRepository.searchQuery
    val searchRadiusKm: StateFlow<Int> = hospitalRepository.searchRadiusKm
    val isHospitalsLoading: StateFlow<Boolean> = hospitalRepository.isLoading
    val isOffline: StateFlow<Boolean> = hospitalRepository.isOffline

    // Transporting / Travel Services State & Filter
    val transportServices: StateFlow<List<TransportService>> = transportRepository.transportServices
    val transportRadiusKm: StateFlow<Int> = transportRepository.transportRadiusKm
    val isTransportLoading: StateFlow<Boolean> = transportRepository.isLoading

    // Filtered Hospitals List
    val filteredHospitals: StateFlow<List<Hospital>> = combine(
        hospitalRepository.hospitals,
        hospitalRepository.selectedFilter,
        hospitalRepository.searchQuery
    ) { _, _, _ ->
        hospitalRepository.getFilteredHospitals()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Emergency Contact & Nearest Doctor Flows
    val emergencyContactName: StateFlow<String> = prefsManager.emergencyContactNameFlow
    val emergencyContactPhone: StateFlow<String> = prefsManager.emergencyContactPhoneFlow

    val nearestEmergencyHospital: StateFlow<Hospital?> = hospitalRepository.hospitals.map { list ->
        list.firstOrNull { it.hasEmergencyCare } ?: list.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val nearestEmergencyDoctor: StateFlow<Doctor?> = nearestEmergencyHospital.map { hospital ->
        hospital?.doctors?.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Doctor Data (Dr. Kumar only)
    private val _doctors = MutableStateFlow<List<Doctor>>(
        listOf(
            Doctor(
                id = "d4",
                name = "Dr. Kumar",
                specialization = "Skin Care Specialist",
                hospitalName = "Skin Wellness Center",
                contactPhone = "+91 9014353991",
                availableHours = "09:00 AM - 07:00 PM",
                latitude = 17.4401,
                longitude = 78.3489,
                locationName = "Gachibowli"
            )
        )
    )
    val doctors: StateFlow<List<Doctor>> = combine(
        _doctors,
        currentLocation
    ) { docs, loc ->
        docs.map { doc ->
            val dist = calculateDistance(loc.latitude, loc.longitude, doc.latitude, doc.longitude)
            doc.copy(distanceKm = dist)
        }.sortedBy { it.distanceKm }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    private val _showEmergencySosDialog = MutableStateFlow(false)
    val showEmergencySosDialog: StateFlow<Boolean> = _showEmergencySosDialog.asStateFlow()

    // Healthcare Data State Flows
    val medications: StateFlow<List<MedicationEntity>> = medicationRepository.allMedications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val appointments: StateFlow<List<AppointmentEntity>> = appointmentRepository.upcomingAppointments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val checkups: StateFlow<List<CheckupEntity>> = checkupRepository.upcomingCheckups.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allReminders: StateFlow<List<ReminderEntity>> = reminderRepository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reminderHistory: StateFlow<List<ReminderHistoryEntity>> = reminderRepository.reminderHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Today's Reminders (Calculated from start to end of today)
    val todayReminders: StateFlow<List<ReminderEntity>> = allReminders.map { list ->
        val todayStr = ReminderScheduler.getTodayDateString()
        val startMs = ReminderScheduler.getStartOfDayMs(todayStr)
        val endMs = ReminderScheduler.getEndOfDayMs(todayStr)
        list.filter { it.scheduledTimestamp in startMs..endMs }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Wire 500m significant movement listener
        locationRepository.onSignificantMovementListener = { newLoc ->
            hospitalRepository.refreshNearbyHospitals(
                userLat = newLoc.latitude,
                userLng = newLoc.longitude,
                radiusKm = searchRadiusKm.value
            )
            transportRepository.refreshTransportServices(
                userLat = newLoc.latitude,
                userLng = newLoc.longitude,
                radiusKm = transportRadiusKm.value
            )
        }

        // Initial hospital & transport fetch
        val loc = currentLocation.value
        hospitalRepository.refreshNearbyHospitals(loc.latitude, loc.longitude, searchRadiusKm.value)
        transportRepository.refreshTransportServices(loc.latitude, loc.longitude, transportRadiusKm.value)

        // Seed welcome AI message
        seedWelcomeMessage()

        // Initialize SIM Cards & Medical Reports local store
        refreshSimCards()
        viewModelScope.launch {
            medicalReportsRepository.initializeAndLoad()
        }
    }

    private fun seedWelcomeMessage() {
        val lang = language.value
        val welcomeText = when (lang) {
            AppLanguage.TELUGU -> "నమస్కారం! నేను మీ హెల్త్‌కేర్ రిమైండర్ & హాస్పిటల్ గైడ్ AI ఏజెంట్‌ని. మందుల షెడ్యూల్స్, డాక్టర్ అపాయింట్‌మెంట్‌లు లేదా సమీపంలోని ఆసుపత్రుల కోసం నన్ను అడగండి."
            AppLanguage.HINDI -> "नमस्ते! मैं आपका हेल्थकेयर रिमाइंडर और अस्पताल लोकेटर AI एजेंट हूँ। दवाई याद दिलाने, डॉक्टर अपॉइंटमेंट या नजदीकी अस्पतालों के लिए पूछें।"
            AppLanguage.ENGLISH -> "Hello! I am your On-Device Healthcare Reminder Agent. You can say: \"Remind me to take Metformin at 8 PM for 30 days\" or ask for hospital guidance."
        }
        _chatMessages.value = listOf(
            ChatMessage(
                sender = MessageSender.ASSISTANT,
                text = welcomeText
            )
        )
    }

    fun setLanguage(lang: AppLanguage) {
        prefsManager.setPreferredLanguage(lang)
        _isLanguageOnboarded.value = true
        seedWelcomeMessage()
    }

    fun switchTab(tab: MainTab) {
        _currentTab.value = tab
        _currentSubScreen.value = null
    }

    fun navigateToSubScreen(subScreen: SubScreen?) {
        _currentSubScreen.value = subScreen
    }

    fun setAssistantMode(mode: AssistantMode) {
        _assistantMode.value = mode
    }

    fun setFilter(filter: HospitalFilter) {
        hospitalRepository.setFilter(filter)
    }

    fun setSearchQuery(query: String) {
        hospitalRepository.setSearchQuery(query)
    }

    fun setSearchRadius(radiusKm: Int) {
        prefsManager.setSearchRadiusKm(radiusKm)
        val loc = currentLocation.value
        hospitalRepository.setSearchRadiusKm(radiusKm, loc.latitude, loc.longitude)
    }

    fun setTransportRadius(radiusKm: Int) {
        val loc = currentLocation.value
        transportRepository.setTransportRadius(radiusKm, loc.latitude, loc.longitude)
    }

    fun callTransport(phone: String) {
        routesRepository.makePhoneCall(phone)
    }

    fun selectHospital(hospital: Hospital?) {
        _selectedHospital.value = hospital
    }

    fun startLocationTracking() {
        locationRepository.startLocationUpdates()
    }

    fun refreshHospitals() {
        val loc = currentLocation.value
        hospitalRepository.refreshNearbyHospitals(loc.latitude, loc.longitude, searchRadiusKm.value)
    }

    fun calculateRouteForHospital(hospital: Hospital) {
        _selectedHospital.value = hospital
        _isCalculatingRoute.value = true
        viewModelScope.launch {
            val loc = currentLocation.value
            val route = routesRepository.calculateRoute(
                originLat = loc.latitude,
                originLng = loc.longitude,
                hospital = hospital
            )
            _routeInfo.value = route
            _isCalculatingRoute.value = false
        }
    }

    // --- Healthcare Reminder CRUD Operations ---

    fun createMedication(
        name: String,
        dosage: String,
        time: String,
        frequency: String,
        startDate: String,
        endDate: String,
        notes: String
    ) {
        viewModelScope.launch {
            val proposal = StructuredAIOutput(
                intent = IntentType.CREATE_MEDICATION,
                medicineName = name,
                dosage = dosage,
                time = time,
                frequency = frequency,
                startDate = startDate,
                endDate = endDate,
                durationDays = 30
            )
            toolExecutor.createMedicationFromProposal(proposal)
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            toolExecutor.deleteMedication(id)
        }
    }

    fun createAppointment(
        doctorName: String,
        hospitalName: String,
        date: String,
        time: String,
        doctorPhone: String,
        notes: String,
        departureOffsetMinutes: Int
    ) {
        viewModelScope.launch {
            val appt = AppointmentEntity(
                doctorName = doctorName,
                hospitalClinicName = hospitalName,
                appointmentDate = date,
                appointmentTime = time,
                doctorPhone = doctorPhone,
                notes = notes,
                suggestedDepartureMinutesBefore = departureOffsetMinutes
            )
            val apptId = appointmentRepository.insertAppointment(appt)
            val apptTimestamp = ReminderScheduler.calculateTimestamp(date, time)

            // Main Reminder
            val reminder = ReminderEntity(
                itemType = ReminderItemType.APPOINTMENT.name,
                targetItemId = apptId,
                title = "Doctor Appointment: $doctorName",
                description = "You have an appointment with $doctorName${if (hospitalName.isNotBlank()) " at $hospitalName" else ""} at $time.",
                scheduledTimestamp = apptTimestamp,
                timeString = time,
                dateString = date,
                frequency = "ONCE"
            )
            reminderRepository.insertReminder(reminder)

            // Departure Reminder
            val depTime = apptTimestamp - (departureOffsetMinutes * 60 * 1000L)
            if (depTime > System.currentTimeMillis()) {
                val depReminder = ReminderEntity(
                    itemType = ReminderItemType.APPOINTMENT.name,
                    targetItemId = apptId,
                    title = "🚗 Suggested Departure for $doctorName",
                    description = "Time to leave soon for your $time appointment at $hospitalName.",
                    scheduledTimestamp = depTime,
                    timeString = time,
                    dateString = date,
                    frequency = "ONCE",
                    travelReminderOffsetMinutes = departureOffsetMinutes
                )
                reminderRepository.insertReminder(depReminder)
            }
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            toolExecutor.deleteAppointment(id)
        }
    }

    fun createCheckup(
        checkupType: String,
        date: String,
        time: String,
        doctorName: String,
        hospitalName: String,
        intervals: String,
        notes: String
    ) {
        viewModelScope.launch {
            val proposal = StructuredAIOutput(
                intent = IntentType.CREATE_CHECKUP,
                checkupType = checkupType,
                checkupDate = date,
                checkupTime = time,
                doctorName = doctorName,
                hospitalName = hospitalName,
                intervalsConfig = intervals
            )
            toolExecutor.createCheckupFromProposal(proposal)
        }
    }

    fun deleteCheckup(id: Long) {
        viewModelScope.launch {
            toolExecutor.deleteCheckup(id)
        }
    }

    fun markReminderCompleted(id: Long) {
        viewModelScope.launch {
            toolExecutor.markReminderCompleted(id)
        }
    }

    fun snoozeReminder(id: Long, minutes: Int) {
        viewModelScope.launch {
            toolExecutor.snoozeReminder(id, minutes)
        }
    }

    fun cancelReminder(id: Long) {
        viewModelScope.launch {
            toolExecutor.cancelReminder(id)
        }
    }

    // --- On-Device AI Agent Chat & Confirmation Flow ---

    fun sendAiMessage(userText: String) {
        if (userText.isBlank()) return
        val userMsg = ChatMessage(sender = MessageSender.USER, text = userText)
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiThinking.value = true

        viewModelScope.launch {
            val medSummary = consolidatedReport.value?.aiMedicalAssistantContextSummary
            if (_assistantMode.value == AssistantMode.REMINDER_AGENT) {
                // Fully offline on-device structured agent processing with Medical Reports context
                val output = localAiAgent.processUserMessage(
                    message = userText,
                    language = language.value,
                    medicalContext = medSummary
                )
                _isAiThinking.value = false

                if (output.needsConfirmation) {
                    _pendingProposal.value = output
                } else {
                    _pendingProposal.value = null
                }

                val botMsg = ChatMessage(
                    sender = MessageSender.ASSISTANT,
                    text = output.conversationalResponse,
                    proposal = if (output.needsConfirmation) output else null
                )
                _chatMessages.value = _chatMessages.value + botMsg
            } else {
                // Hospital locator mode via cloud Gemini
                val loc = currentLocation.value
                val hospitals = hospitalRepository.hospitals.value
                val responseText = geminiClient.generateHealthcareResponse(
                    userPrompt = userText,
                    nearbyHospitals = hospitals,
                    userLat = loc.latitude,
                    userLng = loc.longitude,
                    language = language.value
                )

                val suggestedHospitals = hospitals.filter { h ->
                    userText.lowercase().contains(h.name.lowercase().take(6)) ||
                            (userText.contains("nearest", ignoreCase = true) && h == hospitals.minByOrNull { it.distanceMeters }) ||
                            (userText.contains("government", ignoreCase = true) && h.isGovernment)
                }.take(2)

                val botMsg = ChatMessage(
                    sender = MessageSender.ASSISTANT,
                    text = responseText,
                    suggestedHospitals = suggestedHospitals
                )
                _chatMessages.value = _chatMessages.value + botMsg
                _isAiThinking.value = false
            }
        }
    }

    fun confirmPendingProposal(proposal: StructuredAIOutput) {
        viewModelScope.launch {
            when (proposal.intent) {
                IntentType.CREATE_MEDICATION -> {
                    val validation = ActionValidator.validateMedicationProposal(proposal)
                    if (validation is ActionValidator.ValidationResult.Valid) {
                        toolExecutor.createMedicationFromProposal(proposal)
                        _pendingProposal.value = null
                        localAiAgent.clearPendingDraft()
                        val successText = when (language.value) {
                            AppLanguage.TELUGU -> "✅ మందు రిమైండర్ విజయవంతంగా షెడ్యూల్ చేయబడింది మరియు అలారాలు సెట్ చేయబడ్డాయి!"
                            AppLanguage.HINDI -> "✅ दवाई का रिमाइंडर और अलार्म सफलतापूर्वक सेट कर दिया गया है!"
                            AppLanguage.ENGLISH -> "✅ Medication reminder successfully scheduled and alarms set!"
                        }
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            sender = MessageSender.SYSTEM,
                            text = successText
                        )
                    }
                }
                IntentType.CREATE_APPOINTMENT -> {
                    val validation = ActionValidator.validateAppointmentProposal(proposal)
                    if (validation is ActionValidator.ValidationResult.Valid) {
                        toolExecutor.createAppointmentFromProposal(proposal)
                        _pendingProposal.value = null
                        localAiAgent.clearPendingDraft()
                        val successText = when (language.value) {
                            AppLanguage.TELUGU -> "✅ డాక్టర్ అపాయింట్‌మెంట్ మరియు ప్రయాణ అలర్ట్‌లు షెడ్యూల్ చేయబడ్డాయి!"
                            AppLanguage.HINDI -> "✅ डॉक्टर अपॉइंटमेंट और यात्रा अलर्ट सफलतापूर्वक सेट कर दिए गए हैं!"
                            AppLanguage.ENGLISH -> "✅ Doctor appointment and departure alerts successfully scheduled!"
                        }
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            sender = MessageSender.SYSTEM,
                            text = successText
                        )
                    }
                }
                IntentType.CREATE_CHECKUP -> {
                    val validation = ActionValidator.validateCheckupProposal(proposal)
                    if (validation is ActionValidator.ValidationResult.Valid) {
                        toolExecutor.createCheckupFromProposal(proposal)
                        _pendingProposal.value = null
                        localAiAgent.clearPendingDraft()
                        val successText = when (language.value) {
                            AppLanguage.TELUGU -> "✅ చెకప్ రిమైండర్ (30d/7d/1d/1h అలర్ట్‌లతో) విజయవంతంగా సెట్ చేయబడింది!"
                            AppLanguage.HINDI -> "✅ चेकअप रिमाइंडर (30d/7d/1d/1h अलर्ट के साथ) सफलतापूर्वक सेट हो गया!"
                            AppLanguage.ENGLISH -> "✅ Health checkup reminders (with 30d/7d/1d/1h lead alerts) successfully scheduled!"
                        }
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            sender = MessageSender.SYSTEM,
                            text = successText
                        )
                    }
                }
                else -> {
                    _pendingProposal.value = null
                }
            }
        }
    }

    fun dismissPendingProposal() {
        _pendingProposal.value = null
        localAiAgent.clearPendingDraft()
        val cancelText = when (language.value) {
            AppLanguage.TELUGU -> "రిమైండర్ షెడ్యూల్ రద్దు చేయబడింది."
            AppLanguage.HINDI -> "रिमाइंडर शेड्यूल रद्द कर दिया गया।"
            AppLanguage.ENGLISH -> "Reminder proposal dismissed."
        }
        _chatMessages.value = _chatMessages.value + ChatMessage(
            sender = MessageSender.SYSTEM,
            text = cancelText
        )
    }

    fun clearAllHealthcareData() {
        viewModelScope.launch {
            toolExecutor.clearAllHealthcareData()
        }
    }

    fun callHospital(phone: String) {
        routesRepository.makePhoneCall(phone)
    }

    fun callAmbulance() {
        val num = prefsManager.getAmbulanceNumber()
        routesRepository.makePhoneCall(num)
    }

    fun callNationalEmergency() {
        val num = prefsManager.getEmergencyNumber()
        routesRepository.makePhoneCall(num)
    }

    fun openEmergencySosDialog() {
        _showEmergencySosDialog.value = true
    }

    fun closeEmergencySosDialog() {
        _showEmergencySosDialog.value = false
    }

    fun updateEmergencyContact(name: String, phone: String) {
        prefsManager.saveEmergencyContact(name, phone)
    }

    fun callEmergencyContact() {
        val phone = prefsManager.getEmergencyContactPhone()
        if (phone.isNotBlank()) {
            routesRepository.makePhoneCall(phone)
        }
    }

    fun callNearestDoctor() {
        val doctorPhone = nearestEmergencyDoctor.value?.contactPhone
        val hospitalPhone = nearestEmergencyHospital.value?.phoneNumber
        val phoneToCall = doctorPhone ?: hospitalPhone ?: "108"
        routesRepository.makePhoneCall(phoneToCall)
    }

    fun sendEmergencySosSms(context: Context) {
        val phone = prefsManager.getEmergencyContactPhone()
        val loc = currentLocation.value
        val mapsLink = "https://maps.google.com/?q=${loc.latitude},${loc.longitude}"
        val message = "🚨 EMERGENCY SOS! I need urgent medical assistance. My live GPS location is: $mapsLink (${loc.addressName}). Sent via AarogyaSathi."
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(phone)}")
            putExtra("sms_body", message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // If direct smsto intent is not handled, fallback to ACTION_VIEW
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:$phone?body=${Uri.encode(message)}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {}
        }
    }

    fun sendCaregiverCheckInSms(context: Context, message: String) {
        val phone = prefsManager.getEmergencyContactPhone()
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(phone)}")
            putExtra("sms_body", message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:$phone?body=${Uri.encode(message)}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {}
        }
    }

    fun launchNavigation(hospital: Hospital) {
        routesRepository.launchGoogleMapsNavigation(
            hospital.latitude,
            hospital.longitude,
            hospital.name
        )
    }

    // --- SIM Card & Profile Methods ---

    fun refreshSimCards() {
        val sims = simCardManager.getAvailableSims()
        _availableSims.value = sims
        _activeSim.value = simCardManager.getActiveSim()
    }

    fun selectSim(slotIndex: Int) {
        simCardManager.selectSim(slotIndex)
        _activeSim.value = simCardManager.getActiveSim()
        viewModelScope.launch {
            medicalReportsRepository.refreshConsolidatedReport()
        }
    }

    fun updateUserProfile(name: String, bloodGroup: String, age: Int, gender: String) {
        prefsManager.setUserProfileName(name)
        prefsManager.setUserBloodGroup(bloodGroup)
        prefsManager.setUserAge(age)
        prefsManager.setUserGender(gender)

        _userProfileName.value = name
        _userBloodGroup.value = bloodGroup
        _userAge.value = age
        _userGender.value = gender

        viewModelScope.launch {
            medicalReportsRepository.refreshConsolidatedReport()
        }
    }

    // --- Medical Reports & Supabase Sync ---

    fun getSavedSupabaseUrl(): String = supabaseClient.getSupabaseUrl()

    fun getSavedSupabaseAnonKey(): String = supabaseClient.getSupabaseAnonKey()

    fun isSupabaseSignedIn(): Boolean = supabaseClient.isSignedIn()

    fun signInWithSupabase(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            onResult(false, "Please enter your email and password.")
            return
        }
        viewModelScope.launch {
            val result = supabaseClient.signInWithEmailPassword(cleanEmail, password)
            result.onSuccess {
                medicalReportsRepository.syncWithSupabase()
                onResult(true, "Signed in as $cleanEmail")
            }.onFailure { err ->
                onResult(false, err.message ?: "Sign in failed.")
            }
        }
    }

    fun signUpWithSupabase(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.length < 6) {
            onResult(false, "Enter a valid email and password (min 6 characters).")
            return
        }
        viewModelScope.launch {
            val result = supabaseClient.signUpWithEmailPassword(cleanEmail, password)
            result.onSuccess { msg ->
                if (supabaseClient.isSignedIn()) {
                    medicalReportsRepository.syncWithSupabase()
                }
                onResult(true, msg)
            }.onFailure { err ->
                onResult(false, err.message ?: "Sign up failed.")
            }
        }
    }

    fun signOutSupabase() {
        supabaseClient.signOut()
        _isDoctorLoggedIn.value = false
        _doctorUsername.value = ""
    }

    fun syncMedicalReports(supabaseUrl: String? = null, supabaseAnonKey: String? = null) {
        viewModelScope.launch {
            medicalReportsRepository.syncWithSupabase(supabaseUrl, supabaseAnonKey)
        }
    }

    fun refreshConsolidatedReport() {
        viewModelScope.launch {
            medicalReportsRepository.refreshConsolidatedReport()
        }
    }

    fun askAiAboutReports(queryPrompt: String) {
        switchTab(MainTab.ASSISTANT)
        setAssistantMode(AssistantMode.REMINDER_AGENT)
        sendAiMessage(queryPrompt)
    }

    // --- Agentic AI Speech-to-Action Automation Engine ---

    val agenticToolExecutor = com.example.ai.agent.AgenticToolExecutor(
        context = application,
        db = db,
        scheduler = reminderScheduler,
        hospitalRepo = hospitalRepository,
        reportsRepo = medicalReportsRepository,
        preferencesManager = prefsManager,
        simCardManager = simCardManager
    )

    val agenticAiEngine = com.example.ai.agent.AgenticAIEngine(agenticToolExecutor)
    val speechManager = com.example.ai.agent.SpeechManager(application, viewModelScope)

    val currentLanguage: StateFlow<AppLanguage> = prefsManager.languageFlow

    private val _showAgenticVoiceDialog = MutableStateFlow(false)
    val showAgenticVoiceDialog: StateFlow<Boolean> = _showAgenticVoiceDialog.asStateFlow()

    val isVoiceListening: StateFlow<Boolean> = speechManager.isListening
    val isVoiceSpeaking: StateFlow<Boolean> = speechManager.isSpeaking
    val voiceAmplitude: StateFlow<Float> = speechManager.amplitude
    val liveVoiceTranscript: StateFlow<String> = speechManager.transcribedText
    val isVoiceMuted: StateFlow<Boolean> = speechManager.isMuted

    private val _latestAgentResponse = MutableStateFlow<com.example.ai.agent.AgenticAIResponse?>(null)
    val latestAgentResponse: StateFlow<com.example.ai.agent.AgenticAIResponse?> = _latestAgentResponse.asStateFlow()

    private val _isAgentProcessing = MutableStateFlow(false)
    val isAgentProcessing: StateFlow<Boolean> = _isAgentProcessing.asStateFlow()

    fun openAgenticVoiceAssistant() {
        _showAgenticVoiceDialog.value = true
    }

    fun closeAgenticVoiceAssistant() {
        _showAgenticVoiceDialog.value = false
        speechManager.stopListening()
        speechManager.stopSpeaking()
    }

    fun startVoiceListening() {
        speechManager.startListening(currentLanguage.value) { resultText ->
            processVoiceCommandText(resultText)
        }
    }

    fun stopVoiceListening() {
        speechManager.stopListening()
    }

    fun stopVoiceSpeaking() {
        speechManager.stopSpeaking()
    }

    fun toggleVoiceMute(): Boolean {
        return speechManager.toggleMute()
    }

    fun speakAgentFeedback(text: String) {
        speechManager.speak(text, currentLanguage.value)
    }

    fun processVoiceCommandText(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isAgentProcessing.value = true
            speechManager.stopListening()
            try {
                val loc = currentLocation.value
                val response = agenticAiEngine.processSpeechToAgenticAction(
                    spokenText = text,
                    targetLanguage = currentLanguage.value,
                    latitude = loc.latitude,
                    longitude = loc.longitude
                )
                _latestAgentResponse.value = response

                // Refresh databases/repositories after tool execution
                refreshConsolidatedReport()
                refreshSimCards()

                // Speak feedback aloud in user's selected language
                if (response.conversationalReply.isNotBlank()) {
                    speechManager.speak(response.conversationalReply, currentLanguage.value)
                }
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Error in processVoiceCommandText", e)
            } finally {
                _isAgentProcessing.value = false
            }
        }
    }

    fun uploadPrescriptionDocument(uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                val activeSim = simCardManager.getActiveSim()
                val patientPhone = activeSim.phoneNumber
                val title = "Prescription Scan (${java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(java.util.Date())})"
                val hospital = "Skin Wellness Center"
                val doctor = "Dr. Kumar"
                val diagnosis = "Skin Allergy / Dermatitis Consultation & Treatment"
                val advice = "Apply prescribed topical cream twice daily. Avoid sun exposure and allergens."
                val findings = listOf(
                    com.example.data.model.ExtractedFinding("Skin Condition", "Eczema / Rash", "Normal", "ATTENTION"),
                    com.example.data.model.ExtractedFinding("Allergy Level", "Elevated", "Normal", "ATTENTION")
                )
                val rawText = "Patient Phone: $patientPhone | Dr. Kumar | Skin Care Specialist | Diagnosis: Dermatitis & Eczema"

                medicalReportsRepository.addScannedDocument(
                    title = title,
                    category = "PRESCRIPTION",
                    hospitalName = hospital,
                    doctorName = doctor,
                    diagnosis = diagnosis,
                    advice = advice,
                    findings = findings,
                    rawText = rawText
                )
                refreshConsolidatedReport()
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Error uploading prescription", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.destroy()
    }
}

