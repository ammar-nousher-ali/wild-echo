package com.origo.wildecho.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.origo.wildecho.audio.AndroidStoryNotificationController
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.audio.StoryAudioController
import com.origo.wildecho.data.AnimalFamilyPack
import com.origo.wildecho.data.ExplorerProgressStore
import com.origo.wildecho.data.HabitatSorterMode
import com.origo.wildecho.data.HideAndSeekScene
import com.origo.wildecho.data.MemoryDifficulty
import com.origo.wildecho.data.NightExpedition
import com.origo.wildecho.data.ProEntitlementRepository
import com.origo.wildecho.data.QuizDifficulty
import com.origo.wildecho.data.QuizMode
import com.origo.wildecho.data.SpeciesInfoRepository
import com.origo.wildecho.data.StoryBookmarkStore
import com.origo.wildecho.data.StoryRepository
import com.origo.wildecho.data.animals
import com.origo.wildecho.viewmodel.BabyParentMatchViewModel
import com.origo.wildecho.viewmodel.HabitatSorterViewModel
import com.origo.wildecho.viewmodel.HideAndSeekViewModel
import com.origo.wildecho.viewmodel.NightFlashlightViewModel
import com.origo.wildecho.viewmodel.SoundMemoryViewModel
import com.origo.wildecho.viewmodel.StoryViewModel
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
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.origo.wildecho.WildEchoApp
import kotlinx.coroutines.delay

private sealed interface GatedAction {
    val gateKey: String
    val description: String

    data class UnlockPro(val featureTitle: String) : GatedAction {
        override val gateKey: String get() = featureTitle
        override val description: String
            get() = "\"$featureTitle\" is part of Wild Echo Pro. Solve this quick question to continue."
    }

    data class ShareAnimalFact(val shareText: String) : GatedAction {
        override val gateKey: String get() = "share_fact"
        override val description: String
            get() = "Sharing opens another app on this device. Solve this quick question to continue."
    }

    data object RestorePurchases : GatedAction {
        override val gateKey: String get() = "restore_purchases"
        override val description: String
            get() = "Check Google Play for an existing Wild Echo Pro subscription. Solve this quick question to continue."
    }

    data object OpenPrivacyPolicy : GatedAction {
        override val gateKey: String get() = "privacy_policy"
        override val description: String
            get() = "Opening the Privacy Policy leaves the app in your web browser. Solve this quick question to continue."
    }
}

