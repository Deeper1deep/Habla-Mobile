package com.deeper.habla.feature.today

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.content.TodaySummary
import com.deeper.habla.core.datastore.SettingsRepository
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaProgressBar
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaWordmark
import com.deeper.habla.core.designsystem.LevelBadge
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/** The hero keeps the brand's deep green in both themes, so its ink is fixed. */
private val HeroScrim = Color(0xFF0B3028)
private val HeroInk = Color(0xFFF7F1E6)
private val HeroMint = Color(0xFFA8D6BD)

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
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = HablaSpacing.screenPadding)
            .padding(top = HablaSpacing.lg, bottom = HablaSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        val level = (state.content as? TodayContent.Ready)?.summary?.lesson?.level
        TodayHeader(level)
        when (val content = state.content) {
            TodayContent.Loading -> LoadingBlock()
            TodayContent.Failed -> FailedBlock(onRetryLoad)
            is TodayContent.Ready -> Ready(content.summary, goalEnabled, onStartSession, onStartReview)
        }
    }
}

@Composable
private fun TodayHeader(level: String?) {
    val now = remember { LocalTime.now() }
    val today = remember { LocalDate.now() }
    Column(verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HablaWordmark(height = 32.dp)
            if (level != null) LevelBadge(level)
        }
        Text(
            stringResource(if (now.hour < 12) R.string.good_morning else R.string.good_evening),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            todayLine(today),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** "الجمعة · 1 يناير" — weekday and month in Egyptian Arabic, Latin digits per the copy sheet. */
private fun todayLine(date: LocalDate): String {
    val locale = Locale("ar", "EG")
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    val month = date.month.getDisplayName(TextStyle.FULL, locale)
    return "$weekday · ${date.dayOfMonth} $month"
}

@Composable
private fun LoadingBlock() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = HablaSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        CircularProgressIndicator()
        Text(
            stringResource(R.string.loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FailedBlock(onRetryLoad: () -> Unit) {
    HablaCard {
        Text(stringResource(R.string.error_load), style = MaterialTheme.typography.bodyLarge)
        PrimaryButton(stringResource(R.string.retry), onRetryLoad)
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
        LevelCard(
            level = lesson.level,
            unit = lesson.unitIndex,
            lessonIndex = lesson.lessonIndex,
            completed = summary.completedLessons,
            total = summary.totalLessons,
        )
    }
    if (goalEnabled) {
        val done = (summary.week.lastOrNull()?.sessions ?: 0) > 0
        GoalStrip(done)
    }
    ReviewCard(summary.dueCount, onStartReview)
    WeekCard(summary.week)
}

/** Illustration first, then the lesson facts on a scrim so the art is never covered. */
@Composable
private fun Hero(title: String?, objective: String?, minutes: Int?) {
    Box(
        Modifier.fillMaxWidth().height(232.dp)
            .clip(RoundedCornerShape(HablaSpacing.cardRadius))
            .background(HeroScrim),
    ) {
        Image(
            painterResource(R.drawable.ill_town),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            // Crop the sky, not the houses.
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.4f to HeroScrim.copy(alpha = 0.55f),
                    1f to HeroScrim,
                ),
            ),
        )
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(HablaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
        ) {
            if (title != null) {
                Text(
                    stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroMint,
                )
                Text(title, style = MaterialTheme.typography.headlineMedium, color = HeroInk)
                Text(
                    objective.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeroInk.copy(alpha = 0.82f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = HeroMint,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        stringResource(R.string.hero_minutes, (minutes ?: 0).toString()),
                        style = MaterialTheme.typography.labelLarge,
                        color = HeroMint,
                    )
                }
            } else {
                Text(
                    stringResource(R.string.all_lessons_done),
                    style = MaterialTheme.typography.titleMedium,
                    color = HeroInk,
                )
            }
        }
    }
}

@Composable
private fun LevelCard(level: String, unit: Int, lessonIndex: Int, completed: Int, total: Int) {
    val share = completed.toFloat() / total.coerceAtLeast(1)
    HablaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LevelBadge(level)
            Column(
                Modifier.padding(start = HablaSpacing.md).weight(1f),
                verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
            ) {
                Text(stringResource(R.string.level_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.today_level, unit.toString(), lessonIndex.toString()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "${(share * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        HablaProgressBar(share)
        Text(
            stringResource(R.string.level_progress, completed.toString(), total.toString()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The daily goal is a quiet status pill, not a badge to chase. */
@Composable
private fun GoalStrip(done: Boolean) {
    Surface(
        shape = RoundedCornerShape(HablaSpacing.cardRadius),
        color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = HablaSpacing.lg, vertical = HablaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
        ) {
            Icon(
                painterResource(if (done) R.drawable.ic_check else R.drawable.ic_clock),
                contentDescription = null,
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                stringResource(if (done) R.string.goal_done else R.string.goal_pending),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ReviewCard(dueCount: Int, onStartReview: () -> Unit) {
    HablaCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_review),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
                Text(stringResource(R.string.review_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    if (dueCount > 0) {
                        stringResource(R.string.review_due, dueCount.toString())
                    } else {
                        stringResource(R.string.review_due_none)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (dueCount > 12) {
            Text(
                stringResource(R.string.today_backlog),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (dueCount > 0) {
            SecondaryButton(stringResource(R.string.review_start), onStartReview)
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
                    Box(Modifier.height(80.dp), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier.width(if (isToday) 20.dp else 14.dp)
                                .height((80.dp * (day.sessions.toFloat() / max)).coerceAtLeast(4.dp))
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
                        // Egyptian short names: initials alone would repeat.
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

