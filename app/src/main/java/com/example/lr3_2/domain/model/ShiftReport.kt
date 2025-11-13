package com.example.lr3_2.domain.model

import com.example.lr3_2.data.db.entities.Shift

/**
 * Модель домена, представляющая итоговый отчет по завершённой смене.
 *
 * @property shift Данные о смене, включая время начала и окончания.
 * @property fuelReports Список отчетов по каждому виду топлива, реализованному в смене.
 * @property totalRevenue Общая выручка по всем видам топлива за смену.
 */
data class ShiftReport(
    val shift: Shift,
    val fuelReports: List<FuelReport>,
    val totalRevenue: Double
)
