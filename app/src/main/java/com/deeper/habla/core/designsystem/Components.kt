package com.deeper.habla.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import android.provider.Settings
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deeper.habla.R
import kotlinx.coroutines.delay

private val ButtonShape = RoundedCornerShape(16.dp)

@Composable
fun HablaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(HablaSpacing.cardRadius),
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
        shape = ButtonShape,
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
        shape = ButtonShape,
        modifier = modifier.fillMaxWidth().heightIn(min = HablaSpacing.buttonHeight),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
}

@Composable
fun HablaProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(300), label = "progress")
    LinearProgressIndicator(
        progress = { animated },
        modifier = modifier.fillMaxWidth().height(8.dp),
        color = MaterialTheme.colorScheme.primary,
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
            modifier = Modifier.padding(horizontal = 56.dp).semantics { heading() },
        )
    }
}

/** Round play button with a short ripple ring while the clip sounds. */
@Composable
fun AudioButton(onPlay: () -> Boolean, modifier: Modifier = Modifier, size: Dp = 80.dp) {
    val context = LocalContext.current
    // Compose scales its own animations with the system setting; the pulse below is a
    // plain delay, so the animator scale has to be read by hand to honour reduced motion.
    val reduceMotion = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    var playing by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var ringOn by remember { mutableStateOf(false) }
    LaunchedEffect(playing, reduceMotion) {
        if (playing > 0 && !reduceMotion) {
            ringOn = true
            delay(450)
            ringOn = false
        }
    }
    val ring by animateFloatAsState(if (ringOn) 1f else 0f, tween(200), label = "ring")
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
fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun LevelBadge(level: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            level,
            style = SpanishType.vocabulary,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

