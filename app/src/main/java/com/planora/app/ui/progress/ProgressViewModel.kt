/*
 * Fichier : ProgressViewModel.kt
 * Couche : présentation (ViewModel de l'écran Progrès).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.repository.FocusRepository
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.ProgressCalculator
import com.planora.app.domain.ProgressSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

/** Progression d'un cours : tâches terminées / total. */
data class CourseProgress(val name: String, val colorArgb: Long, val done: Int, val total: Int) {
    /** Part des tâches terminées, de 0 à 1. */
    val ratio: Float get() = if (total == 0) 0f else done.toFloat() / total
}

/** État de l'écran Progrès : résumé global et progression par cours. */
data class ProgressUiState(
    val summary: ProgressSummary? = null,
    val courses: List<CourseProgress> = emptyList()
)

/** ViewModel du suivi de progression. */
class ProgressViewModel(
    scheduleRepository: ScheduleRepository,
    taskRepository: TaskRepository,
    focusRepository: FocusRepository
) : ViewModel() {

    /** État de l'écran, recalculé dès qu'un cours, une tâche ou une séance change. */
    val uiState: StateFlow<ProgressUiState> = combine(
        scheduleRepository.courses,
        taskRepository.tasks,
        focusRepository.sessions
    ) { courses, tasks, sessions ->
        // Un cours peut avoir plusieurs plages horaires : on regroupe par nom.
        val byName = courses.groupBy { it.name }
        val courseProgress = byName.map { (name, entries) ->
            val ids = entries.map { it.id }.toSet()
            val courseTasks = tasks.filter { it.courseId in ids }
            CourseProgress(name, entries.first().colorArgb, courseTasks.count { it.isCompleted }, courseTasks.size)
        // Seuls les cours qui ont des tâches sont affichés, du moins avancé au plus avancé.
        }.filter { it.total > 0 }.sortedBy { it.ratio }
        ProgressUiState(ProgressCalculator.summarize(tasks, sessions, LocalDate.now()), courseProgress)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())
}
