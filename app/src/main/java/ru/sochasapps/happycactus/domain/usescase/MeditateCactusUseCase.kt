package ru.sochasapps.happycactus.domain.usescase

import ru.sochasapps.happycactus.domain.repository.CactusRepository

class MeditateCactusUseCase(
    private val repository: CactusRepository
) {
    suspend operator fun invoke(minutes: Int) = repository.meditateWithCactus(minutes)
}