/*
 * Fichier : ScheduleRepository.kt
 * Couche : données (dépôt / Repository).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.repository

import com.planora.app.data.local.dao.CourseDao
import com.planora.app.data.local.dao.WorkShiftDao
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.WorkShiftEntity
import kotlinx.coroutines.flow.Flow

/**
 * Point d'accès unique aux données de l'horaire : cours et quarts de travail.
 * Les écrans passent par ce dépôt (patron Repository) au lieu de parler directement à la base de données,
 * ce qui permettrait plus tard d'ajouter une synchronisation en ligne sans toucher à l'interface.
 */
class ScheduleRepository(
    private val courseDao: CourseDao,
    private val workShiftDao: WorkShiftDao
) {
    /** Flux des cours, mis à jour automatiquement par Room. */
    val courses: Flow<List<CourseEntity>> = courseDao.observeAll()
    /** Flux des quarts de travail, mis à jour automatiquement par Room. */
    val shifts: Flow<List<WorkShiftEntity>> = workShiftDao.observeAll()

    /** Lit un cours par son id (écran de modification). */
    suspend fun getCourse(id: Long): CourseEntity? = courseDao.getById(id)
    /** Ajoute ou met à jour un cours ; retourne l'id. */
    suspend fun saveCourse(course: CourseEntity): Long = courseDao.upsert(course)
    /** Supprime un cours. */
    suspend fun deleteCourse(course: CourseEntity) = courseDao.delete(course)

    /** Lit un quart de travail par son id. */
    suspend fun getShift(id: Long): WorkShiftEntity? = workShiftDao.getById(id)
    /** Ajoute ou met à jour un quart de travail ; retourne l'id. */
    suspend fun saveShift(shift: WorkShiftEntity): Long = workShiftDao.upsert(shift)
    /** Supprime un quart de travail. */
    suspend fun deleteShift(shift: WorkShiftEntity) = workShiftDao.delete(shift)

    /** Tous les quarts (lecture unique), utilisés pour détecter les conflits. */
    suspend fun allShifts(): List<WorkShiftEntity> = workShiftDao.getAll()
    /** Nombre de cours enregistrés. */
    suspend fun courseCount(): Int = courseDao.count()
}
