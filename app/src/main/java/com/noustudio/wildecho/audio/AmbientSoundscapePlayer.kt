package com.noustudio.wildecho.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates a gentle, continuous low-volume ambient nature soundscape (e.g. Night Jungle Rain
 * or Soft Ocean Waves) completely offline without requiring large bundled loop files.
 */
class AmbientSoundscapePlayer {
    @Volatile private var running = false
    @Volatile private var masterVolume = 1f
    private var workerThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private var currentSoundscape: String? = null

    fun start(soundscape: String) {
        if (running && currentSoundscape == soundscape) return
        stop()
        currentSoundscape = soundscape
        running = true

        val sampleRate = 22_050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        val isOcean = soundscape.contains("Ocean", ignoreCase = true)
        val isRain = soundscape.contains("Rain", ignoreCase = true)

        workerThread = thread(start = true, name = "WildEchoAmbient") {
            val buffer = ShortArray(1024)
            var lp1 = 0.0
            var lp2 = 0.0
            var sampleIndex = 0L
            val rand = Random(soundscape.hashCode())

            try {
                track.play()
                while (running) {
                    val baseGain = when {
                        isOcean -> 0.10
                        isRain -> 0.08
                        else -> 0.07
                    } * masterVolume

                    for (i in buffer.indices) {
                        val white = rand.nextDouble(-1.0, 1.0)
                        // Two-stage low-pass filter produces warm, non-harsh pink/brown noise.
                        val alpha = if (isRain) 0.14 else 0.07
                        lp1 += alpha * (white - lp1)
                        lp2 += alpha * (lp1 - lp2)

                        // Gentle slow swell for ocean waves or breathing breeze.
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val swell = if (isOcean) {
                            0.55 + 0.45 * sin(2.0 * PI * 0.11 * t)
                        } else {
                            0.85 + 0.15 * sin(2.0 * PI * 0.07 * t)
                        }

                        val sample = (lp2 * swell * baseGain * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = sample.toShort()
                        sampleIndex++
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Gracefully exit if AudioTrack is stopped/released while writing.
            }
        }
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
    }

    fun stop() {
        running = false
        currentSoundscape = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
        workerThread = null
    }
}
