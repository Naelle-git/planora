/*
 * Fichier : PlanoraDatabase.kt
 * Couche : données (point d'entrée de la base SQLite).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.planora.app.data.local.dao.CourseDao
import com.planora.app.data.local.dao.FocusSessionDao
import com.planora.app.data.local.dao.TaskDao
import com.planora.app.data.local.dao.WorkShiftDao
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.FocusSessionEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.WorkShiftEntity

/**
 * Base de données locale SQLite de Planora, gérée par la bibliothèque Room.
 *
 * Pourquoi Room plutôt que SQLiteOpenHelper (vu en classe) ?
 * Room repose sur SQLite et SQLiteOpenHelper, mais il vérifie les requêtes SQL à la compilation,
 * génère le code répétitif (Cursor, ContentValues), s'intègre aux coroutines et aux Flow,
 * et protège contre les injections SQL grâce aux paramètres liés.
 *
 * Les données restent sur l'appareil : l'application fonctionne entièrement hors ligne.
 */
@Database(
    entities = [
        CourseEntity::class,
        WorkShiftEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PlanoraDatabase : RoomDatabase() {
    /** DAO de la table courses (Room génère l'implémentation à la compilation). */
    abstract fun courseDao(): CourseDao
    /** DAO de la table work_shifts. */
    abstract fun workShiftDao(): WorkShiftDao
    /** DAO de la table tasks. */
    abstract fun taskDao(): TaskDao
    /** DAO de la table focus_sessions. */
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        /** Nom du fichier SQLite créé dans le dossier privé de l'application. */
        private const val DATABASE_NAME = "planora.db"

        /** Instance unique (patron Singleton) : ouvrir plusieurs connexions gaspillerait des ressources. */
        @Volatile
        private var instance: PlanoraDatabase? = null

        /**
         * Retourne l'instance unique de la base de données.
         * Le bloc `synchronized` garantit qu'un seul fil d'exécution peut la créer.
         */
        fun getInstance(context: Context): PlanoraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlanoraDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}
