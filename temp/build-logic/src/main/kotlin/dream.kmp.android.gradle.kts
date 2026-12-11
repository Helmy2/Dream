// Base for every shared/feature module: Kotlin Multiplatform with the Android target only.
// Modules that also run on iOS apply dream.kmp.library instead.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("dev.mokkery")
    id("dream.quality")
}

val libs = versionCatalogs.named("libs")
fun lib(alias: String) = libs.findLibrary(alias).get()
fun version(alias: String) = libs.findVersion(alias).get().requiredVersion

kotlin {
    android {
        compileSdk = version("android-compileSdk").toInt()
        minSdk = version("android-minSdk").toInt()
        withHostTest {}
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(version("jvmTarget"))) }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(lib("kotlinx-serialization-json"))
        }
        androidMain.dependencies {
            implementation(lib("kotlinx-coroutines-android"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(lib("mokkery-coroutines"))
            implementation(lib("kotlinx-coroutines-test"))
        }
    }
}
