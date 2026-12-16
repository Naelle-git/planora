/*
 * Fichier : ShiftEditViewModel.kt
 * Couche : présentation (ViewModel du formulaire de quart de travail).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import com.planora.app.data.local.entity.WorkShiftEntity
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.InputValidator
import com.planora.app.domain.TimeMath
import com.planora.app.ui.navigation.Routes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/** Contenu du formulaire de quart de travail (par défaut : aujourd'hui, de 17 h à 21 h). */
data class ShiftForm(
    val employer: String = "",
    val position: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.of(17, 0),
    val endTime: LocalTime = LocalTime.of(21, 0),
    val repeatsWeekly: Boolean = false,
    val notes: String = ""
)

/**
 * ViewModel du formulaire de quart de travail.
 * Il avertit si le quart chevauche un examen déjà enregistré (dans les 8 prochaines semaines).
 */
class ShiftEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ScheduleRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {
    /** Id reçu dans la route (0 = nouveau quart). */
    private val shiftId: Long = savedStateHandle[Routes.ARG_ID] ?: 0L
    /** Vrai pour un ajout. */
    val isNew = shiftId == 0L

    /** Formulaire observé par l'écran. */
    var form by mutableStateOf(ShiftForm())
        private set
    /** Erreur du champ « employeur ». */
    var employerError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Erreur des heures. */
    var timeError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Passe à vrai quand l'écran doit se fermer. */
    var isFinished by mutableStateOf(false)
        private set

    /** Quart d'origine (null pour un ajout). */
    private var original: WorkShiftEntity? = null
    /** Examens non terminés, chargés une fois pour l'avertissement de conflit. */
    private var exams: List<TaskEntity> = emptyList()

    init {
        // Date proposée par le planning (jour touché), si elle est fournie.
        val requestedDate: Long = savedStateHandle[Routes.ARG_DATE] ?: -1L
        if (requestedDate >= 0) form = form.copy(date = LocalDate.ofEpochDay(requestedDate))
        viewModelScope.launch {
            exams = taskRepository.tasks.first().filter { it.type == TaskType.EXAM && !it.isCompleted }
            if (!isNew) repository.getShift(shiftId)?.let { s ->
                original = s
                form = ShiftForm(s.employer, s.position, s.date, s.startTime, s.endTime, s.repeatsWeekly, s.notes)
            }
        }
    }

    /** Applique [transform] au formulaire puis revalide. */
    fun update(transform: (ShiftForm) -> ShiftForm) {
        form = transform(form)
        if (employerError != null) employerError = InputValidator.validateRequired(form.employer)
        timeError = InputValidator.validateTimeRange(form.startTime, form.endTime)
    }

    /** Examens qui tomberaient pendant ce quart. */
    fun conflictingExams(): List<TaskEntity> {
        // Quart « brouillon » construit à partir du formulaire, pour réutiliser occursOn.
        val draft = WorkShiftEntity(employer = "", date = form.date, startTime = form.startTime,
            endTime = form.endTime, repeatsWeekly = form.repeatsWeekly)
        val horizon = form.date.plusWeeks(8)
        return exams.filter { exam ->
            !exam.dueDate.isAfter(horizon) && draft.occursOn(exam.dueDate) &&
                TimeMath.overlaps(exam.dueTime, exam.endTime, form.startTime, form.endTime)
        }
    }

    /** Valide, nettoie et enregistre le quart. */
    fun save() {
        employerError = InputValidator.validateRequired(form.employer)
        timeError = InputValidator.validateTimeRange(form.startTime, form.endTime)
        if (employerError != null || timeError != null) return
        val shift = WorkShiftEntity(
            id = original?.id ?: 0,
            employer = InputValidator.sanitize(form.employer, InputValidator.MAX_SHORT_LENGTH),
            position = InputValidator.sanitize(form.position, InputValidator.MAX_SHORT_LENGTH),
            date = form.date,
            startTime = form.startTime,
            endTime = form.endTime,
            repeatsWeekly = form.repeatsWeekly,
            notes = InputValidator.sanitize(form.notes)
        )
        viewModelScope.launch {
            repository.saveShift(shift)
            isFinished = true
        }
    }

    /** Supprime le quart ouvert. */
    fun delete() {
        val shift = original ?: return
        viewModelScope.launch {
            repository.deleteShift(shift)
            isFinished = true
        }
    }
}
