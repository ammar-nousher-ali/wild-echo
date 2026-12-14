package com.origo.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.origo.wildecho.audio.StoryAudioController
import com.origo.wildecho.audio.StoryNotificationController
import com.origo.wildecho.audio.StoryPlaybackBridge
import com.origo.wildecho.data.BedtimeStory
import com.origo.wildecho.data.NarrationStyle
import com.origo.wildecho.data.ProEntitlementRepository
import com.origo.wildecho.data.SleepTimerOption
import com.origo.wildecho.data.StoryBookmark
import com.origo.wildecho.data.StoryBookmarkStore
import com.origo.wildecho.data.StoryChapter
import com.origo.wildecho.data.StoryInteractionMode
import com.origo.wildecho.data.StoryRepository
import com.origo.wildecho.data.StorySegment
import com.revenuecat.purchases.CustomerInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoryUiState(
    val stories: List<BedtimeStory> = emptyList(),
    val bookmarks: Map<String, StoryBookmark> = emptyMap(),
    val isProUnlocked: Boolean = false,
    val debugSimulateFree: Boolean = false,
    val activeStory: BedtimeStory? = null,
    val currentSegmentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val waitingForAnimalTap: Boolean = false,
    val animalCuePlaying: Boolean = false,
    val autoPlayCues: Boolean = false,
    val ambientEnabled: Boolean = true,
    val narrationStyle: NarrationStyle = NarrationStyle.STORYTELLER,
    val storyCompleted: Boolean = false,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingSec: Int = 0,
    val pendingLockedStory: BedtimeStory? = null,
    val showPaywallDialog: Boolean = false,
    val paywallMessage: String? = null,
    val settingsRestoreMessage: String? = null,
) {
    val currentSegment: StorySegment?
        get() = activeStory?.segments?.getOrNull(currentSegmentIndex)

    val currentChapter: StoryChapter?
        get() = activeStory?.chapterForSegment(currentSegmentIndex)
}

