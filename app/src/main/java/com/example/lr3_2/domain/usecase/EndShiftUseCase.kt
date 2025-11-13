package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.Shift
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для завершения текущей смены.
 *
 * Отмечает смену как закрытую и фиксирует время завершения.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class EndShiftUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Завершает переданную смену.
     *
     * @param shift Смена, которую необходимо закрыть.
     */
    suspend operator fun invoke(shift: Shift) = repository.endShift(shift)
}
