plugins {
    kotlin("jvm")
    id("dream.quality")
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.serialization.json)
}

// Declared inputs, so Gradle re-runs the checks when a file they read changes.
val checkedFiles = fileTree(rootDir) {
    include("**/*.kts", "**/*.kt", "**/README.md", "**/*.swift", "**/*.yaml", "**/*.xml", "**/*.xcstrings")
    exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**", ".git/**", "archtest/**", "build-logic/**", ".claude/**")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("project.root", rootDir.absolutePath)
    inputs.files(checkedFiles).withPropertyName("checkedFiles")
    testLogging {
        showStandardStreams = true // prints the WARNING lines
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        events("failed")
    }
}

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
