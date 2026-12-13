package com.noustudio.wildecho.data

import kotlin.random.Random

enum class MemoryDifficulty(
    val label: String,
    val gridLabel: String,
    val columns: Int,
    val pairCount: Int,
    val isPro: Boolean,
) {
    EASY(
        label = "Easy",
        gridLabel = "3 × 2",
        columns = 2,
        pairCount = 3,
        isPro = false,
    ),
    EXPLORER(
        label = "Explorer",
        gridLabel = "4 × 3",
        columns = 3,
        pairCount = 6,
        isPro = true,
    ),
}

enum class MemoryCardKind {
    VISUAL,
    SOUND,
}

data class MemoryCard(
    val id: String,
    val animal: Animal,
    val kind: MemoryCardKind,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

/**
 * Generates a shuffled board of asymmetric Visual + Sound pairs using animals with valid audio clips.
 */
fun generateMemoryDeck(
    difficulty: MemoryDifficulty,
    random: Random = Random.Default,
): List<MemoryCard> {
    val playable = animals.filter { clipsFor(it).isNotEmpty() }
    val chosen = playable.shuffled(random).take(difficulty.pairCount)
    val cards = chosen.flatMap { animal ->
        listOf(
            MemoryCard(id = "${animal.name}_visual", animal = animal, kind = MemoryCardKind.VISUAL),
            MemoryCard(id = "${animal.name}_sound", animal = animal, kind = MemoryCardKind.SOUND),
        )
    }
    return cards.shuffled(random)
}
