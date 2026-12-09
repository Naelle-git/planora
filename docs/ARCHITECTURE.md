# Architecture de Planora

## 1. Vue d'ensemble

Planora suit l'architecture recommandée par Google pour Android : **MVVM** (Modèle – Vue – VueModèle)
avec une **couche de données** isolée par des dépôts (*Repository*). Les algorithmes métier sont regroupés
dans une **couche domaine** écrite en Kotlin pur, sans dépendance à Android, ce qui les rend faciles à tester.

```mermaid
flowchart TB
    subgraph UI["Couche interface (ui/)"]
        S["Écrans Jetpack Compose<br/>DashboardScreen, PlanningScreen, TasksScreen,<br/>TaskEditScreen, FocusScreen, ProgressScreen, SettingsScreen…"]
        VM["ViewModels<br/>exposent un StateFlow d'état d'écran"]
        S -- "événements (clic, saisie)" --> VM
        VM -- "état (StateFlow)" --> S
    end
    subgraph DOMAIN["Couche domaine (domain/) — Kotlin pur"]
        D["WeeklyPlanner · ConflictDetector · TaskPrioritizer<br/>ProgressCalculator · InputValidator"]
    end
    subgraph DATA["Couche données (data/)"]
        R["Dépôts<br/>ScheduleRepository · TaskRepository<br/>FocusRepository · SettingsRepository"]
        DB[("Room / SQLite<br/>planora.db")]
        DS[("DataStore<br/>préférences")]
        R --> DB
        R --> DS
    end
    subgraph SYS["Services Android"]
        WM["WorkManager<br/>ReminderWorker"]
        SP["SoundPool"]
        IMG["Stockage privé<br/>des photos"]
    end
    VM --> D
    VM --> R
    R --> WM
    R --> IMG
    VM --> SP
```

**Principe du flux de données unidirectionnel** : la base de données est la *source unique de vérité*.
Les DAO renvoient des `Flow` ; quand une ligne change, Room émet une nouvelle liste, le ViewModel recalcule
l'état (planning, conflits, statistiques) et Compose redessine uniquement ce qui a changé.

## 2. Organisation des paquets

| Paquet | Rôle | Classes principales |
|---|---|---|
| `data.local.entity` | Tables de la base (entités Room) | `CourseEntity`, `WorkShiftEntity`, `TaskEntity`, `FocusSessionEntity`, `TaskType`, `Priority` |
| `data.local.dao` | Requêtes SQL vérifiées à la compilation | `CourseDao`, `WorkShiftDao`, `TaskDao`, `FocusSessionDao` |
| `data.local` | Base de données et convertisseurs | `PlanoraDatabase`, `Converters` |
| `data.repository` | Accès aux données pour l'interface | `ScheduleRepository`, `TaskRepository`, `FocusRepository` |
| `data.prefs` | Préférences utilisateur | `SettingsRepository`, `UserSettings` |
| `data.demo` | Jeu de données de démonstration | `DemoData` |
| `domain` | Algorithmes métier (voir [ALGORITHMES.md](ALGORITHMES.md)) | `WeeklyPlanner`, `ConflictDetector`, `TaskPrioritizer`, `ProgressCalculator`, `InputValidator`, `TimeMath`, `ScheduleEvent` |
| `di` | Création et partage des objets | `AppContainer` |
| `media` | Sons et images | `SoundPlayer`, `ImageStorage` |
| `reminders` | Rappels en arrière-plan | `ReminderScheduler`, `ReminderWorker`, `NotificationHelper` |
| `ui.*` | Écrans et ViewModels | un sous-paquet par fonctionnalité |
| `ui.components` | Composants réutilisables | `EventRow`, `TaskRow`, `DateField`, `TimeField`, `EmptyState`, `ColorPicker`… |
| `ui.theme` | Couleurs, typographie, formes | `PlanoraTheme` |
| `ui.navigation` | Navigation entre écrans | `PlanoraApp`, `Routes`, `TopLevelDestination` |

## 3. Diagramme des classes principales

```mermaid
classDiagram
    class PlanoraApplication { +container: AppContainer }
    class AppContainer {
        +scheduleRepository
        +taskRepository
        +focusRepository
        +settingsRepository
        +soundPlayer
        +resetAllData()
        +loadDemoDataIfEmpty()
    }
    class PlanoraDatabase { +courseDao() +workShiftDao() +taskDao() +focusSessionDao() }
    class TaskRepository { +tasks: Flow +saveTask() +setCompleted() +deleteTask() }
    class ScheduleRepository { +courses: Flow +shifts: Flow +saveCourse() +saveShift() }
    class ReminderScheduler { +schedule(task) +cancel(id) +computeDelay() }
    class ReminderWorker { +doWork() }
    class WeeklyPlanner { +eventsForWeek() +busyMinutes() }
    class ConflictDetector { +detectForWeek() +overloadedDays() }
    class TaskPrioritizer { +score() +rank() +nextBest() }
    class DashboardViewModel { +uiState: StateFlow }
    class PlanningViewModel { +uiState: StateFlow }
    class FocusViewModel { +state: StateFlow +start() +pause() +stop() }

    PlanoraApplication --> AppContainer
    AppContainer --> PlanoraDatabase
    AppContainer --> TaskRepository
    AppContainer --> ScheduleRepository
    TaskRepository --> ReminderScheduler
    ReminderScheduler ..> ReminderWorker : planifie
    DashboardViewModel --> WeeklyPlanner
    DashboardViewModel --> ConflictDetector
    DashboardViewModel --> TaskPrioritizer
    PlanningViewModel --> ConflictDetector
    FocusViewModel --> TaskRepository
```

