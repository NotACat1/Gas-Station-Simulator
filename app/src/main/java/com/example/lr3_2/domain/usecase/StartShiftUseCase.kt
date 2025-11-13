package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для запуска новой смены.
 *
 * Создает новую активную смену и сохраняет её в базе данных.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class StartShiftUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /** Запускает новую смену и возвращает созданный объект [Shift]. */
    suspend operator fun invoke() = repository.startShift()
}
