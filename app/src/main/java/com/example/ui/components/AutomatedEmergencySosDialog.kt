package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.theme.HealthEmergency
import com.example.ui.theme.HealthEmergencyContainer
import com.example.ui.theme.HealthTeal
import com.example.ui.theme.HealthTealContainer

@Composable
fun AutomatedEmergencySosDialog(
    viewModel: AppViewModel,
    onDismiss: () -> Unit,
    onNavigateToRoute: ((com.example.data.model.Hospital) -> Unit)? = null
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val emergencyContactName by viewModel.emergencyContactName.collectAsState()
    val emergencyContactPhone by viewModel.emergencyContactPhone.collectAsState()
    val nearestHospital by viewModel.nearestEmergencyHospital.collectAsState()
    val nearestDoctor by viewModel.nearestEmergencyDoctor.collectAsState()

    var showEditContactDialog by remember { mutableStateOf(false) }

    // Pulsing animation for the SOS header icon
    val infiniteTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .testTag("automated_emergency_sos_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with glowing SOS badge and Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(HealthEmergency, HealthEmergency.copy(alpha = 0.6f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Emergency,
                                contentDescription = "SOS",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column {
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "అత్యవసర SOS రెస్పాన్స్"
                                    AppLanguage.HINDI -> "आपातकालीन SOS प्रतिक्रिया"
                                    AppLanguage.ENGLISH -> "Automated Emergency SOS"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = HealthEmergency
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "లైవ్ GPS మరియు డాక్టర్ కనెక్ట్"
                                    AppLanguage.HINDI -> "लाइव जीपीएस और डॉक्टर कनेक्ट"
                                    AppLanguage.ENGLISH -> "Live GPS & Instant Dispatch"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("sos_dialog_close_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Live Location Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HealthTealContainer.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthTeal.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS",
                            tint = HealthTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "మీ ప్రస్తుత లైవ్ లొకేషన్"
                                    AppLanguage.HINDI -> "आपका वर्तमान लाइव स्थान"
                                    AppLanguage.ENGLISH -> "Your Live Location"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = HealthTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = currentLocation.addressName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Quick automated Action: Run Full Sequence
                Button(
                    onClick = {
                        // 1. Trigger call to emergency contact
                        viewModel.callEmergencyContact()
                        // 2. Also prepare live GPS SMS
                        viewModel.sendEmergencySosSms(context)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sos_auto_sequence_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = HealthEmergency),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneInTalk,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ఆటోమేటెడ్ SOS కాల్ & SMS ప్రారంభించండి"
                            AppLanguage.HINDI -> "स्वचालित SOS कॉल और SMS शुरू करें"
                            AppLanguage.ENGLISH -> "Trigger Auto-Call & Live GPS SMS"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // STEP 1: Emergency Contact Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_step_emergency_contact"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(HealthTeal),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("1", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "వ్యక్తిగత అత్యవసర కాంటాక్ట్"
                                        AppLanguage.HINDI -> "व्यक्तिगत आपातकालीन संपर्क"
                                        AppLanguage.ENGLISH -> "Primary Emergency Contact"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = { showEditContactDialog = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("edit_emergency_contact_btn")
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit Contact",
                                    tint = HealthTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = emergencyContactName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = emergencyContactPhone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.callEmergencyContact() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("call_emergency_contact_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "కాల్ చేయండి"
                                        AppLanguage.HINDI -> "कॉल करें"
                                        AppLanguage.ENGLISH -> "Call Contact"
                                    },
                                    fontSize = 13.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.sendEmergencySosSms(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sms_emergency_contact_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "GPS SMS"
                                        AppLanguage.HINDI -> "GPS SMS"
                                        AppLanguage.ENGLISH -> "GPS SMS"
                                    },
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // STEP 2: Nearest Emergency Doctor (Live Location Auto-Detected)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_step_nearest_doctor"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HealthTealContainer.copy(alpha = 0.25f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthTeal.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(HealthTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Column {
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "సమీప అత్యవసర డాక్టర్ (లైవ్ GPS)"
                                        AppLanguage.HINDI -> "निकटतम आपातकालीन डॉक्टर (लाइव जीपीएस)"
                                        AppLanguage.ENGLISH -> "Nearest Emergency Doctor (Live GPS)"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "సమీప ఆసుపత్రి ఆధారంగా స్వయంచాలకంగా పొందబడింది"
                                        AppLanguage.HINDI -> "निकटतम अस्पताल से स्वतः प्राप्त"
                                        AppLanguage.ENGLISH -> "Auto-located from closest emergency facility"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HealthTeal
                                )
                            }
                        }

                        val doctor = nearestDoctor
                        val hospital = nearestHospital

                        if (doctor != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = doctor.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${doctor.specialization} • ${doctor.hospitalName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (hospital != null) {
                                    val distanceText = if (hospital.distanceMeters >= 1000) {
                                        "%.1f km".format(hospital.distanceMeters / 1000f)
                                    } else {
                                        "${hospital.distanceMeters} m"
                                    }
                                    Text(
                                        text = "📍 $distanceText away • ${doctor.availableHours}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HealthTeal,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.callNearestDoctor() },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("call_nearest_doctor_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "డాక్టర్‌ను సంప్రదించండి"
                                            AppLanguage.HINDI -> "डॉक्टर से संपर्क करें"
                                            AppLanguage.ENGLISH -> "Call Doctor Now"
                                        },
                                        fontSize = 13.sp
                                    )
                                }

                                if (hospital != null && onNavigateToRoute != null) {
                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onNavigateToRoute(hospital)
                                        },
                                        modifier = Modifier
                                            .weight(0.8f)
                                            .testTag("route_to_doctor_hospital_btn"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = when (language) {
                                                AppLanguage.TELUGU -> "దారి"
                                                AppLanguage.HINDI -> "रास्ता"
                                                AppLanguage.ENGLISH -> "Route"
                                            },
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        } else if (hospital != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = hospital.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Casualty & Emergency Medical Desk: ${hospital.phoneNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { viewModel.callHospital(hospital.phoneNumber ?: "108") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("call_nearest_hospital_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.TELUGU -> "అత్యవసర విభాగానికి కాల్ చేయండి"
                                        AppLanguage.HINDI -> "आपातकालीन विभाग को कॉल करें"
                                        AppLanguage.ENGLISH -> "Call Emergency Desk"
                                    }
                                )
                            }
                        }
                    }
                }

                // STEP 3: 108 Ambulance Dispatch
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_step_ambulance"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HealthEmergencyContainer.copy(alpha = 0.35f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthEmergency.copy(alpha = 0.3f))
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(HealthEmergency),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("3", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Column {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "108 అంబులెన్స్ సర్వీస్"
                                            AppLanguage.HINDI -> "108 एम्बुलेंस सेवा"
                                            AppLanguage.ENGLISH -> "108 Ambulance Service"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthEmergency
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "24/7 ఉచిత అత్యవసర రెస్పాన్స్"
                                            AppLanguage.HINDI -> "24/7 निःशुल्क आपातकालीन प्रतिक्रिया"
                                            AppLanguage.ENGLISH -> "24/7 National Emergency Toll-Free"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.callAmbulance() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("sos_call_ambulance_108_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = HealthEmergency),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "108 అంబులెన్స్‌కు కాల్ చేయండి"
                                    AppLanguage.HINDI -> "108 एम्बुलेंस को कॉल करें"
                                    AppLanguage.ENGLISH -> "Call Ambulance (108)"
                                },
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun EditEmergencyContactDialog(
    initialName: String,
    initialPhone: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    AppLanguage.TELUGU -> "అత్యవసర కాంటాక్ట్ సేవ్ చేయండి"
                    AppLanguage.HINDI -> "आपातकालीन संपर्क संपादित करें"
                    AppLanguage.ENGLISH -> "Save Emergency Contact"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "పేరు / సంబంధం"
                                AppLanguage.HINDI -> "नाम / रिश्ता"
                                AppLanguage.ENGLISH -> "Contact Name / Relation"
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_emergency_contact_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "ఫోన్ నంబర్"
                                AppLanguage.HINDI -> "फ़ोन नंबर"
                                AppLanguage.ENGLISH -> "Phone Number"
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_emergency_contact_phone"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (phone.isNotBlank()) {
                        onSave(name.ifBlank { "Emergency Contact" }, phone)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                modifier = Modifier.testTag("save_emergency_contact_confirm_btn")
            ) {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "సేవ్ చేయండి"
                        AppLanguage.HINDI -> "सहेजें"
                        AppLanguage.ENGLISH -> "Save"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = when (language) {
                        AppLanguage.TELUGU -> "రద్దు చేయండి"
                        AppLanguage.HINDI -> "रद्द करें"
                        AppLanguage.ENGLISH -> "Cancel"
                    }
                )
            }
        }
    )
}