## 4. Navigation

Une seule activité (`MainActivity`) héberge toute l'interface Compose. `PlanoraApp` contient la barre de
navigation du bas (5 onglets) et le graphe `NavHost` :

| Route | Écran | Accès |
|---|---|---|
| `dashboard` | Tableau de bord | onglet Accueil |
| `planning` | Planning hebdomadaire | onglet Planning |
| `tasks` | Liste des tâches | onglet Tâches |
| `focus` | Minuteur Focus | onglet Focus |
| `progress` | Suivi de progression | onglet Progrès |
| `schedule` | Mon horaire (cours et quarts) | Planning ▸ icône calendrier |
| `settings` | Paramètres | Accueil ▸ icône engrenage |
| `task_edit?id=&date=` | Ajout / modification d'une tâche | bouton +, toucher une tâche |
| `course_edit?id=` | Ajout / modification d'un cours | Mon horaire, Planning |
| `shift_edit?id=&date=` | Ajout / modification d'un quart | Mon horaire, Planning |

## 5. Fils d'exécution (coroutines)

L'interface Android n'a qu'un **fil principal** : tout traitement long doit en sortir pour éviter que l'écran fige.

| Où | Mécanisme | Pourquoi |
|---|---|---|
| Accès à la base | fonctions `suspend` des DAO ; Room exécute sur ses propres fils | les requêtes SQL ne bloquent jamais l'interface |
| Flux réactifs | `Flow` + `combine` + `stateIn(viewModelScope)` | recalcul automatique et annulé quand l'écran disparaît |
| Actions de l'utilisateur | `viewModelScope.launch { … }` | enregistrer, supprimer, cocher sans bloquer |
| Minuteur Focus | coroutine qui boucle avec `delay(250)` | « tic » non bloquant, annulable (`Job.cancel()`) |
| Photos | `withContext(Dispatchers.IO)` | lecture, réduction et compression des images |
| Réinitialisation | `withContext(Dispatchers.IO)` | `clearAllTables()` est interdit sur le fil principal |
| Rappels | `CoroutineWorker` (WorkManager) | exécution différée, même application fermée |
| Sons | `SoundPool.load()` | décodage asynchrone des fichiers audio |
| Création de la base | `synchronized` + `@Volatile` | une seule instance même si deux fils la demandent |

## 6. Multimédia

- **Sons** (`res/raw/*.wav`, créés pour le projet) : fin de séance de concentration, fin de pause, tâche terminée.
  Joués avec `SoundPool`, désactivables dans les paramètres.
- **Images** : icône adaptative (vectorielle, avec version monochrome pour Android 13+), illustrations
  vectorielles des états vides, photos jointes aux tâches via le *Photo Picker* du système.

## 7. Internationalisation

- Aucun texte n'est écrit dans le code : tout est dans `res/values/strings.xml` (français, langue par défaut)
  et `res/values-en/strings.xml` (anglais), y compris les **pluriels** (`<plurals>`).
- Les dates, heures et noms de jours sont formatés selon la langue active (`DateTimeFormatter` + `Locale`).
- Changement de langue **dans l'application** (Paramètres ▸ Langue) grâce à `AppCompatDelegate.setApplicationLocales`,
  mémorisé automatiquement ; sur Android 13+, la langue est aussi réglable dans les paramètres du téléphone
  (`generateLocaleConfig`).

## 8. Programmation sécurisée

| Mesure | Mise en œuvre |
|---|---|
| Aucune injection SQL | requêtes Room à paramètres liés (`:id`), vérifiées à la compilation |
| Validation des saisies | `InputValidator` : champs obligatoires, longueurs maximales, plages horaires, durées |
| Nettoyage des saisies | suppression des caractères de contrôle invisibles, espaces superflus |
| Données privées | stockage interne de l'application uniquement ; aucune permission Internet |
| Sauvegardes | `allowBackup="false"` et `data_extraction_rules.xml` : rien n'est copié dans le cloud |
| Photos | type MIME vérifié, image réduite et recompressée, copiée dans le dossier privé ; protection contre la traversée de répertoires lors de la suppression |
| Composants | seule l'activité de lancement est exportée ; `PendingIntent.FLAG_IMMUTABLE` |
| Permissions | une seule permission (notifications), demandée au moment opportun, l'application fonctionne si elle est refusée |
| Version publiée | R8 : code réduit et obscurci, journaux de débogage retirés |
| Robustesse | valeur inconnue en base → valeur par défaut au lieu d'un plantage ; suppression confirmée ou annulable |

## 9. Choix techniques justifiés

- **Room plutôt que `SQLiteOpenHelper`** (vu en classe) : Room est une couche au-dessus de SQLite qui garde les
  mêmes concepts (tables, requêtes SQL) mais vérifie le SQL à la compilation, supprime le code répétitif
  (`Cursor`, `ContentValues`) et fournit des `Flow` réactifs. C'est la solution recommandée par Google.
- **Injection manuelle plutôt que Hilt** : un seul `AppContainer` lisible suffit pour une application de cette taille.
- **Algorithmes dans `domain/` sans Android** : testables en millisecondes sur la JVM, réutilisables.
- **WorkManager plutôt qu'AlarmManager** : respecte les économies de batterie et survit aux redémarrages
  sans permission spéciale.
