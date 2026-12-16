/*
 * Fichier : ProgressScreen.kt
 * Couche : présentation (écran Compose « Progrès »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.progress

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.ui.theme.PlanoraColors
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.ColorDot
import com.planora.app.ui.components.EmptyState
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.ProgressBar
import com.planora.app.ui.components.SectionHeader
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.formatDuration
import java.time.DayOfWeek
import java.time.format.TextStyle

/** Suivi de progression : taux de réussite, chiffres clés, graphique d'étude et progression par cours. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(viewModel: ProgressViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val summary = state.summary

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_progress)) }) }) { padding ->
        // Rien à montrer : aucune tâche et aucune séance d'étude cette semaine.
        if (summary == null || summary.totalTasks == 0 && summary.focusMinutesThisWeek == 0) {
            Column(Modifier.padding(padding).fillMaxSize(), verticalArrangement = Arrangement.Center) {
                EmptyState(R.drawable.ill_empty_tasks, stringResource(R.string.progress_empty_title), stringResource(R.string.progress_empty_message))
            }
            return@Scaffold
        }
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Anneau du taux de réussite global.
            PlanoraCard {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    CompletionRing(summary.completionRate)
                    Spacer(Modifier.size(20.dp))
                    Column {
                        Text(stringResource(R.string.progress_completion), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.progress_completed_of, summary.completedTasks, summary.totalTasks),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Trois chiffres clés : terminées cette semaine, en retard, série de jours d'étude.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(stringResource(R.string.stat_done_week), summary.completedThisWeek.toString(), PlanoraColors.current.success, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_overdue), summary.overdueTasks.toString(), PlanoraColors.current.exam, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_streak), summary.focusStreakDays.toString(), PlanoraColors.current.work, Modifier.weight(1f))
            }

            // Histogramme des minutes d'étude de la semaine.
            SectionHeader(stringResource(R.string.progress_focus_chart, formatDuration(summary.focusMinutesThisWeek)))
            PlanoraCard { FocusBarChart(summary.focusMinutesByDay, Modifier.padding(16.dp)) }

            // Progression par cours (barre colorée à la couleur du cours).
            if (state.courses.isNotEmpty()) {
                SectionHeader(stringResource(R.string.progress_by_course))
                PlanoraCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        state.courses.forEach { course ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ColorDot(Color(course.colorArgb))
                                    Spacer(Modifier.size(8.dp))
                                    Text(course.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text("${course.done}/${course.total}", style = MaterialTheme.typography.labelLarge)
                                }
                                ProgressBar(course.ratio, Color(course.colorArgb))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Anneau animé montrant un pourcentage. */
@Composable
private fun CompletionRing(rate: Float) {
    val animated by animateFloatAsState(rate, label = "completion")
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arcColor = MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(96.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val arc = Size(size.width - stroke, size.height - stroke)
            val tl = Offset(stroke / 2, stroke / 2)
            drawArc(track, 0f, 360f, false, tl, arc, style = Stroke(stroke))
            drawArc(arcColor, -90f, 360f * animated, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text("${(rate * 100).toInt()} %", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

/** Petite tuile qui affiche un chiffre clé en grand et son libellé dessous. */
@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    PlanoraCard(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, minLines = 2)
        }
    }
}

/** Histogramme des minutes d'étude par jour (lundi → dimanche), dessiné avec Canvas. */
@Composable
private fun FocusBarChart(minutesByDay: List<Int>, modifier: Modifier = Modifier) {
    // Hauteur maximale = jour le plus chargé (au moins 30 min, pour que de petites barres restent lisibles).
    val max = (minutesByDay.maxOrNull() ?: 0).coerceAtLeast(30)
    val track = MaterialTheme.colorScheme.surfaceVariant
    val barColor = MaterialTheme.colorScheme.primary
    // Description lue par TalkBack (accessibilité), puisqu'un dessin Canvas n'a pas de texte.
    val description = minutesByDay.mapIndexed { i, m -> "${DayOfWeek.of(i + 1)}: $m" }.joinToString()
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(140.dp).semantics { contentDescription = description }) {
            // Chaque jour occupe 1/7 de la largeur ; la barre en occupe la moitié, centrée.
            val slot = size.width / 7
            val barWidth = slot * 0.5f
            minutesByDay.forEachIndexed { i, minutes ->
                val x = slot * i + (slot - barWidth) / 2
                drawRoundRect(track, Offset(x, 0f), Size(barWidth, size.height), CornerRadius(8f, 8f))
                // Hauteur de la barre proportionnelle aux minutes.
                val h = size.height * minutes / max
                if (h > 0) drawRoundRect(barColor, Offset(x, size.height - h), Size(barWidth, h), CornerRadius(8f, 8f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row {
            DayOfWeek.entries.forEach { day ->
                Text(
                    dayName(day, TextStyle.NARROW),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
