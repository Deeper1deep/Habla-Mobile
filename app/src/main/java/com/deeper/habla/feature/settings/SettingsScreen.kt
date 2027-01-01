package com.deeper.habla.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeper.habla.BuildConfig
import com.deeper.habla.R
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
fun SettingsScreen(settings: SettingsRepository, onTestAudio: () -> Boolean) {
    val goalFlow = remember { settings.dailyGoalEnabled }
    val themeFlow = remember { settings.themeMode }
    val goalEnabled by goalFlow.collectAsStateWithLifecycle(initialValue = true)
    val themeMode by themeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(HablaSpacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.lg),
    ) {
        ScreenTitle(stringResource(R.string.settings))

        SettingsSection(stringResource(R.string.section_appearance)) {
            HablaCard {
                ThemeMode.entries.forEach { mode ->
                    ThemeOption(
                        label = stringResource(
                            when (mode) {
                                ThemeMode.SYSTEM -> R.string.theme_system
                                ThemeMode.LIGHT -> R.string.theme_light
                                ThemeMode.DARK -> R.string.theme_dark
                            },
                        ),
                        selected = mode == themeMode,
                        onClick = { scope.launch { settings.setThemeMode(mode) } },
                    )
                }
            }
        }

        SettingsSection(stringResource(R.string.section_audio)) {
            HablaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_speaker),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        stringResource(R.string.audio_placeholder_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f).padding(start = HablaSpacing.md),
                    )
                }
                SecondaryButton(stringResource(R.string.audio_test), { onTestAudio() })
            }
        }

        SettingsSection(stringResource(R.string.section_daily)) {
            HablaCard {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = HablaSpacing.optionMinHeight)
                        .clip(RoundedCornerShape(HablaSpacing.optionRadius))
                        .toggleable(
                            value = goalEnabled,
                            role = Role.Switch,
                            onValueChange = { enabled ->
                                scope.launch { settings.setDailyGoalEnabled(enabled) }
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HablaSpacing.md),
                ) {
                    Text(
                        stringResource(R.string.daily_goal),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = goalEnabled, onCheckedChange = null)
                }
            }
        }

        SettingsSection(stringResource(R.string.section_about)) {
            HablaCard {
                HablaWordmark(Modifier.align(Alignment.CenterHorizontally))
                SpanishText(
                    stringResource(R.string.tagline),
                    Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Text(
                    stringResource(R.string.about_accent),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.about_offline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Section label above its card, so cards stay free of repeated headings. */
@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

/** One theme choice: the selected row carries the mint container and a check. */
@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = HablaSpacing.optionMinHeight)
            .clip(RoundedCornerShape(HablaSpacing.optionRadius))
            .background(if (selected) colors.primaryContainer else colors.surface)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = HablaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

