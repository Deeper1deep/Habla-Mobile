package com.deeper.habla

import com.deeper.habla.core.common.AnswerChecker
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Validates the real bundled JSON course, not only the legacy two-lesson sample. */
class CourseAssetsTest {
    private val courseDir = File("src/main/assets/course")
    private val indexFile = File("src/main/assets/audio_index.tsv")

    private fun loadLessons(): List<JSONObject> =
        courseDir.listFiles { f -> f.extension == "json" }!!
            .sortedBy { it.name }
            .flatMap { file ->
                val root = JSONObject(file.readText())
                val lessons = root.getJSONArray("lessons")
                (0 until lessons.length()).map { lessons.getJSONObject(it) }
            }

    @Test
    fun `bundled course has five levels with unique ids`() {
        val files = courseDir.listFiles { f -> f.extension == "json" }!!.map { it.name }.toSet()
        assertEquals(setOf("a1.json", "a2.json", "b1.json", "b2.json", "c1.json"), files)
        val lessons = loadLessons()
        assertEquals(100, lessons.size)
        val ids = lessons.map { it.getString("id") }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every lesson has five to six words, dialogue and grammar`() {
        val itemIds = mutableSetOf<String>()
        loadLessons().forEach { lesson ->
            val vocab = lesson.getJSONArray("vocab")
            assertTrue("vocab count ${lesson.getString("id")}", vocab.length() in 5..6)
            (0 until vocab.length()).forEach { i ->
                val v = vocab.getJSONObject(i)
                assertTrue("duplicate item id ${v.getString("id")}", itemIds.add(v.getString("id")))
                assertTrue(v.getString("es").isNotBlank())
                assertTrue(v.getString("ar").isNotBlank())
            }
            assertTrue(lesson.getString("grammarNoteAr").isNotBlank())
            assertTrue(lesson.getJSONArray("dialogue").length() > 0)
            assertTrue(lesson.getJSONObject("production").getString("answer").isNotBlank())
        }
    }

    @Test
    fun `recall and production accept accent-free and article-less input`() {
        loadLessons().forEach { lesson ->
            val vocab = lesson.getJSONArray("vocab")
            (0 until vocab.length()).forEach { i ->
                val spanish = vocab.getJSONObject(i).getString("es")
                val variants = AnswerChecker.vocabularyVariants(spanish)
                val accentless = AnswerChecker.fold(spanish)
                assertTrue(
                    "fold not accepted for $spanish",
                    AnswerChecker.isCorrect(accentless, spanish, variants),
                )
            }
            val production = lesson.getJSONObject("production")
            val answer = production.getString("answer")
            val accepted = production.optJSONArray("accepted")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }.orEmpty()
            val variants = AnswerChecker.sentenceVariants(answer, accepted)
            assertTrue(
                "accentless production rejected: $answer",
                AnswerChecker.isCorrect(AnswerChecker.fold(answer), answer, variants),
            )
            assertFalse(
                "unrelated sentence accepted for $answer",
                AnswerChecker.isCorrect("esto no es la respuesta", answer, variants),
            )
        }
    }

    @Test
    fun `audio index covers every vocabulary item`() {
        val clips = indexFile.readLines()
            .filter { it.isNotBlank() }
            .map { it.substringBefore('\t') }
            .toSet()
        val itemIds = loadLessons().flatMap { lesson ->
            val vocab = lesson.getJSONArray("vocab")
            (0 until vocab.length()).map { vocab.getJSONObject(it).getString("id") }
        }
        assertEquals(506, itemIds.size)
        val missing = itemIds.filterNot { it in clips }
        assertTrue("missing audio for $missing", missing.isEmpty())
        assertTrue(clips.any { it.endsWith("-ex") })
        assertTrue(clips.any { it.contains("-d2") })
    }
}
