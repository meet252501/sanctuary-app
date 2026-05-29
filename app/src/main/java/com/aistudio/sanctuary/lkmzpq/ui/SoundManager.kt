package com.aistudio.sanctuary.lkmzpq.ui

import android.content.Context
import android.media.MediaPlayer
import android.util.Log

class SoundManager(private val context: Context) {
    private val mediaPlayers = mutableMapOf<String, MediaPlayer>()

    fun toggleSound(soundId: String, play: Boolean) {
        if (play) {
            if (!mediaPlayers.containsKey(soundId)) {
                try {
                    val resId = context.resources.getIdentifier(soundId, "raw", context.packageName)
                    if (resId != 0) {
                        val player = MediaPlayer.create(context, resId)
                        player.isLooping = true
                        player.start()
                        mediaPlayers[soundId] = player
                    } else {
                        Log.d("SoundManager", "Audio resource for $soundId not found. Simulating playback.")
                        // We put a dummy so we know it's "playing" in our dummy mode
                        mediaPlayers[soundId] = MediaPlayer()
                    }
                } catch (e: Exception) {
                    Log.e("SoundManager", "Error playing sound: ${e.message}")
                }
            } else {
                mediaPlayers[soundId]?.start()
            }
        } else {
            mediaPlayers[soundId]?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
        }
    }

    fun setVolume(soundId: String, volume: Float) {
        mediaPlayers[soundId]?.setVolume(volume, volume)
    }

    fun stopAllSounds() {
        mediaPlayers.values.forEach {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayers.clear()
    }

    fun release() {
        stopAllSounds()
    }
}
