/*
 * Fichier : Enums.kt
 * Couche : données (énumérations stockées par leur nom dans la base).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.entity

/**
 * Type d'une tâche scolaire.
 * Le type influence l'icône affichée, le calcul de priorité (un examen est plus critique)
 * et la détection de conflits (seuls les examens occupent une plage horaire précise).
 */
enum class TaskType {
    /** Devoir ou travail à remettre. */
    HOMEWORK,

    /** Examen ou évaluation en classe : occupe une plage horaire. */
    EXAM,

    /** Projet de plus longue durée. */
    PROJECT,

    /** Toute autre tâche (lecture, révision, etc.). */
    OTHER
}

/**
 * Niveau de priorité choisi par l'étudiant.
 * @property weight poids numérique utilisé par l'algorithme de tri intelligent.
 */
enum class Priority(val weight: Int) {
    /** Priorité faible (poids 1). */
    LOW(1),
    /** Priorité moyenne (poids 2), valeur par défaut. */
    MEDIUM(2),
    /** Priorité haute (poids 3). */
    HIGH(3)
}
