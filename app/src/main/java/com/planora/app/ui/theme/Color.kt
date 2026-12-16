/*
 * Fichier : Color.kt
 * Couche : présentation (palette de couleurs de la marque Planora).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------------------------
// Palette de la marque Planora (« planète et lune en orbite »).
// Chaque couleur existe en version claire et en version sombre : en mode sombre, les teintes
// sont plus claires et moins saturées pour rester lisibles sur un fond nuit sans éblouir.
// ---------------------------------------------------------------------------------------------

// Mode clair
val Indigo = Color(0xFF4B3FD1)          // couleur principale
val IndigoContainer = Color(0xFFE6E3FF)
val IndigoDeep = Color(0xFF2A2185)
val Aurora = Color(0xFF0E9E8C)          // « à faire », réussites
val AuroraContainer = Color(0xFFD6F5EF)
val AuroraDeep = Color(0xFF064A42)
val CourseViolet = Color(0xFF6C63FF)    // blocs de cours sans couleur choisie
val Apricot = Color(0xFFE8803F)         // travail
val Raspberry = Color(0xFFD9467A)       // examens
val Alert = Color(0xFFC93636)           // conflits
val AlertContainer = Color(0xFFFDECEC)
val AlertDeep = Color(0xFF7A1616)
val Paper = Color(0xFFF7F6FB)           // fond clair
val Ink = Color(0xFF1B1A2E)             // texte clair
val InkMuted = Color(0xFF5E5B73)
val Line = Color(0xFFE4E2EE)
val MoonMint = Color(0xFF5EE6D0)        // la « lune » du logo

// Mode sombre
val IndigoLight = Color(0xFFA79DFF)
val IndigoNight = Color(0xFF2E2873)
val AuroraLight = Color(0xFF4FD8C4)
val AuroraNight = Color(0xFF103A35)
val CourseVioletLight = Color(0xFF8F88FF)
val ApricotLight = Color(0xFFFFB27F)
val RaspberryLight = Color(0xFFF27AA3)
val AlertLight = Color(0xFFFF8A80)
val AlertNight = Color(0xFF3A1C22)
val Night = Color(0xFF0F0E1A)           // fond sombre
val NightSurface = Color(0xFF1A1928)
val NightSurfaceHigh = Color(0xFF24223A)
val Moon = Color(0xFFF2F0FA)            // texte sombre
val MoonMuted = Color(0xFFA9A6BE)
val NightLine = Color(0xFF2E2C45)

/**
 * Couleurs propres à Planora qui n'existent pas dans le schéma Material 3
 * (types d'événements, carte d'accueil, conflits…). Elles changent avec le mode clair/sombre.
 * On les lit dans un écran avec `PlanoraColors.current`.
 */
@Immutable
data class PlanoraExtraColors(
    /** Couleur des quarts de travail. */
    val work: Color,
    /** Couleur des examens. */
    val exam: Color,
    /** Couleur par défaut des cours. */
    val course: Color,
    /** Couleur des remises de devoirs. */
    val deadline: Color,
    /** Rouge des conflits. */
    val conflict: Color,
    /** Couleur de l'icône posée sur le rouge des conflits. */
    val onConflictIcon: Color,
    /** Fond des cartes de conflit. */
    val conflictContainer: Color,
    /** Texte sur le fond des cartes de conflit. */
    val onConflictContainer: Color,
    /** Vert des réussites. */
    val success: Color,
    /** Couleur de l'icône posée sur le vert. */
    val onSuccessIcon: Color,
    /** Fond des cartes de réussite. */
    val successContainer: Color,
    /** Texte sur le fond des cartes de réussite. */
    val onSuccessContainer: Color,
    /** Fond du bandeau d'accueil. */
    val hero: Color,
    /** Texte sur le bandeau d'accueil. */
    val onHero: Color,
    /** Couleur de la « lune » du logo. */
    val moon: Color
)

/** Couleurs Planora du mode clair. */
val LightExtraColors = PlanoraExtraColors(
    work = Apricot, exam = Raspberry, course = CourseViolet, deadline = Color(0xFF8A84A3),
    conflict = Alert, onConflictIcon = Color.White, conflictContainer = AlertContainer, onConflictContainer = AlertDeep,
    success = Aurora, onSuccessIcon = Color.White, successContainer = AuroraContainer, onSuccessContainer = AuroraDeep,
    hero = Indigo, onHero = Color.White, moon = MoonMint
)

/** Couleurs Planora du mode sombre. */
val DarkExtraColors = PlanoraExtraColors(
    work = ApricotLight, exam = RaspberryLight, course = CourseVioletLight, deadline = Color(0xFFB3AECB),
    conflict = AlertLight, onConflictIcon = Color(0xFF3A0B0B), conflictContainer = AlertNight, onConflictContainer = Color(0xFFFFD9D5),
    success = AuroraLight, onSuccessIcon = Color(0xFF062F2A), successContainer = AuroraNight, onSuccessContainer = Color(0xFFBFF3EA),
    hero = IndigoNight, onHero = Moon, moon = AuroraLight
)

/** Accès aux couleurs Planora depuis n'importe quel composable : `PlanoraColors.current.work`. */
val PlanoraColors = staticCompositionLocalOf { LightExtraColors }

/** Couleurs proposées pour les cours (format ARGB, enregistrées dans la base de données). */
val CourseColorChoices: List<Long> = listOf(
    0xFF4B3FD1, 0xFF0E9E8C, 0xFFE8803F, 0xFFD9467A,
    0xFF2F80ED, 0xFF27AE60, 0xFFF2B630, 0xFF9B51E0
)
