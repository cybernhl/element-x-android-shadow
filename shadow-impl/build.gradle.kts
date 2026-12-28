plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    // Mounted in the fork this project is :shadow:shadow-impl and the api is
    // :shadow:shadow-api; standalone in this repo they are :shadow-impl / :shadow-api.
    val apiProject = if (rootProject.name == "ElementX") ":shadow:shadow-api" else ":shadow-api"
    implementation(project(apiProject))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
}
