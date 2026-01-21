package ru.sochasapps.happycactus.domain.repository

import ru.sochasapps.happycactus.domain.model.Cactus

interface CactusRepository {
    suspend fun getCactus(): Cactus
    suspend fun saveCactus(cactus: Cactus)
    suspend fun waterCactus()
    suspend fun danceWithCactus()
    suspend fun meditateWithCactus(minutes: Int)
    suspend fun updateMood(mood: Cactus.Mood)
    suspend fun resetDailyActions()
    suspend fun addNewDay()
    suspend fun setPremium(isPremium: Boolean)
}