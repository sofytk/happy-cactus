package ru.sochasapps.happycactus.domain.model


import ru.sochasapps.happycactus.R
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class Cactus(
    val id: Int = 1,
    val mood: Mood = Mood.NEUTRAL,
    val health: Int = 100,
    val hydration: Int = 70,
    val happiness: Int = 50,
    val lastWatered: Long = System.currentTimeMillis(),
    val lastMeditation: Long = 0L,
    val lastDance: Long = 0L,
    val lastUpdateTime: Long = System.currentTimeMillis(),
    val daysTogether: Int = 1,
    val actionsToday: Int = 0,
    val totalMeditation: Int = 0,
    val totalDances: Int = 0,
    val isPremium: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {

        private const val HEALTH_DECAY_PER_HOUR = 0.5f
        private const val HYDRATION_DECAY_PER_HOUR = 2.0f
        private const val HAPPINESS_DECAY_PER_HOUR = 1.0f


        private const val HEALTH_DECAY_THRESHOLD = 50
        private const val HYDRATION_DECAY_THRESHOLD = 30
        private const val HAPPINESS_DECAY_THRESHOLD = 40
    }

    enum class Mood(
        val emoji: String,
        val color: Color,
        val message: String,
        val lottieFile: String = ""
    ) {
        HAPPY(
            emoji = "😊",
            color = Color(0xFF4CAF50),
            message = "Я так рад! Солнышко светит!",
            lottieFile = "happy.json"
        ),
        NEUTRAL(
            emoji = "😐",
            color = Color(0xFF2E7D32),
            message = "Привет! Как твой день?",
            lottieFile = "neutral.json"
        ),
        SAD(
            emoji = "😔",
            color = Color(0xFF607D8B),
            message = "Мне немного одиноко сегодня...",
            lottieFile = "sad.json"
        ),
        ANXIOUS(
            emoji = "😰",
            color = Color(0xFFF44336),
            message = "Колючки чешутся от беспокойства",
            lottieFile = "anxious.json"
        ),
        EXCITED(
            emoji = "🤩",
            color = Color(0xFFFF9800),
            message = "Ура! Новый день!",
            lottieFile = "excited.json"
        ),
        SLEEPY(
            emoji = "😴",
            color = Color(0xFF2196F3),
            message = "Мне нужно отдохнуть...",
            lottieFile = "sleepy.json"
        ),
        MEDITATE(
            emoji = "😴",
            color = Color(0xFF2196F3),
            message = "Дышим...",
            lottieFile = "sleepy.json"
        );

        @get:DrawableRes
        val spriteRes: Int
            get() = when(this) {
                HAPPY -> R.drawable.happy_cactus
                NEUTRAL -> R.drawable.noraml_cactus
                SAD -> R.drawable.meditate_cactus
                MEDITATE -> R.drawable.meditate_cactus
                else -> {}
            } as Int

        companion object {
            fun random(): Mood = entries.random()

            fun fromHealth(health: Int?, hydration: Int?, happiness: Int?): Mood {
                return when {
                    health!! < 30 || hydration!! < 20 -> SAD
                    happiness!! > 80 -> HAPPY
                    happiness > 60 -> EXCITED
                    hydration < 50 -> ANXIOUS
                    false -> EXCITED
                    else -> NEUTRAL
                }
            }
        }
    }


    fun getCurrentState(): Cactus {
        val currentTime = System.currentTimeMillis()
        val hoursPassed = (currentTime - lastUpdateTime) / (1000 * 60 * 60.0)

        if (hoursPassed <= 0) return this


        var newHealth = health.toDouble()
        var newHydration = hydration.toDouble()
        var newHappiness = happiness.toDouble()


        if (health > HEALTH_DECAY_THRESHOLD &&
            (hydration < HYDRATION_DECAY_THRESHOLD || happiness < HAPPINESS_DECAY_THRESHOLD)) {
            newHealth -= hoursPassed * HEALTH_DECAY_PER_HOUR
        }

        newHydration -= hoursPassed * HYDRATION_DECAY_PER_HOUR


        newHappiness -= hoursPassed * HAPPINESS_DECAY_PER_HOUR


        newHealth = newHealth.coerceIn(0.toDouble(), 100.toDouble())
        newHydration = newHydration.coerceIn(0.toDouble(), 100.toDouble())
        newHappiness = newHappiness.coerceIn(0.toDouble(), 100.toDouble())


        val newMood = Mood.fromHealth(newHealth.toInt(), newHydration.toInt(), newHappiness.toInt())

        return copy(
            health = newHealth.toInt(),
            hydration = newHydration.toInt(),
            happiness = newHappiness.toInt(),
            mood = newMood,
            lastUpdateTime = currentTime
        )
    }

    val canWater: Boolean
        get() {
            val hoursSinceWater = (System.currentTimeMillis() - lastWatered) / (1000 * 60 * 60)
            //return hoursSinceWater >= 2
            return true
        }

    val canDance: Boolean
        get() {
            val hoursSinceDance = (System.currentTimeMillis() - lastDance) / (1000 * 60 * 60)
            //return hoursSinceDance >= 1
            return true
        }

    val canMeditate: Boolean
        get() {
            val hoursSinceMeditation = (System.currentTimeMillis() - lastMeditation) / (1000 * 60 * 60)
            //return hoursSinceMeditation >= 2
            return true
        }

    fun water(): Cactus = copy(
        hydration = minOf(100, hydration + 30),
        happiness = minOf(100, happiness + 10),
        lastWatered = System.currentTimeMillis(),
        actionsToday = actionsToday + 1,
        lastUpdateTime = System.currentTimeMillis()
    )

    fun dance(): Cactus = copy(
        happiness = minOf(100, happiness + 20),
        health = minOf(100, health + 5),
        lastDance = System.currentTimeMillis(),
        totalDances = totalDances + 1,
        actionsToday = actionsToday + 1,
        lastUpdateTime = System.currentTimeMillis()
    )

    fun meditate(minutes: Int): Cactus = copy(
        happiness = minOf(100, happiness + 15),
        health = minOf(100, health + 10),
        lastMeditation = System.currentTimeMillis(),
        totalMeditation = totalMeditation + minutes,
        actionsToday = actionsToday + 1,
        lastUpdateTime = System.currentTimeMillis()
    )

    fun updateMood(newMood: Mood): Cactus = copy(
        mood = newMood,
        lastUpdateTime = System.currentTimeMillis()
    )

    fun addDay(): Cactus = copy(
        daysTogether = daysTogether + 1,
        lastUpdateTime = System.currentTimeMillis()
    )


    fun resetDailyActions(): Cactus = copy(
        actionsToday = 0,
        lastUpdateTime = System.currentTimeMillis()
    )
}