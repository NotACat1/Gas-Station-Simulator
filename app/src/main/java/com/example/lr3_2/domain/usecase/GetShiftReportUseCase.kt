package com.example.lr3_2.domain.usecase

import com.example.lr3_2.data.repository.GasStationRepository
import javax.inject.Inject

/**
 * Use case для генерации отчета по конкретной смене.
 *
 * Формирует детализированный отчет с разбивкой по видам топлива
 * и суммарной выручкой.
 *
 * @param repository Репозиторий автозаправочной станции.
 */
class GetShiftReportUseCase @Inject constructor(
    private val repository: GasStationRepository
) {
    /**
     * Получает отчет по смене.
     *
     * @param shiftId Идентификатор смены.
     * @return Итоговый отчет по смене.
     */
    suspend operator fun invoke(shiftId: Long) = repository.getShiftReport(shiftId)
}
