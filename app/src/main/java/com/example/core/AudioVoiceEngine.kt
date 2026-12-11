package com.example.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.sqrt

/**
 * Real Android audio engine for live voice room mic amplitude monitoring
 * and profile voice bio recording/playback.
 */
class AudioVoiceEngine(private val context: Context) {

    private val _micAmplitude = MutableStateFlow(0f)
    val micAmplitude: StateFlow<Float> = _micAmplitude.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isRecordingBio = MutableStateFlow(false)
    val isRecordingBio: StateFlow<Boolean> = _isRecordingBio.asStateFlow()

    private val _isPlayingBio = MutableStateFlow(false)
    val isPlayingBio: StateFlow<Boolean> = _isPlayingBio.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var micMonitorJob: Job? = null
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var bioRecordStartMs: Long = 0L

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startMicMonitoring(scope: CoroutineScope) {
        if (!hasRecordPermission() || micMonitorJob?.isActive == true) return
        micMonitorJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return@launch
            try {
                val recorder = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    recorder.release()
                    return@launch
                }
                audioRecord = recorder
                recorder.startRecording()
                val buffer = ShortArray(minBuf / 2)
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            sum += buffer[i] * buffer[i].toDouble()
                        }
                        val rms = sqrt(sum / read).toFloat()
                        val normalized = (rms / 6000f).coerceIn(0f, 1f)
                        _micAmplitude.value = normalized
                        _isSpeaking.value = normalized > 0.08f
                    }
                    delay(80)
                }
            } catch (se: SecurityException) {
                Log.w("AudioVoiceEngine", "Mic permission revoked", se)
            } catch (e: Exception) {
                Log.w("AudioVoiceEngine", "Mic monitor stopped: ${e.message}")
            } finally {
                stopMicInternal()
            }
        }
    }

    fun stopMicMonitoring() {
        micMonitorJob?.cancel()
        micMonitorJob = null
        stopMicInternal()
        _micAmplitude.value = 0f
        _isSpeaking.value = false
    }

    private fun stopMicInternal() {
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null
    }

    fun voiceBioFile(uid: String): File = File(context.filesDir, "voice_bio_$uid.m4a")

    fun startVoiceBioRecording(uid: String): Boolean {
        if (!hasRecordPermission()) return false
        stopVoiceBioPlayback()
        return try {
            val outFile = voiceBioFile(uid)
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioSamplingRate(16000)
            recorder.setOutputFile(outFile.absolutePath)
            recorder.prepare()
            recorder.start()
            mediaRecorder = recorder
            bioRecordStartMs = System.currentTimeMillis()
            _isRecordingBio.value = true
            true
        } catch (e: Exception) {
            Log.e("AudioVoiceEngine", "Voice bio record failed", e)
            _isRecordingBio.value = false
            false
        }
    }

    fun stopVoiceBioRecording(): Int {
        val elapsedSec = (((System.currentTimeMillis() - bioRecordStartMs) / 1000L).toInt()).coerceIn(1, 60)
        try {
            mediaRecorder?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        _isRecordingBio.value = false
        return elapsedSec
    }

    fun toggleVoiceBioPlayback(uid: String) {
        if (_isPlayingBio.value) {
            stopVoiceBioPlayback()
            return
        }
        val file = voiceBioFile(uid)
        if (!file.exists()) return
        try {
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    stopVoiceBioPlayback()
                }
                start()
            }
            mediaPlayer = player
            _isPlayingBio.value = true
        } catch (e: Exception) {
            Log.e("AudioVoiceEngine", "Playback failed", e)
            stopVoiceBioPlayback()
        }
    }

    fun stopVoiceBioPlayback() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _isPlayingBio.value = false
    }

    fun release() {
        stopMicMonitoring()
        stopVoiceBioPlayback()
        if (_isRecordingBio.value) stopVoiceBioRecording()
    }
}
