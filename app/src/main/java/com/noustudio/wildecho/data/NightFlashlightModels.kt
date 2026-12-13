package com.noustudio.wildecho.data

import kotlin.math.hypot
import kotlin.random.Random

enum class NightExpedition(
    val label: String,
    val scenePhrase: String,
    val isPro: Boolean,
    val categories: Set<String>,
) {
    BACKYARD_NIGHT(
        label = "Backyard Night",
        scenePhrase = "the night meadow",
        isPro = false,
        categories = setOf("Farm", "Birds", "Pets"),
    ),
    DEEP_JUNGLE(
        label = "Deep Jungle",
        scenePhrase = "the night forest",
        isPro = true,
        categories = setOf("Jungle"),
    ),
    MIDNIGHT_OCEAN(
        label = "Midnight Ocean",
        scenePhrase = "the midnight ocean",
        isPro = true,
        categories = setOf("Ocean", "Wetlands"),
    ),
}

data class NightStageProp(
    val xFraction: Float,
    val yFraction: Float,
    val isRock: Boolean,
)

data class FlashlightRound(
    val roundNumber: Int,
    val targetAnimal: Animal,
    val targetXFraction: Float,
    val targetYFraction: Float,
    val decoys: List<NightStageProp>,
)

/**
 * Generates a calm 6-round Night Safari Flashlight session with randomized safe coordinates
 * for 1 hidden animal and 2 decoy environmental bushes/rocks per round.
 */
fun generateNightFlashlightSession(
    expedition: NightExpedition,
    totalRounds: Int = 6,
    random: Random = Random.Default,
): List<FlashlightRound> {
    val expeditionPool = animals.filter { it.category in expedition.categories && clipsFor(it).isNotEmpty() }
    val fallbackPool = animals.filter { clipsFor(it).isNotEmpty() }
    val pool = expeditionPool.ifEmpty { fallbackPool }
    if (pool.isEmpty()) return emptyList()

    val chosenAnimals = buildList {
        val shuffled = pool.shuffled(random)
        addAll(shuffled.take(totalRounds))
        while (size < totalRounds) {
            val next = pool.filter { it.name != lastOrNull()?.name }.ifEmpty { pool }
            add(next[random.nextInt(next.size)])
        }
    }

    return chosenAnimals.mapIndexed { idx, animal ->
        val targetX = random.nextFloat() * 0.56f + 0.22f // 0.22..0.78
        val targetY = random.nextFloat() * 0.46f + 0.24f // 0.24..0.70

        val decoys = mutableListOf<NightStageProp>()
        var attempts = 0
        while (decoys.size < 2 && attempts < 40) {
            attempts++
            val px = random.nextFloat() * 0.64f + 0.18f
            val py = random.nextFloat() * 0.52f + 0.22f
            val farFromTarget = hypot((px - targetX).toDouble(), (py - targetY).toDouble()) > 0.28
            val farFromOtherDecoys = decoys.all {
                hypot((px - it.xFraction).toDouble(), (py - it.yFraction).toDouble()) > 0.26
            }
            if (farFromTarget && farFromOtherDecoys) {
                decoys.add(NightStageProp(xFraction = px, yFraction = py, isRock = decoys.size == 1))
            }
        }
        if (decoys.size < 2) {
            decoys.add(NightStageProp(xFraction = if (targetX < 0.5f) 0.78f else 0.22f, yFraction = 0.72f, isRock = true))
        }

        FlashlightRound(
            roundNumber = idx + 1,
            targetAnimal = animal,
            targetXFraction = targetX,
            targetYFraction = targetY,
            decoys = decoys.take(2),
        )
    }
}
