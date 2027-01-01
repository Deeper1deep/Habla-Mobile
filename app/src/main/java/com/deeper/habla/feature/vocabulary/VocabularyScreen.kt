package com.deeper.habla.feature.vocabulary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
fun VocabularyScreen(repository: LearningRepository, onPlayAudio: () -> Boolean) {
    val itemsFlow = remember { repository.observeItems() }
    val statesFlow = remember { repository.observeReviewStates() }
    val items by itemsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val states by statesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var filter by rememberSaveable { mutableStateOf<WordGroup?>(null) }
    val byId = states.associateBy { it.itemId }
    val shown = items.filter { filter == null || wordGroup(byId[it.id]?.state) == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        item { ScreenTitle(stringResource(R.string.words_title)) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
                items(listOf(null) + WordGroup.entries) { group ->
                    FilterChip(
                        selected = filter == group,
                        onClick = { filter = group },
                        label = { Text(stringResource(group?.label() ?: R.string.filter_all)) },
                    )
                }
            }
        }
        if (shown.isEmpty()) item { Text(stringResource(R.string.words_empty)) }
        items(shown, key = { it.id }) { WordCard(it, byId[it.id], onPlayAudio) }
        item {
            Text(
                stringResource(R.string.audio_placeholder_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WordCard(item: ContentItemEntity, state: ReviewStateEntity?, onPlayAudio: () -> Boolean) {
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
            AudioButton(onPlayAudio, size = 48.dp)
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
        WordGroup.PRACTICE -> colors.surfaceVariant to HablaTheme.colors.warning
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
