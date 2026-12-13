package com.noustudio.wildecho.audio

import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.SoundClip
import com.noustudio.wildecho.data.clipsFor
import android.content.Context
import android.media.MediaPlayer
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.PlaybackParams
import androidx.compose.runtime.*

class SoundEngine(private val context: Context) {
    private var player: MediaPlayer? = null
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setOnAudioFocusChangeListener { change -> if (change < 0) pause() }
        .build()
    var durationMs by mutableIntStateOf(0); private set
    var current by mutableStateOf<String?>(null); private set
    var currentResource by mutableIntStateOf(0); private set
    var playing by mutableStateOf(false); private set
    var progress by mutableFloatStateOf(0f); private set
    var loop by mutableStateOf(false)
    var volume by mutableFloatStateOf(.8f)
    var onAnimalPlayed: ((Animal) -> Unit)? = null
    fun play(animal: Animal, clip: SoundClip? = clipsFor(animal).firstOrNull(), pitch: Float = 1.0f) {
        if (clip == null) return
        stop()
        toggle(animal, clip)
        if (pitch != 1.0f) {
            player?.let { mp ->
                runCatching {
                    mp.playbackParams = PlaybackParams().setPitch(pitch.coerceIn(0.75f, 1.5f))
                }
            }
        }
    }

    fun toggle(animal: Animal, clip: SoundClip? = clipsFor(animal).firstOrNull()) {
        if (clip == null) return
        if (!playing && audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        if (current == animal.name && currentResource == clip.resource && player != null) {
            if (playing) { player?.pause(); audioManager.abandonAudioFocusRequest(focusRequest) } else player?.start()
            playing = !playing
            return
        }
        stop()
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        player = MediaPlayer.create(context, clip.resource)?.apply {
            isLooping=loop; setVolume(volume,volume)
            setOnCompletionListener { playing=false; progress=1f; audioManager.abandonAudioFocusRequest(focusRequest) }
            start()
        }
        current=animal.name; currentResource=clip.resource; playing=player != null; durationMs=player?.duration ?: 0
        if (playing) onAnimalPlayed?.invoke(animal)
    }
    fun update() { player?.let { progress = if(it.duration>0) it.currentPosition.toFloat()/it.duration else 0f; it.isLooping=loop; it.setVolume(volume,volume) } }
    fun seek(value: Float) { player?.let { it.seekTo((it.duration*value).toInt()); progress=value } }
    fun pause() { player?.pause(); playing=false; audioManager.abandonAudioFocusRequest(focusRequest) }
    fun stop() { player?.release(); player=null; current=null; currentResource=0; playing=false; progress=0f; durationMs=0; audioManager.abandonAudioFocusRequest(focusRequest) }
}
