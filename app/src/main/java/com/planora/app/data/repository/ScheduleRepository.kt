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
    val courses: Flow<List<CourseEntity>> = courseDao.observeAll()
    val shifts: Flow<List<WorkShiftEntity>> = workShiftDao.observeAll()

    suspend fun getCourse(id: Long): CourseEntity? = courseDao.getById(id)
    suspend fun saveCourse(course: CourseEntity): Long = courseDao.upsert(course)
    suspend fun deleteCourse(course: CourseEntity) = courseDao.delete(course)

    suspend fun getShift(id: Long): WorkShiftEntity? = workShiftDao.getById(id)
    suspend fun saveShift(shift: WorkShiftEntity): Long = workShiftDao.upsert(shift)
    suspend fun deleteShift(shift: WorkShiftEntity) = workShiftDao.delete(shift)

    suspend fun allShifts(): List<WorkShiftEntity> = workShiftDao.getAll()
    suspend fun courseCount(): Int = courseDao.count()
}
