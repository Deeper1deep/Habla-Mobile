package com.deeper.habla.feature.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.WordGroup
import com.deeper.habla.core.common.weekActivity
import com.deeper.habla.core.common.wordGroup
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaProgressBar
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.StatRow
import com.deeper.habla.feature.vocabulary.label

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
    val totalWords = counts.sumOf { it.count }.coerceAtLeast(1)
    val week = weekActivity(sessions.mapNotNull { it.finishedAtEpochMs }, System.currentTimeMillis())

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        ScreenTitle(stringResource(R.string.progress_title))
        HablaCard {
            StatRow(stringResource(R.string.progress_lessons), stringResource(R.string.exercise_progress, done.toString(), lessons.size.toString()))
            HablaProgressBar(done.toFloat() / lessons.size.coerceAtLeast(1))
            StatRow(stringResource(R.string.progress_sessions), sessions.size.toString())
            StatRow(stringResource(R.string.progress_listening), sessions.sumOf { it.listeningCompleted }.toString())
            Text(
                stringResource(R.string.week_sessions, week.sumOf { it.sessions }.toString()),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        HablaCard {
            Text(stringResource(R.string.progress_words), style = MaterialTheme.typography.titleSmall)
            WordGroup.entries.forEach { group ->
                val count = counts.filter { wordGroup(it.state) == group }.sumOf { it.count }
                StatRow(stringResource(group.label()), count.toString())
                HablaProgressBar(count.toFloat() / totalWords)
            }
        }
        HablaCard {
            Text(stringResource(R.string.progress_accuracy), style = MaterialTheme.typography.titleSmall)
            Text(
                if (reviews.isEmpty()) {
                    stringResource(R.string.progress_accuracy_empty)
                } else {
                    stringResource(
                        R.string.progress_accuracy_value,
                        reviews.count { it }.toString(), reviews.size.toString(),
                    )
                },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(
            stringResource(R.string.progress_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
