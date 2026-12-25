package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ImageIssue
import com.example.domain.model.LabelCategory
import com.example.domain.model.LabelSection
import com.example.domain.model.LabelSectionType
import com.example.domain.model.ModelPackInfo
import com.example.domain.model.ModelPackState
import com.example.domain.model.SupportedLanguage
import com.example.domain.model.TargetLanguage
import com.example.ui.components.LowConfidenceBanner
import com.example.ui.components.SafetyDisclaimerCard
import com.example.ui.components.TargetLanguageToggle
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.OnCautionAmberContainer
import com.example.ui.viewmodel.ActiveScanResultState
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    resultState: ActiveScanResultState,
    strings: AppStrings,
    speechRate: Float,
    isSpeaking: Boolean,
    isTranslating: Boolean,
    modelPacks: List<ModelPackInfo>,
    onBack: () -> Unit,
    onScanAnother: () -> Unit,
    onRetranslate: (TargetLanguage) -> Unit,
    onToggleSpeakAll: () -> Unit,
    onSpeakSection: (String, SupportedLanguage) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onToggleBookmark: () -> Unit,
    onUpdateCategory: (LabelCategory) -> Unit,
    onDownloadMissingModels: () -> Unit,
    onInstallTtsVoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val record = resultState.record
    val targetLang = SupportedLanguage.fromCode(record.targetLanguageCode)
    val sourceLang = SupportedLanguage.fromCode(record.detectedLanguageCode)

    BackHandler(onBack = onBack)

    val anyMissingDownloading = resultState.missingModels.any { lang ->
        modelPacks.firstOrNull { it.language == lang }?.state == ModelPackState.DOWNLOADING
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("result_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = "${sourceLang.nativeName} → ${targetLang.nativeName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("result_bookmark_button"),
            ) {
                Icon(
                    imageVector = if (record.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark_scan),
                    tint = if (record.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = {
                    val shareBody = buildString {
                        append(record.title).append("\n\n")
                        if (record.translatedText.isNotBlank()) {
                            append(record.translatedText).append("\n\n---\n")
                        }
                        append(record.originalText).append("\n\n")
                        append(strings.medicalDisclaimerBody)
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, strings.shareBtn))
                    }
                },
                modifier = Modifier.testTag("result_share_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.cd_share_translation),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Scrollable Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Target Language Switcher & Category Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TargetLanguageToggle(
                            selected = TargetLanguage.fromCode(record.targetLanguageCode),
                            onSelect = onRetranslate,
                        )
                        if (isTranslating) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LabelCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = record.category == category,
                                    onClick = { onUpdateCategory(category) },
                                    label = { Text(strings.categoryLabel(category)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    modifier = Modifier.testTag("category_chip_${category.id}"),
                                )
                            }
                        }
                    }
                }

                // Confidence + Latency strip
                item {
                    val confidencePct = (record.averageConfidence * 100).roundToInt().coerceIn(0, 100)
                    val confidenceColor = when {
                        confidencePct >= 80 -> MaterialTheme.colorScheme.tertiary
                        confidencePct >= 65 -> CautionAmber
                        else -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.confidenceLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = buildString {
                                        append("$confidencePct%")
                                        if (resultState.ocrLatencyMs > 0) {
                                            append(" • OCR ${resultState.ocrLatencyMs} ms")
                                        }
                                        if (resultState.translationLatencyMs > 0) {
                                            append(" • TR ${resultState.translationLatencyMs} ms")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = confidenceColor,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { record.averageConfidence.coerceIn(0f, 1f) },
                                color = confidenceColor,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                            )
                        }
                    }
                }

                // Low confidence or image quality caution
                if (record.isLowConfidence) {
                    item {
                        LowConfidenceBanner(message = strings.lowConfidenceWarning)
                    }
                }

                resultState.qualityReport?.issues?.firstOrNull()?.let { issue ->
                    item {
                        val hint = when (issue) {
                            ImageIssue.LOW_LIGHT -> strings.lowLightHint
                            ImageIssue.HIGH_GLARE -> strings.glareHint
                            ImageIssue.BLURRY -> strings.blurryHint
                        }
                        LowConfidenceBanner(message = hint)
                    }
                }

                if (resultState.containsTeluguSourceText) {
                    item {
                        LowConfidenceBanner(message = strings.teluguOcrNotice)
                    }
                }

                // Missing offline translation model prompt
                if (resultState.missingModels.isNotEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = strings.missingModelTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = "${strings.missingModelBody}\n(${
                                        resultState.missingModels.joinToString(", ") {
                                            "${it.displayName} ${it.nativeName}"
                                        }
                                    })",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Button(
                                    onClick = onDownloadMissingModels,
                                    enabled = !anyMissingDownloading,
                                    modifier = Modifier.testTag("download_missing_models_button"),
                                ) {
                                    if (anyMissingDownloading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(strings.downloading)
                                    } else {
                                        Icon(Icons.Outlined.Download, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(strings.downloadNow)
                                    }
                                }
                            }
                        }
                    }
                }

                // TTS Voice Pack missing prompt
                if (resultState.voiceMissingForTarget) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = CautionAmberContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = CautionAmber,
                                )
                                Text(
                                    text = strings.ttsMissingWarning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCautionAmberContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = onInstallTtsVoice,
                                    modifier = Modifier.testTag("install_tts_voice_button"),
                                ) {
                                    Text(strings.installVoiceData)
                                }
                            }
                        }
                    }
                }

                // Error note if translation hit unexpected exception
                resultState.errorNote?.let { note ->
                    item {
                        LowConfidenceBanner(message = note)
                    }
                }

                // Organized bilingual sections
                items(
                    items = record.sections,
                    key = { "${it.type.id}_${it.originalText.hashCode()}" },
                ) { section ->
                    LabelSectionCard(
                        section = section,
                        strings = strings,
                        sourceLanguage = sourceLang,
                        targetLanguage = targetLang,
                        onSpeakSection = {
                            val textToSpeak = section.translatedText.ifBlank { section.originalText }
                            val lang = if (section.translatedText.isNotBlank()) targetLang else sourceLang
                            onSpeakSection(textToSpeak, lang)
                        },
                    )
                }

                // Mandatory medical & safety disclaimer footer
                item {
                    SafetyDisclaimerCard(strings = strings)
                }

                // Scan Another button
                item {
                    OutlinedButton(
                        onClick = onScanAnother,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("scan_another_button"),
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.scanAgain, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        // Sticky Giant Listen / Stop Bottom Bar for One-Tap Elderly Access
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val speakCd = if (isSpeaking) {
                        stringResource(R.string.cd_stop_speaking)
                    } else {
                        stringResource(R.string.cd_speak_translation)
                    }
                    Button(
                        onClick = onToggleSpeakAll,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .semantics { contentDescription = speakCd }
                            .testTag("speak_result_button"),
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Outlined.Stop else Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isSpeaking) {
                                strings.stopButton
                            } else if (record.translationAvailable) {
                                strings.listenInLanguage(targetLang)
                            } else {
                                strings.listenInLanguage(sourceLang)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                // Speed selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SpeedChip(
                        label = "${strings.clearLabel} 0.65×",
                        selected = speechRate <= 0.70f,
                        onClick = { onChangeSpeechRate(0.65f) },
                    )
                    Spacer(Modifier.width(8.dp))
                    SpeedChip(
                        label = "${strings.slowLabel} 0.78×",
                        selected = speechRate in 0.71f..0.88f,
                        onClick = { onChangeSpeechRate(0.78f) },
                    )
                    Spacer(Modifier.width(8.dp))
                    SpeedChip(
                        label = "${strings.normalLabel} 1.0×",
                        selected = speechRate > 0.88f,
                        onClick = { onChangeSpeechRate(1.0f) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LabelSectionCard(
    section: LabelSection,
    strings: AppStrings,
    sourceLanguage: SupportedLanguage,
    targetLanguage: SupportedLanguage,
    onSpeakSection: () -> Unit,
) {
    val accentBg: Color
    val accentTint: Color
    val icon: ImageVector

    when (section.type) {
        LabelSectionType.WARNINGS -> {
            accentBg = MaterialTheme.colorScheme.errorContainer
            accentTint = MaterialTheme.colorScheme.error
            icon = Icons.Outlined.WarningAmber
        }
        LabelSectionType.DOSAGE -> {
            accentBg = MaterialTheme.colorScheme.primaryContainer
            accentTint = MaterialTheme.colorScheme.primary
            icon = Icons.Outlined.Medication
        }
        LabelSectionType.EXPIRY_STORAGE -> {
            accentBg = CautionAmberContainer
            accentTint = CautionAmber
            icon = Icons.Outlined.EventAvailable
        }
        LabelSectionType.INGREDIENTS -> {
            accentBg = MaterialTheme.colorScheme.tertiaryContainer
            accentTint = MaterialTheme.colorScheme.tertiary
            icon = Icons.Outlined.Science
        }
        LabelSectionType.NUTRITION -> {
            accentBg = MaterialTheme.colorScheme.secondaryContainer
            accentTint = MaterialTheme.colorScheme.secondary
            icon = Icons.Outlined.Restaurant
        }
        LabelSectionType.TITLE -> {
            accentBg = MaterialTheme.colorScheme.surfaceContainerHigh
            accentTint = MaterialTheme.colorScheme.primary
            icon = Icons.Outlined.CheckCircle
        }
        LabelSectionType.OTHER -> {
            accentBg = MaterialTheme.colorScheme.surfaceContainerHigh
            accentTint = MaterialTheme.colorScheme.onSurfaceVariant
            icon = Icons.Outlined.TextFields
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (section.type == LabelSectionType.WARNINGS) 1.5.dp else 1.dp,
            color = if (section.type == LabelSectionType.WARNINGS) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentBg,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = strings.sectionTitle(section.type),
                        style = MaterialTheme.typography.titleMedium,
                        color = accentTint,
                    )
                }

                IconButton(
                    onClick = onSpeakSection,
                    modifier = Modifier.testTag("speak_section_${section.type.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_translation),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (section.translatedText.isNotBlank()) {
                Text(
                    text = section.translatedText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Always show verbatim original source text for transparency & provenance
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${strings.originalTextLabel} (${sourceLanguage.displayName})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = section.originalText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (section.isLowConfidence) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = CautionAmber,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${strings.confidenceLabel}: ${(section.averageConfidence * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CautionAmber,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
    )
}

private fun categoryIcon(category: LabelCategory): ImageVector = when (category) {
    LabelCategory.MEDICINE -> Icons.Outlined.LocalHospital
    LabelCategory.FOOD -> Icons.Outlined.Restaurant
    LabelCategory.GENERAL -> Icons.Outlined.TextFields
}
