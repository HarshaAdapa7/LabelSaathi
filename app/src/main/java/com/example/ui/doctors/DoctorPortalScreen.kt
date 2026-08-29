package com.example.ui.doctors

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AppointmentEntity
import com.example.data.model.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.SubScreen
import com.example.ui.theme.HealthTeal
import com.example.ui.theme.HealthTealContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPortalScreen(viewModel: AppViewModel, onBackClick: () -> Unit) {
    val appointments by viewModel.appointmentRepository.allAppointments.collectAsState(initial = emptyList())
    val doctorUsername by viewModel.doctorUsername.collectAsState()
    val userProfileName by viewModel.userProfileName.collectAsState()
    val userBloodGroup by viewModel.userBloodGroup.collectAsState()
    val userAge by viewModel.userAge.collectAsState()
    val userGender by viewModel.userGender.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Requests, 1: Profile
    var viewingPatientAppt by remember { mutableStateOf<AppointmentEntity?>(null) }

    val pendingRequests = appointments.filter { it.status == "PENDING" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(text = "Doctor Portal", fontWeight = FontWeight.Bold)
                    Text(text = "Logged in as: Dr. $doctorUsername", style = MaterialTheme.typography.bodySmall, color = HealthTeal)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = {
                    viewModel.logoutDoctor()
                    onBackClick()
                }) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Requests (${pendingRequests.size})") },
                icon = { Icon(Icons.Default.ListAlt, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Doctor Profile") },
                icon = { Icon(Icons.Default.Person, contentDescription = null) }
            )
        }

        if (selectedTab == 0) {
            if (pendingRequests.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No pending appointment requests", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(pendingRequests) { request ->
                        DoctorRequestCard(
                            request = request,
                            onViewProfile = { viewingPatientAppt = request },
                            onAccept = { viewModel.updateAppointmentStatus(request.id, "ACCEPTED") },
                            onReject = { viewModel.updateAppointmentStatus(request.id, "REJECTED") }
                        )
                    }
                }
            }
        } else {
            // Profile Tab
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(HealthTealContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = HealthTeal, modifier = Modifier.size(45.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Dr. Kumar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = "Skin Care Specialist", style = MaterialTheme.typography.bodyMedium, color = HealthTeal)
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ProfileInfoRow(label = "Hospital / Clinic", value = "Skin Wellness Center, Gachibowli")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        ProfileInfoRow(label = "Specialization", value = "Skin Care Specialist")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        ProfileInfoRow(label = "Available Hours", value = "09:00 AM - 07:00 PM")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        ProfileInfoRow(label = "Contact Number", value = "+91 9014353991")
                    }
                }
            }
        }
    }

    // Patient Profile Dialog
    if (viewingPatientAppt != null) {
        val appt = viewingPatientAppt!!
        AlertDialog(
            onDismissRequest = { viewingPatientAppt = null },
            title = { Text("Patient Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Name: ${if (appt.patientName.isNotBlank()) appt.patientName else userProfileName}", fontWeight = FontWeight.Bold)
                    Text("Mobile: ${if (appt.patientPhone.isNotBlank()) appt.patientPhone else "+91 9876543210"}")
                    Text("Location: ${if (appt.patientLocation.isNotBlank()) appt.patientLocation else "Hyderabad, TS"}")
                    Text("Blood Group: $userBloodGroup")
                    Text("Age / Gender: $userAge yrs / $userGender")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Disease / Description:", fontWeight = FontWeight.Bold)
                    Text(appt.diseaseDescription.ifBlank { appt.notes.ifBlank { "General Health Checkup requested." } })
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewingPatientAppt = null },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun DoctorRequestCard(
    request: AppointmentEntity,
    onViewProfile: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Patient: ${request.patientName.ifBlank { "Patient" }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HealthTealContainer
                ) {
                    Text(
                        text = "PENDING",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = HealthTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "📍 Location: ${request.patientLocation.ifBlank { "Not provided" }}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "📞 Mobile: ${request.patientPhone.ifBlank { "+91 9876543210" }}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "🗓️ Date & Time: ${request.appointmentDate} at ${request.appointmentTime}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💬 Issue/Disease: ${request.diseaseDescription.ifBlank { request.notes.ifBlank { "General consultation" } }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onViewProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Patient Profile")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reject")
                }

                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Accept")
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
