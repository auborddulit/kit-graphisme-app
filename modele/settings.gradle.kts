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
rootProject.name = "@@DEPOT@@"
include(":app")

// Kit graphisme commun aux apps d'auborddulit (sous-module Git, voir kit-graphisme-app/BRANCHER-LE-KIT.md).
for (brique in listOf("kit-base", "kit-code", "kit-compose")) {
    include(":$brique")
    project(":$brique").projectDir = file("kit-graphisme-app/$brique")
}
