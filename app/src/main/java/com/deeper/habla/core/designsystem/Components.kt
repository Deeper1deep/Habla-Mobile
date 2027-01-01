package com.deeper.habla.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.deeper.habla.R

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
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = HablaTheme.colors.disabledContainer,
            disabledContentColor = HablaTheme.colors.disabledContent,
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = HablaSpacing.buttonHeight),

    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        modifier = modifier.fillMaxWidth().heightIn(min = HablaSpacing.buttonHeight),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun HablaProgressBar(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressIndicator(

        progress = { progress.coerceIn(0f, 1f) },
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
) {
    Text(text = text, modifier = modifier, style = style, color = color)
}

@Composable
fun HablaWordmark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(
            if (HablaTheme.colors.isDark) R.drawable.logo_horizontal_dark else R.drawable.logo_horizontal_light,
        ),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier.height(40.dp),
    )
}
