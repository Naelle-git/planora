/*
 * Fichier : Theme.kt
 * Couche : présentation (thème Material 3 clair et sombre).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Palette Material 3 du mode clair (indigo + aurore). */
private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoDeep,
    secondary = Aurora,
    onSecondary = Color.White,
    secondaryContainer = AuroraContainer,
    onSecondaryContainer = AuroraDeep,
    tertiary = Apricot,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE6D4),
    onTertiaryContainer = Color(0xFF6B3410),
    error = Alert,
    onError = Color.White,
    errorContainer = AlertContainer,
    onErrorContainer = AlertDeep,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF1EFF8),
    surfaceContainerHigh = Color(0xFFECEAF5),
    surfaceContainerHighest = Color(0xFFE6E4F0),
    surfaceVariant = Color(0xFFECEAF5),
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFC9C5DC),
    outlineVariant = Line
)

/** Palette Material 3 du mode sombre (couleurs plus claires sur fond nuit). */
private val DarkColors = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF1A1466),
    primaryContainer = IndigoNight,
    onPrimaryContainer = IndigoContainer,
    secondary = AuroraLight,
    onSecondary = Color(0xFF062F2A),
    secondaryContainer = AuroraNight,
    onSecondaryContainer = Color(0xFFBFF3EA),
    tertiary = ApricotLight,
    onTertiary = Color(0xFF4A2205),
    tertiaryContainer = Color(0xFF4A2E1C),
    onTertiaryContainer = Color(0xFFFFD3B5),
    error = AlertLight,
    onError = Color(0xFF3A0B0B),
    errorContainer = AlertNight,
    onErrorContainer = Color(0xFFFFD9D5),
    background = Night,
    onBackground = Moon,
    surface = Night,
    onSurface = Moon,
    surfaceContainerLowest = Color(0xFF0B0A14),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2C2A44),
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = MoonMuted,
    outline = Color(0xFF4A4766),
    outlineVariant = NightLine
)

/** Arrondis des coins : petits (puces), moyens (cartes), grands (bandeau d'accueil). */
private val PlanoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

/**
 * Thème Compose de Planora.
 *
 * Le mode clair/sombre vient de la configuration Android : le choix « Clair / Sombre / Système »
 * des Paramètres est appliqué par AppCompat (voir [com.planora.app.PlanoraApplication]),
 * donc `isSystemInDarkTheme()` reflète déjà ce choix.
 * Les couleurs dynamiques (Material You) sont volontairement désactivées pour garder l'identité de la marque.
 */
@Composable
fun PlanoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(PlanoraColors provides if (darkTheme) DarkExtraColors else LightExtraColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = PlanoraTypography,
            shapes = PlanoraShapes,
            content = content
        )
    }
}
