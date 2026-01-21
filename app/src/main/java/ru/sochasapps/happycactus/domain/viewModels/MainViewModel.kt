package ru.sochasapps.happycactus.domain.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.sochasapps.happycactus.data.preferences.AppPreferences
import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.usescase.DanceCactusUseCase
import ru.sochasapps.happycactus.domain.usescase.GetCactusUseCase
import ru.sochasapps.happycactus.domain.usescase.UpdateMoodUseCase
import ru.sochasapps.happycactus.domain.usescase.WaterCactusUseCase
import java.util.Timer
import java.util.TimerTask

class MainViewModel(
    private val getCactusUseCase: GetCactusUseCase,
    private val waterCactusUseCase: WaterCactusUseCase,
    private val danceCactusUseCase: DanceCactusUseCase,
    private val updateMoodUseCase: UpdateMoodUseCase,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _cactusState = MutableStateFlow<Cactus?>(null)
    val cactusState = _cactusState.asStateFlow()

    private val _showMoodDialog = MutableStateFlow(false)
    val showMoodDialog = _showMoodDialog.asStateFlow()

    private val _showPremiumDialog = MutableStateFlow(false)
    val showPremiumDialog = _showPremiumDialog.asStateFlow()

    private val _isWatering = MutableStateFlow(false)
    val isWatering = _isWatering.asStateFlow()

    private val _isDancing = MutableStateFlow(false)
    val isDancing = _isDancing.asStateFlow()

    private val _isMeditation = MutableStateFlow(false)
    val isMeditation = _isMeditation.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _currentAnimation = MutableStateFlow("")
    val currentAnimation = _currentAnimation.asStateFlow()

    private var timer: Timer? = null

    init {
        startDecayTimer()
        viewModelScope.launch {
            loadCactus()
            startAutoMoodUpdates()
            _isLoading.value = false
        }
        updateCactusWithDecay()
    }

    private fun startDecayTimer() {
        timer = Timer()
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                updateCactusWithDecay()
            }
        }, 0, 30 * 60 * 1000)
    }

    fun updateCactusWithDecay() {
        _cactusState.value = _cactusState.value?.getCurrentState()
    }

    private suspend fun loadCactus() {
        _cactusState.value = getCactusUseCase()
    }

    fun onMoodClick() {
        _showMoodDialog.value = true
    }

    fun setAnimation(animationType: String) {
        _currentAnimation.value = animationType
        println("DEBUG ViewModel: Анимация установлена: '$animationType'")

        if (animationType == "dance") {
            _isDancing.value = true
        } else if (animationType.isEmpty()) {
            _isDancing.value = false
        }
    }


    fun onMeditateClick() {

    }

    fun onDanceClick() {
        viewModelScope.launch {
            val cactus = _cactusState.value
            if (cactus?.canDance == true) {
                _isDancing.value = true
                _currentAnimation.value = "dance"

                danceCactusUseCase()
                loadCactus()

                delay(3000)
                _isDancing.value = false
                _currentAnimation.value = ""
            }
        }
    }

    fun onWaterClick() {
        viewModelScope.launch {
            val cactus = _cactusState.value
            if (cactus?.canWater == true) {
                _isWatering.value = true
                _currentAnimation.value = "water"

                waterCactusUseCase()
                loadCactus()

                delay(2000)
                _isWatering.value = false
                _currentAnimation.value = ""
            }
        }
    }

    fun onPremiumClick() {
        _showPremiumDialog.value = true
    }

    fun dismissMoodDialog() {
        _showMoodDialog.value = false
    }

    fun dismissPremiumDialog() {
        _showPremiumDialog.value = false
    }

    fun refresh() {
        viewModelScope.launch {
            loadCactus()
        }
    }

    private fun startAutoMoodUpdates() {
        viewModelScope.launch {
            while (true) {
                delay(30 * 60 * 1000)
                updateMoodBasedOnStats()
            }
        }
    }

    private suspend fun updateMoodBasedOnStats() {
        val cactus = _cactusState.value ?: return
        val newMood = Cactus.Mood.fromHealth(
            cactus.health,
            cactus.hydration,
            cactus.happiness
        )

        if (newMood != cactus.mood) {
            updateMoodUseCase(newMood)
            loadCactus()
        }
    }

    fun stopDance() {
        _isDancing.value = false
        _currentAnimation.value = ""
    }

    fun stopWatering() {
        _isWatering.value = false
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }
}
