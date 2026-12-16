/*
 * Fichier : CourseEntity.kt
 * Couche : données (entité Room = une ligne de la table « courses »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Un cours de l'horaire scolaire, qui se répète chaque semaine.
 *
 * Table SQLite : `courses`.
 * Si un cours a lieu deux fois par semaine, l'étudiant crée deux entrées
 * (une par plage horaire) : ce choix garde le modèle simple.
 *
 * @property id identifiant unique généré par SQLite.
 * @property name nom du cours (ex. « Programmation mobile »).
 * @property code code officiel du cours (ex. « 420-DA4 »), facultatif.
 * @property teacher nom de l'enseignant, facultatif.
 * @property room local de classe, facultatif.
 * @property colorArgb couleur choisie pour reconnaître le cours dans le planning (format ARGB).
 * @property dayOfWeek jour de la semaine où le cours a lieu.
 * @property startTime heure de début.
 * @property endTime heure de fin (toujours après le début).
 */
@Entity(tableName = "courses")
data class CourseEntity(
    // Clé primaire : 0 signifie « nouveau cours », SQLite attribue alors le prochain numéro.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String = "",
    val teacher: String = "",
    val room: String = "",
    val colorArgb: Long,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime
)
