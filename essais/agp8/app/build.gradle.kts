plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// La fabrication commune : version, signature, journal, traductions.
apply(from = rootProject.file("../../gradle/commun/app.gradle"))

android {
    namespace = "io.github.auborddulit.essai8"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.auborddulit.essai8"
        minSdk = 26
        targetSdk = 35
        versionCode = 100 // décalage : cette app avait déjà des versions plus grandes
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":kit-code"))
}
