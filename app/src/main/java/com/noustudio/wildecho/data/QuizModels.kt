package com.noustudio.wildecho.data

import kotlin.random.Random

enum class QuizMode(val title: String, val subtitle: String) {
    GUESS_ANIMAL("Guess the Animal", "Hear a sound and pick the matching animal"),
    FIND_VOICE("Find the Voice", "See an animal and find its matching sound"),
}

enum class QuizDifficulty(val label: String, val detail: String) {
    EASY("Easy", "Distinct sounds · fewer choices"),
    HARD("Hard", "Similar sounds · 4 choices"),
}

enum class QuizHabitat(val label: String, val category: String?) {
    ALL("All", null),
    FARM("Farm", "Farm"),
    JUNGLE("Jungle", "Jungle"),
    OCEAN("Ocean", "Ocean"),
}

data class QuizQuestion(
    val target: Animal,
    val options: List<Animal>,
)

/**
 * Generates up to [questionCount] quiz questions using animals that have bundled audio.
 *
 * - Easy mode prefers distractors from different categories and distinct sound types.
 * - Hard mode prefers distractors from the same category or similar sound types.
 * - Guess the Animal uses 2 choices on Easy and 4 on Hard.
 * - Find the Voice (reverse quiz) uses 3 sound buttons on Easy and 4 on Hard.
 */
fun generateQuizQuestions(
    mode: QuizMode,
    difficulty: QuizDifficulty,
    habitat: QuizHabitat,
    questionCount: Int = 10,
    random: Random = Random.Default,
): List<QuizQuestion> {
    val allPlayable = animals.filter { clipsFor(it).isNotEmpty() }
    val habitatPool = if (habitat.category == null) {
        allPlayable
    } else {
        allPlayable.filter { it.category == habitat.category }
    }
    if (habitatPool.isEmpty()) return emptyList()

    val desiredChoices = when (mode) {
        QuizMode.GUESS_ANIMAL -> if (difficulty == QuizDifficulty.EASY) 2 else 4
        QuizMode.FIND_VOICE -> if (difficulty == QuizDifficulty.EASY) 3 else 4
    }
    val optionCount = minOf(desiredChoices, habitatPool.size)

    val questions = mutableListOf<QuizQuestion>()
    var previousTarget: String? = null

    repeat(questionCount) {
        val targetCandidates = habitatPool.filter { it.name != previousTarget }.ifEmpty { habitatPool }
        val target = targetCandidates[random.nextInt(targetCandidates.size)]
        previousTarget = target.name

        val others = habitatPool.filter { it.name != target.name }
        val distractors = pickDistractors(
            target = target,
            candidates = others,
            count = optionCount - 1,
            difficulty = difficulty,
            random = random,
        )
        val options = (listOf(target) + distractors).shuffled(random)
        questions.add(QuizQuestion(target = target, options = options))
    }

    return questions
}

private fun pickDistractors(
    target: Animal,
    candidates: List<Animal>,
    count: Int,
    difficulty: QuizDifficulty,
    random: Random,
): List<Animal> {
    if (count <= 0 || candidates.isEmpty()) return emptyList()

    val targetGroup = soundFamily(target)
    val prioritized = when (difficulty) {
        // Easy: prefer different category and different sound family (e.g. Cow vs. Whale).
        QuizDifficulty.EASY -> candidates.shuffled(random).sortedByDescending { other ->
            var score = 0
            if (other.category != target.category) score += 2
            if (soundFamily(other) != targetGroup) score += 2
            if (!other.sound.equals(target.sound, ignoreCase = true)) score += 1
            score
        }
        // Hard: prefer same category or same sound family (e.g. Crow vs. Falcon, Lion vs. Tiger).
        QuizDifficulty.HARD -> candidates.shuffled(random).sortedByDescending { other ->
            var score = 0
            if (soundFamily(other) == targetGroup) score += 3
            if (other.category == target.category) score += 2
            if (other.sound.equals(target.sound, ignoreCase = true)) score += 2
            score
        }
    }

    return prioritized.take(count)
}

/** Groups animals by broad acoustic similarity so Easy/Hard distractor selection feels natural. */
private fun soundFamily(animal: Animal): String {
    val s = animal.sound.lowercase()
    return when {
        s in setOf("roar", "growl", "imagined roar", "bellow", "howl") -> "big_roar"
        s in setOf("caw", "screech", "squawk", "chirp", "coo", "hoot", "crow", "honk", "gobble", "cluck", "quack") -> "bird_call"
        s in setOf("song", "water swish") -> "ocean_sound"
        s in setOf("moo", "baa", "neigh", "bray", "oink", "hum", "grunt", "grumble") -> "herbivore_call"
        s in setOf("chatter", "whoop", "bark", "meow", "squeak", "wheek", "snuffle") -> "small_mammal"
        else -> "other"
    }
}
