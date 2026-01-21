package ru.sochasapps.happycactus

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import ru.sochasapps.happycactus.di.appModule
import ru.sochasapps.happycactus.presentation.components.MusicPlayer


class App : Application() {
    companion object {
        lateinit var instance: App
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        MusicPlayer.getInstance(this).init()
        startKoin {
            androidContext(this@App)
            modules(appModule)
        }
    }
}