package com.deeper.habla.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.BuildConfig
import com.deeper.habla.R
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.datastore.SettingsRepository
import com.deeper.habla.core.datastore.ThemeMode
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaWordmark
import com.deeper.habla.core.designsystem.ScreenTitle
import com.deeper.habla.core.designsystem.SecondaryButton
import com.deeper.habla.core.designsystem.SpanishText
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: SettingsRepository,
    repository: LearningRepository,
    onTestAudio: () -> Boolean,
) {
    val goalFlow = remember { settings.dailyGoalEnabled }
    val themeFlow = remember { settings.themeMode }
    val goalEnabled by goalFlow.collectAsStateWithLifecycle(initialValue = true)
    val themeMode by themeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val scope = rememberCoroutineScope()
    var showReset by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.reset_progress_confirm)) },
            text = { Text(stringResource(R.string.reset_progress_note)) },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    scope.launch {
                        repository.resetProgress(System.currentTimeMillis())
                        resetDone = true
                    }
                }) { Text(stringResource(R.string.reset_progress)) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        ScreenTitle(stringResource(R.string.settings))

        HablaCard {
            Text(stringResource(R.string.section_appearance), style = MaterialTheme.typography.titleSmall)
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                        selected = mode == themeMode,
                        role = Role.RadioButton,
                        onClick = { scope.launch { settings.setThemeMode(mode) } },
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
                ) {
                    RadioButton(selected = mode == themeMode, onClick = null)
                    Text(
                        stringResource(
                            when (mode) {
                                ThemeMode.SYSTEM -> R.string.theme_system
                                ThemeMode.LIGHT -> R.string.theme_light
                                ThemeMode.DARK -> R.string.theme_dark
                            },
                        ),
                    )
                }
            }
        }

        HablaCard {
            Text(stringResource(R.string.section_audio), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.audio_section_note), style = MaterialTheme.typography.bodyMedium)
            SecondaryButton(stringResource(R.string.audio_test), { onTestAudio() })
        }

        HablaCard {
            Text(stringResource(R.string.section_daily), style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                    value = goalEnabled,
                    role = Role.Switch,
                    onValueChange = { enabled ->
                        scope.launch { settings.setDailyGoalEnabled(enabled) }
                    },
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.daily_goal), Modifier.weight(1f))
                Switch(checked = goalEnabled, onCheckedChange = null)
            }
            SecondaryButton(stringResource(R.string.reset_progress), { showReset = true })
            if (resetDone) {
                Text(stringResource(R.string.reset_progress_done), style = MaterialTheme.typography.bodySmall)
            }
        }

        HablaCard {
            Text(stringResource(R.string.section_about), style = MaterialTheme.typography.titleSmall)
            HablaWordmark()
            SpanishText(stringResource(R.string.tagline), Modifier.fillMaxWidth())
            Text(stringResource(R.string.about_accent), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.about_offline), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
