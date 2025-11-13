package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для добавления новой продажи топлива.
 *
 * Выполняет бизнес-логику по созданию записи о продаже на основе
 * выбранной смены и типа топлива.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class AddSaleUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Добавляет продажу топлива в базу данных.
     *
     * @param shiftId Идентификатор активной смены.
     * @param fuelTypeId Идентификатор типа топлива.
     * @param liters Количество проданных литров.
     */
    suspend operator fun invoke(shiftId: Long, fuelTypeId: Long, liters: Double) =
        repository.addSale(shiftId, fuelTypeId, liters)
}
