// Projet autonome du kit : sert seulement à le vérifier (GitHub Actions).
// Dans une app, ce fichier est ignoré : l'app inclut directement kit-base et kit-compose.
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
include(":kit-base", ":kit-compose")
