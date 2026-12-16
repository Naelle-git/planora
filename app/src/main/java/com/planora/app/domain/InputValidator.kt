/*
 * Fichier : InputValidator.kt
 * Couche : domaine (programmation sécurisée : validation des saisies).
 * Algorithme clé n° 5 : validation et nettoyage des entrées.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import java.time.LocalTime

/**
 * Validation et nettoyage des saisies de l'utilisateur (programmation sécurisée).
 * Toute donnée est vérifiée AVANT d'être enregistrée dans la base de données.
 */
object InputValidator {
    /** Longueur maximale d'un titre (tâche, cours, employeur). */
    const val MAX_TITLE_LENGTH = 80
    /** Longueur maximale d'un texte libre (description, notes). */
    const val MAX_TEXT_LENGTH = 500
    /** Longueur maximale d'un champ court (code de cours, local, poste). */
    const val MAX_SHORT_LENGTH = 40

    /** Erreurs possibles, traduites en messages par l'interface. */
    enum class Error { REQUIRED, TOO_LONG, END_BEFORE_START, INVALID_DURATION }

    /**
     * Retire les caractères de contrôle invisibles (sauf retours à la ligne et tabulations),
     * supprime les espaces superflus et tronque à [maxLength].
     */
    fun sanitize(input: String, maxLength: Int = MAX_TEXT_LENGTH): String =
        input.filter { !it.isISOControl() || it == '\n' || it == '\t' }
            .trim()
            .take(maxLength)

    /** Vérifie un champ obligatoire (titre, nom du cours, employeur...). */
    fun validateRequired(input: String, maxLength: Int = MAX_TITLE_LENGTH): Error? = when {
        input.isBlank() -> Error.REQUIRED
        input.trim().length > maxLength -> Error.TOO_LONG
        else -> null
    }

    /** L'heure de fin doit être strictement après l'heure de début. */
    fun validateTimeRange(start: LocalTime, end: LocalTime): Error? =
        if (!end.isAfter(start)) Error.END_BEFORE_START else null

    /** Une durée doit être comprise entre 5 minutes et 12 heures. */
    fun validateDuration(minutes: Int?): Error? =
        if (minutes == null || minutes !in 5..720) Error.INVALID_DURATION else null
}
