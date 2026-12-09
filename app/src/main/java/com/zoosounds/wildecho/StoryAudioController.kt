package com.zoosounds.wildecho

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Dual-track audio controller for bedtime stories:
 * - Track 1: Story narration via MediaPlayer (or calm TextToSpeech fallback when no narration file is bundled).
 * - Track 2: Synchronized interactive animal sound cue from res/raw.
 */
class StoryAudioController(
    private val context: Context,
    private val onAudioFocusLost: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .setOnAudioFocusChangeListener { change ->
            if (change < 0) {
                mainHandler.post {
                    pauseAll()
                    onAudioFocusLost()
                }
            }
        }
        .build()

    private var narrationPlayer: MediaPlayer? = null
    private var animalCuePlayer: MediaPlayer? = null
    private val ambientPlayer = AmbientSoundscapePlayer()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingTtsAction: (() -> Unit)? = null
    private var fallbackTimer: Runnable? = null

    private var masterVolume = 1f
    private var usingTtsForCurrentSegment = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.85f)
                tts?.setPitch(0.95f)
                pendingTtsAction?.invoke()
                pendingTtsAction = null
            }
        }
    }

    fun playNarration(
        narrationResId: Int?,
        subtitleText: String,
        fallbackDurationMs: Long,
        utteranceId: String,
        onComplete: () -> Unit,
    ) {
        stopNarration()
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            return
        }

        if (narrationResId != null) {
            usingTtsForCurrentSegment = false
            narrationPlayer = MediaPlayer.create(context, narrationResId)?.apply {
                setVolume(masterVolume, masterVolume)
                setOnCompletionListener {
                    mainHandler.post(onComplete)
                }
                start()
            }
            if (narrationPlayer != null) return
        }

        // Calm TextToSpeech fallback so stories narrate out loud even before MP3 narration is bundled.
        usingTtsForCurrentSegment = true
        val speakNow: () -> Unit = {
            val engine = tts
            if (ttsReady && engine != null) {
                engine.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                        override fun onStart(id: String?) = Unit
                        override fun onDone(id: String?) {
                            if (id == utteranceId) mainHandler.post(onComplete)
                        }

                        @Deprecated("Deprecated in Android API")
                        override fun onError(id: String?) {
                            if (id == utteranceId) mainHandler.post(onComplete)
                        }
                    },
                )
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, masterVolume)
                }
                engine.speak(subtitleText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            } else {
                // Silent read-along timer fallback if TTS is unavailable on the device.
                val runnable = Runnable { onComplete() }
                fallbackTimer = runnable
                mainHandler.postDelayed(runnable, fallbackDurationMs.coerceAtLeast(3000L))
            }
        }

        if (ttsReady) {
            speakNow()
        } else {
            pendingTtsAction = speakNow
            val runnable = Runnable {
                if (pendingTtsAction != null) {
                    pendingTtsAction = null
                    onComplete()
                }
            }
            fallbackTimer = runnable
            mainHandler.postDelayed(runnable, fallbackDurationMs.coerceAtLeast(4000L))
        }
    }

    fun playAnimalCue(
        soundResId: Int?,
        onComplete: () -> Unit,
    ) {
        stopAnimalCue()
        if (soundResId == null) {
            mainHandler.postDelayed(onComplete, 500L)
            return
        }
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            onComplete()
            return
        }
        // Gently duck narration while the animal voice plays.
        narrationPlayer?.setVolume(masterVolume * 0.35f, masterVolume * 0.35f)
        animalCuePlayer = MediaPlayer.create(context, soundResId)?.apply {
            setVolume(masterVolume, masterVolume)
            setOnCompletionListener {
                narrationPlayer?.setVolume(masterVolume, masterVolume)
                stopAnimalCue()
                mainHandler.post(onComplete)
            }
            start()
        }
        if (animalCuePlayer == null) {
            narrationPlayer?.setVolume(masterVolume, masterVolume)
            mainHandler.post(onComplete)
        }
    }

    fun rewindNarration(millis: Int = 10_000): Boolean {
        val player = narrationPlayer ?: return false
        val targetPos = (player.currentPosition - millis).coerceAtLeast(0)
        player.seekTo(targetPos)
        return true
    }

    fun startAmbientBed(soundscape: String?) {
        if (soundscape.isNullOrBlank()) {
            ambientPlayer.stop()
            return
        }
        ambientPlayer.setVolume(masterVolume)
        ambientPlayer.start(soundscape)
    }

    fun stopAmbientBed() {
        ambientPlayer.stop()
    }

    fun setMasterVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        narrationPlayer?.setVolume(masterVolume, masterVolume)
        animalCuePlayer?.setVolume(masterVolume, masterVolume)
        ambientPlayer.setVolume(masterVolume)
    }

    fun pauseAll() {
        cancelFallbackTimer()
        pendingTtsAction = null
        if (narrationPlayer?.isPlaying == true) narrationPlayer?.pause()
        if (animalCuePlayer?.isPlaying == true) animalCuePlayer?.pause()
        if (usingTtsForCurrentSegment) tts?.stop()
        ambientPlayer.stop()
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    fun resumeNarrationIfMediaPlayer(): Boolean {
        val player = narrationPlayer ?: return false
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            return false
        }
        player.setVolume(masterVolume, masterVolume)
        player.start()
        return true
    }

    fun stopAll() {
        stopNarration()
        stopAnimalCue()
        ambientPlayer.stop()
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    fun release() {
        stopAll()
        tts?.shutdown()
        tts = null
        ttsReady = false
    }

    private fun stopNarration() {
        cancelFallbackTimer()
        pendingTtsAction = null
        narrationPlayer?.release()
        narrationPlayer = null
        tts?.stop()
    }

    private fun stopAnimalCue() {
        animalCuePlayer?.release()
        animalCuePlayer = null
    }

    private fun cancelFallbackTimer() {
        fallbackTimer?.let { mainHandler.removeCallbacks(it) }
        fallbackTimer = null
    }
}
