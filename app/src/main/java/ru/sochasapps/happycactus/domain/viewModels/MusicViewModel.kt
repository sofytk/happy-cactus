package ru.sochasapps.happycactus.domain.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.sochasapps.happycactus.App
import ru.sochasapps.happycactus.presentation.components.MusicPlayer
import ru.sochasapps.happycactus.R
import ru.sochasapps.happycactus.domain.model.Cactus

class MusicViewModel : ViewModel() {
    private val musicManager by lazy { MusicPlayer.getInstance(App.instance) }

    private val _musicState = MutableStateFlow(
        MusicState(
            isPlaying = musicManager.isPlaying(),
            isMuted = musicManager.isMuted(),
            volume = musicManager.getVolume()
        )
    )
    val musicState: StateFlow<MusicState> = _musicState

    init {
        updateState()
    }

    fun toggleMute() {
        val newMutedState = musicManager.toggleMute()
        updateState(isMuted = newMutedState)
    }

    fun setVolume(volume: Float) {
        musicManager.setVolume(volume)
        updateState(volume = volume)
    }

    fun play() {
        musicManager.play()
        updateState(isPlaying = true)
    }

    fun pause() {
        musicManager.pause()
        updateState(isPlaying = false)
    }

    private fun updateState(
        isPlaying: Boolean? = null,
        isMuted: Boolean? = null,
        volume: Float? = null
    ) {
        viewModelScope.launch {
            val current = _musicState.value
            _musicState.value = current.copy(
                isPlaying = isPlaying ?: musicManager.isPlaying(),
                isMuted = isMuted ?: musicManager.isMuted(),
                volume = volume ?: musicManager.getVolume()
            )
        }
    }
}

data class MusicState(
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val volume: Float = 0.1f
)