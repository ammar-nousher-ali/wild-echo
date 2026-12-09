package com.noustudio.wildecho

import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    favorites: Set<String>,
    audio: SoundEngine,
    open: (Animal) -> Unit,
    favorite: (String) -> Unit,
    profile: () -> Unit,
) {
    AnimalBrowser(
        onlyFavorites = false,
        favorites = favorites,
        audio = audio,
        open = open,
        favorite = favorite,
        profile = profile,
    )
}
