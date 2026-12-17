package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Synthesizes crisp mechanical cash-register / purchase confirmation chimes with zero external
 * audio assets so every garage purchase gives instant tactile audio feedback.
 */
class PurchaseSoundPlayer {

    @Volatile
    var isEnabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val standardChimePcm: ShortArray by lazy { buildPurchaseChimePcm(isPremiumFanfare = false) }
    private val premiumFanfarePcm: ShortArray by lazy { buildPurchaseChimePcm(isPremiumFanfare = true) }

    fun playPurchaseChime() {
        if (!isEnabled) return
        playBuffer(standardChimePcm)
    }

    fun playPremiumFanfare() {
        if (!isEnabled) return
        playBuffer(premiumFanfarePcm)
    }

    private fun playBuffer(samples: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 44_100
                val byteCount = samples.size * 2
                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
            } catch (_: Throwable) {
                // Safely ignore on headless JVM tests or devices without audio sink
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                    Unit
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                    Unit
                }
            }
        }
    }

    private fun buildPurchaseChimePcm(isPremiumFanfare: Boolean): ShortArray {
        val sampleRate = 44_100
        val durationSec = if (isPremiumFanfare) 0.44f else 0.28f
        val totalSamples = (sampleRate * durationSec).toInt()
        val out = ShortArray(totalSamples)

        // Two-note crisp register "cha-ching" chime (C6 -> G6, or F5 -> A5 -> C6 -> F6 for Premium)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            var sample = 0.0
            if (!isPremiumFanfare) {
                // Note 1: 0.00..0.11s @ 1046.5 Hz (C6) + subtle coin click
                if (t < 0.14f) {
                    val env = exp((-t * 28f).toDouble())
                    sample += (sin(2.0 * PI * 1046.5 * t) * 0.55 +
                        sin(2.0 * PI * 2093.0 * t) * 0.22) * env
                }
                // Note 2: 0.085..0.28s @ 1567.98 Hz (G6) + bright harmonic sparkle
                if (t >= 0.085f) {
                    val dt = (t - 0.085f).toDouble()
                    val attack = (dt / 0.008).coerceIn(0.0, 1.0)
                    val env = attack * exp(-dt * 14.0)
                    sample += (sin(2.0 * PI * 1567.98 * dt) * 0.65 +
                        sin(2.0 * PI * 3135.96 * dt) * 0.25) * env
                }
            } else {
                val notes = floatArrayOf(698.46f, 880.0f, 1046.5f, 1396.91f)
                val starts = floatArrayOf(0.00f, 0.08f, 0.16f, 0.24f)
                for (n in notes.indices) {
                    val start = starts[n]
                    if (t >= start) {
                        val dt = (t - start).toDouble()
                        val attack = (dt / 0.008).coerceIn(0.0, 1.0)
                        val env = attack * exp(-dt * 11.0)
                        sample += (sin(2.0 * PI * notes[n] * dt) * 0.45 +
                            sin(2.0 * PI * notes[n] * 2.0 * dt) * 0.18) * env
                    }
                }
            }
            val clamped = (sample * 0.65 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = clamped.toShort()
        }
        return out
    }
}
