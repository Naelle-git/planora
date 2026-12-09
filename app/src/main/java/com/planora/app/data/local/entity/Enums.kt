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
    LOW(1),
    MEDIUM(2),
    HIGH(3)
}
