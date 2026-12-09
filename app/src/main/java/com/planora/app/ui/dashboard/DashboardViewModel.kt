package com.planora.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.demo.DemoData
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.repository.FocusRepository
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.Conflict
import com.planora.app.domain.ConflictDetector
import com.planora.app.domain.OverloadDay
import com.planora.app.domain.ProgressCalculator
import com.planora.app.domain.ProgressSummary
import com.planora.app.domain.ScheduleEvent
import com.planora.app.domain.TaskPrioritizer
import com.planora.app.domain.WeeklyPlanner
import com.planora.app.media.SoundPlayer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Tout ce que le tableau de bord affiche. */
data class DashboardUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val todayEvents: List<ScheduleEvent> = emptyList(),
    val weekConflicts: List<Conflict> = emptyList(),
    val overloadedDays: List<OverloadDay> = emptyList(),
    val nextTask: TaskEntity? = null,
    val upcomingTasks: List<TaskEntity> = emptyList(),
    val coursesById: Map<Long, CourseEntity> = emptyMap(),
    val progress: ProgressSummary? = null,
    val hasNoData: Boolean = false
)

/**
 * ViewModel du tableau de bord.
 * Il combine (operator `combine`) cinq flux de données réactifs : dès qu'une donnée change
 * dans la base, l'écran est recalculé automatiquement. Les calculs se font hors du fil principal
 * grâce aux coroutines de `viewModelScope`.
 */
class DashboardViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val taskRepository: TaskRepository,
    focusRepository: FocusRepository,
    settingsRepository: SettingsRepository,
    private val soundPlayer: SoundPlayer
) : ViewModel() {

    private var soundEnabled = true

    val uiState: StateFlow<DashboardUiState> = combine(
        scheduleRepository.courses,
        scheduleRepository.shifts,
        taskRepository.tasks,
        focusRepository.sessions,
        settingsRepository.settings
    ) { courses, shifts, tasks, sessions, settings ->
        soundEnabled = settings.soundEnabled
        val today = LocalDate.now()
        val week = WeeklyPlanner.eventsForWeek(WeeklyPlanner.weekStart(today), courses, shifts, tasks)
        DashboardUiState(
            isLoading = false,
            today = today,
            todayEvents = week[today].orEmpty(),
            // On ne garde que les conflits d'aujourd'hui et des jours suivants de la semaine.
            weekConflicts = ConflictDetector.detectForWeek(week).filter { !it.date.isBefore(today) },
            overloadedDays = ConflictDetector.overloadedDays(week, settings.dailyLoadLimitHours)
                .filter { !it.date.isBefore(today) },
            nextTask = TaskPrioritizer.nextBest(tasks, today),
            upcomingTasks = tasks.filter { !it.isCompleted }.sortedWith(compareBy({ it.dueDate }, { it.dueTime })).take(4),
            coursesById = courses.associateBy { it.id },
            progress = ProgressCalculator.summarize(tasks, sessions, today),
            hasNoData = courses.isEmpty() && shifts.isEmpty() && tasks.isEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setCompleted(task: TaskEntity, completed: Boolean) {
        viewModelScope.launch {
            taskRepository.setCompleted(task, completed)
            if (completed && soundEnabled) soundPlayer.play(SoundPlayer.Sound.TASK_DONE)
        }
    }

    /** Charge les données de démonstration (seulement si l'application est vide). */
    fun loadDemoData() {
        viewModelScope.launch {
            if (scheduleRepository.courseCount() == 0) {
                DemoData.load(scheduleRepository, taskRepository)
            }
        }
    }
}
