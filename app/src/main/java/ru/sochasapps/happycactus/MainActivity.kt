package ru.sochasapps.happycactus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.compose.getViewModel
import org.koin.core.context.startKoin
import ru.sochasapps.happycactus.di.appModule
import ru.sochasapps.happycactus.domain.viewModels.MusicViewModel
import ru.sochasapps.happycactus.presentation.Navigation
import ru.sochasapps.happycactus.presentation.components.MusicPlayer
import ru.sochasapps.happycactus.ui.theme.HappyCactusTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HappyCactusTheme {
                Navigation()
            }
        }
    }
    override fun onPause() {
        super.onPause()
        MusicPlayer.getInstance(this).pause()
    }

    override fun onResume() {
        super.onResume()
        if (!MusicPlayer.getInstance(this).isMuted()) {
            MusicPlayer.getInstance(this).play()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            MusicPlayer.getInstance(this).release()
        }
    }
}
