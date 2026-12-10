plugins {
    id("dream.compose")
}

kotlin {
    android { namespace = "com.dream.template.shared.umbrella.ui" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.umbrellaCore)
            implementation(projects.shared.corePresentation)
            implementation(projects.shared.coreStrings)
            api(projects.shared.designsystem)
            api(projects.shared.navigation)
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
