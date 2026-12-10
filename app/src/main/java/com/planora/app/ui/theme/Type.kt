package com.planora.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.planora.app.R

/*
 * Polices de Planora, incluses dans l'application (res/font) pour fonctionner hors ligne :
 *  - Space Grotesk : titres, chiffres du minuteur, nom de l'app (caractère « géométrique »).
 *  - Inter : textes, listes et boutons (très lisible en petite taille, accents complets).
 * Les deux sont des polices « variables » : un seul fichier contient toutes les graisses,
 * on choisit la graisse voulue avec FontVariation.
 * Licence : SIL Open Font License 1.1 (utilisation libre, y compris dans une application).
 */

@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, weight: FontWeight) =
    Font(res, weight = weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

/** Space Grotesk, pour les titres. */
val SpaceGrotesk = FontFamily(
    variable(R.font.space_grotesk, FontWeight.Medium),
    variable(R.font.space_grotesk, FontWeight.SemiBold),
    variable(R.font.space_grotesk, FontWeight.Bold)
)

/** Inter, pour le texte courant. */
val Inter = FontFamily(
    variable(R.font.inter, FontWeight.Normal),
    variable(R.font.inter, FontWeight.Medium),
    variable(R.font.inter, FontWeight.SemiBold),
    variable(R.font.inter, FontWeight.Bold)
)

private val base = Typography()

private fun TextStyle.title(weight: FontWeight = FontWeight.Bold) = copy(fontFamily = SpaceGrotesk, fontWeight = weight)
private fun TextStyle.body(weight: FontWeight? = null) = copy(fontFamily = Inter, fontWeight = weight ?: fontWeight)

/** Échelle typographique : Material 3, avec Space Grotesk pour les grands titres et Inter partout ailleurs. */
val PlanoraTypography = Typography(
    displayLarge = base.displayLarge.title(),
    displayMedium = base.displayMedium.title(),
    displaySmall = base.displaySmall.title(),
    headlineLarge = base.headlineLarge.title(),
    headlineMedium = base.headlineMedium.title(),
    headlineSmall = base.headlineSmall.title(),
    titleLarge = base.titleLarge.title(),
    titleMedium = base.titleMedium.body(FontWeight.SemiBold),
    titleSmall = base.titleSmall.body(FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.body(),
    bodyMedium = base.bodyMedium.body(),
    bodySmall = base.bodySmall.body(),
    labelLarge = base.labelLarge.body(FontWeight.SemiBold),
    labelMedium = base.labelMedium.body(FontWeight.Medium),
    labelSmall = base.labelSmall.body(FontWeight.Medium)
)
