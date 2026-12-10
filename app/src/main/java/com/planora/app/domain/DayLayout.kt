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

    fun layout(events: List<ScheduleEvent>): List<Placed> {
        val timed = events.filter { it.occupiesTime }
            .sortedWith(compareBy<ScheduleEvent> { it.start }.thenByDescending { it.end })
        val result = mutableListOf<Placed>()

        var cluster = mutableListOf<Pair<ScheduleEvent, Int>>()
        val columnEnds = mutableListOf<LocalTime>() // heure de fin du dernier événement de chaque colonne
        var clusterEnd = LocalTime.MIN

        fun closeCluster() {
            cluster.forEach { (e, col) -> result += Placed(e, col, columnEnds.size) }
            cluster = mutableListOf()
            columnEnds.clear()
        }

        for (event in timed) {
            if (cluster.isNotEmpty() && event.start >= clusterEnd) closeCluster()
            val free = columnEnds.indexOfFirst { it <= event.start }
            val column = if (free >= 0) free else columnEnds.size
            if (column == columnEnds.size) columnEnds += event.end else columnEnds[column] = event.end
            cluster += event to column
            clusterEnd = if (cluster.size == 1) event.end else maxOf(clusterEnd, event.end)
        }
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
        val first = timed.minOf { it.start }.hour
        val lastEnd = timed.maxOf { it.end }
        var last = if (lastEnd.minute == 0) lastEnd.hour else lastEnd.hour + 1
        if (last - first < minHours) last = (first + minHours).coerceAtMost(24)
        return first..last
    }
}
