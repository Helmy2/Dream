// Compose UI module (Android only in Dream; iOS UI is SwiftUI).
plugins {
    id("dream.kmp.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

val libs = versionCatalogs.named("libs")
fun lib(alias: String) = libs.findLibrary(alias).get()

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(lib("androidx-lifecycle-runtimeCompose"))
            implementation(lib("compose-icons-core"))
            implementation(lib("compose-uiToolingPreview"))
            implementation(lib("kotlinx-coroutines-core"))
        }
    }
}

dependencies {
    "androidRuntimeClasspath"(lib("compose-uiTooling"))
}
