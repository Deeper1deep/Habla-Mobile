package com.deeper.habla

import com.deeper.habla.core.common.DueIn
import com.deeper.habla.core.common.WordGroup
import com.deeper.habla.core.common.dueIn
import com.deeper.habla.core.common.weekActivity
import com.deeper.habla.core.common.wordGroup
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 20_000 * day + day / 2

    @Test
    fun `week has seven days and counts only sessions inside it`() {
        val week = weekActivity(listOf(now, now - 1000, now - 6 * day, now - 7 * day), now, ZoneOffset.UTC)
        assertEquals(7, week.size)
        assertEquals(1, week.first().sessions)
        assertEquals(2, week.last().sessions)
        assertEquals(3, week.sumOf { it.sessions })
    }

    @Test
    fun `due distance is rounded to learner language`() {
        assertEquals(DueIn.Now, dueIn(now, now))
        assertEquals(DueIn.Minutes(10), dueIn(now + 10 * 60_000L, now))
        assertEquals(DueIn.Days(3), dueIn(now + 3 * day - 5000, now))
    }

    @Test
    fun `learning states collapse into four groups`() {
        assertEquals(WordGroup.NEW, wordGroup(null))
        assertEquals(WordGroup.NEW, wordGroup("SEEN"))
        assertEquals(WordGroup.LEARNING, wordGroup("REVIEW"))
        assertEquals(WordGroup.PRACTICE, wordGroup("NEEDS_PRACTICE"))
        assertEquals(WordGroup.ESTABLISHED, wordGroup("ESTABLISHED"))
    }
}
