package com.deeper.habla.feature.today

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R

import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.content.TodaySummary
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaProgressBar
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaWordmark
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton
import java.time.LocalTime
import java.util.Locale
import java.time.format.TextStyle as DayTextStyle

@Composable
fun TodayRoute(
    viewModel: TodayViewModel,
    goalEnabled: Boolean,

    onStartSession: (String) -> Unit,
    onStartReview: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val week by viewModel.week.collectAsStateWithLifecycle()
    // Reload on every return, so a finished session shows up.
    LaunchedEffect(Unit) { viewModel.load() }
    TodayScreen(state, week, goalEnabled, viewModel::load, onStartSession, onStartReview)
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    week: List<DayActivity>,
    goalEnabled: Boolean,
    onRetryLoad: () -> Unit,

    onStartSession: (String) -> Unit,
    onStartReview: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        HablaWordmark()
        val hour = remember { LocalTime.now().hour }
        Text(
            stringResource(if (hour < 12) R.string.greeting_morning else R.string.greeting_evening),
            style = MaterialTheme.typography.headlineMedium,
        )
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
                LevelCard(content.summary)
                ReviewCard(content.summary.dueCount, onStartReview)
                if (week.isNotEmpty()) {
                    HablaCard {
                        Text(stringResource(R.string.week_title), style = MaterialTheme.typography.titleSmall)
                        WeekChart(week)
                        if (goalEnabled) {

                            val done = week.last().sessions > 0
                            Text(
                                stringResource(if (done) R.string.goal_done else R.string.goal_pending),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCard(summary: TodaySummary, onStartSession: (String) -> Unit) {
    val lesson = summary.lesson

    HablaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Image(
            painter = painterResource(R.drawable.ill_landscape),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
        if (lesson == null) {
            Text(stringResource(R.string.all_lessons_done), style = MaterialTheme.typography.titleLarge)
        } else {
            Text(stringResource(R.string.today_lesson_title), style = MaterialTheme.typography.labelLarge)
            Text(lesson.titleAr, style = MaterialTheme.typography.titleLarge)
            Text(lesson.objectiveAr, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.today_duration, lesson.estimatedMinutes),
                style = MaterialTheme.typography.bodyMedium,

            )
            PrimaryButton(
                stringResource(
                    if (summary.unfinishedSession) R.string.resume_session else R.string.start_session,
                ),
                onClick = { onStartSession(lesson.id) },
            )
        }
    }
}

@Composable
private fun LevelCard(summary: TodaySummary) {
    if (summary.totalLessons == 0) return
    HablaCard {
        Text(

            stringResource(R.string.level_current, summary.level),
            style = MaterialTheme.typography.titleSmall,
        )
        HablaProgressBar(summary.completedLessons.toFloat() / summary.totalLessons)
        Text(
            stringResource(R.string.lessons_progress, summary.completedLessons, summary.totalLessons),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ReviewCard(dueCount: Int, onStartReview: () -> Unit) {
    HablaCard {
        Text(stringResource(R.string.review_title), style = MaterialTheme.typography.titleSmall)
        Text(

            if (dueCount > 0) {
                stringResource(R.string.today_due, dueCount)
            } else {
                stringResource(R.string.today_due_none)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        if (dueCount > 12) {
            Text(stringResource(R.string.today_backlog), style = MaterialTheme.typography.bodyMedium)
        }
        if (dueCount > 0) {
            SecondaryButton(stringResource(R.string.review_now), onStartReview)
        }
    }
}


/** Completed sessions per day, oldest first, from stored session logs. */
@Composable
internal fun WeekChart(week: List<DayActivity>) {
    val max = week.maxOfOrNull { it.sessions }?.coerceAtLeast(1) ?: 1
    val locale = Locale.forLanguageTag("ar")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEach { day ->
            val description = stringResource(
                R.string.week_day_desc,
                day.date.dayOfWeek.getDisplayName(DayTextStyle.FULL, locale),
                day.sessions,
            )

            Column(
                modifier = Modifier.weight(1f)
                    .clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(day.sessions.toString(), style = MaterialTheme.typography.labelSmall)
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .height(if (day.sessions == 0) 4.dp else 48.dp * day.sessions / max)
                        .background(
                            if (day.sessions == 0) {
                                MaterialTheme.colorScheme.outlineVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            RoundedCornerShape(4.dp),

                        ),
                )
                Text(
                    day.date.dayOfWeek.getDisplayName(DayTextStyle.NARROW, locale),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
