/*
 * Fichier : DayLayout.kt
 * Couche : domaine (logique métier pure, sans Android).
 * Algorithme clé n° 4 : disposition des événements d'une journée en colonnes.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import java.time.LocalTime

/**
 * Place les événements d'une journée dans une grille horaire, en colonnes,
 * comme dans un agenda : deux événements qui se chevauchent sont posés côte à côte.
 *
 * Algorithme (balayage par heure de début, en O(n log n + n·k), k = nombre de colonnes) :
 *  1. trier les événements par début, puis par fin décroissante (le plus long d'abord) ;
 *  2. regrouper en « grappes » : une grappe se termine quand un événement commence
 *     après la fin de tous ceux déjà vus (aucun chevauchement possible avec la suite) ;
 *  3. dans une grappe, poser chaque événement dans la première colonne libre
 *     (celle dont le dernier événement est terminé) ou ouvrir une nouvelle colonne ;
 *  4. toutes les cases d'une grappe partagent le même nombre de colonnes (la largeur d'une case).
 *
 * Les remises (instants sans durée) ne sont pas placées : l'écran les affiche à part.
 * Fonction pure, sans Android : testée dans DayLayoutTest.
 */
object DayLayout {

    /** Un événement placé : sa colonne (0 = à gauche) et le nombre de colonnes de sa grappe. */
    data class Placed(val event: ScheduleEvent, val column: Int, val columnCount: Int)

    /**
     * Calcule la colonne de chaque événement qui occupe du temps.
     * @param events événements de la journée, dans n'importe quel ordre
     * @return un [Placed] par événement placé (les remises sont exclues)
     */
    fun layout(events: List<ScheduleEvent>): List<Placed> {
        // Étape 1 : tri par début, puis le plus long d'abord.
        val timed = events.filter { it.occupiesTime }
            .sortedWith(compareBy<ScheduleEvent> { it.start }.thenByDescending { it.end })
        val result = mutableListOf<Placed>()

        // Grappe en cours de construction : paires (événement, colonne).
        var cluster = mutableListOf<Pair<ScheduleEvent, Int>>()
        val columnEnds = mutableListOf<LocalTime>() // heure de fin du dernier événement de chaque colonne
        // Heure de fin la plus tardive de la grappe en cours.
        var clusterEnd = LocalTime.MIN

        // Fige la grappe : chaque case reçoit le nombre total de colonnes, puis on repart à zéro.
        fun closeCluster() {
            cluster.forEach { (e, col) -> result += Placed(e, col, columnEnds.size) }
            cluster = mutableListOf()
            columnEnds.clear()
        }

        for (event in timed) {
            // Étape 2 : l'événement commence après la fin de toute la grappe, donc une nouvelle grappe commence.
            if (cluster.isNotEmpty() && event.start >= clusterEnd) closeCluster()
            // Étape 3 : première colonne dont le dernier événement est terminé ; sinon, nouvelle colonne.
            val free = columnEnds.indexOfFirst { it <= event.start }
            val column = if (free >= 0) free else columnEnds.size
            if (column == columnEnds.size) columnEnds += event.end else columnEnds[column] = event.end
            cluster += event to column
            clusterEnd = if (cluster.size == 1) event.end else maxOf(clusterEnd, event.end)
        }
        // Étape 4 : la dernière grappe doit aussi être figée.
        closeCluster()
        return result
    }

    /**
     * Plage d'heures entières à afficher : de l'heure du premier début à l'heure suivant la dernière fin,
     * avec au moins [minHours] heures pour que la grille ne soit pas minuscule.
     */
    fun hourRange(events: List<ScheduleEvent>, minHours: Int = 4): IntRange {
        val timed = events.filter { it.occupiesTime }
        if (timed.isEmpty()) return 8..(8 + minHours)
        // Heure entière du premier début.
        val first = timed.minOf { it.start }.hour
        val lastEnd = timed.maxOf { it.end }
        // Une fin à 14 h 30 demande d'afficher jusqu'à 15 h.
        var last = if (lastEnd.minute == 0) lastEnd.hour else lastEnd.hour + 1
        if (last - first < minHours) last = (first + minHours).coerceAtMost(24)
        return first..last
    }
}
