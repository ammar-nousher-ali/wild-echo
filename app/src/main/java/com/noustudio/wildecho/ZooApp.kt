package com.noustudio.wildecho

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

@Composable
fun ZooApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("zoosounds", Context.MODE_PRIVATE) }
    val progressStore = remember { ExplorerProgressStore(prefs) }
    var explorerProgress by remember { mutableStateOf(progressStore.load()) }
    val storyViewModel: StoryViewModel = viewModel()
    val storyState by storyViewModel.uiState.collectAsState()
    val audio = remember {
        SoundEngine(context).apply {
            volume = prefs.getFloat("volume", .8f); loop = prefs.getBoolean("loop", false)
        }
    }
    LaunchedEffect(audio) {
        audio.onAnimalPlayed = { played ->
            if (played.name !in explorerProgress.listenedAnimals) {
                val updated = explorerProgress.copy(
                    listenedAnimals = explorerProgress.listenedAnimals + played.name,
                )
                explorerProgress = updated
                progressStore.save(updated)
            }
        }
    }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var favorites by remember {
        mutableStateOf(
            prefs.getStringSet("favorites", emptySet())!!.toSet()
        )
    }
    var profile by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                audio.pause()
                storyViewModel.onAppBackgrounded()
            }
        }
        (context as ComponentActivity).lifecycle.addObserver(observer)
        onDispose { context.lifecycle.removeObserver(observer); audio.stop() }
    }
    LaunchedEffect(audio) {
        while (true) {
            audio.update(); delay(80)
        }
    }
    LaunchedEffect(audio.volume, audio.loop) {
        prefs.edit().putFloat("volume", audio.volume).putBoolean("loop", audio.loop).apply()
    }
    fun favorite(name: String) {
        favorites = if (name in favorites) favorites - name else favorites + name; prefs.edit()
            .putStringSet("favorites", favorites).apply()
    }
    BackHandler(storyState.activeStory != null || selected != null || tab != 0) {
        audio.stop()
        when {
            storyState.activeStory != null -> storyViewModel.closeStoryPlayer()
            selected != null -> selected = null
            else -> tab = 0
        }
    }
    Box(Modifier.fillMaxSize()) {
        Scaffold(containerColor = Cream, bottomBar = {
        NavigationBar(containerColor = Cream, tonalElevation = 0.dp) {
            val labels = listOf("Home", "Favorites", "Stories", "Quiz", "Settings")
            val icons = listOf(
                Icons.Rounded.Home,
                Icons.Rounded.FavoriteBorder,
                Icons.Rounded.AutoStories,
                Icons.Rounded.Extension,
                Icons.Rounded.Settings
            )
            labels.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = tab == index,
                    onClick = {
                        audio.stop()
                        storyViewModel.closeStoryPlayer()
                        selected = null
                        tab = index
                    },
                    icon = { Icon(icons[index], null) },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color(0xFFE1EBD8),
                        selectedIconColor = Forest,
                        selectedTextColor = Forest,
                        unselectedIconColor = Muted,
                        unselectedTextColor = Muted
                    )
                )
            }
        }
    }) { padding ->
        Box(Modifier
            .fillMaxSize()
            .padding(padding)) {
            val animal = animals.find { it.name == selected }
            when {
                storyState.activeStory != null -> StoryPlayerScreen(
                    state = storyState,
                    onBack = { storyViewModel.closeStoryPlayer() },
                    onTogglePlayPause = { storyViewModel.togglePlayPause() },
                    onRewind = {
                        val sec = if (storyState.activeStory?.isLongTale == true) 15 else 10
                        storyViewModel.rewindBySeconds(sec)
                    },
                    onSkipNext = { storyViewModel.skipToNextSegment() },
                    onPreviousChapter = { storyViewModel.previousChapter() },
                    onNextChapter = { storyViewModel.nextChapter() },
                    onSelectChapter = { storyViewModel.goToChapter(it) },
                    onTapAnimalCue = { storyViewModel.onAnimalActionTapped() },
                    onToggleAutoPlayCues = { storyViewModel.toggleAutoPlayCues(it) },
                    onToggleAmbientBed = { storyViewModel.toggleAmbientBed(it) },
                    onSelectNarrationStyle = { storyViewModel.selectNarrationStyle(it) },
                    onSelectSleepTimer = { storyViewModel.selectSleepTimer(it) },
                )

                animal != null -> PlayerScreen(
                    animal,
                    audio,
                    animal.name in favorites,
                    { favorite(animal.name) },
                    { selected = null })

                tab == 0 -> HomeScreen(
                    favorites,
                    audio,
                    { selected = it.name },
                    { favorite(it) },
                    { profile = true })

                tab == 1 -> FavoritesScreen(
                    favorites,
                    audio,
                    { selected = it.name },
                    { favorite(it) },
                    { profile = true })

                tab == 2 -> StoriesScreen(
                    stories = storyState.stories,
                    bookmarks = storyState.bookmarks,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectStory = { story ->
                        audio.stop()
                        storyViewModel.onStoryClicked(story)
                    },
                    onOpenProfile = { profile = true },
                )

                tab == 3 -> QuizScreen(
                    audio = audio,
                    onQuizCompleted = { score, _, mode, difficulty ->
                        val updated = explorerProgress.copy(
                            bestQuizScore = maxOf(explorerProgress.bestQuizScore, score),
                            quizzesCompleted = explorerProgress.quizzesCompleted + 1,
                            reverseQuizzesCompleted = explorerProgress.reverseQuizzesCompleted +
                                if (mode == QuizMode.FIND_VOICE) 1 else 0,
                            hardQuizzesCompleted = explorerProgress.hardQuizzesCompleted +
                                if (difficulty == QuizDifficulty.HARD) 1 else 0,
                        )
                        explorerProgress = updated
                        progressStore.save(updated)
                    },
                    close = { audio.stop(); tab = 0 },
                )
                else -> SettingsScreen(
                    audio = audio,
                    favorites = favorites.size,
                    debugSimulateFree = storyState.debugSimulateFree,
                    onToggleDebugSimulateFree = { storyViewModel.toggleDebugSimulateFree(it) },
                )
            }
        }
    }
    storyState.pendingLockedStory?.let { lockedStory ->
        ParentalGateDialog(
            storyTitle = lockedStory.title,
            onDismiss = { storyViewModel.dismissParentalGate() },
            onVerified = { storyViewModel.onParentalGatePassed() },
        )
    }
    if (storyState.showPaywallDialog) {
        ProPaywallDialog(
            message = storyState.paywallMessage,
            onCustomerInfoUpdated = { storyViewModel.onCustomerInfoUpdated(it) },
            onRestorePurchases = { storyViewModel.restoreProPurchases() },
            onPreviewUnlock = { storyViewModel.unlockProLocallyForPreview() },
            onDismiss = { storyViewModel.dismissPaywall() },
        )
    }
    }
    if (profile) {
        StickerBookDialog(
            progress = explorerProgress,
            favorites = favorites,
            onViewFavorites = { profile = false; tab = 1 },
            onDismiss = { profile = false },
        )
    }
}
