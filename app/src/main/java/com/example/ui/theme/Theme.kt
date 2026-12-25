package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnTealPrimary,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SaffronSecondary,
    onSecondary = OnSaffronSecondary,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = ForestTertiary,
    onTertiary = OnForestTertiary,
    tertiaryContainer = ForestContainer,
    onTertiaryContainer = OnForestContainer,
    background = IvoryBackground,
    onBackground = OnIvoryBackground,
    surface = CreamSurface,
    onSurface = OnCreamSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OnWarmSurfaceVariant,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainerLow,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = SurfaceOutline,
    outlineVariant = SurfaceOutlineVariant,
    error = WarningCrimson,
    errorContainer = WarningCrimsonContainer,
    onErrorContainer = OnWarningCrimsonContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = OnDarkTealPrimary,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = OnDarkTealContainer,
    secondary = DarkSaffronSecondary,
    onSecondary = OnDarkSaffronSecondary,
    secondaryContainer = DarkSaffronContainer,
    onSecondaryContainer = OnDarkSaffronContainer,
    tertiary = DarkForestTertiary,
    onTertiary = OnDarkForestTertiary,
    tertiaryContainer = DarkForestContainer,
    onTertiaryContainer = OnDarkForestContainer,
    background = SlateBackground,
    onBackground = OnSlateBackground,
    surface = SlateSurface,
    onSurface = OnSlateSurface,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = OnSlateSurfaceVariant,
    surfaceContainerLow = SlateSurfaceLow,
    surfaceContainer = SlateSurfaceLow,
    surfaceContainerHigh = SlateSurfaceHigh,
    outline = SlateOutline,
    outlineVariant = SlateOutlineVariant,
    error = DarkWarningCrimson,
    errorContainer = DarkWarningCrimsonContainer,
    onErrorContainer = DarkWarningCrimson,
)

val LabelSaathiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LabelSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = scaledTypography(largeText)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = LabelSaathiShapes,
        content = content,
    )
}
