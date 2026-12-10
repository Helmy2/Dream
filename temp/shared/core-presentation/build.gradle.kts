plugins {
    id("dream.kmp.library")
}

kotlin {
    android { namespace = "com.dream.template.shared.core.presentation" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.coreDomain)
            api(libs.androidx.lifecycle.viewmodel)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
