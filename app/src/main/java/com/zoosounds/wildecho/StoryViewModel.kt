package com.zoosounds.wildecho

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoryUiState(
    val stories: List<BedtimeStory> = emptyList(),
    val isProUnlocked: Boolean = false,
    val activeStory: BedtimeStory? = null,
    val currentSegmentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val waitingForAnimalTap: Boolean = false,
    val animalCuePlaying: Boolean = false,
    val autoPlayCues: Boolean = false,
    val storyCompleted: Boolean = false,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingSec: Int = 0,
    val pendingLockedStory: BedtimeStory? = null,
    val showPaywallDialog: Boolean = false,
    val paywallMessage: String? = null,
) {
    val currentSegment: StorySegment?
        get() = activeStory?.segments?.getOrNull(currentSegmentIndex)
}

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("zoosounds", Context.MODE_PRIVATE)
    private val storyRepository = StoryRepository(application)
    private val entitlementRepository = ProEntitlementRepository(prefs)
    private val audioController = StoryAudioController(
        context = application,
        onAudioFocusLost = { _uiState.update { it.copy(isPlaying = false) } },
    )

    private val _uiState = MutableStateFlow(
        StoryUiState(
            stories = storyRepository.loadStories(),
            isProUnlocked = entitlementRepository.isProUnlocked.value,
        ),
    )
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    private var sleepTimerJob: Job? = null
    private var advanceDelayJob: Job? = null

    init {
        viewModelScope.launch {
            entitlementRepository.isProUnlocked.collect { unlocked ->
                _uiState.update { it.copy(isProUnlocked = unlocked) }
            }
        }
        entitlementRepository.refreshEntitlement()
    }

    fun onStoryClicked(story: BedtimeStory) {
        if (story.isPro && !_uiState.value.isProUnlocked) {
            _uiState.update { it.copy(pendingLockedStory = story) }
            return
        }
        startStory(story)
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

    /** Lets parents or testers preview Pro stories locally when RevenueCat API key is still a placeholder. */
    fun unlockProLocallyForPreview() {
        entitlementRepository.updateCachedEntitlement(true)
        _uiState.update { it.copy(showPaywallDialog = false, paywallMessage = null) }
    }

    fun startStory(story: BedtimeStory) {
        advanceDelayJob?.cancel()
        audioController.stopAll()
        audioController.setMasterVolume(1f)
        _uiState.update {
            it.copy(
                activeStory = story,
                currentSegmentIndex = 0,
                isPlaying = true,
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                storyCompleted = false,
            )
        }
        playCurrentSegment()
    }

    fun closeStoryPlayer() {
        advanceDelayJob?.cancel()
        cancelSleepTimer()
        audioController.stopAll()
        audioController.setMasterVolume(1f)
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
            startStory(story)
            return
        }
        if (state.isPlaying) {
            advanceDelayJob?.cancel()
            audioController.pauseAll()
            _uiState.update { it.copy(isPlaying = false, animalCuePlaying = false) }
        } else {
            _uiState.update { it.copy(isPlaying = true) }
            if (state.waitingForAnimalTap) {
                if (state.autoPlayCues) {
                    onAnimalActionTapped()
                }
            } else if (!audioController.resumeNarrationIfMediaPlayer()) {
                playCurrentSegment()
            }
        }
    }

    fun rewindTenSeconds() {
        val state = _uiState.value
        if (state.activeStory == null) return
        advanceDelayJob?.cancel()
        if (audioController.rewindNarration(10_000)) {
            _uiState.update { it.copy(waitingForAnimalTap = false, isPlaying = true) }
            return
        }
        // When using TTS fallback, rewind restarts the current segment (or steps back one segment).
        val targetIndex = if (state.waitingForAnimalTap) {
            state.currentSegmentIndex
        } else {
            (state.currentSegmentIndex - 1).coerceAtLeast(0)
        }
        _uiState.update {
            it.copy(
                currentSegmentIndex = targetIndex,
                waitingForAnimalTap = false,
                animalCuePlaying = false,
                storyCompleted = false,
                isPlaying = true,
            )
        }
        playCurrentSegment()
    }

    fun skipToNextSegment() {
        advanceDelayJob?.cancel()
        audioController.stopAll()
        advanceToNextSegment()
    }

    fun toggleAutoPlayCues(enabled: Boolean) {
        _uiState.update { it.copy(autoPlayCues = enabled) }
        if (enabled && _uiState.value.waitingForAnimalTap && _uiState.value.isPlaying) {
            onAnimalActionTapped()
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
        if (option == SleepTimerOption.OFF) {
            audioController.setMasterVolume(1f)
            _uiState.update {
                it.copy(sleepTimerOption = SleepTimerOption.OFF, sleepTimerRemainingSec = 0)
            }
            return
        }

        val totalSeconds = option.minutes * 60
        audioController.setMasterVolume(1f)
        _uiState.update {
            it.copy(sleepTimerOption = option, sleepTimerRemainingSec = totalSeconds)
        }

        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.update { it.copy(sleepTimerRemainingSec = remaining) }
                // Smoothly fade out volume over the final 10 seconds before pausing.
                if (remaining in 1..10) {
                    audioController.setMasterVolume(remaining / 10f)
                }
            }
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
        }
    }

    fun onAppBackgrounded() {
        if (_uiState.value.isPlaying) {
            advanceDelayJob?.cancel()
            audioController.pauseAll()
            _uiState.update { it.copy(isPlaying = false, animalCuePlaying = false) }
        }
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
        val nextIndex = state.currentSegmentIndex + 1
        if (nextIndex >= story.segments.size) {
            audioController.stopAll()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    waitingForAnimalTap = false,
                    animalCuePlaying = false,
                    storyCompleted = true,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    currentSegmentIndex = nextIndex,
                    waitingForAnimalTap = false,
                    animalCuePlaying = false,
                    isPlaying = true,
                )
            }
            playCurrentSegment()
        }
    }

    private fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        advanceDelayJob?.cancel()
        cancelSleepTimer()
        audioController.release()
    }
}
