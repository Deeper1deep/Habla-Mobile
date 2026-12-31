package com.deeper.habla.core.audio

import android.content.Context
import android.media.MediaPlayer
import com.deeper.habla.R

/**
 * Plays bundled lesson audio. In this milestone every asset resolves to a
 * neutral placeholder tone; real recordings (calm male voice, Latin
 * American Spanish, human-reviewed) replace the files in a later milestone
 * without changing this layer.
 */
class AudioPlayer(private val context: Context) {
    private var player: MediaPlayer? = null

    fun playPlaceholder() {
        stop()
        player = MediaPlayer.create(context, R.raw.audio_placeholder)?.apply {
            setOnCompletionListener { stop() }
            start()
        }
    }

    fun stop() {
        player?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        player = null
    }
}
