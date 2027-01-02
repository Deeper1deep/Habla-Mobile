package com.deeper.habla.feature.today

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.content.TodaySummary
import com.deeper.habla.core.datastore.SettingsRepository
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaProgressBar
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.HablaWordmark
import com.deeper.habla.core.designsystem.LevelBadge
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.SecondaryButton
import com.deeper.habla.core.designsystem.WeeklyActivityChart
import java.time.LocalTime

@Composable
fun TodayRoute(
    viewModel: TodayViewModel,
    settings: SettingsRepository,
    onStartSession: (String) -> Unit,
    onStartReview: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val goalFlow = remember { settings.dailyGoalEnabled }
    val goalEnabled by goalFlow.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(Unit) { viewModel.load() }
    TodayScreen(state, goalEnabled, viewModel::load, onStartSession, onStartReview)
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    goalEnabled: Boolean,
    onRetryLoad: () -> Unit,
    onStartSession: (String) -> Unit,
    onStartReview: () -> Unit,
) {
    val hour = remember { LocalTime.now().hour }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        HablaWordmark()
        ScreenTitle(
            stringResource(if (hour < 12) R.string.good_morning else R.string.good_evening),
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
            is TodayContent.Ready -> Ready(content.summary, goalEnabled, onStartSession, onStartReview)
        }
    }
}

@Composable
private fun Ready(
    summary: TodaySummary,
    goalEnabled: Boolean,
    onStartSession: (String) -> Unit,
    onStartReview: () -> Unit,
) {
    val lesson = summary.lesson
    Hero(
        title = lesson?.titleAr,
        objective = lesson?.objectiveAr,
        minutes = lesson?.estimatedMinutes,
    )
    if (lesson != null) {
        PrimaryButton(
            text = stringResource(
                if (summary.unfinishedSession) R.string.resume_session else R.string.start_session,
            ),
            onClick = { onStartSession(lesson.id) },
            icon = R.drawable.ic_play,
        )
        HablaCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelBadge(lesson.level)
                Column(Modifier.padding(start = HablaSpacing.md).weight(1f)) {
                    Text(stringResource(R.string.level_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(
                            R.string.today_level,
                            lesson.unitIndex.toString(), lesson.lessonIndex.toString(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HablaProgressBar(summary.completedLessons.toFloat() / summary.totalLessons.coerceAtLeast(1))
            Text(
                stringResource(
                    R.string.level_progress,
                    summary.completedLessons.toString(), summary.totalLessons.toString(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else if (summary.unfinishedSession) {
        PrimaryButton(
            text = stringResource(R.string.resume_session),
            onClick = onStartReview,
            icon = R.drawable.ic_play,
        )
    }
    if (goalEnabled) {
        val done = (summary.week.lastOrNull()?.sessions ?: 0) > 0
        Text(
            stringResource(if (done) R.string.goal_done else R.string.goal_pending),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    HablaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_review), null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.padding(start = HablaSpacing.md)) {
                Text(stringResource(R.string.review_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    if (summary.dueCount > 0) {
                        stringResource(R.string.review_due, summary.dueCount.toString())
                    } else {
                        stringResource(R.string.review_due_none)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (summary.dueCount > 12) {
            Text(stringResource(R.string.today_backlog), style = MaterialTheme.typography.bodyMedium)
        }
        if (summary.dueCount > 0) {
            SecondaryButton(stringResource(R.string.review_start), onStartReview)
        }
    }
    HablaCard {
        Text(stringResource(R.string.week_title), style = MaterialTheme.typography.titleSmall)
        WeeklyActivityChart(summary.week)
    }
}

@Composable
private fun Hero(title: String?, objective: String?, minutes: Int?) {
    val colors = HablaTheme.colors
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(HablaSpacing.cardRadius)).background(colors.heroScrim),
    ) {
        Image(
            painterResource(R.drawable.ill_town),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            // Crop the sky, not the houses.
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxWidth().aspectRatio(3.2f),
        )
        CompositionLocalProvider(LocalContentColor provides colors.onHero) {
            Column(
                Modifier.fillMaxWidth().padding(HablaSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
            ) {
                if (title != null) {
                    Text(stringResource(R.string.hero_title), style = MaterialTheme.typography.labelLarge)
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    Text(objective.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_clock), null, Modifier.size(20.dp))
                        Text(
                            stringResource(R.string.hero_minutes, minutes.toString()),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = HablaSpacing.sm),
                        )
                    }
                } else {
                    Text(stringResource(R.string.all_lessons_done), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
