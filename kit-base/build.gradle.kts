// kit-base : couleurs, police Outfit et textes communs. Des ressources seulement, sans code :
// toutes les apps peuvent l'utiliser, avec ou sans Compose, et pour leurs widgets.
plugins {
    id("com.android.library")
}

android {
    namespace = "io.github.auborddulit.kit.base"
    // Une app peut imposer sa propre version avec kit.compileSdk=… dans son gradle.properties.
    compileSdk = providers.gradleProperty("kit.compileSdk").orNull?.toInt() ?: 36
    defaultConfig {
        minSdk = 24
    }
}
