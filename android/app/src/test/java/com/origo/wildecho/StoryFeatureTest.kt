package com.origo.wildecho

import com.origo.wildecho.data.StoryBookmark
import com.origo.wildecho.data.parseStoriesJson
import com.origo.wildecho.ui.generateParentalChallenge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StoryFeatureTest {

    @Test
    fun parentalChallengeGeneratesValidMathPrompt() {
        repeat(20) { seed ->
            val challenge = generateParentalChallenge(Random(seed))
            assertTrue(challenge.prompt.startsWith("Parents only: What is "))
            assertTrue(challenge.expectedAnswer >= 0)
        }
    }

    @Test
    fun storiesJsonDefinesFourLittleTalesAndFourChapteredLongTales() {
        val jsonFile = java.io.File("src/main/assets/stories.json")
        assertTrue("Expected stories.json asset to exist", jsonFile.exists())

        val stories = parseStoriesJson(jsonFile.readText())
        val littleTales = stories.filter { !it.isLongTale }
        val longTales = stories.filter { it.isLongTale }

        assertEquals(4, littleTales.size)
        assertEquals(3, littleTales.count { !it.isPro })
        assertEquals(1, littleTales.count { it.isPro })
        assertTrue(littleTales.last().isPro)

        assertEquals(4, longTales.size)
        assertEquals(3, longTales.count { !it.isPro })
        assertEquals(1, longTales.count { it.isPro })
        assertTrue(longTales.last().isPro)
        assertTrue(longTales.all { it.chapters.size == 4 && !it.ambientSoundscape.isNullOrBlank() })

        val freeLongTale = longTales.first { !it.isPro }
        assertEquals("The Great Sleepy Jungle Journey", freeLongTale.title)
        val wordCount = freeLongTale.segments.sumOf { it.subtitleText.split(Regex("\\s+")).size }
        assertTrue("Expected full-length script (>= 1200 words), got $wordCount", wordCount >= 1200)
        assertEquals(0, freeLongTale.firstSegmentIndexOfChapter(0))
        assertTrue(freeLongTale.firstSegmentIndexOfChapter(1) > 0)
    }

    @Test
    fun storyBookmarkTracksResumeStateAccurately() {
        val fresh = StoryBookmark("s1", lastChapterIndex = 0, lastSegmentIndex = 0, totalSegments = 10)
        assertFalse(fresh.isInProgress)

        val midway = StoryBookmark("s1", lastChapterIndex = 1, lastSegmentIndex = 4, totalSegments = 10)
        assertTrue(midway.isInProgress)
        assertEquals(0.5f, midway.progressFraction, 0.01f)

        val done = StoryBookmark("s1", lastChapterIndex = 3, lastSegmentIndex = 9, totalSegments = 10, completed = true)
        assertFalse(done.isInProgress)
        assertEquals(1f, done.progressFraction, 0.01f)
    }
}
