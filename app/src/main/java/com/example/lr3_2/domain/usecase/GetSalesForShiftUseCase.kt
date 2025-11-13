package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для получения списка продаж в рамках конкретной смены.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class GetSalesForShiftUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Возвращает поток продаж, связанных с указанной сменой.
     *
     * @param shiftId Идентификатор смены.
     */
    operator fun invoke(shiftId: Long) = repository.getSalesForShift(shiftId)
}
