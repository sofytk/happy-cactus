package ru.sochasapps.happycactus.domain.usescase

import ru.sochasapps.happycactus.domain.model.Cactus
import ru.sochasapps.happycactus.domain.repository.CactusRepository


class GetCactusUseCase(
    private val repository: CactusRepository
) {
    suspend operator fun invoke(): Cactus = repository.getCactus()
}
