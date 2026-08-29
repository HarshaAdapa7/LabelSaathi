package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = HealthTealLight,
    onPrimary = Color(0xFF042F2C),
    primaryContainer = HealthTealDark,
    onPrimaryContainer = HealthTealContainer,
    secondary = HealthBlueLight,
    onSecondary = Color(0xFF1E3A8A),
    secondaryContainer = Color(0xFF1E40AF),
    onSecondaryContainer = HealthBlueContainer,
    tertiary = HealthEmergencyLight,
    onTertiary = Color.White,
    tertiaryContainer = HealthOnEmergencyContainer,
    onTertiaryContainer = HealthEmergencyContainer,
    background = HealthBgDark,
    onBackground = HealthTextPrimaryDark,
    surface = HealthCardDark,
    onSurface = HealthTextPrimaryDark,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = HealthTextSecondaryDark,
    outline = HealthBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = HealthTeal,
    onPrimary = Color.White,
    primaryContainer = HealthTealContainer,
    onPrimaryContainer = HealthOnTealContainer,
    secondary = HealthBlue,
    onSecondary = Color.White,
    secondaryContainer = HealthBlueContainer,
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = HealthEmergency,
    onTertiary = Color.White,
    tertiaryContainer = HealthEmergencyContainer,
    onTertiaryContainer = HealthOnEmergencyContainer,
    background = HealthBgLight,
    onBackground = HealthTextPrimaryLight,
    surface = HealthCardLight,
    onSurface = HealthTextPrimaryLight,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = HealthTextSecondaryLight,
    outline = HealthBorderLight
)

@Composable
fun MyApplicationTheme(
    themeMode: String = "SYSTEM",
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> darkTheme
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

