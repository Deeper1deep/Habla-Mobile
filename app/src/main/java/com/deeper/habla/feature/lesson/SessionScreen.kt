package com.deeper.habla.feature.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.SecondaryButton
import com.deeper.habla.core.designsystem.SpanishText
import com.deeper.habla.core.designsystem.SpanishType
import com.deeper.habla.core.designsystem.StatRow

@Composable
fun SessionRoute(
    viewModel: SessionViewModel,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
    onFinish: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SessionScreen(state, viewModel, onPlayClip, hasAudio, onFinish)
}

@Composable
fun SessionScreen(
    state: SessionUiState,
    viewModel: SessionViewModel,
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
    onFinish: () -> Unit,
) {
    val content = state.content
    val reviewOnly = state.reviewOnly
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
            SessionContent.Loading -> {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading))
            }
            SessionContent.Failed -> {
                Text(stringResource(R.string.error_load))
                PrimaryButton(stringResource(R.string.back), onFinish)
            }
            SessionContent.Empty -> {
                Text(stringResource(R.string.review_empty), style = MaterialTheme.typography.titleMedium)
                PrimaryButton(stringResource(R.string.back), onFinish)
            }
            is SessionContent.Done -> Summary(content.summary, reviewOnly, onFinish)
            is SessionContent.Active -> ActiveExercise(content, viewModel, onPlayClip, hasAudio)
        }
    }
}

