package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.components.EditEmergencyContactDialog
import com.example.ui.components.LocalizedStrings
import com.example.ui.theme.HealthEmergency
import com.example.ui.theme.HealthTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onOpenLanguageSelection: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val searchRadiusKm by viewModel.searchRadiusKm.collectAsState()
    val emergencyContactName by viewModel.emergencyContactName.collectAsState()
    val emergencyContactPhone by viewModel.emergencyContactPhone.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    var showRadiusDialog by remember { mutableStateOf(false) }
    var showEditContactDialog by remember { mutableStateOf(false) }

    if (showEditContactDialog) {
        EditEmergencyContactDialog(
            initialName = emergencyContactName,
            initialPhone = emergencyContactPhone,
            language = language,
            onDismiss = { showEditContactDialog = false },
            onSave = { name, phone ->
                viewModel.updateEmergencyContact(name, phone)
                showEditContactDialog = false
            }
        )
    }

    if (showRadiusDialog) {
        AlertDialog(
            onDismissRequest = { showRadiusDialog = false },
            title = {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "డిఫాల్ట్ శోధన పరిధి"
                        AppLanguage.HINDI -> "डिफ़ॉल्ट खोज दायरा"
                        AppLanguage.ENGLISH -> "Default Search Radius"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 25, 50).forEach { radius ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.setSearchRadius(radius)
                                    showRadiusDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "$radius km", style = MaterialTheme.typography.bodyLarge)
                            RadioButton(
                                selected = radius == searchRadiusKm,
                                onClick = {
                                    viewModel.setSearchRadius(radius)
                                    showRadiusDialog = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = LocalizedStrings.get("nav_settings", language),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Language Preference Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_lang_card")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenLanguageSelection() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = HealthTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "యాప్ భాష"
                                        AppLanguage.HINDI -> "ऐप की भाषा"
                                        AppLanguage.ENGLISH -> "App Language"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${language.flag} ${language.nativeName} (${language.displayName})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HealthTeal
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 2. Search Radius Preference
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showRadiusDialog = true },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Radius",
                                tint = HealthTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "శోధన పరిధి"
                                        AppLanguage.HINDI -> "खोज दायरा"
                                        AppLanguage.ENGLISH -> "Search Radius"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$searchRadiusKm km",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Emergency Contact Preference Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showEditContactDialog = true }
                        .testTag("settings_emergency_contact_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Emergency,
                                contentDescription = "Emergency Contact",
                                tint = HealthEmergency,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "వ్యక్తిగత అత్యవసర కాంటాక్ట్"
                                        AppLanguage.HINDI -> "आपातकालीन संपर्क (SOS)"
                                        AppLanguage.ENGLISH -> "Emergency Contact (SOS)"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$emergencyContactName • $emergencyContactPhone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HealthTeal
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Contact",
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 4. Healthcare Reminder & Schedule Management Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "హెల్త్‌కేర్ రిమైండర్ నిర్వహణ"
                                AppLanguage.HINDI -> "हेल्थकेयर रिमाइंडर प्रबंधन"
                                AppLanguage.ENGLISH -> "Healthcare Reminders & Data"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Manage your medicines, upcoming doctor visits, and checkups.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Manage Medications
                        OutlinedButton(
                            onClick = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.MEDICATIONS) },
                            modifier = Modifier.fillMaxWidth().testTag("settings_btn_medications"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Medication, contentDescription = null, tint = HealthTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Medications & Dosages", color = MaterialTheme.colorScheme.onSurface)
                        }

                        // Manage Appointments
                        OutlinedButton(
                            onClick = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.APPOINTMENTS) },
                            modifier = Modifier.fillMaxWidth().testTag("settings_btn_appointments"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = HealthTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Doctor Appointments", color = MaterialTheme.colorScheme.onSurface)
                        }

                        // Manage Checkups
                        OutlinedButton(
                            onClick = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.CHECKUPS) },
                            modifier = Modifier.fillMaxWidth().testTag("settings_btn_checkups"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.HealthAndSafety, contentDescription = null, tint = HealthTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Periodic Checkups", color = MaterialTheme.colorScheme.onSurface)
                        }

                        // Reminders Timeline & History
                        OutlinedButton(
                            onClick = { viewModel.navigateToSubScreen(com.example.ui.SubScreen.REMINDERS_TIMELINE) },
                            modifier = Modifier.fillMaxWidth().testTag("settings_btn_timeline"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Alarm, contentDescription = null, tint = HealthTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View All Reminders & History Log", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // 4. Emergency Helpline Reference
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "అత్యవసర హెల్ప్‌లైన్ నంబర్లు"
                                AppLanguage.HINDI -> "आपातकालीन हेल्पलाइन नंबर"
                                AppLanguage.ENGLISH -> "National Emergency Helplines"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Medical Emergency Ambulance", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "108", fontWeight = FontWeight.Bold, color = HealthEmergency)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "National Emergency Response", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "112", fontWeight = FontWeight.Bold, color = HealthEmergency)
                        }
                    }
                }
            }

            // 4. Non-Diagnostic Disclaimer & Safety
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "About AarogyaSathi & Safety Notice",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "AarogyaSathi is a healthcare facility and emergency navigation assistant. It does not provide medical diagnoses or replace licensed physician care. For any acute health symptoms, contact 108 or visit an emergency hospital immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
