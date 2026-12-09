package com.planora.app.ui.dashboard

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.ui.graphics.Brush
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
import com.planora.app.ui.theme.Teal
import com.planora.app.ui.theme.Violet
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
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                }
            )
        },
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
                item { Greeting(state) }

                // Alertes : conflits et journées surchargées.
                if (state.weekConflicts.isNotEmpty() || state.overloadedDays.isNotEmpty()) {
                    item { AlertsCard(state, onOpenPlanning) }
                }

                state.nextTask?.let { task ->
                    item { NextTaskCard(task.title, relativeDue(task.dueDate, state.today), task.priority.label()) { onOpenTask(task.id) } }
                }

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

                state.progress?.let { progress ->
                    item { SectionHeader(stringResource(R.string.dashboard_week_progress)) }
                    item { WeekProgressCard(progress.completedThisWeek, progress.dueThisWeek, progress.focusMinutesThisWeek, progress.focusStreakDays) }
                }
            }
        }
    }
}

/** Bandeau d'accueil coloré, avec la date du jour et un message selon l'heure. */
@Composable
private fun Greeting(state: DashboardUiState) {
    val hour = LocalTime.now().hour
    val greeting = stringResource(
        when {
            hour < 12 -> R.string.greeting_morning
            hour < 18 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(Violet, Color(0xFF3F2FB8))))
            .padding(20.dp)
    ) {
        Text(greeting, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(formatLongDate(state.today), style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.height(12.dp))
        val count = state.todayEvents.size
        Text(
            pluralStringResource(R.plurals.dashboard_events_today, count, count),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

/** Carte rouge listant les conflits d'horaire et les journées surchargées. */
@Composable
private fun AlertsCard(state: DashboardUiState, onOpenPlanning: () -> Unit) {
    PlanoraCard(containerColor = MaterialTheme.colorScheme.errorContainer, onClick = onOpenPlanning) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.size(8.dp))
                Text(
                    pluralStringResource(R.plurals.dashboard_conflicts, state.weekConflicts.size, state.weekConflicts.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            state.weekConflicts.take(3).forEach { c ->
                val prefix = if (c.severity == ConflictSeverity.CRITICAL) "⚠ " else "• "
                Text(
                    prefix + stringResource(
                        R.string.conflict_line,
                        dayName(c.date.dayOfWeek),
                        c.first.title,
                        c.second.title,
                        formatTime(maxOf(c.first.start, c.second.start))
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            state.overloadedDays.forEach { day ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.EventBusy, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.size(6.dp))
                    Text(
                        stringResource(R.string.overload_line, dayName(day.date.dayOfWeek), formatDuration(day.busyMinutes)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

/** Suggestion de l'algorithme de priorité : la tâche à faire maintenant. */
@Composable
private fun NextTaskCard(title: String, due: String, priority: String, onClick: () -> Unit) {
    PlanoraCard(containerColor = MaterialTheme.colorScheme.secondaryContainer, onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Teal),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.dashboard_next_task),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("$due · $priority", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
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
            ProgressBar(if (due == 0) 0f else completed.toFloat() / due.coerceAtLeast(completed), Violet)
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
