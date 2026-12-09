/*
 * Fichier de configuration Gradle du projet Planora.
 * Déclare les dépôts où Gradle télécharge les plugins et les bibliothèques,
 * puis inclut le module unique de l'application (:app).
 */
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Planora"
include(":app")
