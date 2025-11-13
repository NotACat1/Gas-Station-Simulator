package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для получения списка завершённых смен с информацией о выручке.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class GetPastShiftsUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /** Возвращает поток завершённых смен с расчётом выручки по каждой. */
    operator fun invoke() = repository.getPastShiftsWithRevenue()
}
