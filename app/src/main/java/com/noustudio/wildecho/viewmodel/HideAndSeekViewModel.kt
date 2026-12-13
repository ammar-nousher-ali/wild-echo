package com.noustudio.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import com.noustudio.wildecho.audio.MatchChimePlayer
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.HideAndSeekRound
import com.noustudio.wildecho.data.HideAndSeekScene
import com.noustudio.wildecho.data.generateHideAndSeekSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HideAndSeekUiState(
    val scene: HideAndSeekScene = HideAndSeekScene.SUNNY_MEADOW,
    val rounds: List<HideAndSeekRound> = generateHideAndSeekSession(HideAndSeekScene.SUNNY_MEADOW),
    val currentRoundIndex: Int = 0,
    val foundAnimals: List<Animal> = emptyList(),
    val checkedDecoyIndices: Set<Int> = emptySet(),
    val isRevealed: Boolean = false,
    val feedbackMessage: String? = null,
    val clueTrigger: Int = 1,
    val isCompleted: Boolean = false,
) {
    val currentRound: HideAndSeekRound?
        get() = rounds.getOrNull(currentRoundIndex)

    val totalRounds: Int get() = rounds.size
}

/** Pure MVVM ViewModel with zero Android Context or UI references. */
class HideAndSeekViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HideAndSeekUiState())
    val uiState: StateFlow<HideAndSeekUiState> = _uiState.asStateFlow()

    fun startScene(scene: HideAndSeekScene = _uiState.value.scene) {
        val nextClue = _uiState.value.clueTrigger + 1
        _uiState.value = HideAndSeekUiState(
            scene = scene,
            rounds = generateHideAndSeekSession(scene),
            clueTrigger = nextClue,
        )
    }

    fun replayClue() {
        val state = _uiState.value
        if (state.isCompleted) return
        _uiState.update { it.copy(clueTrigger = it.clueTrigger + 1) }
    }

    fun onSpotTapped(
        spotIndex: Int,
        onPlayAnimalSound: (Animal) -> Unit,
        onMatchChime: () -> Unit = { MatchChimePlayer.playGentleChime() },
    ) {
        val state = _uiState.value
        if (state.isRevealed || state.isCompleted) return
        val round = state.currentRound ?: return
        if (spotIndex !in round.spots.indices) return

        if (spotIndex == round.targetIndex) {
            val target = round.targetAnimal
            _uiState.update {
                it.copy(
                    isRevealed = true,
                    foundAnimals = it.foundAnimals + target,
                    feedbackMessage = "You found the ${target.name}!",
                )
            }
            onPlayAnimalSound(target)
            onMatchChime()
        } else {
            _uiState.update {
                it.copy(
                    checkedDecoyIndices = it.checkedDecoyIndices + spotIndex,
                    feedbackMessage = "Not here—listen again!",
                )
            }
        }
    }

    fun nextRound() {
        val state = _uiState.value
        val nextIndex = state.currentRoundIndex + 1
        if (nextIndex >= state.rounds.size) {
            _uiState.update { it.copy(isCompleted = true) }
        } else {
            _uiState.update {
                it.copy(
                    currentRoundIndex = nextIndex,
                    checkedDecoyIndices = emptySet(),
                    isRevealed = false,
                    feedbackMessage = null,
                    clueTrigger = it.clueTrigger + 1,
                )
            }
        }
    }
}
