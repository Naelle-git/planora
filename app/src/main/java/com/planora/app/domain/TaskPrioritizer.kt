/*
 * Fichier : TaskPrioritizer.kt
 * Couche : domaine (logique métier pure, sans Android).
 * Algorithme clé n° 2 : score de priorité et tri intelligent des tâches.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Tri « intelligent » des tâches : répond à la question « Qu'est-ce que je fais maintenant ? ».
 *
 * Score = urgence + importance, où :
 * - urgence selon les jours restants : en retard 50, aujourd'hui 40, demain 30, ≤ 3 jours 20, ≤ 7 jours 10, sinon 0 ;
 * - importance = poids de la priorité × 10 (basse 10, moyenne 20, haute 30) ;
 * - bonus de 10 pour un examen (on ne peut pas le remettre en retard).
 * À score égal, l'échéance la plus proche passe en premier.
 */
object TaskPrioritizer {

    /**
     * Calcule le score de priorité d'une tâche (plus il est élevé, plus la tâche est pressante).
     * @param task tâche à évaluer
     * @param today date du jour
     * @return score entre 10 (basse priorité, lointaine) et 90 (examen haute priorité en retard)
     */
    fun score(task: TaskEntity, today: LocalDate): Int {
        // Nombre de jours entre aujourd'hui et l'échéance (négatif si en retard).
        val daysLeft = ChronoUnit.DAYS.between(today, task.dueDate)
        val urgency = when {
            daysLeft < 0 -> 50
            daysLeft == 0L -> 40
            daysLeft == 1L -> 30
            daysLeft <= 3 -> 20
            daysLeft <= 7 -> 10
            else -> 0
        }
        val importance = task.priority.weight * 10
        val examBonus = if (task.type == TaskType.EXAM) 10 else 0
        return urgency + importance + examBonus
    }

    /** Tâches non terminées, de la plus importante à la moins importante. */
    fun rank(tasks: List<TaskEntity>, today: LocalDate): List<TaskEntity> =
        tasks.filter { !it.isCompleted }
            // Tri : score décroissant, puis date limite, puis heure limite.
            .sortedWith(
                compareByDescending<TaskEntity> { score(it, today) }
                    .thenBy { it.dueDate }
                    .thenBy { it.dueTime }
            )

    /** La tâche à faire en premier, ou `null` s'il n'y en a aucune. */
    fun nextBest(tasks: List<TaskEntity>, today: LocalDate): TaskEntity? = rank(tasks, today).firstOrNull()
}
