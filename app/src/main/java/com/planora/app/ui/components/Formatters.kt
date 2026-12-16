/*
 * Fichier : Formatters.kt
 * Couche : présentation (mise en forme des dates, heures, durées et libellés selon la langue).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.planora.app.R
import com.planora.app.ui.theme.PlanoraColors
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import com.planora.app.domain.EventKind
import com.planora.app.domain.ScheduleEvent
import com.planora.app.domain.InputValidator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/*
 * Fonctions d'affichage : elles transforment les données (dates, énumérations...) en texte
 * dans la langue de l'utilisateur. Toutes les chaînes viennent de res/values (FR) et res/values-en (EN).
 */

/** Langue actuellement affichée par l'application. */
@Composable
@ReadOnlyComposable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** Heure courte selon la langue : « 14 h 30 » en français, « 2:30 PM » en anglais. */
@Composable
@ReadOnlyComposable
fun formatTime(time: LocalTime): String =
    time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(currentLocale()))

/** Ex. « lundi 14 décembre » / « Monday, December 14 ». */
@Composable
@ReadOnlyComposable
fun formatLongDate(date: LocalDate): String {
    val pattern = if (currentLocale().language == "fr") "EEEE d MMMM" else "EEEE, MMMM d"
    return date.format(DateTimeFormatter.ofPattern(pattern, currentLocale()))
        .replaceFirstChar { it.titlecase(currentLocale()) }
}

/** Ex. « 14 déc. 2026 ». */
@Composable
@ReadOnlyComposable
fun formatMediumDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(currentLocale()))

/** Ex. « 14 déc. » / « Dec 14 ». */
@Composable
@ReadOnlyComposable
fun formatShortDate(date: LocalDate): String {
    val pattern = if (currentLocale().language == "fr") "d MMM" else "MMM d"
    return date.format(DateTimeFormatter.ofPattern(pattern, currentLocale()))
}

/** Nom du jour dans la langue affichée, avec une majuscule (ex. « Lundi », « Mon »). */
@Composable
@ReadOnlyComposable
fun dayName(day: DayOfWeek, style: TextStyle = TextStyle.FULL): String =
    day.getDisplayName(style, currentLocale()).replaceFirstChar { it.titlecase(currentLocale()) }

/** Durée lisible : « 45 min », « 2 h », « 1 h 30 ». */
@Composable
@ReadOnlyComposable
fun formatDuration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> stringResource(R.string.duration_minutes, m)
        m == 0 -> stringResource(R.string.duration_hours, h)
        else -> stringResource(R.string.duration_hours_minutes, h, m)
    }
}

/** Échéance relative : « En retard de 2 j », « Aujourd'hui », « Demain », « Dans 5 jours ». */
@Composable
fun relativeDue(due: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, due).toInt()
    return when {
        days < 0 -> pluralStringResource(R.plurals.due_overdue, -days, -days)
        days == 0 -> stringResource(R.string.due_today)
        days == 1 -> stringResource(R.string.due_tomorrow)
        else -> pluralStringResource(R.plurals.due_in_days, days, days)
    }
}

/** Libellé traduit d'une priorité (Basse, Moyenne, Haute). */
@Composable
fun Priority.label(): String = stringResource(
    when (this) {
        Priority.LOW -> R.string.priority_low
        Priority.MEDIUM -> R.string.priority_medium
        Priority.HIGH -> R.string.priority_high
    }
)

/** Couleur d'une priorité ; elle s'adapte au mode clair/sombre. */
@Composable
fun Priority.color(): Color = when (this) {
    Priority.LOW -> PlanoraColors.current.success
    Priority.MEDIUM -> PlanoraColors.current.work
    Priority.HIGH -> PlanoraColors.current.exam
}

/** Libellé traduit d'un type de tâche (Devoir, Examen, Projet, Autre). */
@Composable
fun TaskType.label(): String = stringResource(
    when (this) {
        TaskType.HOMEWORK -> R.string.type_homework
        TaskType.EXAM -> R.string.type_exam
        TaskType.PROJECT -> R.string.type_project
        TaskType.OTHER -> R.string.type_other
    }
)

/** Icône Material associée à un type de tâche. */
fun TaskType.icon(): ImageVector = when (this) {
    TaskType.HOMEWORK -> Icons.AutoMirrored.Outlined.Assignment
    TaskType.EXAM -> Icons.Outlined.Quiz
    TaskType.PROJECT -> Icons.Outlined.RocketLaunch
    TaskType.OTHER -> Icons.AutoMirrored.Outlined.MenuBook
}

/** Libellé traduit d'un type d'événement du planning (Cours, Travail, Examen, Remise). */
@Composable
fun EventKind.label(): String = stringResource(
    when (this) {
        EventKind.COURSE -> R.string.kind_course
        EventKind.WORK -> R.string.kind_work
        EventKind.EXAM -> R.string.kind_exam
        EventKind.DEADLINE -> R.string.kind_deadline
    }
)

/** Icône Material associée à un type d'événement. */
fun EventKind.icon(): ImageVector = when (this) {
    EventKind.COURSE -> Icons.Outlined.School
    EventKind.WORK -> Icons.Outlined.Work
    EventKind.EXAM -> Icons.Outlined.Quiz
    EventKind.DEADLINE -> Icons.Outlined.Flag
}

/** Couleur d'un événement : celle du cours si elle existe, sinon celle de son type. */
@Composable
fun ScheduleEvent.displayColor(): Color = when (kind) {
    EventKind.WORK -> PlanoraColors.current.work
    EventKind.EXAM -> colorArgb?.let { Color(it) } ?: PlanoraColors.current.exam
    EventKind.COURSE -> colorArgb?.let { Color(it) } ?: PlanoraColors.current.course
    EventKind.DEADLINE -> colorArgb?.let { Color(it) } ?: PlanoraColors.current.deadline
}

/** Message d'erreur de validation, ou `null`. */
@Composable
fun InputValidator.Error?.message(): String? = when (this) {
    null -> null
    InputValidator.Error.REQUIRED -> stringResource(R.string.error_required)
    InputValidator.Error.TOO_LONG -> stringResource(R.string.error_too_long)
    InputValidator.Error.END_BEFORE_START -> stringResource(R.string.error_end_before_start)
    InputValidator.Error.INVALID_DURATION -> stringResource(R.string.error_duration)
}

/** Icône « tâche terminée », réutilisée dans plusieurs écrans. */
val DoneIcon: ImageVector get() = Icons.Outlined.TaskAlt
