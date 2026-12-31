package com.deeper.habla.core.common

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ReviewRating { AGAIN, HARD, GOOD, EASY }

enum class LearningState { NEW, SEEN, LEARNING, REVIEW, ESTABLISHED, NEEDS_PRACTICE }

data class SrsState(
    val state: LearningState,
    val repetitions: Int,
    val intervalDays: Double,
    val easeFactor: Double,
    val lapses: Int,
    val dueAtEpochMs: Long,
)

/**
 * Simplified SM-2 per brief section 2.7.
 * Learning steps: 10 minutes, 1, 3, 6, 12 days; then established SM-2.
 */
object SrsScheduler {
    const val ALGORITHM_VERSION = 1
    const val INITIAL_EASE = 2.5
    const val MIN_EASE = 1.3
    const val MAX_EASE = 3.0
    const val MAX_INTERVAL_DAYS = 180.0
    private const val TEN_MINUTES_MS = 10L * 60L * 1000L
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private val LEARNING_STEPS_DAYS = listOf(1.0, 3.0, 6.0, 12.0)

    fun initial(nowEpochMs: Long): SrsState = SrsState(
        state = LearningState.NEW,
        repetitions = 0,
        intervalDays = 0.0,
        easeFactor = INITIAL_EASE,
        lapses = 0,
        dueAtEpochMs = nowEpochMs,
    )

    fun schedule(current: SrsState, rating: ReviewRating, nowEpochMs: Long): SrsState {
        val ease = adjustedEase(current.easeFactor, rating)
        if (rating == ReviewRating.AGAIN) {
            val wasEstablished = current.state == LearningState.ESTABLISHED ||
                current.state == LearningState.REVIEW
            return current.copy(
                state = if (wasEstablished) LearningState.NEEDS_PRACTICE else LearningState.LEARNING,
                repetitions = 0,
                intervalDays = 0.0,
                easeFactor = ease,
                lapses = current.lapses + if (wasEstablished) 1 else 0,
                dueAtEpochMs = nowEpochMs + TEN_MINUTES_MS,
            )
        }
        val repetitions = current.repetitions + 1
        // +1: the first success is the 10-minute step, so all four day steps
        // (1, 3, 6, 12) must apply before the card becomes ESTABLISHED.
        val established = current.state == LearningState.ESTABLISHED ||
            repetitions > LEARNING_STEPS_DAYS.size + 1
        val intervalDays = when {
            current.repetitions == 0 -> 0.0
            !established -> LEARNING_STEPS_DAYS[min(repetitions - 2, LEARNING_STEPS_DAYS.lastIndex)]
            else -> establishedInterval(current.intervalDays, ease, rating)
        }
        val dueAt = if (current.repetitions == 0) {
            nowEpochMs + TEN_MINUTES_MS
        } else {
            nowEpochMs + (intervalDays * DAY_MS).toLong()
        }
        return current.copy(
            state = if (established) LearningState.ESTABLISHED else LearningState.LEARNING,
            repetitions = repetitions,
            intervalDays = intervalDays,
            easeFactor = ease,
            dueAtEpochMs = dueAt,
        )
    }

    private fun establishedInterval(previousDays: Double, ease: Double, rating: ReviewRating): Double {
        val base = max(previousDays, LEARNING_STEPS_DAYS.last())
        val next = when (rating) {
            ReviewRating.HARD -> base * 1.2
            ReviewRating.GOOD -> base * ease
            ReviewRating.EASY -> base * ease * 1.3
            ReviewRating.AGAIN -> base
        }
        return min(MAX_INTERVAL_DAYS, max(1.0, next.roundToInt().toDouble()))
    }

    private fun adjustedEase(ease: Double, rating: ReviewRating): Double {
        val delta = when (rating) {
            ReviewRating.AGAIN -> -0.20
            ReviewRating.HARD -> -0.15
            ReviewRating.GOOD -> 0.0
            ReviewRating.EASY -> 0.15
        }
        return min(MAX_EASE, max(MIN_EASE, ease + delta))
    }
}
