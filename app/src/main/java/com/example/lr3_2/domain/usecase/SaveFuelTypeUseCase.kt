package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.FuelType
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для добавления или обновления типа топлива.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class SaveFuelTypeUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Сохраняет или обновляет данные о типе топлива.
     *
     * @param fuelType Тип топлива для сохранения.
     */
    suspend operator fun invoke(fuelType: FuelType) = repository.saveFuelType(fuelType)
}
