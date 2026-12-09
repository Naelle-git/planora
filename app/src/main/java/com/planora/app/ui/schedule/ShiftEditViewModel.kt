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
    private val shiftId: Long = savedStateHandle[Routes.ARG_ID] ?: 0L
    val isNew = shiftId == 0L

    var form by mutableStateOf(ShiftForm())
        private set
    var employerError by mutableStateOf<InputValidator.Error?>(null)
        private set
    var timeError by mutableStateOf<InputValidator.Error?>(null)
        private set
    var isFinished by mutableStateOf(false)
        private set

    private var original: WorkShiftEntity? = null
    private var exams: List<TaskEntity> = emptyList()

    init {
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

    fun update(transform: (ShiftForm) -> ShiftForm) {
        form = transform(form)
        if (employerError != null) employerError = InputValidator.validateRequired(form.employer)
        timeError = InputValidator.validateTimeRange(form.startTime, form.endTime)
    }

    /** Examens qui tomberaient pendant ce quart. */
    fun conflictingExams(): List<TaskEntity> {
        val draft = WorkShiftEntity(employer = "", date = form.date, startTime = form.startTime,
            endTime = form.endTime, repeatsWeekly = form.repeatsWeekly)
        val horizon = form.date.plusWeeks(8)
        return exams.filter { exam ->
            !exam.dueDate.isAfter(horizon) && draft.occursOn(exam.dueDate) &&
                TimeMath.overlaps(exam.dueTime, exam.endTime, form.startTime, form.endTime)
        }
    }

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

    fun delete() {
        val shift = original ?: return
        viewModelScope.launch {
            repository.deleteShift(shift)
            isFinished = true
        }
    }
}
