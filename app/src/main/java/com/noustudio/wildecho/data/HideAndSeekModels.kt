package com.noustudio.wildecho.data

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class HideAndSeekScene(
    val label: String,
    val subtitle: String,
    val isPro: Boolean,
    val stageBackground: Color,
    val spotPrimaryColor: Color,
    val spotHighlightColor: Color,
    val isDarkScene: Boolean,
    val categories: Set<String>,
) {
    SUNNY_MEADOW(
        label = "Sunny Meadow",
        subtitle = "Haystacks on the warm farm",
        isPro = false,
        stageBackground = Color(0xFFF6EED4),
        spotPrimaryColor = Color(0xFFD8A84E),
        spotHighlightColor = Color(0xFFEBC673),
        isDarkScene = false,
        categories = setOf("Farm"),
    ),
    NIGHT_JUNGLE(
        label = "Night Jungle",
        subtitle = "Moonlit bushes in the deep forest",
        isPro = true,
        stageBackground = Color(0xFF121A14),
        spotPrimaryColor = Color(0xFF2E5A36),
        spotHighlightColor = Color(0xFF427A4C),
        isDarkScene = true,
        categories = setOf("Jungle"),
    ),
    OCEAN_REEF(
        label = "Ocean Reef",
        subtitle = "Gentle coral mounds beneath the waves",
        isPro = true,
        stageBackground = Color(0xFFD7EBEF),
        spotPrimaryColor = Color(0xFF5695A4),
        spotHighlightColor = Color(0xFF7CB7C4),
        isDarkScene = false,
        categories = setOf("Ocean", "Wetlands"),
    ),
}

data class HideAndSeekRound(
    val roundNumber: Int,
    val spots: List<Animal>,
    val targetIndex: Int,
) {
    val targetAnimal: Animal get() = spots[targetIndex]

    /** Rounds 6–10 soften the visual wiggle so kids listen more closely. */
    val isSubtleHintRound: Boolean get() = roundNumber >= 6
}

/**
 * Generates a 10-round Hide & Seek session using playable animals from [scene],
 * secretly assigning 1 target + 2 decoy animals behind 3 hiding spots per round.
 */
fun generateHideAndSeekSession(
    scene: HideAndSeekScene,
    totalRounds: Int = 10,
    random: Random = Random.Default,
): List<HideAndSeekRound> {
    val scenePool = animals.filter { it.category in scene.categories && clipsFor(it).isNotEmpty() }
    val fallbackPool = animals.filter { clipsFor(it).isNotEmpty() }
    val pool = if (scenePool.size >= 3) scenePool else fallbackPool
    if (pool.size < 3) return emptyList()

    val rounds = mutableListOf<HideAndSeekRound>()
    var previousTarget: String? = null

    for (roundNumber in 1..totalRounds) {
        val targetCandidates = pool.filter { it.name != previousTarget }.ifEmpty { pool }
        val target = targetCandidates[random.nextInt(targetCandidates.size)]
        previousTarget = target.name

        val decoys = pool.filter { it.name != target.name }.shuffled(random).take(2)
        val spots = (listOf(target) + decoys).shuffled(random)
        val targetIndex = spots.indexOfFirst { it.name == target.name }.coerceAtLeast(0)

        rounds.add(
            HideAndSeekRound(
                roundNumber = roundNumber,
                spots = spots,
                targetIndex = targetIndex,
            ),
        )
    }
    return rounds
}
