rootProject.name = "DreamKmpBase"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Module list: one include per module; the Gradle path mirrors the directory.
include(":shared:core-domain")
include(":shared:core-presentation")
include(":shared:core-data")
include(":shared:core-testing")
include(":shared:core-strings")
include(":shared:designsystem")
include(":shared:navigation")
include(":shared:umbrella-core")
include(":shared:umbrella-ui")
include(":androidApp")
include(":archtest")
