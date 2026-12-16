/*
 * Fichier : Routes.kt
 * Couche : présentation (navigation).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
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
    /** Route de l'écran Accueil (tableau de bord). */
    const val DASHBOARD = "dashboard"
    /** Route de l'écran Planning hebdomadaire. */
    const val PLANNING = "planning"
    /** Route de la liste des tâches. */
    const val TASKS = "tasks"
    /** Route du minuteur Focus. */
    const val FOCUS = "focus"
    /** Route de l'écran Progrès. */
    const val PROGRESS = "progress"
    /** Route de l'écran Paramètres. */
    const val SETTINGS = "settings"
    /** Route de l'écran « Mon horaire » (cours et quarts). */
    const val SCHEDULE = "schedule"

    /** Nom de l'argument qui transporte l'id de l'élément à modifier. */
    const val ARG_ID = "id"
    /** Nom de l'argument qui transporte une date (en jours depuis 1970). */
    const val ARG_DATE = "date"

    /** Modèle de route de l'écran de modification d'une tâche (arguments facultatifs). */
    const val TASK_EDIT = "task_edit?$ARG_ID={$ARG_ID}&$ARG_DATE={$ARG_DATE}"
    /** Modèle de route de l'écran de modification d'un cours. */
    const val COURSE_EDIT = "course_edit?$ARG_ID={$ARG_ID}"
    /** Modèle de route de l'écran de modification d'un quart de travail. */
    const val SHIFT_EDIT = "shift_edit?$ARG_ID={$ARG_ID}&$ARG_DATE={$ARG_DATE}"

    /** id = 0 : nouvelle tâche. [epochDay] = date proposée par défaut (-1 = aujourd'hui). */
    fun taskEdit(id: Long = 0, epochDay: Long = -1) = "task_edit?$ARG_ID=$id&$ARG_DATE=$epochDay"
    /** Route concrète vers la modification du cours [id] (0 = nouveau cours). */
    fun courseEdit(id: Long = 0) = "course_edit?$ARG_ID=$id"
    /** Route concrète vers la modification du quart [id] (0 = nouveau), avec une date proposée. */
    fun shiftEdit(id: Long = 0, epochDay: Long = -1) = "shift_edit?$ARG_ID=$id&$ARG_DATE=$epochDay"
}

/**
 * Les 5 onglets de la barre de navigation du bas.
 * @property route route ouverte par l'onglet
 * @property labelRes texte traduit de l'onglet
 * @property selectedIcon icône pleine (onglet actif)
 * @property icon icône en contour (onglet inactif)
 */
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
