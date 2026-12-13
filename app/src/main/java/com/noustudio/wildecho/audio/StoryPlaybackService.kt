package com.noustudio.wildecho.audio

import com.noustudio.wildecho.MainActivity
import com.noustudio.wildecho.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle

/**
 * Lightweight bridge connecting lock-screen media actions from [StoryPlaybackService]
 * back to the active [StoryViewModel].
 */
object StoryPlaybackBridge {
    @Volatile var onTogglePlayPause: (() -> Unit)? = null
    @Volatile var onRewind15s: (() -> Unit)? = null
    @Volatile var onStopPlayback: (() -> Unit)? = null
}

/**
 * Foreground MediaSession service that keeps Long Tales playing smoothly when the parent
 * locks the screen, exposing lock-screen Play/Pause and Rewind 15s controls.
 */
class StoryPlaybackService : Service() {
    private var mediaSession: MediaSessionCompat? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
        mediaSession = MediaSessionCompat(this, "WildEchoStorySession").apply {
            setCallback(
                object : MediaSessionCompat.Callback() {
                    override fun onPlay() {
                        StoryPlaybackBridge.onTogglePlayPause?.invoke()
                    }

                    override fun onPause() {
                        StoryPlaybackBridge.onTogglePlayPause?.invoke()
                    }

                    override fun onRewind() {
                        StoryPlaybackBridge.onRewind15s?.invoke()
                    }

                    override fun onStop() {
                        StoryPlaybackBridge.onStopPlayback?.invoke()
                        stopSelf()
                    }
                },
            )
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PLAY_PAUSE -> {
                StoryPlaybackBridge.onTogglePlayPause?.invoke()
            }
            ACTION_REWIND_15S -> {
                StoryPlaybackBridge.onRewind15s?.invoke()
            }
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_UPDATE -> {
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val subtitle = intent.getStringExtra(EXTRA_SUBTITLE).orEmpty()
                val isPlaying = intent.getBooleanExtra(EXTRA_IS_PLAYING, false)
                updateSessionAndNotification(title, subtitle, isPlaying)
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    private fun updateSessionAndNotification(
        title: String,
        subtitle: String,
        isPlaying: Boolean,
    ) {
        val session = mediaSession ?: return
        session.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, subtitle)
                .build(),
        )
        session.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY_PAUSE or
                        PlaybackStateCompat.ACTION_PLAY or
                        PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_REWIND or
                        PlaybackStateCompat.ACTION_STOP,
                )
                .setState(
                    if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED,
                    PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN,
                    if (isPlaying) 1f else 0f,
                )
                .build(),
        )

        val notification = buildNotification(title, subtitle, isPlaying, session)
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(
        title: String,
        subtitle: String,
        isPlaying: Boolean,
        session: MediaSessionCompat,
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val rewindIntent = servicePendingIntent(ACTION_REWIND_15S, 1)
        val playPauseIntent = servicePendingIntent(ACTION_TOGGLE_PLAY_PAUSE, 2)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title.ifBlank { "Wild Echo Bedtime Story" })
            .setContentText(subtitle.ifBlank { "Sleepy bedtime audio" })
            .setContentIntent(openAppIntent)
            .setOngoing(isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                android.R.drawable.ic_media_rew,
                "Rewind 15s",
                rewindIntent,
            )
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                playPauseIntent,
            )
            .setStyle(
                MediaStyle()
                    .setMediaSession(session.sessionToken)
                    .setShowActionsInCompactView(0, 1),
            )
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, StoryPlaybackService::class.java).apply { this.action = action },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bedtime Story Playback",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Controls for long bedtime audio stories on the lock screen."
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "wild_echo_story_playback"
        private const val NOTIFICATION_ID = 4021

        private const val ACTION_UPDATE = "com.noustudio.wildecho.STORY_UPDATE"
        private const val ACTION_TOGGLE_PLAY_PAUSE = "com.noustudio.wildecho.STORY_TOGGLE"
        private const val ACTION_REWIND_15S = "com.noustudio.wildecho.STORY_REWIND_15"
        private const val ACTION_STOP = "com.noustudio.wildecho.STORY_STOP"

        private const val EXTRA_TITLE = "title"
        private const val EXTRA_SUBTITLE = "subtitle"
        private const val EXTRA_IS_PLAYING = "is_playing"

        fun updateNotification(
            context: Context,
            title: String,
            subtitle: String,
            isPlaying: Boolean,
        ) {
            val intent = Intent(context, StoryPlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_SUBTITLE, subtitle)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, StoryPlaybackService::class.java))
            }
        }
    }
}

interface StoryNotificationController {
    fun update(title: String, subtitle: String, isPlaying: Boolean)
    fun stop()
}

class AndroidStoryNotificationController(
    private val context: Context,
) : StoryNotificationController {
    override fun update(title: String, subtitle: String, isPlaying: Boolean) {
        StoryPlaybackService.updateNotification(context, title, subtitle, isPlaying)
    }

    override fun stop() {
        StoryPlaybackService.stop(context)
    }
}
