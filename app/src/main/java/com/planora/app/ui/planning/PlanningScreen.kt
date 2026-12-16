/*
 * Fichier : PlanningScreen.kt
 * Couche : présentation (écran Compose « Planning » hebdomadaire).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.planning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.domain.Conflict
import com.planora.app.domain.ConflictSeverity
import com.planora.app.domain.DayLayout
import com.planora.app.domain.ScheduleEvent
import com.planora.app.domain.TimeMath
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
import com.planora.app.ui.components.displayColor
import com.planora.app.ui.components.label
import com.planora.app.ui.components.riseIn
import com.planora.app.ui.theme.PlanoraColors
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
    /** Menu du bouton + ouvert ou fermé ; remember conserve la valeur entre deux recompositions. */
    var addMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        // Barre du haut : retour à aujourd'hui et accès à « Mon horaire ».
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
        // Bouton + avec un menu : ajouter une tâche, un quart ou un cours (au jour sélectionné).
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
            // En-tête de semaine : flèches pour changer de semaine, total d'heures et nombre de conflits.
            WeekHeader(
                weekStart = state.weekStart,
                busyMinutes = state.weekBusyMinutes,
                conflictCount = state.weekConflictCount,
                onPrevious = viewModel::previousWeek,
                onNext = viewModel::nextWeek
            )
            // Rangée des 7 jours ; toucher un jour le sélectionne.
            DayStrip(state.days, state.selectedDay, state.today, viewModel::selectDay)
            Text(
                formatLongDate(state.selectedDay),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            if (state.events.isEmpty()) {
                EmptyState(
                    imageRes = R.drawable.ill_empty_week,
                    title = stringResource(R.string.planning_empty_title),
                    message = stringResource(R.string.planning_empty_message)
                )
            } else {
                // Toucher un bloc ouvre l'écran de modification qui correspond à son type.
                val onOpenEvent: (ScheduleEvent) -> Unit = { event ->
                    when (event.kind) {
                        EventKind.COURSE -> onOpenCourse(event.refId)
                        EventKind.WORK -> onOpenShift(event.refId)
                        EventKind.EXAM, EventKind.DEADLINE -> onOpenTask(event.refId)
                    }
                }
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.conflicts.isNotEmpty()) ConflictsCard(state.conflicts, Modifier.riseIn(0))

                    // Remises du jour : des instants, pas des plages ; elles restent en liste au-dessus de la grille.
                    val deadlines = state.events.filter { !it.occupiesTime }
                    if (deadlines.isNotEmpty()) {
                        Text(stringResource(R.string.planning_deadlines), style = MaterialTheme.typography.titleSmall)
                        deadlines.forEach { EventRow(it, inConflict = false, onClick = { onOpenEvent(it) }) }
                    }

                    // Examens en conflit critique : leur bloc reçoit une bordure rouge dans la grille.
                    if (state.events.any { it.occupiesTime }) {
                        val critical = state.conflicts.filter { it.severity == ConflictSeverity.CRITICAL }
                            .flatMap { listOf(it.first, it.second) }.filter { it.kind == EventKind.EXAM }.toSet()
                        DayGrid(state.events, state.conflicts, critical, onOpenEvent)
                    }
                }
            }
        }
    }
}

/**
 * Une seule carte pour tous les conflits du jour : le plus grave (examen) en premier,
 * avec l'étiquette « Examen » et le conseil ; les autres sont résumés en une ligne chacun.
 */
@Composable
private fun ConflictsCard(conflicts: List<Conflict>, modifier: Modifier = Modifier) {
    val colors = PlanoraColors.current
    val sorted = conflicts.sortedBy { if (it.severity == ConflictSeverity.CRITICAL) 0 else 1 }
    PlanoraCard(modifier = modifier, containerColor = colors.conflictContainer) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Une ligne par conflit : étiquette EXAMEN pour un conflit critique, icône d'avertissement sinon.
            sorted.forEachIndexed { i, conflict ->
                val critical = conflict.severity == ConflictSeverity.CRITICAL
                val text = stringResource(
                    if (critical) R.string.conflict_critical_detail else R.string.conflict_detail,
                    conflict.first.title,
                    conflict.second.title,
                    formatDuration(conflict.overlapMinutes),
                    formatTime(maxOf(conflict.first.start, conflict.second.start))
                )
                Row(verticalAlignment = Alignment.Top) {
                    if (critical) {
                        Text(
                            stringResource(R.string.kind_exam).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onConflictIcon,
                            modifier = Modifier
                                .padding(top = 1.dp, end = 8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.conflict)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    } else {
                        Icon(Icons.Outlined.WarningAmber, null, tint = colors.conflict, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                    }
                    Text(
                        text,
                        style = if (i == 0) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                        fontWeight = if (critical) FontWeight.SemiBold else null,
                        color = colors.onConflictContainer
                    )
                }
            }
        }
    }
}

