/*
 * Fichier : WorkShiftDao.kt
 * Couche : données (accès à la base Room).
 * Rôle : requêtes SQL sur la table « work_shifts ».
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.planora.app.data.local.entity.WorkShiftEntity
import kotlinx.coroutines.flow.Flow

/** Accès aux données de la table `work_shifts` (quarts de travail). */
@Dao
interface WorkShiftDao {
    /** Tous les quarts de travail, triés par date puis par heure de début. Le Flow émet à chaque modification. */
    @Query("SELECT * FROM work_shifts ORDER BY date, startTime")
    fun observeAll(): Flow<List<WorkShiftEntity>>

    /** Retourne le quart [id], ou null s'il n'existe pas. */
    @Query("SELECT * FROM work_shifts WHERE id = :id")
    suspend fun getById(id: Long): WorkShiftEntity?

    /** Retourne tous les quarts en une seule lecture, pour la vérification des conflits. */
    @Query("SELECT * FROM work_shifts")
    suspend fun getAll(): List<WorkShiftEntity>

    /** Insère le quart s'il est nouveau (id = 0), sinon le met à jour. */
    @Upsert
    suspend fun upsert(shift: WorkShiftEntity): Long

    /** Supprime le quart de la table. */
    @Delete
    suspend fun delete(shift: WorkShiftEntity)
}
