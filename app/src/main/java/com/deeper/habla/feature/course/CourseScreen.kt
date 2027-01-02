package com.deeper.habla.feature.course

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.database.LessonEntity
import com.deeper.habla.core.database.LessonProgressEntity
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.LevelBadge
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.StatusPill

/**
 * Every lesson in the bundled course, grouped by level. Tapping a lesson opens
 * its session, so the whole curriculum is reachable without waiting for the
 * daily rotation to reach it. Completed lessons carry a visible status pill.
 */
@Composable
fun CourseScreen(
    repository: LearningRepository,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lessons by repository.observeLessons().collectAsStateWithLifecycle(initialValue = emptyList())
    val progress by repository.observeLessonProgress().collectAsStateWithLifecycle(initialValue = emptyList())
    CourseList(lessons, onOpenLesson, progress.associateBy { it.lessonId }, modifier)
}

@Composable
fun CourseList(
    lessons: List<LessonEntity>,
    onOpenLesson: (String) -> Unit,
    progress: Map<String, LessonProgressEntity> = emptyMap(),
    modifier: Modifier = Modifier,
) {
    val sections = remember(lessons) { groupByLevel(lessons) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = HablaSpacing.lg,
            end = HablaSpacing.lg,
            top = HablaSpacing.lg,
            bottom = HablaSpacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
    ) {
        item(key = "course-header") {
            Column(verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
                ScreenTitle(stringResource(R.string.course_title))
                Text(
                    stringResource(R.string.course_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        sections.forEach { section ->
            val doneCount = section.lessons.count { progress[it.id]?.status == "COMPLETED" }
            item(key = "level-" + section.level) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = HablaSpacing.md, bottom = HablaSpacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LevelBadge(section.level)
                    Text(
                        stringResource(R.string.course_level_progress, doneCount, section.lessons.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(section.lessons, key = { it.id }) { lesson ->
                LessonRow(
                    lesson = lesson,
                    status = progress[lesson.id]?.status,
                    onClick = { onOpenLesson(lesson.id) },
                )
            }
        }
    }
}

@Composable
private fun LessonRow(lesson: LessonEntity, status: String?, onClick: () -> Unit) {
    HablaCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
        ) {
            Text(
                stringResource(R.string.course_lesson_position, lesson.unitIndex, lesson.lessonIndex),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            if (status == "COMPLETED") {
                StatusPill(
                    label = stringResource(R.string.course_status_done),
                    container = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else if (status == "STARTED") {
                StatusPill(
                    label = stringResource(R.string.course_status_started),
                    container = MaterialTheme.colorScheme.surfaceVariant,
                    content = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            lesson.titleAr,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            lesson.objectiveAr,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            stringResource(R.string.hero_minutes, lesson.estimatedMinutes.toString()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class LevelSection(val level: String, val lessons: List<LessonEntity>)

private fun groupByLevel(lessons: List<LessonEntity>): List<LevelSection> =
    lessons
        .groupBy { it.level }
        .toList()
        .sortedBy { levelOrder(it.first) }
        .map { entry ->
            LevelSection(
                level = entry.first,
                lessons = entry.second.sortedWith(
                    compareBy({ it.unitIndex }, { it.lessonIndex }),
                ),
            )
        }

private fun levelOrder(level: String): Int = when (level.uppercase()) {
    "A1" -> 1
    "A2" -> 2
    "B1" -> 3
    "B2" -> 4
    "C1" -> 5
    else -> 99
}
