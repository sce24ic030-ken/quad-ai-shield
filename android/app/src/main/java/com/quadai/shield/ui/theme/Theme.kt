package com.quadai.shield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Quad AI's site is a light, editorial experience: paper white, ink black,
 * crimson accents. We mirror that instead of using dynamic color, so the
 * brand and the risk palette stay predictable and high-contrast.
 */
private val LightScheme = lightColorScheme(
    primary = QuadInk,
    onPrimary = QuadPaper,
    primaryContainer = QuadCrimsonWash,
    onPrimaryContainer = QuadCrimson,
    secondary = QuadCaution,
    onSecondary = QuadPaper,
    secondaryContainer = QuadCautionWash,
    onSecondaryContainer = QuadCautionDark,
    tertiary = QuadForest,
    onTertiary = QuadPaper,
    tertiaryContainer = QuadLime,
    onTertiaryContainer = QuadForest,
    error = QuadCrimson,
    onError = QuadPaper,
    errorContainer = QuadCrimsonWash,
    onErrorContainer = QuadCrimsonDark,
    background = QuadPaper,
    onBackground = QuadInk,
    surface = QuadPaper,
    onSurface = QuadInk,
    surfaceVariant = QuadPaperWarm,
    onSurfaceVariant = QuadGray,
    outline = QuadGray,
    outlineVariant = QuadLine,
    inverseSurface = QuadInk,
    inverseOnSurface = QuadPaper,
)

private val DarkScheme = darkColorScheme(
    primary = QuadLime,
    onPrimary = QuadInk,
    primaryContainer = QuadForest,
    onPrimaryContainer = QuadLime,
    secondary = QuadSky,
    onSecondary = QuadInk,
    secondaryContainer = QuadIndigo,
    onSecondaryContainer = QuadSky,
    tertiary = QuadLime,
    onTertiary = QuadInk,
    error = QuadBlush,
    onError = QuadCrimsonDark,
    errorContainer = QuadPlum,
    onErrorContainer = QuadBlush,
    background = Night,
    onBackground = QuadPaperWarm,
    surface = NightElevated,
    onSurface = QuadPaperWarm,
    surfaceVariant = QuadIndigo,
    onSurfaceVariant = NightMuted,
    outline = NightMuted,
    outlineVariant = QuadPlum,
    inverseSurface = QuadPaper,
    inverseOnSurface = QuadInk,
)

/**
 * Light by default so every device sees the Quad AI look, including phones
 * with dark mode enabled. The dark scheme exists only for previews.
 */
@Composable
fun QuadShieldTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = QuadShieldTypography,
        shapes = QuadShieldShapes,
        content = content,
    )
}
