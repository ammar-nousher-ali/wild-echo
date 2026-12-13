package com.noustudio.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noustudio.wildecho.audio.MatchChimePlayer
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.MemoryCard
import com.noustudio.wildecho.data.MemoryCardKind
import com.noustudio.wildecho.data.MemoryDifficulty
import com.noustudio.wildecho.data.generateMemoryDeck
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SoundMemoryUiState(
    val difficulty: MemoryDifficulty = MemoryDifficulty.EASY,
    val level: Int = 1,
    val cards: List<MemoryCard> = generateMemoryDeck(MemoryDifficulty.EASY),
    val moves: Int = 0,
    val matchedPairs: Int = 0,
    val isResolvingMismatch: Boolean = false,
    val isCompleted: Boolean = false,
) {
    val totalPairs: Int get() = difficulty.pairCount
}

class SoundMemoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SoundMemoryUiState())
    val uiState: StateFlow<SoundMemoryUiState> = _uiState.asStateFlow()

    private var mismatchJob: Job? = null

    fun startNewGame(
        difficulty: MemoryDifficulty = _uiState.value.difficulty,
        nextLevel: Boolean = false,
    ) {
        mismatchJob?.cancel()
        val levelNumber = when {
            difficulty != _uiState.value.difficulty -> 1
            nextLevel -> _uiState.value.level + 1
            else -> _uiState.value.level
        }
        _uiState.value = SoundMemoryUiState(
            difficulty = difficulty,
            level = levelNumber,
            cards = generateMemoryDeck(difficulty),
        )
    }

    fun onCardTapped(
        cardId: String,
        onPlayAnimalSound: (Animal) -> Unit,
        onMatchChime: () -> Unit = { MatchChimePlayer.playGentleChime() },
    ) {
        val state = _uiState.value
        if (state.isResolvingMismatch || state.isCompleted) return

        val tapped = state.cards.firstOrNull { it.id == cardId } ?: return

        if (tapped.isFaceUp) {
            if (tapped.kind == MemoryCardKind.SOUND) {
                onPlayAnimalSound(tapped.animal)
            }
            return
        }

        val openUnmatched = state.cards.filter { it.isFaceUp && !it.isMatched }
        if (openUnmatched.size >= 2) return

        val updatedCards = state.cards.map { card ->
            if (card.id == cardId) card.copy(isFaceUp = true) else card
        }
        if (tapped.kind == MemoryCardKind.SOUND) {
            onPlayAnimalSound(tapped.animal)
        }

        if (openUnmatched.isEmpty()) {
            _uiState.update { it.copy(cards = updatedCards) }
            return
        }

        val firstCard = openUnmatched.first()
        val nextMoves = state.moves + 1

        if (firstCard.animal.name == tapped.animal.name) {
            val matchedCards = updatedCards.map { card ->
                if (card.id == firstCard.id || card.id == tapped.id) {
                    card.copy(isFaceUp = true, isMatched = true)
                } else {
                    card
                }
            }
            val newMatchedPairs = state.matchedPairs + 1
            val completed = newMatchedPairs >= state.difficulty.pairCount
            _uiState.update {
                it.copy(
                    cards = matchedCards,
                    moves = nextMoves,
                    matchedPairs = newMatchedPairs,
                    isCompleted = completed,
                )
            }
            onMatchChime()
        } else {
            _uiState.update {
                it.copy(
                    cards = updatedCards,
                    moves = nextMoves,
                    isResolvingMismatch = true,
                )
            }
            mismatchJob?.cancel()
            mismatchJob = viewModelScope.launch {
                delay(MISMATCH_FLIP_DELAY_MS)
                _uiState.update { current ->
                    current.copy(
                        cards = current.cards.map { card ->
                            if (card.id == firstCard.id || card.id == tapped.id) {
                                card.copy(isFaceUp = false)
                            } else {
                                card
                            }
                        },
                        isResolvingMismatch = false,
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        mismatchJob?.cancel()
    }

    companion object {
        const val MISMATCH_FLIP_DELAY_MS = 900L
    }
}
