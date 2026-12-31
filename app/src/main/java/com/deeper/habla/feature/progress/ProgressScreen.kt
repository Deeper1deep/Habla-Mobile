package com.deeper.habla.feature.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.common.LearningState
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.designsystem.HablaSpacing

@Composable
fun ProgressScreen(repository: LearningRepository, onBack: () -> Unit) {
    val counts by repository.observeStateCounts()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val sessions by repository.observeCompletedSessions()
        .collectAsStateWithLifecycle(initialValue = 0)
    fun countOf(vararg states: LearningState): Int =
        counts.filter { c -> states.any { it.name == c.state } }.sumOf { it.count }
    Column(
        modifier = Modifier.fillMaxSize().padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        Text(stringResource(R.string.progress_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.progress_new, countOf(LearningState.NEW, LearningState.SEEN)))
        Text(
            stringResource(
                R.string.progress_learning,
                countOf(LearningState.LEARNING, LearningState.NEEDS_PRACTICE, LearningState.REVIEW),
            ),
        )
        Text(stringResource(R.string.progress_established, countOf(LearningState.ESTABLISHED)))
        Text(stringResource(R.string.progress_sessions, sessions))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
        ) { Text(stringResource(R.string.back)) }
    }
}
