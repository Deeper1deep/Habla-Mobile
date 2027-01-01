package com.deeper.habla.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.common.WordGroup
import com.deeper.habla.core.common.weekActivity
import com.deeper.habla.core.common.wordGroup
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.feature.vocabulary.label
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(repository: LearningRepository) {
    val countsFlow = remember { repository.observeStateCounts() }
    val sessionsFlow = remember { repository.observeFinishedSessions() }
    val lessonsFlow = remember { repository.observeLessons() }
    val progressFlow = remember { repository.observeLessonProgress() }
    val reviewsFlow = remember { repository.observeRecentReviewResults() }
    val counts by countsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val sessions by sessionsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val lessons by lessonsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val progress by progressFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val reviews by reviewsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val done = progress.count { it.status == "COMPLETED" }
    val totalLessons = lessons.size
    val totalWords = counts.sumOf { it.count }.coerceAtLeast(1)
    val week = weekActivity(sessions.mapNotNull { it.finishedAtEpochMs }, System.currentTimeMillis())
    val groups = WordGroup.entries.map { group ->
        group to counts.filter { wordGroup(it.state) == group }.sumOf { it.count }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = HablaSpacing.screenPadding)
            .padding(top = HablaSpacing.lg, bottom = HablaSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        ScreenTitle(stringResource(R.string.progress_title))
        SummaryCard(
            completed = done,
            total = totalLessons,
            sessions = sessions.size,
            listening = sessions.sumOf { it.listeningCompleted },
        )
        WeekCard(week)
        WordsCard(groups, totalWords)
        AccuracyCard(correct = reviews.count { it }, answered = reviews.size)
        Text(
            stringResource(R.string.progress_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Course progress as one ring, with the session counters beside it. */
@Composable
private fun SummaryCard(completed: Int, total: Int, sessions: Int, listening: Int) {
    val share = (completed.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    HablaCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
        ) {
            Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { share },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeWidth = 10.dp,
                    strokeCap = StrokeCap.Round,
                )
                Text(
                    "${(share * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
                Text(
                    stringResource(R.string.progress_lessons),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.exercise_progress, completed.toString(), total.toString()),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md)) {
            StatTile(
                modifier = Modifier.weight(1f),
                value = sessions.toString(),
                label = stringResource(R.string.progress_sessions),
            )
            StatTile(
                modifier = Modifier.weight(1f),
                value = listening.toString(),
                label = stringResource(R.string.progress_listening),
            )
        }
    }
}

@Composable
private fun StatTile(modifier: Modifier = Modifier, value: String, label: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(HablaSpacing.optionRadius),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = HablaSpacing.md, vertical = HablaSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeekCard(week: List<DayActivity>) {
    val total = week.sumOf { it.sessions }
    val max = week.maxOfOrNull { it.sessions }?.coerceAtLeast(1) ?: 1
    val today = remember { LocalDate.now() }
    val arabic = remember { Locale("ar", "EG") }
    HablaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.week_title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.week_sessions, total.toString()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (total == 0) {
            Text(
                stringResource(R.string.week_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = HablaSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
            verticalAlignment = Alignment.Bottom,
        ) {
            week.forEach { day ->
                val isToday = day.date == today
                val name = day.date.dayOfWeek.getDisplayName(TextStyle.FULL, arabic)
                val spoken = stringResource(R.string.day_sessions, name, day.sessions.toString())
                Column(
                    Modifier.weight(1f).clearAndSetSemantics { contentDescription = spoken },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                ) {
                    Box(Modifier.height(56.dp), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier.width(if (isToday) 18.dp else 12.dp)
                                .height((56.dp * (day.sessions.toFloat() / max)).coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(percent = 50))
                                .background(
                                    when {
                                        day.sessions == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                        isToday -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                ),
                        )
                    }
                    Text(
                        stringArrayResource(R.array.weekdays_short)[day.date.dayOfWeek.value - 1],
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun WordsCard(groups: List<Pair<WordGroup, Int>>, totalWords: Int) {
    HablaCard {
        Text(stringResource(R.string.progress_words), style = MaterialTheme.typography.titleSmall)
        groups.forEach { (group, count) ->
            val share = (count.toFloat() / totalWords).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape).background(groupColor(group)),
                    )
                    Text(
                        stringResource(group.label()),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = HablaSpacing.sm).weight(1f),
                    )
                    Text(count.toString(), style = MaterialTheme.typography.titleSmall)
                }
                TrackBar(share, groupColor(group))
            }
        }
    }
}

@Composable
private fun AccuracyCard(correct: Int, answered: Int) {
    val share = if (answered == 0) 0f else correct.toFloat() / answered
    HablaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.progress_accuracy), style = MaterialTheme.typography.titleSmall)
            Text(
                "${(share * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (answered == 0) {
            Text(
                stringResource(R.string.progress_accuracy_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            TrackBar(share, MaterialTheme.colorScheme.secondary)
            Text(
                stringResource(
                    R.string.progress_accuracy_value,
                    correct.toString(), answered.toString(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TrackBar(share: Float, color: Color) {
    Box(
        Modifier.fillMaxWidth().height(6.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).height(6.dp).background(color),
        )
    }
}

@Composable
private fun groupColor(group: WordGroup): Color = when (group) {
    WordGroup.NEW -> MaterialTheme.colorScheme.onSurfaceVariant
    WordGroup.LEARNING -> MaterialTheme.colorScheme.primary
    WordGroup.PRACTICE -> HablaTheme.colors.warning
    WordGroup.ESTABLISHED -> HablaTheme.colors.success
}

