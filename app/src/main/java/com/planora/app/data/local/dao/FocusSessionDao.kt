/*
 * Fichier : FocusSessionDao.kt
 * Couche : données (accès à la base Room).
 * Rôle : lecture et ajout des séances du minuteur Focus.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.planora.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

/** Accès aux données de la table `focus_sessions` (séances d'étude chronométrées). */
@Dao
interface FocusSessionDao {
    /** Toutes les séances, de la plus récente à la plus ancienne. Le Flow émet à chaque ajout. */
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    /** Ajoute une séance terminée et retourne son identifiant généré. */
    @Insert
    suspend fun insert(session: FocusSessionEntity): Long
}
