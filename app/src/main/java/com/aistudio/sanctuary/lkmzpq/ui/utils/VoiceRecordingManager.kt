package com.aistudio.sanctuary.lkmzpq.ui.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log

/**
 * Manages voice recording and playback for journal entries.
 */
class VoiceRecordingManager(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    fun startRecording(outputPath: String) {
        try {
            stopRecording()
            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputPath)
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.e("VoiceRecordingManager", "Error starting recording: ${e.message}")
            recorder = null
        }
    }

    fun stopRecording() {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("VoiceRecordingManager", "Error stopping recording: ${e.message}")
        }
        recorder = null
    }

    fun playRecording(path: String, onComplete: () -> Unit) {
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                setOnCompletionListener { onComplete() }
                start()
            }
        } catch (e: Exception) {
            Log.e("VoiceRecordingManager", "Error playing recording: ${e.message}")
            onComplete()
        }
    }

    fun stopPlayback() {
        try {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("VoiceRecordingManager", "Error stopping playback: ${e.message}")
        }
        player = null
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
