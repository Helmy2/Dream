plugins {
    id("dream.kmp.library")
}

kotlin {
    android { namespace = "com.dream.template.shared.core.domain" }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
        }
    }
}
