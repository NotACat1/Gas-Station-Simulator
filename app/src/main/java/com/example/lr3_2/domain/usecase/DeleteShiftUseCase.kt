package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.db.entities.Shift
import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для удаления смены и связанных с ней данных.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class DeleteShiftUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Удаляет смену из базы данных.
     *
     * @param shift Смена для удаления.
     */
    suspend operator fun invoke(shift: Shift) = repository.deleteShift(shift)
}
