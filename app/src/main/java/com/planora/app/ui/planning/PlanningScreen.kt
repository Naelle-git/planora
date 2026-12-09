package com.planora.app.ui.planning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.formatDuration
import com.planora.app.ui.components.formatLongDate
import com.planora.app.ui.components.formatShortDate
import com.planora.app.ui.components.formatTime
import com.planora.app.ui.theme.ConflictColor
import com.planora.app.ui.theme.WorkColor
import java.time.LocalDate
import java.time.format.TextStyle

/**
 * Planning hebdomadaire : navigation par semaine, rangée des 7 jours avec indicateurs
 * (charge, conflit) et liste des événements du jour choisi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    onOpenCourse: (Long) -> Unit,
    onOpenShift: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
    onAddCourse: () -> Unit,
    onAddShift: (LocalDate) -> Unit,
    onAddTask: (LocalDate) -> Unit,
    onManageSchedule: () -> Unit,
    viewModel: PlanningViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var addMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_planning)) },
                actions = {
                    IconButton(onClick = viewModel::goToToday) {
                        Icon(Icons.Outlined.Today, contentDescription = stringResource(R.string.action_today))
                    }
                    IconButton(onClick = onManageSchedule) {
                        Icon(Icons.Outlined.EditCalendar, contentDescription = stringResource(R.string.schedule_title))
                    }
                }
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(onClick = { addMenuOpen = true }) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add))
                }
                DropdownMenu(expanded = addMenuOpen, onDismissRequest = { addMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_add_task)) },
                        leadingIcon = { Icon(Icons.Outlined.Task, null) },
                        onClick = { addMenuOpen = false; onAddTask(state.selectedDay) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_add_shift)) },
                        leadingIcon = { Icon(Icons.Outlined.Work, null) },
                        onClick = { addMenuOpen = false; onAddShift(state.selectedDay) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_add_course)) },
                        leadingIcon = { Icon(Icons.Outlined.School, null) },
                        onClick = { addMenuOpen = false; onAddCourse() }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            WeekHeader(
                weekStart = state.weekStart,
                busyMinutes = state.weekBusyMinutes,
                conflictCount = state.weekConflictCount,
                onPrevious = viewModel::previousWeek,
                onNext = viewModel::nextWeek
            )
            DayStrip(state.days, state.selectedDay, state.today, viewModel::selectDay)
            Text(
                formatLongDate(state.selectedDay),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            if (state.events.isEmpty()) {
                EmptyState(
                    imageRes = R.drawable.ill_empty_week,
                    title = stringResource(R.string.planning_empty_title),
                    message = stringResource(R.string.planning_empty_message)
                )
            } else {
                val conflictEvents = state.conflicts.flatMap { listOf(it.first, it.second) }.toSet()
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.conflicts) { conflict ->
                        val critical = conflict.severity == ConflictSeverity.CRITICAL
                        PlanoraCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.WarningAmber, null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    stringResource(
                                        if (critical) R.string.conflict_critical_detail else R.string.conflict_detail,
                                        conflict.first.title,
                                        conflict.second.title,
                                        formatDuration(conflict.overlapMinutes),
                                        formatTime(maxOf(conflict.first.start, conflict.second.start))
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                    items(state.events, key = { "${it.kind}-${it.refId}" }) { event ->
                        EventRow(event, inConflict = event in conflictEvents, onClick = {
                            when (event.kind) {
                                EventKind.COURSE -> onOpenCourse(event.refId)
                                EventKind.WORK -> onOpenShift(event.refId)
                                EventKind.EXAM, EventKind.DEADLINE -> onOpenTask(event.refId)
                            }
                        })
                    }
                }
            }
        }
    }
}

/** En-tête de semaine : flèches de navigation et résumé de la charge. */
@Composable
private fun WeekHeader(
    weekStart: LocalDate,
    busyMinutes: Int,
    conflictCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.action_previous_week))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.planning_week_of, formatShortDate(weekStart), formatShortDate(weekStart.plusDays(6))),
                style = MaterialTheme.typography.titleSmall
            )
            val summary = buildString {
                append(stringResource(R.string.planning_busy, formatDuration(busyMinutes)))
                if (conflictCount > 0) append(" · ").append(stringResource(R.string.planning_conflicts, conflictCount))
            }
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = if (conflictCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.action_next_week))
        }
    }
}

/** Rangée des 7 jours. Le point indique la présence d'événements ; rouge = conflit, orange = journée surchargée. */
@Composable
private fun DayStrip(
    days: List<DaySummary>,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { day ->
            val isSelected = day.date == selected
            val isToday = day.date == today
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .then(
                        if (isToday && !isSelected) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                        else Modifier
                    )
                    .clickable(role = Role.Tab) { onSelect(day.date) }
                    .padding(vertical = 8.dp)
            ) {
                val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Text(dayName(day.date.dayOfWeek, TextStyle.SHORT), style = MaterialTheme.typography.labelSmall, color = textColor)
                Text(day.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(Modifier.height(4.dp))
                val dotColor = when {
                    day.hasConflict -> ConflictColor
                    day.isOverloaded -> WorkColor
                    day.eventCount > 0 -> if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                }
                Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            }
        }
    }
}
