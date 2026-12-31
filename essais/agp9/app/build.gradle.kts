plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// La fabrication commune : version, signature, journal, traductions.
apply(from = rootProject.file("../../gradle/commun/app.gradle"))

android {
    namespace = "io.github.auborddulit.essai"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    defaultConfig {
        applicationId = "io.github.auborddulit.essai"
        minSdk = 29
        targetSdk = 37
        versionName = "0.1"
    }
}

dependencies {
    implementation(project(":kit-compose"))
    implementation(project(":kit-nextcloud"))
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
}
