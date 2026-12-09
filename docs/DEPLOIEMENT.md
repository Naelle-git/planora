# Guide de déploiement

## 1. Prérequis

| Outil | Version |
|---|---|
| Android Studio | version récente (testé avec la branche 2026) |
| JDK | 17 ou plus (inclus dans Android Studio) |
| SDK Android | plateforme 36 (Android Studio la propose automatiquement) |
| Appareil | émulateur ou téléphone **Android 8.0 (API 26) ou plus** |

## 2. Récupérer le projet

**Avec Android Studio (recommandé)**
1. Écran d'accueil ▸ **Clone Repository** (ou menu **File ▸ New ▸ Project from Version Control…**).
2. **URL** : `https://github.com/Naelle-git/planora.git` — **Directory** : un dossier de votre choix.
3. Cliquer sur **Clone**, puis **Trust Project** si demandé.
4. Attendre la fin de la synchronisation Gradle (barre de progression en bas à droite).
   Si Android Studio propose d'installer un SDK manquant, accepter.

**En ligne de commande**
```bash
git clone https://github.com/Naelle-git/planora.git
cd planora
./gradlew assembleDebug      # Windows : gradlew.bat assembleDebug
```
L'APK est produit dans `app/build/outputs/apk/debug/app-debug.apk`.

## 3. Exécuter

1. Démarrer un émulateur (**Device Manager**) ou brancher un téléphone avec le *débogage USB* activé.
2. Choisir l'appareil dans la liste en haut, configuration **app**.
3. Cliquer sur **Run ▶** (Maj + F10).
4. Au premier lancement, autoriser les notifications et toucher **« Charger un exemple d'horaire »**.

## 4. Lancer les tests

```bash
./gradlew testDebugUnitTest          # tests unitaires et d'interface (JVM, sans émulateur)
./gradlew connectedDebugAndroidTest  # tests instrumentés (émulateur démarré)
```
Rapports HTML : `app/build/reports/tests/`.

## 5. Générer un APK signé (version publiée)

1. **Build ▸ Generate Signed App Bundle / APK…** ▸ **APK** ▸ Next.
2. **Create new…** pour créer un *keystore* (fichier `.jks`) : choisir un mot de passe fort et le conserver.
   ⚠️ Ne jamais publier ce fichier ni ses mots de passe sur GitHub.
3. Choisir la variante **release** ▸ **Create**.
4. L'APK signé se trouve dans `app/release/app-release.apk`. En version *release*, R8 réduit et obscurcit le code.

Pour installer l'APK sur un téléphone : le copier sur l'appareil et l'ouvrir (autoriser « sources inconnues »),
ou `adb install app-release.apk`.

## 6. Dépannage

| Problème | Solution |
|---|---|
| « SDK location not found » | **File ▸ Project Structure ▸ SDK Location**, ou laisser Android Studio créer `local.properties` |
| Gradle échoue après une mise à jour d'Android Studio | **File ▸ Invalidate Caches… ▸ Invalidate and Restart**, puis **Sync Project with Gradle Files** |
| Android Studio propose de mettre à jour le plugin Android Gradle | Facultatif : le projet fonctionne tel quel. Si vous acceptez, relancez la synchronisation |
| Pas de notification | Vérifier Paramètres ▸ Applications ▸ Planora ▸ Notifications ; sur émulateur, l'écran doit être déverrouillé |
| L'émulateur est très lent | **Device Manager** ▸ modifier l'appareil ▸ *Graphics : Hardware* ; fermer les autres applications |
