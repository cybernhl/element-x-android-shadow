// First Compose Multiplatform module. UI code lives in commonMain; Android is
// the first target that must run, JVM proves the same code is not Android-bound.
// Plugin versions are pinned here so the module builds both standalone (this
// repo) and mounted in the fork (which uses Kotlin 2.5.0 / AGP 9.5.3 /
// compileSdk 37.1, matching Compose Multiplatform 1.13.0).
plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.5.0"
    id("com.android.kotlin.multiplatform.library") version "9.5.3"
    id("org.jetbrains.compose") version "1.13.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
}

kotlin {
    androidLibrary {
        namespace = "cybernhl.matrix.shadow.ui"
        compileSdk = 37
        compileSdkMinor = 1
        minSdk = 24
    }
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            val apiProject = if (rootProject.name == "ElementX") ":shadow:shadow-api" else ":shadow-api"
            implementation(project(apiProject))
        }
    }
}
