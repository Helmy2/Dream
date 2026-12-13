package com.dream.template.archtest

import kotlin.test.Test
import kotlin.test.assertTrue

/** Guards the guards: a wrong root or a changed settings format would make every other check pass on nothing. */
class ScopeSanityTest {
    @Test
    fun `the scan finds the starter's modules and sources`() {
        val expected = listOf(":shared:core-domain", ":shared:umbrella-core", ":compose:umbrella-ui", ":androidApp")
        assertTrue(
            Project.modules.containsAll(expected),
            "root ${Project.root} includes ${Project.modules}, expected $expected",
        )
        assertTrue(Project.sources(":shared:core-domain").size >= 2, "found too few sources in :shared:core-domain")
        assertTrue(Project.applicationId != null, "no applicationId in androidApp/build.gradle.kts")
        assertTrue(Project.file("iosApp/src").isDirectory, "no iosApp/src under ${Project.root}")
    }

    @Test
    fun `accessors map to Gradle paths`() {
        assertTrue(Project.accessorToPath(".shared.coreDomain") == ":shared:core-domain")
        assertTrue(Project.accessorToPath(".feature.expenseDetailsImpl") == ":feature:expense-details-impl")
        assertTrue(Feature("expense-details").accessor("impl") == "projects.feature.expenseDetailsImpl")
        assertTrue(Feature("expense-details").iosDir == "ExpenseDetails")
    }
}
