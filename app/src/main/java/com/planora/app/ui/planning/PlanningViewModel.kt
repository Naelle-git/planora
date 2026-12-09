package com.planora.app.ui.planning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.WorkShiftEntity
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.prefs.UserSettings
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.Conflict
import com.planora.app.domain.ConflictDetector
import com.planora.app.domain.ScheduleEvent
import com.planora.app.domain.WeeklyPlanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/** Résumé d'une journée pour la rangée des 7 jours. */
data class DaySummary(
    val date: LocalDate,
    val eventCount: Int,
    val busyMinutes: Int,
    val hasConflict: Boolean,
    val isOverloaded: Boolean
)

data class PlanningUiState(
    val weekStart: LocalDate = WeeklyPlanner.weekStart(LocalDate.now()),
    val selectedDay: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val days: List<DaySummary> = emptyList(),
    val events: List<ScheduleEvent> = emptyList(),
    val conflicts: List<Conflict> = emptyList(),
    val weekBusyMinutes: Int = 0,
    val weekConflictCount: Int = 0
)

/** Données brutes de la base, regroupées pour pouvoir les combiner avec la sélection. */
private data class Snapshot(
    val courses: List<CourseEntity>,
    val shifts: List<WorkShiftEntity>,
    val tasks: List<TaskEntity>,
    val settings: UserSettings
)

/**
 * ViewModel du planning hebdomadaire : construit la semaine affichée, détecte les conflits
 * et réagit aux changements de semaine ou de jour sélectionné.
 */
class PlanningViewModel(
    scheduleRepository: ScheduleRepository,
    taskRepository: TaskRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val selectedDay = MutableStateFlow(LocalDate.now())

    private val snapshot = combine(
        scheduleRepository.courses,
        scheduleRepository.shifts,
        taskRepository.tasks,
        settingsRepository.settings,
        ::Snapshot
    )

    val uiState: StateFlow<PlanningUiState> = combine(snapshot, selectedDay) { data, day ->
        val monday = WeeklyPlanner.weekStart(day)
        val week = WeeklyPlanner.eventsForWeek(monday, data.courses, data.shifts, data.tasks)
        val conflicts = ConflictDetector.detectForWeek(week)
        val overloaded = ConflictDetector.overloadedDays(week, data.settings.dailyLoadLimitHours).map { it.date }.toSet()
        PlanningUiState(
            weekStart = monday,
            selectedDay = day,
            today = LocalDate.now(),
            days = week.map { (date, events) ->
                DaySummary(
                    date = date,
                    eventCount = events.size,
                    busyMinutes = WeeklyPlanner.busyMinutes(events),
                    hasConflict = conflicts.any { it.date == date },
                    isOverloaded = date in overloaded
                )
            },
            events = week[day].orEmpty(),
            conflicts = conflicts.filter { it.date == day },
            weekBusyMinutes = week.values.sumOf { WeeklyPlanner.busyMinutes(it) },
            weekConflictCount = conflicts.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanningUiState())

    fun selectDay(day: LocalDate) = selectedDay.update { day }
    fun previousWeek() = selectedDay.update { it.minusWeeks(1) }
    fun nextWeek() = selectedDay.update { it.plusWeeks(1) }
    fun goToToday() = selectedDay.update { LocalDate.now() }
}
