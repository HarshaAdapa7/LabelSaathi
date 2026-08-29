package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.data.model.RouteInfo
import com.example.data.model.TravelMode
import com.example.ui.AppViewModel
import com.example.ui.components.LocalizedStrings
import com.example.ui.components.SafetyDisclaimerBanner
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationScreen(
    hospital: Hospital,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val routeInfo by viewModel.routeInfo.collectAsState()
    val isCalculating by viewModel.isCalculatingRoute.collectAsState()
    var selectedMode by remember { mutableStateOf(TravelMode.CAR) }

    LaunchedEffect(hospital.id) {
        viewModel.calculateRouteForHospital(hospital)
    }

    LaunchedEffect(routeInfo) {
        routeInfo?.recommendedOption?.mode?.let {
            selectedMode = it
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ప్రయాణ మార్గం"
                            AppLanguage.HINDI -> "यात्रा मार्ग"
                            AppLanguage.ENGLISH -> "Route & Travel Time"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("route_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.launchNavigation(hospital) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_google_nav_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthTeal,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "గూగుల్ మ్యాప్స్ నావిగేషన్ ప్రారంభించండి"
                                AppLanguage.HINDI -> "गूगल मैप्स नेविगेशन शुरू करें"
                                AppLanguage.ENGLISH -> "Start Turn-by-Turn Navigation"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        if (isCalculating || routeInfo == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = HealthTeal)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ఉత్తమ ప్రయాణ మార్గాన్ని లెక్కిస్తోంది..."
                            AppLanguage.HINDI -> "सर्वोत्तम मार्ग की गणना की जा रही है..."
                            AppLanguage.ENGLISH -> "Calculating optimal routes & transit times..."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val route = routeInfo!!
            val selectedOption = route.options.find { it.mode == selectedMode } ?: route.options.first()
            val recommendedOption = route.recommendedOption

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Destination Hospital Header
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(HealthTealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = null,
                                    tint = HealthTeal,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hospital.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = hospital.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 2. Intelligent Transport Recommendation Card (HIGHLIGHT)
                if (recommendedOption != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transport_recommendation_card"),
                            colors = CardDefaults.cardColors(
                                containerColor = HealthTealContainer.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, HealthTeal)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            tint = HealthTeal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (language) {
                                                AppLanguage.TELUGU -> "స్మార్ట్ ప్రయాణ సలహా"
                                                AppLanguage.HINDI -> "स्मार्ट परिवहन सुझाव"
                                                AppLanguage.ENGLISH -> "Intelligent Transport Recommendation"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = HealthOnTealContainer
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(HealthTeal)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.TELUGU -> "సిఫార్సు"
                                                AppLanguage.HINDI -> "अनुशंसित"
                                                AppLanguage.ENGLISH -> "RECOMMENDED"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val modeName = when (recommendedOption.mode) {
                                    TravelMode.CAR -> when (language) {
                                        AppLanguage.TELUGU -> "కారు / క్యాబ్"
                                        AppLanguage.HINDI -> "कार / टैक्सी"
                                        AppLanguage.ENGLISH -> "Car / Ambulance"
                                    }
                                    TravelMode.MOTORCYCLE -> when (language) {
                                        AppLanguage.TELUGU -> "ద్విచక్ర వాహనం (బైక్)"
                                        AppLanguage.HINDI -> "दोपहिया वाहन"
                                        AppLanguage.ENGLISH -> "Two-Wheeler"
                                    }
                                    TravelMode.WALK -> when (language) {
                                        AppLanguage.TELUGU -> "నడక"
                                        AppLanguage.HINDI -> "पैदल"
                                        AppLanguage.ENGLISH -> "Walking"
                                    }
                                }

                                Text(
                                    text = "$modeName (~${recommendedOption.durationMinutes} min • ${String.format(java.util.Locale.US, "%.1f km", recommendedOption.distanceMeters / 1000f)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = recommendedOption.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 3. Multi-Mode Selector Cards (Car, Two-Wheeler, Walk)
                item {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ప్రయాణ సాధనాన్ని ఎంచుకోండి"
                            AppLanguage.HINDI -> "परिवहन साधन चुनें"
                            AppLanguage.ENGLISH -> "Compare Travel Modes"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        route.options.forEach { opt ->
                            val isSelected = selectedMode == opt.mode
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_${opt.mode.name.lowercase()}")
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) HealthTeal else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedMode = opt.mode },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) HealthTealContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = when (opt.mode) {
                                            TravelMode.CAR -> Icons.Default.DirectionsCar
                                            TravelMode.MOTORCYCLE -> Icons.Default.TwoWheeler
                                            TravelMode.WALK -> Icons.Default.DirectionsWalk
                                        },
                                        contentDescription = opt.mode.name,
                                        tint = if (isSelected) HealthTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${opt.durationMinutes} min",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) HealthTeal else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f km", opt.distanceMeters / 1000f),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Trip Summary & Safety Disclaimer
                item {
                    SafetyDisclaimerBanner(language = language)
                }
            }
        }
    }
}
