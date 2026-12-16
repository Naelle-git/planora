/*
 * Fichier : TaskEditScreen.kt
 * Couche : présentation (écran Compose du formulaire de tâche).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.tasks

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import com.planora.app.domain.InputValidator
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.ColorDot
import com.planora.app.ui.components.ConfirmDeleteDialog
import com.planora.app.ui.components.DateField
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.TimeField
import com.planora.app.ui.components.formatTime
import com.planora.app.ui.components.label
import com.planora.app.ui.components.message

/** Formulaire d'ajout ou de modification d'une tâche (CRUD). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    onDone: () -> Unit,
    viewModel: TaskEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val form = viewModel.form
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    /** Vrai pendant l'affichage de la boîte de confirmation de suppression. */
    var confirmDelete by remember { mutableStateOf(false) }

    // Ferme l'écran dès que l'enregistrement ou la suppression est terminé.
    LaunchedEffect(viewModel.isFinished) { if (viewModel.isFinished) onDone() }
    // Fermer sans enregistrer efface une photo importée mais jamais enregistrée ; le bouton Retour d'Android fait pareil.
    val close = { viewModel.discard(); onDone() }
    BackHandler { close() }

    // Sélecteur de photos du système : aucune permission de stockage n'est nécessaire.
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::attachImage)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (viewModel.isNew) R.string.task_new else R.string.task_edit)) },
                navigationIcon = {
                    IconButton(onClick = close) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) }
                },
                actions = {
                    if (!viewModel.isNew) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Outlined.Delete, stringResource(R.string.action_delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        // Formulaire défilant ; imePadding laisse de la place au clavier.
        Column(
            Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Titre (obligatoire) avec compteur de caractères ou message d'erreur.
            OutlinedTextField(
                value = form.title,
                onValueChange = { v -> viewModel.update { it.copy(title = v.take(InputValidator.MAX_TITLE_LENGTH)) } },
                label = { Text(stringResource(R.string.field_title)) },
                isError = viewModel.titleError != null,
                supportingText = { Text(viewModel.titleError.message() ?: "${form.title.length}/${InputValidator.MAX_TITLE_LENGTH}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Type de tâche : boutons segmentés (Devoir, Examen, Projet, Autre).
            Text(stringResource(R.string.field_type), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                TaskType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = form.type == type,
                        onClick = { viewModel.setType(type) },
                        shape = SegmentedButtonDefaults.itemShape(index, TaskType.entries.size),
                        label = { Text(type.label(), maxLines = 1) }
                    )
                }
            }

            CourseDropdown(
                courses = courses.map { it.id to it.name },
                colors = courses.associate { it.id to it.colorArgb },
                selectedId = form.courseId,
                onSelect = { id -> viewModel.update { it.copy(courseId = id) } }
            )

            // Date et heure ; les libellés changent pour un examen (date de l'examen, heure de début).
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DateField(
                    label = stringResource(if (form.type == TaskType.EXAM) R.string.field_exam_date else R.string.field_due_date),
                    date = form.dueDate,
                    onDateChange = { d -> viewModel.update { it.copy(dueDate = d) } },
                    modifier = Modifier.weight(1.3f)
                )
                TimeField(
                    label = stringResource(if (form.type == TaskType.EXAM) R.string.field_start_time else R.string.field_due_time),
                    time = form.dueTime,
                    onTimeChange = { t -> viewModel.update { it.copy(dueTime = t) } },
                    modifier = Modifier.weight(1f)
                )
            }

            // Durée : seuls les chiffres sont acceptés (3 au maximum).
            OutlinedTextField(
                value = form.durationText,
                onValueChange = { v -> viewModel.update { it.copy(durationText = v.filter(Char::isDigit).take(3)) } },
                label = { Text(stringResource(if (form.type == TaskType.EXAM) R.string.field_exam_duration else R.string.field_estimated_time)) },
                suffix = { Text(stringResource(R.string.unit_minutes)) },
                isError = viewModel.durationError != null,
                supportingText = viewModel.durationError.message()?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Alerte de conflit en direct : examen pendant un quart de travail.
            val conflicts = viewModel.examShiftConflicts()
            if (conflicts.isNotEmpty()) {
                PlanoraCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.size(8.dp))
                        Column {
                            conflicts.forEach { shift ->
                                Text(
                                    stringResource(R.string.exam_conflict_warning, shift.employer, formatTime(shift.startTime), formatTime(shift.endTime)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Priorité : basse, moyenne ou haute.
            Text(stringResource(R.string.field_priority), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Priority.entries.forEachIndexed { index, priority ->
                    SegmentedButton(
                        selected = form.priority == priority,
                        onClick = { viewModel.update { it.copy(priority = priority) } },
                        shape = SegmentedButtonDefaults.itemShape(index, Priority.entries.size),
                        label = { Text(priority.label()) }
                    )
                }
            }

            // Description libre, limitée à 500 caractères.
            OutlinedTextField(
                value = form.description,
                onValueChange = { v -> viewModel.update { it.copy(description = v.take(InputValidator.MAX_TEXT_LENGTH)) } },
                label = { Text(stringResource(R.string.field_description)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Interrupteur du rappel.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_reminder), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.field_reminder_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = form.reminderEnabled, onCheckedChange = { c -> viewModel.update { it.copy(reminderEnabled = c) } })
            }

            // Photo jointe (ex. énoncé du devoir).
            PhotoSection(
                path = form.imagePath,
                isImporting = viewModel.isImporting,
                hasError = viewModel.imageError,
                loadThumbnail = viewModel::loadThumbnail,
                onPick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onRemove = viewModel::removeImage
            )

            // Enregistrer : la validation est faite dans le ViewModel.
            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_save))
            }
        }
    }

    // Boîte de confirmation avant une suppression définitive.
    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, form.title),
            onConfirm = { confirmDelete = false; viewModel.delete() },
            onDismiss = { confirmDelete = false }
        )
    }
}

