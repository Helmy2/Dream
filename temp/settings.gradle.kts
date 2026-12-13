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

include(":shared:core-domain")
include(":compose:core-presentation")
include(":compose:core-strings")
include(":compose:designsystem")
include(":compose:navigation")
include(":shared:umbrella-core")
include(":compose:umbrella-ui")
include(":androidApp")
include(":archtest")
