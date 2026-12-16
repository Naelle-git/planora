/*
 * Fichier : TasksViewModel.kt
 * Couche : présentation (ViewModel de la liste des tâches).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.TaskPrioritizer
import com.planora.app.media.SoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Filtre d'affichage de la liste. */
enum class TaskFilter { TODO, DONE, ALL }

/** Ordre de tri : intelligent (score de priorité) ou par date limite. */
enum class TaskSort { SMART, DATE }

/**
 * État de la liste.
 * @property tasks tâches filtrées et triées, prêtes à afficher
 * @property coursesById cours par id
 * @property filter filtre actif
 * @property sort tri actif
 * @property query texte recherché
 * @property totalCount nombre total de tâches (avant filtre)
 */
data class TasksUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val coursesById: Map<Long, CourseEntity> = emptyMap(),
    val filter: TaskFilter = TaskFilter.TODO,
    val sort: TaskSort = TaskSort.SMART,
    val query: String = "",
    val today: LocalDate = LocalDate.now(),
    val totalCount: Int = 0
)

/** Les choix de l'utilisateur dans l'écran (filtre, tri, recherche). */
private data class ListOptions(val filter: TaskFilter, val sort: TaskSort, val query: String)

/** ViewModel de la liste des tâches : filtrage, tri, recherche et cochage. */
class TasksViewModel(
    scheduleRepository: ScheduleRepository,
    private val taskRepository: TaskRepository,
    settingsRepository: SettingsRepository,
    private val soundPlayer: SoundPlayer
) : ViewModel() {

    /** Choix courants de l'utilisateur ; les modifier recalcule la liste. */
    private val options = MutableStateFlow(ListOptions(TaskFilter.TODO, TaskSort.SMART, ""))
    /** Copie locale du réglage des sons. */
    private var soundEnabled = true

    /** Liste affichée, recalculée quand les tâches, les cours, les préférences ou les options changent. */
    val uiState: StateFlow<TasksUiState> = combine(
        taskRepository.tasks,
        scheduleRepository.courses,
        settingsRepository.settings,
        options
    ) { tasks, courses, settings, opts ->
        soundEnabled = settings.soundEnabled
        val today = LocalDate.now()
        val coursesById = courses.associateBy { it.id }
        val query = opts.query.trim()
        // 1. Filtre (à faire, terminées, toutes).
        val filtered = tasks
            .filter {
                when (opts.filter) {
                    TaskFilter.TODO -> !it.isCompleted
                    TaskFilter.DONE -> it.isCompleted
                    TaskFilter.ALL -> true
                }
            }
            // 2. Recherche dans le titre, la description et le nom du cours, sans tenir compte des majuscules.
            .filter { task ->
                query.isEmpty() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true) ||
                    task.courseId?.let(coursesById::get)?.name?.contains(query, ignoreCase = true) == true
            }
        // 3. Tri : terminées par date de fin ; sinon score intelligent ; sinon date limite.
        val sorted = when {
            opts.filter == TaskFilter.DONE -> filtered.sortedByDescending { it.completedAtMillis ?: 0L }
            opts.sort == TaskSort.SMART -> TaskPrioritizer.rank(filtered, today) + filtered.filter { it.isCompleted }
            else -> filtered.sortedWith(compareBy({ it.isCompleted }, { it.dueDate }, { it.dueTime }))
        }
        TasksUiState(sorted, coursesById, opts.filter, opts.sort, opts.query, today, tasks.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    /** Change le filtre. */
    fun setFilter(filter: TaskFilter) = options.update { it.copy(filter = filter) }
    /** Change l'ordre de tri. */
    fun setSort(sort: TaskSort) = options.update { it.copy(sort = sort) }
    /** Change le texte recherché (limité à 60 caractères). */
    fun setQuery(query: String) = options.update { it.copy(query = query.take(60)) }

    /** Coche ou décoche une tâche et joue un son si elle est terminée. */
    fun setCompleted(task: TaskEntity, completed: Boolean) {
        viewModelScope.launch {
            taskRepository.setCompleted(task, completed)
            if (completed && soundEnabled) soundPlayer.play(SoundPlayer.Sound.TASK_DONE)
        }
    }

    /** Suppression avec possibilité d'annuler : on garde une copie de la tâche. */
    private var lastDeleted: TaskEntity? = null

    /** Supprime [task] en gardant une copie pour « Annuler ». La photo, elle, est effacée. */
    fun delete(task: TaskEntity) {
        viewModelScope.launch {
            lastDeleted = task.copy(imagePath = null)
            taskRepository.deleteTask(task)
        }
    }

    /** Annule la dernière suppression en recréant la tâche (nouvel id). */
    fun undoDelete() {
        val task = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch { taskRepository.saveTask(task.copy(id = 0)) }
    }
}
