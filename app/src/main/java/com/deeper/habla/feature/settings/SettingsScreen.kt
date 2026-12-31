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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.datastore.SettingsRepository
import com.deeper.habla.core.datastore.ThemeMode
import com.deeper.habla.core.designsystem.HablaCard
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.SecondaryButton
import kotlinx.coroutines.launch


@Composable
fun SettingsScreen(settings: SettingsRepository, onBack: () -> Unit) {
    val goalEnabled by settings.dailyGoalEnabled.collectAsStateWithLifecycle(initialValue = true)
    val themeMode by settings.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.daily_goal))
                Switch(
                    checked = goalEnabled,

                    onCheckedChange = { enabled ->
                        scope.launch { settings.setDailyGoalEnabled(enabled) }
                    },
                )
            }
        }

        HablaCard {
            Text(stringResource(R.string.about_accent), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.about_offline), style = MaterialTheme.typography.bodyLarge)
        }

        SecondaryButton(stringResource(R.string.back), onBack)
    }
}
