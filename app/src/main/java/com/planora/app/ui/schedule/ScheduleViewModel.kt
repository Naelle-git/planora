package com.planora.app.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.WorkShiftEntity
import com.planora.app.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** ViewModel de l'écran « Mon horaire » : listes des cours et des quarts de travail. */
class ScheduleViewModel(repository: ScheduleRepository) : ViewModel() {
    val courses: StateFlow<List<CourseEntity>> =
        repository.courses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val shifts: StateFlow<List<WorkShiftEntity>> =
        repository.shifts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
