package com.itemtracker.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.itemtracker.app.ThemeMode

// Primary is the green of the app icon and means "in use"; tertiary means "order soon"; error means "check this"
private val LIGHT_COLORS = lightColorScheme(
    primary = Color(0xFF2F7A3E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBDD),
    onPrimaryContainer = Color(0xFF14401F),
    inversePrimary = Color(0xFF7CC58A),
    secondary = Color(0xFF5E594F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E6DF),
    onSecondaryContainer = Color(0xFF1F1D1A),
    tertiary = Color(0xFFA34700),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFBE6D3),
    onTertiaryContainer = Color(0xFF4A2000),
    background = Color(0xFFF7F6F3),
    onBackground = Color(0xFF1F1D1A),
    surface = Color(0xFFF7F6F3),
    onSurface = Color(0xFF1F1D1A),
    surfaceVariant = Color(0xFFE9E6DF),
    onSurfaceVariant = Color(0xFF5E594F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF1EFEA),
    surfaceContainerHigh = Color(0xFFFDFCFA),
    surfaceContainerHighest = Color(0xFFE9E6DF),
    inverseSurface = Color(0xFF33312C),
    inverseOnSurface = Color(0xFFF7F6F3),
    outline = Color(0xFF8A8478),
    outlineVariant = Color(0xFFE4E1DA),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)
private val DARK_COLORS = darkColorScheme(
    primary = Color(0xFF7CC58A),
    onPrimary = Color(0xFF0E2A14),
    primaryContainer = Color(0xFF23442B),
    onPrimaryContainer = Color(0xFFCDEBD2),
    inversePrimary = Color(0xFF2F7A3E),
    secondary = Color(0xFFA8A49A),
    onSecondary = Color(0xFF1E1E1B),
    secondaryContainer = Color(0xFF35342F),
    onSecondaryContainer = Color(0xFFECEAE4),
    tertiary = Color(0xFFF0A35E),
    onTertiary = Color(0xFF3A1A00),
    tertiaryContainer = Color(0xFF5A2E08),
    onTertiaryContainer = Color(0xFFFBE6D3),
    background = Color(0xFF161614),
    onBackground = Color(0xFFECEAE4),
    surface = Color(0xFF161614),
    onSurface = Color(0xFFECEAE4),
    surfaceVariant = Color(0xFF35342F),
    onSurfaceVariant = Color(0xFFA8A49A),
    surfaceContainerLowest = Color(0xFF11110F),
    surfaceContainerLow = Color(0xFF1E1E1B),
    surfaceContainer = Color(0xFF22221F),
    surfaceContainerHigh = Color(0xFF282824),
    surfaceContainerHighest = Color(0xFF35342F),
    inverseSurface = Color(0xFFECEAE4),
    inverseOnSurface = Color(0xFF22221F),
    outline = Color(0xFF7D796F),
    outlineVariant = Color(0xFF35342F),
    error = Color(0xFFF2857D),
    onError = Color(0xFF410E0B),
    errorContainer = Color(0xFF5C1A16),
    onErrorContainer = Color(0xFFF9DEDC),
)

/**
 * Decide whether the app is dark
 *
 * @param themeMode the chosen [ThemeMode]
 * @return true for the dark theme
 */
@Composable
fun isDark(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * Apply the app colors
 *
 * @param dark whether to use the dark theme
 * @param content the screen content
 */
@Composable
fun ItemTrackerTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DARK_COLORS else LIGHT_COLORS, content = content)
}
