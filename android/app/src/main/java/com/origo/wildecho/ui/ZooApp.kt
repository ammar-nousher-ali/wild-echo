package com.origo.wildecho.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.audio.StoryAudioController
import com.origo.wildecho.data.AnimalFamilyPack
import com.origo.wildecho.data.AuthApiClient
import com.origo.wildecho.data.AuthMode
import com.origo.wildecho.data.AuthRepository
import com.origo.wildecho.data.AuthSessionStore
import com.origo.wildecho.data.ExplorerProgressStore
import com.origo.wildecho.data.FeedApiClient
import com.origo.wildecho.data.FeedRepository
import com.origo.wildecho.data.HabitatSorterMode
import com.origo.wildecho.data.HideAndSeekScene
import com.origo.wildecho.data.MemoryDifficulty
import com.origo.wildecho.data.NightExpedition
import com.origo.wildecho.data.QuizDifficulty
import com.origo.wildecho.data.QuizMode
import com.origo.wildecho.data.SpeciesInfoRepository
import com.origo.wildecho.data.StoryBookmarkStore
import com.origo.wildecho.data.StoryRepository
import com.origo.wildecho.data.animals
import com.origo.wildecho.viewmodel.AuthViewModel
import com.origo.wildecho.viewmodel.BabyParentMatchViewModel
import com.origo.wildecho.viewmodel.FeedViewModel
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
import kotlinx.coroutines.launch

private sealed interface GatedAction {
    val gateKey: String
    val description: String

    data class ShareAnimalFact(val shareText: String) : GatedAction {
        override val gateKey: String get() = "share_fact"
        override val description: String
            get() = "Sharing opens another app on this device. Solve this quick question to continue."
    }

    data object OpenPrivacyPolicy : GatedAction {
        override val gateKey: String get() = "privacy_policy"
        override val description: String
            get() = "Opening the Privacy Policy leaves the app in your web browser. Solve this quick question to continue."
    }

    data class OpenAuth(val initialMode: AuthMode) : GatedAction {
        override val gateKey: String get() = "auth_${initialMode.name.lowercase()}"
        override val description: String
            get() = "Parent accounts are for grown-ups only. Solve this quick question to continue."
    }
}

