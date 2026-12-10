plugins {
    id("dream.compose")
}

kotlin {
    android { namespace = "com.dream.template.shared.designsystem" }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
        }
    }
}
