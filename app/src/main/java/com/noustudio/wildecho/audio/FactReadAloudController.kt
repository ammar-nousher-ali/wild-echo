package com.noustudio.wildecho.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Dedicated offline TextToSpeech controller for the Junior Field Guide "Listen & Learn"
 * fact cards, tuned to a warm, child-friendly 0.9x speech rate with proper AudioFocus.
 */
class FactReadAloudController(context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .setOnAudioFocusChangeListener { change ->
            if (change < 0) mainHandler.post { stop() }
        }
        .build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: Pair<Int, String>? = null

    var speakingCardIndex by mutableStateOf<Int?>(null)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                configureVoice(tts)
                pendingSpeech?.let { (idx, text) ->
                    pendingSpeech = null
                    speakInternal(idx, text)
                }
            }
        }
    }

    fun toggleReadAloud(cardIndex: Int, text: String) {
        if (speakingCardIndex == cardIndex) {
            stop()
            return
        }
        stop()
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            return
        }
        if (ttsReady) {
            speakInternal(cardIndex, text)
        } else {
            pendingSpeech = cardIndex to text
            speakingCardIndex = cardIndex
        }
    }

    fun stop() {
        pendingSpeech = null
        speakingCardIndex = null
        tts?.stop()
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
    }

    private fun speakInternal(cardIndex: Int, text: String) {
        val engine = tts ?: return
        val utteranceId = "fact_card_$cardIndex"
        speakingCardIndex = cardIndex
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(id: String?) = Unit
                override fun onDone(id: String?) {
                    if (id == utteranceId) {
                        mainHandler.post {
                            if (speakingCardIndex == cardIndex) {
                                speakingCardIndex = null
                                audioManager.abandonAudioFocusRequest(focusRequest)
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Android API")
                override fun onError(id: String?) {
                    if (id == utteranceId) {
                        mainHandler.post {
                            if (speakingCardIndex == cardIndex) {
                                speakingCardIndex = null
                                audioManager.abandonAudioFocusRequest(focusRequest)
                            }
                        }
                    }
                }
            },
        )
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun configureVoice(engine: TextToSpeech?) {
        engine ?: return
        engine.language = Locale.US
        val preferredVoice = runCatching {
            engine.voices
                ?.filter { !it.isNetworkConnectionRequired && it.locale.language == "en" }
                ?.sortedWith(
                    compareByDescending<Voice> { it.locale.country == "US" || it.locale.country == "GB" }
                        .thenByDescending { it.quality },
                )
                ?.firstOrNull()
        }.getOrNull()
        if (preferredVoice != null) {
            engine.voice = preferredVoice
        }
        engine.setSpeechRate(0.9f)
        engine.setPitch(1.0f)
    }
}
