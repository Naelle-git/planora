/*
 * Fichier : ShiftEditScreen.kt
 * Couche : présentation (écran Compose du formulaire de quart de travail).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.domain.InputValidator
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.DateField
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.TimeField
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.formatShortDate
import com.planora.app.ui.components.message

/** Formulaire d'un quart de travail, avec alerte si un examen tombe pendant ce quart. */
@Composable
fun ShiftEditScreen(
    onDone: () -> Unit,
    viewModel: ShiftEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val form = viewModel.form
    // Ferme l'écran dès que l'enregistrement ou la suppression est terminé.
    LaunchedEffect(viewModel.isFinished) { if (viewModel.isFinished) onDone() }

    EditScaffold(
        title = stringResource(if (viewModel.isNew) R.string.shift_new else R.string.shift_edit),
        canDelete = !viewModel.isNew,
        deleteTitle = stringResource(R.string.delete_shift_title),
        deleteMessage = stringResource(R.string.delete_shift_message),
        onBack = onDone,
        onDelete = viewModel::delete
    ) {
        // Employeur (obligatoire) et poste.
        OutlinedTextField(
            value = form.employer,
            onValueChange = { v -> viewModel.update { it.copy(employer = v.take(InputValidator.MAX_SHORT_LENGTH)) } },
            label = { Text(stringResource(R.string.field_employer)) },
            isError = viewModel.employerError != null,
            supportingText = viewModel.employerError.message()?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.position,
            onValueChange = { v -> viewModel.update { it.copy(position = v.take(InputValidator.MAX_SHORT_LENGTH)) } },
            label = { Text(stringResource(R.string.field_position)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        // Date, heure de début et heure de fin.
        DateField(stringResource(R.string.field_date), form.date, { d -> viewModel.update { it.copy(date = d) } }, Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeField(stringResource(R.string.field_start), form.startTime, { t -> viewModel.update { it.copy(startTime = t) } }, Modifier.weight(1f))
            TimeField(
                stringResource(R.string.field_end), form.endTime, { t -> viewModel.update { it.copy(endTime = t) } }, Modifier.weight(1f),
                isError = viewModel.timeError != null, supportingText = viewModel.timeError.message()
            )
        }
        // Interrupteur « Chaque semaine ».
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Repeat, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.field_repeats_weekly), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.field_repeats_hint, dayName(form.date.dayOfWeek)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = form.repeatsWeekly, onCheckedChange = { c -> viewModel.update { it.copy(repeatsWeekly = c) } })
        }

        // Alerte en direct : examens qui tomberaient pendant ce quart (8 semaines à l'avance).
        val conflicts = viewModel.conflictingExams()
        if (conflicts.isNotEmpty()) {
            PlanoraCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.WarningAmber, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.size(8.dp))
                    Column {
                        conflicts.forEach { exam ->
                            Text(
                                stringResource(R.string.shift_conflict_warning, exam.title, formatShortDate(exam.dueDate)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = form.notes,
            onValueChange = { v -> viewModel.update { it.copy(notes = v.take(InputValidator.MAX_TEXT_LENGTH)) } },
            label = { Text(stringResource(R.string.field_notes)) },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_save)) }
    }
}
