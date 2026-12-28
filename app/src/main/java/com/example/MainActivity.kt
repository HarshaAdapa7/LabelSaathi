package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.reminder.ReminderNotificationHelper
import com.example.ui.AppViewModel
import com.example.ui.MainTab
import com.example.ui.SubScreen
import com.example.ui.ai.AgenticVoiceAssistantDialog
import com.example.ui.appointment.AppointmentScreen
import com.example.ui.assistant.AssistantScreen
import com.example.ui.checkup.CheckupScreen
import com.example.ui.components.AutomatedEmergencySosDialog
import com.example.ui.components.LocalizedStrings
import com.example.ui.doctors.DoctorsScreen
import com.example.ui.doctors.DoctorPortalScreen
import com.example.ui.emergency.EmergencyScreen
import com.example.ui.firstaid.FirstAidScreen
import com.example.ui.home.HomeScreen
import com.example.ui.hospital.HospitalDetailScreen
import com.example.ui.language.LanguageSelectionScreen
import com.example.ui.map.MapScreen
import com.example.ui.medication.MedicationScreen
import com.example.ui.navigation.NavigationScreen
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.ReportsScreen
import com.example.ui.reminder.RemindersScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.*

enum class ScreenState {
    MAIN_TABS,
    HOSPITAL_DETAILS,
    NAVIGATION_ROUTE,
    LANGUAGE_SELECTION
}

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create notification channels for reminders and alarms
        ReminderNotificationHelper.createNotificationChannels(applicationContext)

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            MyApplicationTheme(themeMode = themeMode) {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: AppViewModel) {
    val language by viewModel.language.collectAsState()
    val isOnboarded by viewModel.isLanguageOnboarded.collectAsState()
    val activeTab by viewModel.currentTab.collectAsState()
    val selectedHospital by viewModel.selectedHospital.collectAsState()
    val currentSubScreen by viewModel.currentSubScreen.collectAsState()
    val showEmergencySosDialog by viewModel.showEmergencySosDialog.collectAsState()
    val showAgenticVoiceDialog by viewModel.showAgenticVoiceDialog.collectAsState()

    var screenState by remember { mutableStateOf(if (isOnboarded) ScreenState.MAIN_TABS else ScreenState.LANGUAGE_SELECTION) }
    var activeDetailHospital by remember { mutableStateOf<Hospital?>(null) }
    var activeRouteHospital by remember { mutableStateOf<Hospital?>(null) }

    // Request Location & Notification Permissions dynamically
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.startLocationTracking()
            viewModel.refreshHospitals()
        }
    }

    LaunchedEffect(Unit) {
        val permsToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permsToRequest.toTypedArray())
    }

    LaunchedEffect(isOnboarded) {
        if (!isOnboarded) {
            screenState = ScreenState.LANGUAGE_SELECTION
        }
    }

    // Proper Android system Back / predictive back gesture handling for state-driven screens
    BackHandler(enabled = currentSubScreen != null) {
        viewModel.navigateToSubScreen(null)
    }

    BackHandler(enabled = currentSubScreen == null && screenState != ScreenState.MAIN_TABS && (screenState != ScreenState.LANGUAGE_SELECTION || isOnboarded)) {
        screenState = ScreenState.MAIN_TABS
    }

    BackHandler(enabled = currentSubScreen == null && screenState == ScreenState.MAIN_TABS && activeTab != MainTab.HOME) {
        viewModel.switchTab(MainTab.HOME)
    }

    val subScreen = currentSubScreen
    if (subScreen != null) {
        when (subScreen) {
            SubScreen.MEDICATIONS -> {
                MedicationScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.APPOINTMENTS -> {
                AppointmentScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.CHECKUPS -> {
                CheckupScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.REMINDERS_TIMELINE -> {
                RemindersScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.FIRST_AID_GUIDE -> {
                FirstAidScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.YOUR_REPORTS -> {
                ReportsScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.SETTINGS -> {
                SettingsScreen(
                    viewModel = viewModel,
                    onOpenLanguageSelection = {
                        screenState = ScreenState.LANGUAGE_SELECTION
                    },
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.DOCTOR_PORTAL -> {
                DoctorPortalScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
            SubScreen.NOTIFICATIONS -> {
                NotificationsScreen(
                    viewModel = viewModel,
                    onBackClick = { viewModel.navigateToSubScreen(null) }
                )
            }
        }
        return
    }

    AnimatedContent(
        targetState = screenState,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "ScreenTransition"
    ) { currentScreen ->
        when (currentScreen) {
            ScreenState.LANGUAGE_SELECTION -> {
                LanguageSelectionScreen(
                    currentLanguage = language,
                    onLanguageSelected = { chosenLang ->
                        viewModel.setLanguage(chosenLang)
                        screenState = ScreenState.MAIN_TABS
                    }
                )
            }

            ScreenState.HOSPITAL_DETAILS -> {
                activeDetailHospital?.let { hospital ->
                    HospitalDetailScreen(
                        hospital = hospital,
                        viewModel = viewModel,
                        onBackClick = { screenState = ScreenState.MAIN_TABS },
                        onDirectionsClick = {
                            activeRouteHospital = hospital
                            screenState = ScreenState.NAVIGATION_ROUTE
                        }
                    )
                } ?: run {
                    screenState = ScreenState.MAIN_TABS
                }
            }

            ScreenState.NAVIGATION_ROUTE -> {
                activeRouteHospital?.let { hospital ->
                    NavigationScreen(
                        hospital = hospital,
                        viewModel = viewModel,
                        onBackClick = { screenState = ScreenState.MAIN_TABS }
                    )
                } ?: run {
                    screenState = ScreenState.MAIN_TABS
                }
            }

            ScreenState.MAIN_TABS -> {
                if (showEmergencySosDialog) {
                    AutomatedEmergencySosDialog(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeEmergencySosDialog() },
                        onNavigateToRoute = { hospital ->
                            viewModel.closeEmergencySosDialog()
                            activeRouteHospital = hospital
                            screenState = ScreenState.NAVIGATION_ROUTE
                        }
                    )
                }

                if (showAgenticVoiceDialog) {
                    AgenticVoiceAssistantDialog(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeAgenticVoiceAssistant() },
                        onNavigateToTab = { tab -> viewModel.switchTab(tab) },
                        onNavigateToSubScreen = { subScreen -> viewModel.navigateToSubScreen(subScreen) }
                    )
                }

                Scaffold(
                    floatingActionButtonPosition = FabPosition.End,
                    floatingActionButton = {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Quick SOS FAB
                            SmallFloatingActionButton(
                                onClick = { viewModel.openEmergencySosDialog() },
                                containerColor = HealthEmergency,
                                contentColor = Color.White,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                                modifier = Modifier.testTag("floating_emergency_sos_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = "Emergency Contact SOS",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                NavigationBarItem(
                                    selected = activeTab == MainTab.HOME,
                                    onClick = { viewModel.switchTab(MainTab.HOME) },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HealthTeal,
                                        selectedTextColor = HealthTeal,
                                        indicatorColor = HealthTealContainer
                                    ),
                                    modifier = Modifier.testTag("nav_item_home")
                                )

                                NavigationBarItem(
                                    selected = activeTab == MainTab.DOCTORS,
                                    onClick = { viewModel.switchTab(MainTab.DOCTORS) },
                                    icon = { Icon(Icons.Default.MedicalServices, contentDescription = "Doctors") },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HealthTeal,
                                        selectedTextColor = HealthTeal,
                                        indicatorColor = HealthTealContainer
                                    ),
                                    modifier = Modifier.testTag("nav_item_doctors")
                                )

                                NavigationBarItem(
                                    selected = activeTab == MainTab.ASSISTANT,
                                    onClick = { viewModel.switchTab(MainTab.ASSISTANT) },
                                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI") },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HealthTeal,
                                        selectedTextColor = HealthTeal,
                                        indicatorColor = HealthTealContainer
                                    ),
                                    modifier = Modifier.testTag("nav_item_assistant")
                                )

                                NavigationBarItem(
                                    selected = activeTab == MainTab.EMERGENCY,
                                    onClick = { viewModel.switchTab(MainTab.EMERGENCY) },
                                    icon = { Icon(Icons.Default.Emergency, contentDescription = "Emergency", tint = HealthEmergency) },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HealthEmergency,
                                        selectedTextColor = HealthEmergency,
                                        indicatorColor = HealthEmergencyContainer
                                    ),
                                    modifier = Modifier.testTag("nav_item_emergency")
                                )

                                NavigationBarItem(
                                    selected = activeTab == MainTab.PROFILE,
                                    onClick = { viewModel.switchTab(MainTab.PROFILE) },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HealthTeal,
                                        selectedTextColor = HealthTeal,
                                        indicatorColor = HealthTealContainer
                                    ),
                                    modifier = Modifier.testTag("nav_item_profile")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (activeTab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToDetails = { hospital ->
                                        activeDetailHospital = hospital
                                        screenState = ScreenState.HOSPITAL_DETAILS
                                    },
                                    onNavigateToRoute = { hospital ->
                                        activeRouteHospital = hospital
                                        screenState = ScreenState.NAVIGATION_ROUTE
                                    },
                                    onOpenEmergency = {
                                        viewModel.switchTab(MainTab.EMERGENCY)
                                    }
                                )
                            }

                            MainTab.DOCTORS -> {
                                DoctorsScreen(viewModel = viewModel)
                            }

                            MainTab.ASSISTANT -> {
                                AssistantScreen(
                                    viewModel = viewModel,
                                    onNavigateToDetails = { hospital ->
                                        activeDetailHospital = hospital
                                        screenState = ScreenState.HOSPITAL_DETAILS
                                    },
                                    onNavigateToRoute = { hospital ->
                                        activeRouteHospital = hospital
                                        screenState = ScreenState.NAVIGATION_ROUTE
                                    }
                                )
                            }

                            MainTab.EMERGENCY -> {
                                EmergencyScreen(
                                    viewModel = viewModel,
                                    onNavigateToRoute = { hospital ->
                                        activeRouteHospital = hospital
                                        screenState = ScreenState.NAVIGATION_ROUTE
                                    }
                                )
                            }

                            MainTab.PROFILE -> {
                                ProfileScreen(
                                    viewModel = viewModel,
                                    onOpenReports = {
                                        viewModel.navigateToSubScreen(SubScreen.YOUR_REPORTS)
                                    },
                                    onOpenSettings = {
                                        viewModel.navigateToSubScreen(SubScreen.SETTINGS)
                                    },
                                    onNavigateToDetails = { hospital ->
                                        activeDetailHospital = hospital
                                        screenState = ScreenState.HOSPITAL_DETAILS
                                    },
                                    onNavigateToRoute = { hospital ->
                                        activeRouteHospital = hospital
                                        screenState = ScreenState.NAVIGATION_ROUTE
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

