package com.dream.template.archtest

import kotlin.test.Test

/**
 * Structure Checks M1, T1, E1-E2, I1-I3: what a finished feature has beyond compiling code. These fail
 * legitimately mid-feature, so they run in the full `:archtest:test` only, not in `fastArchTest`.
 */
class FeatureCompletenessTest {
    private val features = Project.features

    @Test
    fun `M1 every feature has domain, api and impl modules`() = check {
        for (f in features) {
            for (layer in listOf("domain", "api", "impl")) {
                if (!f.exists(layer)) {
                    add(
                        "M1",
                        f.path(layer),
                        "missing; create feature/${f.name}-$layer/build.gradle.kts",
                    )
                }
            }
        }
    }

    @Test
    fun `T1 domain, data and impl have tests`() = check {
        for (f in features) {
            for (layer in listOf("domain", "data", "impl").filter(f::exists)) {
                if (Project.sources(f.path(layer), tests = true).none { it.name.endsWith("Test.kt") }) {
                    add("T1", f.path(layer), "has no *Test.kt in a test source set")
                }
            }
        }
    }

    @Test
    fun `E1 every feature with a screen has an Android Maestro flow`() = check {
        for (f in features.filter { it.exists("impl") }) {
            val flow = Project.file("maestro/features/${f.name}/android.yaml")
            val appId =
                Regex(
                    """^appId:\s*["']?${Regex.escape(Project.applicationId.orEmpty())}["']?\s*$""",
                    RegexOption.MULTILINE,
                )
            when {
                !flow.isFile -> add("E1", f.name, "no ${Project.relative(flow)}; template: $MAESTRO_TEMPLATE")

                appId.find(flow.readText()) == null ->
                    add(
                        "E1",
                        Project.relative(flow),
                        "appId is not ${Project.applicationId} (androidApp/build.gradle.kts)",
                    )
            }
        }
    }

    @Test
    fun `E2 every feature with an iOS screen has an iOS Maestro flow`() = check {
        for (f in features.filter { it.hasIos }) {
            val flow = Project.file("maestro/features/${f.name}/ios.yaml")
            if (!flow.isFile) add("E2", f.name, "no ${Project.relative(flow)}")
        }
    }

    @Test
    fun `I1 to I3 iOS features have views, view models, a bridge and tests`() = check {
        for (f in features.filter { it.hasIos }) {
            val dir = Project.file("iosApp/src/${f.iosDir}")
            for (sub in listOf("Views", "ViewModels")) {
                if (!dir.resolve(sub).isDirectory) add("I1", Project.relative(dir), "has no $sub/ folder")
            }
            if (f.exists("data") && dir.resolve("Bridge").listFiles().orEmpty().none { it.extension == "swift" }) {
                add("I2", Project.relative(dir), "has no Swift files in Bridge/ although the feature has -data")
            }
            val swiftTests = Project.file("iosApp/test").walkTopDown().filter { it.extension == "swift" }
            if (swiftTests.none { f.iosDir in it.readText() }) {
                add(
                    "I3",
                    f.iosDir,
                    "no Swift test in iosApp/test references it",
                )
            }
        }
    }

    private companion object {
        const val MAESTRO_TEMPLATE = ".claude/guidance/templates/maestro-smoke-checklist-template.md"
    }
}
