package ru.sochasapps.happycactus.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ru.sochasapps.happycactus.data.database.entity.CactusEntity

@Dao
interface CactusDao {
    @Query("SELECT * FROM cactus WHERE id = 1")
    suspend fun getCactus(): CactusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCactus(cactus: CactusEntity)

    @Query("UPDATE cactus SET mood = :mood WHERE id = 1")
    suspend fun updateMood(mood: String)

    @Query("UPDATE cactus SET hydration = :hydration, last_watered = :timestamp WHERE id = 1")
    suspend fun updateHydration(hydration: Int, timestamp: Long)

    @Query("UPDATE cactus SET happiness = :happiness WHERE id = 1")
    suspend fun updateHappiness(happiness: Int)

    @Query("UPDATE cactus SET last_meditation = :timestamp, total_meditation = total_meditation + 1 WHERE id = 1")
    suspend fun updateMeditation(timestamp: Long)

    @Query("UPDATE cactus SET last_dance = :timestamp, total_dances = total_dances + 1 WHERE id = 1")
    suspend fun updateDance(timestamp: Long)

    @Query("UPDATE cactus SET actions_today = actions_today + 1 WHERE id = 1")
    suspend fun incrementActions()

    @Query("UPDATE cactus SET actions_today = 0 WHERE id = 1")
    suspend fun resetDailyActions()

    @Query("UPDATE cactus SET days_together = days_together + 1 WHERE id = 1")
    suspend fun incrementDays()

    @Query("UPDATE cactus SET is_premium = :isPremium WHERE id = 1")
    suspend fun updatePremium(isPremium: Boolean)
}