@Composable
fun ZooApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("zoosounds", Context.MODE_PRIVATE) }
    val progressStore = remember { ExplorerProgressStore(prefs) }
    val speciesInfoRepository = remember(context) { SpeciesInfoRepository(context.applicationContext) }
    var explorerProgress by remember { mutableStateOf(progressStore.load()) }
    val storyViewModel: StoryViewModel = viewModel(
        factory = remember(context) {
            val appContext = context.applicationContext
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appPrefs = appContext.getSharedPreferences("zoosounds", Context.MODE_PRIVATE)
                    return StoryViewModel(
                        storyRepository = StoryRepository(appContext),
                        bookmarkStore = StoryBookmarkStore(appPrefs),
                        entitlementRepository = ProEntitlementRepository(appPrefs),
                        audioController = StoryAudioController(appContext),
                        notificationController = AndroidStoryNotificationController(appContext),
                    ) as T
                }
            }
        },
    )
    val storyState by storyViewModel.uiState.collectAsState()
    val memoryViewModel: SoundMemoryViewModel = viewModel()
    val memoryState by memoryViewModel.uiState.collectAsState()
    val habitatViewModel: HabitatSorterViewModel = viewModel()
    val habitatState by habitatViewModel.uiState.collectAsState()
    val hideAndSeekViewModel: HideAndSeekViewModel = viewModel()
    val hideAndSeekState by hideAndSeekViewModel.uiState.collectAsState()
    val babyParentViewModel: BabyParentMatchViewModel = viewModel()
    val babyParentState by babyParentViewModel.uiState.collectAsState()
    val flashlightViewModel: NightFlashlightViewModel = viewModel()
    val flashlightState by flashlightViewModel.uiState.collectAsState()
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
    var activeMiniGame by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingGatedAction by remember { mutableStateOf<GatedAction?>(null) }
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
                flashlightViewModel.stopTimers()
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
    BackHandler(storyState.activeStory != null || selected != null || activeMiniGame != null || tab != 0) {
        audio.stop()
        when {
            storyState.activeStory != null -> storyViewModel.closeStoryPlayer()
            selected != null -> selected = null
            activeMiniGame != null -> activeMiniGame = null
            else -> tab = 0
        }
    }
    Box(Modifier.fillMaxSize()) {
        Scaffold(containerColor = Cream, bottomBar = {
        NavigationBar(containerColor = Cream, tonalElevation = 0.dp) {
            val labels = listOf("Home", "Favorites", "Stories", "Play", "Settings")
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
                        activeMiniGame = null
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
                    animal = animal,
                    audio = audio,
                    speciesInfo = remember(animal.name) { speciesInfoRepository.getInfoFor(animal) },
                    isProUnlocked = storyState.isProUnlocked,
                    saved = animal.name in favorites,
                    favorite = { favorite(animal.name) },
                    onRequestShare = { shareText ->
                        audio.stop()
                        pendingGatedAction = GatedAction.ShareAnimalFact(shareText)
                    },
                    onUnlockProFact = {
                        audio.stop()
                        pendingGatedAction = GatedAction.UnlockPro("Junior Field Guide · ${animal.name} Deep-Dive")
                    },
                    back = { selected = null },
                )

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

                tab == 3 && activeMiniGame == "memory" -> SoundMemoryScreen(
                    state = memoryState,
                    audio = audio,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectDifficulty = { difficulty ->
                        audio.stop()
                        if (difficulty.isPro && !storyState.isProUnlocked) {
                            pendingGatedAction = GatedAction.UnlockPro("Sound Memory · Explorer Mode (4 × 3)")
                        } else {
                            memoryViewModel.startNewGame(difficulty)
                        }
                    },
                    onCardTapped = { cardId ->
                        memoryViewModel.onCardTapped(
                            cardId = cardId,
                            onPlayAnimalSound = { played -> audio.play(played) },
                        )
                    },
                    onPlayAgain = {
                        audio.stop()
                        memoryViewModel.startNewGame(memoryState.difficulty, nextLevel = false)
                    },
                    onNextLevel = {
                        audio.stop()
                        if (memoryState.difficulty == MemoryDifficulty.EASY) {
                            if (storyState.isProUnlocked) {
                                memoryViewModel.startNewGame(MemoryDifficulty.EXPLORER, nextLevel = false)
                            } else {
                                pendingGatedAction = GatedAction.UnlockPro("Sound Memory · Explorer Mode (4 × 3)")
                            }
                        } else {
                            memoryViewModel.startNewGame(MemoryDifficulty.EXPLORER, nextLevel = true)
                        }
                    },
                    onBack = {
                        audio.stop()
                        activeMiniGame = null
                    },
                )

                tab == 3 && activeMiniGame == "habitat" -> HabitatSorterScreen(
                    state = habitatState,
                    audio = audio,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectMode = { mode ->
                        audio.stop()
                        if (mode.isPro && !storyState.isProUnlocked) {
                            pendingGatedAction = GatedAction.UnlockPro("Habitat Sorter · Endless Safari Mode")
                        } else {
                            habitatViewModel.startMode(mode)
                        }
                    },
                    onReplaySound = { animal -> audio.play(animal) },
                    onSubmitHabitat = { habitat ->
                        habitatViewModel.submitHabitat(
                            chosen = habitat,
                            onPlayAnimalSound = { animal -> audio.play(animal) },
                        )
                    },
                    onPlayAnotherRound = {
                        audio.stop()
                        habitatViewModel.startMode(habitatState.mode)
                    },
                    onStartEndlessMode = {
                        audio.stop()
                        if (storyState.isProUnlocked) {
                            habitatViewModel.startMode(HabitatSorterMode.ENDLESS_STREAK)
                        } else {
                            pendingGatedAction = GatedAction.UnlockPro("Habitat Sorter · Endless Safari Mode")
                        }
                    },
                    onBack = {
                        audio.stop()
                        activeMiniGame = null
                    },
                )

                tab == 3 && activeMiniGame == "hide_and_seek" -> HideAndSeekScreen(
                    state = hideAndSeekState,
                    audio = audio,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectScene = { scene ->
                        audio.stop()
                        if (scene.isPro && !storyState.isProUnlocked) {
                            pendingGatedAction = GatedAction.UnlockPro("Who's Hiding? · ${scene.label}")
                        } else {
                            hideAndSeekViewModel.startScene(scene)
                        }
                    },
                    onPlayClue = { animal -> audio.play(animal) },
                    onReplayClueClick = { hideAndSeekViewModel.replayClue() },
                    onSpotTapped = { index ->
                        hideAndSeekViewModel.onSpotTapped(
                            spotIndex = index,
                            onPlayAnimalSound = { animal -> audio.play(animal) },
                        )
                    },
                    onNextRound = {
                        audio.stop()
                        hideAndSeekViewModel.nextRound()
                    },
                    onPlayAgain = {
                        audio.stop()
                        hideAndSeekViewModel.startScene(hideAndSeekState.scene)
                    },
                    onBack = {
                        audio.stop()
                        activeMiniGame = null
                    },
                )

                tab == 3 && activeMiniGame == "baby_parent" -> BabyParentMatchScreen(
                    state = babyParentState,
                    audio = audio,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectPack = { pack ->
                        audio.stop()
                        if (pack.isPro && !storyState.isProUnlocked) {
                            pendingGatedAction = GatedAction.UnlockPro("Baby & Parent · ${pack.label}")
                        } else {
                            babyParentViewModel.startPack(pack)
                        }
                    },
                    onPlayParentSound = { animal -> audio.play(animal, pitch = 1.0f) },
                    onBabyChoiceTapped = { choice ->
                        babyParentViewModel.onBabyChoiceTapped(
                            choice = choice,
                            onPlayBabySound = { animal -> audio.play(animal, pitch = 1.22f) },
                            onPlayParentSound = { animal -> audio.play(animal, pitch = 1.0f) },
                        )
                    },
                    onNextRound = {
                        audio.stop()
                        babyParentViewModel.nextRound()
                    },
                    onPlayAgain = {
                        audio.stop()
                        babyParentViewModel.startPack(babyParentState.pack)
                    },
                    onBack = {
                        audio.stop()
                        activeMiniGame = null
                    },
                )

                tab == 3 && activeMiniGame == "flashlight" -> NightFlashlightScreen(
                    state = flashlightState,
                    isProUnlocked = storyState.isProUnlocked,
                    onSelectExpedition = { expedition ->
                        audio.stop()
                        if (expedition.isPro && !storyState.isProUnlocked) {
                            flashlightViewModel.stopTimers()
                            pendingGatedAction = GatedAction.UnlockPro("Night Safari · ${expedition.label}")
                        } else {
                            flashlightViewModel.startExpedition(expedition)
                        }
                    },
                    onPlayClue = { animal -> audio.play(animal) },
                    onReplayClick = { flashlightViewModel.replaySound() },
                    onAnimalDiscovered = {
                        flashlightViewModel.onAnimalDiscovered(
                            onPlayAnimalSound = { animal -> audio.play(animal) },
                        )
                    },
                    onNextRound = {
                        audio.stop()
                        flashlightViewModel.nextRound()
                    },
                    onPlayAgain = {
                        audio.stop()
                        flashlightViewModel.startExpedition(flashlightState.expedition)
                    },
                    onStopTimers = { flashlightViewModel.stopTimers() },
                    onBack = {
                        audio.stop()
                        flashlightViewModel.stopTimers()
                        activeMiniGame = null
                    },
                )

                tab == 3 && activeMiniGame == "quiz" -> QuizScreen(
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
                    close = { audio.stop(); activeMiniGame = null },
                )

                tab == 3 -> PlayHubScreen(
                    isProUnlocked = storyState.isProUnlocked,
                    onOpenSoundMemory = {
                        audio.stop()
                        memoryViewModel.startNewGame(MemoryDifficulty.EASY)
                        activeMiniGame = "memory"
                    },
                    onOpenHabitatSorter = {
                        audio.stop()
                        habitatViewModel.startMode(HabitatSorterMode.STANDARD)
                        activeMiniGame = "habitat"
                    },
                    onOpenHideAndSeek = {
                        audio.stop()
                        hideAndSeekViewModel.startScene(HideAndSeekScene.SUNNY_MEADOW)
                        activeMiniGame = "hide_and_seek"
                    },
                    onOpenBabyParentMatch = {
                        audio.stop()
                        babyParentViewModel.startPack(AnimalFamilyPack.FARM_FAMILIES)
                        activeMiniGame = "baby_parent"
                    },
                    onOpenNightFlashlight = {
                        audio.stop()
                        flashlightViewModel.startExpedition(NightExpedition.BACKYARD_NIGHT)
                        activeMiniGame = "flashlight"
                    },
                    onOpenSoundQuiz = {
                        audio.stop()
                        activeMiniGame = "quiz"
                    },
                    onOpenProfile = { profile = true },
                )
                else -> SettingsScreen(
                    audio = audio,
                    favorites = favorites.size,
                    isProUnlocked = storyState.isProUnlocked,
                    restoreStatusMessage = storyState.settingsRestoreMessage,
                    onRestorePurchases = { pendingGatedAction = GatedAction.RestorePurchases },
                    onOpenPrivacyPolicy = { pendingGatedAction = GatedAction.OpenPrivacyPolicy },
                    debugSimulateFree = storyState.debugSimulateFree,
                    onToggleDebugSimulateFree = { storyViewModel.toggleDebugSimulateFree(it) },
                )
            }
        }
    }
    val activeGateAction = storyState.pendingLockedStory?.let { GatedAction.UnlockPro(it.title) }
        ?: pendingGatedAction
    if (activeGateAction != null) {
        ParentalGateDialog(
            storyTitle = activeGateAction.gateKey,
            description = activeGateAction.description,
            onDismiss = {
                storyViewModel.dismissParentalGate()
                pendingGatedAction = null
            },
            onVerified = {
                pendingGatedAction = null
                when (activeGateAction) {
                    is GatedAction.UnlockPro -> storyViewModel.onParentalGatePassed()
                    is GatedAction.ShareAnimalFact -> {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, activeGateAction.shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Share animal"))
                        }
                    }
                    GatedAction.RestorePurchases -> storyViewModel.restoreProPurchasesFromSettings()
                    GatedAction.OpenPrivacyPolicy -> {
                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(WildEchoApp.PRIVACY_POLICY_URL),
                        )
                        runCatching { context.startActivity(browserIntent) }
                    }
                }
            },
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
