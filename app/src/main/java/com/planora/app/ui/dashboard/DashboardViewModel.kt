/*
 * Fichier : DashboardViewModel.kt
 * Couche : présentation (ViewModel de l'écran Accueil, patron MVVM).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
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

/**
 * Tout ce que le tableau de bord affiche.
 * @property isLoading vrai tant que les premières données ne sont pas arrivées
 * @property todayEvents événements d'aujourd'hui, triés par heure
 * @property weekConflicts conflits d'aujourd'hui et des jours restants de la semaine
 * @property overloadedDays journées restantes qui dépassent la limite d'heures
 * @property nextTask tâche conseillée par l'algorithme de priorité
 * @property upcomingTasks 4 prochaines échéances
 * @property coursesById cours par id, pour afficher le nom du cours d'une tâche
 * @property progress résumé de la progression de la semaine
 * @property hasNoData vrai si l'application est vide (affiche l'accueil du premier lancement)
 */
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

    /** Copie locale du réglage « sons activés », mise à jour à chaque émission des préférences. */
    private var soundEnabled = true

    /** État de l'écran, recalculé à chaque modification de la base ou des préférences. */
    val uiState: StateFlow<DashboardUiState> = combine(
        scheduleRepository.courses,
        scheduleRepository.shifts,
        taskRepository.tasks,
        focusRepository.sessions,
        settingsRepository.settings
    ) { courses, shifts, tasks, sessions, settings ->
        soundEnabled = settings.soundEnabled
        // Les algorithmes du domaine sont appelés ici : planning, conflits, surcharge, priorité, progression.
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

    /** Coche ou décoche [task] ; joue le petit son de réussite si les sons sont activés. */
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
