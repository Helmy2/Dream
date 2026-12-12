package com.dream.template.archtest

/** Keyed `"<ID> <module or file>"`; the value is the reason the user agreed to. Never weaken a check instead. */
object Exceptions {
    private val accepted: Map<String, String> = mapOf()

    fun reason(id: String, where: String): String? = accepted["$id $where"]
}
