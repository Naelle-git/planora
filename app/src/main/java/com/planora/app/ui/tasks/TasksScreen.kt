/*
 * Fichier : TasksScreen.kt
 * Couche : présentation (écran Compose « Tâches »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.EmptyState
import com.planora.app.ui.components.TaskRow
import kotlinx.coroutines.launch

/** Liste des tâches avec filtres, recherche, tri et suppression par balayage (avec annulation). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    onOpenTask: (Long) -> Unit,
    onAddTask: () -> Unit,
    viewModel: TasksViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Hôte des messages temporaires (« Tâche supprimée - Annuler ») et portée de coroutine de l'écran.
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var sortMenuOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    // Textes lus ici car stringResource ne peut être appelé que dans une fonction @Composable.
    val deletedMessage = stringResource(R.string.task_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    /** Supprime la tâche puis affiche un message avec le bouton « Annuler » pendant quelques secondes. */
    fun deleteWithUndo(task: TaskEntity) {
        viewModel.delete(task)
        scope.launch {
            val result = snackbarHost.showSnackbar(deletedMessage, undoLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_tasks)) },
                actions = {
                    // Bouton loupe : ouvre ou ferme la barre de recherche (fermer efface la recherche).
                    IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) viewModel.setQuery("") }) {
                        Icon(if (searchOpen) Icons.Outlined.Close else Icons.Outlined.Search, stringResource(R.string.action_search))
                    }
                    // Bouton de tri et son menu : tri intelligent ou par date limite.
                    IconButton(onClick = { sortMenuOpen = true }) {
                        Icon(Icons.AutoMirrored.Outlined.Sort, stringResource(R.string.action_sort))
                    }
                    DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                        TaskSort.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(stringResource(if (sort == TaskSort.SMART) R.string.sort_smart else R.string.sort_date)) },
                                leadingIcon = { RadioButton(selected = state.sort == sort, onClick = null) },
                                onClick = { viewModel.setSort(sort); sortMenuOpen = false }
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_new_task))
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Barre de recherche, visible seulement si elle est ouverte.
            if (searchOpen) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
            // Pastilles de filtre : À faire, Terminées, Toutes.
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.filter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = {
                            Text(stringResource(when (filter) {
                                TaskFilter.TODO -> R.string.filter_todo
                                TaskFilter.DONE -> R.string.filter_done
                                TaskFilter.ALL -> R.string.filter_all
                            }))
                        }
                    )
                }
            }
            // Liste vide : message différent si l'application n'a aucune tâche ou si le filtre n'en montre aucune.
            if (state.tasks.isEmpty()) {
                EmptyState(
                    imageRes = R.drawable.ill_empty_tasks,
                    title = stringResource(if (state.totalCount == 0) R.string.tasks_empty_title else R.string.tasks_none_here_title),
                    message = stringResource(if (state.totalCount == 0) R.string.tasks_empty_message else R.string.tasks_none_here_message),
                    actionLabel = if (state.totalCount == 0) stringResource(R.string.action_new_task) else null,
                    onAction = if (state.totalCount == 0) onAddTask else null
                )
            } else {
                // LazyColumn ne dessine que les lignes visibles ; key permet d'animer correctement les suppressions.
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        SwipeToDeleteTask(task, onDelete = { deleteWithUndo(task) }) {
                            TaskRow(
                                task = task,
                                course = task.courseId?.let(state.coursesById::get),
                                today = state.today,
                                onToggle = { viewModel.setCompleted(task, it) },
                                onClick = { onOpenTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Balayer une tâche vers la gauche la supprime. */
@Composable
private fun SwipeToDeleteTask(task: TaskEntity, onDelete: () -> Unit, content: @Composable () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,  // balayage vers la gauche seulement
        onDismiss = { if (it == SwipeToDismissBoxValue.EndToStart) onDelete() },
        backgroundContent = {
            Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
            }
        }
    ) { content() }
}
