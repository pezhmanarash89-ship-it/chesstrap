package com.example.ui.board

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object ChessSoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playMove(enabled: Boolean) {
        if (!enabled) return
        playPercussiveTone(freqHz = 240.0, durationMs = 45, amplitude = 0.25)
    }

    fun playCapture(enabled: Boolean) {
        if (!enabled) return
        playPercussiveTone(freqHz = 180.0, durationMs = 65, amplitude = 0.35)
    }

    fun playCheck(enabled: Boolean) {
        if (!enabled) return
        playPercussiveTone(freqHz = 520.0, durationMs = 110, amplitude = 0.30)
    }

    fun playError(enabled: Boolean) {
        if (!enabled) return
        playPercussiveTone(freqHz = 140.0, durationMs = 130, amplitude = 0.28)
    }

    fun playSuccess(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playSync(freqHz = 523.25, durationMs = 75, amplitude = 0.22)
            playSync(freqHz = 659.25, durationMs = 100, amplitude = 0.22)
        }
    }

    private fun playPercussiveTone(freqHz: Double, durationMs: Int, amplitude: Double) {
        scope.launch {
            playSync(freqHz, durationMs, amplitude)
        }
    }

    private fun playSync(freqHz: Double, durationMs: Int, amplitude: Double) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 35.0)
                val wave = sin(2.0 * PI * freqHz * t) * env * amplitude
                samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
            track.stop()
            track.release()
        }
    }
}
