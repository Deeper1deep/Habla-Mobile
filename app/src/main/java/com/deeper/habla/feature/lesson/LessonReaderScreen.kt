package com.deeper.habla.feature.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.deeper.habla.R
import com.deeper.habla.core.content.Comprehension
import com.deeper.habla.core.content.DialogueTurn
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton

/**
 * The reading step of a lesson: the dialogue or text first, then an optional
 * comprehension question about it. A lesson whose dialogue is a single turn is
 * a reading text, not a conversation, so it is drawn as one block instead of
 * speech bubbles.
 */
@Composable
fun LessonReaderScreen(
    titleAr: String,
    turns: List<DialogueTurn>,
    comprehension: Comprehension?,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        Text(titleAr, style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.dialogue_title),
            style = MaterialTheme.typography.titleSmall,
        )
        if (turns.size <= 1) {
            ReadingText(turns.firstOrNull())
        } else {
            turns.forEach { turn -> DialogueBubble(turn) }
        }
        if (comprehension != null) {
            ComprehensionBlock(comprehension)
        }
        PrimaryButton(stringResource(R.string.reader_done), onDone)
        SecondaryButton(stringResource(R.string.back), onBack)
    }
}

@Composable
private fun ReadingText(turn: DialogueTurn?) {
    if (turn == null) return
    HablaCard {
        Text(turn.spanish, style = MaterialTheme.typography.bodyLarge)
        Text(turn.arabic, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DialogueBubble(turn: DialogueTurn) {
    val speaker = turn.speaker
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (speaker == null) Alignment.Start else Alignment.Start,
    ) {
        if (speaker != null) {
            Text(
                speaker,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HablaCard {
            Text(turn.spanish, style = MaterialTheme.typography.bodyLarge)
            Text(turn.arabic, style = MaterialTheme.typography.bodyMedium)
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
                color = if (right) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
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
