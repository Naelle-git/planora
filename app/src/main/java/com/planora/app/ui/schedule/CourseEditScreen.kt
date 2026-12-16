/*
 * Fichier : CourseEditScreen.kt
 * Couche : présentation (écran Compose du formulaire de cours).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.schedule

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.R
import com.planora.app.domain.InputValidator
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.ColorPicker
import com.planora.app.ui.components.TimeField
import com.planora.app.ui.components.dayName
import com.planora.app.ui.components.message
import com.planora.app.ui.theme.CourseColorChoices
import java.time.DayOfWeek
import java.time.format.TextStyle

/** Formulaire d'un cours : nom, code, enseignant, local, jour, heures et couleur. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseEditScreen(
    onDone: () -> Unit,
    viewModel: CourseEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val form = viewModel.form
    // Ferme l'écran dès que l'enregistrement ou la suppression est terminé.
    LaunchedEffect(viewModel.isFinished) { if (viewModel.isFinished) onDone() }

    EditScaffold(
        title = stringResource(if (viewModel.isNew) R.string.course_new else R.string.course_edit),
        canDelete = !viewModel.isNew,
        deleteTitle = stringResource(R.string.delete_course_title),
        deleteMessage = stringResource(R.string.delete_course_message, form.name),
        onBack = onDone,
        onDelete = viewModel::delete
    ) {
        // Nom du cours (obligatoire, 80 caractères au maximum).
        OutlinedTextField(
            value = form.name,
            onValueChange = { v -> viewModel.update { it.copy(name = v.take(InputValidator.MAX_TITLE_LENGTH)) } },
            label = { Text(stringResource(R.string.field_course_name)) },
            isError = viewModel.nameError != null,
            supportingText = viewModel.nameError.message()?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        // Code et local, côte à côte.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = form.code,
                onValueChange = { v -> viewModel.update { it.copy(code = v.take(InputValidator.MAX_SHORT_LENGTH)) } },
                label = { Text(stringResource(R.string.field_course_code)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = form.room,
                onValueChange = { v -> viewModel.update { it.copy(room = v.take(InputValidator.MAX_SHORT_LENGTH)) } },
                label = { Text(stringResource(R.string.field_room)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = form.teacher,
            onValueChange = { v -> viewModel.update { it.copy(teacher = v.take(InputValidator.MAX_SHORT_LENGTH)) } },
            label = { Text(stringResource(R.string.field_teacher)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Jour de la semaine : une pastille par jour, défilement horizontal.
        Text(stringResource(R.string.field_day), style = MaterialTheme.typography.labelLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DayOfWeek.entries.forEach { day ->
                FilterChip(
                    selected = form.dayOfWeek == day,
                    onClick = { viewModel.update { it.copy(dayOfWeek = day) } },
                    label = { Text(dayName(day, TextStyle.SHORT)) }
                )
            }
        }

        // Heures de début et de fin ; l'erreur s'affiche sous l'heure de fin.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeField(stringResource(R.string.field_start), form.startTime, { t -> viewModel.update { it.copy(startTime = t) } }, Modifier.weight(1f))
            TimeField(
                stringResource(R.string.field_end), form.endTime, { t -> viewModel.update { it.copy(endTime = t) } }, Modifier.weight(1f),
                isError = viewModel.timeError != null, supportingText = viewModel.timeError.message()
            )
        }

        // Couleur du cours dans le planning.
        Text(stringResource(R.string.field_color), style = MaterialTheme.typography.labelLarge)
        ColorPicker(CourseColorChoices, form.colorArgb, { c -> viewModel.update { it.copy(colorArgb = c) } },
            Modifier.horizontalScroll(rememberScrollState()))

        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_save)) }
    }
}
