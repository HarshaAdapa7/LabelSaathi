package com.example.ui.firstaid

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.data.repository.FirstAidRepository
import com.example.ui.AppViewModel
import com.example.ui.components.PreloadedYouTubePlayer
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstAidScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    onNavigateToHospital: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FirstAidCategory.ALL) }
    var selectedVideo by remember { mutableStateOf(FirstAidRepository.firstAidVideos.first()) }
    var expandedTopicId by remember { mutableStateOf<String?>(FirstAidRepository.firstAidTopics.first().id) }

    val filteredTopics = remember(searchQuery, selectedCategory, language) {
        val base = if (selectedCategory == FirstAidCategory.ALL) {
            FirstAidRepository.firstAidTopics
        } else {
            FirstAidRepository.firstAidTopics.filter { it.category == selectedCategory }
        }

        if (searchQuery.isBlank()) {
            base
        } else {
            val q = searchQuery.trim().lowercase()
            base.filter { topic ->
                val title = topic.titles[language]?.lowercase() ?: ""
                val sub = topic.subtitles[language]?.lowercase() ?: ""
                val overview = topic.overview[language]?.lowercase() ?: ""
                title.contains(q) || sub.contains(q) || overview.contains(q) || topic.id.contains(q)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "సమగ్ర ప్రథమ చికిత్స మార్గదర్శి"
                                AppLanguage.HINDI -> "संपूर्ण प्राथमिक उपचार गाइड"
                                AppLanguage.ENGLISH -> "Comprehensive First Aid Guide"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "వీడియో పాఠాలు & అత్యవసర సూచనలు"
                                AppLanguage.HINDI -> "वीडियो पाठ और जीवन रक्षक निर्देश"
                                AppLanguage.ENGLISH -> "Video masterclasses & emergency protocols"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("first_aid_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Quick Call 108 Emergency in Top Bar
                    FilledTonalButton(
                        onClick = { viewModel.callAmbulance() },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = HealthEmergency.copy(alpha = 0.15f),
                            contentColor = HealthEmergency
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("first_aid_top_call_108")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("108", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TOP PRELOADED YOUTUBE VIDEO SECTION
            item {
                PreloadedYouTubePlayer(
                    videos = FirstAidRepository.firstAidVideos,
                    selectedVideo = selectedVideo,
                    onSelectVideo = { selectedVideo = it },
                    language = language,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 2. SEARCH BAR
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("first_aid_search_input"),
                    placeholder = {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "లక్షణం, వ్యాధి లేదా గాయం వెతకండి (CPR, పాము కాటు...)"
                                AppLanguage.HINDI -> "लक्षण, आपात स्थिति या चोट खोजें (CPR, सांप, जलना...)"
                                AppLanguage.ENGLISH -> "Search emergency, symptom, or procedure..."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = HealthTeal)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HealthTeal,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }

            // 3. CATEGORY CHIPS
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FirstAidCategory.values().forEach { category ->
                        val isSelected = selectedCategory == category
                        val catLabel = when (language) {
                            AppLanguage.TELUGU -> category.displayNameTe
                            AppLanguage.HINDI -> category.displayNameHi
                            AppLanguage.ENGLISH -> category.displayNameEn
                        }

                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(catLabel, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HealthTeal,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("cat_chip_${category.name}")
                        )
                    }
                }
            }

            // 4. TOPIC COUNT & HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "ప్రథమ చికిత్స మార్గదర్శకాలు (${filteredTopics.size})"
                            AppLanguage.HINDI -> "प्राथमिक चिकित्सा निर्देश (${filteredTopics.size})"
                            AppLanguage.ENGLISH -> "First Aid Protocols (${filteredTopics.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "వివరాల కోసం తాకండి"
                            AppLanguage.HINDI -> "विवरण देखने के लिए टैप करें"
                            AppLanguage.ENGLISH -> "Tap card to expand"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 5. DETAILED TOPIC CARDS
            if (filteredTopics.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "ఎటువంటి ప్రథమ చికిత్స మార్గదర్శకాలు కనుగొనబడలేదు"
                                    AppLanguage.HINDI -> "कोई प्राथमिक चिकित्सा निर्देश नहीं मिला"
                                    AppLanguage.ENGLISH -> "No First Aid topics matched your query"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                items(filteredTopics, key = { it.id }) { topic ->
                    val isExpanded = expandedTopicId == topic.id
                    FirstAidTopicDetailCard(
                        topic = topic,
                        isExpanded = isExpanded,
                        language = language,
                        onToggleExpand = {
                            expandedTopicId = if (isExpanded) null else topic.id
                        },
                        onPlayVideo = { videoId ->
                            val foundVideo = FirstAidRepository.firstAidVideos.firstOrNull { it.youtubeVideoId == videoId }
                            if (foundVideo != null) {
                                selectedVideo = foundVideo
                                coroutineScope.launch {
                                    listState.animateScrollToItem(0)
                                }
                            } else {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                                context.startActivity(intent)
                            }
                        },
                        onCall108 = { viewModel.callAmbulance() }
                    )
                }
            }

            // 6. EMERGENCY FOOTER BANNER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HealthEmergency.copy(alpha = 0.08f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthEmergency.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = HealthEmergency
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.TELUGU -> "వైద్య నిరాకరణ & అత్యవసర హెచ్చరిక"
                                    AppLanguage.HINDI -> "चिकित्सा अस्वीकरण और आपातकालीन सूचना"
                                    AppLanguage.ENGLISH -> "Medical Disclaimer & Urgent Help"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = HealthEmergency
                            )
                        }

                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "ఈ ప్రథమ చికిత్స సూచనలు అత్యవసర సమయంలో ప్రాథమిక రక్షణ కొరకు మాత్రమే. తీవ్రమైన పరిస్థితులలో వెంటనే 108 కి కాల్ చేసి నిపుణులైన వైద్యుల వద్దకు చేర్చండి."
                                AppLanguage.HINDI -> "यह प्राथमिक उपचार केवल आपातकालीन स्थिति में तुरंत राहत के लिए है। गंभीर स्थिति में तुरंत 108 पर कॉल करें और अस्पताल पहुंचें।"
                                AppLanguage.ENGLISH -> "First aid protocols provided here are for immediate bystander stabilization only and do not replace formal hospital care. In life-threatening emergencies, call 108 immediately."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FirstAidTopicDetailCard(
    topic: FirstAidTopic,
    isExpanded: Boolean,
    language: AppLanguage,
    onToggleExpand: () -> Unit,
    onPlayVideo: (String) -> Unit,
    onCall108: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (topic.priority) {
        FirstAidPriority.CRITICAL -> HealthEmergency
        FirstAidPriority.HIGH -> Color(0xFFF57C00)
        FirstAidPriority.MODERATE -> HealthTeal
    }

    val priorityLabel = when (topic.priority) {
        FirstAidPriority.CRITICAL -> when (language) {
            AppLanguage.TELUGU -> "అత్యంత కీలకమైనది"
            AppLanguage.HINDI -> "अति आवश्यक (Critical)"
            AppLanguage.ENGLISH -> "CRITICAL"
        }
        FirstAidPriority.HIGH -> when (language) {
            AppLanguage.TELUGU -> "ముఖ్యమైనది"
            AppLanguage.HINDI -> "महत्वपूर्ण (High)"
            AppLanguage.ENGLISH -> "HIGH"
        }
        FirstAidPriority.MODERATE -> when (language) {
            AppLanguage.TELUGU -> "సాధారణం"
            AppLanguage.HINDI -> "सामान्य (Moderate)"
            AppLanguage.ENGLISH -> "MODERATE"
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("first_aid_card_${topic.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.5.dp),
        border = if (isExpanded) androidx.compose.foundation.BorderStroke(1.5.dp, priorityColor) else null
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(priorityColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (topic.id) {
                                "cpr" -> Icons.Default.Favorite
                                "choking" -> Icons.Default.Air
                                "bleeding" -> Icons.Default.Bloodtype
                                "burns" -> Icons.Default.LocalFireDepartment
                                "snake_bite" -> Icons.Default.PestControl
                                "heart_attack" -> Icons.Default.MonitorHeart
                                "stroke_fast" -> Icons.Default.Psychology
                                "seizures" -> Icons.Default.Bolt
                                "fractures" -> Icons.Default.Healing
                                "heat_stroke" -> Icons.Default.WbSunny
                                "nosebleed" -> Icons.Default.Face
                                "poisoning" -> Icons.Default.Warning
                                else -> Icons.Default.MedicalServices
                            },
                            contentDescription = null,
                            tint = priorityColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(priorityColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = priorityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = priorityColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = topic.titles[language] ?: topic.titles[AppLanguage.ENGLISH] ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = topic.subtitles[language] ?: topic.subtitles[AppLanguage.ENGLISH] ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (isExpanded) 3 else 1
                        )
                    }
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // EXPANDED DETAILS ACCORDION
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Overview
                    Text(
                        text = topic.overview[language] ?: topic.overview[AppLanguage.ENGLISH] ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )

                    // Video Tutorial Quick Play Button
                    OutlinedButton(
                        onClick = { onPlayVideo(topic.youtubeVideoId) },
                        modifier = Modifier.fillMaxWidth().testTag("play_video_${topic.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HealthTeal.copy(alpha = 0.08f),
                            contentColor = HealthTeal
                        )
                    ) {
                        Icon(imageVector = Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "ఈ ప్రథమ చికిత్స వీడియో చూడండి"
                                AppLanguage.HINDI -> "यह फर्स्ट एड वीडियो देखें"
                                AppLanguage.ENGLISH -> "Watch Video Lesson at Top"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Warning Signs & Symptoms
                    val symptoms = topic.symptoms[language] ?: topic.symptoms[AppLanguage.ENGLISH] ?: emptyList()
                    if (symptoms.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = priorityColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "ముఖ్య లక్షణాలు (గమనించవలసినవి):"
                                            AppLanguage.HINDI -> "प्रमुख लक्षण (संकेत):"
                                            AppLanguage.ENGLISH -> "Signs & Symptoms:"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                symptoms.forEach { sym ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text("• ", color = priorityColor, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = sym,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Step-by-Step Action Guide
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "దశలవారీగా చేయవలసిన చర్యలు:"
                                AppLanguage.HINDI -> "चरणबद्ध प्राथमिक उपचार (Steps):"
                                AppLanguage.ENGLISH -> "Step-by-Step Action Plan:"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        topic.steps.forEach { step ->
                            StepItemView(step = step, language = language, priorityColor = priorityColor)
                        }
                    }

                    // DO's and DON'Ts Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // DO's
                        val dosList = topic.dos[language] ?: topic.dos[AppLanguage.ENGLISH] ?: emptyList()
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = HealthTeal.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = HealthTeal, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "చేయవలసినవి (DO)"
                                            AppLanguage.HINDI -> "क्या करें (DO)"
                                            AppLanguage.ENGLISH -> "DO's"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthTeal
                                    )
                                }
                                dosList.forEach { item ->
                                    Text("✓ $item", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                                }
                            }
                        }

                        // DONT's
                        val dontsList = topic.donts[language] ?: topic.donts[AppLanguage.ENGLISH] ?: emptyList()
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = HealthEmergency.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Cancel, contentDescription = null, tint = HealthEmergency, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.TELUGU -> "చేయకూడనివి (DON'T)"
                                            AppLanguage.HINDI -> "क्या न करें (DON'T)"
                                            AppLanguage.ENGLISH -> "DON'Ts"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthEmergency
                                    )
                                }
                                dontsList.forEach { item ->
                                    Text("✗ $item", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                                }
                            }
                        }
                    }

                    // Emergency 108 Button inside card
                    Button(
                        onClick = onCall108,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthEmergency,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.PhoneInTalk, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.TELUGU -> "108 అంబులెన్స్‌కు కాల్ చేయండి"
                                AppLanguage.HINDI -> "108 एम्बुलेंस को कॉल करें"
                                AppLanguage.ENGLISH -> "Call 108 Ambulance Now"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepItemView(
    step: FirstAidStep,
    language: AppLanguage,
    priorityColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(priorityColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${step.stepNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title[language] ?: step.title[AppLanguage.ENGLISH] ?: "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = step.instruction[language] ?: step.instruction[AppLanguage.ENGLISH] ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            step.caution?.get(language)?.let { cautionText ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⚠️ $cautionText",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD32F2F),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