/** Pure MVVM ViewModel with zero Android Context or View references. */
class StoryViewModel(
    private val storyRepository: StoryRepository,
    private val bookmarkStore: StoryBookmarkStore,
    private val entitlementRepository: ProEntitlementRepository,
    private val audioController: StoryAudioController,
    private val notificationController: StoryNotificationController,
) : ViewModel() {

    private val loadedStories = storyRepository.loadStories()

    private val _uiState = MutableStateFlow(
        StoryUiState(
            stories = loadedStories,
            bookmarks = bookmarkStore.loadAll(loadedStories),
            isProUnlocked = entitlementRepository.isProUnlocked.value,
            debugSimulateFree = entitlementRepository.debugSimulateFree.value,
        ),
    )
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    private var sleepTimerJob: Job? = null
    private var fadeOutJob: Job? = null
    private var advanceDelayJob: Job? = null

    init {
        viewModelScope.launch {
            entitlementRepository.isProUnlocked.collect { unlocked ->
                _uiState.update { it.copy(isProUnlocked = unlocked) }
            }
        }
        viewModelScope.launch {
            entitlementRepository.debugSimulateFree.collect { simulateFree ->
                _uiState.update { it.copy(debugSimulateFree = simulateFree) }
            }
        }
        entitlementRepository.startListening()
        entitlementRepository.refreshEntitlement()

        audioController.onAudioFocusLost = { onAudioFocusLost() }
        StoryPlaybackBridge.onTogglePlayPause = { togglePlayPause() }
        StoryPlaybackBridge.onRewind15s = { rewindBySeconds(15) }
        StoryPlaybackBridge.onStopPlayback = { closeStoryPlayer() }
    }

    fun onAudioFocusLost() {
        _uiState.update { it.copy(isPlaying = false, animalCuePlaying = false) }
        syncPlaybackNotification()
    }

    fun onStoryClicked(story: BedtimeStory) {
        if (story.isPro && !_uiState.value.isProUnlocked) {
            _uiState.update { it.copy(pendingLockedStory = story) }
            return
        }
        startOrResumeStory(story)
    }

    fun dismissParentalGate() {
        _uiState.update { it.copy(pendingLockedStory = null) }
    }

    fun onParentalGatePassed() {
        _uiState.update {
            it.copy(
                pendingLockedStory = null,
                showPaywallDialog = true,
                paywallMessage = null,
            )
        }
    }

    fun dismissPaywall() {
        _uiState.update { it.copy(showPaywallDialog = false, paywallMessage = null) }
    }

    fun restoreProPurchases() {
        entitlementRepository.restorePurchases { unlocked ->
            _uiState.update {
                it.copy(
                    isProUnlocked = unlocked,
                    showPaywallDialog = !unlocked,
                    paywallMessage = if (unlocked) null else "No active Wild Echo Pro subscription found.",
                )
            }
        }
    }

    fun restoreProPurchasesFromSettings() {
        entitlementRepository.restorePurchases { unlocked ->
            _uiState.update {
                it.copy(
                    isProUnlocked = unlocked,
                    settingsRestoreMessage = if (unlocked) {
                        "Wild Echo Pro is active on this device."
                    } else {
                        "No active Wild Echo Pro subscription found."
                    },
                )
            }
        }
    }

    fun onCustomerInfoUpdated(customerInfo: CustomerInfo) {
        val unlocked = entitlementRepository.applyCustomerInfo(customerInfo)
        if (unlocked) {
            _uiState.update { it.copy(showPaywallDialog = false, paywallMessage = null) }
        }
    }

    fun toggleDebugSimulateFree(enabled: Boolean) {
        entitlementRepository.setDebugSimulateFree(enabled)
    }

    fun unlockProLocallyForPreview() {
        entitlementRepository.updateCachedEntitlement(true)
        _uiState.update { it.copy(showPaywallDialog = false, paywallMessage = null) }
    }

    fun startOrResumeStory(story: BedtimeStory, forceRestart: Boolean = false) {
        advanceDelayJob?.cancel()
        fadeOutJob?.cancel()
        audioController.stopAll()
        audioController.setMasterVolume(1f)

        val bookmark = _uiState.value.bookmarks[story.id]
        val resumeIndex = if (!forceRestart && bookmark != null && bookmark.isInProgress) {
            bookmark.lastSegmentIndex.coerceIn(0, (story.segments.size - 1).coerceAtLeast(0))
        } else {
            0
        }

        val defaultHandsFree = story.isLongTale
        val ambientOn = story.isLongTale && !story.ambientSoundscape.isNullOrBlank()

        _uiState.update {
            it.copy(
                activeStory = story,
                currentSegmentIndex = resumeIndex,
                isPlaying = true,
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                autoPlayCues = defaultHandsFree,
                ambientEnabled = ambientOn,
                storyCompleted = false,
            )
        }

        saveBookmarkForCurrentPosition(completed = false)
        if (ambientOn) {
            audioController.startAmbientBed(story.ambientSoundscape)
        }
        syncPlaybackNotification()
        playCurrentSegment()
    }

    fun closeStoryPlayer() {
        advanceDelayJob?.cancel()
        fadeOutJob?.cancel()
        cancelSleepTimer()
        audioController.stopAll()
        audioController.setMasterVolume(1f)
        notificationController.stop()
        _uiState.update {
            it.copy(
                activeStory = null,
                currentSegmentIndex = 0,
                isPlaying = false,
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                storyCompleted = false,
            )
        }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        val story = state.activeStory ?: return
        if (state.storyCompleted) {
            startOrResumeStory(story, forceRestart = true)
            return
        }
        if (state.isPlaying) {
            advanceDelayJob?.cancel()
            fadeOutJob?.cancel()
            audioController.pauseAll()
            _uiState.update { it.copy(isPlaying = false, animalCuePlaying = false) }
            syncPlaybackNotification()
        } else {
            audioController.setMasterVolume(1f)
            _uiState.update { it.copy(isPlaying = true) }
            if (state.ambientEnabled && story.ambientSoundscape != null) {
                audioController.startAmbientBed(story.ambientSoundscape)
            }
            syncPlaybackNotification()
            if (state.waitingForAnimalTap) {
                if (state.autoPlayCues) onAnimalActionTapped()
            } else if (!audioController.resumeNarrationIfMediaPlayer()) {
                playCurrentSegment()
            }
        }
    }

    fun rewindBySeconds(seconds: Int = 15) {
        val state = _uiState.value
        val story = state.activeStory ?: return
        advanceDelayJob?.cancel()
        if (audioController.rewindNarration(seconds * 1000)) {
            _uiState.update { it.copy(waitingForAnimalTap = false, isPlaying = true) }
            syncPlaybackNotification()
            return
        }
        val targetIndex = if (state.waitingForAnimalTap) {
            state.currentSegmentIndex
        } else {
            (state.currentSegmentIndex - 1).coerceAtLeast(0)
        }
        jumpToSegment(targetIndex, story)
    }

    fun skipToNextSegment() {
        advanceDelayJob?.cancel()
        audioController.stopAll()
        val story = _uiState.value.activeStory
        if (story != null && _uiState.value.ambientEnabled && story.ambientSoundscape != null) {
            audioController.startAmbientBed(story.ambientSoundscape)
        }
        advanceToNextSegment()
    }

    fun goToChapter(chapterIndex: Int) {
        val story = _uiState.value.activeStory ?: return
        val firstSeg = story.firstSegmentIndexOfChapter(chapterIndex)
        jumpToSegment(firstSeg, story)
    }

    fun previousChapter() {
        val story = _uiState.value.activeStory ?: return
        val currentChap = _uiState.value.currentChapter?.chapterIndex ?: 0
        goToChapter((currentChap - 1).coerceAtLeast(0))
    }

    fun nextChapter() {
        val story = _uiState.value.activeStory ?: return
        if (story.chapters.isEmpty()) return
        val currentChap = _uiState.value.currentChapter?.chapterIndex ?: 0
        val maxChap = story.chapters.maxOf { it.chapterIndex }
        goToChapter((currentChap + 1).coerceAtMost(maxChap))
    }

    fun toggleAutoPlayCues(enabled: Boolean) {
        _uiState.update { it.copy(autoPlayCues = enabled) }
        if (enabled && _uiState.value.waitingForAnimalTap && _uiState.value.isPlaying) {
            onAnimalActionTapped()
        }
    }

    fun toggleAmbientBed(enabled: Boolean) {
        val story = _uiState.value.activeStory
        _uiState.update { it.copy(ambientEnabled = enabled) }
        if (enabled && _uiState.value.isPlaying && story?.ambientSoundscape != null) {
            audioController.startAmbientBed(story.ambientSoundscape)
        } else {
            audioController.stopAmbientBed()
        }
    }

    fun selectNarrationStyle(style: NarrationStyle) {
        _uiState.update { it.copy(narrationStyle = style) }
        audioController.setNarrationStyle(style)
        if (_uiState.value.isPlaying && !_uiState.value.waitingForAnimalTap && !_uiState.value.animalCuePlaying) {
            playCurrentSegment()
        }
    }

    fun onAnimalActionTapped() {
        val state = _uiState.value
        val segment = state.currentSegment ?: return
        if (state.animalCuePlaying) return

        val soundResId = storyRepository.resolveAnimalSoundResId(segment)
        val shouldAdvanceAfterCue = state.waitingForAnimalTap
        _uiState.update { it.copy(animalCuePlaying = true, waitingForAnimalTap = false) }

        audioController.playAnimalCue(soundResId) {
            _uiState.update { it.copy(animalCuePlaying = false) }
            if (shouldAdvanceAfterCue && _uiState.value.isPlaying) {
                advanceDelayJob?.cancel()
                advanceDelayJob = viewModelScope.launch {
                    delay(800L)
                    if (_uiState.value.isPlaying) advanceToNextSegment()
                }
            }
        }
    }

    fun selectSleepTimer(option: SleepTimerOption) {
        cancelSleepTimer()
        fadeOutJob?.cancel()
        audioController.setMasterVolume(1f)

        if (option == SleepTimerOption.OFF || option == SleepTimerOption.END_OF_CHAPTER || option == SleepTimerOption.END_OF_STORY) {
            _uiState.update {
                it.copy(sleepTimerOption = option, sleepTimerRemainingSec = 0)
            }
            return
        }

        val totalSeconds = option.minutes * 60
        _uiState.update {
            it.copy(sleepTimerOption = option, sleepTimerRemainingSec = totalSeconds)
        }

        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.update { it.copy(sleepTimerRemainingSec = remaining) }
                if (remaining in 1..15) {
                    audioController.setMasterVolume(remaining / 15f)
                }
            }
            pauseFromSleepTimer()
        }
    }

    fun onAppBackgrounded() {
        val state = _uiState.value
        if (state.isPlaying && state.activeStory?.isLongTale != true) {
            advanceDelayJob?.cancel()
            audioController.pauseAll()
            _uiState.update { it.copy(isPlaying = false, animalCuePlaying = false) }
        }
    }

    private fun jumpToSegment(segmentIndex: Int, story: BedtimeStory) {
        advanceDelayJob?.cancel()
        fadeOutJob?.cancel()
        audioController.setMasterVolume(1f)
        _uiState.update {
            it.copy(
                currentSegmentIndex = segmentIndex.coerceIn(0, (story.segments.size - 1).coerceAtLeast(0)),
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                storyCompleted = false,
                isPlaying = true,
            )
        }
        saveBookmarkForCurrentPosition(completed = false)
        if (_uiState.value.ambientEnabled && story.ambientSoundscape != null) {
            audioController.startAmbientBed(story.ambientSoundscape)
        }
        syncPlaybackNotification()
        playCurrentSegment()
    }

    private fun playCurrentSegment() {
        val state = _uiState.value
        val segment = state.currentSegment ?: return
        val narrationResId = storyRepository.resolveRawResId(segment.narrationAudioRes)

        audioController.playNarration(
            narrationResId = narrationResId,
            subtitleText = segment.subtitleText,
            fallbackDurationMs = segment.durationMs,
            utteranceId = "${state.activeStory?.id}_${segment.segmentId}",
            onComplete = { onNarrationSegmentFinished() },
        )
    }

    private fun onNarrationSegmentFinished() {
        val state = _uiState.value
        if (!state.isPlaying) return
        val segment = state.currentSegment ?: return

        val hasSound = storyRepository.resolveAnimalSoundResId(segment) != null
        val shouldAutoTrigger = state.autoPlayCues || segment.interactionMode == StoryInteractionMode.AUTO_PLAY || !hasSound

        if (shouldAutoTrigger) {
            _uiState.update { it.copy(waitingForAnimalTap = true) }
            onAnimalActionTapped()
        } else {
            _uiState.update { it.copy(waitingForAnimalTap = true) }
        }
    }

    private fun advanceToNextSegment() {
        val state = _uiState.value
        val story = state.activeStory ?: return
        val currentSegment = state.currentSegment
        val nextIndex = state.currentSegmentIndex + 1

        if (nextIndex >= story.segments.size) {
            saveBookmarkForCurrentPosition(completed = true)
            audioController.stopAll()
            notificationController.stop()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    waitingForAnimalTap = false,
                    animalCuePlaying = false,
                    storyCompleted = true,
                    sleepTimerOption = SleepTimerOption.OFF,
                    sleepTimerRemainingSec = 0,
                )
            }
            return
        }

        val nextSegment = story.segments[nextIndex]
        val chapterChanged = currentSegment != null && nextSegment.chapterIndex != currentSegment.chapterIndex

        if (chapterChanged && state.sleepTimerOption == SleepTimerOption.END_OF_CHAPTER) {
            _uiState.update { it.copy(currentSegmentIndex = nextIndex) }
            saveBookmarkForCurrentPosition(completed = false)
            fadeOutAndPause(fadeSeconds = 15)
            return
        }

        _uiState.update {
            it.copy(
                currentSegmentIndex = nextIndex,
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                isPlaying = true,
            )
        }
        saveBookmarkForCurrentPosition(completed = false)
        syncPlaybackNotification()
        playCurrentSegment()
    }

    private fun fadeOutAndPause(fadeSeconds: Int) {
        fadeOutJob?.cancel()
        fadeOutJob = viewModelScope.launch {
            for (step in fadeSeconds downTo 1) {
                audioController.setMasterVolume(step.toFloat() / fadeSeconds.toFloat())
                delay(1000L)
            }
            pauseFromSleepTimer()
        }
    }

    private fun pauseFromSleepTimer() {
        audioController.pauseAll()
        audioController.setMasterVolume(1f)
        _uiState.update {
            it.copy(
                isPlaying = false,
                animalCuePlaying = false,
                sleepTimerOption = SleepTimerOption.OFF,
                sleepTimerRemainingSec = 0,
            )
        }
        syncPlaybackNotification()
    }

    private fun saveBookmarkForCurrentPosition(completed: Boolean) {
        val state = _uiState.value
        val story = state.activeStory ?: return
        val chapterIdx = state.currentSegment?.chapterIndex ?: 0
        val bookmark = StoryBookmark(
            storyId = story.id,
            lastChapterIndex = chapterIdx,
            lastSegmentIndex = state.currentSegmentIndex,
            totalSegments = story.segments.size,
            completed = completed,
        )
        bookmarkStore.save(bookmark)
        _uiState.update { it.copy(bookmarks = it.bookmarks + (story.id to bookmark)) }
    }

    private fun syncPlaybackNotification() {
        val state = _uiState.value
        val story = state.activeStory
        if (story != null && story.isLongTale) {
            val subtitle = state.currentChapter?.chapterTitle ?: story.ambientSoundscape.orEmpty()
            notificationController.update(
                title = story.title,
                subtitle = subtitle,
                isPlaying = state.isPlaying,
            )
        } else {
            notificationController.stop()
        }
    }

    private fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        advanceDelayJob?.cancel()
        fadeOutJob?.cancel()
        cancelSleepTimer()
        StoryPlaybackBridge.onTogglePlayPause = null
        StoryPlaybackBridge.onRewind15s = null
        StoryPlaybackBridge.onStopPlayback = null
        notificationController.stop()
        entitlementRepository.stopListening()
        audioController.release()
    }
}
