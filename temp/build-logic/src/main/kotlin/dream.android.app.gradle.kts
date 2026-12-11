// Android host app shell (androidApp): Compose, SDK levels from the catalog. Product code stays in shared/feature modules.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("dream.quality")
}

val libs = versionCatalogs.named("libs")
fun version(alias: String) = libs.findVersion(alias).get().requiredVersion

android {
    compileSdk = version("android-compileSdk").toInt()
    defaultConfig {
        minSdk = version("android-minSdk").toInt()
        targetSdk = version("android-targetSdk").toInt()
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(version("jvmTarget"))
        targetCompatibility = JavaVersion.toVersion(version("jvmTarget"))
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.fromTarget(version("jvmTarget"))) }
}
