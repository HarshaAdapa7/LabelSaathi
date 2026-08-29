package com.example.ui.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.ui.AppViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MapScreen(
    viewModel: AppViewModel,
    onNavigateToDetails: (Hospital) -> Unit,
    onNavigateToRoute: (Hospital) -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val filteredHospitals by viewModel.filteredHospitals.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()

    var selectedHospitalOnMap by remember { mutableStateOf<Hospital?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
    ) {
        // 1. Interactive Healthcare Canvas Map (Smooth 60fps & works 100% offline & in emulator)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("interactive_map_canvas")
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.6f, 3.0f)
                        panOffset = Offset(
                            x = panOffset.x + pan.x,
                            y = panOffset.y + pan.y
                        )
                    }
                }
                .pointerInput(filteredHospitals, panOffset, zoomScale) {
                    detectTapGestures { tapOffset ->
                        // Detect if user tapped near any hospital marker
                        val centerW = size.width / 2f + panOffset.x
                        val centerH = size.height / 2f + panOffset.y
                        val coordScale = 12000f * zoomScale

                        val tapped = filteredHospitals.find { h ->
                            val dx = ((h.longitude - currentLocation.longitude) * coordScale).toFloat()
                            val dy = -((h.latitude - currentLocation.latitude) * coordScale).toFloat()
                            val markerPos = Offset(centerW + dx, centerH + dy)
                            (tapOffset - markerPos).getDistance() < 36.dp.toPx()
                        }
                        selectedHospitalOnMap = tapped
                    }
                }
        ) {
            val centerW = size.width / 2f + panOffset.x
            val centerH = size.height / 2f + panOffset.y
            val coordScale = 12000f * zoomScale

            // Draw subtle city grid roads
            val gridColor = Color(0xFFCBD5E1)
            for (i in -10..10) {
                val lineX = centerW + (i * 120 * zoomScale)
                drawLine(
                    color = gridColor,
                    start = Offset(lineX, 0f),
                    end = Offset(lineX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
                val lineY = centerH + (i * 120 * zoomScale)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, lineY),
                    end = Offset(size.width, lineY),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Draw user GPS pulse radius & marker
            drawCircle(
                color = HealthBlue.copy(alpha = 0.15f),
                radius = 48.dp.toPx() * zoomScale,
                center = Offset(centerW, centerH)
            )
            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(centerW, centerH)
            )
            drawCircle(
                color = HealthBlue,
                radius = 8.dp.toPx(),
                center = Offset(centerW, centerH)
            )

            // Draw hospital markers
            filteredHospitals.forEach { h ->
                val dx = ((h.longitude - currentLocation.longitude) * coordScale).toFloat()
                val dy = -((h.latitude - currentLocation.latitude) * coordScale).toFloat()
                val markerPos = Offset(centerW + dx, centerH + dy)

                val markerColor = when {
                    h.hasEmergencyCare -> HealthEmergency
                    h.isGovernment -> HealthTeal
                    else -> HealthBlue
                }

                val isSelected = selectedHospitalOnMap?.id == h.id

                // Marker shadow / ring
                if (isSelected) {
                    drawCircle(
                        color = markerColor.copy(alpha = 0.35f),
                        radius = 24.dp.toPx(),
                        center = markerPos
                    )
                }

                drawCircle(
                    color = Color.White,
                    radius = (if (isSelected) 16.dp else 13.dp).toPx(),
                    center = markerPos
                )
                drawCircle(
                    color = markerColor,
                    radius = (if (isSelected) 13.dp else 10.dp).toPx(),
                    center = markerPos
                )

                // Draw simple medical cross inside marker
                val crossLen = 5.dp.toPx()
                drawLine(
                    color = Color.White,
                    start = Offset(markerPos.x - crossLen, markerPos.y),
                    end = Offset(markerPos.x + crossLen, markerPos.y),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = Color.White,
                    start = Offset(markerPos.x, markerPos.y - crossLen),
                    end = Offset(markerPos.x, markerPos.y + crossLen),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // 2. Top Filter Chips Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${LocalizedStrings.get("nav_map", language)} • ${currentLocation.addressName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthTeal
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FilterChipGroup(
                        selectedFilter = selectedFilter,
                        onFilterSelect = { viewModel.setFilter(it) },
                        language = language
                    )
                }
            }
        }

        // 3. Floating Action Buttons (Recenter + Zoom)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    zoomScale = 1f
                    panOffset = Offset.Zero
                },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = HealthTeal,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("recenter_map_fab")
            ) {
                Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Recenter GPS")
            }

            FloatingActionButton(
                onClick = { zoomScale = (zoomScale * 1.3f).coerceAtMost(3.0f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In")
            }

            FloatingActionButton(
                onClick = { zoomScale = (zoomScale / 1.3f).coerceAtLeast(0.6f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out")
            }
        }

        // 4. Bottom Selected Hospital Quick Card
        AnimatedVisibility(
            visible = selectedHospitalOnMap != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            selectedHospitalOnMap?.let { hospital ->
                HospitalCardItem(
                    hospital = hospital,
                    language = language,
                    onDetailsClick = { onNavigateToDetails(hospital) },
                    onDirectionsClick = { onNavigateToRoute(hospital) },
                    onCallClick = { viewModel.callHospital(hospital.phoneNumber ?: "108") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
