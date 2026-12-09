package com.zoosounds.wildecho

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

/** Loads offline bedtime stories from `assets/stories.json` and resolves bundled raw audio IDs. */
class StoryRepository(private val context: Context) {

    fun loadStories(): List<BedtimeStory> {
        val jsonText = context.assets.open("stories.json").bufferedReader().use { it.readText() }
        return parseStoriesJson(jsonText)
    }

    fun resolveRawResId(resName: String?): Int? {
        if (resName.isNullOrBlank()) return null
        val id = context.resources.getIdentifier(resName, "raw", context.packageName)
        return id.takeIf { it != 0 }
    }

    fun resolveAnimalSoundResId(segment: StorySegment): Int? {
        resolveRawResId(segment.animalSoundRes)?.let { return it }
        return suppliedClips[segment.animalId]?.firstOrNull()?.resource
    }
}

internal fun parseStoriesJson(jsonText: String): List<BedtimeStory> {
    val array = JSONArray(jsonText)
    return List(array.length()) { index ->
        parseStory(array.getJSONObject(index))
    }
}

private fun parseStory(obj: JSONObject): BedtimeStory {
    val featured = obj.getJSONArray("featuredAnimals")
    val featuredList = List(featured.length()) { featured.getString(it) }

    val segmentsArray = obj.getJSONArray("segments")
    val segments = List(segmentsArray.length()) { i ->
        val seg = segmentsArray.getJSONObject(i)
        StorySegment(
            segmentId = seg.getString("segmentId"),
            narrationAudioRes = seg.optString("narrationAudioRes").takeIf { it.isNotBlank() && it != "null" },
            subtitleText = seg.getString("subtitleText"),
            durationMs = seg.optLong("durationMs", 6500L),
            animalId = seg.getString("animalId"),
            animalSoundRes = seg.optString("animalSoundRes").takeIf { it.isNotBlank() && it != "null" },
            interactionMode = runCatching {
                StoryInteractionMode.valueOf(seg.getString("interactionMode"))
            }.getOrDefault(StoryInteractionMode.AUTO_PLAY),
            promptText = seg.optString("promptText", ""),
        )
    }

    return BedtimeStory(
        id = obj.getString("id"),
        title = obj.getString("title"),
        subtitle = obj.getString("subtitle"),
        durationMinutes = obj.optInt("durationMinutes", 4),
        isPro = obj.optBoolean("isPro", false),
        cardColor = parseHexColor(obj.optString("cardColorHex", "#DCEAD9")),
        featuredAnimals = featuredList,
        segments = segments,
    )
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val colorInt = cleaned.toLongOrNull(16) ?: 0xDCEAD9L
    return if (cleaned.length == 6) Color(0xFF000000L or colorInt) else Color(colorInt)
}
