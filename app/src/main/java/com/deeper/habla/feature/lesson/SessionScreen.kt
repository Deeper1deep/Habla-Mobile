package com.deeper.habla.feature.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.DueIn
import com.deeper.habla.core.common.dueIn
import com.deeper.habla.core.content.ExerciseTypes
import com.deeper.habla.core.database.ExerciseEntity
import com.deeper.habla.core.designsystem.AudioButton
import com.deeper.habla.core.designsystem.BackTopBar
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaProgressBar
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.core.designsystem.PrimaryButton
import com.deeper.habla.core.designsystem.SecondaryButton
import com.deeper.habla.core.designsystem.SpanishText
import com.deeper.habla.core.designsystem.SpanishType

@Composable
fun SessionRoute(
    viewModel: SessionViewModel,
    reviewOnly: Boolean,
    onPlayAudio: () -> Boolean,
    onPlayItem: (String) -> Boolean = { onPlayAudio() },
    hasAudio: (String) -> Boolean = { false },
    onFinish: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SessionScreen(state, reviewOnly, viewModel, onPlayAudio, onPlayItem, hasAudio, onFinish)
}

@Composable
fun SessionScreen(
    state: SessionUiState,
    reviewOnly: Boolean,
    viewModel: SessionViewModel,
    onPlayAudio: () -> Boolean,
    onPlayItem: (String) -> Boolean = { onPlayAudio() },
    hasAudio: (String) -> Boolean = { false },
    onFinish: () -> Unit,
) {
    val content = state.content
    // A new scroll position for every exercise, so each one starts at the top.
    val scroll = key((content as? SessionContent.Active)?.index) { rememberScrollState() }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scroll)
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        BackTopBar(
            stringResource(if (reviewOnly) R.string.review_title else R.string.lesson_title),
            onFinish,
        )
        when (content) {
            SessionContent.Loading -> LoadingState()
            SessionContent.Failed -> MessageState(R.string.error_load, onFinish, title = false)
            SessionContent.Empty -> MessageState(R.string.review_empty, onFinish, title = true)
            is SessionContent.Done -> Summary(content.summary, reviewOnly, onFinish)
            is SessionContent.Active -> ActiveExercise(content, viewModel, onPlayItem, hasAudio)
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = HablaSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        CircularProgressIndicator(Modifier.size(36.dp), strokeWidth = 3.dp)
        Text(
            stringResource(R.string.loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MessageState(textRes: Int, onBack: () -> Unit, title: Boolean) {
    HablaCard {
        Text(
            stringResource(textRes),
            style = if (title) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyLarge
            },
        )
    }
    PrimaryButton(stringResource(R.string.back), onBack)
}

@Composable
private fun Summary(summary: SessionSummary, reviewOnly: Boolean, onFinish: () -> Unit) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(visible, enter = fadeIn() + scaleIn(initialScale = 0.6f)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    painterResource(R.drawable.ic_check), null,
                    Modifier.padding(HablaSpacing.xl).size(48.dp),
                    tint = HablaTheme.colors.success,
                )
            }
        }
    }
    Text(
        stringResource(if (reviewOnly) R.string.review_done_title else R.string.session_done_title),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().semantics { heading() },
    )
    val stats = listOf(
        stringResource(R.string.summary_new) to summary.newItems.toString(),
        stringResource(R.string.summary_reviews) to summary.reviews.toString(),
        stringResource(R.string.summary_correct) to summary.correct.toString(),
        stringResource(R.string.summary_wrong) to summary.wrong.toString(),
        stringResource(R.string.summary_corrected) to summary.corrected.toString(),
        stringResource(R.string.summary_listening) to summary.listening.toString(),
        stringResource(R.string.summary_minutes) to summary.minutes.toString(),
        stringResource(R.string.summary_remaining) to summary.remainingDue.toString(),
    )
    Column(verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
        stats.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
                pair.forEach { (label, value) -> StatTile(label, value, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_check), null,
            Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.size(HablaSpacing.xs))
        Text(
            stringResource(R.string.summary_saved),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    PrimaryButton(stringResource(R.string.finish), onFinish)
    Landscape()
}

/** One number from the session summary: the value reads first, the label explains it. */
@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(HablaSpacing.cardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            Modifier.padding(horizontal = HablaSpacing.lg, vertical = HablaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Landscape() {
    Image(
        painterResource(
            if (HablaTheme.colors.isDark) R.drawable.ill_land_dark else R.drawable.ill_land_light,
        ),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(3.6f),
    )
}

@Composable
private fun ActiveExercise(
    content: SessionContent.Active,
    viewModel: SessionViewModel,
    onPlayAudio: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
) {
    val exercise = content.exercises[content.index]
    val item = content.items[exercise.itemId]
    val answered = content.feedback != Feedback.NONE
    val intro = exercise.exerciseType == ExerciseTypes.INTRO
    val typed = exercise.exerciseType == ExerciseTypes.RECALL ||
        exercise.exerciseType == ExerciseTypes.PRODUCTION

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        HablaProgressBar(
            (content.index + 1).toFloat() / content.exercises.size,
            Modifier.weight(1f),
        )
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                stringResource(
                    R.string.exercise_progress,
                    (content.index + 1).toString(), content.exercises.size.toString(),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = HablaSpacing.md, vertical = HablaSpacing.xs),
            )
        }
    }

    Text(
        exercise.promptAr,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    val hideSpanish = exercise.exerciseType == ExerciseTypes.LISTENING && !answered
    val showSpanish = exercise.spanishPrompt.isNotBlank() && !hideSpanish
    // In typed exercises the clip would give the answer away before checking.
    val showAudio = exercise.audioAssetId != null && (!typed || answered)
    if (showSpanish || showAudio) {
        Surface(
            shape = RoundedCornerShape(HablaSpacing.cardRadius),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(HablaSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
            ) {
                if (showSpanish) {
                    SpanishText(
                        exercise.spanishPrompt,
                        style = SpanishType.display,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (showAudio) {
                    key(exercise.id) { AudioButton(onPlay = { onPlayAudio(exercise.itemId) }) }
                    if (!hasAudio(exercise.itemId)) {
                        Text(
                            stringResource(R.string.audio_placeholder_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }

    if (intro) {
        HablaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                stringResource(R.string.meaning_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                exercise.expectedAnswer,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        if (item != null) {
            HablaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    stringResource(R.string.pron_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(item.pronunciationHintAr, style = MaterialTheme.typography.titleLarge)
            }
            HablaCard {
                Text(
                    stringResource(R.string.example_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SpanishText(
                    item.exampleSpanish,
                    Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                )
                Text(item.exampleArabic, style = MaterialTheme.typography.bodyLarge)
            }
        }
        HablaCard {
            Text(
                stringResource(R.string.note_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
        }
    }

    val options = exercise.options.split("|").filter { it.isNotBlank() }
    options.forEachIndexed { position, option ->
        OptionRow(position, option, content, exercise) { viewModel.selectOption(option) }
    }

    if (typed && !answered) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = content.typedAnswer,
                onValueChange = viewModel::typeAnswer,
                label = { Text(stringResource(R.string.answer_hint)) },
                textStyle = SpanishType.body,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii),
                shape = RoundedCornerShape(HablaSpacing.optionRadius),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            AccentKeys { viewModel.typeAnswer(content.typedAnswer + it) }
        }
    }

    when {
        exercise.exerciseType == ExerciseTypes.SPEAKING -> {
            Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
            PrimaryButton(stringResource(R.string.speak_done), { viewModel.selfAssess(true) })
            SecondaryButton(stringResource(R.string.speak_hard), { viewModel.selfAssess(false) })
        }
        !answered -> PrimaryButton(
            text = stringResource(if (intro) R.string.next else R.string.check_answer),
            onClick = viewModel::check,
            enabled = intro ||
                (if (typed) content.typedAnswer.isNotBlank() else content.selectedOption != null),
        )
        else -> FeedbackBlock(content, exercise, viewModel)
    }
    Landscape()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccentKeys(onKey: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
        listOf("á", "é", "í", "ó", "ú", "ñ", "ü").forEach { char ->
            Surface(
                onClick = { onKey(char) },
                shape = RoundedCornerShape(HablaSpacing.optionRadius),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    char,
                    style = SpanishType.body,
                    modifier = Modifier.padding(
                        horizontal = HablaSpacing.md,
                        vertical = HablaSpacing.sm,
                    ),
                )
            }
        }
    }
}

/**
 * One answer choice. The number badge, the border weight and the trailing icon
 * all carry the state, so the result never depends on colour alone.
 */
@Composable
private fun OptionRow(
    position: Int,
    option: String,
    content: SessionContent.Active,
    exercise: ExerciseEntity,
    onSelect: () -> Unit,
) {
    val answered = content.feedback != Feedback.NONE
    val selected = content.selectedOption == option
    val reveal = answered && option == exercise.expectedAnswer
    val wrong = answered && selected && option != exercise.expectedAnswer
    val colors = MaterialTheme.colorScheme
    val success = HablaTheme.colors.success
    val container = when {
        wrong -> colors.error.copy(alpha = 0.10f)
        reveal -> success.copy(alpha = 0.12f)
        selected -> colors.primaryContainer
        else -> colors.surface
    }
    val borderColor = when {
        wrong -> colors.error
        reveal -> success
        selected -> colors.primary
        else -> colors.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(HablaSpacing.optionRadius),
        color = container,
        border = BorderStroke(if (selected || reveal || wrong) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().selectable(
            selected = selected, enabled = !answered, role = Role.RadioButton, onClick = onSelect,
        ),
    ) {
        Row(
            Modifier.heightIn(min = HablaSpacing.optionMinHeight)
                .padding(horizontal = HablaSpacing.md, vertical = HablaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
        ) {
            val badgeColor = when {
                wrong -> colors.error
                reveal -> success
                selected -> colors.primary
                else -> colors.surfaceVariant
            }
            val badgeContent = when {
                wrong -> colors.onError
                reveal -> colors.surface
                selected -> colors.onPrimary
                else -> colors.onSurfaceVariant
            }
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape, color = badgeColor, modifier = Modifier.size(28.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            (position + 1).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeContent,
                        )
                    }
                }
            }
            Text(
                option,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            if (reveal) {
                Icon(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp), tint = success)
            }
            if (wrong) {
                Icon(painterResource(R.drawable.ic_close), null, Modifier.size(20.dp), tint = colors.error)
            }
        }
    }
}

@Composable
private fun FeedbackBlock(
    content: SessionContent.Active,
    exercise: ExerciseEntity,
    viewModel: SessionViewModel,
) {
    val correct = content.feedback == Feedback.CORRECT
    val colors = MaterialTheme.colorScheme
    val accent = if (correct) HablaTheme.colors.success else colors.error
    Surface(
        shape = RoundedCornerShape(HablaSpacing.cardRadius),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            Modifier.padding(HablaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
            ) {
                Surface(shape = CircleShape, color = accent) {
                    Icon(
                        painterResource(if (correct) R.drawable.ic_check else R.drawable.ic_close), null,
                        Modifier.padding(HablaSpacing.xs).size(18.dp),
                        tint = if (correct) colors.surface else colors.onError,
                    )
                }
                Text(
                    stringResource(if (correct) R.string.correct else R.string.wrong),
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                )
            }
            if (!correct) {
                Text(
                    stringResource(R.string.correct_answer),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    exercise.expectedAnswer,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
            content.nextDueAt?.let { due ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_clock), null,
                        Modifier.size(16.dp),
                        tint = colors.onSurfaceVariant,
                    )
                    Text(
                        when (val left = dueIn(due, System.currentTimeMillis())) {
                            DueIn.Now -> stringResource(R.string.next_now)
                            is DueIn.Minutes -> stringResource(R.string.next_minutes, left.count.toString())
                            is DueIn.Days -> stringResource(R.string.next_days, left.count.toString())
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
    if (!correct && !content.retried) {
        SecondaryButton(stringResource(R.string.retry_once), viewModel::retry)
    }
    PrimaryButton(stringResource(R.string.next), viewModel::next)
}
