package ru.sochasapps.happycactus.domain.usescase

import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.repository.CactusRepository

class UpdateMoodUseCase(
    private val repository: CactusRepository
) {
    suspend operator fun invoke(mood: Cactus.Mood) = repository.updateMood(mood)
}