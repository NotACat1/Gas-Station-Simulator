package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.Sale
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для удаления конкретной продажи топлива.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class DeleteSaleUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Удаляет указанную продажу из базы данных.
     *
     * @param sale Продажа, подлежащая удалению.
     */
    suspend operator fun invoke(sale: Sale) = repository.deleteSale(sale)
}
