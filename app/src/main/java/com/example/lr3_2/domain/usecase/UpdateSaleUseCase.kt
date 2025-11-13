package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.Sale
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для обновления данных о продаже топлива.
 *
 * Позволяет изменить тип топлива, количество литров и пересчитывает сумму.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class UpdateSaleUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Обновляет информацию о продаже.
     *
     * @param sale Текущая продажа.
     * @param newFuelTypeId Новый идентификатор типа топлива.
     * @param newLiters Новое количество литров.
     */
    suspend operator fun invoke(sale: Sale, newFuelTypeId: Long, newLiters: Double) =
        repository.updateSale(sale, newFuelTypeId, newLiters)
}
