package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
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
import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderStatus
import com.example.data.model.AppLanguage
import com.example.ui.theme.*

@Composable
fun TodayTasksSection(
    todayReminders: List<ReminderEntity>,
    language: AppLanguage,
    onMarkDone: (Long) -> Unit,
    onSnooze: (Long, Int) -> Unit,
    onAddMedicine: () -> Unit,
    onAddAppointment: () -> Unit,
    onAddCheckup: () -> Unit,
    onAskAssistant: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("today_tasks_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Todo's
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(HealthTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.EventNote,
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Todo's",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "${todayReminders.count { it.status == "COMPLETED" }}/${todayReminders.size} పూర్తయ్యాయి"
                                AppLanguage.HINDI -> "${todayReminders.count { it.status == "COMPLETED" }}/${todayReminders.size} पूरे हुए"
                                AppLanguage.ENGLISH -> "${todayReminders.count { it.status == "COMPLETED" }}/${todayReminders.size} completed"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = HealthTeal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Reminder Items List
            if (todayReminders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ఈరోజు షెడ్యూల్ చేయబడిన పనులు లేవు. కింద ఉన్న బటన్‌లతో జోడించండి."
                            AppLanguage.HINDI -> "आज कोई कार्य निर्धारित नहीं है। नीचे दिए गए बटनों से जोड़ें।"
                            AppLanguage.ENGLISH -> "No tasks scheduled for today. Add one below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    todayReminders.forEach { reminder ->
                        TodayReminderItemRow(
                            reminder = reminder,
                            language = language,
                            onDone = { onMarkDone(reminder.id) },
                            onSnooze = { minutes -> onSnooze(reminder.id, minutes) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: One by one vertically, Green bg and White text
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddMedicine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("home_add_medicine_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthTeal,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Medication,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "+ మందు"
                            AppLanguage.HINDI -> "+ दवाई"
                            AppLanguage.ENGLISH -> "+ Medicine"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onAddAppointment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("home_add_appointment_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthTeal,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "+ అపాయింట్‌మెంట్"
                            AppLanguage.HINDI -> "+ अपॉइंटमेंट"
                            AppLanguage.ENGLISH -> "+ Appointment"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onAddCheckup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("home_add_checkup_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthTeal,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "+ చెకప్"
                            AppLanguage.HINDI -> "+ चेकअप"
                            AppLanguage.ENGLISH -> "+ Checkup"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun TodayReminderItemRow(
    reminder: ReminderEntity,
    language: AppLanguage,
    onDone: () -> Unit,
    onSnooze: (Int) -> Unit
) {
    val isCompleted = reminder.status == ReminderStatus.COMPLETED.name
    val isSnoozed = reminder.status == ReminderStatus.SNOOZED.name

    var showSnoozeMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isCompleted) MaterialTheme.colorScheme.outlineVariant else HealthTeal.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Type Icon
                val icon = when (reminder.itemType) {
                    "MEDICATION" -> Icons.Default.Medication
                    "APPOINTMENT" -> Icons.Default.Person
                    "CHECKUP" -> Icons.Default.HealthAndSafety
                    else -> Icons.Default.Notifications
                }
                val iconColor = if (isCompleted) Color.Gray else HealthTeal

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) Color.LightGray.copy(alpha = 0.3f) else HealthTealContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = reminder.timeString.ifBlank { "Scheduled" },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) Color.Gray else HealthTeal
                        )
                        if (isSnoozed) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "Snoozed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD97706),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface
                    )
                    if (reminder.description.isNotBlank()) {
                        Text(
                            text = reminder.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            // Actions: Done and Snooze
            if (!isCompleted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDone,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("task_done_btn_${reminder.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircleOutline,
                            contentDescription = "Done",
                            tint = HealthTeal
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showSnoozeMenu = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("task_snooze_btn_${reminder.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Snooze,
                                contentDescription = "Snooze",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showSnoozeMenu,
                            onDismissRequest = { showSnoozeMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Snooze 10 min") },
                                onClick = {
                                    onSnooze(10)
                                    showSnoozeMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Snooze 30 min") },
                                onClick = {
                                    onSnooze(30)
                                    showSnoozeMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Snooze 1 hour") },
                                onClick = {
                                    onSnooze(60)
                                    showSnoozeMenu = false
                                }
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = HealthTeal,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}
