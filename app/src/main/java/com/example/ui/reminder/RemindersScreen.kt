package com.example.ui.reminder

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
import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderHistoryEntity
import com.example.data.entity.ReminderStatus
import com.example.data.model.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.components.TodayReminderItemRow
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val allReminders by viewModel.allReminders.collectAsState()
    val history by viewModel.reminderHistory.collectAsState()

    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, MEDICATION, APPOINTMENT, CHECKUP, HISTORY

    val filteredReminders = remember(allReminders, selectedFilter) {
        when (selectedFilter) {
            "MEDICATION" -> allReminders.filter { it.itemType == "MEDICATION" }
            "APPOINTMENT" -> allReminders.filter { it.itemType == "APPOINTMENT" }
            "CHECKUP" -> allReminders.filter { it.itemType == "CHECKUP" }
            else -> allReminders
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "రిమైండర్ టైమ్‌లైన్"
                            AppLanguage.HINDI -> "रिमाइंडर टाइमलाइन"
                            AppLanguage.ENGLISH -> "Reminders & Alarms"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        "ALL" to "All Reminders",
                        "MEDICATION" to "💊 Medication",
                        "APPOINTMENT" to "👨‍⚕️ Appointments",
                        "CHECKUP" to "🩺 Checkups",
                        "HISTORY" to "📜 History Log"
                    )
                    items(filters) { (key, label) ->
                        FilterChip(
                            selected = selectedFilter == key,
                            onClick = { selectedFilter = key },
                            label = { Text(label, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }
            }

            if (selectedFilter == "HISTORY") {
                if (history.isEmpty()) {
                    item {
                        EmptyStateCard("No history logs available yet.")
                    }
                } else {
                    items(history, key = { it.id }) { h ->
                        HistoryLogCard(h)
                    }
                }
            } else {
                if (filteredReminders.isEmpty()) {
                    item {
                        EmptyStateCard(
                            when (language) {
                                AppLanguage.TELUGU -> "రిమైండర్‌లు లేవు"
                                AppLanguage.HINDI -> "कोई रिमाइंडर नहीं है"
                                AppLanguage.ENGLISH -> "No reminders found for this filter."
                            }
                        )
                    }
                } else {
                    items(filteredReminders, key = { it.id }) { reminder ->
                        TodayReminderItemRow(
                            reminder = reminder,
                            language = language,
                            onDone = { viewModel.markReminderCompleted(reminder.id) },
                            onSnooze = { minutes -> viewModel.snoozeReminder(reminder.id, minutes) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryLogCard(history: ReminderHistoryEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = history.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val timeStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(history.actionTimestamp))
                Text(
                    text = "$timeStr • Action: ${history.actionTaken}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HealthTeal
                )
                if (history.notes.isNotBlank()) {
                    Text(
                        text = history.notes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when {
                    history.actionTaken.startsWith("COMPLETED") -> HealthTealContainer
                    history.actionTaken.startsWith("SNOOZED") -> Color(0xFFFEF3C7)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = history.actionTaken,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        history.actionTaken.startsWith("COMPLETED") -> HealthTeal
                        history.actionTaken.startsWith("SNOOZED") -> Color(0xFFD97706)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
