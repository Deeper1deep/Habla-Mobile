package com.deeper.habla.feature.vocabulary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.DueIn
import com.deeper.habla.core.common.WordGroup
import com.deeper.habla.core.common.dueIn
import com.deeper.habla.core.common.wordGroup
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ReviewStateEntity
import com.deeper.habla.core.designsystem.AudioButton
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.SpanishText
import com.deeper.habla.core.designsystem.SpanishType

fun WordGroup.label(): Int = when (this) {
    WordGroup.NEW -> R.string.state_new
    WordGroup.LEARNING -> R.string.state_learning
    WordGroup.PRACTICE -> R.string.state_practice
    WordGroup.ESTABLISHED -> R.string.state_established
}

@Composable
fun VocabularyScreen(repository: LearningRepository, onPlayAudio: (String) -> Boolean) {
    val itemsFlow = remember { repository.observeItems() }
    val statesFlow = remember { repository.observeReviewStates() }
    val lessonsFlow = remember { repository.observeLessons() }
    val progressFlow = remember { repository.observeLessonProgress() }
    val items by itemsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val states by statesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val lessons by lessonsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val progress by progressFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var filter by rememberSaveable { mutableStateOf<WordGroup?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf<String?>(null) }

    val byId = states.associateBy { it.itemId }
    val lessonLevel = lessons.associate { it.id to it.level }
    val levels = remember(lessons) {
        lessons.map { it.level }.distinct().sortedBy { levelOrder(it) }
    }
    // Only show words the learner has actually met, not all 506 items from C1 on day one.
    val startedLessons = progress.map { it.lessonId }.toSet()
    val visibleItems = items.filter { item ->
        item.lessonId in startedLessons || wordGroup(byId[item.id]?.state) != WordGroup.NEW
    }
    val normalizedQuery = query.trim().lowercase()
    val shown = visibleItems.filter { item ->
        (filter == null || wordGroup(byId[item.id]?.state) == filter) &&
            (level == null || lessonLevel[item.id] == level) &&
            (normalizedQuery.isEmpty() ||
                item.spanishText.lowercase().contains(normalizedQuery) ||
                item.arabicMeaning.lowercase().contains(normalizedQuery))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        item { ScreenTitle(stringResource(R.string.words_title)) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.words_search)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
                item {
                    FilterChip(
                        selected = level == null,
                        onClick = { level = null },
                        label = { Text(stringResource(R.string.filter_all)) },
                    )
                }
                items(levels) { entry ->
                    FilterChip(
                        selected = level == entry,
                        onClick = { level = entry },
                        label = { Text(entry) },
                    )
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
                val groups = listOf<WordGroup?>(null) + WordGroup.entries
                items(groups) { group ->
                    FilterChip(
                        selected = filter == group,
                        onClick = { filter = group },
                        label = { Text(stringResource(group?.label() ?: R.string.filter_all)) },
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                Text(
                    stringResource(if (visibleItems.isEmpty()) R.string.words_empty else R.string.words_no_match),
                )
            }
        }
        items(shown, key = { it.id }) { WordCard(it, byId[it.id], onPlayAudio) }
    }
}

private fun levelOrder(level: String): Int = when (level.uppercase()) {
    "A1" -> 1
    "A2" -> 2
    "B1" -> 3
    "B2" -> 4
    "C1" -> 5
    else -> 99
}

@Composable
private fun WordCard(item: ContentItemEntity, state: ReviewStateEntity?, onPlayAudio: (String) -> Boolean) {
    val group = wordGroup(state?.state)
    HablaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SpanishText(
                    item.spanishText, Modifier.fillMaxWidth(), SpanishType.vocabulary,
                    textAlign = TextAlign.Right,
                )
                Text(item.arabicMeaning, style = MaterialTheme.typography.titleMedium)
            }
            AudioButton(onPlay = { onPlayAudio(item.id) }, size = 48.dp)
        }
        SpanishText(item.exampleSpanish, Modifier.fillMaxWidth(), textAlign = TextAlign.Right)
        Text(
            item.exampleArabic,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
        ) {
            StateChip(group)
            if (state != null && group != WordGroup.NEW) {
                Text(
                    when (val left = dueIn(state.dueAtEpochMs, System.currentTimeMillis())) {
                        DueIn.Now -> stringResource(R.string.due_now)
                        is DueIn.Minutes -> stringResource(R.string.due_minutes, left.count.toString())
                        is DueIn.Days -> stringResource(R.string.due_days, left.count.toString())
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Each group differs by text as well as colour. */
@Composable
private fun StateChip(group: WordGroup) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (group) {
        WordGroup.NEW -> colors.surfaceVariant to colors.onSurfaceVariant
        WordGroup.LEARNING -> colors.primaryContainer to colors.onPrimaryContainer
        WordGroup.PRACTICE -> HablaTheme.colors.warningContainer to HablaTheme.colors.onWarningContainer
        WordGroup.ESTABLISHED -> colors.primary to colors.onPrimary
    }
    Surface(shape = RoundedCornerShape(8.dp), color = container, contentColor = content) {
        Text(
            stringResource(group.label()),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
