// Projet autonome du kit : sert seulement à le vérifier (GitHub Actions).
// Dans une app, ce fichier est ignoré : l'app inclut directement kit-base, kit-compose et, si elle se connecte à un Nextcloud, kit-nextcloud.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "kit-graphisme-app"
include(":kit-base", ":kit-code", ":kit-compose", ":kit-nextcloud")
