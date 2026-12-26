package com.origo.wildecho.data

import androidx.compose.ui.graphics.Color

enum class FeedCategory(
    val apiValue: String,
    val label: String,
    val badgeColor: Color,
    val accentColor: Color,
    val bodyHint: String,
    val showsTreatmentField: Boolean = false,
) {
    PET_STORY(
        apiValue = "pet_story",
        label = "Pet Story",
        badgeColor = Color(0xFFE4EFDE),
        accentColor = Color(0xFF2E6F40),
        bodyHint = "Share a memorable moment, milestone, or sweet story about your pet or an animal you met.",
    ),
    DAILY_ROUTINE(
        apiValue = "daily_routine",
        label = "Daily Routine",
        badgeColor = Color(0xFFD7EBEF),
        accentColor = Color(0xFF2E6E82),
        bodyHint = "Describe feeding times, play schedules, walks, enrichment, or bedtime habits that work well.",
    ),
    ANIMAL_FACT(
        apiValue = "animal_fact",
        label = "Animal Fact",
        badgeColor = Color(0xFFF9E7A9),
        accentColor = Color(0xFF9C721B),
        bodyHint = "Teach the community something surprising or fascinating about wildlife or pets.",
    ),
    INCIDENT(
        apiValue = "incident",
        label = "Incident",
        badgeColor = Color(0xFFF4DFD2),
        accentColor = Color(0xFFA8522E),
        bodyHint = "Share an animal encounter, rescue, or safety lesson—and what helped resolve it.",
        showsTreatmentField = true,
    ),
    HEALTH_CARE(
        apiValue = "health_care",
        label = "Health & Care",
        badgeColor = Color(0xFFE5E0EF),
        accentColor = Color(0xFF5D4B82),
        bodyHint = "Describe symptoms or health challenges your pet faced and what your vet or care routine did.",
        showsTreatmentField = true,
    );

    companion object {
        fun fromApiValue(value: String): FeedCategory =
            entries.firstOrNull { it.apiValue == value } ?: PET_STORY
    }
}

data class FeedPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val category: FeedCategory,
    val animalName: String,
    val petName: String,
    val title: String,
    val body: String,
    val treatmentNotes: String,
    val likeCount: Int,
    val commentCount: Int,
    val likedByMe: Boolean,
    val createdAt: String,
)

data class FeedComment(
    val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val body: String,
    val createdAt: String,
)

data class LikeUpdate(
    val liked: Boolean,
    val likeCount: Int,
)

sealed interface FeedResult<out T> {
    data class Success<T>(val data: T) : FeedResult<T>
    data class Error(
        val message: String,
        val unauthorized: Boolean = false,
    ) : FeedResult<Nothing>
}
