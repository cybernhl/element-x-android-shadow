// Standalone shape check only. When mounted in the fork as a submodule, the fork's
// settings.gradle.kts includes these modules directly and this file is not read.
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.jetbrains.kotlin.jvm") {
                useVersion("2.5.0")
            }
        }
    }
}
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}
rootProject.name = "element-x-android-shadow"
include(":shadow-api")
include(":shadow-impl")
include(":shadow-ui")
