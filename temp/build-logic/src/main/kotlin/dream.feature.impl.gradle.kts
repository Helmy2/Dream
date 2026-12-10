// Feature presentation module (<feature>-impl): Android-only Compose screens and ViewModels.
plugins {
    id("dream.compose")
}

val libs = versionCatalogs.named("libs")

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("koin-composeViewModel").get())
            implementation(libs.findLibrary("koin-composeNavigation3").get())
        }
        commonTest.dependencies {
            implementation(libs.findLibrary("turbine").get())
        }
    }
}
