<div align="center">

<img src="docs/images/logo.svg" alt="Logo Planora" width="96" />

# Planora

**Un agenda pour les étudiants qui ont aussi un emploi.**

</div>

---

## 1. À quoi sert Planora ?

Beaucoup d'étudiants travaillent en plus de leurs cours.
Il est facile d'oublier un devoir, ou de se rendre compte trop tard
qu'un examen tombe en même temps qu'un quart de travail.

Planora est une application pour téléphone Android qui aide à s'organiser.
Elle met au même endroit :

- les **cours** ;
- les **heures de travail** ;
- les **devoirs et les examens**.

Ensuite, Planora **vérifie l'horaire à votre place**.
Si un examen tombe pendant vos heures de travail, l'application vous prévient en rouge.

Planora fonctionne **sans Internet**. Vos informations restent dans votre téléphone.

## 2. À quoi ressemble l'application ?

| Accueil | Planning | Tâches | Focus | Progrès |
|---|---|---|---|---|
| ![Écran Accueil](docs/screenshots/01_accueil.png) | ![Écran Planning](docs/screenshots/02_planning.png) | ![Écran Tâches](docs/screenshots/03_taches.png) | ![Écran Focus](docs/screenshots/04_focus.png) | ![Écran Progrès](docs/screenshots/05_progres.png) |
| Le résumé de la journée et les alertes. | La semaine, heure par heure. | La liste des devoirs et des examens. | Un minuteur pour étudier. | Vos résultats de la semaine. |

*Ces captures montrent l'application en anglais. Elle existe aussi en français.*

## 3. Ce qu'il faut avant de commencer

Vous avez besoin de trois choses :

