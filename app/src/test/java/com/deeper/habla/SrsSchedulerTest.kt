package com.deeper.habla

import com.deeper.habla.core.common.LearningState
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.common.SrsScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SrsSchedulerTest {
    private val now = 1_700_000_000_000L
    private val dayMs = 24L * 60 * 60 * 1000

    @Test
    fun `first success schedules ten minutes`() {
        val next = SrsScheduler.schedule(SrsScheduler.initial(now), ReviewRating.GOOD, now)
        assertEquals(now + 10 * 60 * 1000L, next.dueAtEpochMs)
        assertEquals(LearningState.LEARNING, next.state)
    }

    @Test
    fun `learning steps progress 1 3 6 12 days`() {
        var state = SrsScheduler.initial(now)
        state = SrsScheduler.schedule(state, ReviewRating.GOOD, now)
        val expected = listOf(1.0, 3.0, 6.0, 12.0)
        expected.forEach { days ->
            state = SrsScheduler.schedule(state, ReviewRating.GOOD, now)
            assertEquals(days, state.intervalDays, 0.001)
            assertEquals(now + (days * dayMs).toLong(), state.dueAtEpochMs)
        }
    }

    @Test
    fun `again resets and never increases interval`() {
        var state = SrsScheduler.initial(now)
        repeat(6) { state = SrsScheduler.schedule(state, ReviewRating.GOOD, now) }
        assertEquals(LearningState.ESTABLISHED, state.state)
        val lapsed = SrsScheduler.schedule(state, ReviewRating.AGAIN, now)
        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.lapses)
        assertTrue(lapsed.easeFactor < state.easeFactor)
        assertEquals(now + 10 * 60 * 1000L, lapsed.dueAtEpochMs)
    }

    @Test
    fun `ease factor stays within bounds`() {
        var state = SrsScheduler.initial(now)
        repeat(20) { state = SrsScheduler.schedule(state, ReviewRating.EASY, now) }
        assertTrue(state.easeFactor <= SrsScheduler.MAX_EASE)
        repeat(20) { state = SrsScheduler.schedule(state, ReviewRating.AGAIN, now) }
        assertTrue(state.easeFactor >= SrsScheduler.MIN_EASE)
    }

    @Test
    fun `established interval capped at 180 days`() {
        var state = SrsScheduler.initial(now)
        repeat(30) { state = SrsScheduler.schedule(state, ReviewRating.EASY, now) }
        assertTrue(state.intervalDays <= SrsScheduler.MAX_INTERVAL_DAYS)
    }
}
