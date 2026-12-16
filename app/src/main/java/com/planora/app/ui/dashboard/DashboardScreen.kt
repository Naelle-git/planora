/*
 * Fichier : DashboardScreen.kt
 * Couche : présentation (écran Compose « Accueil »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.domain.ConflictSeverity
import com.planora.app.domain.EventKind
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.EmptyState
import com.planora.app.ui.components.PlanoraWordmark
import com.planora.app.ui.components.riseIn
import com.planora.app.ui.components.EventRow
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.ProgressBar
import com.planora.app.ui.components.SectionHeader
import com.planora.app.ui.components.TaskRow
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.formatDuration
import com.planora.app.ui.components.formatLongDate
import com.planora.app.ui.components.formatTime
import com.planora.app.ui.components.label
import com.planora.app.ui.components.relativeDue
import com.planora.app.ui.theme.PlanoraColors
import com.planora.app.ui.theme.SpaceGrotesk
import java.time.LocalTime

/**
 * Tableau de bord : la journée en un coup d'œil.
 * Affiche les alertes de conflits, la tâche suggérée, l'horaire du jour, les prochaines échéances
 * et un aperçu de la progression de la semaine.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenTask: (Long) -> Unit,
    onAddTask: () -> Unit,
    onOpenPlanning: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSchedule: () -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    // collectAsStateWithLifecycle : l'écran observe l'état du ViewModel seulement quand il est visible.
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        // Barre du haut : logo Planora et bouton des paramètres.
        topBar = {
            TopAppBar(
                title = { PlanoraWordmark() },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                }
            )
        },
        // Bouton flottant « Nouvelle tâche » (caché tant que l'application est vide).
        floatingActionButton = {
            if (!state.hasNoData) {
                ExtendedFloatingActionButton(
                    onClick = onAddTask,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.action_new_task)) }
                )
            }
        }
    ) { padding ->
        // Trois cas : chargement, application vide (premier lancement) ou tableau de bord complet.
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.hasNoData -> Column(Modifier.padding(padding).fillMaxSize(), verticalArrangement = Arrangement.Center) {
                EmptyState(
                    imageRes = R.drawable.ill_empty_week,
                    title = stringResource(R.string.welcome_title),
                    message = stringResource(R.string.welcome_message),
                    actionLabel = stringResource(R.string.action_load_demo),
                    onAction = viewModel::loadDemoData
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    OutlinedButton(onClick = onOpenSchedule) { Text(stringResource(R.string.action_start_from_scratch)) }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 4.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bandeau de salutation ; riseIn(n) fait apparaître les cartes l'une après l'autre.
                item { Greeting(state, Modifier.riseIn(0)) }

                // Alertes : conflits et journées surchargées.
                if (state.weekConflicts.isNotEmpty() || state.overloadedDays.isNotEmpty()) {
                    item { AlertsCard(state, onOpenPlanning, Modifier.riseIn(1)) }
                }

                // Tâche conseillée par l'algorithme de priorité.
                state.nextTask?.let { task ->
                    item {
                        NextTaskCard(task.title, relativeDue(task.dueDate, state.today), task.priority.label(), Modifier.riseIn(2)) {
                            onOpenTask(task.id)
                        }
                    }
                }

                // Horaire du jour ; les événements en conflit sont marqués en rouge.
                item { SectionHeader(stringResource(R.string.dashboard_today), actionLabel = stringResource(R.string.action_see_week), onAction = onOpenPlanning) }
                if (state.todayEvents.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.dashboard_nothing_today),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val conflictKeys = state.weekConflicts.filter { it.date == state.today }
                        .flatMap { listOf(it.first, it.second) }.toSet()
                    items(state.todayEvents, key = { "${it.kind}-${it.refId}" }) { event ->
                        EventRow(event, inConflict = event in conflictKeys, onClick = {
                            if (event.kind == EventKind.EXAM || event.kind == EventKind.DEADLINE) onOpenTask(event.refId) else onOpenPlanning()
                        })
                    }
                }

                // Prochaines échéances, avec une case à cocher.
                item { SectionHeader(stringResource(R.string.dashboard_upcoming), actionLabel = stringResource(R.string.action_see_all), onAction = onOpenTasks) }
                if (state.upcomingTasks.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.dashboard_all_done),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(state.upcomingTasks, key = { "task-${it.id}" }) { task ->
                    TaskRow(
                        task = task,
                        course = task.courseId?.let(state.coursesById::get),
                        today = state.today,
                        onToggle = { viewModel.setCompleted(task, it) },
                        onClick = { onOpenTask(task.id) }
                    )
                }

                // Résumé de la progression de la semaine.
                state.progress?.let { progress ->
                    item { SectionHeader(stringResource(R.string.dashboard_week_progress)) }
                    item { WeekProgressCard(progress.completedThisWeek, progress.dueThisWeek, progress.focusMinutesThisWeek, progress.focusStreakDays) }
                }
            }
        }
    }
}

/**
 * Bandeau d'accueil : salutation selon l'heure, date, nombre d'activités du jour
 * et anneau de progression des tâches de la semaine. Deux orbites décoratives rappellent le logo.
 */
