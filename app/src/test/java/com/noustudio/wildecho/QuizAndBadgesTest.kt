package com.noustudio.wildecho

import com.noustudio.wildecho.data.ExplorerProgress
import com.noustudio.wildecho.data.QuizDifficulty
import com.noustudio.wildecho.data.QuizHabitat
import com.noustudio.wildecho.data.QuizMode
import com.noustudio.wildecho.data.clipsFor
import com.noustudio.wildecho.data.evaluateBadges
import com.noustudio.wildecho.data.generateQuizQuestions
import com.noustudio.wildecho.data.playableAnimalsIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizAndBadgesTest {

    @Test
    fun easyGuessAnimalHasTwoChoicesAndHardHasFour() {
        val easy = generateQuizQuestions(
            mode = QuizMode.GUESS_ANIMAL,
            difficulty = QuizDifficulty.EASY,
            habitat = QuizHabitat.ALL,
            random = Random(42),
        )
        val hard = generateQuizQuestions(
            mode = QuizMode.GUESS_ANIMAL,
            difficulty = QuizDifficulty.HARD,
            habitat = QuizHabitat.ALL,
            random = Random(42),
        )

        assertEquals(10, easy.size)
        assertTrue(easy.all { it.options.size == 2 && it.target in it.options })

        assertEquals(10, hard.size)
        assertTrue(hard.all { it.options.size == 4 && it.target in it.options })
    }

    @Test
    fun findVoiceUsesThreeChoicesOnEasyAndFourOnHard() {
        val easyReverse = generateQuizQuestions(
            mode = QuizMode.FIND_VOICE,
            difficulty = QuizDifficulty.EASY,
            habitat = QuizHabitat.ALL,
            random = Random(7),
        )
        val hardReverse = generateQuizQuestions(
            mode = QuizMode.FIND_VOICE,
            difficulty = QuizDifficulty.HARD,
            habitat = QuizHabitat.ALL,
            random = Random(7),
        )

        assertTrue(easyReverse.all { it.options.size == 3 && it.target in it.options })
        assertTrue(hardReverse.all { it.options.size == 4 && it.target in it.options })
    }

    @Test
    fun habitatQuizFiltersStrictlyToSelectedHabitatWithAudio() {
        for (habitat in listOf(QuizHabitat.FARM, QuizHabitat.JUNGLE, QuizHabitat.OCEAN)) {
            val questions = generateQuizQuestions(
                mode = QuizMode.GUESS_ANIMAL,
                difficulty = QuizDifficulty.HARD,
                habitat = habitat,
                random = Random(99),
            )
            assertEquals(10, questions.size)
            assertTrue(
                "All options should belong to ${habitat.label} and have audio",
                questions.all { q ->
                    q.options.all { it.category == habitat.category && clipsFor(it).isNotEmpty() }
                },
            )
        }
    }

    @Test
    fun oceanExplorerAndEagleEarsBadgesUnlockWhenCriteriaMet() {
        val oceanAnimals = playableAnimalsIn("Ocean").map { it.name }.toSet()
        val initialBadges = evaluateBadges(ExplorerProgress(), emptySet())
        assertFalse(initialBadges.first { it.badge.id == "ocean_explorer" }.unlocked)
        assertFalse(initialBadges.first { it.badge.id == "eagle_ears" }.unlocked)
        assertFalse(initialBadges.first { it.badge.id == "voice_detective" }.unlocked)

        val progress = ExplorerProgress(
            listenedAnimals = oceanAnimals,
            bestQuizScore = 10,
            quizzesCompleted = 1,
            reverseQuizzesCompleted = 1,
        )
        val unlockedBadges = evaluateBadges(progress, emptySet())
        assertTrue(unlockedBadges.first { it.badge.id == "ocean_explorer" }.unlocked)
        assertTrue(unlockedBadges.first { it.badge.id == "eagle_ears" }.unlocked)
        assertTrue(unlockedBadges.first { it.badge.id == "voice_detective" }.unlocked)
    }
}
