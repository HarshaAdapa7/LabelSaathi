package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.ui.AppViewModel
import com.example.ui.MainTab
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToDetails: (Hospital) -> Unit,
    onNavigateToRoute: (Hospital) -> Unit,
    onOpenEmergency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val isLiveActive by viewModel.isLiveLocationActive.collectAsState()
    val isUpdating by viewModel.isUpdatingHospitals.collectAsState()
    val filteredHospitals by viewModel.filteredHospitals.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchRadiusKm by viewModel.searchRadiusKm.collectAsState()
    val isLoading by viewModel.isHospitalsLoading.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val todayReminders by viewModel.todayReminders.collectAsState()
    val transportServices by viewModel.transportServices.collectAsState()
    val transportRadiusKm by viewModel.transportRadiusKm.collectAsState()
    val isTransportLoading by viewModel.isTransportLoading.collectAsState()

    var showRadiusMenu by remember { mutableStateOf(false) }
    var selectedHospitalToCall by remember { mutableStateOf<Hospital?>(null) }
    var selectedTransportToCall by remember { mutableStateOf<com.example.data.model.TransportService?>(null) }

    // Confirmation dialog before calling transport
    selectedTransportToCall?.let { transport ->
        AlertDialog(
            onDismissRequest = { selectedTransportToCall = null },
            title = {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "రవాణా సేవకు కాల్ చేయాలా?"
                        AppLanguage.HINDI -> "परिवहन सेवा को कॉल करें?"
                        AppLanguage.ENGLISH -> "Call Transport Ride?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "${transport.name}\n${transport.phoneNumber}",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.callTransport(transport.phoneNumber)
                        selectedTransportToCall = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text(
                        when (language) {
                            AppLanguage.TELUGU -> "ఇప్పుడే కాల్ చేయండి"
                            AppLanguage.HINDI -> "अभी कॉल करें"
                            AppLanguage.ENGLISH -> "Call Now"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTransportToCall = null }) {
                    Text(
                        when (language) {
                            AppLanguage.TELUGU -> "రద్దు చేయి"
                            AppLanguage.HINDI -> "रद्द करें"
                            AppLanguage.ENGLISH -> "Cancel"
                        }
                    )
                }
            }
        )
    }

    // Confirmation dialog before calling hospital
    selectedHospitalToCall?.let { hospital ->
        AlertDialog(
            onDismissRequest = { selectedHospitalToCall = null },
            title = {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "ఆసుపత్రికి కాల్ చేయాలా?"
                        AppLanguage.HINDI -> "अस्पताल को कॉल करें?"
                        AppLanguage.ENGLISH -> "Call Hospital?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "${hospital.name}\n${hospital.phoneNumber ?: "108"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = hospital.phoneNumber ?: "108"
                        viewModel.callHospital(num)
                        selectedHospitalToCall = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                    modifier = Modifier.testTag("confirm_call_btn")
                ) {
                    Text(LocalizedStrings.get("call", language))
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedHospitalToCall = null }) {
                    Text(
                        when (language) {
                            AppLanguage.TELUGU -> "రద్దు చేయి"
                            AppLanguage.HINDI -> "रद्द करें"
                            AppLanguage.ENGLISH -> "Cancel"
                        }
                    )
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                // Top App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(HealthTeal, HealthTealDark))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = "HealthAssist",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = LocalizedStrings.get("app_title", language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = LocalizedStrings.get("tagline", language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // AI Voice Agent Header Button (Replaced 108 SOS as requested)
                    Button(
                        onClick = { viewModel.openAgenticVoiceAssistant() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("ai_voice_agent_header_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Voice Agent",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AI Voice Agent",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isOffline) {
                    OfflineIndicatorBanner(language = language)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live GPS Header
            item {
                LiveLocationHeader(
                    addressName = currentLocation.addressName,
                    isLive = isLiveActive,
                    isUpdating = isUpdating,
                    language = language,
                    onRefreshClick = {
                        viewModel.startLocationTracking()
                        viewModel.refreshHospitals()
                    }
                )
            }

            // 1.5. Today's Healthcare Tasks & Reminder Agent Section
            item {
                // Agentic AI Voice Automation Hero Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openAgenticVoiceAssistant() }
                        .testTag("home_agentic_ai_banner_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = HealthNavy),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(HealthTeal, Color(0xFF3B82F6), HealthTealDark))
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(HealthTeal, HealthTealDark, Color(0xFF1E3A8A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Agentic AI",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Talk to agent",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "automate the app with personal AI",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        FilledIconButton(
                            onClick = { viewModel.openAgenticVoiceAssistant() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = HealthTeal
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Open AI Voice",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item {
                TodayTasksSection(
                    todayReminders = todayReminders,
                    language = language,
                    onMarkDone = { reminderId -> viewModel.markReminderCompleted(reminderId) },
                    onSnooze = { reminderId, minutes -> viewModel.snoozeReminder(reminderId, minutes) },
                    onAddMedicine = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.MEDICATIONS) },
                    onAddAppointment = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.APPOINTMENTS) },
                    onAddCheckup = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.CHECKUPS) },
                    onAskAssistant = {
                        viewModel.setAssistantMode(com.example.ui.AssistantMode.REMINDER_AGENT)
                        viewModel.switchTab(MainTab.ASSISTANT)
                    }
                )
            }

            // 1.8. Quick Action Hub (First Aid Guide & Videos + SOS)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.navigateToSubScreen(com.example.ui.SubScreen.FIRST_AID_GUIDE) }
                            .testTag("home_first_aid_shortcut_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = HealthTeal.copy(alpha = 0.1f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HealthTeal.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HealthTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Self-Heal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthTealDark
                                )
                                Text(
                                    text = "Videos & Steps",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenEmergency() }
                            .testTag("home_emergency_shortcut_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = HealthEmergency.copy(alpha = 0.1f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HealthEmergency.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HealthEmergency),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthEmergency
                                )
                                Text(
                                    text = "Ambulance 108",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 1.9. Your Medical Reports & Scans Quick Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.navigateToSubScreen(com.example.ui.SubScreen.YOUR_REPORTS) }
                        .testTag("home_medical_reports_shortcut_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthTeal.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HealthTealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = HealthTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = LocalizedStrings.get("your_reports", language),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "MongoDB Atlas & Local Mobile Offline Vault",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Open",
                            tint = HealthTeal
                        )
                    }
                }
            }

            // 2. Search Bar + Radius Dropdown
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = HealthTeal
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HealthTeal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_hospital_input")
                    )

                    // Radius Picker Chip / Dropdown
                    Box {
                        OutlinedButton(
                            onClick = { showRadiusMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("radius_picker_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Radius",
                                tint = HealthTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${searchRadiusKm}km",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = showRadiusMenu,
                            onDismissRequest = { showRadiusMenu = false }
                        ) {
                            listOf(5, 10, 25, 50).forEach { radius ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "$radius km ${if (radius == searchRadiusKm) "✓" else ""}",
                                            fontWeight = if (radius == searchRadiusKm) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSearchRadius(radius)
                                        showRadiusMenu = false
                                    },
                                    modifier = Modifier.testTag("radius_item_$radius")
                                )
                            }
                        }
                    }
                }
            }

            // 3. Filter Chips
            item {
                FilterChipGroup(
                    selectedFilter = selectedFilter,
                    onFilterSelect = { viewModel.setFilter(it) },
                    language = language
                )
            }

            // 4. Non-diagnostic Safety Disclaimer Banner
            item {
                SafetyDisclaimerBanner(language = language)
            }

            // 5. Section Header with count
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "సమీప వైద్య సేవలు (${filteredHospitals.size})"
                            AppLanguage.HINDI -> "निकटतम चिकित्सा सेवाएँ (${filteredHospitals.size})"
                            AppLanguage.ENGLISH -> "Nearby Medical Services (${filteredHospitals.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = HealthTeal
                        )
                    }
                }
            }

            // 6. Hospital Cards List
            if (filteredHospitals.isEmpty() && !isLoading) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "ఆసుపత్రులు ఏవీ కనుగొనబడలేదు"
                                    AppLanguage.HINDI -> "कोई अस्पताल नहीं मिला"
                                    AppLanguage.ENGLISH -> "No hospitals found"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "దయచేసి శోధన పరిధిని పెంచండి లేదా ఫిల్టర్‌ని మార్చండి."
                                    AppLanguage.HINDI -> "कृपया खोज का दायरा बढ़ाएँ या फ़िल्टर बदलें।"
                                    AppLanguage.ENGLISH -> "Try increasing the search radius or clearing active filters."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.setSearchRadius(25)
                                    viewModel.setFilter(com.example.data.repository.HospitalFilter.ALL)
                                    viewModel.setSearchQuery("")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                            ) {
                                Text(
                                    when (language) {
                                        AppLanguage.TELUGU -> "పరిధిని 25 కి.మీ కి పెంచండి"
                                        AppLanguage.HINDI -> "दायरा 25 किमी बढ़ाएँ"
                                        AppLanguage.ENGLISH -> "Expand Radius to 25km"
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredHospitals, key = { it.id }) { hospital ->
                    HospitalCardItem(
                        hospital = hospital,
                        language = language,
                        onDetailsClick = { onNavigateToDetails(hospital) },
                        onDirectionsClick = { onNavigateToRoute(hospital) },
                        onCallClick = { selectedHospitalToCall = hospital }
                    )
                }
            }

            // 7. Transporting Section Spacer & Header
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "రవాణా & ప్రయాణ సేవలు (${transportServices.size})"
                            AppLanguage.HINDI -> "परिवहन और यात्रा सेवाएँ (${transportServices.size})"
                            AppLanguage.ENGLISH -> "Transporting & Travel Services (${transportServices.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (isTransportLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = HealthTeal
                        )
                    }
                }
            }

            // 8. Transport Range Filter Row
            item {
                Spacer(modifier = Modifier.height(8.dp))
                TransportRadiusFilterRow(
                    currentRadius = transportRadiusKm,
                    onRadiusSelected = { viewModel.setTransportRadius(it) },
                    language = language
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 9. Transport Cards List
            if (transportServices.isEmpty() && !isTransportLoading) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "ఈ పరిధిలో రవాణా సేవలు కనుగొనబడలేదు"
                                    AppLanguage.HINDI -> "इस दायरे में कोई परिवहन सेवा नहीं मिली"
                                    AppLanguage.ENGLISH -> "No transport services found in this range"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(transportServices, key = { it.id }) { transport ->
                    TransportServiceCardItem(
                        transport = transport,
                        language = language,
                        onCallClick = { selectedTransportToCall = transport }
                    )
                }
            }
        }
    }
}
