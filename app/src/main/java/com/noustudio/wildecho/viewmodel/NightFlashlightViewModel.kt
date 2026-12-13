package com.noustudio.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noustudio.wildecho.audio.MatchChimePlayer
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.FlashlightRound
import com.noustudio.wildecho.data.NightExpedition
import com.noustudio.wildecho.data.generateNightFlashlightSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NightFlashlightUiState(
    val expedition: NightExpedition = NightExpedition.BACKYARD_NIGHT,
    val rounds: List<FlashlightRound> = generateNightFlashlightSession(NightExpedition.BACKYARD_NIGHT),
    val currentRoundIndex: Int = 0,
    val foundAnimals: List<Animal> = emptyList(),
    val isFound: Boolean = false,
    val showRippleHint: Boolean = false,
    val clueTrigger: Int = 1,
    val isCompleted: Boolean = false,
) {
    val currentRound: FlashlightRound?
        get() = rounds.getOrNull(currentRoundIndex)

    val totalRounds: Int get() = rounds.size
}

/** Pure MVVM ViewModel with zero Android Context or UI references. */
class NightFlashlightViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(NightFlashlightUiState())
    val uiState: StateFlow<NightFlashlightUiState> = _uiState.asStateFlow()

    private var clueLoopJob: Job? = null
    private var hintDelayJob: Job? = null

    fun startExpedition(expedition: NightExpedition = _uiState.value.expedition) {
        stopTimers()
        val nextClue = _uiState.value.clueTrigger + 1
        _uiState.value = NightFlashlightUiState(
            expedition = expedition,
            rounds = generateNightFlashlightSession(expedition),
            clueTrigger = nextClue,
        )
        startRoundTimers()
    }

    fun replaySound() {
        val state = _uiState.value
        if (state.isCompleted) return
        _uiState.update { it.copy(clueTrigger = it.clueTrigger + 1) }
    }

    fun onAnimalDiscovered(
        onPlayAnimalSound: (Animal) -> Unit,
        onMatchChime: () -> Unit = { MatchChimePlayer.playGentleChime() },
    ) {
        val state = _uiState.value
        if (state.isFound || state.isCompleted) return
        val round = state.currentRound ?: return

        stopTimers()
        _uiState.update {
            it.copy(
                isFound = true,
                showRippleHint = false,
                foundAnimals = it.foundAnimals + round.targetAnimal,
            )
        }
        onMatchChime()
        onPlayAnimalSound(round.targetAnimal)
    }

    fun nextRound() {
        stopTimers()
        val state = _uiState.value
        val nextIndex = state.currentRoundIndex + 1
        if (nextIndex >= state.rounds.size) {
            _uiState.update { it.copy(isCompleted = true) }
        } else {
            _uiState.update {
                it.copy(
                    currentRoundIndex = nextIndex,
                    isFound = false,
                    showRippleHint = false,
                    clueTrigger = it.clueTrigger + 1,
                )
            }
            startRoundTimers()
        }
    }

    fun stopTimers() {
        clueLoopJob?.cancel()
        clueLoopJob = null
        hintDelayJob?.cancel()
        hintDelayJob = null
    }

    private fun startRoundTimers() {
        stopTimers()
        clueLoopJob = viewModelScope.launch {
            while (true) {
                delay(CLUE_REPEAT_MS)
                val state = _uiState.value
                if (state.isFound || state.isCompleted) break
                _uiState.update { it.copy(clueTrigger = it.clueTrigger + 1) }
            }
        }
        hintDelayJob = viewModelScope.launch {
            delay(HINT_RIPPLE_DELAY_MS)
            val state = _uiState.value
            if (!state.isFound && !state.isCompleted) {
                _uiState.update { it.copy(showRippleHint = true) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimers()
    }

    private companion object {
        const val CLUE_REPEAT_MS = 4_500L
        const val HINT_RIPPLE_DELAY_MS = 10_000L
    }
}
