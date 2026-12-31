// Essai du kit avec les outils de fabrication les plus anciens parmi les apps (Data Vador, Paillasson…) :
// Android Gradle Plugin 8.7, plugin Kotlin séparé, Android 35, sans Compose. Lancé par GitHub Actions.
pluginManagement {
    repositories {
        google()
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
rootProject.name = "essai-agp8"
include(":app")
include(":kit-base")
project(":kit-base").projectDir = file("../../kit-base")
include(":kit-code")
project(":kit-code").projectDir = file("../../kit-code")
