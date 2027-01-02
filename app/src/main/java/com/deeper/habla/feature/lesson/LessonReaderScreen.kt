package com.deeper.habla.feature.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deeper.habla.R
import com.deeper.habla.core.content.Comprehension
import com.deeper.habla.core.content.DialogueTurn
import com.deeper.habla.core.designsystem.AudioButton
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.SpanishText
import com.deeper.habla.core.designsystem.SpanishType

/**
 * The reading step of a lesson: the dialogue or text first, then grammar and
 * an optional comprehension question about it. A lesson whose dialogue is a
 * single turn is a reading text, not a conversation, so it is drawn as one
 * block instead of speech bubbles.
 */
@Composable
fun LessonReaderScreen(
    titleAr: String,
    turns: List<DialogueTurn>,
    comprehension: Comprehension?,
    grammarNoteAr: String,
    lessonId: String?,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        ScreenTitle(titleAr)
        if (turns.isNotEmpty()) {
            Text(
                stringResource(R.string.dialogue_title),
                style = MaterialTheme.typography.titleSmall,
            )
            if (turns.size <= 1) {
                ReadingText(turns.firstOrNull(), lessonId, 0, onPlayClip, hasAudio)
            } else {
                turns.forEachIndexed { index, turn ->
                    DialogueBubble(turn, lessonId, index, onPlayClip, hasAudio)
                }
            }
        }
        if (grammarNoteAr.isNotBlank()) {
            HablaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Text(stringResource(R.string.grammar_title), style = MaterialTheme.typography.titleSmall)
                Text(grammarNoteAr, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (comprehension != null) {
            ComprehensionBlock(comprehension)
        }
        PrimaryButton(stringResource(R.string.next), onNext)
    }
}

@Composable
private fun TurnAudio(
    lessonId: String?,
    index: Int,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
) {
    if (lessonId == null) return
    val clip = "$lessonId-d${index + 1}"
    if (hasAudio(clip)) {
        AudioButton(onPlay = { onPlayClip(clip) }, size = 44.dp)
    }
}

@Composable
private fun ReadingText(
    turn: DialogueTurn?,
    lessonId: String?,
    index: Int,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
) {
    if (turn == null) return
    HablaCard {
        SpanishText(turn.spanish, Modifier.fillMaxWidth(), SpanishType.body, textAlign = TextAlign.Left)
        Text(turn.arabic, style = MaterialTheme.typography.bodyMedium)
        TurnAudio(lessonId, index, onPlayClip, hasAudio)
    }
}

@Composable
private fun DialogueBubble(
    turn: DialogueTurn,
    lessonId: String?,
    index: Int,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
) {
    val speaker = turn.speaker
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        if (speaker != null) {
            Text(
                speaker,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HablaCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
                    SpanishText(turn.spanish, Modifier.fillMaxWidth(), SpanishType.body, textAlign = TextAlign.Left)
                    Text(turn.arabic, style = MaterialTheme.typography.bodyMedium)
                }
                TurnAudio(lessonId, index, onPlayClip, hasAudio)
            }
        }
    }
}

@Composable
private fun ComprehensionBlock(comprehension: Comprehension) {
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    var checked by remember { mutableStateOf(false) }
    HablaCard {
        Text(comprehension.questionAr, style = MaterialTheme.typography.titleSmall)
        comprehension.options.forEach { option ->
            Row(
                modifier = Modifier.fillMaxWidth().selectable(
                    selected = option == chosen,
                    role = Role.RadioButton,
                    onClick = { if (!checked) chosen = option },
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
            ) {
                RadioButton(selected = option == chosen, onClick = null)
                Text(option, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (checked) {
            val right = chosen == comprehension.answerAr
            Text(
                if (right) stringResource(R.string.correct) else stringResource(R.string.wrong),
                style = MaterialTheme.typography.titleSmall,
                color = if (right) HablaTheme.colors.success else MaterialTheme.colorScheme.error,
            )
            if (!right) {
                Text(comprehension.answerAr, style = MaterialTheme.typography.bodyLarge)
            }
            if (comprehension.explanationAr.isNotBlank()) {
                Text(comprehension.explanationAr, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            PrimaryButton(
                text = stringResource(R.string.check_answer),
                onClick = { if (chosen != null) checked = true },
                enabled = chosen != null,
            )
        }
    }
}