1. **Un ordinateur** (Windows, Mac ou Linux) avec au moins 8 Go de mémoire.
2. **Le logiciel gratuit Android Studio.**
   Téléchargez-le ici : <https://developer.android.com/studio>.
   Installez-le en gardant les choix proposés (cliquez sur **Next** jusqu'à la fin).
3. **Un téléphone Android 8.0 ou plus récent**, *ou* le téléphone virtuel fourni par Android Studio
   (appelé « émulateur »). L'émulateur suffit : pas besoin d'un vrai téléphone.

## 4. Installer Planora (une seule fois)

1. Ouvrez **Android Studio**.
2. Sur la fenêtre d'accueil, cliquez sur **Clone Repository**.
   *(Si un projet est déjà ouvert : menu **File**, puis **New**, puis **Project from Version Control…**)*
3. Dans la case **URL**, collez cette adresse :
   ```
   https://github.com/Naelle-git/planora.git
   ```
4. Cliquez sur **Clone**.
5. Si une fenêtre demande **Trust Project?**, cliquez sur **Trust Project**.
6. **Attendez.** Une barre de chargement tourne en bas à droite.
   La première fois, cela peut prendre de 5 à 15 minutes.
   C'est terminé quand la barre disparaît.
7. Si Android Studio propose d'installer quelque chose qui manque (« Install missing SDK »), cliquez sur **Install** ou **OK**.

## 5. Lancer Planora

1. En haut de la fenêtre, à côté du triangle vert ▶, choisissez un téléphone dans la liste.
   - S'il n'y en a aucun : cliquez sur **Device Manager** (icône de téléphone à droite),
     puis sur **+** et **Create Virtual Device**. Choisissez **Pixel**, puis cliquez sur **Next** et **Finish**.
2. Cliquez sur le **triangle vert ▶ (Run)**.
3. Attendez environ une minute. Un téléphone apparaît à l'écran et Planora s'ouvre.
4. Si le téléphone demande d'**autoriser les notifications**, touchez **Autoriser**.
   Planora pourra ainsi vous rappeler vos devoirs.

### Nom d'utilisateur et mot de passe

**Il n'y en a pas.** Planora n'a ni compte, ni serveur, ni base de données à installer.
La base de données (un fichier SQLite) se crée toute seule dans le téléphone au premier lancement.

## 6. Utiliser Planora

### La première fois

Au premier lancement, deux boutons apparaissent :

- **« Charger un exemple d'horaire »** : remplit l'application avec un exemple.
  C'est la meilleure façon de la découvrir. Un conflit entre un examen et le travail y est placé exprès.
- **« Commencer avec mon horaire »** : l'application démarre vide, pour entrer vos propres informations.

### Se déplacer dans l'application

En bas de l'écran, il y a cinq boutons. Touchez-en un pour changer d'écran.

| Bouton | Ce qu'il montre |
|---|---|
| 🏠 **Accueil** | La journée d'aujourd'hui, les alertes et la prochaine chose à faire. |
| 📅 **Planning** | La semaine complète. Touchez un jour pour voir ses heures. Les flèches ‹ › changent de semaine. |
| ✅ **Tâches** | Vos devoirs, examens et projets, du plus urgent au moins urgent. |
| ⏱️ **Focus** | Un minuteur : 25 minutes d'étude, puis une courte pause. Un son indique la fin. |
| 📈 **Progrès** | Ce que vous avez terminé et le temps passé à étudier. |

### Ajouter un cours, des heures de travail ou un devoir

1. Allez dans **Planning**.
2. Touchez le bouton rond **+** en bas à droite.
3. Choisissez **Ajouter un cours**, **Ajouter un quart de travail** ou **Ajouter une tâche**.
4. Remplissez les cases (nom, jour, heures…).
5. Touchez **Enregistrer**.

Si le nouvel élément tombe en même temps qu'un autre, un message rouge vous prévient tout de suite.

### Marquer un devoir comme terminé

Dans **Tâches**, touchez la petite case à gauche du devoir. Elle se coche.

### Supprimer un devoir

Dans **Tâches**, glissez le devoir avec le doigt vers la gauche.
Vous vous êtes trompé ? Touchez **Annuler** en bas de l'écran.

### Changer la langue ou les couleurs

1. Allez dans **Accueil**.
2. Touchez la **roue dentée ⚙️** en haut à droite (**Paramètres**).
3. Dans **Langue**, choisissez **Français** ou **English**.
4. Dans **Apparence**, choisissez **Clair**, **Sombre** ou **Automatique**.

## 7. En cas de problème

| Ce qui se passe | Ce qu'il faut faire |
|---|---|
| Le triangle vert ▶ est gris. | Attendez la fin du chargement (barre en bas à droite). Si rien ne bouge, menu **File**, puis **Sync Project with Gradle Files**. |
| Message « SDK location not found ». | Menu **File**, puis **Project Structure**, puis **SDK Location**. Cliquez sur **OK** pour accepter le dossier proposé. |
| Android Studio affiche des erreurs rouges après une mise à jour. | Menu **File**, puis **Invalidate Caches…**, puis **Invalidate and Restart**. |
| Android Studio propose de mettre à jour un « plugin ». | Ce n'est pas obligatoire. Vous pouvez cliquer sur **Ignore** ou fermer le message. |
| Le téléphone virtuel est très lent. | Fermez les autres programmes de l'ordinateur. Attendez qu'il ait fini de démarrer avant de cliquer sur ▶. |
| Je ne reçois pas de rappel. | Sur le téléphone : **Paramètres**, puis **Applications**, puis **Planora**, puis **Notifications**, et activez-les. |
| L'application est vide. | C'est normal si vous avez choisi « Commencer avec mon horaire ». Allez dans **Planning** et touchez **+** pour ajouter vos cours, votre travail et vos devoirs. |

D'autres solutions sont dans le [guide de déploiement](docs/DEPLOIEMENT.md#6-dépannage).

## 8. Les fichiers fournis

| Fichier ou dossier | À quoi il sert |
|---|---|
| `README.md` | Ce guide. |
| `app/` | Le code de l'application (en Kotlin), ses images, ses sons et ses textes en français et en anglais. |
| `app/src/test/` | Les tests automatiques qui vérifient les calculs (conflits, priorités, progression). |
| `app/src/androidTest/` | Les tests qui s'exécutent sur un téléphone ou un émulateur. |
| `requirements.txt` | **Le fichier des exigences** : les logiciels à installer et toutes les bibliothèques utilisées, avec leurs versions. |
| `gradle/libs.versions.toml` | La même liste de bibliothèques, dans le format lu par Gradle. Android Studio les télécharge tout seul. |
| `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts` | Les réglages de construction du projet. |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | L'outil qui construit l'application (pas besoin de l'installer séparément). |
| `docs/` | La documentation technique détaillée (voir ci-dessous). |
| `docs/screenshots/` | Les captures d'écran de ce guide. |
| `docs/Planora_Livrable3_Documentation.docx` | Le document technique du livrable 3 (architecture, algorithmes, classes, base de données, déploiement). |

## 9. Pour aller plus loin (documentation technique)

Ces documents sont destinés aux programmeurs et à l'enseignant.

| Document | Contenu |
|---|---|
| [Architecture](docs/ARCHITECTURE.md) | Les couches et modules de l'application, le diagramme des classes, les fils d'exécution, la sécurité. |
| [Algorithmes](docs/ALGORITHMES.md) | Comment Planora détecte les conflits, trie les tâches et calcule la progression. |
| [Base de données](docs/BASE_DE_DONNEES.md) | Les tables, leurs liens et le choix de Room (SQLite). |
| [Plan de tests](docs/PLAN_DE_TESTS.md) | Les tests automatiques et les scénarios de tests manuels. |
| [Déploiement](docs/DEPLOIEMENT.md) | L'installation en ligne de commande, les tests et la création d'un fichier APK signé. |

**Technologies :** Kotlin, Jetpack Compose (Material 3), architecture MVVM, Room (SQLite),
DataStore, Coroutines et Flow, WorkManager, SoundPool. Android 8.0 (API 26) minimum.
Aucun compte, mot de passe ni serveur n'est nécessaire.

## Auteure

**Naelle Mbapte**
Projet final du cours 420-DA4-AS (groupe 01901), Collège LaSalle, automne 2026.
Enseignant : Dara Aghamirkarimi.
