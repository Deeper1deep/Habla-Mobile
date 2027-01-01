package com.deeper.habla.feature.lesson

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deeper.habla.R
import com.deeper.habla.core.content.Comprehension
import com.deeper.habla.core.content.DialogueTurn
import com.deeper.habla.core.designsystem.BackTopBar
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton
import com.deeper.habla.core.designsystem.SpanishText
import com.deeper.habla.core.designsystem.SpanishType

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
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        BackTopBar(titleAr, onBack)
        SectionLabel(stringResource(R.string.dialogue_title))
        if (turns.size <= 1) {
            ReadingText(turns.firstOrNull())
        } else {
            Dialogue(turns)
        }
        if (comprehension != null) {
            ComprehensionBlock(comprehension)
        }
        PrimaryButton(stringResource(R.string.reader_done), onDone)
        SecondaryButton(stringResource(R.string.back), onBack)
    }
}

/** A quiet label that introduces a block of the lesson, above its card. */
@Composable
private fun SectionLabel(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            Modifier
                .height(1.dp)
                .fillMaxWidth()
                .padding(start = HablaSpacing.xs),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.fillMaxSize(),
            ) {}
        }
    }
}

@Composable
private fun ReadingText(turn: DialogueTurn?) {
    if (turn == null) return
    HablaCard {
        SpanishText(turn.spanish, Modifier.fillMaxWidth(), style = SpanishType.body)
        Text(
            turn.arabic,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The first speaker sits on the start side, the other speakers on the end side,
 * so a two-person conversation reads like a chat. A turn without a speaker is
 * narration and spans the full width.
 */
@Composable
private fun Dialogue(turns: List<DialogueTurn>) {
    val fromStart = remember(turns) {
        val sides = LinkedHashMap<String, Boolean>()
        turns.forEach { turn ->
            val speaker = turn.speaker ?: return@forEach
            if (!sides.containsKey(speaker)) sides[speaker] = sides.size % 2 == 0
        }
        sides
    }
    turns.forEach { turn ->
        DialogueBubble(turn, fromStart[turn.speaker] ?: true)
    }
}

@Composable
private fun DialogueBubble(turn: DialogueTurn, fromStart: Boolean) {
    val colors = MaterialTheme.colorScheme
    val narration = turn.speaker == null
    val container = when {
        narration -> colors.surfaceVariant
        fromStart -> colors.primaryContainer
        else -> colors.surface
    }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (narration || fromStart) Alignment.Start else Alignment.End,
    ) {
        if (turn.speaker != null) {
            Surface(shape = RoundedCornerShape(percent = 50), color = colors.surfaceVariant) {
                Text(
                    turn.speaker,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = HablaSpacing.md, vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(HablaSpacing.xs))
        }
        Surface(
            shape = RoundedCornerShape(HablaSpacing.cardRadius),
            color = container,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth(if (narration) 1f else 0.92f),
        ) {
            Column(
                Modifier.padding(HablaSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
            ) {
                SpanishText(turn.spanish, Modifier.fillMaxWidth(), style = SpanishType.body)
                Text(
                    turn.arabic,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ComprehensionBlock(comprehension: Comprehension) {
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }
    val right = chosen == comprehension.answerAr
    HablaCard {
        Text(comprehension.questionAr, style = MaterialTheme.typography.titleSmall)
        comprehension.options.forEachIndexed { position, option ->
            val selected = option == chosen
            val reveal = checked && option == comprehension.answerAr
            val wrong = checked && selected && !reveal
            val colors = MaterialTheme.colorScheme
            val success = HablaTheme.colors.success
            Surface(
                shape = RoundedCornerShape(HablaSpacing.optionRadius),
                color = when {
                    wrong -> colors.error.copy(alpha = 0.10f)
                    reveal -> success.copy(alpha = 0.12f)
                    selected -> colors.primaryContainer
                    else -> colors.surface
                },
                border = BorderStroke(
                    if (selected || reveal || wrong) 2.dp else 1.dp,
                    when {
                        wrong -> colors.error
                        reveal -> success
                        selected -> colors.primary
                        else -> colors.outlineVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth().selectable(
                    selected = selected,
                    enabled = !checked,
                    role = Role.RadioButton,
                    onClick = { chosen = option },
                ),
            ) {
                Row(
                    Modifier.heightIn(min = HablaSpacing.optionMinHeight)
                        .padding(horizontal = HablaSpacing.md, vertical = HablaSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
                ) {
                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                wrong -> colors.error
                                reveal -> success
                                selected -> colors.primary
                                else -> colors.surfaceVariant
                            },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    (position + 1).toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        wrong -> colors.onError
                                        reveal -> colors.surface
                                        selected -> colors.onPrimary
                                        else -> colors.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                    Text(
                        option,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    if (reveal) {
                        Icon(
                            painterResource(R.drawable.ic_check), null,
                            Modifier.size(20.dp),
                            tint = success,
                        )
                    }
                    if (wrong) {
                        Icon(
                            painterResource(R.drawable.ic_close), null,
                            Modifier.size(20.dp),
                            tint = colors.error,
                        )
                    }
                }
            }
        }
        if (checked) {
            val accent = if (right) HablaTheme.colors.success else MaterialTheme.colorScheme.error
            Column(
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                ) {
                    Surface(shape = CircleShape, color = accent) {
                        Icon(
                            painterResource(if (right) R.drawable.ic_check else R.drawable.ic_close), null,
                            Modifier.padding(HablaSpacing.xs).size(16.dp),
                            tint = if (right) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.onError
                            },
                        )
                    }
                    Text(
                        stringResource(if (right) R.string.correct else R.string.wrong),
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                    )
                }
                if (!right) {
                    Text(comprehension.answerAr, style = MaterialTheme.typography.bodyLarge)
                }
                if (comprehension.explanationAr.isNotBlank()) {
                    Text(
                        comprehension.explanationAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
