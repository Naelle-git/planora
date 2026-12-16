/*
 * Fichier : ScheduleScreen.kt
 * Couche : présentation (écran Compose « Mon horaire »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.ColorDot
import com.planora.app.ui.components.EmptyState
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.formatMediumDate
import com.planora.app.ui.components.formatTime
import com.planora.app.ui.theme.PlanoraColors

/** « Mon horaire » : gérer les cours (onglet 1) et les quarts de travail (onglet 2). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    onBack: () -> Unit,
    onOpenCourse: (Long) -> Unit,
    onOpenShift: (Long) -> Unit,
    onAddCourse: () -> Unit,
    onAddShift: () -> Unit,
    viewModel: ScheduleViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val shifts by viewModel.shifts.collectAsStateWithLifecycle()
    // Onglet actif (0 = cours, 1 = travail) ; rememberSaveable le conserve après une rotation de l'écran.
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.schedule_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } }
            )
        },
        floatingActionButton = {
            // Le bouton + ajoute un cours ou un quart selon l'onglet affiché.
            FloatingActionButton(onClick = if (tab == 0) onAddCourse else onAddShift) {
                Icon(Icons.Filled.Add, stringResource(if (tab == 0) R.string.action_add_course else R.string.action_add_shift))
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.tab_courses, courses.size)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.tab_work, shifts.size)) })
            }
            val listPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp)
            // Onglet 1 : liste des cours (pastille de couleur, jour, heures, local, code).
            if (tab == 0) {
                if (courses.isEmpty()) {
                    EmptyState(R.drawable.ill_empty_week, stringResource(R.string.courses_empty_title),
                        stringResource(R.string.courses_empty_message), actionLabel = stringResource(R.string.action_add_course), onAction = onAddCourse)
                } else {
                    LazyColumn(contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(courses, key = { it.id }) { course ->
                            PlanoraCard(onClick = { onOpenCourse(course.id) }) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ColorDot(Color(course.colorArgb), size = 14)
                                    Spacer(Modifier.size(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(course.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${dayName(course.dayOfWeek)} · ${formatTime(course.startTime)} – ${formatTime(course.endTime)}" +
                                                (if (course.room.isNotBlank()) " · ${course.room}" else ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (course.code.isNotBlank()) Text(course.code, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            // Onglet 2 : liste des quarts de travail (ponctuels ou hebdomadaires).
            } else {
                if (shifts.isEmpty()) {
                    EmptyState(R.drawable.ill_empty_week, stringResource(R.string.shifts_empty_title),
                        stringResource(R.string.shifts_empty_message), actionLabel = stringResource(R.string.action_add_shift), onAction = onAddShift)
                } else {
                    LazyColumn(contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(shifts, key = { it.id }) { shift ->
                            PlanoraCard(onClick = { onOpenShift(shift.id) }) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ColorDot(PlanoraColors.current.work, size = 14)
                                    Spacer(Modifier.size(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            shift.employer + if (shift.position.isNotBlank()) " · ${shift.position}" else "",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        val whenText = if (shift.repeatsWeekly) {
                                            stringResource(R.string.shift_every, dayName(shift.date.dayOfWeek))
                                        } else {
                                            formatMediumDate(shift.date)
                                        }
                                        Text(
                                            "$whenText · ${formatTime(shift.startTime)} – ${formatTime(shift.endTime)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (shift.repeatsWeekly) {
                                        Icon(Icons.Outlined.Repeat, stringResource(R.string.field_repeats_weekly), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
