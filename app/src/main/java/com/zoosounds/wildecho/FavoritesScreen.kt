package com.zoosounds.wildecho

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
