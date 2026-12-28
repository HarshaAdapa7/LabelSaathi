package com.example.ui.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.AppViewModel
import com.example.ui.components.LocalizedStrings
import com.example.ui.theme.*

enum class ReportSection {
    SCANNED_DOCS,
    CLINICAL_TIMELINE,
    RAW_JSON
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsState()
    val consolidatedRecord by viewModel.consolidatedReport.collectAsState()
    val rawJsonReport by viewModel.rawJsonReport.collectAsState()
    val isSyncing by viewModel.isReportSyncing.collectAsState()
    val syncStatus by viewModel.reportSyncStatus.collectAsState()

    var activeSection by remember { mutableStateOf(ReportSection.SCANNED_DOCS) }
    var selectedDocForDetail by remember { mutableStateOf<ScannedMedicalDoc?>(null) }
    var showSupabaseConfigDialog by remember { mutableStateOf(false) }
    var showJsonModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = LocalizedStrings.get("your_reports", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Supabase & Local Mobile Offline Vault",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("reports_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.syncMedicalReports() },
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("sync_supabase_btn")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = HealthTeal
                            )
                        } else {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Sync Supabase",
                                tint = HealthTeal
                            )
                        }
                    }

                    IconButton(
                        onClick = { showSupabaseConfigDialog = true },
                        modifier = Modifier.testTag("supabase_config_btn")
                    ) {
                        Icon(
                            Icons.Outlined.Dns,
                            contentDescription = "Supabase Config",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {

            // 1. Sync Status & Offline Cache Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (syncStatus.contains("Offline") || syncStatus.contains("Local"))
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                else HealthTealContainer.copy(alpha = 0.5f),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (syncStatus.contains("Offline") || syncStatus.contains("Local"))
                                Icons.Default.FolderZip
                            else Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = if (syncStatus.contains("Offline") || syncStatus.contains("Local"))
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else HealthTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = syncStatus,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Last updated: ${consolidatedRecord?.lastSyncTimestamp ?: "Just now"}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    TextButton(
                        onClick = { viewModel.syncMedicalReports() },
                        enabled = !isSyncing,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = if (isSyncing) "Syncing..." else "Sync Now",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HealthTeal
                        )
                    }
                }
            }

            // 2. AI Quick Action Toolbar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("ai_reports_action_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HealthTealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = HealthTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "AI Medical JSON Context",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Auto-aggregates Alarms + Consultations + Scans",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HealthTeal.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "JSON Ready",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthTeal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.askAiAboutReports(
                                    "Analyze my scanned medical documents, consulted doctor history, and current medications. Provide a clear summary and health advice."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(40.dp)
                                .testTag("ask_ai_reports_btn")
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ask AI Assistant", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Medical Reports JSON", rawJsonReport)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "AI Medical JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("copy_json_btn")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy JSON", fontSize = 12.sp)
                        }

                        IconButton(
                            onClick = { showJsonModal = true },
                            modifier = Modifier
                                .size(40.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                .testTag("view_raw_json_btn")
                        ) {
                            Icon(Icons.Default.Code, contentDescription = "View JSON", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // 3. Tab Filter Row (Scanned Documents vs Clinical Timeline vs Diagnoses)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeSection == ReportSection.SCANNED_DOCS,
                    onClick = { activeSection = ReportSection.SCANNED_DOCS },
                    label = { Text("Scanned Scans (${consolidatedRecord?.scannedMedicalReports?.size ?: 4})", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HealthTeal,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_scanned_docs")
                )

                FilterChip(
                    selected = activeSection == ReportSection.CLINICAL_TIMELINE,
                    onClick = { activeSection = ReportSection.CLINICAL_TIMELINE },
                    label = { Text("Alarms & Consults", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HealthTeal,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_clinical_timeline")
                )

                FilterChip(
                    selected = activeSection == ReportSection.RAW_JSON,
                    onClick = { activeSection = ReportSection.RAW_JSON },
                    label = { Text("JSON Record", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.DataObject, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HealthTeal,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_raw_json")
                )
            }

            // 4. Content List
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when (activeSection) {
                    ReportSection.SCANNED_DOCS -> {
                        val docs = consolidatedRecord?.scannedMedicalReports ?: emptyList()
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(docs, key = { it.id }) { doc ->
                                ScannedDocCard(
                                    doc = doc,
                                    onViewDetail = { selectedDocForDetail = doc }
                                )
                            }
                        }
                    }

                    ReportSection.CLINICAL_TIMELINE -> {
                        val meds = consolidatedRecord?.activeMedicationsAndAlarms ?: emptyList()
                        val appts = consolidatedRecord?.consultedDoctorVisits ?: emptyList()
                        val conditions = consolidatedRecord?.primaryDiagnosedConditions ?: emptyList()

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Primary Conditions Summary Card
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = HealthTeal)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Tracked Diagnoses & Conditions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            conditions.forEach { cond ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = HealthTealContainer.copy(alpha = 0.5f)
                                                ) {
                                                    Text(
                                                        text = cond,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = HealthTeal
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Active Medication Alarms Section
                            item {
                                Text(
                                    text = "Active Medication Alarms & Dosages (${meds.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            items(meds) { med ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(HealthTealContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Medication, contentDescription = null, tint = HealthTeal, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = med.medicineName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(text = "${med.dosage} • ${med.frequency}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(text = "Treating: ${med.diseaseOrCondition}", fontSize = 11.sp, color = HealthTeal, fontWeight = FontWeight.Medium)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (med.isActiveReminder) HealthTealContainer else MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = if (med.isActiveReminder) "Alarm ON" else "Inactive",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (med.isActiveReminder) HealthTeal else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Consulted Doctor Appointments Section
                            item {
                                Text(
                                    text = "Consulted Doctor Appointments (${appts.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }

                            items(appts) { appt ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = appt.doctorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(text = appt.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(text = "${appt.specialization} • ${appt.hospitalName}", fontSize = 12.sp, color = HealthNavy)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Consulted For: ${appt.diseaseOrReasonConsulted}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        if (appt.doctorNotes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(text = "Clinical Notes: ${appt.doctorNotes}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ReportSection.RAW_JSON -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = rawJsonReport,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Document Detail Modal ---
    selectedDocForDetail?.let { doc ->
        AlertDialog(
            onDismissRequest = { selectedDocForDetail = null },
            title = {
                Column {
                    Text(text = doc.documentTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "${doc.hospitalOrLabName} • ${doc.extractionDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HealthTealContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = "Clinical Diagnosis", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HealthTeal)
                            Text(text = doc.clinicalDiagnosis, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Text(text = "Extracted Lab Findings (${doc.findings.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    doc.findings.forEach { finding ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = finding.testOrMetricName, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(text = "Normal: ${finding.normalReferenceRange}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (finding.status == "NORMAL") HealthTealContainer else Color(0xFFFFE0B2)
                            ) {
                                Text(
                                    text = "${finding.measuredValue} (${finding.status})",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (finding.status == "NORMAL") HealthTeal else Color(0xFFE65100)
                                )
                            }
                        }
                    }

                    if (doc.doctorAdvice.isNotBlank()) {
                        Text(text = "Doctor Advice: ${doc.doctorAdvice}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Text(text = "OCR Confidence: ${doc.ocrConfidencePercent}%", fontSize = 10.sp, color = HealthTeal, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.askAiAboutReports("Explain this report in simple terms: ${doc.documentTitle}. Diagnosis: ${doc.clinicalDiagnosis}")
                        selectedDocForDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ask AI About Report", fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDocForDetail = null }) {
                    Text("Close")
                }
            }
        )
    }

    // --- Supabase Config Dialog ---
    if (showSupabaseConfigDialog) {
        var urlInput by remember { mutableStateOf(viewModel.getSavedSupabaseUrl()) }
        var anonKeyInput by remember { mutableStateOf(viewModel.getSavedSupabaseAnonKey()) }
        AlertDialog(
            onDismissRequest = { showSupabaseConfigDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Dns, contentDescription = null, tint = HealthTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Supabase Sync Configuration", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Enter your Supabase Project URL and public anon/publishable key to sync medical reports, medications, and appointments:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Supabase Project URL") },
                        placeholder = { Text("https://your-project.supabase.co") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = anonKeyInput,
                        onValueChange = { anonKeyInput = it },
                        label = { Text("Supabase Anon Key") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "🔒 Offline Fallback Protection Active",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = HealthTeal
                            )
                            Text(
                                text = "When offline or unconfigured, AarogyaSathi caches and serves records locally from /medical_reports/patient_health_records.json.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.syncMedicalReports(urlInput, anonKeyInput)
                        showSupabaseConfigDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal)
                ) {
                    Text("Save & Sync", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupabaseConfigDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- Full JSON Modal ---
    if (showJsonModal) {
        AlertDialog(
            onDismissRequest = { showJsonModal = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Consolidated Patient JSON", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Medical Reports JSON", rawJsonReport)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied JSON!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = HealthTeal)
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = rawJsonReport,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showJsonModal = false }) {
                    Text("Close", color = HealthTeal, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun ScannedDocCard(
    doc: ScannedMedicalDoc,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetail() }
            .testTag("scanned_doc_card_${doc.id}"),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HealthTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (doc.category) {
                                "RADIOLOGY_SCAN" -> Icons.Default.MedicalInformation
                                "DISCHARGE_SUMMARY" -> Icons.Default.Favorite
                                else -> Icons.Default.Science
                            },
                            contentDescription = null,
                            tint = HealthTeal,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = doc.documentTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${doc.hospitalOrLabName} • ${doc.extractionDate}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HealthTeal.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "${doc.ocrConfidencePercent.toInt()}% OCR",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clinical Diagnosis
            Text(
                text = "Diagnosis: ${doc.clinicalDiagnosis}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Extracted metrics pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                doc.findings.take(3).forEach { finding ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (finding.status == "NORMAL")
                            MaterialTheme.colorScheme.surfaceVariant
                        else Color(0xFFFFE0B2)
                    ) {
                        Text(
                            text = "${finding.testOrMetricName}: ${finding.measuredValue}",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (finding.status == "NORMAL")
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else Color(0xFFE65100)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doctor: ${doc.prescribingDoctor}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "View Details →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthTeal
                )
            }
        }
    }
}
