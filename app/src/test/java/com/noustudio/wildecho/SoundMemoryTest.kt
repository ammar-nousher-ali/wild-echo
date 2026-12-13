package com.noustudio.wildecho

import com.noustudio.wildecho.data.MemoryCardKind
import com.noustudio.wildecho.data.MemoryDifficulty
import com.noustudio.wildecho.data.clipsFor
import com.noustudio.wildecho.data.generateMemoryDeck
import com.noustudio.wildecho.viewmodel.SoundMemoryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SoundMemoryTest {

    @Test
    fun easyAndExplorerDecksHaveExpectedAsymmetricPairsWithAudio() {
        val easyDeck = generateMemoryDeck(MemoryDifficulty.EASY, Random(10))
        val explorerDeck = generateMemoryDeck(MemoryDifficulty.EXPLORER, Random(10))

        assertEquals(6, easyDeck.size)
        assertEquals(12, explorerDeck.size)

        assertFalse(MemoryDifficulty.EASY.isPro)
        assertTrue(MemoryDifficulty.EXPLORER.isPro)

        for (deck in listOf(easyDeck, explorerDeck)) {
            assertTrue(deck.all { clipsFor(it.animal).isNotEmpty() })
            val grouped = deck.groupBy { it.animal.name }
            assertTrue(
                grouped.values.all { pair ->
                    pair.size == 2 && pair.map { it.kind }.toSet() == setOf(MemoryCardKind.VISUAL, MemoryCardKind.SOUND)
                },
            )
        }
    }

    @Test
    fun matchingPairLocksFaceUpPlaysChimeAndReplaysSoundCard() {
        val vm = SoundMemoryViewModel()
        val cards = vm.uiState.value.cards
        val firstAnimal = cards.first().animal.name
        val visual = cards.first { it.animal.name == firstAnimal && it.kind == MemoryCardKind.VISUAL }
        val sound = cards.first { it.animal.name == firstAnimal && it.kind == MemoryCardKind.SOUND }

        var soundPlays = 0
        var chimes = 0

        vm.onCardTapped(sound.id, onPlayAnimalSound = { soundPlays++ }, onMatchChime = { chimes++ })
        assertEquals(1, soundPlays)

        // Tapping an already-flipped Sound Card replays its audio without counting a move.
        vm.onCardTapped(sound.id, onPlayAnimalSound = { soundPlays++ }, onMatchChime = { chimes++ })
        assertEquals(2, soundPlays)
        assertEquals(0, vm.uiState.value.moves)

        // Matching with its Visual partner marks both matched and plays the gentle chime.
        vm.onCardTapped(visual.id, onPlayAnimalSound = { soundPlays++ }, onMatchChime = { chimes++ })
        assertEquals(1, vm.uiState.value.moves)
        assertEquals(1, vm.uiState.value.matchedPairs)
        assertEquals(1, chimes)
        assertTrue(vm.uiState.value.cards.filter { it.animal.name == firstAnimal }.all { it.isMatched && it.isFaceUp })
    }
}
