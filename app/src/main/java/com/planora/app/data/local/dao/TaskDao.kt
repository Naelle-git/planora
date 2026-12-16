/*
 * Fichier : TaskDao.kt
 * Couche : données (accès à la base Room).
 * Rôle : requêtes SQL sur la table « tasks ».
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.planora.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

/** Accès aux données de la table `tasks` (devoirs, examens, projets). */
@Dao
interface TaskDao {
    /** Toutes les tâches, de la plus proche échéance à la plus lointaine. */
    @Query("SELECT * FROM tasks ORDER BY dueDate, dueTime")
    fun observeAll(): Flow<List<TaskEntity>>

    /** Retourne la tâche [id], ou null si elle n'existe pas (ex. supprimée entre-temps). */
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    /** Tâches non terminées dont le rappel est activé ; utilisé pour replanifier tous les rappels. */
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND reminderEnabled = 1")
    suspend fun getPendingWithReminder(): List<TaskEntity>

    /** Insère la tâche si son id vaut 0, sinon la met à jour. Retourne le nouvel id (-1 en cas de mise à jour). */
    @Upsert
    suspend fun upsert(task: TaskEntity): Long

    /** Marque une tâche comme terminée (ou non) sans réécrire toute la ligne. */
    @Query("UPDATE tasks SET isCompleted = :completed, completedAtMillis = :completedAt WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean, completedAt: Long?)

    /** Supprime la tâche de la table. */
    @Delete
    suspend fun delete(task: TaskEntity)
}
