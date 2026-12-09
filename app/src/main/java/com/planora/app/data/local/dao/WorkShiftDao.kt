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
    @Query("SELECT * FROM work_shifts ORDER BY date, startTime")
    fun observeAll(): Flow<List<WorkShiftEntity>>

    @Query("SELECT * FROM work_shifts WHERE id = :id")
    suspend fun getById(id: Long): WorkShiftEntity?

    @Query("SELECT * FROM work_shifts")
    suspend fun getAll(): List<WorkShiftEntity>

    @Upsert
    suspend fun upsert(shift: WorkShiftEntity): Long

    @Delete
    suspend fun delete(shift: WorkShiftEntity)
}
