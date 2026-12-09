# Base de données

Planora stocke toutes ses données **localement**, dans une base SQLite nommée `planora.db`,
gérée par la bibliothèque **Room** (version 1 du schéma). Le schéma complet généré par Room se trouve dans
[`app/schemas/com.planora.app.data.local.PlanoraDatabase/1.json`](../app/schemas/com.planora.app.data.local.PlanoraDatabase/1.json).

Les préférences (délai des rappels, durées du minuteur, sons, charge maximale) sont dans un fichier
**DataStore** séparé (`planora_settings`), plus adapté aux paires clé/valeur.

## Diagramme entité-relation

```mermaid
erDiagram
    courses ||--o{ tasks : "regroupe"
    tasks ||--o{ focus_sessions : "est travaillée pendant"

    courses {
        INTEGER id PK
        TEXT name
        TEXT code
        TEXT teacher
        TEXT room
        INTEGER colorArgb
        INTEGER dayOfWeek "1 = lundi ... 7 = dimanche"
        INTEGER startTime "minutes depuis minuit"
        INTEGER endTime "minutes depuis minuit"
    }
    work_shifts {
        INTEGER id PK
        TEXT employer
        TEXT position
        INTEGER date "jours depuis 1970-01-01"
        INTEGER startTime
        INTEGER endTime
        INTEGER repeatsWeekly "0 ou 1"
        TEXT notes
    }
    tasks {
        INTEGER id PK
        TEXT title
        TEXT description
        TEXT type "HOMEWORK, EXAM, PROJECT, OTHER"
        TEXT priority "LOW, MEDIUM, HIGH"
        INTEGER courseId FK "nullable, ON DELETE SET NULL"
        INTEGER dueDate "jours depuis 1970-01-01"
        INTEGER dueTime "minutes depuis minuit"
        INTEGER durationMinutes
        INTEGER isCompleted
        INTEGER completedAtMillis "nullable"
        INTEGER reminderEnabled
        TEXT imagePath "nullable"
        INTEGER createdAtMillis
    }
    focus_sessions {
        INTEGER id PK
        INTEGER taskId FK "nullable, ON DELETE SET NULL"
        INTEGER startedAtMillis
        INTEGER durationMinutes
    }
```

`work_shifts` n'a pas de relation : un quart est indépendant des cours et des tâches ; le lien
« examen pendant un quart » est calculé par l'algorithme de détection de conflits, pas stocké.

## Tables

### `courses` — horaire de cours (hebdomadaire)
Un cours donné deux fois par semaine est enregistré en deux lignes (une par plage horaire).

### `work_shifts` — quarts de travail
`repeatsWeekly = 1` : le quart revient chaque semaine, le même jour, à partir de `date`.

### `tasks` — devoirs, examens, projets
- Pour un **examen**, `dueTime` est l'heure de début et `durationMinutes` la durée de l'épreuve.
- Pour les autres types, `dueTime` est l'heure limite et `durationMinutes` le temps de travail estimé.
- Index sur `courseId` (jointures) et `dueDate` (tri par échéance).

### `focus_sessions` — séances d'étude
Alimente les statistiques du suivi de progression.

## Choix de représentation

| Type Kotlin | Colonne SQLite | Raison |
|---|---|---|
| `LocalDate` | `INTEGER` (jours depuis 1970) | tri et comparaison numériques rapides |
| `LocalTime` | `INTEGER` (minutes depuis minuit) | calcul de chevauchement simple |
| `DayOfWeek` | `INTEGER` (1–7) | norme ISO-8601 |
| énumérations | `TEXT` (nom) | lisible dans l'inspecteur de base de données |

Les conversions sont faites par la classe `Converters` (annotations `@TypeConverter`).

## Intégrité référentielle

- Supprimer un **cours** conserve ses tâches : leur `courseId` devient `NULL` (`ON DELETE SET NULL`).
- Supprimer une **tâche** conserve les séances d'étude associées (statistiques), leur `taskId` devient `NULL`.
- Supprimer une tâche supprime aussi sa photo du stockage privé et annule son rappel (`TaskRepository`).

## Pourquoi Room plutôt que `SQLiteOpenHelper` ?

Le cours a présenté `SQLiteOpenHelper`. Room est construit **par-dessus** : la base reste un fichier SQLite
standard, mais Room :
1. vérifie chaque requête SQL **à la compilation** (une faute de frappe dans un nom de colonne est détectée avant l'exécution) ;
2. génère le code de conversion `Cursor` ↔ objets ;
3. renvoie des `Flow` qui notifient l'interface à chaque changement ;
4. impose des paramètres liés, ce qui empêche l'injection SQL ;
5. exporte le schéma (documentation et migrations futures).

## Consulter la base pendant l'exécution

Android Studio ▸ **View ▸ Tool Windows ▸ App Inspection** ▸ onglet **Database Inspector**, puis choisir
`planora.db`. On peut y lancer des requêtes, par exemple :

```sql
SELECT title, type, priority, date(dueDate * 86400, 'unixepoch') AS echeance
FROM tasks WHERE isCompleted = 0 ORDER BY dueDate;
```
