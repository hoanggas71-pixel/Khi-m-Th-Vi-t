package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.ContrastThemeMode
import com.example.FontScaleMode

val LocalContrastThemeMode = compositionLocalOf { ContrastThemeMode.DEFAULT }

private val SpaLightColorScheme = lightColorScheme(
    primary = SpaRosewood,
    onPrimary = Color.White,
    primaryContainer = SpaChampagneLight,
    onPrimaryContainer = SpaRosewoodDark,
    secondary = SpaChampagne,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5EBE0),
    onSecondaryContainer = SpaTextPrimary,
    tertiary = SpaSageGreen,
    onTertiary = Color.White,
    tertiaryContainer = SpaSageLight,
    onTertiaryContainer = Color(0xFF283629),
    error = SpaDanger,
    onError = Color.White,
    errorContainer = SpaDangerLight,
    onErrorContainer = Color(0xFF5C1F1F),
    background = SpaCreamBg,
    onBackground = SpaTextPrimary,
    surface = SpaSurface,
    onSurface = SpaTextPrimary,
    surfaceVariant = Color(0xFFF1EAE4),
    onSurfaceVariant = SpaTextSecondary
)

private val HighContrastColorScheme = darkColorScheme(
    primary = HighContrastAccent,
    onPrimary = HighContrastBg,
    primaryContainer = HighContrastSurfaceVariant,
    onPrimaryContainer = HighContrastText,
    secondary = HighContrastSecondary,
    onSecondary = HighContrastBg,
    secondaryContainer = Color(0xFF222222),
    onSecondaryContainer = HighContrastText,
    tertiary = Color(0xFF00E676),
    onTertiary = HighContrastBg,
    tertiaryContainer = Color(0xFF102A18),
    onTertiaryContainer = HighContrastText,
    error = HighContrastDanger,
    onError = HighContrastBg,
    errorContainer = Color(0xFF3A0E0E),
    onErrorContainer = HighContrastText,
    background = HighContrastBg,
    onBackground = HighContrastText,
    surface = HighContrastSurface,
    onSurface = HighContrastText,
    surfaceVariant = HighContrastSurfaceVariant,
    onSurfaceVariant = HighContrastText,
    outline = HighContrastText
)

private val DarkYellowColorScheme = darkColorScheme(
    primary = DarkYellowText,
    onPrimary = DarkYellowBg,
    primaryContainer = DarkYellowSurfaceVariant,
    onPrimaryContainer = DarkYellowText,
    secondary = DarkYellowAccent,
    onSecondary = DarkYellowBg,
    secondaryContainer = Color(0xFF262312),
    onSecondaryContainer = DarkYellowText,
    tertiary = Color(0xFFB9F6CA),
    onTertiary = DarkYellowBg,
    tertiaryContainer = Color(0xFF1A291C),
    onTertiaryContainer = DarkYellowTextSecondary,
    error = DarkYellowDanger,
    onError = DarkYellowBg,
    errorContainer = Color(0xFF3B1212),
    onErrorContainer = DarkYellowText,
    background = DarkYellowBg,
    onBackground = DarkYellowText,
    surface = DarkYellowSurface,
    onSurface = DarkYellowText,
    surfaceVariant = DarkYellowSurfaceVariant,
    onSurfaceVariant = DarkYellowTextSecondary,
    outline = DarkYellowText
)

@Composable
fun MyApplicationTheme(
    fontScaleMode: FontScaleMode = FontScaleMode.SYSTEM,
    contrastThemeMode: ContrastThemeMode = ContrastThemeMode.DEFAULT,
    content: @Composable () -> Unit
) {
    val activeColorScheme = when (contrastThemeMode) {
        ContrastThemeMode.DEFAULT -> SpaLightColorScheme
        ContrastThemeMode.HIGH_CONTRAST -> HighContrastColorScheme
        ContrastThemeMode.DARK_YELLOW -> DarkYellowColorScheme
    }
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * fontScaleMode.multiplier).coerceIn(0.85f, 3.0f)
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalContrastThemeMode provides contrastThemeMode
    ) {
        MaterialTheme(
            colorScheme = activeColorScheme,
            typography = Typography,
            content = content
        )
    }
}
