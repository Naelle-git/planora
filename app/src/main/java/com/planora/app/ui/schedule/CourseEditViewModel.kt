/*
 * Fichier : CourseEditViewModel.kt
 * Couche : présentation (ViewModel du formulaire de cours).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.domain.InputValidator
import com.planora.app.ui.navigation.Routes
import com.planora.app.ui.theme.CourseColorChoices
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

/** Contenu du formulaire de cours, avec des valeurs par défaut pour un nouveau cours. */
data class CourseForm(
    val name: String = "",
    val code: String = "",
    val teacher: String = "",
    val room: String = "",
    val colorArgb: Long = CourseColorChoices.first(),
    val dayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val startTime: LocalTime = LocalTime.of(8, 30),
    val endTime: LocalTime = LocalTime.of(11, 30)
)

/** ViewModel du formulaire de cours (ajout, modification, suppression). */
class CourseEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ScheduleRepository
) : ViewModel() {
    /** Id reçu dans la route de navigation (0 = nouveau cours). */
    private val courseId: Long = savedStateHandle[Routes.ARG_ID] ?: 0L
    /** Vrai pour un ajout, faux pour une modification. */
    val isNew = courseId == 0L

    /** Formulaire en cours ; mutableStateOf provoque la recomposition de l'écran à chaque changement. */
    var form by mutableStateOf(CourseForm())
        private set
    /** Erreur du champ « nom » (null si valide). */
    var nameError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Erreur des heures (fin avant début). */
    var timeError by mutableStateOf<InputValidator.Error?>(null)
        private set
    /** Passe à vrai quand l'écran doit se fermer. */
    var isFinished by mutableStateOf(false)
        private set

    /** Cours tel qu'il était dans la base (null pour un nouveau cours). */
    private var original: CourseEntity? = null

    init {
        // Modification : on charge le cours existant dans le formulaire.
        if (!isNew) viewModelScope.launch {
            repository.getCourse(courseId)?.let { c ->
                original = c
                form = CourseForm(c.name, c.code, c.teacher, c.room, c.colorArgb, c.dayOfWeek, c.startTime, c.endTime)
            }
        }
    }

    /** Applique la modification [transform] au formulaire et revalide en direct. */
    fun update(transform: (CourseForm) -> CourseForm) {
        form = transform(form)
        if (nameError != null) nameError = InputValidator.validateRequired(form.name)
        timeError = InputValidator.validateTimeRange(form.startTime, form.endTime)
    }

    /** Valide, nettoie les textes (InputValidator.sanitize) puis enregistre le cours. */
    fun save() {
        nameError = InputValidator.validateRequired(form.name)
        timeError = InputValidator.validateTimeRange(form.startTime, form.endTime)
        if (nameError != null || timeError != null) return
        val course = CourseEntity(
            id = original?.id ?: 0,
            name = InputValidator.sanitize(form.name, InputValidator.MAX_TITLE_LENGTH),
            code = InputValidator.sanitize(form.code, InputValidator.MAX_SHORT_LENGTH),
            teacher = InputValidator.sanitize(form.teacher, InputValidator.MAX_SHORT_LENGTH),
            room = InputValidator.sanitize(form.room, InputValidator.MAX_SHORT_LENGTH),
            colorArgb = form.colorArgb,
            dayOfWeek = form.dayOfWeek,
            startTime = form.startTime,
            endTime = form.endTime
        )
        viewModelScope.launch {
            repository.saveCourse(course)
            isFinished = true
        }
    }

    /** Supprime le cours ouvert (les tâches liées sont conservées, sans cours). */
    fun delete() {
        val course = original ?: return
        viewModelScope.launch {
            repository.deleteCourse(course)
            isFinished = true
        }
    }
}
