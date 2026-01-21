package ru.sochasapps.happycactus.domain.usescase

import ru.sochasapps.happycactus.domain.repository.CactusRepository

class DanceCactusUseCase(
    private val repository: CactusRepository
) {
    suspend operator fun invoke() = repository.danceWithCactus()
}