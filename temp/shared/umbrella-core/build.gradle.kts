import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    id("dream.kmp.library")
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android { namespace = "com.dream.template.shared.umbrella.core" }

    // iOS interop: Kotlin Swift export (Beta). The Xcode "Build Kotlin" phase runs
    // :shared:umbrella-core:embedSwiftExportForXcode. Every api(...) project dependency below
    // is exported as its own Swift module, named after its Gradle path (:shared:core-domain ->
    // SharedCoreDomain). rootPackage lifts a module's package to the top level, so Swift writes
    // SharedCoreDomain.AppError instead of ExportedKotlinPackages.com.dream.template...AppError.
    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "KotlinModules"
            rootPackage = "com.dream.template.shared.di"
            xcodeIntegration {
                configure(projects.shared.coreDomain) { rootPackage = "com.dream.template.shared.core.domain" }
                configure(projects.shared.coreData) { rootPackage = "com.dream.template.shared.core.data" }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.coreData)
            api(projects.shared.coreDomain)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
