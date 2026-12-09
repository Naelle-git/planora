package com.planora.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.planora.app.data.local.PlanoraDatabase
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Test instrumenté (sur émulateur ou téléphone) de la base de données Room.
 * La base est créée en mémoire : elle disparaît après chaque test.
 */
@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var db: PlanoraDatabase

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PlanoraDatabase::class.java).build()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun insererLireTerminerSupprimer() = runTest {
        val dao = db.taskDao()
        val id = dao.upsert(TaskEntity(title = "TP", dueDate = LocalDate.of(2026, 12, 15)))
        assertEquals("TP", dao.getById(id)?.title)

        dao.setCompleted(id, true, 123L)
        assertTrue(dao.getById(id)!!.isCompleted)

        dao.delete(dao.getById(id)!!)
        assertNull(dao.getById(id))
    }

    @Test
    fun supprimerUnCoursConserveSesTaches() = runTest {
        val courseId = db.courseDao().upsert(
            CourseEntity(name = "Mobile", colorArgb = 0, dayOfWeek = DayOfWeek.MONDAY,
                startTime = LocalTime.of(8, 0), endTime = LocalTime.of(10, 0))
        )
        val taskId = db.taskDao().upsert(TaskEntity(title = "TP", dueDate = LocalDate.now(), courseId = courseId))
        db.courseDao().delete(db.courseDao().getById(courseId)!!)

        val task = db.taskDao().getById(taskId)
        assertEquals(null, task?.courseId) // ON DELETE SET NULL
        assertEquals(1, db.taskDao().observeAll().first().size)
    }
}
