package com.jcu.vocabuddy.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.IOException

/**
 * Thin wrapper around [MediaPlayer] for playing short pronunciation clips from a remote URL.
 * Scoped to a single screen's lifecycle (create via `remember`, release in `DisposableEffect`)
 * rather than app-wide, since it holds a native playback resource.
 */
class AudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun play(url: String, onError: (String) -> Unit = {}) {
        release()
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { it.release() }
                setOnErrorListener { _, _, _ ->
                    onError("Couldn't play pronunciation audio")
                    true
                }
                prepareAsync()
            }
        } catch (e: IOException) {
            onError(e.message ?: "Couldn't play pronunciation audio")
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
