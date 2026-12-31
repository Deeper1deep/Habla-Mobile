package com.deeper.habla

import com.deeper.habla.core.common.AnswerChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerCheckerTest {
    @Test
    fun `case and punctuation tolerated`() {
        assertTrue(AnswerChecker.isCorrect("  Buenos días. ", "buenos días", emptyList()))
        assertTrue(AnswerChecker.isCorrect("¿Cómo?", "¿cómo?", emptyList()))
    }

    @Test
    fun `accepted variants pass`() {
        assertTrue(AnswerChecker.isCorrect("buenos dias", "buenos días", listOf("buenos dias")))
    }

    @Test
    fun `wrong and empty answers fail`() {
        assertFalse(AnswerChecker.isCorrect("adiós", "hola", emptyList()))
        assertFalse(AnswerChecker.isCorrect("", "hola", emptyList()))
        assertFalse(AnswerChecker.isCorrect("esta", "está", emptyList()))
    }
}
