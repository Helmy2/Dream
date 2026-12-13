plugins {
    id("dream.compose")
}

kotlin {
    android {
        namespace = "com.dream.template.compose.core.strings"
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
    packageOfResClass = "com.dream.template.compose.core.strings"
    publicResClass = true
}
