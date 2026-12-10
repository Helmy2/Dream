// ktlint and detekt for one module. Applied by dream.kmp.android (every shared and feature module) and
// dream.android.app, so each module carries its own lint tasks and no subprojects {} block reaches across.
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
}

val libs = versionCatalogs.named("libs")

configure<KtlintExtension> {
    version.set(libs.findVersion("ktlintEngine").get().requiredVersion)
    outputToConsole.set(true)
    filter { exclude { it.file.path.contains("/build/") } }
}

configure<DetektExtension> {
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt.yml"))
    buildUponDefaultConfig = true
    // Every source set (commonMain, androidMain, iosMain, the test sets), including one added later.
    source.setFrom(fileTree("src") { include("*/kotlin/**") })
}

dependencies {
    // The shared config enables the Compose rule set, so every module needs it on the classpath.
    "detektPlugins"(libs.findLibrary("detekt-compose-rules").get())
}
