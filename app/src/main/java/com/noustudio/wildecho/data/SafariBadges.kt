package com.noustudio.wildecho.data

import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Water
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Tracks local explorer achievements used to unlock Safari Badges. */
data class ExplorerProgress(
    val listenedAnimals: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val quizzesCompleted: Int = 0,
    val reverseQuizzesCompleted: Int = 0,
    val hardQuizzesCompleted: Int = 0,
)

class ExplorerProgressStore(private val prefs: SharedPreferences) {
    fun load(): ExplorerProgress = ExplorerProgress(
        listenedAnimals = prefs.getStringSet(KEY_LISTENED, emptySet()).orEmpty().toSet(),
        bestQuizScore = prefs.getInt(KEY_BEST_SCORE, 0),
        quizzesCompleted = prefs.getInt(KEY_QUIZZES_DONE, 0),
        reverseQuizzesCompleted = prefs.getInt(KEY_REVERSE_DONE, 0),
        hardQuizzesCompleted = prefs.getInt(KEY_HARD_DONE, 0),
    )

    fun save(progress: ExplorerProgress) {
        prefs.edit()
            .putStringSet(KEY_LISTENED, progress.listenedAnimals)
            .putInt(KEY_BEST_SCORE, progress.bestQuizScore)
            .putInt(KEY_QUIZZES_DONE, progress.quizzesCompleted)
            .putInt(KEY_REVERSE_DONE, progress.reverseQuizzesCompleted)
            .putInt(KEY_HARD_DONE, progress.hardQuizzesCompleted)
            .apply()
    }

    private companion object {
        const val KEY_LISTENED = "listened_animals"
        const val KEY_BEST_SCORE = "best_quiz_score"
        const val KEY_QUIZZES_DONE = "quizzes_completed"
        const val KEY_REVERSE_DONE = "reverse_quizzes_completed"
        const val KEY_HARD_DONE = "hard_quizzes_completed"
    }
}

data class SafariBadge(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
)

data class BadgeStatus(
    val badge: SafariBadge,
    val current: Int,
    val target: Int,
) {
    val unlocked: Boolean get() = current >= target
    val clampedCurrent: Int get() = current.coerceAtMost(target)
}

fun playableAnimalsIn(category: String): List<Animal> =
    animals.filter { it.category == category && clipsFor(it).isNotEmpty() }

fun evaluateBadges(
    progress: ExplorerProgress,
    favorites: Set<String>,
): List<BadgeStatus> {
    val farmNames = playableAnimalsIn("Farm").map { it.name }.toSet()
    val jungleNames = playableAnimalsIn("Jungle").map { it.name }.toSet()
    val oceanNames = playableAnimalsIn("Ocean").map { it.name }.toSet()

    return listOf(
        BadgeStatus(
            badge = SafariBadge(
                id = "first_roar",
                title = "First Roar",
                description = "Listen to your first animal sound",
                icon = Icons.Rounded.GraphicEq,
                color = Color(0xFFF6D05A),
            ),
            current = progress.listenedAnimals.size,
            target = 1,
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "curious_ears",
                title = "Curious Ears",
                description = "Listen to 10 different animals",
                icon = Icons.Rounded.Hearing,
                color = Color(0xFFDCEAD9),
            ),
            current = progress.listenedAnimals.size,
            target = 10,
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "ocean_explorer",
                title = "Ocean Explorer",
                description = "Listen to all Ocean animals",
                icon = Icons.Rounded.Water,
                color = Color(0xFFD7EBEF),
            ),
            current = progress.listenedAnimals.count { it in oceanNames },
            target = oceanNames.size.coerceAtLeast(1),
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "farm_friend",
                title = "Farm Friend",
                description = "Listen to all Farm animals",
                icon = Icons.Rounded.Pets,
                color = Color(0xFFF4DFD2),
            ),
            current = progress.listenedAnimals.count { it in farmNames },
            target = farmNames.size.coerceAtLeast(1),
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "jungle_tracker",
                title = "Jungle Tracker",
                description = "Listen to all Jungle animals",
                icon = Icons.Rounded.Forest,
                color = Color(0xFFE6EBC2),
            ),
            current = progress.listenedAnimals.count { it in jungleNames },
            target = jungleNames.size.coerceAtLeast(1),
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "favorite_keeper",
                title = "Favorite Keeper",
                description = "Save 5 favorite animal sounds",
                icon = Icons.Rounded.Favorite,
                color = Color(0xFFFBE7DC),
            ),
            current = favorites.size,
            target = 5,
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "quiz_rookie",
                title = "Quiz Rookie",
                description = "Complete your first sound quiz",
                icon = Icons.Rounded.Quiz,
                color = Color(0xFFE5E0EF),
            ),
            current = progress.quizzesCompleted,
            target = 1,
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "voice_detective",
                title = "Voice Detective",
                description = "Finish a Find the Voice quiz",
                icon = Icons.Rounded.AutoAwesome,
                color = Color(0xFFF9D8AF),
            ),
            current = progress.reverseQuizzesCompleted,
            target = 1,
        ),
        BadgeStatus(
            badge = SafariBadge(
                id = "eagle_ears",
                title = "Eagle Ears",
                description = "Score 10/10 on any quiz",
                icon = Icons.Rounded.EmojiEvents,
                color = Color(0xFFF9E7A9),
            ),
            current = progress.bestQuizScore,
            target = 10,
        ),
    )
}
