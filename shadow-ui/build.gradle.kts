// First Compose Multiplatform module. UI code lives in commonMain; Android is
// the first target that must run, JVM proves the same code is not Android-bound.
// Plugin versions are declared in the root project (shadow standalone, or the
// fork root when mounted as a submodule): Kotlin 2.5.0 / AGP 9.5.3 /
// Compose Multiplatform 1.13.0.
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    android {
        namespace = "cybernhl.matrix.shadow.ui"
        // Compose 1.13 AAR metadata requires compileSdk 37.1+; KMP DSL has no
        // top-level compileSdkMinor, use the CompileSdkSpec block.
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 24
    }
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:1.13.0")
            implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
            implementation("org.jetbrains.compose.material3:material3:1.13.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
            // Navigation 3 (JetBrains multiplatform build; 1.2.0 pairs with
            // Compose Multiplatform 1.13). Brings navigation3-runtime and
            // kotlinx-serialization-core transitively.
            implementation("org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0")
            val apiProject = if (rootProject.name == "ElementX") ":shadow:shadow-api" else ":shadow-api"
            implementation(project(apiProject))
        }
    }
}