@Composable
private fun Summary(summary: SessionSummary, reviewOnly: Boolean, onFinish: () -> Unit) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(visible, enter = fadeIn() + scaleIn(initialScale = 0.6f)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(48.dp),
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
    ScreenTitle(
        stringResource(if (reviewOnly) R.string.review_done_title else R.string.session_done_title),
    )
    HablaCard {
        StatRow(stringResource(R.string.summary_new), summary.newItems.toString())
        StatRow(stringResource(R.string.summary_reviews), summary.reviews.toString())
        StatRow(stringResource(R.string.summary_correct), summary.correct.toString())
        StatRow(stringResource(R.string.summary_wrong), summary.wrong.toString())
        StatRow(stringResource(R.string.summary_corrected), summary.corrected.toString())
        StatRow(stringResource(R.string.summary_listening), summary.listening.toString())
        StatRow(stringResource(R.string.summary_minutes), summary.minutes.toString())
        StatRow(stringResource(R.string.summary_remaining), summary.remainingDue.toString())
    }
    Text(stringResource(R.string.summary_saved), style = MaterialTheme.typography.bodyMedium)
    PrimaryButton(stringResource(R.string.finish), onFinish)
    Landscape()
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
    onPlayClip: (String) -> Boolean,
    hasAudio: (String) -> Boolean,
) {
    val exercise = content.exercises[content.index]
    if (exercise.exerciseType == ExerciseTypes.READER) {
        val reader = content.reader
        LessonReaderScreen(
            titleAr = reader?.titleAr ?: exercise.promptAr,
            turns = reader?.turns.orEmpty(),
            comprehension = reader?.comprehension,
            grammarNoteAr = reader?.grammarNoteAr ?: exercise.explanationAr,
            lessonId = exercise.lessonId,
            onPlayClip = onPlayClip,
            hasAudio = hasAudio,
            onNext = viewModel::next,
        )
        return
    }
    val item = content.items[exercise.itemId]
    val answered = content.feedback != Feedback.NONE
    val intro = exercise.exerciseType == ExerciseTypes.INTRO

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        HablaProgressBar(
            (content.index + 1).toFloat() / content.exercises.size,
            Modifier.weight(1f),
        )
        Text(
            stringResource(
                R.string.exercise_progress,
                (content.index + 1).toString(), content.exercises.size.toString(),
            ),
            style = MaterialTheme.typography.labelMedium,
        )
    }

    Text(
        exercise.promptAr,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    val hideSpanish = exercise.exerciseType == ExerciseTypes.LISTENING && !answered
    if (exercise.spanishPrompt.isNotBlank() && !hideSpanish) {
        SpanishText(
            exercise.spanishPrompt,
            style = SpanishType.display,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    // In typed exercises the clip would give the answer away before checking.
    val typed = exercise.exerciseType == ExerciseTypes.RECALL ||
        exercise.exerciseType == ExerciseTypes.PRODUCTION
    val clipId = exercise.audioAssetId?.removePrefix("audio-") ?: exercise.itemId
    if (exercise.audioAssetId != null && (!typed || answered)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            key(exercise.id) {
                AudioButton(onPlay = { onPlayClip(clipId) })
            }
            if (!hasAudio(clipId)) {
                Text(
                    stringResource(R.string.audio_placeholder_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (intro) {
        HablaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Text(stringResource(R.string.meaning_title), style = MaterialTheme.typography.labelLarge)
            Text(exercise.expectedAnswer, style = MaterialTheme.typography.headlineMedium)
        }
        if (item != null) {
            HablaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Text(stringResource(R.string.pron_title), style = MaterialTheme.typography.labelLarge)
                Text(item.pronunciationHintAr, style = MaterialTheme.typography.titleLarge)
            }
            HablaCard {
                Text(stringResource(R.string.example_label), style = MaterialTheme.typography.labelLarge)
                SpanishText(item.exampleSpanish, Modifier.fillMaxWidth(), textAlign = TextAlign.Left)
                Text(item.exampleArabic, style = MaterialTheme.typography.bodyLarge)
                val exampleClip = "${item.id}-ex"
                if (hasAudio(exampleClip)) {
                    AudioButton(onPlay = { onPlayClip(exampleClip) }, size = 44.dp)
                }
            }
        }
        HablaCard {
            Text(stringResource(R.string.note_title), style = MaterialTheme.typography.labelLarge)
            Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
        }
    }

    val options = exercise.options.split("|").filter { it.isNotBlank() }
    options.forEach { option ->
        OptionRow(option, content, exercise) { viewModel.selectOption(option) }
    }

    if (typed && !answered) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = content.typedAnswer,
                onValueChange = viewModel::typeAnswer,
                label = { Text(stringResource(R.string.answer_hint)) },
                textStyle = SpanishType.body,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            AccentKeys { viewModel.typeAnswer(content.typedAnswer + it) }
        }
    }

    when {
        exercise.exerciseType == ExerciseTypes.SPEAKING -> {
            SpanishText(
                exercise.explanationAr,
                Modifier.fillMaxWidth(),
                SpanishType.body,
                textAlign = TextAlign.Left,
            )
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
            OutlinedButton(onClick = { onKey(char) }) { Text(char, style = SpanishType.body) }
        }
    }
}

@Composable
private fun OptionRow(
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
    Surface(
        shape = RoundedCornerShape(HablaSpacing.optionRadius),
        color = if (reveal || selected && !wrong) colors.primaryContainer else colors.surface,
        border = BorderStroke(
            if (selected || reveal) 2.dp else 1.dp,
            when {
                wrong -> colors.error
                reveal -> HablaTheme.colors.success
                selected -> colors.primary
                else -> colors.outlineVariant
            },
        ),
        modifier = Modifier.fillMaxWidth().selectable(
            selected = selected, enabled = !answered, role = Role.RadioButton, onClick = onSelect,
        ),
    ) {
        Row(
            Modifier.heightIn(min = HablaSpacing.optionMinHeight).padding(horizontal = HablaSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                option,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(vertical = HablaSpacing.sm),
            )
            if (reveal) Icon(painterResource(R.drawable.ic_check), null, tint = HablaTheme.colors.success)
            if (wrong) Icon(painterResource(R.drawable.ic_close), null, tint = colors.error)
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
    HablaCard(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Text(
            stringResource(if (correct) R.string.correct else R.string.wrong),
            style = MaterialTheme.typography.titleMedium,
            color = if (correct) HablaTheme.colors.success else MaterialTheme.colorScheme.error,
        )
        if (!correct) {
            Text(stringResource(R.string.correct_answer), style = MaterialTheme.typography.labelLarge)
            SpanishText(
                exercise.expectedAnswer,
                Modifier.fillMaxWidth(),
                SpanishType.vocabulary,
                textAlign = TextAlign.Left,
            )
        }
        Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
        content.nextDueAt?.let { due ->
            Text(
                when (val left = dueIn(due, System.currentTimeMillis())) {
                    DueIn.Now -> stringResource(R.string.next_now)
                    is DueIn.Minutes -> stringResource(R.string.next_minutes, left.count.toString())
                    is DueIn.Days -> stringResource(R.string.next_days, left.count.toString())
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (!correct && !content.retried) {
        SecondaryButton(stringResource(R.string.retry_once), viewModel::retry)
    }
    PrimaryButton(stringResource(R.string.next), viewModel::next)
}
