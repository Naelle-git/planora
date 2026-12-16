/*
 * Fichier : TaskEditViewModel.kt
 * Couche : présentation (ViewModel du formulaire de tâche).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.tasks

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import com.planora.app.data.local.entity.WorkShiftEntity
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.InputValidator
import com.planora.app.domain.TimeMath
import com.planora.app.media.ImageStorage
import com.planora.app.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/** Contenu du formulaire de tâche, modifié champ par champ. */
data class TaskForm(
    val title: String = "",
    val description: String = "",
    val type: TaskType = TaskType.HOMEWORK,
    val priority: Priority = Priority.MEDIUM,
    val courseId: Long? = null,
    val dueDate: LocalDate = LocalDate.now().plusDays(1),
    val dueTime: LocalTime = LocalTime.of(23, 59),
    val durationText: String = "60",
    val reminderEnabled: Boolean = true,
    val imagePath: String? = null
)

/**
 * ViewModel du formulaire d'ajout/modification d'une tâche.
 * - charge la tâche existante (id > 0) ;
 * - valide les champs avant l'enregistrement ;
 * - avertit EN DIRECT si un examen tombe pendant un quart de travail ;
 * - importe la photo jointe sur un fil d'arrière-plan.
 */
class TaskEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val scheduleRepository: ScheduleRepository,
    private val taskRepository: TaskRepository,
    private val imageStorage: ImageStorage
) : ViewModel() {

    /** Id reçu dans la route (0 = nouvelle tâche). */
    private val taskId: Long = savedStateHandle[Routes.ARG_ID] ?: 0L
    /** Vrai pour un ajout. */
    val isNew: Boolean = taskId == 0L

    /** Formulaire observé par l'écran. */
    var form by mutableStateOf(TaskForm())
        private set
    /** Erreur du titre. */
    var titleError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Erreur de la durée. */
    var durationError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Vrai si le fichier choisi n'est pas une image valide. */
    var imageError by mutableStateOf(false)
        private set
    /** Vrai pendant l'import d'une photo (affiche un indicateur de chargement). */
    var isImporting by mutableStateOf(false)
        private set
    /** Passe à vrai quand l'écran doit se fermer (enregistrement ou suppression terminés). */
    var isFinished by mutableStateOf(false)
        private set

    /** Tâche d'origine (null pour un ajout). */
    private var original: TaskEntity? = null
    /** Quarts de travail, chargés une fois pour l'avertissement de conflit d'examen. */
    private var shifts: List<WorkShiftEntity> = emptyList()

    /** Cours proposés dans la liste déroulante « Cours ». */
    val courses: StateFlow<List<CourseEntity>> =
        scheduleRepository.courses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Date proposée par le planning, puis chargement des quarts et de la tâche existante.
        val requestedDate: Long = savedStateHandle[Routes.ARG_DATE] ?: -1L
        if (requestedDate >= 0) form = form.copy(dueDate = LocalDate.ofEpochDay(requestedDate))
        viewModelScope.launch {
            shifts = scheduleRepository.allShifts()
            if (!isNew) {
                taskRepository.getTask(taskId)?.let { task ->
                    original = task
                    form = TaskForm(
                        title = task.title,
                        description = task.description,
                        type = task.type,
                        priority = task.priority,
                        courseId = task.courseId,
                        dueDate = task.dueDate,
                        dueTime = task.dueTime,
                        durationText = task.durationMinutes.toString(),
                        reminderEnabled = task.reminderEnabled,
                        imagePath = task.imagePath
                    )
                }
            }
        }
    }

    /** Applique [transform] au formulaire. */
    fun update(transform: (TaskForm) -> TaskForm) {
        form = transform(form)
        // Les erreurs disparaissent dès que l'utilisateur corrige le champ.
        if (titleError != null) titleError = InputValidator.validateRequired(form.title)
        if (durationError != null) durationError = InputValidator.validateDuration(form.durationText.toIntOrNull())
    }

    /** Quand on choisit « Examen », on propose une heure et une durée plus réalistes. */
    fun setType(type: TaskType) = update {
        if (type == TaskType.EXAM && it.type != TaskType.EXAM && it.dueTime == LocalTime.of(23, 59)) {
            it.copy(type = type, dueTime = LocalTime.of(9, 0), durationText = "120")
        } else {
            it.copy(type = type)
        }
    }

    /**
     * Quarts de travail qui chevauchent l'examen saisi (vide si ce n'est pas un examen).
     * Recalculé à chaque recomposition : le calcul est minuscule.
     */
    fun examShiftConflicts(): List<WorkShiftEntity> {
        if (form.type != TaskType.EXAM) return emptyList()
        // Fin de l'examen = début + durée, plafonnée à 23 h 59.
        val minutes = form.durationText.toIntOrNull() ?: return emptyList()
        val endMin = (TimeMath.minutesOfDay(form.dueTime) + minutes).coerceAtMost(23 * 60 + 59)
        val end = LocalTime.of(endMin / 60, endMin % 60)
        return shifts.filter { it.occursOn(form.dueDate) && TimeMath.overlaps(form.dueTime, end, it.startTime, it.endTime) }
    }

    /** Importe la photo [uri] (copie privée et réduite) sur un fil d'arrière-plan. */
    fun attachImage(uri: Uri) {
        viewModelScope.launch {
            isImporting = true
            imageError = false
            val path = imageStorage.importImage(uri)
            isImporting = false
            if (path == null) {
                imageError = true
            } else {
                // Si une photo NON enregistrée remplace une autre, on supprime l'ancienne copie.
                form.imagePath?.takeIf { it != original?.imagePath }?.let { imageStorage.delete(it) }
                form = form.copy(imagePath = path)
            }
        }
    }

    /** Retire la photo du formulaire (et efface la copie si elle n'était pas encore enregistrée). */
    fun removeImage() {
        form.imagePath?.takeIf { it != original?.imagePath }?.let { viewModelScope.launch { imageStorage.delete(it) } }
        form = form.copy(imagePath = null)
    }

    /** Valide le formulaire, nettoie les textes puis enregistre la tâche (et son rappel). */
    fun save() {
        titleError = InputValidator.validateRequired(form.title)
        val duration = form.durationText.toIntOrNull()
        durationError = InputValidator.validateDuration(duration)
        if (titleError != null || durationError != null || duration == null) return

        // On part de la tâche d'origine pour garder id, état terminé et date de création.
        val base = original ?: TaskEntity(title = "", dueDate = form.dueDate)
        val task = base.copy(
            title = InputValidator.sanitize(form.title, InputValidator.MAX_TITLE_LENGTH),
            description = InputValidator.sanitize(form.description),
            type = form.type,
            priority = form.priority,
            courseId = form.courseId,
            dueDate = form.dueDate,
            dueTime = form.dueTime,
            durationMinutes = duration,
            reminderEnabled = form.reminderEnabled,
            imagePath = form.imagePath
        )
        viewModelScope.launch {
            // L'ancienne photo remplacée ou retirée n'est plus utile.
            original?.imagePath?.takeIf { it != task.imagePath }?.let { imageStorage.delete(it) }
            taskRepository.saveTask(task)
            isFinished = true
        }
    }

    /** Supprime la tâche ouverte, son rappel et sa photo. */
    fun delete() {
        val task = original ?: return
        viewModelScope.launch {
            form.imagePath?.takeIf { it != task.imagePath }?.let { imageStorage.delete(it) }
            taskRepository.deleteTask(task)
            isFinished = true
        }
    }

    /** Annuler : on efface une photo importée mais jamais enregistrée. */
    fun discard() {
        form.imagePath?.takeIf { it != original?.imagePath }?.let { viewModelScope.launch { imageStorage.delete(it) } }
    }

    /** Charge la miniature de la photo pour l'aperçu. */
    suspend fun loadThumbnail(path: String) = imageStorage.loadThumbnail(path)
}
