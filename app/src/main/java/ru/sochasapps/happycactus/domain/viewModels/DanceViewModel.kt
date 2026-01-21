package ru.sochasapps.happycactus.domain.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.sochasapps.happycactus.domain.usescase.DanceCactusUseCase

class DanceViewModel(
    private val danceCactusUseCase: DanceCactusUseCase
) : ViewModel() {

    private val _danceState = MutableStateFlow(DanceState.IDLE)
    val danceState = _danceState.asStateFlow()

    private val _danceMoves = MutableStateFlow<List<DanceMove>>(emptyList())
    val danceMoves = _danceMoves.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    fun startDance() {
        _danceState.value = DanceState.DANCING
        generateDanceMoves()

        viewModelScope.launch {
            delay(30000)
            completeDance()
        }
    }

    fun onMovePerformed(move: DanceMove) {
        if (_danceMoves.value.firstOrNull() == move) {
            _danceMoves.value = _danceMoves.value.drop(1)
            _score.value += 10

            if (_danceMoves.value.isEmpty()) {
                generateDanceMoves()
            }
        }
    }

    fun stopDance() {
        _danceState.value = DanceState.IDLE
        viewModelScope.launch {
            completeDance()
        }

    }

    private fun generateDanceMoves() {
        val moves = listOf(
            DanceMove.LEFT,
            DanceMove.RIGHT,
            DanceMove.UP,
            DanceMove.DOWN,
            DanceMove.SPIN
        ).shuffled().take(5)

        _danceMoves.value = moves
    }

    private suspend fun completeDance() {
        danceCactusUseCase()
        _danceState.value = DanceState.COMPLETED
        delay(2000)
        reset()
    }

    private fun reset() {
        _danceState.value = DanceState.IDLE
        _danceMoves.value = emptyList()
        _score.value = 0
    }

    enum class DanceState {
        IDLE, DANCING, COMPLETED
    }

    enum class DanceMove {
        LEFT, RIGHT, UP, DOWN, SPIN
    }
}