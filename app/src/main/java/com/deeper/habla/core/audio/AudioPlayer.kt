package com.deeper.habla.core.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Plays bundled lesson audio. In this milestone every asset resolves to a
 * neutral placeholder tone generated on-device (no audio file ships, so
 * nothing can be mistaken for a real recording); real recordings (calm
 * male voice, Latin American Spanish, human-reviewed) replace this in a
 * later milestone without changing callers.
 */
class AudioPlayer(@Suppress("UNUSED_PARAMETER") context: Context) {
    private var tone: ToneGenerator? = null

    fun playPlaceholder() {
        stop()
        tone = ToneGenerator(AudioManager.STREAM_MUSIC, 60).apply {
            startTone(ToneGenerator.TONE_PROP_BEEP, 400)
        }
    }

    fun stop() {
        tone?.release()
        tone = null
    }
}