/**
 * Grille horaire de la journée : une ligne par heure, les blocs placés par [DayLayout].
 * Les blocs qui se chevauchent sont côte à côte, et la période en conflit est teintée en rouge :
 * on voit le problème d'un coup d'œil.
 */
@Composable
private fun DayGrid(
    events: List<ScheduleEvent>,
    conflicts: List<Conflict>,
    critical: Set<ScheduleEvent>,
    onOpen: (ScheduleEvent) -> Unit
) {
    val colors = PlanoraColors.current
    val hours = DayLayout.hourRange(events)
    val hourHeight = 60.dp
    val labelWidth = 60.dp
    val placed = DayLayout.layout(events)
    val firstMinute = hours.first * 60
    /** Position verticale d'une heure dans la grille (en dp), à partir de la première heure affichée. */
    fun y(time: java.time.LocalTime) = hourHeight * ((TimeMath.minutesOfDay(time) - firstMinute) / 60f)

    BoxWithConstraints(Modifier.fillMaxWidth().height(hourHeight * (hours.last - hours.first) + 12.dp)) {
        // Largeur disponible pour les blocs, à droite de la colonne des heures.
        val gridWidth = maxWidth - labelWidth
        // Lignes des heures
        hours.forEach { h ->
            Row(Modifier.offset(y = hourHeight * (h - hours.first)), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatTime(java.time.LocalTime.of(h % 24, 0)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.width(labelWidth - 6.dp)
                )
                Box(Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
        }
        // Périodes en conflit, teintées (les périodes qui se touchent sont fusionnées en une seule bande).
        // Fusion des intervalles : les bandes rouges qui se touchent ou se recouvrent ne forment qu'une bande.
        val bands = conflicts
            // (début commun, fin commune) de chaque conflit, triés par début, puis fusionnés avec fold.
            .map { maxOf(it.first.start, it.second.start) to minOf(it.first.end, it.second.end) }
            .sortedBy { it.first }
            .fold(mutableListOf<Pair<java.time.LocalTime, java.time.LocalTime>>()) { acc, band ->
                val last = acc.lastOrNull()
                if (last != null && band.first <= last.second) acc[acc.lastIndex] = last.first to maxOf(last.second, band.second)
                else acc += band
                acc
            }
        bands.forEach { (start, end) ->
            Box(
                Modifier
                    .offset(x = labelWidth, y = y(start) + 6.dp)
                    .size(gridWidth, y(end) - y(start))
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.conflict.copy(alpha = 0.08f))
            )
        }
        // Blocs
        placed.forEachIndexed { i, p ->
            val e = p.event
            // Couleur du bloc : couleur du cours, sinon couleur du type (travail, examen...).
            val color = e.displayColor()
            // Largeur d'une colonne = largeur de la grille divisée par le nombre de colonnes de la grappe.
            val colWidth = gridWidth / p.columnCount
            Column(
                Modifier
                    // Position calculée par DayLayout (colonne) et par l'heure de début (y).
                    .offset(x = labelWidth + colWidth * p.column + 2.dp, y = y(e.start) + 8.dp)
                    .size(colWidth - 4.dp, (y(e.end) - y(e.start) - 4.dp).coerceAtLeast(24.dp))
                    .riseIn(i + 1)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .background(color.copy(alpha = 0.22f))
                    .then(if (e in critical) Modifier.border(2.dp, colors.conflict, RoundedCornerShape(14.dp)) else Modifier)
                    .clickable { onOpen(e) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(e.title, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${formatTime(e.start)} – ${formatTime(e.end)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOf(e.kind.label(), e.subtitle).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
            // Résumé : heures occupées, plus le nombre de conflits s'il y en a.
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
            // Jour sélectionné = fond plein ; aujourd'hui (non sélectionné) = simple contour.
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
                Text(day.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge, color = textColor)
                Spacer(Modifier.height(4.dp))
                // Couleur du point : rouge (conflit) a priorité sur orange (surcharge), puis couleur normale.
                val dotColor = when {
                    day.hasConflict -> PlanoraColors.current.conflict
                    day.isOverloaded -> PlanoraColors.current.work
                    day.eventCount > 0 -> if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                }
                Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            }
        }
    }
}
