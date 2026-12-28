package com.example.ui.doctors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.Doctor
import com.example.ui.AppViewModel
import com.example.ui.SubScreen
import com.example.ui.theme.HealthTeal
import com.example.ui.theme.HealthTealContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsScreen(viewModel: AppViewModel) {
    val doctors by viewModel.doctors.collectAsState()
    val language by viewModel.language.collectAsState()
    val userProfileName by viewModel.userProfileName.collectAsState()

    var showLoginDialog by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf(false) }

    var bookingDoctor by remember { mutableStateOf<Doctor?>(null) }
    var patientNameInput by remember { mutableStateOf(userProfileName) }
    var patientPhoneInput by remember { mutableStateOf("+91 9876543210") }
    var patientLocationInput by remember { mutableStateOf("Hyderabad, TS") }
    var diseaseInput by remember { mutableStateOf("") }
    var bookingSuccessMsg by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "వైద్యులు"
                        AppLanguage.HINDI -> "डॉक्टर"
                        AppLanguage.ENGLISH -> "Doctors"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                // Notifications bell
                IconButton(onClick = { viewModel.navigateToSubScreen(SubScreen.NOTIFICATIONS) }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = HealthTeal)
                }
                // Login Button
                Button(
                    onClick = { showLoginDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Login", fontSize = 13.sp)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(doctors) { doctor ->
                DoctorCard(
                    doctor = doctor,
                    language = language,
                    onBookClick = { bookingDoctor = doctor }
                )
            }
        }
    }

    // Login Dialog
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false; loginError = false },
            title = { Text("Doctor Portal Login") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                    )
                    if (loginError) {
                        Text(
                            text = "Invalid credentials or Supabase not configured.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.loginDoctorWithSupabase(usernameInput, passwordInput) { success, _ ->
                            if (success) {
                                showLoginDialog = false
                                loginError = false
                                usernameInput = ""
                                passwordInput = ""
                                viewModel.navigateToSubScreen(SubScreen.DOCTOR_PORTAL)
                            } else {
                                loginError = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text("Login")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false; loginError = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Book Appointment Dialog
    if (bookingDoctor != null) {
        val doc = bookingDoctor!!
        AlertDialog(
            onDismissRequest = { bookingDoctor = null },
            title = { Text("Book Appointment with ${doc.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Hospital: ${doc.hospitalName}", style = MaterialTheme.typography.bodySmall, color = HealthTeal)
                    OutlinedTextField(
                        value = patientNameInput,
                        onValueChange = { patientNameInput = it },
                        label = { Text("Patient Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = patientPhoneInput,
                        onValueChange = { patientPhoneInput = it },
                        label = { Text("Mobile Number") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = patientLocationInput,
                        onValueChange = { patientLocationInput = it },
                        label = { Text("Location") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = diseaseInput,
                        onValueChange = { diseaseInput = it },
                        label = { Text("Disease / Description / Symptoms") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.bookAppointmentRequest(
                            doctorName = doc.name,
                            hospitalName = doc.hospitalName,
                            patientName = patientNameInput.ifBlank { userProfileName },
                            patientPhone = patientPhoneInput,
                            patientLocation = patientLocationInput,
                            diseaseDescription = diseaseInput
                        )
                        bookingDoctor = null
                        diseaseInput = ""
                        bookingSuccessMsg = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text("Confirm Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingDoctor = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (bookingSuccessMsg) {
        AlertDialog(
            onDismissRequest = { bookingSuccessMsg = false },
            title = { Text("Appointment Requested") },
            text = { Text("Your appointment booking request has been successfully sent to the doctor. You will receive a notification once accepted.") },
            confirmButton = {
                Button(
                    onClick = { bookingSuccessMsg = false },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun DoctorCard(doctor: Doctor, language: AppLanguage, onBookClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doctor_card_${doctor.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HealthTealContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = HealthTeal,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = doctor.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = doctor.specialization,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HealthTeal,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(icon = Icons.Default.Schedule, label = doctor.availableHours)
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.MedicalServices, label = "${doctor.hospitalName} • ${doctor.locationName}")
            
            doctor.distanceKm?.let { dist ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format("%.1f", dist)} km away",
                    style = MaterialTheme.typography.labelSmall,
                    color = HealthTeal,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val context = androidx.compose.ui.platform.LocalContext.current

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                data = android.net.Uri.parse("tel:${doctor.contactPhone}")
                                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Call", fontSize = 13.sp)
                }

                Button(
                    onClick = onBookClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("book_appointment_button_${doctor.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Book Appt", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
