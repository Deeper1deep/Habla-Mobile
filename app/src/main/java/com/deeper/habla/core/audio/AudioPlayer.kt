package com.deeper.habla.core.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Plays the bundled lesson audio. Clips ship inside a single archive,
 * assets/audio.zip, laid out as <level>/<content id>.ogg, and each clip is
 * extracted into the app cache the first time it is played. Nothing is fetched
 * at runtime and no network permission is involved.
 *
 * When a clip is not in the archive yet, the player falls back to the neutral
 * tone so a missing recording is audible as missing rather than silent.
 */
class AudioPlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var tone: ToneGenerator? = null

    /** Cache of archive entry name by content id, built once from the zip index. */
    private val entryById: Map<String, String> by lazy { readIndex() }

    /** Plays the recording for a content item, e.g. "b1-u1-l1-ayer". */
    fun play(contentId: String): Boolean {
        stop()
        val entry = entryById[contentId] ?: return playPlaceholder()
        val file = File(context.cacheDir, "audio/$contentId.ogg")
        return runCatching {
            if (!file.exists()) extract(entry, file)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(file.absolutePath)
                prepare()
                start()
            }
        }.isSuccess
    }

    /** True when a real recording exists for this item. */
    fun hasRecording(contentId: String): Boolean = entryById.containsKey(contentId)

    /** Neutral tone, used while a recording is still missing. */
    fun playPlaceholder(): Boolean {
        stop()
        return runCatching {
            tone = ToneGenerator(AudioManager.STREAM_MUSIC, 60).apply {
                startTone(ToneGenerator.TONE_PROP_BEEP, 400)
            }
        }.isSuccess
    }

    fun stop() {
        player?.let { p ->
            runCatching {
                if (p.isPlaying) p.stop()
                p.release()
            }
        }
        player = null
        tone?.release()
        tone = null
    }

    private fun extract(entryName: String, dest: File) {
        dest.parentFile?.mkdirs()
        context.assets.open(ARCHIVE).use { raw ->
            ZipInputStream(raw).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == entryName) {
                        dest.outputStream().use { out -> zip.copyTo(out) }
                        return
                    }
                    entry = zip.nextEntry
                }
            }
        }
        error("clip not bundled: $entryName")
    }

    private fun readIndex(): Map<String, String> {
        val map = HashMap<String, String>()
        runCatching {
            context.assets.open(ARCHIVE).use { raw ->
                ZipInputStream(raw).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (name.endsWith(".ogg")) {
                            val id = name.substringAfterLast('/').removeSuffix(".ogg")
                            map[id] = name
                        }
                        entry = zip.nextEntry
                    }
                }
            }
        }
        return map
    }

    private companion object {
        const val ARCHIVE = "audio.zip"
    }
}
