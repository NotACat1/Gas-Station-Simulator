package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для получения списка доступных видов топлива.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class GetFuelTypesUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /** Возвращает поток со списком всех доступных типов топлива. */
    operator fun invoke() = repository.getFuelTypes()
}
