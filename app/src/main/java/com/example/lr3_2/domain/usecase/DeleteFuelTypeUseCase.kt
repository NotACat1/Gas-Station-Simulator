package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.FuelType
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для удаления типа топлива.
 *
 * При попытке удалить топливо, связанное с существующими продажами,
 * будет выброшено исключение.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class DeleteFuelTypeUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Удаляет указанный тип топлива из базы данных.
     *
     * @param fuelType Экземпляр типа топлива для удаления.
     */
    suspend operator fun invoke(fuelType: FuelType) = repository.deleteFuelType(fuelType)
}
