plugins {
    id("dream.compose")
}

kotlin {
    android {
        namespace = "com.dream.template.shared.core.strings"
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.components.resources)
        }
    }
}

compose.resources {
    packageOfResClass = "com.dream.template.shared.core.strings"
    publicResClass = true
}
