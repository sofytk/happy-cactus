package ru.sochasapps.happycactus.domain.viewModels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.sochasapps.happycactus.domain.usescase.MeditateCactusUseCase

class MeditationViewModel(
    private val meditateCactusUseCase: MeditateCactusUseCase
) : ViewModel() {

    private val _meditationState = MutableStateFlow(MeditationState.IDLE)
    val meditationState = _meditationState.asStateFlow()


    private val _timeLeft = MutableStateFlow(0)
    val timeLeft = _timeLeft.asStateFlow()

    private val _breathPhase = MutableStateFlow("Вдох")
    val breathPhase = _breathPhase.asStateFlow()

    private var meditationJob: Job? = null

    fun startMeditation(minutes: Int) {
        _meditationState.value = MeditationState.MEDITATING
        _timeLeft.value = minutes * 60
        _breathPhase.value = "Готовность"

        meditationJob = viewModelScope.launch {

            val timerJob = launch {
                while (_timeLeft.value -1  >= 0) {
                    delay(1000)
                    withContext(Dispatchers.Main.immediate) {
                        _timeLeft.value -= 1
                    }
                }
            }

            val breathingJob = launch {
                while (_timeLeft.value > 0) {
                    _breathPhase.value = "Вдох"
                    delay(4000)

                    _breathPhase.value = "Выдох"
                    delay(4000)
                }
            }


            timerJob.join()
            breathingJob.cancel()

            completeMeditation(minutes)
        }
    }

    fun pauseMeditation() {
        meditationJob?.cancel()
        _meditationState.value = MeditationState.PAUSED
    }

    fun resumeMeditation() {
        if (_timeLeft.value > 0) {
            _meditationState.value = MeditationState.MEDITATING
            startMeditation(_timeLeft.value / 60)
        }
    }

    fun stopMeditation() {
        meditationJob?.cancel()
        _meditationState.value = MeditationState.IDLE
        _timeLeft.value = 60
    }

    private suspend fun completeMeditation(minutes: Int) {
        meditateCactusUseCase(minutes)
        _meditationState.value = MeditationState.COMPLETED

        delay(2000)
        _meditationState.value = MeditationState.IDLE
        _timeLeft.value = 60
    }

    enum class MeditationState {
        IDLE, MEDITATING, PAUSED, COMPLETED
    }
}