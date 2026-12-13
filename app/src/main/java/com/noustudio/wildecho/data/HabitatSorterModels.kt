package com.noustudio.wildecho.data

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class SorterHabitat(
    val label: String,
    val category: String,
    val cardColor: Color,
    val accentColor: Color,
    val mascotAnimal: String,
) {
    FARM(
        label = "Farm",
        category = "Farm",
        cardColor = Color(0xFFF6E6B8),
        accentColor = Color(0xFFA57B21),
        mascotAnimal = "Cow",
    ),
    JUNGLE(
        label = "Jungle",
        category = "Jungle",
        cardColor = Color(0xFFDCEAD9),
        accentColor = Color(0xFF2E6F40),
        mascotAnimal = "Monkey",
    ),
    OCEAN(
        label = "Ocean",
        category = "Ocean",
        cardColor = Color(0xFFD7EBEF),
        accentColor = Color(0xFF2E6E82),
        mascotAnimal = "Humpback Whale",
    ),
}

enum class HabitatSorterMode(
    val label: String,
    val isPro: Boolean,
) {
    STANDARD(label = "8-Animal Round", isPro = false),
    ENDLESS_STREAK(label = "Endless Safari", isPro = true),
}

fun habitatForAnimal(animal: Animal): SorterHabitat? =
    SorterHabitat.entries.firstOrNull { it.category == animal.category }

fun playableHabitatAnimals(): List<Animal> {
    val allowed = SorterHabitat.entries.map { it.category }.toSet()
    return animals.filter { it.category in allowed && clipsFor(it).isNotEmpty() }
}

/**
 * Generates an 8-animal round across Farm, Jungle, and Ocean so every habitat appears
 * and no animal repeats back-to-back.
 */
fun generateHabitatRound(
    roundSize: Int = 8,
    random: Random = Random.Default,
): List<Animal> {
    val poolByHabitat = SorterHabitat.entries.associateWith { habitat ->
        animals.filter { it.category == habitat.category && clipsFor(it).isNotEmpty() }
    }
    val allPlayable = playableHabitatAnimals()
    if (allPlayable.isEmpty()) return emptyList()

    val selected = mutableListOf<Animal>()
    // Guarantee at least 2 animals from each habitat (where available) for a balanced mix.
    for (habitat in SorterHabitat.entries) {
        val candidates = poolByHabitat[habitat].orEmpty().shuffled(random)
        selected.addAll(candidates.take(2))
    }

    val remaining = allPlayable.filter { candidate -> selected.none { it.name == candidate.name } }.shuffled(random)
    selected.addAll(remaining.take((roundSize - selected.size).coerceAtLeast(0)))

    val shuffled = selected.take(roundSize).shuffled(random).toMutableList()
    while (shuffled.size < roundSize) {
        val next = allPlayable.filter { it.name != shuffled.lastOrNull()?.name }.ifEmpty { allPlayable }
        shuffled.add(next[random.nextInt(next.size)])
    }
    return shuffled
}

fun pickNextEndlessHabitatAnimal(
    previousName: String?,
    random: Random = Random.Default,
): Animal? {
    val pool = playableHabitatAnimals()
    if (pool.isEmpty()) return null
    val candidates = pool.filter { it.name != previousName }.ifEmpty { pool }
    return candidates[random.nextInt(candidates.size)]
}
