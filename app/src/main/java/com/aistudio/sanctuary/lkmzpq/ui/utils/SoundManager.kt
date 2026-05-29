package com.aistudio.sanctuary.lkmzpq.ui.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log

class SoundManager(private val context: Context) {
    private var soundPool: SoundPool
    private var chimeId: Int = 0
    private var bellId: Int = 0

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()

        // Use dynamic lookup so missing files don't cause build failures
        chimeId = loadSound("chime_soft")
        bellId = loadSound("bell_deep")
    }

    private fun loadSound(rawName: String): Int {
        return try {
            val resId = context.resources.getIdentifier(rawName, "raw", context.packageName)
            if (resId != 0) soundPool.load(context, resId, 1) else 0
        } catch (e: Exception) {
            Log.d("SoundManager", "Sound '$rawName' not found, disabled.")
            0
        }
    }

    fun playChime() {
        if (chimeId != 0) {
            soundPool.play(chimeId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playBell() {
        if (bellId != 0) {
            soundPool.play(bellId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun release() {
        soundPool.release()
    }
}
