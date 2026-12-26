package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural sound synthesizer producing crisp, warm wooden
 * tabletop sound effects and celebratory chimes with zero bundled audio files.
 */
class SoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playTap() {
        if (!soundEnabled) return
        playBuffer(generateWoodClick(freq = 640.0, durationMs = 38, volume = 0.28))
    }

    fun playDiceRattle() {
        if (hapticsEnabled) vibrate(16, 80)
        if (!soundEnabled) return
        val totalSamples = (sampleRate * 0.42).toInt()
        val buf = ShortArray(totalSamples)
        val rng = Random(System.nanoTime())
        val hits = intArrayOf(0, 52, 110, 178, 250, 325)
        for (hitMs in hits) {
            val start = (sampleRate * hitMs) / 1000
            val baseFreq = 520.0 + rng.nextDouble() * 340.0
            val clickLen = (sampleRate * 0.036).toInt()
            for (i in 0 until clickLen) {
                val idx = start + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 95.0)
                val tone = sin(2.0 * PI * baseFreq * t) * 0.6 +
                    (rng.nextDouble() * 2.0 - 1.0) * 0.35
                val mixed = buf[idx] + (tone * env * 0.30 * Short.MAX_VALUE).toInt()
                buf[idx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        playBuffer(buf)
    }

    fun playDiceLand(value: Int) {
        if (hapticsEnabled) vibrate(if (value == 6) 35 else 22, if (value == 6) 150 else 100)
        if (!soundEnabled) return
        val body = generateWoodClick(freq = 320.0 + value * 18.0, durationMs = 70, volume = 0.42)
        if (value == 6) {
            val sparkle = generateChord(
                freqs = doubleArrayOf(587.33, 880.0),
                durationMs = 220,
                staggerMs = 60,
                volume = 0.28,
            )
            playBuffer(overlay(body, sparkle, offsetMs = 35))
        } else {
            playBuffer(body)
        }
    }

    fun playTokenStep(stepIndex: Int) {
        if (!soundEnabled) return
        val pitch = 440.0 + (stepIndex.coerceAtMost(8)) * 34.0
        playBuffer(generateWoodClick(freq = pitch, durationMs = 46, volume = 0.32))
    }

    fun playTokenExit() {
        if (hapticsEnabled) vibrate(25, 110)
        if (!soundEnabled) return
        playBuffer(
            generateChord(
                freqs = doubleArrayOf(392.0, 523.25),
                durationMs = 170,
                staggerMs = 55,
                volume = 0.32,
            )
        )
    }

    fun playSafeStar() {
        if (!soundEnabled) return
        playBuffer(
            generateChord(
                freqs = doubleArrayOf(659.25, 987.77),
                durationMs = 210,
                staggerMs = 50,
                volume = 0.25,
            )
        )
    }

    fun playCapture() {
        if (hapticsEnabled) vibrate(55, 200)
        if (!soundEnabled) return
        val knock = generateWoodClick(freq = 220.0, durationMs = 95, volume = 0.5)
        val zip = generateChord(
            freqs = doubleArrayOf(523.25, 392.0, 261.63),
            durationMs = 260,
            staggerMs = 65,
            volume = 0.3,
        )
        playBuffer(overlay(knock, zip, offsetMs = 40))
    }

    fun playTokenHome() {
        if (hapticsEnabled) vibrate(42, 170)
        if (!soundEnabled) return
        playBuffer(
            generateChord(
                freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.5),
                durationMs = 380,
                staggerMs = 70,
                volume = 0.34,
            )
        )
    }

    fun playPenalty() {
        if (hapticsEnabled) vibrate(40, 140)
        if (!soundEnabled) return
        playBuffer(
            generateChord(
                freqs = doubleArrayOf(311.13, 277.18, 220.0),
                durationMs = 300,
                staggerMs = 80,
                volume = 0.28,
            )
        )
    }

    fun playVictory() {
        if (hapticsEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createWaveform(
                            longArrayOf(0, 60, 70, 60, 70, 140),
                            intArrayOf(0, 140, 0, 180, 0, 230),
                            -1,
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(250)
                }
            } catch (_: Exception) {
                // Ignore devices without vibrator
            }
        }
        if (!soundEnabled) return
        playBuffer(
            generateChord(
                freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.5),
                durationMs = 760,
                staggerMs = 95,
                volume = 0.36,
            )
        )
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Safe no-op if haptic hardware is unavailable
        }
    }

    private fun generateWoodClick(freq: Double, durationMs: Int, volume: Double): ShortArray {
        val len = (sampleRate * durationMs) / 1000
        val out = ShortArray(len)
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * (65.0 + 1800.0 / durationMs))
            val signal = sin(2.0 * PI * freq * t) * 0.72 +
                sin(2.0 * PI * (freq * 1.93) * t) * 0.28
            out[i] = (signal * env * volume * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun generateChord(
        freqs: DoubleArray,
        durationMs: Int,
        staggerMs: Int,
        volume: Double,
    ): ShortArray {
        val totalMs = durationMs + staggerMs * freqs.size
        val len = (sampleRate * totalMs) / 1000
        val out = ShortArray(len)
        freqs.forEachIndexed { idx, freq ->
            val start = (sampleRate * (idx * staggerMs)) / 1000
            val noteLen = (sampleRate * durationMs) / 1000
            for (i in 0 until noteLen) {
                val pos = start + i
                if (pos >= len) break
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.008).coerceAtMost(1.0)
                val decay = exp(-t * (6.5 / (durationMs / 1000.0).coerceAtLeast(0.15)))
                val env = attack * decay
                val wave = sin(2.0 * PI * freq * t) * 0.78 +
                    sin(2.0 * PI * freq * 2.0 * t) * 0.16 +
                    sin(2.0 * PI * freq * 3.0 * t) * 0.06
                val mixed = out[pos] + (wave * env * volume * Short.MAX_VALUE).toInt()
                out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun overlay(a: ShortArray, b: ShortArray, offsetMs: Int): ShortArray {
        val offset = (sampleRate * offsetMs) / 1000
        val len = maxOf(a.size, b.size + offset)
        val out = ShortArray(len)
        for (i in a.indices) out[i] = a[i]
        for (i in b.indices) {
            val pos = i + offset
            val mixed = out[pos] + b[i]
            out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playBuffer(pcm: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteLen = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteLen.coerceAtLeast(1024))
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(sleepMs)
            } catch (_: Exception) {
                // Gracefully ignore audio errors on headless/muted devices
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