@Composable
private fun Greeting(state: DashboardUiState, modifier: Modifier = Modifier) {
    // Salutation selon l'heure : matin, après-midi ou soir.
    val hour = LocalTime.now().hour
    val greeting = stringResource(
        when {
            hour < 12 -> R.string.greeting_morning
            hour < 18 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    )
    val colors = PlanoraColors.current
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.hero)
    ) {
        // Orbites décoratives, dans le coin en haut à droite.
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width - 20.dp.toPx(), 30.dp.toPx())
            rotate(-25f, pivot = c) {
                listOf(80.dp to 30.dp, 55.dp to 20.dp).forEach { (rx, ry) ->
                    drawOval(
                        colors.onHero.copy(alpha = 0.18f),
                        topLeft = Offset(c.x - rx.toPx(), c.y - ry.toPx()),
                        size = Size(rx.toPx() * 2, ry.toPx() * 2),
                        style = Stroke(2.dp.toPx())
                    )
                }
            }
        }
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(greeting, style = MaterialTheme.typography.headlineSmall, color = colors.onHero)
                Text(formatLongDate(state.today), style = MaterialTheme.typography.bodyMedium, color = colors.onHero.copy(alpha = 0.85f))
                Spacer(Modifier.height(10.dp))
                val count = state.todayEvents.size
                Text(
                    pluralStringResource(R.plurals.dashboard_events_today, count, count),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onHero,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.onHero.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            // Anneau de progression affiché seulement s'il y a des tâches cette semaine.
            state.progress?.let { p ->
                val total = p.dueThisWeek.coerceAtLeast(p.completedThisWeek)
                if (total > 0) WeekRing(p.completedThisWeek, total, colors.onHero, colors.moon)
            }
        }
    }
}

