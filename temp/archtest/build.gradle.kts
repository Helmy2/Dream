// The Structure Checks as tests. They read files (settings, build scripts, sources, READMEs), not a classpath,
// so this module depends on no project module.
plugins {
    kotlin("jvm")
    id("dream.quality")
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.serialization.json)
}

// Everything the checks read, so Gradle re-runs them when any of it changes and skips them when nothing did.
val checkedFiles = fileTree(rootDir) {
    include("**/*.kts", "**/*.kt", "**/README.md", "**/*.swift", "**/*.yaml", "**/*.xml", "**/*.xcstrings")
    exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**", ".git/**", "archtest/**", "build-logic/**", ".claude/**")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("dream.root", rootDir.absolutePath)
    inputs.files(checkedFiles).withPropertyName("checkedFiles")
    testLogging {
        showStandardStreams = true // prints the WARNING lines
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        events("failed")
    }
}

// The checks that hold at the end of every implementer turn, even mid-feature: module graph, layer purity and
// READMEs. Completeness checks (wiring, tests, Maestro, iOS) run only in the full `test`.
tasks.register<Test>("fastArchTest") {
    description = "Module graph, layer purity and README checks"
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    filter {
        includeTestsMatching("*.ModuleGraphTest")
        includeTestsMatching("*.ReadmeTest")
        includeTestsMatching("*.ScopeSanityTest")
    }
}
