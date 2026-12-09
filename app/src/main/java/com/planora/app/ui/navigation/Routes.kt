package com.planora.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.planora.app.R

/** Noms des routes de navigation et constructeurs de routes avec arguments. */
object Routes {
    const val DASHBOARD = "dashboard"
    const val PLANNING = "planning"
    const val TASKS = "tasks"
    const val FOCUS = "focus"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val SCHEDULE = "schedule"

    const val ARG_ID = "id"
    const val ARG_DATE = "date"

    const val TASK_EDIT = "task_edit?$ARG_ID={$ARG_ID}&$ARG_DATE={$ARG_DATE}"
    const val COURSE_EDIT = "course_edit?$ARG_ID={$ARG_ID}"
    const val SHIFT_EDIT = "shift_edit?$ARG_ID={$ARG_ID}&$ARG_DATE={$ARG_DATE}"

    /** id = 0 : nouvelle tâche. [epochDay] = date proposée par défaut (-1 = aujourd'hui). */
    fun taskEdit(id: Long = 0, epochDay: Long = -1) = "task_edit?$ARG_ID=$id&$ARG_DATE=$epochDay"
    fun courseEdit(id: Long = 0) = "course_edit?$ARG_ID=$id"
    fun shiftEdit(id: Long = 0, epochDay: Long = -1) = "shift_edit?$ARG_ID=$id&$ARG_DATE=$epochDay"
}

/** Les 5 onglets de la barre de navigation du bas. */
enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val icon: ImageVector
) {
    DASHBOARD(Routes.DASHBOARD, R.string.nav_dashboard, Icons.Filled.Home, Icons.Outlined.Home),
    PLANNING(Routes.PLANNING, R.string.nav_planning, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    TASKS(Routes.TASKS, R.string.nav_tasks, Icons.Filled.Checklist, Icons.Outlined.Checklist),
    FOCUS(Routes.FOCUS, R.string.nav_focus, Icons.Filled.Timer, Icons.Outlined.Timer),
    PROGRESS(Routes.PROGRESS, R.string.nav_progress, Icons.Filled.Insights, Icons.Outlined.Insights)
}
