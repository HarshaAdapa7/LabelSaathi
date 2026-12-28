package com.example.ui.assistant

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.ai.IntentType
import com.example.ai.StructuredAIOutput
import com.example.data.entity.ReminderItemType
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.Hospital
import com.example.data.model.MessageSender
import com.example.ui.AppViewModel
import com.example.ui.AssistantMode
import com.example.ui.components.LocalizedStrings
import com.example.ui.components.SafetyDisclaimerBanner
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AssistantScreen(
    viewModel: AppViewModel,
    onNavigateToDetails: (Hospital) -> Unit,
    onNavigateToRoute: (Hospital) -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()
    val assistantMode by viewModel.assistantMode.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(chatMessages.size, isAiThinking) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size)
        }
    }

    val suggestionChips = remember(language, assistantMode) {
        if (assistantMode == AssistantMode.REMINDER_AGENT) {
            when (language) {
                AppLanguage.TELUGU -> listOf(
                    "రోజూ రాత్రి 8 గంటలకు విటమిన్ డి మందు గుర్తు చేయండి",
                    "రేపు ఉదయం 10 గంటలకు డాక్టర్ రవి తో అపాయింట్‌మెంట్",
                    "అక్టోబర్ 15 న రక్తపోటు పరీక్ష చెకప్",
                    "ప్రతి ఉదయం 7 గంటలకు థైరానార్మ్ 50mcg"
                )
                AppLanguage.HINDI -> listOf(
                    "रोजाना रात 8 बजे विटामिन डी दवाई याद दिलाएं",
                    "कल सुबह 10 बजे डॉ. रवि से अपॉइंटमेंट",
                    "15 अक्टूबर को रक्तचाप चेकअप",
                    "हर सुबह 7 बजे थायरोनॉर्म 50mcg"
                )
                AppLanguage.ENGLISH -> listOf(
                    "Remind me to take Vitamin D every day at 8 PM for 30 days",
                    "I have a doctor appointment with Dr. Ravi tomorrow at 10 AM",
                    "My next blood pressure checkup is on October 15 at 11 AM",
                    "Take Metformin 500mg daily at 8:00 AM"
                )
            }
        } else {
            when (language) {
                AppLanguage.TELUGU -> listOf(
                    "Tip : పాము కాటు వేస్తే ఏమి చేయాలి?",
                    "అతి సమీప ఆసుపత్రి ఏది?",
                    "ప్రభుత్వ ఆసుపత్రులు చూపించు",
                    "24/7 అత్యవసర సేవలు ఎక్కడ ఉన్నాయి?"
                )
                AppLanguage.HINDI -> listOf(
                    "Tip : सांप काटने पर क्या करें?",
                    "सबसे निकटतम अस्पताल कौन सा है?",
                    "सरकारी अस्पताल दिखाएं",
                    "24/7 आपातकालीन सेवा कहां है?"
                )
                AppLanguage.ENGLISH -> listOf(
                    "Tip : What to do if snake bites me",
                    "Where is the nearest hospital?",
                    "Show government hospitals",
                    "Which facility has 24/7 emergency care?"
                )
            }
        }
    }

    Scaffold(
        topBar = {
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HealthTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Personalized Health Ai",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (assistantMode == AssistantMode.REMINDER_AGENT) "⚡ Offline On-Device • Private & Local" else "🌐 Cloud Gemini AI • Smart Healthcare",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HealthTeal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode Switcher Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = assistantMode == AssistantMode.REMINDER_AGENT,
                            onClick = { viewModel.setAssistantMode(AssistantMode.REMINDER_AGENT) },
                            label = { Text("⏰ Remainders", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                if (assistantMode == AssistantMode.REMINDER_AGENT) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("mode_reminder_agent")
                        )

                        FilterChip(
                            selected = assistantMode == AssistantMode.HOSPITAL_LOCATOR,
                            onClick = { viewModel.setAssistantMode(AssistantMode.HOSPITAL_LOCATOR) },
                            label = { Text("🏥 Hospital Guide", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                if (assistantMode == AssistantMode.HOSPITAL_LOCATOR) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("mode_hospital_guide")
                        )
                    }
                }
            }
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
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    // Quick Suggestion Chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(suggestionChips) { chipText ->
                            SuggestionChip(
                                onClick = {
                                    viewModel.sendAiMessage(chipText)
                                },
                                label = {
                                    Text(
                                        text = chipText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.testTag("ai_suggestion_chip")
                            )
                        }
                    }

                    // Input Field & Send Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = if (assistantMode == AssistantMode.REMINDER_AGENT) {
                                        when (language) {
                                            AppLanguage.TELUGU -> "ఉదా: రోజూ రాత్రి 8కి విటమిన్ డి..."
                                            AppLanguage.HINDI -> "उदा: रोज़ाना रात 8 बजे दवाई..."
                                            AppLanguage.ENGLISH -> "e.g. Take Metformin at 8 PM..."
                                        }
                                    } else {
                                        LocalizedStrings.get("search_hint", language)
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HealthTeal,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input")
                        )

                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    val text = inputText
                                    inputText = ""
                                    viewModel.sendAiMessage(text)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (inputText.isNotBlank()) HealthTeal else MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("ai_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Safety Disclaimer at chat start
            item {
                SafetyDisclaimerBanner(language = language)
            }

            // Message Bubbles
            items(chatMessages, key = { it.id }) { msg ->
                val isUser = msg.sender == MessageSender.USER
                val isSystem = msg.sender == MessageSender.SYSTEM

                if (isSystem) {
                    // System Notification Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = HealthTealContainer,
                        border = BorderStroke(1.dp, HealthTeal.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = HealthTeal,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            if (!isUser) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(HealthTealContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = HealthTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) HealthTeal else MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )

                                    // Structured AI Confirmation Card
                                    if (msg.proposal != null && msg.proposal.needsConfirmation) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        StructuredProposalCard(
                                            proposal = msg.proposal,
                                            language = language,
                                            onConfirm = { viewModel.confirmPendingProposal(msg.proposal) },
                                            onDismiss = { viewModel.dismissPendingProposal() }
                                        )
                                    }

                                    // Attached Hospital Suggestion Chips if any
                                    if (msg.suggestedHospitals.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        msg.suggestedHospitals.forEach { h ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { onNavigateToDetails(h) },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = h.name,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = "${h.formattedDistance} • ${h.type}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = HealthTeal
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onNavigateToRoute(h) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Navigation,
                                                            contentDescription = "Navigate",
                                                            tint = HealthTeal
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI Thinking Indicator
            if (isAiThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = HealthTeal
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "AarogyaSathi AI ఆలోచిస్తోంది..."
                                AppLanguage.HINDI -> "AarogyaSathi AI सोच रहा है..."
                                AppLanguage.ENGLISH -> "AarogyaSathi AI is processing..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StructuredProposalCard(
    proposal: StructuredAIOutput,
    language: AppLanguage,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("structured_proposal_card"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, HealthTeal.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = HealthTealContainer
                ) {
                    Text(
                        text = when (proposal.intent) {
                            IntentType.CREATE_MEDICATION -> "💊 Medication Schedule"
                            IntentType.CREATE_APPOINTMENT -> "👨‍⚕️ Doctor Appointment"
                            IntentType.CREATE_CHECKUP -> "🩺 Health Checkup"
                            else -> "🔔 Healthcare Reminder"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthTeal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Requires Confirmation",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details based on intent
            when (proposal.intent) {
                IntentType.CREATE_MEDICATION -> {
                    Text(
                        text = "Medicine: ${proposal.medicineName ?: "Medicine"} (${proposal.dosage ?: "1 dose"})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "⏰ Time: ${proposal.time} • Frequency: ${proposal.frequency ?: "DAILY"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "📅 Duration: ${proposal.startDate} to ${proposal.endDate} (${proposal.durationDays ?: 30} days)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IntentType.CREATE_APPOINTMENT -> {
                    Text(
                        text = "Doctor: ${proposal.doctorName ?: "Doctor"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!proposal.hospitalName.isNullOrBlank()) {
                        Text(
                            text = "🏥 Location: ${proposal.hospitalName}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "📅 Date & Time: ${proposal.appointmentDate} at ${proposal.appointmentTime}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "🚗 Suggested departure alert: 45 min prior",
                        style = MaterialTheme.typography.bodySmall,
                        color = HealthTeal
                    )
                }
                IntentType.CREATE_CHECKUP -> {
                    Text(
                        text = "Checkup: ${proposal.checkupType ?: "General Checkup"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "📅 Date & Time: ${proposal.checkupDate} at ${proposal.checkupTime}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "🔔 Multi-lead alerts: 30d, 7d, 1d, 1h prior",
                        style = MaterialTheme.typography.bodySmall,
                        color = HealthTeal
                    )
                }
                else -> {}
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Confirm and Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).testTag("proposal_dismiss_btn"),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    Text("Dismiss", style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1.5f).testTag("proposal_confirm_btn"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Confirm & Set", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
