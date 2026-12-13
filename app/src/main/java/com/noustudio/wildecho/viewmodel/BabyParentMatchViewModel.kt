package com.noustudio.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import com.noustudio.wildecho.audio.MatchChimePlayer
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.AnimalFamilyPack
import com.noustudio.wildecho.data.AnimalFamilyPair
import com.noustudio.wildecho.data.BabyParentRound
import com.noustudio.wildecho.data.generateBabyParentSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BabyParentUiState(
    val pack: AnimalFamilyPack = AnimalFamilyPack.FARM_FAMILIES,
    val rounds: List<BabyParentRound> = generateBabyParentSession(AnimalFamilyPack.FARM_FAMILIES),
    val currentRoundIndex: Int = 0,
    val reunitedCount: Int = 0,
    val isReunited: Boolean = false,
    val lastWrongAnimalName: String? = null,
    val bounceTrigger: Int = 0,
    val feedbackMessage: String? = null,
    val autoPlayTrigger: Int = 1,
    val isCompleted: Boolean = false,
) {
    val currentRound: BabyParentRound?
        get() = rounds.getOrNull(currentRoundIndex)

    val totalRounds: Int get() = rounds.size
}

/** Pure MVVM ViewModel with zero Android Context or UI references. */
class BabyParentMatchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BabyParentUiState())
    val uiState: StateFlow<BabyParentUiState> = _uiState.asStateFlow()

    fun startPack(pack: AnimalFamilyPack = _uiState.value.pack) {
        val nextAutoPlay = _uiState.value.autoPlayTrigger + 1
        _uiState.value = BabyParentUiState(
            pack = pack,
            rounds = generateBabyParentSession(pack),
            autoPlayTrigger = nextAutoPlay,
        )
    }

    fun onBabyChoiceTapped(
        choice: AnimalFamilyPair,
        onPlayBabySound: (Animal) -> Unit,
        onPlayParentSound: (Animal) -> Unit,
        onMatchChime: () -> Unit = { MatchChimePlayer.playGentleChime() },
    ) {
        val state = _uiState.value
        if (state.isReunited || state.isCompleted) return
        val round = state.currentRound ?: return

        if (choice.animal.name == round.parent.animal.name) {
            _uiState.update {
                it.copy(
                    isReunited = true,
                    reunitedCount = it.reunitedCount + 1,
                    lastWrongAnimalName = null,
                    feedbackMessage = "${round.parent.animal.name} & ${choice.babyName} — Family Reunited!",
                )
            }
            onMatchChime()
            onPlayParentSound(round.parent.animal)
        } else {
            _uiState.update {
                it.copy(
                    lastWrongAnimalName = choice.animal.name,
                    bounceTrigger = it.bounceTrigger + 1,
                    feedbackMessage = "That's a ${choice.babyName}—a ${choice.animal.name}'s baby! Try again",
                )
            }
            onPlayBabySound(choice.animal)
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
                    isReunited = false,
                    lastWrongAnimalName = null,
                    feedbackMessage = null,
                    autoPlayTrigger = it.autoPlayTrigger + 1,
                )
            }
        }
    }
}
