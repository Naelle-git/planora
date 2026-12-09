package com.planora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5DFFF),
    onPrimaryContainer = VioletDark,
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDF3EE),
    onSecondaryContainer = Color(0xFF00413C),
    tertiary = Coral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE0CF),
    onTertiaryContainer = Color(0xFF5A2300),
    error = ConflictColor,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF7A0E0E),
    background = Color(0xFFFBF8FF),
    surface = Color(0xFFFBF8FF),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F2FC),
    surfaceContainer = Color(0xFFEFEBF8),
    surfaceContainerHigh = Color(0xFFE9E5F3),
    surfaceVariant = Color(0xFFE5E0F0),
    onSurfaceVariant = Color(0xFF48455A),
    outlineVariant = Color(0xFFCAC4DA)
)

private val DarkColors = darkColorScheme(
    primary = VioletLight,
    onPrimary = Color(0xFF26188A),
    primaryContainer = Color(0xFF4133BF),
    onPrimaryContainer = Color(0xFFE5DFFF),
    secondary = TealLight,
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF005048),
    onSecondaryContainer = Color(0xFFA6F2E8),
    tertiary = Color(0xFFFFB68F),
    onTertiary = Color(0xFF552100),
    tertiaryContainer = Color(0xFF7A3510),
    onTertiaryContainer = Color(0xFFFFDBCA),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF13121A),
    surface = Color(0xFF13121A),
    surfaceContainerLowest = Color(0xFF0E0D14),
    surfaceContainerLow = Color(0xFF1B1A23),
    surfaceContainer = Color(0xFF201E28),
    surfaceContainerHigh = Color(0xFF2A2833),
    surfaceVariant = Color(0xFF47454F),
    onSurfaceVariant = Color(0xFFC9C4D6),
    outlineVariant = Color(0xFF47454F)
)

private val PlanoraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/**
 * Thème Compose de Planora. Suit automatiquement le mode clair/sombre du téléphone.
 * Les couleurs dynamiques (Material You) sont volontairement désactivées pour garder l'identité de la marque.
 */
@Composable
fun PlanoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PlanoraTypography,
        shapes = PlanoraShapes,
        content = content
    )
}
