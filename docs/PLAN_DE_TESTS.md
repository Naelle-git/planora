# Plan de tests

## 1. Stratégie

| Niveau | Outil | Emplacement | Exécution |
|---|---|---|---|
| Tests unitaires (algorithmes, validation, conversions) | JUnit 4 | `app/src/test/…/domain`, `reminders`, `data`, `media` | `./gradlew testDebugUnitTest` (sans émulateur) |
| Tests d'interface de bout en bout + captures | Robolectric + Compose UI Test + Roborazzi | `app/src/test/…/ui/AppScreenshotTest.kt` | `./gradlew testDebugUnitTest` (sans émulateur) |
| Tests instrumentés de la base de données | AndroidX Test + Room en mémoire | `app/src/androidTest/…/TaskDaoTest.kt` | `./gradlew connectedDebugAndroidTest` (émulateur démarré) |
| Tests manuels | Scénarios ci-dessous | — | Émulateur Pixel 9 API 35 + téléphone réel |

Dans Android Studio, on peut aussi faire un clic droit sur le dossier `app/src/test` ▸ **Run 'Tests in…'**.

## 2. Tests automatisés

| Classe | Ce qui est vérifié |
|---|---|
| `TimeMathTest` | chevauchement d'intervalles (cas limites : intervalles qui se touchent, inclus, séparés), durée commune |
| `WeeklyPlannerTest` | lundi de la semaine, 7 jours, tri par heure, quart hebdomadaire, tâches terminées masquées, charge horaire |
| `ConflictDetectorTest` | examen/travail = critique, cours/travail = avertissement, enchaînement sans conflit, remise sans conflit, ordre, surcharge |
| `TaskPrioritizerTest` | calcul du score, urgence vs importance, égalité, tâches terminées ignorées |
| `ProgressCalculatorTest` | taux de réussite, retards, répartition des minutes par jour, série de jours |
| `InputValidatorTest` | champs obligatoires, longueur maximale, nettoyage, plages horaires, durées |
| `ReminderSchedulerTest` | délai de rappel normal, échéance proche, échéance passée |
| `ConvertersTest` | aller-retour des conversions Room, valeur inconnue sans plantage |
| `ImageStorageTest` | facteur de réduction des photos |
| `AppScreenshotTest` | écran d'accueil vide, chargement de la démo, navigation dans les 5 onglets, contenu affiché, captures |
| `TaskDaoTest` (instrumenté) | CRUD d'une tâche, suppression d'un cours qui conserve ses tâches (SET NULL) |

## 3. Scénarios de tests manuels

Préparation : installer l'application sur l'émulateur, Paramètres ▸ « Effacer toutes mes données ».

| # | Fonctionnalité | Étapes | Résultat attendu | Résultat |
|---|---|---|---|---|
| M1 | Premier lancement | Ouvrir l'application | Écran « Bienvenue dans Planora » ; demande de permission de notifications (Android 13+) | ☐ |
| M2 | Données de démo | Toucher « Charger un exemple d'horaire » | Tableau de bord rempli : activités du jour, échéances, progression | ☐ |
| M3 | Ajouter un cours | Planning ▸ + ▸ Ajouter un cours ; nom « Maths », lundi 13 h–15 h, couleur verte ; Enregistrer | Le cours apparaît le lundi dans le planning, en vert | ☐ |
| M4 | Validation | Ajouter un cours sans nom, ou fin 10 h avant début 11 h | Messages « Ce champ est obligatoire » / « La fin doit être après le début » ; rien n'est enregistré | ☐ |
| M5 | Ajouter un quart | Planning ▸ + ▸ quart ; « Épicerie », mercredi 12 h–17 h, chaque semaine | Quart visible chaque mercredi des semaines suivantes | ☐ |
| M6 | Conflit en direct | Nouvelle tâche ▸ type Examen ▸ mercredi 15 h, 60 min | Carte rouge « Cet examen tombe pendant ton quart chez Épicerie » avant même d'enregistrer | ☐ |
| M7 | Conflit dans le planning | Enregistrer M6, ouvrir le planning du mercredi | Point rouge sur le jour, carte « Examen en conflit », événements bordés de rouge ; alerte sur l'accueil | ☐ |
| M8 | Modifier une tâche | Toucher une tâche, changer la priorité, Enregistrer | Changement visible dans la liste et l'ordre du tri intelligent | ☐ |
| M9 | Terminer une tâche | Cocher une tâche | Son court, tâche barrée / déplacée dans « Terminées », progression mise à jour | ☐ |
| M10 | Supprimer et annuler | Balayer une tâche vers la gauche, puis « Annuler » | La tâche disparaît puis réapparaît | ☐ |
| M11 | Recherche et filtres | Tâches ▸ loupe ▸ « SQL » ; filtres À faire / Terminées / Toutes | Seules les tâches correspondantes sont affichées | ☐ |
| M12 | Photo jointe | Modifier une tâche ▸ Joindre une photo ▸ choisir une image | Aperçu affiché ; icône photo dans la liste ; retirer la photo fonctionne | ☐ |
| M13 | Minuteur | Paramètres ▸ concentration 5 min ; Focus ▸ Démarrer ; attendre | Anneau qui progresse, écran allumé, son à la fin, passage en « Pause », séance comptée dans Progrès | ☐ |
| M14 | Pause / arrêt | Démarrer, Pause, reprendre, Arrêter après 2 min | Le temps reprend où il était ; 2 min enregistrées | ☐ |
| M15 | Rappel | Créer une tâche due dans 30 min avec rappel ; attendre ~1 min | Notification « À remettre bientôt » ; la toucher ouvre Planora | ☐ |
| M16 | Rappel annulé | Créer une tâche due dans 30 min, la cocher immédiatement | Aucune notification | ☐ |
| M17 | Langue | Paramètres ▸ Langue ▸ English | Toute l'interface passe en anglais (dates comprises) ; le choix est conservé après redémarrage | ☐ |
| M18 | Rotation / mode sombre | Tourner l'écran pendant le minuteur ; activer le thème sombre du téléphone | Aucune perte de données ; couleurs adaptées et lisibles | ☐ |
| M19 | Hors ligne | Activer le mode avion, utiliser l'application | Tout fonctionne normalement | ☐ |
| M20 | Persistance | Fermer l'application (balayer), la rouvrir | Toutes les données sont conservées | ☐ |
| M21 | Suppression d'un cours | Supprimer un cours qui a des tâches | Confirmation demandée ; les tâches restent, sans cours associé | ☐ |
| M22 | Tout effacer | Paramètres ▸ Effacer toutes mes données ▸ Supprimer | Retour à l'écran de bienvenue | ☐ |

## 4. Critères de réussite

- 100 % des tests automatisés passent.
- Tous les scénarios manuels M1 à M22 donnent le résultat attendu sur l'émulateur API 35.
- Aucun plantage pendant l'ensemble des tests.
