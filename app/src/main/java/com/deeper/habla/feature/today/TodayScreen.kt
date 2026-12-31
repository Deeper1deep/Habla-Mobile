package com.deeper.habla.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.designsystem.HablaSpacing

@Composable
fun TodayRoute(
    viewModel: TodayViewModel,
    onStartSession: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TodayScreen(state, viewModel::load, onStartSession, onOpenProgress, onOpenSettings)
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    onRetryLoad: () -> Unit,
    onStartSession: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        Text(stringResource(R.string.today_title), style = MaterialTheme.typography.headlineMedium)
        when (val content = state.content) {
            TodayContent.Loading -> {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading))
            }
            TodayContent.Failed -> {
                Text(stringResource(R.string.error_load))
                Button(onClick = onRetryLoad) { Text(stringResource(R.string.retry)) }
            }
            is TodayContent.Ready -> {
                val summary = content.summary
                val lesson = summary.lesson
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(HablaSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                    ) {
                        if (lesson != null) {
                            Text(
                                stringResource(
                                    R.string.today_level,
                                    lesson.level, lesson.unitIndex, lesson.lessonIndex,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(R.string.today_lesson, lesson.titleAr),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(lesson.objectiveAr, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                stringResource(R.string.today_duration, lesson.estimatedMinutes),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        } else {
                            Text(
                                stringResource(R.string.all_lessons_done),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                        Text(
                            if (summary.dueCount > 0) {
                                stringResource(R.string.today_due, summary.dueCount)
                            } else {
                                stringResource(R.string.today_due_none)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (summary.dueCount > 12) {
                            Text(
                                stringResource(R.string.today_backlog),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                if (lesson != null) {
                    Button(
                        onClick = { onStartSession(lesson.id) },
                        modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
                    ) {
                        Text(
                            stringResource(
                                if (summary.unfinishedSession) {
                                    R.string.resume_session
                                } else {
                                    R.string.start_session
                                },
                            ),
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenProgress,
                    modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
                ) { Text(stringResource(R.string.progress_title)) }
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
                ) { Text(stringResource(R.string.settings)) }
            }
        }
    }
}
