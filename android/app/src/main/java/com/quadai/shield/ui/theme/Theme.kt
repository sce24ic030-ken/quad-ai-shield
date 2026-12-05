package com.quadai.shield.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = Green700,
    onPrimary = PaperElevated,
    primaryContainer = Green100,
    onPrimaryContainer = Green900,
    secondary = Amber700,
    onSecondary = PaperElevated,
    secondaryContainer = Amber100,
    onSecondaryContainer = Amber900,
    tertiary = Green700,
    onTertiary = PaperElevated,
    error = Red700,
    onError = PaperElevated,
    errorContainer = Red100,
    onErrorContainer = Red900,
    background = Paper,
    onBackground = Ink,
    surface = PaperElevated,
    onSurface = Ink,
    surfaceVariant = Green50,
    onSurfaceVariant = InkMuted,
    outline = InkMuted,
    outlineVariant = Green100,
    inverseSurface = Green900,
    inverseOnSurface = Paper,
)

private val DarkScheme = darkColorScheme(
    primary = Mint,
    onPrimary = Green900,
    primaryContainer = Green700,
    onPrimaryContainer = Green100,
    secondary = Sand,
    onSecondary = Amber900,
    secondaryContainer = Amber700,
    onSecondaryContainer = Amber100,
    tertiary = Mint,
    onTertiary = Green900,
    error = Rose,
    onError = Red900,
    errorContainer = Red700,
    onErrorContainer = Red100,
    background = Night,
    onBackground = Green50,
    surface = NightElevated,
    onSurface = Green50,
    surfaceVariant = Green900,
    onSurfaceVariant = NightMuted,
    outline = NightMuted,
    outlineVariant = Green700,
    inverseSurface = Green50,
    inverseOnSurface = Green900,
)

/**
 * Fixed brand colors rather than dynamic color: the risk palette must stay
 * predictable and meet contrast requirements in both themes.
 */
@Composable
fun QuadShieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = QuadShieldTypography,
        shapes = QuadShieldShapes,
        content = content,
    )
}
