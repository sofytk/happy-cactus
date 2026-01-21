package ru.sochasapps.happycactus.presentation.components


import android.content.Context
import android.content.SharedPreferences
import android.media.MediaPlayer
import android.util.Log
import ru.sochasapps.happycactus.App
import ru.sochasapps.happycactus.R

class MusicPlayer(val context: Context) {
    companion object {
        @Volatile
        private var instance: MusicPlayer? = null

        fun getInstance(context: Context): MusicPlayer{
            return instance ?: synchronized(this) {
                instance ?:  MusicPlayer(context.applicationContext).also { instance = it }
            }
        }
    }

    private var mediaPlayer: MediaPlayer? = null
    private val prefs: SharedPreferences
    private var isInitialized = false

    init {
        prefs = context.getSharedPreferences("music_settings", Context.MODE_PRIVATE)
        Log.d("MusicManager", "Инициализирован")
    }


    private fun loadSettings() = with(prefs) {
        val volume = getFloat("volume", 0.7f)
        val isMuted = getBoolean("is_muted", false)
        Pair(volume, isMuted)
    }


    private fun saveSettings(volume: Float, isMuted: Boolean) {
        prefs.edit()
            .putFloat("volume", volume)
            .putBoolean("is_muted", isMuted)
            .apply()
    }

    fun init() {
        if (isInitialized) return

        val (volume, isMuted) = loadSettings()

        if (!isMuted) {
            startBackgroundMusic()
            setVolume(volume)
        }

        isInitialized = true
        Log.d("MusicManager", "Запущен, muted: $isMuted, volume: $volume")
    }

    private fun startBackgroundMusic() {
        try {
            mediaPlayer = MediaPlayer.create(getAppContext(), R.raw.main_screen).apply {
                isLooping = true
                setOnPreparedListener {
                    start()
                    Log.d("MusicManager", "Музыка подготовлена и запущена")
                }
                setOnErrorListener { mp, what, extra ->
                    Log.e("MusicManager", "Ошибка: what=$what, extra=$extra")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e("MusicManager", "Ошибка создания MediaPlayer", e)
        }
    }

    fun play() {
        if (isMuted()) return

        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                Log.d("MusicManager", "Музыка запущена")
            }
        } ?: run {
            startBackgroundMusic()
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                Log.d("MusicManager", "Музыка на паузе")
            }
        }
    }

    fun stop() {
        mediaPlayer?.let {
            try {
                it.stop()
                it.release()
                Log.d("MusicManager", "Музыка остановлена и освобождена")
            } catch (e: Exception) {
                Log.e("MusicManager", "Ошибка остановки", e)
            }
        }
        mediaPlayer = null
    }

    fun toggleMute(): Boolean {
        val currentlyMuted = isMuted()
        val newMutedState = !currentlyMuted

        if (newMutedState) {
            pause()
        } else {
            stop()
            startBackgroundMusic()
            setVolume(getVolume())
        }

        saveSettings(getVolume(), newMutedState)
        Log.d("MusicManager", "Mute изменён: $newMutedState, плеер создан заново: ${mediaPlayer != null}")
        return newMutedState
    }

    fun setVolume(volume: Float) {
        val normalizedVolume = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(normalizedVolume, normalizedVolume)
        saveSettings(normalizedVolume, isMuted())
        Log.d("MusicManager", "Громкость установлена: $normalizedVolume")
    }

    fun getVolume(): Float {
        return prefs.getFloat("volume", 0.1f)
    }

    fun isMuted(): Boolean {
        return prefs.getBoolean("is_muted", false)
    }

    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }

    fun release() {
        stop()
        isInitialized = false
        Log.d("MusicManager", "Освобождён")
    }

    private fun getAppContext(): Context {
        return instance?.let {
            App.instance
        } ?: throw IllegalStateException("MusicManager не инициализирован")
    }
}

