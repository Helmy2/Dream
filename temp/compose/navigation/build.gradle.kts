plugins {
    id("dream.compose")
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android { namespace = "com.dream.template.compose.navigation" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.compose.designsystem)
            implementation(libs.koin.compose)
            implementation(libs.koin.composeNavigation3)
            implementation(libs.compose.material3)
            api(libs.navigation3.runtime)
            implementation(libs.navigation3.ui)
        }
    }
}
