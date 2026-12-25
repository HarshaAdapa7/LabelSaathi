package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsVoice
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.UserPreferences
import com.example.domain.model.ModelPackInfo
import com.example.domain.model.ModelPackState
import com.example.domain.model.SupportedLanguage
import com.example.domain.model.TtsAvailability
import com.example.domain.model.TtsLanguageStatus
import com.example.domain.model.UiLanguage
import com.example.ui.components.BrandHeaderRow
import com.example.ui.components.OfflineStatusPill
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.OnCautionAmberContainer

@Composable
fun ModelsSettingsScreen(
    preferences: UserPreferences,
    strings: AppStrings,
    modelPacks: List<ModelPackInfo>,
    ttsStatuses: List<TtsLanguageStatus>,
    isOnline: Boolean,
    isOfflinePackReady: Boolean,
    onRefresh: () -> Unit,
    onDownloadPack: (SupportedLanguage) -> Unit,
    onDeletePack: (SupportedLanguage) -> Unit,
    onInstallTtsVoice: () -> Unit,
    onSelectUiLanguage: (UiLanguage) -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onToggleLargeText: (Boolean) -> Unit,
    onToggleContrastBoost: (Boolean) -> Unit,
    onToggleSpeakDisclaimer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandHeaderRow(
                        title = strings.modelsTitle,
                        subtitle = strings.modelsSubtitle,
                        trailing = {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("refresh_models_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = strings.refresh,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )
                    OfflineStatusPill(
                        isOnline = isOnline,
                        isOfflinePackReady = isOfflinePackReady,
                        strings = strings,
                    )
                }
            }

            // Offline Translation Models
            item {
                SectionHeading(strings.offlinePacksHeader)
            }
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        modelPacks.forEachIndexed { index, info ->
                            ModelPackRow(
                                info = info,
                                strings = strings,
                                onDownload = { onDownloadPack(info.language) },
                                onDelete = { onDeletePack(info.language) },
                            )
                            if (index < modelPacks.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                )
                            }
                        }
                    }
                }
            }

            // Device Speech Voices (TTS)
            item {
                SectionHeading(strings.voiceStatusHeader)
            }
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ttsStatuses.forEach { status ->
                            TtsVoiceRow(status = status)
                        }
                        OutlinedButton(
                            onClick = onInstallTtsVoice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_install_tts_button"),
                        ) {
                            Icon(Icons.Outlined.SettingsVoice, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.installVoiceData)
                        }
                    }
                }
            }

            // App Language & Accessibility Preferences
            item {
                SectionHeading(strings.preferencesHeader)
            }
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // UI Display Language
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.uiLanguageTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                UiLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = preferences.uiLanguage == lang,
                                        onClick = { onSelectUiLanguage(lang) },
                                        label = { Text(lang.nativeLabel) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ui_lang_chip_${lang.code}"),
                                    )
                                }
                            }
                        }

                        // Speech Speed
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.speechSpeedTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = preferences.speechRate <= 0.70f,
                                    onClick = { onSelectSpeechRate(0.65f) },
                                    label = { Text(strings.clearLabel) },
                                    modifier = Modifier.weight(1f),
                                )
                                FilterChip(
                                    selected = preferences.speechRate in 0.71f..0.88f,
                                    onClick = { onSelectSpeechRate(0.78f) },
                                    label = { Text(strings.slowLabel) },
                                    modifier = Modifier.weight(1f),
                                )
                                FilterChip(
                                    selected = preferences.speechRate > 0.88f,
                                    onClick = { onSelectSpeechRate(1.0f) },
                                    label = { Text(strings.normalLabel) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        SettingsSwitchRow(
                            icon = Icons.AutoMirrored.Outlined.VolumeUp,
                            title = strings.autoSpeakTitle,
                            subtitle = strings.autoSpeakSubtitle,
                            checked = preferences.autoSpeakAfterScan,
                            onCheckedChange = onToggleAutoSpeak,
                            testTag = "switch_auto_speak",
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.Wifi,
                            title = strings.wifiOnlyTitle,
                            subtitle = strings.wifiOnlySubtitle,
                            checked = preferences.wifiOnlyDownloads,
                            onCheckedChange = onToggleWifiOnly,
                            testTag = "switch_wifi_only",
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.FormatSize,
                            title = strings.largeTextTitle,
                            subtitle = strings.largeTextSubtitle,
                            checked = preferences.largeTextEnabled,
                            onCheckedChange = onToggleLargeText,
                            testTag = "switch_large_text",
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.AutoFixHigh,
                            title = strings.contrastBoostTitle,
                            subtitle = strings.contrastBoostSubtitle,
                            checked = preferences.enhanceContrastBeforeOcr,
                            onCheckedChange = onToggleContrastBoost,
                            testTag = "switch_contrast_boost",
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.HealthAndSafety,
                            title = strings.speakDisclaimerTitle,
                            subtitle = strings.speakDisclaimerSubtitle,
                            checked = preferences.speakSafetyDisclaimer,
                            onCheckedChange = onToggleSpeakDisclaimer,
                            testTag = "switch_speak_disclaimer",
                        )
                    }
                }
            }

            // Privacy & On-Device Transparency
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.privacyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                text = strings.privacyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }
            }

            // Transparent Script / Roadmap Note
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.scriptNoteTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.scriptNoteBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )
}

@Composable
private fun ModelPackRow(
    info: ModelPackInfo,
    strings: AppStrings,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = when (info.state) {
                ModelPackState.READY -> MaterialTheme.colorScheme.tertiaryContainer
                ModelPackState.ERROR -> CautionAmberContainer
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                when (info.state) {
                    ModelPackState.DOWNLOADING -> CircularProgressIndicator(
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    ModelPackState.READY -> Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    ModelPackState.ERROR -> Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = CautionAmber,
                    )
                    else -> Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${info.language.displayName} • ${info.language.nativeName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val statusText = when (info.state) {
                ModelPackState.READY -> strings.readyBadge
                ModelPackState.DOWNLOADING -> strings.downloading
                ModelPackState.ERROR -> info.errorMessage ?: strings.notDownloadedBadge
                ModelPackState.UNKNOWN -> "Checking…"
                ModelPackState.NOT_DOWNLOADED -> "${strings.notDownloadedBadge} • ~${info.language.approxModelSizeMb} MB"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (info.state == ModelPackState.READY) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }

        when (info.state) {
            ModelPackState.READY -> {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_model_${info.language.code}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_model),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            ModelPackState.DOWNLOADING -> {
                Spacer(Modifier.width(48.dp))
            }
            else -> {
                Button(
                    onClick = onDownload,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("download_model_${info.language.code}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = stringResource(R.string.cd_download_model),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.downloadBtn, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun TtsVoiceRow(status: TtsLanguageStatus) {
    val (badgeLabel, badgeColor, contentColor) = when (status.availability) {
        TtsAvailability.AVAILABLE -> Triple(
            "Installed",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        TtsAvailability.MISSING_VOICE_DATA -> Triple(
            "Voice Needed",
            CautionAmberContainer,
            OnCautionAmberContainer,
        )
        TtsAvailability.NOT_SUPPORTED -> Triple(
            "Unsupported",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        TtsAvailability.CHECKING -> Triple(
            "Checking…",
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TtsAvailability.ENGINE_ERROR -> Triple(
            "Unavailable",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "${status.language.displayName} (${status.language.nativeName})",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = badgeColor,
        ) {
            Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
