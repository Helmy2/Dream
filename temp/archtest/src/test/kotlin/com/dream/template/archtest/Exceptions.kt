package com.dream.template.archtest

/**
 * Accepted exceptions to a Structure Check, keyed by `"<ID> <module or file>"` (`"X2 :feature:budget-impl"`).
 * Each value is the reason and the `specs/decisions.yaml` entry that records the decision with the user.
 * This is the only place an exception lives: never weaken the check itself, never add a comment at the call site.
 * Only `dream-general` edits this file, after the user agrees.
 */
object Exceptions {
    private val accepted: Map<String, String> = mapOf(
        // "X2 :feature:budget-impl" to "reads expense totals from expense-data; decisions.yaml: budget-reads-expenses",
    )

    fun reason(id: String, where: String): String? = accepted["$id $where"]
}
