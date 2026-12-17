// kit-compose : thème et composants Jetpack Compose du kit (voir GUIDE-DE-STYLE.md).
// S'utilise avec kit-base, qui apporte les couleurs, la police et les textes.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Android Gradle Plugin 9 compile le Kotlin lui-même ; avant la version 9, il faut le plugin Kotlin.
if (com.android.Version.ANDROID_GRADLE_PLUGIN_VERSION.substringBefore('.').toInt() < 9) {
    apply(plugin = "org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.auborddulit.kit"
    // Une app peut imposer sa propre version avec kit.compileSdk=… dans son gradle.properties.
    compileSdk = providers.gradleProperty("kit.compileSdk").orNull?.toInt() ?: 36
    defaultConfig {
        minSdk = 24
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}

dependencies {
    api(project(":kit-base"))
    // Version la plus ancienne parmi les apps : l'app qui a une version plus récente l'emporte.
    api(platform("androidx.compose:compose-bom:2025.05.01"))
    api("androidx.compose.material3:material3")
    api("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.core:core-ktx:1.13.1")
}
