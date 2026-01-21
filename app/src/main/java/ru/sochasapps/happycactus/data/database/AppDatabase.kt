import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.sochasapps.happycactus.data.database.converters.MoodConverter
import ru.sochasapps.happycactus.data.database.dao.CactusDao
import ru.sochasapps.happycactus.data.database.entity.CactusEntity

@Database(
    entities = [CactusEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(MoodConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cactusDao(): CactusDao

    companion object {
        const val DATABASE_NAME = "happy_cactus"
    }
}