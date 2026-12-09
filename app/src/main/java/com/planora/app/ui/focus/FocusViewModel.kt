package com.planora.app.ui.focus

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.repository.FocusRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.media.SoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil

/** Phase du minuteur : concentration ou pause (technique Pomodoro). */
enum class FocusPhase { FOCUS, BREAK }

data class FocusUiState(
    val phase: FocusPhase = FocusPhase.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val selectedTaskId: Long? = null,
    val completedSessions: Int = 0
) {
    /** Avancement de 0 (début) à 1 (terminé), pour l'anneau de progression. */
    val progress: Float get() = if (totalSeconds == 0) 0f else 1f - remainingSeconds.toFloat() / totalSeconds
    val hasStarted: Boolean get() = remainingSeconds < totalSeconds
}

/**
 * Minuteur d'étude (Pomodoro) basé sur les coroutines.
 *
 * Fil d'exécution : une coroutine lancée dans `viewModelScope` « tique » 4 fois par seconde avec `delay()`,
 * qui suspend sans bloquer le fil principal. Le temps restant est recalculé à partir de l'horloge
 * système (`elapsedRealtime`) : le minuteur reste juste même si une itération est retardée.
 * À la fin : son, enregistrement de la séance dans la base de données, passage à la phase suivante.
 */
class FocusViewModel(
    taskRepository: TaskRepository,
    private val focusRepository: FocusRepository,
    private val settingsRepository: SettingsRepository,
    private val soundPlayer: SoundPlayer
) : ViewModel() {

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    /** Tâches non terminées que l'on peut associer à la séance. */
    val openTasks: StateFlow<List<TaskEntity>> = taskRepository.tasks
        .map { tasks -> tasks.filter { !it.isCompleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var timerJob: Job? = null
    private var phaseStartedAtMillis: Long = 0L

    init {
        // Durée initiale selon les préférences de l'utilisateur.
        viewModelScope.launch { resetPhase(FocusPhase.FOCUS) }
    }

    fun selectTask(taskId: Long?) = _state.update { it.copy(selectedTaskId = taskId) }

    fun start() {
        if (_state.value.isRunning) return
        if (!_state.value.hasStarted) phaseStartedAtMillis = System.currentTimeMillis()
        _state.update { it.copy(isRunning = true) }
        val endAt = SystemClock.elapsedRealtime() + _state.value.remainingSeconds * 1000L
        timerJob = viewModelScope.launch {
            while (isActive) {
                val remaining = ceil((endAt - SystemClock.elapsedRealtime()) / 1000.0).toInt().coerceAtLeast(0)
                _state.update { it.copy(remainingSeconds = remaining) }
                if (remaining == 0) {
                    onPhaseFinished()
                    break
                }
                delay(250)
            }
        }
    }

    fun pause() {
        timerJob?.cancel()
        _state.update { it.copy(isRunning = false) }
    }

    /** Arrête la phase. Une séance de concentration d'au moins 1 minute est quand même enregistrée. */
    fun stop() {
        pause()
        val s = _state.value
        if (s.phase == FocusPhase.FOCUS) {
            val studied = (s.totalSeconds - s.remainingSeconds) / 60
            if (studied >= 1) viewModelScope.launch { focusRepository.record(s.selectedTaskId, phaseStartedAtMillis, studied) }
        }
        viewModelScope.launch { resetPhase(s.phase) }
    }

    /** Passe directement à la phase suivante (ex. sauter la pause). */
    fun skip() {
        pause()
        viewModelScope.launch {
            resetPhase(if (_state.value.phase == FocusPhase.FOCUS) FocusPhase.BREAK else FocusPhase.FOCUS)
        }
    }

    private suspend fun onPhaseFinished() {
        val s = _state.value
        val settings = settingsRepository.settings.first()
        if (s.phase == FocusPhase.FOCUS) {
            focusRepository.record(s.selectedTaskId, phaseStartedAtMillis, s.totalSeconds / 60)
            if (settings.soundEnabled) soundPlayer.play(SoundPlayer.Sound.FOCUS_DONE)
            _state.update { it.copy(isRunning = false, completedSessions = it.completedSessions + 1) }
            resetPhase(FocusPhase.BREAK)
        } else {
            if (settings.soundEnabled) soundPlayer.play(SoundPlayer.Sound.BREAK_DONE)
            _state.update { it.copy(isRunning = false) }
            resetPhase(FocusPhase.FOCUS)
        }
    }

    private suspend fun resetPhase(phase: FocusPhase) {
        val settings = settingsRepository.settings.first()
        val seconds = (if (phase == FocusPhase.FOCUS) settings.focusMinutes else settings.breakMinutes) * 60
        _state.update { it.copy(phase = phase, totalSeconds = seconds, remainingSeconds = seconds, isRunning = false) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
