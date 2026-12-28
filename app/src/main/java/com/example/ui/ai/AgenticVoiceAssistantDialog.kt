package com.example.ui.ai

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ai.agent.AgenticAIResponse
import com.example.ai.agent.AgenticToolType
import com.example.data.model.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.MainTab
import com.example.ui.SubScreen
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgenticVoiceAssistantDialog(
    viewModel: AppViewModel,
    onDismiss: () -> Unit,
    onNavigateToTab: (MainTab) -> Unit,
    onNavigateToSubScreen: (SubScreen) -> Unit
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isListening by viewModel.isVoiceListening.collectAsState()
    val isSpeaking by viewModel.isVoiceSpeaking.collectAsState()
    val amplitude by viewModel.voiceAmplitude.collectAsState()
    val liveTranscript by viewModel.liveVoiceTranscript.collectAsState()
    val isMuted by viewModel.isVoiceMuted.collectAsState()
    val latestResponse by viewModel.latestAgentResponse.collectAsState()
    val isProcessing by viewModel.isAgentProcessing.collectAsState()

    var manualInputText by remember { mutableStateOf("") }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            viewModel.startVoiceListening()
        }
    }

    // Auto-start listening on dialog open if permission granted
    LaunchedEffect(Unit) {
        if (hasAudioPermission) {
            viewModel.startVoiceListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Dialog(
        onDismissRequest = {
            viewModel.stopVoiceListening()
            viewModel.stopVoiceSpeaking()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .shadow(24.dp, RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(HealthTeal, HealthTealDark, HealthNavy)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Agent",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AarogyaSathi Agentic AI",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = HealthTeal.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "AUTO-ACTION",
                                        color = HealthTealDark,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Speech-to-Action Automation & Translation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { viewModel.toggleVoiceMute() },
                            modifier = Modifier.testTag("ai_toggle_mute_btn")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = if (isMuted) MaterialTheme.colorScheme.error else HealthTeal
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.stopVoiceListening()
                                viewModel.stopVoiceSpeaking()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("ai_dialog_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Language Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice Language:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = currentLanguage == lang
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setLanguage(lang) },
                            label = {
                                Text(
                                    text = "${lang.flag} ${lang.nativeName}",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HealthTeal,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .testTag("lang_chip_${lang.code}")
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                // Scrollable Content: Animated Orb, Live Transcript, Executed Cards, Quick Chips
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Pulsing Microphone Orb Section
                    item {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            VoicePulseOrb(
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                isProcessing = isProcessing,
                                amplitude = amplitude,
                                onMicClick = {
                                    if (hasAudioPermission) {
                                        if (isListening) {
                                            viewModel.stopVoiceListening()
                                        } else {
                                            viewModel.startVoiceListening()
                                        }
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            )
                        }
                    }

                    // Live Transcript Display
                    item {
                        val displayText = when {
                            isProcessing -> "⚡ Processing speech intent with Agentic AI & executing action..."
                            isListening && liveTranscript.isNotBlank() -> "\"$liveTranscript\""
                            isListening -> when (currentLanguage) {
                                AppLanguage.TELUGU -> "🎙️ వింటున్నాను... మాట్లాడండి (ఉదా: 'డాక్టర్ అపాయింట్‌మెంట్ బుక్ చేయి')"
                                AppLanguage.HINDI -> "🎙️ सुन रहा हूँ... बोलिए (उदा: 'कल डॉक्टर अपॉइंटमेंट बुक करो')"
                                AppLanguage.ENGLISH -> "🎙️ Listening... Speak naturally (e.g., 'Schedule doctor appointment tomorrow at 10 AM')"
                            }
                            isSpeaking -> "🔊 Speaking action confirmation in ${currentLanguage.displayName}..."
                            else -> "Tap the microphone above or pick a quick command below"
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isListening) HealthTeal.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = if (isListening) androidx.compose.foundation.BorderStroke(1.5.dp, HealthTeal.copy(alpha = 0.4f)) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = displayText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isListening || isProcessing) FontWeight.SemiBold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        fontSize = 14.sp
                                    ),
                                    color = if (isListening) HealthTealDark else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Latest Tool Execution Result Card
                    if (latestResponse != null) {
                        item {
                            ToolExecutionCard(
                                response = latestResponse!!,
                                onReplaySpeech = {
                                    viewModel.speakAgentFeedback(latestResponse!!.executionResult.spokenFeedback)
                                },
                                onNavigateToFeature = { targetHint ->
                                    handleToolNavigation(
                                        targetHint = targetHint,
                                        onDismiss = onDismiss,
                                        onNavigateToTab = onNavigateToTab,
                                        onNavigateToSubScreen = onNavigateToSubScreen
                                    )
                                }
                            )
                        }
                    }

                    // Quick Suggested Voice Actions
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Quick Agentic Commands (Tap to Execute):",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            val suggestions = getLocalizedSuggestions(currentLanguage)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                suggestions.forEach { sug ->
                                    SuggestionCommandChip(
                                        title = sug.title,
                                        category = sug.category,
                                        icon = sug.icon,
                                        color = sug.color,
                                        onClick = {
                                            viewModel.processVoiceCommandText(sug.title)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Manual Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = manualInputText,
                        onValueChange = { manualInputText = it },
                        placeholder = {
                            Text(
                                text = "Type voice command in any language...",
                                fontSize = 13.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_manual_text_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (manualInputText.isNotBlank()) {
                                    viewModel.processVoiceCommandText(manualInputText)
                                    manualInputText = ""
                                }
                            }
                        )
                    )

                    IconButton(
                        onClick = {
                            if (manualInputText.isNotBlank()) {
                                viewModel.processVoiceCommandText(manualInputText)
                                manualInputText = ""
                            }
                        },
                        enabled = manualInputText.isNotBlank(),
                        modifier = Modifier.testTag("ai_send_text_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Execute Command",
                            tint = if (manualInputText.isNotBlank()) HealthTeal else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VoicePulseOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    isProcessing: Boolean,
    amplitude: Float,
    onMicClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.25f + (amplitude * 0.4f) else if (isProcessing) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val orbColor = when {
        isListening -> Brush.linearGradient(listOf(HealthTeal, HealthTealDark, HealthNavy))
        isSpeaking -> Brush.linearGradient(listOf(Color(0xFF3B82F6), HealthTeal, Color(0xFF1D4ED8)))
        isProcessing -> Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFFB45309)))
        else -> Brush.linearGradient(listOf(HealthTeal, HealthTealDark))
    }

    Box(
        modifier = Modifier
            .size(110.dp)
            .scale(if (isListening || isProcessing) pulseScale else 1f)
            .clip(CircleShape)
            .background(orbColor)
            .clickable { onMicClick() }
            .testTag("ai_mic_orb_button"),
        contentAlignment = Alignment.Center
    ) {
        // Outer glowing ripple ring
        if (isListening) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(3.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
        }

        Icon(
            imageVector = when {
                isProcessing -> Icons.Default.Sync
                isSpeaking -> Icons.Default.GraphicEq
                isListening -> Icons.Default.Mic
                else -> Icons.Default.AutoAwesome
            },
            contentDescription = "Voice Action Control",
            tint = Color.White,
            modifier = Modifier.size(46.dp)
        )
    }
}

@Composable
fun ToolExecutionCard(
    response: AgenticAIResponse,
    onReplaySpeech: () -> Unit,
    onNavigateToFeature: (String) -> Unit
) {
    val result = response.executionResult
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_tool_execution_result_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (result.success) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (result.success) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = "Execution Status",
                        tint = if (result.success) HealthTeal else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "EXECUTED: ${result.toolType.category.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (result.success) HealthTealDark else MaterialTheme.colorScheme.error
                        )
                    )
                }

                IconButton(
                    onClick = onReplaySpeech,
                    modifier = Modifier.size(32.dp).testTag("ai_replay_speech_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Replay Speech",
                        tint = HealthTeal,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action Title
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Action Details
            Text(
                text = result.details,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Executed Parameter Chips
            if (result.executedParams.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(result.executedParams.entries.toList()) { (key, value) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "$key: $value",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Reasoning Steps Accordion
            if (response.reasoningChain.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Agentic Decision Steps (${response.reasoningChain.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthTealDark
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle reasoning",
                        tint = HealthTealDark,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        response.reasoningChain.forEach { step ->
                            Text(
                                text = "• $step",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Action Button to View in App
            if (result.targetScreenHint != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onNavigateToFeature(result.targetScreenHint) },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("ai_view_in_app_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View in ${result.targetScreenHint.replace("_", " ")}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class SuggestionCommand(
    val title: String,
    val category: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun SuggestionCommandChip(
    title: String,
    category: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("suggestion_chip_${title.take(15)}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun getLocalizedSuggestions(language: AppLanguage): List<SuggestionCommand> {
    return when (language) {
        AppLanguage.TELUGU -> listOf(
            SuggestionCommand("సమీపంలోని కార్డియాలజిస్ట్‌తో ఆటోమేటిక్ అపాయింట్‌మెంట్ బుక్ చేయి", "ఆటో-యాక్షన్", Icons.Default.AutoAwesome, HealthNavy),
            SuggestionCommand("డాక్టర్ శర్మతో రేపు ఉదయం 10 గంటలకు అపాయింట్‌మెంట్ బుక్ చేయి", "అపాయింట్‌మెంట్", Icons.Default.CalendarMonth, HealthTeal),
            SuggestionCommand("మెట్‌ఫార్మిన్ 500mg రోజూ ఉదయం 8 గంటలకు మెడిసిన్ అలారం సెట్ చేయి", "మందుల అలారం", Icons.Default.Medication, Color(0xFF3B82F6)),
            SuggestionCommand("నాకు సమీపంలోని అత్యవసర ప్రభుత్వ ఆసుపత్రి ఎక్కడ ఉందో కనుక్కో", "ఆసుపత్రి శోధన", Icons.Default.LocalHospital, Color(0xFF10B981)),
            SuggestionCommand("నా తాజా బ్లడ్ షుగర్ మరియు కొలెస్ట్రాల్ రిపోర్ట్ సారాంశం చూపించు", "మెడికల్ రిపోర్టులు", Icons.Default.Description, Color(0xFF8B5CF6)),
            SuggestionCommand("వచ్చే సోమవారం ఉదయం 9 గంటలకు ఫుల్ బాడీ హెల్త్ చెకప్ షెడ్యూల్ చేయి", "ల్యాబ్ చెకప్", Icons.Default.Biotech, Color(0xFFEC4899)),
            SuggestionCommand("🚨 108 అత్యవసర అంబులెన్స్ అలర్ట్ మరియు SOS ప్రారంభించు", "ఎమర్జెన్సీ", Icons.Default.Emergency, HealthEmergency)
        )
        AppLanguage.HINDI -> listOf(
            SuggestionCommand("निकटतम हृदय रोग विशेषज्ञ के साथ स्वचालित रूप से अपॉइंटमेंट बुक करें", "ऑटो-एक्शन", Icons.Default.AutoAwesome, HealthNavy),
            SuggestionCommand("डॉक्टर शर्मा के साथ कल सुबह 10 बजे अपॉइंटमेंट बुक करो", "अपॉइंटमेंट", Icons.Default.CalendarMonth, HealthTeal),
            SuggestionCommand("मेटफॉर्मिन 500mg का रोजाना सुबह 8 बजे दवा रिमाइंडर सेट करो", "दवा अलार्म", Icons.Default.Medication, Color(0xFF3B82F6)),
            SuggestionCommand("निकटतम 24/7 आपातकालीन सरकारी अस्पताल खोजो", "अस्पताल खोज", Icons.Default.LocalHospital, Color(0xFF10B981)),
            SuggestionCommand("मेरी नवीनतम ब्लड शुगर और स्वास्थ्य रिपोर्ट दिखाओ", "मेडिकल रिपोर्ट", Icons.Default.Description, Color(0xFF8B5CF6)),
            SuggestionCommand("अगले सोमवार सुबह 9:30 बजे फुल बॉडी चेकअप शेड्यूल करो", "स्वास्थ्य जांच", Icons.Default.Biotech, Color(0xFFEC4899)),
            SuggestionCommand("🚨 108 आपातकालीन एम्बुलेंस सहायता सक्रिय करो", "आपातकाल", Icons.Default.Emergency, HealthEmergency)
        )
        AppLanguage.ENGLISH -> listOf(
            SuggestionCommand("Automatically book appointment with nearest Cardiologist", "Auto-Action", Icons.Default.AutoAwesome, HealthNavy),
            SuggestionCommand("Schedule doctor appointment with Dr. Sharma tomorrow at 10 AM", "Doctor Visit", Icons.Default.CalendarMonth, HealthTeal),
            SuggestionCommand("Add daily reminder for Metformin 500mg at 8:00 AM", "Medicine Alarm", Icons.Default.Medication, Color(0xFF3B82F6)),
            SuggestionCommand("Find nearest 24/7 emergency government hospital", "Hospital Search", Icons.Default.LocalHospital, Color(0xFF10B981)),
            SuggestionCommand("Show my latest blood sugar and cholesterol lab reports", "Medical Vault", Icons.Default.Description, Color(0xFF8B5CF6)),
            SuggestionCommand("Schedule Comprehensive Full Body Checkup next Monday", "Diagnostic Checkup", Icons.Default.Biotech, Color(0xFFEC4899)),
            SuggestionCommand("🚨 Trigger Emergency SOS 108 Ambulance Dispatch", "Emergency Care", Icons.Default.Emergency, HealthEmergency)
        )
    }
}

fun handleToolNavigation(
    targetHint: String,
    onDismiss: () -> Unit,
    onNavigateToTab: (MainTab) -> Unit,
    onNavigateToSubScreen: (SubScreen) -> Unit
) {
    onDismiss()
    when (targetHint.uppercase()) {
        "HOME" -> onNavigateToTab(MainTab.HOME)
        "HOSPITALS", "MAP", "NAVIGATION", "DOCTORS" -> onNavigateToTab(MainTab.DOCTORS)
        "MEDICATION", "MEDICATIONS" -> onNavigateToSubScreen(SubScreen.MEDICATIONS)
        "REMINDERS", "APPOINTMENT", "APPOINTMENTS" -> onNavigateToSubScreen(SubScreen.APPOINTMENTS)
        "CHECKUP", "CHECKUPS" -> onNavigateToSubScreen(SubScreen.CHECKUPS)
        "REPORTS", "VAULT" -> onNavigateToSubScreen(SubScreen.YOUR_REPORTS)
        "SETTINGS" -> onNavigateToSubScreen(SubScreen.SETTINGS)
        "PROFILE" -> onNavigateToTab(MainTab.PROFILE)
        "EMERGENCY" -> onNavigateToTab(MainTab.EMERGENCY)
        else -> onNavigateToTab(MainTab.HOME)
    }
}
