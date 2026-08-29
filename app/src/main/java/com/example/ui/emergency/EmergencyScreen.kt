package com.example.ui.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.data.repository.FirstAidRepository
import com.example.ui.AppViewModel
import com.example.ui.SubScreen
import com.example.ui.components.LocalizedStrings
import com.example.ui.theme.*

@Composable
fun EmergencyScreen(
    viewModel: AppViewModel,
    onNavigateToRoute: (Hospital) -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val filteredHospitals by viewModel.filteredHospitals.collectAsState()
    val nearestHospital = remember(filteredHospitals) {
        filteredHospitals.firstOrNull { it.hasEmergencyCare } ?: filteredHospitals.firstOrNull()
    }

    Scaffold(
        topBar = {
            Surface(
                color = HealthEmergency,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Emergency,
                            contentDescription = "Emergency",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "అత్యవసర సహాయం (SOS)"
                                AppLanguage.HINDI -> "आपातकालीन सहायता (SOS)"
                                AppLanguage.ENGLISH -> "Emergency Assistance (SOS)"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "తక్షణ వైద్య సహాయం కొరకు క్రింది బటన్లను నొక్కండి"
                            AppLanguage.HINDI -> "त्वरित सहायता के लिए नीचे दिए गए बटनों पर टैप करें"
                            AppLanguage.ENGLISH -> "Tap below for immediate emergency response"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Primary 108 Ambulance Call Button (LARGE HIGH-CONTRAST)
            item {
                Button(
                    onClick = { viewModel.callAmbulance() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .testTag("call_108_ambulance_btn"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthEmergency,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "అంబులెన్స్ కాల్ చేయండి (108)"
                                    AppLanguage.HINDI -> "एम्बुलेंस को कॉल करें (108)"
                                    AppLanguage.ENGLISH -> "Call Ambulance (108)"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toll-Free 24x7 Government Medical Emergency",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // 2. National 112 Emergency Button
            item {
                Button(
                    onClick = { viewModel.callNationalEmergency() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("call_112_emergency_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "జాతీయ అత్యవసర కాల్ (112)"
                            AppLanguage.HINDI -> "राष्ट्रीय आपातकालीन कॉल (112)"
                            AppLanguage.ENGLISH -> "National Emergency Number (112)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 3. Nearest Emergency Facility Card
            if (nearestHospital != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nearest_emergency_hospital_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, HealthEmergency)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(HealthEmergency)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.TELUGU -> "అతి సమీప ఆసుపత్రి"
                                                AppLanguage.HINDI -> "निकटतम अस्पताल"
                                                AppLanguage.ENGLISH -> "NEAREST EMERGENCY FACILITY"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Text(
                                    text = "${nearestHospital.formattedDistance} (~${nearestHospital.estimatedDriveMinutes} min)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthEmergency
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = nearestHospital.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = nearestHospital.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.callHospital(nearestHospital.phoneNumber ?: "108") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HealthEmergency)
                                ) {
                                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = LocalizedStrings.get("call", language), fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onNavigateToRoute(nearestHospital) },
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HealthEmergency,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(imageVector = Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = LocalizedStrings.get("directions", language),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Complete First Aid Guide & Video Masterclass Launcher Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_first_aid_guide_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, HealthTeal)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(HealthTeal.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MedicalServices,
                                        contentDescription = null,
                                        tint = HealthTeal,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "సమగ్ర ప్రథమ చికిత్స మార్గదర్శి"
                                            AppLanguage.HINDI -> "संपूर्ण प्राथमिक उपचार गाइड"
                                            AppLanguage.ENGLISH -> "Complete First Aid Guide"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "వీడియో పాఠాలు & స్టెప్ బై స్టెప్ సూచనలు"
                                            AppLanguage.HINDI -> "लाइव वीडियो और चरणबद्ध निर्देश"
                                            AppLanguage.ENGLISH -> "YouTube video lessons & all protocols"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "సీపీఆర్ (CPR), గుండెపోటు, పాము కాటు, కాలిన గాయాలు, రక్తస్రావం, ఫిట్స్ మొదలైన అన్ని అత్యవసర పరిస్థితుల ప్రథమ చికిత్స వివరాలు ఇక్కడ ఉన్నాయి."
                                AppLanguage.HINDI -> "सीपीआर, हार्ट अटैक, सांप का काटना, जलना, गंभीर रक्तस्राव और दौरे जैसे सभी आपातकालीन प्राथमिक उपचार।"
                                AppLanguage.ENGLISH -> "Step-by-step emergency instructions with preloaded video demonstrations for CPR, choking, snake bites, severe bleeding, burns, and heart attacks."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )

                        Button(
                            onClick = { viewModel.navigateToSubScreen(SubScreen.FIRST_AID_GUIDE) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("explore_first_aid_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HealthTeal,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Watch tutorial",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 5. Quick First Aid Recommendations List
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "తక్షణ అత్యవసర ప్రథమ చికిత్స సూచనలు"
                                AppLanguage.HINDI -> "त्वरित आपातकालीन प्राथमिक निर्देश"
                                AppLanguage.ENGLISH -> "Immediate Emergency First Aid"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        val quickGuides = listOf(
                            Triple("cpr", "CPR (Adult & Child)", "Push hard and fast in the center of chest (100-120 bpm)"),
                            Triple("choking", "Choking (Heimlich)", "5 firm back blows followed by 5 upward abdominal thrusts"),
                            Triple("bleeding", "Severe Bleeding", "Apply continuous firm pressure with clean cloth, elevate limb"),
                            Triple("snake_bite", "Snake Bite (India)", "Immobilize limb with splint, stay calm, rush for Anti-Snake Venom")
                        )

                        quickGuides.forEach { (id, title, desc) ->
                            val topic = FirstAidRepository.firstAidTopics.firstOrNull { it.id == id }
                            val localizedTitle = topic?.titles?.get(language) ?: title
                            val localizedOverview = topic?.overview?.get(language) ?: desc

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { viewModel.navigateToSubScreen(SubScreen.FIRST_AID_GUIDE) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HealthAndSafety,
                                    contentDescription = null,
                                    tint = HealthEmergency,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = localizedTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = localizedOverview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Details",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
