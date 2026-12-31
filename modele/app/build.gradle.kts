plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Du kit : version, signature, journal « Quoi de neuf », contrôle des traductions ; puis le faux téléphone des essais.
apply(from = rootProject.file("kit-graphisme-app/gradle/commun/app.gradle"))
apply(from = rootProject.file("kit-graphisme-app/gradle/commun/faux-telephone.gradle"))

android {
    namespace = "io.github.auborddulit.@@PAQUET@@"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    defaultConfig {
        applicationId = "io.github.auborddulit.@@PAQUET@@"
        minSdk = @@MIN@@
        targetSdk = 37
        versionName = "0.1" // X.Y décidé ici ; le numéro de fabrication s'ajoute tout seul
    }
}

dependencies {
    implementation(project(":kit-compose"))

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")

    // Essais des écrans sur un faux téléphone : rien de tout cela n'est dans l'APK.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
