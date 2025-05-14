// settings.gradle.kts

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // Crucial for resolving plugins by ID
    }
    plugins {
        // Declare the plugins your project will use with their versions.
        // This allows subprojects to apply them by ID without specifying the version again.
        id("com.android.application") version "8.4.1" // Use the specific AGP version
        id("org.jetbrains.kotlin.android") version "2.0.0" // Use the specific Kotlin version
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" // <<< CRITICAL: Use the Kotlin version
        id("com.google.devtools.ksp") version "2.0.0-1.0.21" // Use the specific KSP version
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "RkBuildWithGrit"
include(":app")