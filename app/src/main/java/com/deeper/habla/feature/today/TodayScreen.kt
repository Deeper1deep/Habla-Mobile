package com.deeper.habla.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.content.TodaySummary
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaWordmark
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton

@Composable
fun TodayRoute(
    viewModel: TodayViewModel,
    onStartSession: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TodayScreen(state, viewModel::load, onStartSession, onOpenProgress, onOpenSettings)
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    onRetryLoad: () -> Unit,
    onStartSession: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        HablaWordmark()
        Text(stringResource(R.string.today_title), style = MaterialTheme.typography.headlineMedium)
        when (val content = state.content) {
            TodayContent.Loading -> {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading))
            }
            TodayContent.Failed -> {
                Text(stringResource(R.string.error_load))
                PrimaryButton(stringResource(R.string.retry), onRetryLoad)
            }
            is TodayContent.Ready -> {
                LessonCard(content.summary, onStartSession)
                ReviewCard(content.summary.dueCount)
                SecondaryButton(stringResource(R.string.progress_title), onOpenProgress)
                SecondaryButton(stringResource(R.string.settings), onOpenSettings)
            }
        }
    }
}

@Composable
private fun LessonCard(summary: TodaySummary, onStartSession: (String) -> Unit) {
    val lesson = summary.lesson
    HablaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        if (lesson == null) {
            Text(stringResource(R.string.all_lessons_done), style = MaterialTheme.typography.titleLarge)
        } else {
            Text(
                stringResource(
                    R.string.today_level,
                    lesson.level, lesson.unitIndex, lesson.lessonIndex,
                ),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                stringResource(R.string.today_lesson, lesson.titleAr),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(lesson.objectiveAr, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.today_duration, lesson.estimatedMinutes),
                style = MaterialTheme.typography.bodyMedium,
            )
            PrimaryButton(
                text = stringResource(
                    if (summary.unfinishedSession) R.string.resume_session else R.string.start_session,
                ),
                onClick = { onStartSession(lesson.id) },
            )
        }
    }
}

@Composable
private fun ReviewCard(dueCount: Int) {
    HablaCard {
        Text(
            if (dueCount > 0) {
                stringResource(R.string.today_due, dueCount)
            } else {
                stringResource(R.string.today_due_none)
            },
            style = MaterialTheme.typography.bodyLarge,
        )
        if (dueCount > 12) {
            Text(stringResource(R.string.today_backlog), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
