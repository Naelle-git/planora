/*
 * Fichier : TaskEntity.kt
 * Couche : données (entité Room = une ligne de la table « tasks »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Un devoir, un examen ou un projet.
 *
 * Table SQLite : `tasks`. Clé étrangère facultative vers `courses` :
 * si le cours est supprimé, la tâche est conservée et son cours devient `null` (SET NULL).
 *
 * @property title titre de la tâche (obligatoire).
 * @property description détails facultatifs.
 * @property type devoir, examen, projet ou autre.
 * @property priority priorité choisie par l'étudiant.
 * @property courseId cours associé, ou `null`.
 * @property dueDate date limite (ou date de l'examen).
 * @property dueTime heure limite (ou heure de début de l'examen).
 * @property durationMinutes durée de l'examen, ou temps de travail estimé pour les autres types.
 * @property isCompleted vrai si la tâche est terminée.
 * @property completedAtMillis moment où la tâche a été terminée (pour les statistiques).
 * @property reminderEnabled vrai si un rappel doit être envoyé avant l'échéance.
 * @property imagePath chemin d'une photo jointe, stockée dans le dossier privé de l'application.
 * @property createdAtMillis date de création.
 */
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    // Index sur courseId (clé étrangère) et sur dueDate (tri par échéance).
    indices = [Index("courseId"), Index("dueDate")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val type: TaskType = TaskType.HOMEWORK,
    val priority: Priority = Priority.MEDIUM,
    val courseId: Long? = null,
    val dueDate: LocalDate,
    val dueTime: LocalTime = LocalTime.of(23, 59),
    val durationMinutes: Int = 60,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val reminderEnabled: Boolean = true,
    val imagePath: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    /** Date et heure limites combinées. */
    val dueDateTime: LocalDateTime get() = LocalDateTime.of(dueDate, dueTime)

    /** Heure de fin d'un examen (début + durée), bornée à 23 h 59. */
    val endTime: LocalTime
        get() {
            // Conversion en minutes depuis minuit, ajout de la durée, puis plafond à 23 h 59 (pas de passage au lendemain).
            val endMinutes = (dueTime.toSecondOfDay() / 60 + durationMinutes).coerceAtMost(23 * 60 + 59)
            return LocalTime.of(endMinutes / 60, endMinutes % 60)
        }
}
