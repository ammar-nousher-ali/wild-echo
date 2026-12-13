package com.noustudio.wildecho.data

import androidx.compose.ui.graphics.Color

enum class StoryLengthType {
    LITTLE_TALE,
    LONG_TALE,
}

enum class StoryInteractionMode {
    AUTO_PLAY,
    TAP_TO_PLAY,
}

enum class SleepTimerOption(val label: String, val minutes: Int) {
    OFF("Off", 0),
    TEN_MIN("10 min", 10),
    FIFTEEN_MIN("15 min", 15),
    END_OF_CHAPTER("End of Chapter", -1),
    END_OF_STORY("End of Story", -2),
}

enum class NarrationStyle(
    val label: String,
    val speechRate: Float,
    val pitch: Float,
    val sentencePauseMs: Long,
) {
    STORYTELLER("Storyteller", speechRate = 0.76f, pitch = 0.92f, sentencePauseMs = 550L),
    EXTRA_SLOW("Extra Slow", speechRate = 0.66f, pitch = 0.88f, sentencePauseMs = 750L),
    CLASSIC("Classic", speechRate = 0.90f, pitch = 0.98f, sentencePauseMs = 350L),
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
    val chapterIndex: Int = 0,
    val chapterTitle: String? = null,
)

data class StoryChapter(
    val chapterIndex: Int,
    val chapterTitle: String,
    val segments: List<StorySegment>,
)

data class StoryBookmark(
    val storyId: String,
    val lastChapterIndex: Int,
    val lastSegmentIndex: Int,
    val totalSegments: Int,
    val completed: Boolean = false,
) {
    val progressFraction: Float
        get() = when {
            completed -> 1f
            totalSegments <= 0 -> 0f
            else -> ((lastSegmentIndex + 1).toFloat() / totalSegments.toFloat()).coerceIn(0f, 1f)
        }

    val isInProgress: Boolean
        get() = !completed && lastSegmentIndex > 0 && lastSegmentIndex < totalSegments
}

data class BedtimeStory(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val isPro: Boolean,
    val cardColor: Color,
    val featuredAnimals: List<String>,
    val segments: List<StorySegment>,
    val storyLengthType: StoryLengthType = StoryLengthType.LITTLE_TALE,
    val chapters: List<StoryChapter> = emptyList(),
    val ambientSoundscape: String? = null,
) {
    val isLongTale: Boolean get() = storyLengthType == StoryLengthType.LONG_TALE

    fun chapterForSegment(flatSegmentIndex: Int): StoryChapter? {
        val seg = segments.getOrNull(flatSegmentIndex) ?: return null
        return chapters.firstOrNull { it.chapterIndex == seg.chapterIndex }
    }

    fun firstSegmentIndexOfChapter(chapterIndex: Int): Int =
        segments.indexOfFirst { it.chapterIndex == chapterIndex }.coerceAtLeast(0)
}
