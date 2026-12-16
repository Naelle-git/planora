/*
 * Fichier : Brand.kt
 * Couche : présentation (logo, nom de l'application et animation d'apparition).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.planora.app.R
import com.planora.app.ui.theme.PlanoraColors
import com.planora.app.ui.theme.SpaceGrotesk

/**
 * Le logo Planora dessiné avec Canvas : un carré arrondi, une planète, son orbite inclinée
 * et une petite lune turquoise. Les proportions sont celles de l'icône de l'application
 * (dessin de référence de 120 × 120).
 */
@Composable
fun PlanoraLogo(size: Dp = 30.dp, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val tile = if (dark) PlanoraColors.current.hero else MaterialTheme.colorScheme.primary
    val ink = if (dark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
    val moon = PlanoraColors.current.moon
    Canvas(modifier.size(size)) {
        val u = this.size.width / 120f // une « unité » du dessin de référence
        drawRoundRect(tile, cornerRadius = CornerRadius(34 * u, 34 * u))
        rotate(-25f, pivot = center) {
            drawOval(
                ink.copy(alpha = 0.55f),
                topLeft = Offset(17 * u, 43 * u),
                size = Size(86 * u, 34 * u),
                style = Stroke(width = 6 * u)
            )
        }
        drawCircle(ink, radius = 18 * u, center = center)
        drawCircle(moon, radius = 9 * u, center = Offset(99 * u, 42 * u))
    }
}

/** Logo + nom « planora », utilisé dans la barre du haut de l'accueil. */
@Composable
fun PlanoraWordmark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PlanoraLogo()
        Text(
            stringResource(R.string.app_name).lowercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = (-0.5).sp
        )
    }
}

/**
 * Petite animation d'apparition : l'élément monte de 12 dp en devenant opaque.
 * [index] décale le départ (80 ms par élément) pour que les cartes arrivent l'une après l'autre.
 * L'animation ne se joue qu'une fois, à la première apparition de l'élément.
 */
fun Modifier.riseIn(index: Int = 0): Modifier = composed {
    // Dans l'aperçu d'Android Studio, aucune animation ne tourne : on affiche directement l'état final.
    if (LocalInspectionMode.current) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 450, delayMillis = 80 * index.coerceAtMost(6), easing = FastOutSlowInEasing))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 12.dp.toPx()
    }
}
