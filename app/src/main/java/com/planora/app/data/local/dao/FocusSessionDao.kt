package com.planora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.planora.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

/** Accès aux données de la table `focus_sessions` (séances d'étude chronométrées). */
@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Insert
    suspend fun insert(session: FocusSessionEntity): Long
}
