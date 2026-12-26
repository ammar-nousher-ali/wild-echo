package com.origo.wildecho.ui

import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    favorites: Set<String>,
    audio: SoundEngine,
    open: (Animal) -> Unit,
    favorite: (String) -> Unit,
    profile: () -> Unit,
    onlyFavorites: Boolean = false,
    onToggleFavorites: (Boolean) -> Unit = {},
    onOpenDrawer: () -> Unit = {},
) {
    AnimalBrowser(
        onlyFavorites = onlyFavorites,
        favorites = favorites,
        audio = audio,
        open = open,
        favorite = favorite,
        profile = profile,
        onToggleFavoritesFilter = onToggleFavorites,
        onOpenDrawer = onOpenDrawer,
    )
}
