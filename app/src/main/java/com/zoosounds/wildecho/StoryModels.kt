package com.zoosounds.wildecho

import androidx.compose.ui.graphics.Color

enum class StoryInteractionMode {
    AUTO_PLAY,
    TAP_TO_PLAY,
}

enum class SleepTimerOption(val label: String, val minutes: Int) {
    OFF("Off", 0),
    TEN_MIN("10 min", 10),
    FIFTEEN_MIN("15 min", 15),
    THIRTY_MIN("30 min", 30),
}

data class StorySegment(
    val segmentId: String,
    val narrationAudioRes: String?,
    val subtitleText: String,
    val durationMs: Long,
    val animalId: String,
    val animalSoundRes: String?,
    val interactionMode: StoryInteractionMode,
    val promptText: String,
)

data class BedtimeStory(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val isPro: Boolean,
    val cardColor: Color,
    val featuredAnimals: List<String>,
    val segments: List<StorySegment>,
)
