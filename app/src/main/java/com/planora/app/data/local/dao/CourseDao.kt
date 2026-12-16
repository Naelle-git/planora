/*
 * Fichier : CourseDao.kt
 * Couche : données (accès à la base Room).
 * Rôle : requêtes SQL sur la table « courses ».
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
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

    /** Retourne le cours dont l'identifiant est [id], ou null s'il n'existe pas. */
    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Long): CourseEntity?

    /** Retourne tous les cours en une seule lecture (sans observation), utilisé par le détecteur de conflits. */
    @Query("SELECT * FROM courses")
    suspend fun getAll(): List<CourseEntity>

    /** Insère le cours s'il est nouveau, sinon le met à jour. Retourne l'id (-1 si mise à jour). */
    @Upsert
    suspend fun upsert(course: CourseEntity): Long

    /** Supprime définitivement le [course] de la table. */
    @Delete
    suspend fun delete(course: CourseEntity)

    /** Compte les cours enregistrés ; sert à savoir si l'application est encore vide au premier lancement. */
    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}
