package com.deeper.habla.core.common

import java.text.Normalizer
import java.util.Locale

object AnswerChecker {
    private val punctuation = Regex("[¿?¡!.,;:\"'«»]")
    private val whitespace = Regex("\\s+")
    private val leadingArticle = Regex("^(el|la|los|las|un|una|unos|unas)\\s+", RegexOption.IGNORE_CASE)
    private val arabicDigits = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
    )
    private val accented = mapOf(
        'á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ú' to 'u', 'ü' to 'u', 'ñ' to 'n',
    )

    fun isCorrect(input: String, expected: String, accepted: List<String>): Boolean {
        val normalized = normalize(input)
        if (normalized.isEmpty()) return false
        return (listOf(expected) + accepted).any { normalize(it) == normalized }
    }

    /**
     * Case, punctuation, Unicode composition, Arabic-Indic digits and spacing are
     * ignored. Accents and ñ stay significant: "esta" is not accepted for "está"
     * unless the content explicitly lists it as an accepted variant.
     */
    fun normalize(text: String): String {
        val composed = Normalizer.normalize(text, Normalizer.Form.NFC)
        val digits = buildString(composed.length) {
            composed.forEach { append(arabicDigits[it] ?: it) }
        }
        return digits.lowercase(Locale.ROOT)
            .replace(punctuation, " ")
            .replace(whitespace, " ")
            .trim()
    }

    /** Lower-case, accent-free comparison form used to build generous accepted lists. */
    fun fold(text: String): String = normalize(text).map { accented[it] ?: it }.joinToString("")

    /**
     * Variants a learner may reasonably type for a vocabulary prompt: with or
     * without the leading article, and with or without accents. The canonical
     * spelling is still shown in feedback and on the word cards.
     */
    fun vocabularyVariants(spanish: String): List<String> = buildSet {
        add(spanish)
        add(fold(spanish))
        val withoutArticle = spanish.replace(leadingArticle, "").trim()
        if (withoutArticle != spanish && withoutArticle.isNotBlank()) {
            add(withoutArticle)
            add(fold(withoutArticle))
        }
    }.toList()

    /** Variants for sentence production: accept the author's list plus accent-free forms. */
    fun sentenceVariants(expected: String, accepted: List<String>): List<String> = buildSet {
        addAll(accepted)
        add(fold(expected))
        accepted.forEach { add(fold(it)) }
    }.toList()
}
