package com.deeper.habla.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DayActivity(val date: LocalDate, val sessions: Int)

/** The last 7 local days, oldest first, counted from finished sessions only. */
fun weekActivity(
    finishedAtEpochMs: List<Long>,
    nowEpochMs: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): List<DayActivity> {
    fun day(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate()
    val today = day(nowEpochMs)
    val counts = finishedAtEpochMs.groupingBy(::day).eachCount()
    return (6 downTo 0).map { back ->
        val date = today.minusDays(back.toLong())
        DayActivity(date, counts[date] ?: 0)
    }
}

sealed interface DueIn {
    data object Now : DueIn
    data class Minutes(val count: Long) : DueIn
    data class Days(val count: Long) : DueIn
}

/** Plain-language distance to the next review; rounds up so it never says zero. */
fun dueIn(dueAtEpochMs: Long, nowEpochMs: Long): DueIn {
    val left = dueAtEpochMs - nowEpochMs
    val minute = 60_000L
    val day = 24 * 60 * minute
    return when {
        left <= 0 -> DueIn.Now
        left < day / 2 -> DueIn.Minutes((left + minute - 1) / minute)
        else -> DueIn.Days((left + day / 2) / day)
    }
}

/** The four groups the learner sees; SM-2 internals stay hidden. */
enum class WordGroup { NEW, LEARNING, PRACTICE, ESTABLISHED }

fun wordGroup(state: String?): WordGroup = when (state) {
    LearningState.LEARNING.name, LearningState.REVIEW.name -> WordGroup.LEARNING
    LearningState.NEEDS_PRACTICE.name -> WordGroup.PRACTICE
    LearningState.ESTABLISHED.name -> WordGroup.ESTABLISHED
    else -> WordGroup.NEW
}
