package ru.sochasapps.happycactus.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cactus")
data class CactusEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "mood") val mood: String,
    @ColumnInfo(name = "health") val health: Int,
    @ColumnInfo(name = "hydration") val hydration: Int,
    @ColumnInfo(name = "happiness") val happiness: Int,
    @ColumnInfo(name = "last_watered") val lastWatered: Long,
    @ColumnInfo(name = "last_meditation") val lastMeditation: Long,
    @ColumnInfo(name = "last_dance") val lastDance: Long,
    @ColumnInfo(name = "days_together") val daysTogether: Int,
    @ColumnInfo(name = "actions_today") val actionsToday: Int,
    @ColumnInfo(name = "total_meditation") val totalMeditation: Int,
    @ColumnInfo(name = "total_dances") val totalDances: Int,
    @ColumnInfo(name = "is_premium") val isPremium: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
