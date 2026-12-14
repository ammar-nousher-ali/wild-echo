package com.origo.wildecho.ui

import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import androidx.compose.runtime.Composable

@Composable
fun FavoritesScreen(
    favorites: Set<String>,
    audio: SoundEngine,
    open: (Animal) -> Unit,
    favorite: (String) -> Unit,
    profile: () -> Unit,
) {
    AnimalBrowser(
        onlyFavorites = true,
        favorites = favorites,
        audio = audio,
        open = open,
        favorite = favorite,
        profile = profile,
    )
}
