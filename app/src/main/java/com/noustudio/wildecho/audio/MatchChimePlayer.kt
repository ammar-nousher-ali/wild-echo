package com.noustudio.wildecho.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Plays a gentle, sensory-friendly two-note warm bell chime when a Sound Memory pair is matched.
 */
object MatchChimePlayer {
    fun playGentleChime() {
        thread(start = true, name = "WildEchoChime") {
            runCatching {
                val sampleRate = 22_050
                val durationSec = 0.42
                val totalSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(totalSamples)

                // Soft major-third chime: C5 (523.25 Hz) -> E5 (659.25 Hz)
                val note1Freq = 523.25
                val note2Freq = 659.25
                val splitSample = (sampleRate * 0.14).toInt()

                for (i in 0 until totalSamples) {
                    val t1 = i.toDouble() / sampleRate
                    val env1 = exp(-7.5 * t1) * (if (i < 160) i / 160.0 else 1.0)
                    var value = 0.22 * env1 * sin(2.0 * PI * note1Freq * t1)

                    if (i >= splitSample) {
                        val t2 = (i - splitSample).toDouble() / sampleRate
                        val env2 = exp(-6.5 * t2) * (if (i - splitSample < 160) (i - splitSample) / 160.0 else 1.0)
                        value += 0.25 * env2 * sin(2.0 * PI * note2Freq * t2)
                    }

                    buffer[i] = (value * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(480L)
                track.stop()
                track.release()
            }
        }
    }
}
