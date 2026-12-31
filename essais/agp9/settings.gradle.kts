// Essai du kit avec les outils de fabrication récents (ceux de Task Norris et Padpermi) :
// Android Gradle Plugin 9, Kotlin intégré, Android 37.2. Lancé par GitHub Actions.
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
rootProject.name = "essai-agp9"
include(":app")
include(":kit-base")
project(":kit-base").projectDir = file("../../kit-base")
include(":kit-code")
project(":kit-code").projectDir = file("../../kit-code")
include(":kit-compose")
project(":kit-compose").projectDir = file("../../kit-compose")
include(":kit-nextcloud")
project(":kit-nextcloud").projectDir = file("../../kit-nextcloud")
