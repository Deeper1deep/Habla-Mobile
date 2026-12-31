package com.deeper.habla.feature.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.content.ExerciseTypes
import com.deeper.habla.core.designsystem.HablaSpacing

@Composable
fun SessionRoute(
    viewModel: SessionViewModel,
    onPlayAudio: () -> Unit,
    onFinish: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SessionScreen(state, viewModel, onPlayAudio, onFinish)
}

@Composable
fun SessionScreen(
    state: SessionUiState,
    viewModel: SessionViewModel,
    onPlayAudio: () -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        when (val content = state.content) {
            SessionContent.Loading -> {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading))
            }
            SessionContent.Failed -> {
                Text(stringResource(R.string.error_load))
                Button(onClick = onFinish) { Text(stringResource(R.string.back)) }
            }
            is SessionContent.Done -> {
                Text(
                    stringResource(R.string.session_done_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(stringResource(R.string.summary_new, content.summary.newItems))
                Text(stringResource(R.string.summary_reviews, content.summary.reviews))
                Text(stringResource(R.string.summary_correct, content.summary.correct))
                Text(stringResource(R.string.summary_corrected, content.summary.corrected))
                Text(stringResource(R.string.summary_saved))
                Button(
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
                ) { Text(stringResource(R.string.finish)) }
            }
            is SessionContent.Active -> ActiveExercise(content, viewModel, onPlayAudio)
        }
    }
}

@Composable
private fun ActiveExercise(
    content: SessionContent.Active,
    viewModel: SessionViewModel,
    onPlayAudio: () -> Unit,
) {
    val exercise = content.exercises[content.index]
    LinearProgressIndicator(
        progress = { (content.index + 1).toFloat() / content.exercises.size },
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        stringResource(R.string.exercise_progress, content.index + 1, content.exercises.size),
        style = MaterialTheme.typography.labelMedium,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(HablaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
        ) {
            Text(exercise.promptAr, style = MaterialTheme.typography.titleMedium)
            val hideSpanish = exercise.exerciseType == ExerciseTypes.LISTENING &&
                content.feedback == Feedback.NONE
            if (exercise.spanishPrompt.isNotBlank() && !hideSpanish) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        exercise.spanishPrompt,
                        style = MaterialTheme.typography.displaySmall.copy(
                            textDirection = TextDirection.Ltr,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (exercise.exerciseType == ExerciseTypes.INTRO) {
                Text(
                    exercise.expectedAnswer,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
            }
            if (exercise.audioAssetId != null) {
                OutlinedButton(onClick = onPlayAudio) {
                    Text(stringResource(R.string.play_audio))
                }
                Text(
                    stringResource(R.string.audio_placeholder_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    val options = exercise.options.split("|").filter { it.isNotBlank() }
    if (options.isNotEmpty() && content.feedback == Feedback.NONE) {
        options.forEach { option ->
            val selected = content.selectedOption == option
            if (selected) {
                Button(
                    onClick = { viewModel.selectOption(option) },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = HablaSpacing.optionMinHeight),
                ) { Text(option) }
            } else {
                OutlinedButton(
                    onClick = { viewModel.selectOption(option) },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = HablaSpacing.optionMinHeight),
                ) { Text(option) }
            }
        }
    }

    val typed = exercise.exerciseType == ExerciseTypes.RECALL ||
        exercise.exerciseType == ExerciseTypes.PRODUCTION
    if (typed && content.feedback == Feedback.NONE) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = content.typedAnswer,
                onValueChange = viewModel::typeAnswer,
                label = { Text(stringResource(R.string.answer_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
            listOf("á", "é", "í", "ó", "ú", "ñ", "ü").forEach { char ->
                OutlinedButton(onClick = { viewModel.typeAnswer(content.typedAnswer + char) }) {
                    Text(char)
                }
            }
        }
    }

    when {
        exercise.exerciseType == ExerciseTypes.SPEAKING -> {
            Button(
                onClick = { viewModel.selfAssess(true) },
                modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
            ) { Text(stringResource(R.string.speak_done)) }
            OutlinedButton(
                onClick = { viewModel.selfAssess(false) },
                modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
            ) { Text(stringResource(R.string.speak_hard)) }
        }
        content.feedback == Feedback.NONE -> {
            Button(
                onClick = viewModel::check,
                modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
            ) {
                Text(
                    stringResource(
                        if (exercise.exerciseType == ExerciseTypes.INTRO) {
                            R.string.next
                        } else {
                            R.string.check_answer
                        },
                    ),
                )
            }
        }
        else -> {
            val correct = content.feedback == Feedback.CORRECT
            Text(
                stringResource(if (correct) R.string.correct else R.string.wrong),
                style = MaterialTheme.typography.titleMedium,
                color = if (correct) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
            if (!correct) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        exercise.expectedAnswer,
                        style = MaterialTheme.typography.titleLarge.copy(
                            textDirection = TextDirection.ContentOrLtr,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Text(exercise.explanationAr, style = MaterialTheme.typography.bodyLarge)
            if (!correct && !content.retried) {
                OutlinedButton(
                    onClick = viewModel::retry,
                    modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
                ) { Text(stringResource(R.string.retry_once)) }
            }
            Button(
                onClick = viewModel::next,
                modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
            ) { Text(stringResource(R.string.next)) }
        }
    }
}
