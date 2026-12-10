# Algorithmes de Planora

Tous les algorithmes sont dans le paquet `domain/`, écrits en Kotlin pur et couverts par des tests unitaires
(`app/src/test/java/com/planora/app/domain/`).

## 1. Chevauchement de deux plages horaires — `TimeMath.overlaps`

Deux intervalles semi-ouverts `[débutA, finA)` et `[débutB, finB)` se chevauchent **si et seulement si**
chacun commence avant la fin de l'autre :

```
chevauche(A, B) = débutA < finB  ET  débutB < finA
```

- Un quart qui finit à 13 h et un cours qui commence à 13 h **ne** se chevauchent **pas** (enchaînement possible).
- Durée commune : `max(0, min(finA, finB) − max(débutA, débutB))`.
- Complexité : O(1).

## 2. Construction du planning — `WeeklyPlanner`

Entrées : cours (hebdomadaires), quarts de travail (ponctuels ou hebdomadaires), tâches.
Sortie : pour chaque jour de la semaine, la liste triée des événements (`ScheduleEvent`).

```
lundi ← date − (jourDeSemaine(date) − 1)
pour chaque jour J de lundi à dimanche :
    événements ← []
    pour chaque cours C : si C.jour = jourDeSemaine(J) → ajouter (COURS, C.début, C.fin)
    pour chaque quart Q : si Q a lieu le jour J        → ajouter (TRAVAIL, Q.début, Q.fin)
    pour chaque tâche T non terminée, T.date = J :
        si T est un examen → ajouter (EXAMEN, T.heure, T.heure + T.durée)
        sinon              → ajouter (REMISE, T.heure, T.heure)   // instant, sans durée
    trier événements par (début, fin)
```

Un quart **hebdomadaire** a lieu le jour J si `J ≥ première date` et `jourDeSemaine(J) = jourDeSemaine(première date)`.

Complexité : O(7 × (C + Q + T) + 7 × n log n), négligeable.

## 3. Détection des conflits — `ConflictDetector` (fonctionnalité centrale)

```
pour chaque jour :
    E ← événements qui occupent une plage (cours, travail, examen ; pas les remises)
    pour i de 0 à |E|−1 :
        pour j de i+1 à |E|−1 :
            si chevauche(E[i], E[j]) et ce n'est pas un examen pendant le cours de la même matière :
                gravité ← CRITIQUE si {E[i].type, E[j].type} contient EXAMEN et TRAVAIL
                          AVERTISSEMENT sinon
                ajouter Conflit(jour, E[i], E[j], duréeCommune, gravité)
trier : CRITIQUE d'abord, puis par date et par heure
```

- Complexité : O(n²) par jour ; n dépasse rarement 10, donc le calcul est instantané à chaque changement.
- Un algorithme O(n log n) par balayage existe, mais la version par paires est plus lisible et suffisante.
- **Journée surchargée** : si la somme des durées occupées d'un jour dépasse la limite choisie
  (10 h par défaut, réglable), le jour est signalé.
- La même logique est utilisée **en direct** dans les formulaires : en saisissant un examen
  (`TaskEditViewModel.examShiftConflicts`) ou un quart (`ShiftEditViewModel.conflictingExams`).

## 4. Tri intelligent des tâches — `TaskPrioritizer`

Objectif : répondre à « qu'est-ce que je fais maintenant ? » en combinant urgence et importance
(inspiré de la matrice d'Eisenhower).

| Composante | Règle | Points |
|---|---|---|
| Urgence | en retard | 50 |
| | aujourd'hui | 40 |
| | demain | 30 |
| | dans 2 à 3 jours | 20 |
| | dans 4 à 7 jours | 10 |
| | plus tard | 0 |
| Importance | priorité basse / moyenne / haute | 10 / 20 / 30 |
| Bonus | examen (impossible à remettre en retard) | +10 |

`score = urgence + importance + bonus` ; tri décroissant, puis par date et heure limites en cas d'égalité.
Exemple : un examen de priorité haute demain = 30 + 30 + 10 = **70** ; un devoir moyen dans 10 jours = **20**.

## 5. Suivi de progression — `ProgressCalculator`

- **Taux de réussite** = tâches terminées / total.
- **Minutes d'étude par jour** : chaque séance Focus est rangée dans la case du jour de la semaine
  où elle a commencé (tableau de 7 entiers, lundi = 0).
- **Série de jours d'étude** : en partant d'aujourd'hui (ou d'hier si rien n'est encore fait aujourd'hui),
  on recule jour par jour tant qu'il existe au moins une séance ; on compte les jours.
- Tâches en retard : non terminées et date limite passée.

## 6. Planification des rappels — `ReminderScheduler.computeDelay`

```
si échéance ≤ maintenant          → aucun rappel
moment ← échéance − délai choisi (ex. 24 h)
si moment < maintenant            → rappel dans 1 minute (l'échéance approche)
sinon                             → rappel dans (moment − maintenant)
```

Chaque tâche a un travail WorkManager **unique** (`task-reminder-<id>`, politique REPLACE) : modifier
une tâche replanifie son rappel, la terminer ou la supprimer l'annule. Au déclenchement, `ReminderWorker`
relit la tâche en base pour ne pas notifier une tâche terminée entre-temps.

## 7. Minuteur Focus — `FocusViewModel`

Le temps restant n'est pas décrémenté « à la main » (ce qui dériverait) : il est recalculé à chaque tic
à partir de l'horloge monotone du système.

```
finPrévue ← horlogeMonotone() + restant
répéter toutes les 250 ms (coroutine, delay non bloquant) :
    restant ← arrondiSupérieur((finPrévue − horlogeMonotone()) / 1000)
    si restant = 0 : jouer le son, enregistrer la séance, passer à la phase suivante (pause ↔ concentration)
```

## 8. Réduction des photos — `ImageStorage.sampleSizeFor`

On cherche la plus grande puissance de 2 (`inSampleSize`) qui garde l'image au-dessus de la taille cible
(1600 px) : `tant que largeur/(2·s) ≥ cible ou hauteur/(2·s) ≥ cible : s ← 2·s`.
Une photo de 4000 × 3000 est ainsi décodée en 2000 × 1500, ce qui divise la mémoire utilisée par 4.

## 9. Grille horaire du planning — `DayLayout`

Pour dessiner la journée comme un agenda, chaque bloc reçoit une **colonne** : deux blocs qui se
chevauchent sont posés côte à côte, ce qui rend un conflit visible d'un coup d'œil.

1. Trier les événements par heure de début (le plus long d'abord en cas d'égalité).
2. Former des **grappes** : une grappe se ferme quand un événement commence après la fin de tous
   ceux déjà vus (il ne peut plus rien chevaucher de la grappe).
3. Dans la grappe, poser chaque événement dans la **première colonne libre** (dont le dernier bloc
   est terminé), sinon ouvrir une nouvelle colonne.
4. Tous les blocs d'une grappe partagent le même nombre de colonnes, donc la même largeur.

Complexité : O(n log n) pour le tri, puis O(n·k) avec k colonnes (k reste très petit).
Exemple : Café Central 12 h–17 h, Anglais 14 h–16 h, Oral 15 h–16 h → 3 colonnes.
Les remises (instants sans durée) sont exclues et affichées en liste au-dessus de la grille.
