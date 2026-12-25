package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.TargetLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.OnCautionAmberContainer

@Composable
fun OfflineStatusPill(
    isOnline: Boolean,
    isOfflinePackReady: Boolean,
    strings: AppStrings,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        isOfflinePackReady -> MaterialTheme.colorScheme.tertiaryContainer
        isOnline -> MaterialTheme.colorScheme.primaryContainer
        else -> CautionAmberContainer
    }
    val contentColor = when {
        isOfflinePackReady -> MaterialTheme.colorScheme.onTertiaryContainer
        isOnline -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> OnCautionAmberContainer
    }
    val icon = when {
        isOfflinePackReady -> Icons.Outlined.OfflinePin
        isOnline -> Icons.Outlined.CloudDone
        else -> Icons.Outlined.CloudOff
    }
    val label = when {
        isOfflinePackReady -> if (isOnline) strings.offlineReady else "${strings.offlineMode} • ${strings.offlineReady}"
        isOnline -> strings.packNeeded
        else -> strings.offlineMode
    }
    val cd = stringResource(R.string.cd_offline_status)

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        modifier = modifier
            .semantics { contentDescription = "$cd: $label" }
            .testTag("offline_status_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TargetLanguageToggle(
    selected: TargetLanguage,
    onSelect: (TargetLanguage) -> Unit,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
) {
    val containerBg = if (darkSurface) {
        Color.Black.copy(alpha = 0.52f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val border = if (darkSurface) {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerBg,
        border = border,
        modifier = modifier.testTag("target_language_toggle"),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TargetLanguage.entries.forEach { target ->
                val isSelected = selected == target
                val pillBg by animateColorAsState(
                    targetValue = when {
                        isSelected && darkSurface -> MaterialTheme.colorScheme.secondary
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> Color.Transparent
                    },
                    label = "lang_pill_bg",
                )
                val textColor = when {
                    isSelected -> Color.White
                    darkSurface -> Color.White.copy(alpha = 0.9f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .clickable(role = Role.RadioButton) { onSelect(target) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("lang_option_${target.language.code}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = target.language.nativeName,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun SafetyDisclaimerCard(
    strings: AppStrings,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.medicalDisclaimerTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.medicalDisclaimerBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun LowConfidenceBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = CautionAmberContainer,
        border = BorderStroke(1.dp, CautionAmber.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = CautionAmber,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = OnCautionAmberContainer,
            )
        }
    }
}

/**
 * Custom lightweight Compose vector illustration for empty history / onboarding.
 * Keeps the APK small and razor-sharp at every display density.
 */
@Composable
fun LabelReaderIllustration(
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val surface = MaterialTheme.colorScheme.surface

    Canvas(modifier = modifier.size(168.dp)) {
        val w = size.width
        val h = size.height

        // Ambient soft circular backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryContainer, tertiaryContainer.copy(alpha = 0.3f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.52f,
            ),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 0.5f),
        )

        // Scanner bracket corners
        val bracketLen = w * 0.14f
        val pad = w * 0.18f
        val stroke = Stroke(width = w * 0.032f, cap = StrokeCap.Round)

        val corners = Path().apply {
            // Top-left
            moveTo(pad, pad + bracketLen)
            lineTo(pad, pad)
            lineTo(pad + bracketLen, pad)
            // Top-right
            moveTo(w - pad - bracketLen, pad)
            lineTo(w - pad, pad)
            lineTo(w - pad, pad + bracketLen)
            // Bottom-left
            moveTo(pad, h - pad - bracketLen)
            lineTo(pad, h - pad)
            lineTo(pad + bracketLen, h - pad)
            // Bottom-right
            moveTo(w - pad - bracketLen, h - pad)
            lineTo(w - pad, h - pad)
            lineTo(w - pad, h - pad - bracketLen)
        }
        drawPath(corners, color = primary, style = stroke)

        // Product label card
        val cardLeft = w * 0.28f
        val cardTop = h * 0.24f
        val cardW = w * 0.44f
        val cardH = h * 0.52f
        drawRoundRect(
            color = surface,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.16f),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = w * 0.014f),
        )

        // Simulated label bars
        drawRoundRect(
            color = primary,
            topLeft = Offset(cardLeft + cardW * 0.16f, cardTop + cardH * 0.16f),
            size = Size(cardW * 0.52f, cardH * 0.08f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.32f),
            topLeft = Offset(cardLeft + cardW * 0.16f, cardTop + cardH * 0.34f),
            size = Size(cardW * 0.68f, cardH * 0.06f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.24f),
            topLeft = Offset(cardLeft + cardW * 0.16f, cardTop + cardH * 0.66f),
            size = Size(cardW * 0.64f, cardH * 0.06f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.24f),
            topLeft = Offset(cardLeft + cardW * 0.16f, cardTop + cardH * 0.78f),
            size = Size(cardW * 0.44f, cardH * 0.06f),
            cornerRadius = CornerRadius(12f, 12f),
        )

        // Active saffron scan beam
        drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.21f, h * 0.485f),
            size = Size(w * 0.58f, h * 0.036f),
            cornerRadius = CornerRadius(20f, 20f),
        )

        // Sound bubble on bottom right
        val bubbleCenter = Offset(w * 0.74f, h * 0.72f)
        drawCircle(color = secondary, radius = w * 0.11f, center = bubbleCenter)
        drawCircle(
            color = Color.White,
            radius = w * 0.042f,
            center = Offset(bubbleCenter.x - w * 0.015f, bubbleCenter.y),
        )
        val arcPath = Path().apply {
            moveTo(bubbleCenter.x + w * 0.032f, bubbleCenter.y - w * 0.032f)
            quadraticTo(
                bubbleCenter.x + w * 0.06f,
                bubbleCenter.y,
                bubbleCenter.x + w * 0.032f,
                bubbleCenter.y + w * 0.032f,
            )
        }
        drawPath(
            arcPath,
            color = Color.White,
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun BrandHeaderRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        trailing()
    }
}
