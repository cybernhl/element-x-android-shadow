// Pure Kotlin/JVM: no Android dependency, so this can move to CMP commonMain later.
// No plugin version here: the fork root declares kotlin.jvm (apply false) with the
// version from its catalog; standalone, shadow/settings.gradle.kts pins it.
plugins {
    id("org.jetbrains.kotlin.jvm")
}
