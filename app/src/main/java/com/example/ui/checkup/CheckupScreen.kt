package com.example.ui.checkup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CheckupEntity
import com.example.data.model.AppLanguage
import com.example.reminder.ReminderScheduler
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckupScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val checkups by viewModel.checkups.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var checkupToDelete by remember { mutableStateOf<CheckupEntity?>(null) }

    // Delete Confirmation Dialog
    checkupToDelete?.let { chk ->
        AlertDialog(
            onDismissRequest = { checkupToDelete = null },
            title = { Text("Delete Checkup?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove your scheduled checkup \"${chk.checkupType}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCheckup(chk.id)
                        checkupToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthEmergency)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { checkupToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddDialog) {
        AddCheckupDialog(
            language = language,
            onDismiss = { showAddDialog = false },
            onSave = { type, date, time, doc, hosp, intervals, notes ->
                viewModel.createCheckup(
                    checkupType = type,
                    date = date,
                    time = time,
                    doctorName = doc,
                    hospitalName = hosp,
                    intervals = intervals,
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
                            AppLanguage.TELUGU -> "ఆరోగ్య పరీక్షలు / చెకప్‌లు"
                            AppLanguage.HINDI -> "स्वास्थ्य जांच / चेकअप्स"
                            AppLanguage.ENGLISH -> "Health Checkups"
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
                        modifier = Modifier.testTag("add_checkup_top_btn")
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
                modifier = Modifier.testTag("fab_add_checkup")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Checkup")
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
            if (checkups.isEmpty()) {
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
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = null,
                                tint = HealthTeal,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "షెడ్యూల్ చేసిన చెకప్‌లు లేవు"
                                    AppLanguage.HINDI -> "कोई चेकअप निर्धारित नहीं है"
                                    AppLanguage.ENGLISH -> "No Health Checkups Scheduled"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "రక్తపోటు, డయాబెటిస్, దంత లేదా సాధారణ పరీక్షలను షెడ్యూల్ చేసి 30d/7d/1d ముందస్తు అలర్ట్‌లను పొందండి."
                                    AppLanguage.HINDI -> "रक्तचाप, मधुमेह, नेत्र या नियमित जांच निर्धारित करें और अग्रिम अलर्ट पाएं।"
                                    AppLanguage.ENGLISH -> "Schedule periodic checkups to receive multi-stage lead alerts (30-day, 7-day, 1-day, and 1-hour before)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                            ) {
                                Text("+ Schedule Checkup")
                            }
                        }
                    }
                }
            } else {
                items(checkups, key = { it.id }) { chk ->
                    CheckupCardItem(
                        checkup = chk,
                        language = language,
                        onDelete = { checkupToDelete = chk }
                    )
                }
            }
        }
    }
}

@Composable
fun CheckupCardItem(
    checkup: CheckupEntity,
    language: AppLanguage,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("checkup_item_${checkup.id}"),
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
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = checkup.checkupType,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (checkup.hospitalClinicName.isNotBlank() || checkup.doctorName.isNotBlank()) {
                            Text(
                                text = listOfNotNull(checkup.doctorName.ifBlank { null }, checkup.hospitalClinicName.ifBlank { null }).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = HealthTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
                        text = "Date & Time",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "📅 ${checkup.checkupDate} at ${checkup.checkupTime}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Lead Alerts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("30d", "7d", "1d", "1h").forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = HealthTealContainer
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HealthTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (checkup.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${checkup.notes}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddCheckupDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (type: String, date: String, time: String, doc: String, hosp: String, intervals: String, notes: String) -> Unit
) {
    var checkupType by remember { mutableStateOf("Blood Pressure Checkup") }
    var date by remember { mutableStateOf(ReminderScheduler.getNextDayDateString(14)) }
    var time by remember { mutableStateOf("11:00") }
    var doctorName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val presetTypes = listOf(
        "Blood Pressure Checkup",
        "Diabetes / Blood Sugar",
        "Dental Examination",
        "Eye & Vision Exam",
        "Cardiology Checkup",
        "General Annual Checkup"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    AppLanguage.TELUGU -> "ఆరోగ్య చెకప్‌ను షెడ్యూల్ చేయండి"
                    AppLanguage.HINDI -> "स्वास्थ्य चेकअप शेड्यूल करें"
                    AppLanguage.ENGLISH -> "Schedule Health Checkup"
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
                    Text("Checkup Category *", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = checkupType,
                        onValueChange = { checkupType = it; errorMessage = null },
                        label = { Text("Checkup Type") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(presetTypes) { preset ->
                            FilterChip(
                                selected = checkupType == preset,
                                onClick = { checkupType = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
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
                            value = date,
                            onValueChange = { date = it; errorMessage = null },
                            label = { Text("Date (YYYY-MM-DD)") },
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = time,
                            onValueChange = { time = it; errorMessage = null },
                            label = { Text("Time (HH:mm)") },
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = doctorName,
                        onValueChange = { doctorName = it },
                        label = { Text("Doctor Name (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = hospitalName,
                        onValueChange = { hospitalName = it },
                        label = { Text("Hospital / Diagnostic Lab (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Preparations (Optional)") },
                        placeholder = { Text("e.g. 10 hours fasting required") },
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
                    if (checkupType.isBlank()) {
                        errorMessage = "Please enter checkup type."
                        return@Button
                    }
                    if (date.isBlank() || time.isBlank()) {
                        errorMessage = "Please enter valid date and time."
                        return@Button
                    }
                    onSave(checkupType.trim(), date.trim(), time.trim(), doctorName.trim(), hospitalName.trim(), "30d,7d,1d,1h", notes.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                modifier = Modifier.testTag("btn_save_checkup")
            ) {
                Text("Schedule Checkup")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