/** Menu déroulant pour choisir le cours associé (ou aucun). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseDropdown(
    courses: List<Pair<Long, String>>,
    colors: Map<Long, Long>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit
) {
    /** Menu ouvert ou fermé. */
    var expanded by remember { mutableStateOf(false) }
    val noCourse = stringResource(R.string.field_no_course)
    val selectedName = courses.firstOrNull { it.first == selectedId }?.second ?: noCourse
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.field_course)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(noCourse) }, onClick = { onSelect(null); expanded = false })
            // Un même cours peut avoir plusieurs plages : on n'affiche chaque nom qu'une fois.
            courses.distinctBy { it.second }.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    leadingIcon = { ColorDot(Color(colors[id] ?: 0xFF4B3FD1)) },
                    onClick = { onSelect(id); expanded = false }
                )
            }
        }
    }
}

/** Zone photo : bouton d'ajout ou aperçu de l'image avec un bouton pour la retirer. */
@Composable
private fun PhotoSection(
    path: String?,
    isImporting: Boolean,
    hasError: Boolean,
    loadThumbnail: suspend (String) -> Bitmap?,
    onPick: () -> Unit,
    onRemove: () -> Unit
) {
    // Trois états : import en cours, photo présente, ou aucune photo.
    when {
        isImporting -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.photo_importing))
        }
        path != null -> {
            // produceState : le décodage de l'image se fait dans une coroutine (hors du fil principal).
            val bitmap by produceState<Bitmap?>(null, path) { value = loadThumbnail(path) }
            Box {
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_task_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(MaterialTheme.shapes.medium)
                    )
                }
                FilledIconButton(
                    onClick = onRemove,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                ) { Icon(Icons.Outlined.Close, stringResource(R.string.action_remove_photo), tint = Color.White) }
            }
        }
        else -> Column {
            OutlinedButton(onClick = onPick, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.AddPhotoAlternate, null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.action_add_photo))
            }
            if (hasError) {
                Text(stringResource(R.string.photo_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
