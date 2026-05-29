package com.aistudio.sanctuary.lkmzpq.audio

import android.content.Context
import android.media.MediaPlayer
import android.util.Log

/**
 * Manages playback of looping ambient audio tracks.
 * Gracefully handles missing raw resources (no crash if file absent).
 */
class AmbientAudioManager(private val context: Context) {

    private var currentPlayer: MediaPlayer? = null
    private var currentTrack: AmbientTrack = AmbientTrack.NONE

    fun playTrack(track: AmbientTrack) {
        // No-op if already playing the same track
        if (track == currentTrack && currentPlayer?.isPlaying == true) return

        stopCurrent()
        currentTrack = track

        if (track == AmbientTrack.NONE) return

        try {
            val rawResName = track.name.lowercase()
            val resId = context.resources.getIdentifier(rawResName, "raw", context.packageName)
            if (resId != 0) {
                val player = MediaPlayer.create(context, resId)
                player?.apply {
                    isLooping = true
                    setVolume(0.6f, 0.6f)
                    start()
                }
                currentPlayer = player
            } else {
                Log.d("AmbientAudioManager", "No audio file found for track: ${track.name}. Skipping playback.")
            }
        } catch (e: Exception) {
            Log.e("AmbientAudioManager", "Error playing ambient track '${track.name}': ${e.message}")
        }
    }

    fun setVolume(volume: Float) {
        currentPlayer?.setVolume(volume, volume)
    }

    fun stopCurrent() {
        try {
            currentPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("AmbientAudioManager", "Error stopping current track: ${e.message}")
        }
        currentPlayer = null
    }

    fun release() {
        stopCurrent()
    }
}
