package com.deeper.habla.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import java.io.File
import java.util.zip.ZipInputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Plays the bundled lesson recordings. Clips ship inside assets/audio-<level>.zip,
 * laid out as <level>/<clip id>.ogg. assets/audio_index.tsv maps every clip id to
 * its archive and entry, so the index is a small text file rather than a scan of
 * every archive. Each clip is extracted into the app cache the first time it is
 * played. Nothing is fetched at runtime and no network permission is involved.
 */
class AudioPlayer(private val context: Context) {
    private data class Entry(val archive: String, val entry: String)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var player: MediaPlayer? = null
    private var playJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null
    private val audioManager = context.getSystemService(AudioManager::class.java)

    private val attributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val entryById: Map<String, Entry> by lazy { readIndex() }

    /**
     * Starts a clip. Returns false immediately only when no recording exists for
     * the id; extraction and playback then happen off the main thread.
     */
    fun play(contentId: String): Boolean {
        val entry = entryById[contentId] ?: return false
        stop()
        playJob = scope.launch {
            val file = File(context.cacheDir, "audio/$contentId.ogg")
            val ready = withContext(Dispatchers.IO) {
                runCatching {
                    if (!file.exists()) extract(entry.archive, entry.entry, file)
                    true
                }.getOrDefault(false)
            }
            if (!ready || !isActive) return@launch
            startPlayback(file)
        }
        return true
    }

    /** True when a real bundled recording exists for this clip id. */
    fun hasRecording(contentId: String): Boolean = entryById.containsKey(contentId)

    fun stop() {
        playJob?.cancel()
        playJob = null
        player?.let { releasePlayer(it) }
        player = null
        abandonFocus()
    }

    private fun startPlayback(file: File) {
        val mediaPlayer = MediaPlayer()
        player = mediaPlayer
        runCatching {
            mediaPlayer.setAudioAttributes(attributes)
            mediaPlayer.setDataSource(file.absolutePath)
            mediaPlayer.setOnPreparedListener { mp ->
                if (player !== mp) return@setOnPreparedListener
                if (requestFocus()) {
                    mp.start()
                } else {
                    player = null
                    releasePlayer(mp)
                }
            }
            mediaPlayer.setOnCompletionListener { mp ->
                if (player === mp) player = null
                releasePlayer(mp)
                abandonFocus()
            }
            mediaPlayer.setOnErrorListener { mp, _, _ ->
                if (player === mp) player = null
                releasePlayer(mp)
                abandonFocus()
                true
            }
            mediaPlayer.prepareAsync()
        }.onFailure {
            if (player === mediaPlayer) player = null
            releasePlayer(mediaPlayer)
            abandonFocus()
        }
    }

    private fun releasePlayer(mp: MediaPlayer) {
        runCatching {
            if (mp.isPlaying) mp.stop()
        }
        runCatching { mp.reset() }
        runCatching { mp.release() }
    }

    private fun requestFocus(): Boolean {
        val manager = audioManager ?: return true
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                ) {
                    stop()
                }
            }
            .build()
        focusRequest = request
        return manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun abandonFocus() {
        val request = focusRequest ?: return
        focusRequest = null
        audioManager?.abandonAudioFocusRequest(request)
    }

    private fun extract(archive: String, entryName: String, dest: File) {
        dest.parentFile?.mkdirs()
        val temp = File(dest.parentFile, dest.name + ".part")
        context.assets.open(archive).use { raw ->
            ZipInputStream(raw).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == entryName) {
                        temp.outputStream().use { out -> zip.copyTo(out) }
                        if (dest.exists()) dest.delete()
                        check(temp.renameTo(dest)) { "could not cache clip: $entryName" }
                        return
                    }
                    entry = zip.nextEntry
                }
            }
        }
        temp.delete()
        error("clip not bundled: $entryName")
    }

    private fun readIndex(): Map<String, Entry> {
        val map = HashMap<String, Entry>()
        runCatching {
            context.assets.open(INDEX_FILE).bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val parts = line.split('\t')
                    if (parts.size == 3 && parts[0].isNotBlank()) {
                        map[parts[0]] = Entry(parts[1], parts[2])
                    }
                }
            }
        }
        return map
    }

    private companion object {
        const val INDEX_FILE = "audio_index.tsv"
    }
}
