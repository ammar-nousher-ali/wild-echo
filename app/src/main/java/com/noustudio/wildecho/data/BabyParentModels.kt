package com.noustudio.wildecho.data

import kotlin.random.Random

enum class AnimalFamilyPack(
    val label: String,
    val isPro: Boolean,
) {
    FARM_FAMILIES(label = "Farm Families", isPro = false),
    WILD_FAMILIES(label = "Jungle, Ocean & Dino", isPro = true),
}

data class AnimalFamilyPair(
    val animal: Animal,
    val babyName: String,
    val pack: AnimalFamilyPack,
)

data class BabyParentRound(
    val roundNumber: Int,
    val parent: AnimalFamilyPair,
    val choices: List<AnimalFamilyPair>,
)

/** Clean mapping of library animals to their baby names, grouped into Free Farm vs Pro Wild packs. */
val animalBabyMapping: List<Triple<String, String, AnimalFamilyPack>> = listOf(
    // Farm & Home Families (Free)
    Triple("Cow", "Calf", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Cat", "Kitten", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Dog", "Puppy", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Sheep", "Lamb", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Horse", "Foal", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Duck", "Duckling", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Chicken", "Chick", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Pig", "Piglet", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Alpaca", "Cria", AnimalFamilyPack.FARM_FAMILIES),
    Triple("Turkey", "Poult", AnimalFamilyPack.FARM_FAMILIES),

    // Wild Jungle, Ocean & Dino Families (Pro)
    Triple("Lion", "Cub", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Owl", "Owlet", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Humpback Whale", "Calf", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Frog", "Tadpole", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Dinosaur", "Hatchling", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Wolf", "Pup", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Elephant", "Calfling", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Otter", "Kit", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Zebra", "Foal", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Tiger", "Cub", AnimalFamilyPack.WILD_FAMILIES),
    Triple("Penguin", "Chick", AnimalFamilyPack.WILD_FAMILIES),
)

fun familyPairsFor(pack: AnimalFamilyPack): List<AnimalFamilyPair> {
    val byName = animals.associateBy { it.name }
    return animalBabyMapping
        .filter { it.third == pack }
        .mapNotNull { (animalName, babyName, familyPack) ->
            val animal = byName[animalName] ?: return@mapNotNull null
            if (clipsFor(animal).isEmpty()) return@mapNotNull null
            AnimalFamilyPair(animal = animal, babyName = babyName, pack = familyPack)
        }
}

/**
 * Generates an 8-round session where each round shows 1 Parent and 3 distinct Baby choices
 * (never placing two choices with the exact same baby label in the same round).
 */
fun generateBabyParentSession(
    pack: AnimalFamilyPack,
    totalRounds: Int = 8,
    random: Random = Random.Default,
): List<BabyParentRound> {
    val pool = familyPairsFor(pack)
    if (pool.size < 3) return emptyList()

    val orderedTargets = buildList {
        val shuffled = pool.shuffled(random)
        addAll(shuffled.take(totalRounds))
        while (size < totalRounds) {
            val next = pool.filter { it.animal.name != lastOrNull()?.animal?.name }.ifEmpty { pool }
            add(next[random.nextInt(next.size)])
        }
    }

    return orderedTargets.mapIndexed { idx, parent ->
        val usedBabyLabels = mutableSetOf(parent.babyName)
        val decoys = mutableListOf<AnimalFamilyPair>()
        for (candidate in pool.shuffled(random)) {
            if (candidate.animal.name == parent.animal.name) continue
            if (candidate.babyName in usedBabyLabels) continue
            usedBabyLabels.add(candidate.babyName)
            decoys.add(candidate)
            if (decoys.size == 2) break
        }
        // Fallback if pool had fewer unique baby labels.
        if (decoys.size < 2) {
            for (candidate in pool.shuffled(random)) {
                if (candidate.animal.name != parent.animal.name && decoys.none { it.animal.name == candidate.animal.name }) {
                    decoys.add(candidate)
                    if (decoys.size == 2) break
                }
            }
        }
        BabyParentRound(
            roundNumber = idx + 1,
            parent = parent,
            choices = (listOf(parent) + decoys).shuffled(random),
        )
    }
}
