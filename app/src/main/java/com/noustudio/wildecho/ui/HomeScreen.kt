package com.noustudio.wildecho.ui

import com.noustudio.wildecho.audio.SoundEngine
import com.noustudio.wildecho.data.Animal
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
