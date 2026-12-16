/*
 * Fichier : FocusSessionEntity.kt
 * Couche : données (entité Room = une ligne de la table « focus_sessions »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Une séance d'étude terminée avec le minuteur Focus.
 *
 * Table SQLite : `focus_sessions`. Sert au suivi de progression (minutes étudiées par jour).
 *
 * @property taskId tâche travaillée pendant la séance, ou `null`.
 * @property startedAtMillis début de la séance (millisecondes depuis 1970).
 * @property durationMinutes durée réellement étudiée.
 */
@Entity(
    tableName = "focus_sessions",
    foreignKeys = [
        // Clé étrangère vers tasks.id : si la tâche est supprimée, la séance est conservée (taskId devient null).
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    // Index sur taskId : accélère les jointures et la vérification de la clé étrangère.
    indices = [Index("taskId")]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long? = null,
    val startedAtMillis: Long,
    val durationMinutes: Int
)