/** Anneau « tâches faites / tâches de la semaine », animé à l'ouverture. */
@Composable
private fun WeekRing(done: Int, total: Int, ink: Color, accent: Color) {
    val target = done.toFloat() / total
    val animated by animateFloatAsState(target, animationSpec = tween(900), label = "weekRing")
    val description = stringResource(R.string.cd_week_progress, done, total)
    Box(
        Modifier.size(76.dp).semantics(mergeDescendants = true) { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val arc = Size(size.width - stroke, size.height - stroke)
            val tl = Offset(stroke / 2, stroke / 2)
            // Fond de l'anneau (cercle complet, transparent), puis arc proportionnel à l'avancement.
            drawArc(ink.copy(alpha = 0.2f), 0f, 360f, false, tl, arc, style = Stroke(stroke))
            drawArc(accent, -90f, 360f * animated, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text("$done/$total", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ink)
    }
}

/**
 * Carte des conflits : une seule carte pour toute la semaine.
 * Le conflit le plus grave (examen pendant un quart de travail) est expliqué en premier,
 * les autres sont résumés en dessous. La pastille rouge « pulse » trois fois pour attirer l'œil.
 */
@Composable
private fun AlertsCard(state: DashboardUiState, onOpenPlanning: () -> Unit, modifier: Modifier = Modifier) {
    val colors = PlanoraColors.current
    val sorted = state.weekConflicts.sortedBy { if (it.severity == ConflictSeverity.CRITICAL) 0 else 1 }
    val examCount = state.weekConflicts.count { it.severity == ConflictSeverity.CRITICAL }
    PlanoraCard(modifier = modifier, containerColor = colors.conflictContainer, onClick = onOpenPlanning) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingAlertIcon()
                Spacer(Modifier.size(10.dp))
                val title = if (state.weekConflicts.isNotEmpty())
                    pluralStringResource(R.plurals.dashboard_conflicts, state.weekConflicts.size, state.weekConflicts.size)
                else stringResource(R.string.dashboard_week_progress)
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.onConflictContainer, modifier = Modifier.weight(1f))
                if (examCount > 0) {
                    Text(
                        pluralStringResource(R.plurals.dashboard_exam_badge, examCount, examCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onConflictContainer,
                        modifier = Modifier
                            .border(1.5.dp, colors.conflict, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            // Au plus 3 conflits détaillés ; le premier (le plus grave) en plus gros.
            sorted.take(3).forEachIndexed { i, c ->
                val critical = c.severity == ConflictSeverity.CRITICAL
                Text(
                    stringResource(
                        R.string.conflict_line,
                        dayName(c.date.dayOfWeek),
                        c.first.title,
                        c.second.title,
                        formatTime(maxOf(c.first.start, c.second.start))
                    ),
                    style = if (i == 0) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                    fontWeight = if (critical) FontWeight.SemiBold else null,
                    color = colors.onConflictContainer
                )
            }
            // Une ligne par journée surchargée.
            state.overloadedDays.forEach { day ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.EventBusy, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.onConflictContainer)
                    Spacer(Modifier.size(6.dp))
                    Text(
                        stringResource(R.string.overload_line, dayName(day.date.dayOfWeek), formatDuration(day.busyMinutes)),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onConflictContainer
                    )
                }
            }
            Text(
                stringResource(R.string.dashboard_see_in_planning),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onConflictContainer,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

/** Pastille ronde avec un « ! » ; un halo s'en échappe trois fois à l'ouverture de l'écran. */
@Composable
private fun PulsingAlertIcon() {
    val colors = PlanoraColors.current
    val pulse = remember { Animatable(0f) }
    // Animation : le halo grandit et s'efface, trois fois de suite.
    LaunchedEffect(Unit) {
        repeat(3) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(1200, easing = LinearOutSlowInEasing))
        }
    }
    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2
            if (pulse.value in 0.001f..0.999f) {
                drawCircle(colors.conflict.copy(alpha = 0.45f * (1f - pulse.value)), radius = r + 8.dp.toPx() * pulse.value)
            }
            drawCircle(colors.conflict, radius = r)
        }
        Icon(Icons.Filled.PriorityHigh, contentDescription = null, tint = colors.onConflictIcon, modifier = Modifier.size(18.dp))
    }
}

/** Suggestion de l'algorithme de priorité : la tâche à faire maintenant. */
@Composable
private fun NextTaskCard(title: String, due: String, priority: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = PlanoraColors.current
    PlanoraCard(modifier = modifier, containerColor = colors.successContainer, onClick = onClick) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(colors.success),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onSuccessIcon) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.dashboard_next_task).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.6.sp,
                    color = colors.onSuccessContainer
                )
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSuccessContainer)
                Text("$due · $priority", style = MaterialTheme.typography.bodySmall, color = colors.onSuccessContainer)
            }
        }
    }
}

/** Progression de la semaine : tâches terminées et temps d'étude. */
@Composable
private fun WeekProgressCard(completed: Int, due: Int, focusMinutes: Int, streak: Int) {
    PlanoraCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.progress_tasks_week, completed, due.coerceAtLeast(completed)), style = MaterialTheme.typography.bodyMedium)
            ProgressBar(if (due == 0) 0f else completed.toFloat() / due.coerceAtLeast(completed), MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.progress_focus_week, formatDuration(focusMinutes)),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                if (streak > 0) {
                    Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                    Text(pluralStringResource(R.plurals.streak_days, streak, streak), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
