package com.deeper.habla.core.common

object AnswerChecker {
    fun isCorrect(input: String, expected: String, accepted: List<String>): Boolean {
        val normalized = normalize(input)
        if (normalized.isEmpty()) return false
        return (listOf(expected) + accepted).any { normalize(it) == normalized }
    }

    private fun normalize(text: String): String = text.trim().lowercase()
        .replace(Regex("[¿?¡!.,]"), "")
        .replace(Regex("\\s+"), " ")
}
