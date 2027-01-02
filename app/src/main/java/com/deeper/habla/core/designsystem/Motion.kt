package com.deeper.habla.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Honours Android's accessibility "Remove animations" setting
 * (animator + transition duration scale = 0). Motion stays fast and purposeful
 * for everyone else, and becomes instant when the user asks for less motion.
 */
@Composable
fun rememberHablaMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val resolver = context.contentResolver
        val animator = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val transition = Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f)
        animator > 0f && transition > 0f
    }
}

object HablaMotion {
    private const val Short = 150
    private const val Medium = 220
    private const val Long = 300

    fun <T> short(enabled: Boolean): FiniteAnimationSpec<T> =
        tween(if (enabled) Short else 0)

    fun <T> medium(enabled: Boolean): FiniteAnimationSpec<T> =
        tween(if (enabled) Medium else 0)

    fun <T> progress(enabled: Boolean): FiniteAnimationSpec<T> =
        tween(if (enabled) Long else 0)
}
