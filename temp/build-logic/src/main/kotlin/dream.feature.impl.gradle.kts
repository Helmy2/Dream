// Feature presentation module (<feature>-impl): Android-only Compose screens and ViewModels.
plugins {
    id("dream.compose")
}

val libs = versionCatalogs.named("libs")

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(libs.findLibrary("turbine").get())
        }
    }
}