@Composable
fun ZooApp(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSelectThemeMode: (ThemeMode) -> Unit = {},
) {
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
                        audioController = StoryAudioController(appContext),
                    ) as T
                }
            }
        },
    )
    val storyState by storyViewModel.uiState.collectAsState()
    val authViewModel: AuthViewModel = viewModel(
        factory = remember(context) {
            val appContext = context.applicationContext
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val authPrefs = appContext.getSharedPreferences("wildecho_auth", Context.MODE_PRIVATE)
                    return AuthViewModel(
                        repository = AuthRepository(
                            apiClient = AuthApiClient(),
                            sessionStore = AuthSessionStore(authPrefs),
                        ),
                    ) as T
                }
            }
        },
    )
    val authState by authViewModel.uiState.collectAsState()
    val feedViewModel: FeedViewModel = viewModel(
        factory = remember(context) {
            val appContext = context.applicationContext
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val authPrefs = appContext.getSharedPreferences("wildecho_auth", Context.MODE_PRIVATE)
                    return FeedViewModel(
                        repository = FeedRepository(
                            apiClient = FeedApiClient(),
                            sessionStore = AuthSessionStore(authPrefs),
                        ),
                    ) as T
                }
            }
        },
    )
    val feedState by feedViewModel.uiState.collectAsState()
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
    var homeFavoritesOnly by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var activeMiniGame by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }
    var showAuthScreen by rememberSaveable { mutableStateOf(false) }
    var pendingGatedAction by remember { mutableStateOf<GatedAction?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }
    LaunchedEffect(tab) {
        if (tab == 1) {
            feedViewModel.ensureLoaded()
        }
    }
    LaunchedEffect(authState.currentUser?.id) {
        if (tab == 1) {
            feedViewModel.refresh()
        }
    }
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
    val isTopLevelScreen = !showAuthScreen &&
        !showSettingsScreen &&
        !feedState.isComposerOpen &&
        storyState.activeStory == null &&
        selected == null &&
        activeMiniGame == null

    BackHandler(drawerState.isOpen || !isTopLevelScreen || tab != 0) {
        audio.stop()
        when {
            drawerState.isOpen -> closeDrawer()
            showAuthScreen -> showAuthScreen = false
            showSettingsScreen -> showSettingsScreen = false
            feedState.isComposerOpen -> feedViewModel.closeComposer()
            storyState.activeStory != null -> storyViewModel.closeStoryPlayer()
            selected != null -> selected = null
            activeMiniGame != null -> activeMiniGame = null
            else -> tab = 0
        }
    }
    val isTablet = isTabletLayout()
    val navLabels = listOf("Home", "Feed", "Stories", "Play")
    val navIcons = listOf(
        Icons.Rounded.Home,
        Icons.Rounded.DynamicFeed,
        Icons.Rounded.AutoStories,
        Icons.Rounded.Extension,
    )
    fun selectTab(index: Int) {
        audio.stop()
        storyViewModel.closeStoryPlayer()
        feedViewModel.closeComposer()
        feedViewModel.closeComments()
        showAuthScreen = false
        showSettingsScreen = false
        selected = null
        activeMiniGame = null
        tab = index.coerceIn(0, navLabels.lastIndex)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevelScreen,
        drawerContent = {
            AppNavigationDrawerSheet(
                currentUser = authState.currentUser,
                isSettingsSelected = showSettingsScreen,
                onOpenSettings = {
                    audio.stop()
                    closeDrawer()
                    showSettingsScreen = true
                },
                onClose = closeDrawer,
            )
        },
    ) {
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                if (!isTablet) {
                    NavigationBar(containerColor = Cream, tonalElevation = 0.dp) {
                        navLabels.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = tab == index,
                                onClick = { selectTab(index) },
                                icon = { Icon(navIcons[index], null) },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = ForestSoft,
                                    selectedIconColor = Forest,
                                    selectedTextColor = Forest,
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted,
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (isTablet) {
                    NavigationRail(
                        containerColor = WildEchoPalette.navRail,
                        contentColor = Ink,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(Modifier.height(12.dp))
                        IconButton(onClick = openDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open settings menu", tint = Ink)
                        }
                        Spacer(Modifier.height(12.dp))
                        navLabels.forEachIndexed { index, label ->
                            NavigationRailItem(
                                selected = tab == index,
                                onClick = { selectTab(index) },
                                icon = { Icon(navIcons[index], contentDescription = label) },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = NavigationRailItemDefaults.colors(
                                    indicatorColor = ForestSoft,
                                    selectedIconColor = Forest,
                                    selectedTextColor = Forest,
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted,
                                ),
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    VerticalDivider(
                        thickness = 1.dp,
                        color = Hairline,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
            val animal = animals.find { it.name == selected }
            when {
                showAuthScreen -> AuthScreen(
                    state = authState,
                    onSelectMode = { authViewModel.selectMode(it) },
                    onNameChanged = { authViewModel.onNameChanged(it) },
                    onEmailChanged = { authViewModel.onEmailChanged(it) },
                    onPasswordChanged = { authViewModel.onPasswordChanged(it) },
                    onConfirmPasswordChanged = { authViewModel.onConfirmPasswordChanged(it) },
                    onTogglePasswordVisibility = { authViewModel.togglePasswordVisibility() },
                    onFillDebugSample = { authViewModel.fillDebugSampleData() },
                    onSubmit = {
                        authViewModel.submit(onSuccess = { showAuthScreen = false })
                    },
                    onBack = { showAuthScreen = false },
                )

                showSettingsScreen -> SettingsScreen(
                    audio = audio,
                    favorites = favorites.size,
                    themeMode = themeMode,
                    onSelectThemeMode = onSelectThemeMode,
                    currentUser = authState.currentUser,
                    isAuthBusy = authState.isLoading,
                    onOpenSignIn = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                    onOpenSignUp = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_UP) },
                    onSignOut = { authViewModel.signOut() },
                    onOpenProfile = { profile = true },
                    onOpenPrivacyPolicy = { pendingGatedAction = GatedAction.OpenPrivacyPolicy },
                    onBack = { showSettingsScreen = false },
                )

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
                    isProUnlocked = true,
                    saved = animal.name in favorites,
                    favorite = { favorite(animal.name) },
                    onRequestShare = { shareText ->
                        audio.stop()
                        pendingGatedAction = GatedAction.ShareAnimalFact(shareText)
                    },
                    onUnlockProFact = {},
                    back = { selected = null },
                )

                tab == 0 -> HomeScreen(
                    favorites = favorites,
                    audio = audio,
                    open = { selected = it.name },
                    favorite = { favorite(it) },
                    profile = { profile = true },
                    onlyFavorites = homeFavoritesOnly,
                    onToggleFavorites = { homeFavoritesOnly = it },
                    onOpenDrawer = openDrawer,
                )

                tab == 1 -> FeedScreen(
                    state = feedState,
                    currentUser = authState.currentUser,
                    onRefresh = { feedViewModel.refresh() },
                    onSelectCategory = { feedViewModel.selectCategory(it) },
                    onSearchQueryChanged = { feedViewModel.onSearchQueryChanged(it) },
                    onOpenComposer = { feedViewModel.openComposer(it) },
                    onCloseComposer = { feedViewModel.closeComposer() },
                    onComposerCategoryChanged = { feedViewModel.onComposerCategoryChanged(it) },
                    onComposerAnimalNameChanged = { feedViewModel.onComposerAnimalNameChanged(it) },
                    onComposerPetNameChanged = { feedViewModel.onComposerPetNameChanged(it) },
                    onComposerTitleChanged = { feedViewModel.onComposerTitleChanged(it) },
                    onComposerBodyChanged = { feedViewModel.onComposerBodyChanged(it) },
                    onComposerTreatmentNotesChanged = { feedViewModel.onComposerTreatmentNotesChanged(it) },
                    onSubmitPost = {
                        feedViewModel.submitPost(
                            onRequireAuth = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                        )
                    },
                    onToggleLike = { post ->
                        feedViewModel.toggleLike(
                            post = post,
                            onRequireAuth = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                        )
                    },
                    onDeletePost = { postId ->
                        feedViewModel.deletePost(
                            postId = postId,
                            onRequireAuth = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                        )
                    },
                    onOpenComments = { feedViewModel.openComments(it) },
                    onCloseComments = { feedViewModel.closeComments() },
                    onCommentDraftChanged = { feedViewModel.onCommentDraftChanged(it) },
                    onSubmitComment = {
                        feedViewModel.submitComment(
                            onRequireAuth = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                        )
                    },
                    onRequireAuth = { pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN) },
                    onOpenProfile = { profile = true },
                    onOpenDrawer = openDrawer,
                )

                tab == 2 -> StoriesScreen(
                    stories = storyState.stories,
                    bookmarks = storyState.bookmarks,
                    isProUnlocked = true,
                    onSelectStory = { story ->
                        audio.stop()
                        storyViewModel.onStoryClicked(story)
                    },
                    onOpenProfile = { profile = true },
                    onOpenDrawer = openDrawer,
                )

                tab == 3 && activeMiniGame == "memory" -> AdaptiveCenteredContainer(maxWidth = 740.dp) {
                    SoundMemoryScreen(
                        state = memoryState,
                        audio = audio,
                        isProUnlocked = true,
                        onSelectDifficulty = { difficulty ->
                            audio.stop()
                            memoryViewModel.startNewGame(difficulty)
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
                                memoryViewModel.startNewGame(MemoryDifficulty.EXPLORER, nextLevel = false)
                            } else {
                                memoryViewModel.startNewGame(MemoryDifficulty.EXPLORER, nextLevel = true)
                            }
                        },
                        onBack = {
                            audio.stop()
                            activeMiniGame = null
                        },
                    )
                }

                tab == 3 && activeMiniGame == "habitat" -> AdaptiveCenteredContainer(maxWidth = 740.dp) {
                    HabitatSorterScreen(
                        state = habitatState,
                        audio = audio,
                        isProUnlocked = true,
                        onSelectMode = { mode ->
                            audio.stop()
                            habitatViewModel.startMode(mode)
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
                            habitatViewModel.startMode(HabitatSorterMode.ENDLESS_STREAK)
                        },
                        onBack = {
                            audio.stop()
                            activeMiniGame = null
                        },
                    )
                }

                tab == 3 && activeMiniGame == "hide_and_seek" -> AdaptiveCenteredContainer(maxWidth = 740.dp) {
                    HideAndSeekScreen(
                        state = hideAndSeekState,
                        audio = audio,
                        isProUnlocked = true,
                        onSelectScene = { scene ->
                            audio.stop()
                            hideAndSeekViewModel.startScene(scene)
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
                }

                tab == 3 && activeMiniGame == "baby_parent" -> AdaptiveCenteredContainer(maxWidth = 740.dp) {
                    BabyParentMatchScreen(
                        state = babyParentState,
                        audio = audio,
                        isProUnlocked = true,
                        onSelectPack = { pack ->
                            audio.stop()
                            babyParentViewModel.startPack(pack)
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
                }

                tab == 3 && activeMiniGame == "flashlight" -> NightFlashlightScreen(
                    state = flashlightState,
                    isProUnlocked = true,
                    onSelectExpedition = { expedition ->
                        audio.stop()
                        flashlightViewModel.startExpedition(expedition)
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

                tab == 3 && activeMiniGame == "quiz" -> AdaptiveCenteredContainer(maxWidth = 740.dp) {
                    QuizScreen(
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
                }

                else -> PlayHubScreen(
                    isProUnlocked = true,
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
                    onOpenDrawer = openDrawer,
                )
            }
                }
            }
        }
    val activeGateAction = pendingGatedAction
    if (activeGateAction != null) {
        ParentalGateDialog(
            storyTitle = activeGateAction.gateKey,
            description = activeGateAction.description,
            onDismiss = { pendingGatedAction = null },
            onVerified = {
                pendingGatedAction = null
                when (activeGateAction) {
                    is GatedAction.ShareAnimalFact -> {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, activeGateAction.shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Share animal"))
                        }
                    }
                    GatedAction.OpenPrivacyPolicy -> {
                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(WildEchoApp.PRIVACY_POLICY_URL),
                        )
                        runCatching { context.startActivity(browserIntent) }
                    }
                    is GatedAction.OpenAuth -> {
                        audio.stop()
                        authViewModel.openFlow(activeGateAction.initialMode)
                        showAuthScreen = true
                    }
                }
            },
        )
    }
    }
    }
    if (profile) {
        StickerBookDialog(
            progress = explorerProgress,
            favorites = favorites,
            currentUser = authState.currentUser,
            onOpenAccount = {
                profile = false
                if (authState.isSignedIn) {
                    showSettingsScreen = true
                } else {
                    pendingGatedAction = GatedAction.OpenAuth(AuthMode.SIGN_IN)
                }
            },
            onViewFavorites = {
                profile = false
                homeFavoritesOnly = true
                selectTab(0)
            },
            onDismiss = { profile = false },
        )
    }
}
