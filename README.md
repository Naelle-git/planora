<div align="center">

<img src="docs/images/logo.svg" alt="Logo Planora" width="96" />

# Planora

**L'agenda intelligent des étudiants qui travaillent.**
Cours, quarts de travail, devoirs et examens réunis dans une seule application Android,
avec détection automatique des conflits d'horaire.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Base%20de%20donn%C3%A9es-Room%20%2F%20SQLite-003B57?logo=sqlite&logoColor=white)
![Hors ligne](https://img.shields.io/badge/100%25-hors%20ligne-13A89E)

</div>

---

## Le problème

Concilier études et emploi, c'est jongler avec un horaire de cours, des quarts de travail qui changent
chaque semaine, des devoirs et des examens. Les agendas classiques mélangent tout sans rien signaler :
on s'aperçoit trop tard qu'un examen tombe pendant un quart de travail.

## La solution

Planora regroupe ces responsabilités au même endroit et **analyse l'horaire à votre place** :

| | Fonctionnalité | Détail |
|---|---|---|
| ⚠️ | **Détection des conflits** | Un examen pendant un quart de travail est signalé comme critique ; un cours qui chevauche le travail, comme avertissement. Alerte en direct dès la saisie. |
| 🏠 | **Tableau de bord** | Activités du jour, alertes, prochaines échéances, « À faire maintenant » et progression de la semaine. |
| 📅 | **Planning hebdomadaire** | Navigation par semaine, indicateurs par jour (conflit, surcharge), cours, travail, examens et remises. |
| ✅ | **Tâches (CRUD)** | Devoirs, examens, projets : date limite, priorité, cours, durée, notes, photo jointe. Recherche, filtres, suppression par balayage avec annulation. |
| 🧠 | **Tri intelligent** | Un score combine l'urgence (jours restants) et l'importance (priorité, examen) pour suggérer quoi faire en premier. |
| ⏱️ | **Minuteur Focus** | Méthode Pomodoro avec anneau animé, sons de fin de séance et enregistrement du temps d'étude. |
| 📈 | **Suivi de progression** | Taux de réussite, tâches en retard, série de jours d'étude, histogramme du temps d'étude, progression par cours. |
| 🔔 | **Rappels** | Notification avant chaque échéance (délai réglable), même application fermée (WorkManager). |
| 🌐 | **Français / English** | Interface complète dans les deux langues, changement de langue dans l'application. |
| 🔒 | **Privé et hors ligne** | Aucune permission Internet. Les données restent sur le téléphone et sont exclues des sauvegardes cloud. |

## Aperçu

| Accueil | Planning | Tâches | Focus | Progrès |
|---|---|---|---|---|
| ![Accueil](docs/screenshots/01_accueil.png) | ![Planning](docs/screenshots/02_planning.png) | ![Tâches](docs/screenshots/03_taches.png) | ![Focus](docs/screenshots/04_focus.png) | ![Progrès](docs/screenshots/05_progres.png) |

> Astuce : au premier lancement, touchez **« Charger un exemple d'horaire »** pour découvrir l'application
> avec un horaire réaliste (un conflit examen/travail y est volontairement placé).

## Technologies

- **Kotlin** et **Jetpack Compose** (Material 3, thème clair/sombre, icône adaptative)
- Architecture **MVVM** + patron **Repository**, injection de dépendances manuelle
- **Room** (SQLite) pour la base de données locale, **DataStore** pour les préférences
- **Coroutines** et **Flow** pour les traitements asynchrones et l'interface réactive
- **WorkManager** pour les rappels, **SoundPool** pour les sons, **Photo Picker** pour les images
- **Navigation Compose**, **AppCompat** (langue par application)
- Tests : **JUnit 4**, **Robolectric** + **Roborazzi** (tests d'interface sans émulateur), tests instrumentés Room

## Démarrer

Prérequis : Android Studio récent, JDK 17+ (fourni avec Android Studio), un émulateur ou un téléphone Android 8.0+.

1. Dans Android Studio : **File > New > Project from Version Control…**
2. URL : `https://github.com/Naelle-git/planora.git`, puis **Clone**.
3. Attendre la fin de la synchronisation Gradle, choisir un appareil et cliquer sur **Run ▶**.

Le guide complet (APK signé, dépannage) est dans [docs/DEPLOIEMENT.md](docs/DEPLOIEMENT.md).

Lancer les tests en ligne de commande :

```bash
./gradlew testDebugUnitTest        # tests unitaires + tests d'interface Robolectric
./gradlew connectedDebugAndroidTest # tests instrumentés (émulateur démarré)
```

## Documentation

| Document | Contenu |
|---|---|
| [Architecture](docs/ARCHITECTURE.md) | Couches, diagramme des classes, flux de données, fils d'exécution, sécurité |
| [Algorithmes](docs/ALGORITHMES.md) | Détection des conflits, tri intelligent, planning, progression, rappels |
| [Base de données](docs/BASE_DE_DONNEES.md) | Schéma, tables, relations, choix de Room |
| [Plan de tests](docs/PLAN_DE_TESTS.md) | Tests automatisés et scénarios de tests manuels |
| [Déploiement](docs/DEPLOIEMENT.md) | Installation, exécution, génération d'un APK signé |

## Structure du projet

```
app/src/main/java/com/planora/app/
├── data/          Données : entités Room, DAO, dépôts, préférences, données de démo
├── domain/        Algorithmes purs (sans Android) : conflits, priorités, planning, progression, validation
├── di/            Conteneur de dépendances
├── media/         Sons (SoundPool) et images (import sécurisé des photos)
├── reminders/     Rappels : WorkManager et notifications
└── ui/            Écrans Compose et ViewModels (dashboard, planning, tasks, schedule, focus, progress, settings)
```

## Évolutions possibles

- Synchronisation optionnelle avec un compte (Firebase) et sauvegarde chiffrée
- Import de l'horaire de cours (fichier .ics d'Omnivox)
- Widget d'écran d'accueil « Aujourd'hui »
- Minuteur Focus en service de premier plan (continue écran éteint)
- Suggestion automatique de créneaux d'étude dans les trous de l'horaire

## Auteure

Projet final du cours **420-DA4 — Programmation d'applications mobiles** (Collège LaSalle), décembre 2026.
