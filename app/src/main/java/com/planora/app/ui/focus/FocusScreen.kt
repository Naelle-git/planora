/*
 * Fichier : FocusScreen.kt
 * Couche : présentation (écran Compose du minuteur Focus).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.focus

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.theme.PlanoraColors

/**
 * Minuteur Focus : anneau de progression animé, commandes lecture/pause/arrêt/passer
 * et choix de la tâche travaillée. L'écran reste allumé pendant que le minuteur tourne.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(viewModel: FocusViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tasks by viewModel.openTasks.collectAsStateWithLifecycle()

    // Garde l'écran allumé tant que le minuteur tourne.
    val view = LocalView.current
    DisposableEffect(state.isRunning) {
        view.keepScreenOn = state.isRunning
        onDispose { view.keepScreenOn = false }
    }

    // Couleur de l'anneau : indigo pendant la concentration, vert pendant la pause.
    val isFocus = state.phase == FocusPhase.FOCUS
    val ringColor = if (isFocus) MaterialTheme.colorScheme.primary else PlanoraColors.current.success
    val moonColor = PlanoraColors.current.moon

    // « Respiration » : pendant que le minuteur tourne, un halo grandit et rétrécit doucement
    // (cycle de 4 s, le rythme d'une respiration calme).
    val breathing = rememberInfiniteTransition(label = "breathing")
    val breath by breathing.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val glow = if (state.isRunning) breath else 0.4f
    // L'anneau avance en douceur au lieu de sauter d'une valeur à l'autre.
    val animatedProgress by animateFloatAsState(state.progress, label = "focusProgress")

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_focus)) }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(if (isFocus) R.string.focus_phase_focus else R.string.focus_phase_break),
                style = MaterialTheme.typography.titleLarge,
                color = ringColor
            )
            Spacer(Modifier.height(16.dp))

            // Anneau de progression dessiné avec Canvas.
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
                val track = MaterialTheme.colorScheme.surfaceVariant
                val inner = MaterialTheme.colorScheme.surfaceContainerLow
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
                    val margin = 18.dp.toPx() // place laissée au halo autour de l'anneau
                    val radius = size.minDimension / 2 - margin - stroke / 2
                    // Halo qui « respire »
                    drawCircle(
                        Brush.radialGradient(
                            0.75f to ringColor.copy(alpha = 0.10f + 0.18f * glow),
                            1f to ringColor.copy(alpha = 0f),
                            center = center,
                            radius = radius + stroke / 2 + margin * (0.6f + 0.4f * glow)
                        ),
                        radius = radius + stroke / 2 + margin
                    )
                    // Disque intérieur, piste grise complète, puis arc de progression qui part du haut (-90 degrés).
                    drawCircle(inner, radius = radius)
                    val arcSize = Size(radius * 2, radius * 2)
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                    drawArc(ringColor, -90f, 360f * animatedProgress, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    // La « lune » du logo suit le bout de l'anneau.
                    val angle = Math.toRadians((-90.0 + 360.0 * animatedProgress))
                    drawCircle(
                        moonColor,
                        radius = stroke * 0.75f,
                        center = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Temps restant au format mm:ss.
                    val m = state.remainingSeconds / 60
                    val s = state.remainingSeconds % 60
                    Text("%02d:%02d".format(m, s), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                    Text(
                        pluralStringResource(R.plurals.focus_sessions_done, state.completedSessions, state.completedSessions),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            // Commandes : arrêter, démarrer ou mettre en pause, passer à la phase suivante.
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = viewModel::stop, enabled = state.hasStarted, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Outlined.Stop, stringResource(R.string.action_stop))
                }
                FilledIconButton(
                    onClick = if (state.isRunning) viewModel::pause else viewModel::start,
                    modifier = Modifier.size(80.dp)
                ) {
                    Icon(
                        if (state.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(if (state.isRunning) R.string.action_pause else R.string.action_start),
                        modifier = Modifier.size(40.dp)
                    )
                }
                FilledTonalIconButton(onClick = viewModel::skip, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Outlined.SkipNext, stringResource(R.string.action_skip))
                }
            }

            Spacer(Modifier.height(28.dp))
            // Choix de la tâche travaillée (facultatif).
            var expanded by remember { mutableStateOf(false) }
            val noTask = stringResource(R.string.focus_no_task)
            val selected = tasks.firstOrNull { it.id == state.selectedTaskId }?.title ?: noTask
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (!state.isRunning) expanded = it }) {
                OutlinedTextField(
                    value = selected,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !state.isRunning,
                    label = { Text(stringResource(R.string.focus_working_on)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text(noTask) }, onClick = { viewModel.selectTask(null); expanded = false })
                    tasks.forEach { task ->
                        DropdownMenuItem(text = { Text(task.title) }, onClick = { viewModel.selectTask(task.id); expanded = false })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.focus_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
