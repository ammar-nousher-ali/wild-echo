package com.noustudio.wildecho.data

import android.content.Context
import org.json.JSONObject

data class SpeciesInfo(
    val animalClass: String,
    val region: String,
    val superpowerBadge: String,
    val factCards: List<String>,
)

/** Loads offline educational species metadata for every animal from `assets/species_guide.json`. */
class SpeciesInfoRepository(private val context: Context) {
    private val cache: Map<String, SpeciesInfo> by lazy { loadAll() }

    fun getInfoFor(animal: Animal): SpeciesInfo =
        cache[animal.name] ?: SpeciesInfo(
            animalClass = animal.category,
            region = animal.category,
            superpowerBadge = animal.subtitle,
            factCards = listOf(animal.fact),
        )

    private fun loadAll(): Map<String, SpeciesInfo> = runCatching {
        val text = context.assets.open("species_guide.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)
        buildMap {
            val keys = root.keys()
            while (keys.hasNext()) {
                val animalName = keys.next()
                val obj = root.getJSONObject(animalName)
                val factsArr = obj.getJSONArray("factCards")
                val facts = List(factsArr.length()) { i -> factsArr.getString(i) }
                put(
                    animalName,
                    SpeciesInfo(
                        animalClass = obj.getString("animalClass"),
                        region = obj.getString("region"),
                        superpowerBadge = obj.getString("superpowerBadge"),
                        factCards = facts,
                    ),
                )
            }
        }
    }.getOrDefault(emptyMap())
}
