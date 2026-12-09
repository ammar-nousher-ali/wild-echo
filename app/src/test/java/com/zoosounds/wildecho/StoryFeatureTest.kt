package com.zoosounds.wildecho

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
    fun storiesJsonAssetDefinesFourStarterStoriesWithOneFreeAndThreePro() {
        val jsonFile = java.io.File("src/main/assets/stories.json")
        assertTrue("Expected stories.json asset to exist", jsonFile.exists())

        val stories = parseStoriesJson(jsonFile.readText())
        assertEquals(4, stories.size)
        assertEquals(1, stories.count { !it.isPro })
        assertEquals(3, stories.count { it.isPro })
        assertFalse(stories.first().isPro)
        assertTrue(stories.all { it.segments.isNotEmpty() })
    }
}
