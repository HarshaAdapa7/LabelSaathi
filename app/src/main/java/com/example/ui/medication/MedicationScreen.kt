package com.example.ui.medication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.MedicationEntity
import com.example.data.model.AppLanguage
import com.example.reminder.AdherenceCalculator
import com.example.reminder.AlarmReliabilityHelper
import com.example.reminder.ReminderScheduler
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsState()
    val medications by viewModel.medications.collectAsState()
    val allReminders by viewModel.allReminders.collectAsState()
    val userProfileName by viewModel.userProfileName.collectAsState()

    val adherence = remember(allReminders) {
        AdherenceCalculator.calculate(allReminders)
    }
    val reliability = remember { AlarmReliabilityHelper.checkStatus(context) }

    var showAddDialog by remember { mutableStateOf(false) }
    var medicationToDelete by remember { mutableStateOf<MedicationEntity?>(null) }

    // Delete Confirmation Dialog
    medicationToDelete?.let { med ->
        AlertDialog(
            onDismissRequest = { medicationToDelete = null },
            title = { Text("Delete Medication Reminder?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete all reminders for \"${med.medicineName}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMedication(med.id)
                        medicationToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthEmergency)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { medicationToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddDialog) {
        AddMedicationDialog(
            language = language,
            onDismiss = { showAddDialog = false },
            onSave = { name, dosage, time, freq, start, end, notes ->
                viewModel.createMedication(
                    name = name,
                    dosage = dosage,
                    time = time,
                    frequency = freq,
                    startDate = start,
                    endDate = end,
                    notes = notes
                )
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "మందుల షెడ్యూల్స్"
                            AppLanguage.HINDI -> "दवाइयों का शेड्यूल"
                            AppLanguage.ENGLISH -> "Medication Reminders"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_medication_top_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = HealthTeal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = HealthTeal,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_add_medication")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Medication")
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
            // Safety Note Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "ముఖ్యమైన గమనిక: AarogyaSathi మందులను లేదా మోతాదును నిర్ణయించదు. మీ వైద్యుడు సూచించిన మోతాదును మాత్రమే నమోదు చేయండి."
                                AppLanguage.HINDI -> "महत्वपूर्ण सूचना: AarogyaSathi दवा या खुराक निर्धारित नहीं करता है। केवल अपने डॉक्टर द्वारा दी गई खुराक दर्ज करें।"
                                AppLanguage.ENGLISH -> "Important: AarogyaSathi does not prescribe medicine or determine dosage. Enter only the dosage prescribed by your doctor."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Alarm Reliability Guard (protects against OEM Android battery killers)
            if (!reliability.isFullyReliable) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alarm_reliability_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = HealthEmergencyContainer.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, HealthEmergency.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.BatteryAlert,
                                    contentDescription = null,
                                    tint = HealthEmergency,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "అలారం భద్రతా తనిఖీ"
                                        AppLanguage.HINDI -> "अलार्म विश्वसनीयता चेतावनी"
                                        AppLanguage.ENGLISH -> "Protect Medication Alarms"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "ఫోన్ బ్యాటరీ సేవర్ మీ మందుల అలారాలను ఆపకుండా ఉండేందుకు ఖచ్చితమైన అలారం & బ్యాటరీ మినహాయింపు అనుమతించండి."
                                    AppLanguage.HINDI -> "फोन बैटरी सेवर आपके दवाई अलार्म बंद न करे, इसके लिए सटीक अलार्म और बैटरी छूट चालू करें।"
                                    AppLanguage.ENGLISH -> "Allow exact alarms and disable battery optimization so Android OEM battery savers never silence your medication alerts."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 17.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!reliability.canScheduleExactAlarms) {
                                    OutlinedButton(
                                        onClick = { AlarmReliabilityHelper.openExactAlarmSettings(context) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Allow Exact Alarms", fontSize = 12.sp)
                                    }
                                }
                                if (!reliability.isIgnoringBatteryOptimizations) {
                                    Button(
                                        onClick = { AlarmReliabilityHelper.openBatteryOptimizationSettings(context) },
                                        colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Battery Settings", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Medication Adherence Summary & Caregiver Escalation Loop
            if (adherence.actionableTotal > 0 || adherence.pendingCount > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medication_adherence_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, HealthTeal.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "మందుల అనుసరణ స్కోర్"
                                            AppLanguage.HINDI -> "दवाई पालन स्कोर"
                                            AppLanguage.ENGLISH -> "Adherence Summary"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${adherence.completedCount} taken • ${adherence.missedCount} missed • ${adherence.pendingCount} upcoming",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = if (adherence.missedCount > 0) HealthEmergencyContainer else HealthTealContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${adherence.compliancePercent}%",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (adherence.missedCount > 0) HealthEmergency else HealthTeal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Streak: ${adherence.currentStreakDays} day(s)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HealthTeal
                                )
                                TextButton(
                                    onClick = {
                                        val msg = AdherenceCalculator.buildCaregiverCheckInMessage(userProfileName, adherence)
                                        viewModel.sendCaregiverCheckInSms(context, msg)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sms,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = HealthTeal
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Notify Caregiver",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthTeal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (medications.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = null,
                                tint = HealthTeal,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "మందుల షెడ్యూల్స్ లేవు"
                                    AppLanguage.HINDI -> "कोई दवाई निर्धारित नहीं है"
                                    AppLanguage.ENGLISH -> "No Medications Added"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "మీ మందులను ట్రాక్ చేయడానికి మరియు రిమైండర్‌లను పొందడానికి మందును జోడించండి."
                                    AppLanguage.HINDI -> "अपनी दवाइयों को ट्रैक करने और रिमाइंडर पाने के लिए दवाई जोड़ें।"
                                    AppLanguage.ENGLISH -> "Add your daily medicines to receive automatic notifications and alarms."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                            ) {
                                Text("+ Add Medicine")
                            }
                        }
                    }
                }
            } else {
                items(medications, key = { it.id }) { med ->
                    MedicationCardItem(
                        medication = med,
                        language = language,
                        onDelete = { medicationToDelete = med }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationCardItem(
    medication: MedicationEntity,
    language: AppLanguage,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medication_item_${medication.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HealthTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Medication,
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = medication.medicineName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Dosage: ${medication.dosage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HealthTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Time & Frequency",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "⏰ ${medication.timeString} • ${medication.frequency}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Duration",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${medication.startDate} to ${medication.endDate.ifBlank { "Ongoing" }}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (medication.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "Notes: ${medication.notes}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AddMedicationDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (name: String, dosage: String, time: String, freq: String, start: String, end: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("08:00") }
    var frequency by remember { mutableStateOf("DAILY") }
    var startDate by remember { mutableStateOf(ReminderScheduler.getTodayDateString()) }
    var durationDays by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    AppLanguage.TELUGU -> "మందుల రిమైండర్‌ను జోడించండి"
                    AppLanguage.HINDI -> "दवाई का रिमाइंडर जोड़ें"
                    AppLanguage.ENGLISH -> "Add Medication Reminder"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = { Text("Medicine Name *") },
                        placeholder = { Text("e.g. Metformin, Vitamin D") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_med_name")
                    )
                }

                item {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it; errorMessage = null },
                        label = { Text("Dosage Description (User-Entered) *") },
                        placeholder = { Text("e.g. 500mg - 1 tablet after meals") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_med_dosage")
                    )
                }

                item {
                    Text(
                        text = "Time (24h Format: HH:mm)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it; errorMessage = null },
                        label = { Text("Time (HH:mm)") },
                        placeholder = { Text("08:00") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_med_time")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("08:00", "13:00", "20:00", "21:30").forEach { preset ->
                            FilterChip(
                                selected = time == preset,
                                onClick = { time = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Frequency",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("DAILY", "TWICE_DAILY", "WEEKLY").forEach { freq ->
                            FilterChip(
                                selected = frequency == freq,
                                onClick = { frequency = freq },
                                label = {
                                    Text(
                                        when (freq) {
                                            "DAILY" -> "Daily"
                                            "TWICE_DAILY" -> "Twice Daily"
                                            "WEEKLY" -> "Weekly"
                                            else -> freq
                                        },
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it },
                            label = { Text("Start Date") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = durationDays,
                            onValueChange = { durationDays = it },
                            label = { Text("Days (e.g. 30)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Optional Notes") },
                        placeholder = { Text("e.g. Take with a full glass of water") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    item {
                        Text(
                            text = errorMessage ?: "",
                            color = HealthEmergency,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Please enter medicine name."
                        return@Button
                    }
                    if (dosage.isBlank()) {
                        errorMessage = "Please enter prescribed dosage."
                        return@Button
                    }
                    val days = durationDays.toIntOrNull() ?: 30
                    val endDate = ReminderScheduler.getNextDayDateString(days)
                    onSave(name.trim(), dosage.trim(), time.trim(), frequency, startDate, endDate, notes.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                modifier = Modifier.testTag("btn_save_medication")
            ) {
                Text("Save Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
