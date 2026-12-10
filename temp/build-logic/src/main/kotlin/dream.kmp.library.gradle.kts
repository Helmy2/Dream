// Shared module that runs on Android and iOS (pure Kotlin: domain, data, presentation logic).
plugins {
    id("dream.kmp.android")
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
}
