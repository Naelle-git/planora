package com.planora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.planora.app.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Accès aux données de la table `courses`.
 * Les requêtes sont vérifiées par Room à la compilation et utilisent des paramètres liés
 * (« :id »), ce qui empêche toute injection SQL.
 */
@Dao
interface CourseDao {
    /** Tous les cours, triés par jour puis par heure. Le [Flow] émet à chaque modification. */
    @Query("SELECT * FROM courses ORDER BY dayOfWeek, startTime")
    fun observeAll(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Long): CourseEntity?

    @Query("SELECT * FROM courses")
    suspend fun getAll(): List<CourseEntity>

    /** Insère le cours s'il est nouveau, sinon le met à jour. Retourne l'id (-1 si mise à jour). */
    @Upsert
    suspend fun upsert(course: CourseEntity): Long

    @Delete
    suspend fun delete(course: CourseEntity)

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}
