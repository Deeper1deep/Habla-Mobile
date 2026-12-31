package com.deeper.habla

import com.deeper.habla.core.content.CourseContent
import com.deeper.habla.core.content.ExerciseTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseContentTest {
    @Test
    fun `two lessons with five items each`() {
        assertEquals(2, CourseContent.lessons().size)
        assertEquals(10, CourseContent.items().size)
    }

    @Test
    fun `every exercise references real item and audio`() {
        val itemIds = CourseContent.items().map { it.id }.toSet()
        val audioIds = CourseContent.audioAssets().map { it.id }.toSet()
        CourseContent.exercises().forEach { exercise ->
            assertTrue(exercise.itemId in itemIds)
            assertTrue(exercise.audioAssetId in audioIds)
            assertTrue(exercise.expectedAnswer.isNotBlank())
        }
    }

    @Test
    fun `each lesson has listening and production`() {
        CourseContent.lessons().forEach { lesson ->
            val types = CourseContent.exercises()
                .filter { it.lessonId == lesson.id }.map { it.exerciseType }.toSet()
            assertTrue(ExerciseTypes.LISTENING in types)
            assertTrue(ExerciseTypes.PRODUCTION in types)
            assertTrue(ExerciseTypes.RECALL in types)
        }
    }

    @Test
    fun `audio is honestly marked placeholder unreviewed`() {
        CourseContent.audioAssets().forEach { asset ->
            assertEquals("PLACEHOLDER_UNREVIEWED", asset.reviewStatus)
            assertEquals("es-419", asset.accent)
        }
    }
}
