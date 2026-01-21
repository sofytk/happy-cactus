package ru.sochasapps.happycactus.data.database.converters

import androidx.room.TypeConverter
import ru.sochasapps.happycactus.domain.model.Cactus

class MoodConverter {
    @TypeConverter
    fun fromMood(mood: Cactus.Mood): String = mood.name

    @TypeConverter
    fun toMood(moodString: String): Cactus.Mood =
        Cactus.Mood.valueOf(moodString)
}