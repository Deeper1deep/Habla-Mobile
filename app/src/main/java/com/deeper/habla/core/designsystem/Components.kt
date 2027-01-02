package com.deeper.habla.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deeper.habla.R
import com.deeper.habla.core.common.DayActivity
import kotlinx.coroutines.delay
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

@Composable
fun HablaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(HablaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
            content = content,
        )
    }
}

/** Section heading inside a card, with an optional leading brand icon. */
@Composable
fun SectionHeader(
    text: String,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
fun HablaDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** heightIn, not height: large font scales must grow the button, not clip the label. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = HablaTheme.colors.disabledContainer,
            disabledContentColor = HablaTheme.colors.disabledContent,
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = HablaSpacing.buttonHeight),
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp))
            Spacer(Modifier.width(HablaSpacing.sm))
        }
        Text(text, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().heightIn(min = HablaSpacing.buttonHeight),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
}

@Composable
fun HablaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val motion = rememberHablaMotionEnabled()
    val animated by animateFloatAsState(
        progress.coerceIn(0f, 1f),
        HablaMotion.progress(motion),
        label = "progress",
    )
    LinearProgressIndicator(
        progress = { animated },
        modifier = modifier.fillMaxWidth().height(8.dp),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

/** Spanish content: Inter, left-to-right even inside the RTL shell. */
@Composable
fun SpanishText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = SpanishType.body,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign? = null,
) {
    Text(text = text, modifier = modifier, style = style, color = color, textAlign = textAlign)
}

@Composable
fun HablaWordmark(modifier: Modifier = Modifier, height: Dp = 40.dp) {
    Image(
        painter = painterResource(
            if (HablaTheme.colors.isDark) R.drawable.logo_horizontal_dark else R.drawable.logo_horizontal_light,
        ),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier.height(height),
    )
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun BackTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(
                painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.back),
                // The drawn arrow points left; in RTL "back" points right.
                modifier = Modifier.graphicsLayer { scaleX = -1f },
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 64.dp).semantics { heading() },
        )
    }
}

/** Round play button with a short ripple ring while the clip sounds. */
@Composable
fun AudioButton(onPlay: () -> Boolean, modifier: Modifier = Modifier, size: Dp = 80.dp) {
    var playing by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var ringOn by remember { mutableStateOf(false) }
    val motion = rememberHablaMotionEnabled()
    LaunchedEffect(playing) {
        if (playing > 0) {
            ringOn = true
            delay(450)
            ringOn = false
        }
    }
    val ring by animateFloatAsState(if (ringOn) 1f else 0f, HablaMotion.short(motion), label = "ring")
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size + 24.dp)) {
            Box(
                Modifier.size(size + 24.dp).graphicsLayer {
                    alpha = ring
                    scaleX = 0.8f + 0.2f * ring
                    scaleY = 0.8f + 0.2f * ring
                },
            ) {
                Surface(Modifier.size(size + 24.dp), CircleShape, MaterialTheme.colorScheme.primaryContainer) {}
            }
            Surface(
                onClick = {
                    failed = !onPlay()
                    playing++
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.ic_speaker),
                        contentDescription = stringResource(R.string.play_audio),
                        modifier = Modifier.size(size * 0.45f),
                    )
                }
            }
        }
        if (failed) {
            Text(
                stringResource(R.string.audio_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/** A labelled number, used by summaries and the progress dashboard. */
@Composable
fun StatRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HablaSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(value, style = TabularStyle, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun LevelBadge(level: String) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            level,
            style = SpanishType.vocabulary,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

/** Compact status label: colour plus text, never colour alone. */
@Composable
fun StatusPill(label: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = HablaSpacing.sm, vertical = HablaSpacing.xs),
        )
    }
}

/** Shared weekly activity bars, used by Today and the Progress dashboard. */
@Composable
fun WeeklyActivityChart(week: List<DayActivity>, modifier: Modifier = Modifier) {
    val total = week.sumOf { it.sessions }
    val max = week.maxOfOrNull { it.sessions }?.coerceAtLeast(1) ?: 1
    val arabic = Locale("ar", "EG")
    val motion = rememberHablaMotionEnabled()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(HablaSpacing.md)) {
        Text(
            stringResource(if (total == 0) R.string.week_empty else R.string.week_sessions, total.toString()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(HablaSpacing.xs)) {
            week.forEach { day ->
                val name = day.date.dayOfWeek.getDisplayName(JavaTextStyle.FULL, arabic)
                val spoken = stringResource(R.string.day_sessions, name, day.sessions.toString())
                val fraction by animateFloatAsState(
                    day.sessions.toFloat() / max,
                    HablaMotion.progress(motion),
                    label = "week-day",
                )
                Column(
                    Modifier.weight(1f).clearAndSetSemantics { contentDescription = spoken },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.height(64.dp), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier.width(16.dp)
                                .heightIn(min = 4.dp)
                                .height(64.dp * fraction)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(
                                    if (day.sessions > 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                ),
                        )
                    }
                    Text(
                        // Egyptian short names: initials alone would repeat.
                        stringArrayResource(R.array.weekdays_short)[day.date.dayOfWeek.value - 1],
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
