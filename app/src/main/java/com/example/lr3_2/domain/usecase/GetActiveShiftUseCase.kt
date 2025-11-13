package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для получения текущей активной смены.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class GetActiveShiftUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /** Возвращает [Flow] с текущей активной сменой (если она есть). */
    operator fun invoke() = repository.getActiveShift()
}
