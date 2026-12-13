plugins {
    id("dream.compose")
}

kotlin {
    android { namespace = "com.dream.template.compose.umbrella.ui" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.umbrellaCore)
            implementation(projects.compose.corePresentation)
            implementation(projects.compose.coreStrings)
            api(projects.compose.designsystem)
            api(projects.compose.navigation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.koin.core)
            implementation(libs.koin.composeNavigation3)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.koin.test)
        }
    }
}
