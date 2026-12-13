package com.noustudio.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noustudio.wildecho.audio.MatchChimePlayer
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.HabitatSorterMode
import com.noustudio.wildecho.data.SorterHabitat
import com.noustudio.wildecho.data.generateHabitatRound
import com.noustudio.wildecho.data.habitatForAnimal
import com.noustudio.wildecho.data.pickNextEndlessHabitatAnimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HabitatSorterUiState(
    val mode: HabitatSorterMode = HabitatSorterMode.STANDARD,
    val roundAnimals: List<Animal> = generateHabitatRound(),
    val currentIndex: Int = 0,
    val endlessAnimal: Animal? = null,
    val starsCollected: Int = 0,
    val firstTryCorrect: Int = 0,
    val hadWrongAttempt: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isAnimatingCorrect: Boolean = false,
    val matchedHabitat: SorterHabitat? = null,
    val shakeTrigger: Int = 0,
    val feedbackMessage: String? = null,
    val isCompleted: Boolean = false,
    val autoPlayTrigger: Int = 1,
) {
    val activeAnimal: Animal?
        get() = when (mode) {
            HabitatSorterMode.STANDARD -> roundAnimals.getOrNull(currentIndex)
            HabitatSorterMode.ENDLESS_STREAK -> endlessAnimal
        }

    val totalInRound: Int get() = roundAnimals.size

    /** Always awards 1–3 encouraging stars when a round finishes. */
    val earnedRatingStars: Int
        get() = when {
            firstTryCorrect >= 7 -> 3
            firstTryCorrect >= 5 -> 2
            else -> 1
        }
}

/** Pure MVVM ViewModel with zero Android Context or UI references. */
class HabitatSorterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HabitatSorterUiState())
    val uiState: StateFlow<HabitatSorterUiState> = _uiState.asStateFlow()

    private var advanceJob: Job? = null

    fun startMode(mode: HabitatSorterMode = _uiState.value.mode) {
        advanceJob?.cancel()
        val nextTrigger = _uiState.value.autoPlayTrigger + 1
        val preservedBest = _uiState.value.bestStreak

        _uiState.value = when (mode) {
            HabitatSorterMode.STANDARD -> HabitatSorterUiState(
                mode = HabitatSorterMode.STANDARD,
                roundAnimals = generateHabitatRound(),
                bestStreak = preservedBest,
                autoPlayTrigger = nextTrigger,
            )
            HabitatSorterMode.ENDLESS_STREAK -> HabitatSorterUiState(
                mode = HabitatSorterMode.ENDLESS_STREAK,
                roundAnimals = emptyList(),
                endlessAnimal = pickNextEndlessHabitatAnimal(previousName = null),
                bestStreak = preservedBest,
                autoPlayTrigger = nextTrigger,
            )
        }
    }

    fun submitHabitat(
        chosen: SorterHabitat,
        onPlayAnimalSound: (Animal) -> Unit,
        onMatchChime: () -> Unit = { MatchChimePlayer.playGentleChime() },
    ) {
        val state = _uiState.value
        if (state.isAnimatingCorrect || state.isCompleted) return
        val animal = state.activeAnimal ?: return
        val expected = habitatForAnimal(animal) ?: return

        if (chosen == expected) {
            val newStars = state.starsCollected + 1
            val newFirstTry = if (!state.hadWrongAttempt) state.firstTryCorrect + 1 else state.firstTryCorrect
            val newStreak = state.currentStreak + 1
            val newBest = maxOf(state.bestStreak, newStreak)

            _uiState.update {
                it.copy(
                    starsCollected = newStars,
                    firstTryCorrect = newFirstTry,
                    currentStreak = newStreak,
                    bestStreak = newBest,
                    isAnimatingCorrect = true,
                    matchedHabitat = chosen,
                    feedbackMessage = "Yes! The ${animal.name} lives in the ${chosen.label}!",
                )
            }

            onPlayAnimalSound(animal)
            onMatchChime()

            advanceJob?.cancel()
            advanceJob = viewModelScope.launch {
                delay(CORRECT_ANIMATION_MS)
                advanceToNextAnimal()
            }
        } else {
            _uiState.update {
                it.copy(
                    hadWrongAttempt = true,
                    currentStreak = 0,
                    shakeTrigger = it.shakeTrigger + 1,
                    feedbackMessage = "Listen closely—where does the ${animal.name} live?",
                )
            }
        }
    }

    private fun advanceToNextAnimal() {
        val state = _uiState.value
        when (state.mode) {
            HabitatSorterMode.STANDARD -> {
                val nextIndex = state.currentIndex + 1
                if (nextIndex >= state.roundAnimals.size) {
                    _uiState.update {
                        it.copy(
                            isAnimatingCorrect = false,
                            matchedHabitat = null,
                            isCompleted = true,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            currentIndex = nextIndex,
                            hadWrongAttempt = false,
                            isAnimatingCorrect = false,
                            matchedHabitat = null,
                            feedbackMessage = null,
                            autoPlayTrigger = it.autoPlayTrigger + 1,
                        )
                    }
                }
            }
            HabitatSorterMode.ENDLESS_STREAK -> {
                val nextAnimal = pickNextEndlessHabitatAnimal(previousName = state.endlessAnimal?.name)
                _uiState.update {
                    it.copy(
                        endlessAnimal = nextAnimal,
                        hadWrongAttempt = false,
                        isAnimatingCorrect = false,
                        matchedHabitat = null,
                        feedbackMessage = null,
                        autoPlayTrigger = it.autoPlayTrigger + 1,
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        advanceJob?.cancel()
    }

    private companion object {
        const val CORRECT_ANIMATION_MS = 680L
    }
}
