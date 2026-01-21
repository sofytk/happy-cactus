package ru.sochasapps.happycactus.data.repository

import ru.sochasapps.happycactus.data.database.dao.CactusDao
import ru.sochasapps.happycactus.data.database.entity.CactusEntity
import ru.sochasapps.happycactus.data.preferences.AppPreferences
import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.repository.CactusRepository

class CactusRepositoryImpl(
    private val dao: CactusDao,
    private val preferences: AppPreferences
) : CactusRepository {

    override suspend fun getCactus(): Cactus {
        checkDailyReset()

        val entity = dao.getCactus()
        return if (entity == null) {
            val newCactus = Cactus()
            saveCactus(newCactus)
            newCactus
        } else {
            entity.toDomain()
        }
    }

    override suspend fun saveCactus(cactus: Cactus) {
        dao.insertCactus(cactus.toEntity())
    }

    override suspend fun waterCactus() {
        val cactus = getCactus()
        val updated = cactus.water()
        saveCactus(updated)

        val newMood = Cactus.Mood.fromHealth(
            updated.health,
            updated.hydration,
            updated.happiness
        )
        updateMood(newMood)
    }

    override suspend fun danceWithCactus() {
        val cactus = getCactus()
        val updated = cactus.dance()
        saveCactus(updated)

        dao.updateDance(System.currentTimeMillis())
        dao.incrementActions()

        updateMood(Cactus.Mood.HAPPY)
    }

    override suspend fun meditateWithCactus(minutes: Int) {
        val cactus = getCactus()
        val updated = cactus.meditate(minutes)
        saveCactus(updated)

        dao.updateMeditation(System.currentTimeMillis())
        dao.incrementActions()

        updateMood(Cactus.Mood.fromHealth(
            updated.health,
            updated.hydration,
            updated.happiness
        ))
    }

    override suspend fun updateMood(mood: Cactus.Mood) {
        dao.updateMood(mood.name)
        preferences.lastMoodUpdate = System.currentTimeMillis()
    }

    override suspend fun resetDailyActions() {
        dao.resetDailyActions()
        preferences.lastDailyReset = System.currentTimeMillis()
    }

    override suspend fun addNewDay() {
        dao.incrementDays()
    }

    override suspend fun setPremium(isPremium: Boolean) {
        dao.updatePremium(isPremium)
    }

    private suspend fun checkDailyReset() {
        val lastReset = preferences.lastDailyReset
        val now = System.currentTimeMillis()
        val daysSinceReset = (now - lastReset) / (1000 * 60 * 60 * 24)

        if (daysSinceReset >= 1) {
            resetDailyActions()
            addNewDay()
        }
    }

    private fun CactusEntity.toDomain(): Cactus {
        return Cactus(
            id = id,
            mood = Cactus.Mood.valueOf(mood),
            health = health,
            hydration = hydration,
            happiness = happiness,
            lastWatered = lastWatered,
            lastMeditation = lastMeditation,
            lastDance = lastDance,
            daysTogether = daysTogether,
            actionsToday = actionsToday,
            totalMeditation = totalMeditation,
            totalDances = totalDances,
            isPremium = isPremium,
            createdAt = createdAt
        )
    }

    private fun Cactus.toEntity(): CactusEntity {
        return CactusEntity(
            id = id,
            mood = mood.name,
            health = health,
            hydration = hydration,
            happiness = happiness,
            lastWatered = lastWatered,
            lastMeditation = lastMeditation,
            lastDance = lastDance,
            daysTogether = daysTogether,
            actionsToday = actionsToday,
            totalMeditation = totalMeditation,
            totalDances = totalDances,
            isPremium = isPremium,
            createdAt = createdAt
        )
    }
}