package ru.sochasapps.happycactus.di

import AppDatabase
import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import ru.sochasapps.happycactus.data.database.dao.CactusDao
import ru.sochasapps.happycactus.data.preferences.AppPreferences
import ru.sochasapps.happycactus.data.repository.CactusRepositoryImpl
import ru.sochasapps.happycactus.domain.repository.CactusRepository
import ru.sochasapps.happycactus.domain.usescase.DanceCactusUseCase
import ru.sochasapps.happycactus.domain.usescase.GetCactusUseCase
import ru.sochasapps.happycactus.domain.usescase.MeditateCactusUseCase
import ru.sochasapps.happycactus.domain.usescase.UpdateMoodUseCase
import ru.sochasapps.happycactus.domain.usescase.WaterCactusUseCase
import ru.sochasapps.happycactus.domain.viewModels.DanceViewModel
import ru.sochasapps.happycactus.domain.viewModels.MainViewModel
import ru.sochasapps.happycactus.domain.viewModels.MeditationViewModel
import ru.sochasapps.happycactus.domain.viewModels.MusicViewModel


val appModule = module {
    single<AppDatabase> {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
    }

    single<CactusDao> {
        get<AppDatabase>().cactusDao()
    }

    single<AppPreferences> {
        AppPreferences(androidContext())
    }

    single<CactusRepository> {
        CactusRepositoryImpl(
            dao = get(),
            preferences = get()
        )
    }

    single<GetCactusUseCase> {
        GetCactusUseCase(get())
    }

    single<WaterCactusUseCase> {
        WaterCactusUseCase(get())
    }

    single<DanceCactusUseCase> {
        DanceCactusUseCase(get())
    }

    single<MeditateCactusUseCase> {
        MeditateCactusUseCase(get())
    }

    single<UpdateMoodUseCase> {
        UpdateMoodUseCase(get())
    }

    viewModel {
        MainViewModel(
            getCactusUseCase = get<GetCactusUseCase>(),
            waterCactusUseCase = get<WaterCactusUseCase>(),
            danceCactusUseCase = get<DanceCactusUseCase>(),
            updateMoodUseCase = get<UpdateMoodUseCase>(),
            preferences = get<AppPreferences>()
        )
    }
    viewModel { MeditationViewModel(get<MeditateCactusUseCase>()) }
    viewModel { DanceViewModel(get<DanceCactusUseCase>()) }
    viewModel { MusicViewModel() }

}





