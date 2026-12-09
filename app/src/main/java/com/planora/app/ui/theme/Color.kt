package com.planora.app.ui.theme

import androidx.compose.ui.graphics.Color

// Palette de la marque Planora.
val Violet = Color(0xFF5B4BDB)
val VioletLight = Color(0xFFC7BFFF)
val VioletDark = Color(0xFF2A1C8F)
val Teal = Color(0xFF13A89E)
val TealLight = Color(0xFF7FE0D6)
val Coral = Color(0xFFFF8A4C)
val Rose = Color(0xFFE5487A)
val Sun = Color(0xFFFFC94D)

// Couleurs « sémantiques » des éléments du planning.
val WorkColor = Color(0xFFFF8A4C)
val ExamColor = Color(0xFFE5487A)
val DeadlineColor = Color(0xFF8A84A3)
val ConflictColor = Color(0xFFD93A3A)

/** Couleurs proposées pour les cours (format ARGB, enregistrées dans la base de données). */
val CourseColorChoices: List<Long> = listOf(
    0xFF5B4BDB, 0xFF13A89E, 0xFFFF8A4C, 0xFFE5487A,
    0xFF2F80ED, 0xFF27AE60, 0xFFF2C94C, 0xFF9B51E0
)
