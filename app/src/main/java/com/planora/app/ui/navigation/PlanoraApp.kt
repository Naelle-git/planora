/*
 * Fichier : PlanoraApp.kt
 * Couche : présentation (navigation entre les écrans avec Navigation Compose).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.planora.app.ui.dashboard.DashboardScreen
import com.planora.app.ui.focus.FocusScreen
import com.planora.app.ui.planning.PlanningScreen
import com.planora.app.ui.progress.ProgressScreen
import com.planora.app.ui.schedule.CourseEditScreen
import com.planora.app.ui.schedule.ScheduleScreen
import com.planora.app.ui.schedule.ShiftEditScreen
import com.planora.app.ui.settings.SettingsScreen
import com.planora.app.ui.tasks.TaskEditScreen
import com.planora.app.ui.tasks.TasksScreen

/**
 * Racine de l'interface : barre de navigation du bas + graphe de navigation (NavHost).
 * La barre du bas n'est visible que sur les 5 écrans principaux.
 */
@Composable
fun PlanoraApp(navController: NavHostController = rememberNavController()) {
    // Route de l'écran affiché, pour savoir quel onglet surligner et s'il faut montrer la barre du bas.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        // Barre de navigation du bas : un bouton par onglet principal.
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    TopLevelDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTopLevel(dest.route) },
                            icon = { Icon(if (selected) dest.selectedIcon else dest.icon, contentDescription = null) },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Graphe de navigation : associe chaque route à son écran.
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            // Les écrans de premier niveau gèrent eux-mêmes la marge du haut ; on applique celle du bas.
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            // Les écrans reçoivent des fonctions de navigation (lambdas) au lieu du NavController : ils restent indépendants.
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onOpenTask = { navController.navigate(Routes.taskEdit(it)) },
                    onAddTask = { navController.navigate(Routes.taskEdit()) },
                    onOpenPlanning = { navController.navigateToTopLevel(Routes.PLANNING) },
                    onOpenTasks = { navController.navigateToTopLevel(Routes.TASKS) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenSchedule = { navController.navigate(Routes.SCHEDULE) }
                )
            }
            composable(Routes.PLANNING) {
                PlanningScreen(
                    onOpenCourse = { navController.navigate(Routes.courseEdit(it)) },
                    onOpenShift = { navController.navigate(Routes.shiftEdit(it)) },
                    onOpenTask = { navController.navigate(Routes.taskEdit(it)) },
                    onAddCourse = { navController.navigate(Routes.courseEdit()) },
                    onAddShift = { date -> navController.navigate(Routes.shiftEdit(epochDay = date.toEpochDay())) },
                    onAddTask = { date -> navController.navigate(Routes.taskEdit(epochDay = date.toEpochDay())) },
                    onManageSchedule = { navController.navigate(Routes.SCHEDULE) }
                )
            }
            composable(Routes.TASKS) {
                TasksScreen(
                    onOpenTask = { navController.navigate(Routes.taskEdit(it)) },
                    onAddTask = { navController.navigate(Routes.taskEdit()) }
                )
            }
            composable(Routes.FOCUS) { FocusScreen() }
            composable(Routes.PROGRESS) { ProgressScreen() }
            composable(Routes.SETTINGS) { SettingsScreen(onBack = navController::popBackStack) }
            composable(Routes.SCHEDULE) {
                ScheduleScreen(
                    onBack = navController::popBackStack,
                    onOpenCourse = { navController.navigate(Routes.courseEdit(it)) },
                    onOpenShift = { navController.navigate(Routes.shiftEdit(it)) },
                    onAddCourse = { navController.navigate(Routes.courseEdit()) },
                    onAddShift = { navController.navigate(Routes.shiftEdit()) }
                )
            }
            // Écrans de modification : les arguments facultatifs (id, date) sont lus par le ViewModel via SavedStateHandle.
            composable(
                Routes.TASK_EDIT,
                arguments = listOf(
                    navArgument(Routes.ARG_ID) { type = NavType.LongType; defaultValue = 0L },
                    navArgument(Routes.ARG_DATE) { type = NavType.LongType; defaultValue = -1L }
                )
            ) { TaskEditScreen(onDone = navController::popBackStack) }
            composable(
                Routes.COURSE_EDIT,
                arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType; defaultValue = 0L })
            ) { CourseEditScreen(onDone = navController::popBackStack) }
            composable(
                Routes.SHIFT_EDIT,
                arguments = listOf(
                    navArgument(Routes.ARG_ID) { type = NavType.LongType; defaultValue = 0L },
                    navArgument(Routes.ARG_DATE) { type = NavType.LongType; defaultValue = -1L }
                )
            ) { ShiftEditScreen(onDone = navController::popBackStack) }
        }
    }
}

/**
 * Navigue vers un onglet principal sans empiler les écrans :
 * on revient au départ du graphe, on évite les doublons et on restaure l'état de l'onglet.
 */
private fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
