package com.example.ui.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.sin

object RetroSound {
    private var soundEnabled: Boolean = true
    private var activeSoundStyle: String = "classic" // "classic", "laser", "chime", "blip", "muted"

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    fun isSoundEnabled(): Boolean = soundEnabled

    fun setSoundStyle(style: String) {
        activeSoundStyle = style.lowercase()
    }

    fun getSoundStyle(): String = activeSoundStyle

    fun playClick() {
        if (!soundEnabled || activeSoundStyle == "muted") return

        val styleToPlay = activeSoundStyle
        Thread {
            try {
                val sampleRate = 8000
                val durationMs: Int
                val generatedSnd: ByteArray

                when (styleToPlay) {
                    "laser" -> {
                        // 8-bit laser frequency sweep
                        durationMs = 90
                        val numSamples = durationMs * sampleRate / 1000
                        generatedSnd = ByteArray(2 * numSamples)
                        var phase = 0.0
                        for (i in 0 until numSamples) {
                            val progress = i.toDouble() / numSamples
                            val freq = 2200.0 - (progress * 1700.0)
                            phase += (2.0 * Math.PI * freq) / sampleRate
                            val value = if (sin(phase) >= 0.0) 0.3 else -0.3
                            val valSigned = (value * 32767.0).toInt()
                            generatedSnd[2 * i] = (valSigned and 0x00ff).toByte()
                            generatedSnd[2 * i + 1] = ((valSigned and 0xff00) ushr 8).toByte()
                        }
                    }
                    "chime" -> {
                        // High pitch sound chord (chime coin)
                        durationMs = 110
                        val numSamples = durationMs * sampleRate / 1000
                        generatedSnd = ByteArray(2 * numSamples)
                        for (i in 0 until numSamples) {
                            val freq = if (i < numSamples / 3) 987.0 else 1318.0
                            val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                            val value = if (sin(angle) >= 0.0) 0.25 else -0.25
                            val valSigned = (value * 32767.0).toInt()
                            generatedSnd[2 * i] = (valSigned and 0x00ff).toByte()
                            generatedSnd[2 * i + 1] = ((valSigned and 0xff00) ushr 8).toByte()
                        }
                    }
                    "blip" -> {
                        // Very fast high-to-low blip (plink)
                        durationMs = 35
                        val numSamples = durationMs * sampleRate / 1000
                        generatedSnd = ByteArray(2 * numSamples)
                        for (i in 0 until numSamples) {
                            val freq = if (i < numSamples / 2) 1600.0 else 750.0
                            val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                            val value = if (sin(angle) >= 0.0) 0.35 else -0.35
                            val valSigned = (value * 32767.0).toInt()
                            generatedSnd[2 * i] = (valSigned and 0x00ff).toByte()
                            generatedSnd[2 * i + 1] = ((valSigned and 0xff00) ushr 8).toByte()
                        }
                    }
                    else -> {
                        // Classic original retro clock wave
                        durationMs = 25
                        val numSamples = durationMs * sampleRate / 1000
                        generatedSnd = ByteArray(2 * numSamples)
                        val frequency = 1200.0
                        for (i in 0 until numSamples) {
                            val angle = 2.0 * Math.PI * i / (sampleRate / frequency)
                            val value = if (sin(angle) >= 0.0) 0.4 else -0.4
                            val valSigned = (value * 32767.0).toInt()
                            generatedSnd[2 * i] = (valSigned and 0x00ff).toByte()
                            generatedSnd[2 * i + 1] = ((valSigned and 0xff00) ushr 8).toByte()
                        }
                    }
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(generatedSnd.size)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(generatedSnd, 0, generatedSnd.size)
                audioTrack.play()
                Thread.sleep(durationMs.toLong() + 5)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    fun playSuccess() {
        if (!soundEnabled || activeSoundStyle == "muted") return

        Thread {
            try {
                val sampleRate = 8000
                val durationMs = 140
                val numSamples = durationMs * sampleRate / 1000
                val generatedSnd = ByteArray(2 * numSamples)

                for (i in 0 until numSamples) {
                    val freq = if (i < numSamples / 2) 1100.0 else 1650.0
                    val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                    val value = if (sin(angle) >= 0.0) 0.3 else -0.3
                    val valSigned = (value * 32767.0).toInt()
                    generatedSnd[2 * i] = (valSigned and 0x00ff).toByte()
                    generatedSnd[2 * i + 1] = ((valSigned and 0xff00) ushr 8).toByte()
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(generatedSnd.size)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(generatedSnd, 0, generatedSnd.size)
                audioTrack.play()
                Thread.sleep(durationMs.toLong() + 10)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}
