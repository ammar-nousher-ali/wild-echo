package com.noustudio.wildecho.data

import android.content.SharedPreferences

/**
 * Persists auto-bookmark / resume progress per story so kids can pick up a Long Tale
 * where they drifted off the previous night.
 */
class StoryBookmarkStore(private val prefs: SharedPreferences) {

    fun loadAll(stories: List<BedtimeStory>): Map<String, StoryBookmark> {
        val result = mutableMapOf<String, StoryBookmark>()
        for (story in stories) {
            val segIdx = prefs.getInt(keySeg(story.id), -1)
            if (segIdx >= 0) {
                result[story.id] = StoryBookmark(
                    storyId = story.id,
                    lastChapterIndex = prefs.getInt(keyChap(story.id), 0),
                    lastSegmentIndex = segIdx,
                    totalSegments = story.segments.size,
                    completed = prefs.getBoolean(keyDone(story.id), false),
                )
            }
        }
        return result
    }

    fun save(bookmark: StoryBookmark) {
        prefs.edit()
            .putInt(keyChap(bookmark.storyId), bookmark.lastChapterIndex)
            .putInt(keySeg(bookmark.storyId), bookmark.lastSegmentIndex)
            .putBoolean(keyDone(bookmark.storyId), bookmark.completed)
            .apply()
    }

    private fun keyChap(storyId: String) = "story_bm_${storyId}_chap"
    private fun keySeg(storyId: String) = "story_bm_${storyId}_seg"
    private fun keyDone(storyId: String) = "story_bm_${storyId}_done"
}
