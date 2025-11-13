package com.example.lr3_2.domain.model

/**
 * Модель домена, представляющая агрегированную информацию
 * о продажах конкретного вида топлива за выбранный период или смену.
 *
 * @property fuelName Название вида топлива (например, "АИ-95", "ДТ").
 * @property totalLiters Общее количество реализованных литров данного топлива.
 * @property totalRevenue Общая выручка, полученная от продаж этого топлива.
 */
data class FuelReport(
    val fuelName: String,
    val totalLiters: Double,
    val totalRevenue: Double
)
