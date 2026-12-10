plugins {
    id("dream.android.app")
}

android {
    namespace = "com.dream.template.android"

    defaultConfig {
        applicationId = "com.dream.template.android"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(projects.shared.umbrellaCore)
    implementation(projects.shared.umbrellaUi)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    debugImplementation(libs.compose.uiTooling)
}
