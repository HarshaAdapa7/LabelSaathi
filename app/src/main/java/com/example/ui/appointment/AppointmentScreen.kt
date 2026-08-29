package com.example.ui.appointment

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
import com.example.data.entity.AppointmentEntity
import com.example.data.model.AppLanguage
import com.example.reminder.ReminderScheduler
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val appointments by viewModel.appointments.collectAsState()
    val nearbyHospitals by viewModel.filteredHospitals.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var apptToDelete by remember { mutableStateOf<AppointmentEntity?>(null) }

    // Delete Confirmation Dialog
    apptToDelete?.let { appt ->
        AlertDialog(
            onDismissRequest = { apptToDelete = null },
            title = { Text("Delete Appointment?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove your appointment with ${appt.doctorName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAppointment(appt.id)
                        apptToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthEmergency)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { apptToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddDialog) {
        AddAppointmentDialog(
            language = language,
            nearbyHospitals = nearbyHospitals.map { it.name },
            onDismiss = { showAddDialog = false },
            onSave = { docName, hospName, date, time, phone, notes, depOffset ->
                viewModel.createAppointment(
                    doctorName = docName,
                    hospitalName = hospName,
                    date = date,
                    time = time,
                    doctorPhone = phone,
                    notes = notes,
                    departureOffsetMinutes = depOffset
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
                            AppLanguage.TELUGU -> "డాక్టర్ అపాయింట్‌మెంట్‌లు"
                            AppLanguage.HINDI -> "डॉक्टर अपॉइंटमेंट्स"
                            AppLanguage.ENGLISH -> "Doctor Appointments"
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
                        modifier = Modifier.testTag("add_appointment_top_btn")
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
                modifier = Modifier.testTag("fab_add_appointment")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Appointment")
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
            if (appointments.isEmpty()) {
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
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = HealthTeal,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "రాబోయే అపాయింట్‌మెంట్‌లు లేవు"
                                    AppLanguage.HINDI -> "कोई आगामी अपॉइंटमेंट नहीं है"
                                    AppLanguage.ENGLISH -> "No Upcoming Appointments"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "మీ డాక్టర్ సందర్శనను షెడ్యూల్ చేయండి మరియు సమయానికి బయలుదేరే హెచ్చరికలను పొందండి."
                                    AppLanguage.HINDI -> "अपने डॉक्टर की मुलाकात निर्धारित करें और समय पर निकलने के रिमाइंडर पाएं।"
                                    AppLanguage.ENGLISH -> "Schedule your doctor visits to receive 1-day before, 1-hour before, and departure travel alerts."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                            ) {
                                Text("+ Add Appointment")
                            }
                        }
                    }
                }
            } else {
                items(appointments, key = { it.id }) { appt ->
                    AppointmentCardItem(
                        appointment = appt,
                        language = language,
                        onDelete = { apptToDelete = appt },
                        onCallDoctor = {
                            if (appt.doctorPhone.isNotBlank()) {
                                viewModel.callHospital(appt.doctorPhone)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppointmentCardItem(
    appointment: AppointmentEntity,
    language: AppLanguage,
    onDelete: () -> Unit,
    onCallDoctor: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appointment_item_${appointment.id}"),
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
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = appointment.doctorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (appointment.hospitalClinicName.isNotBlank()) {
                            Text(
                                text = "🏥 ${appointment.hospitalClinicName}",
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Date & Time",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "📅 ${appointment.appointmentDate} at ${appointment.appointmentTime}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (appointment.doctorPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = onCallDoctor,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HealthTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call",
                            tint = HealthTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", style = MaterialTheme.typography.labelSmall, color = HealthTeal)
                    }
                }
            }

            // Travel Departure Alert Badge
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HealthTealContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = HealthTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🚗 Travel Departure Alert enabled (${appointment.suggestedDepartureMinutesBefore} min prior)",
                        style = MaterialTheme.typography.labelSmall,
                        color = HealthTeal,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (appointment.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notes: ${appointment.notes}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddAppointmentDialog(
    language: AppLanguage,
    nearbyHospitals: List<String>,
    onDismiss: () -> Unit,
    onSave: (docName: String, hospName: String, date: String, time: String, phone: String, notes: String, depOffset: Int) -> Unit
) {
    var doctorName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(ReminderScheduler.getNextDayDateString(1)) }
    var time by remember { mutableStateOf("10:30") }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var departureOffset by remember { mutableStateOf(45) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    AppLanguage.TELUGU -> "డాక్టర్ అపాయింట్‌మెంట్‌ను జోడించండి"
                    AppLanguage.HINDI -> "डॉक्टर अपॉइंटमेंट जोड़ें"
                    AppLanguage.ENGLISH -> "Add Doctor Appointment"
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
                        value = doctorName,
                        onValueChange = { doctorName = it; errorMessage = null },
                        label = { Text("Doctor Name *") },
                        placeholder = { Text("e.g. Dr. Ravi Kumar") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_appt_doctor")
                    )
                }

                item {
                    OutlinedTextField(
                        value = hospitalName,
                        onValueChange = { hospitalName = it },
                        label = { Text("Hospital / Clinic Name") },
                        placeholder = { Text("e.g. Apollo Hospital") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (nearbyHospitals.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Nearby Facilities:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(nearbyHospitals.take(4)) { hName ->
                                SuggestionChip(
                                    onClick = { hospitalName = hName },
                                    label = { Text(hName, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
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
                    Text(
                        text = "Suggested Departure Reminder",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = departureOffset == mins,
                                onClick = { departureOffset = mins },
                                label = { Text("$mins min prior", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Doctor / Clinic Phone (Optional)") },
                        placeholder = { Text("e.g. +91 98765 43210") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (Optional)") },
                        placeholder = { Text("e.g. Bring previous blood reports") },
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
                    if (doctorName.isBlank()) {
                        errorMessage = "Please enter doctor name."
                        return@Button
                    }
                    if (date.isBlank() || time.isBlank()) {
                        errorMessage = "Please enter valid date and time."
                        return@Button
                    }
                    onSave(doctorName.trim(), hospitalName.trim(), date.trim(), time.trim(), phone.trim(), notes.trim(), departureOffset)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                modifier = Modifier.testTag("btn_save_appointment")
            ) {
                Text("Save Appointment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
