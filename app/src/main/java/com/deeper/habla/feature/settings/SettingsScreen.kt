package com.deeper.habla.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.R
import com.deeper.habla.core.datastore.SettingsRepository
import com.deeper.habla.core.designsystem.HablaSpacing
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: SettingsRepository, onBack: () -> Unit) {
    val goalEnabled by settings.dailyGoalEnabled.collectAsStateWithLifecycle(initialValue = true)
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.md),
    ) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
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
        Text(stringResource(R.string.about_accent), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.about_offline), style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(HablaSpacing.buttonHeight),
        ) { Text(stringResource(R.string.back)) }
    }
}
