package com.example.lr3_2.data.repository

import com.example.lr3_2.data.db.entities.*
import com.example.lr3_2.data.model.ShiftWithRevenue
import com.example.lr3_2.domain.model.ShiftReport
import kotlinx.coroutines.flow.Flow

/**
 * Репозиторий, определяющий интерфейс для взаимодействия
 * с данными автозаправочной станции.
 */
interface GasStationRepository {

    /** Поток активной смены. */
    fun getActiveShift(): Flow<Shift?>

    /** Поток завершённых смен. */
    fun getPastShifts(): Flow<List<Shift>>

    /** Поток завершённых смен с доходом. */
    fun getPastShiftsWithRevenue(): Flow<List<ShiftWithRevenue>>

    /** Поток типов топлива. */
    fun getFuelTypes(): Flow<List<FuelType>>

    /** Поток продаж для указанной смены. */
    fun getSalesForShift(shiftId: Long): Flow<List<Sale>>

    /** Начинает новую смену. */
    suspend fun startShift(): Shift

    /** Завершает активную смену. */
    suspend fun endShift(shift: Shift)

    /** Удаляет указанную смену. */
    suspend fun deleteShift(shift: Shift)

    // --- Sales ---

    /** Добавляет новую продажу. */
    suspend fun addSale(shiftId: Long, fuelTypeId: Long, liters: Double)

    /** Обновляет существующую продажу. */
    suspend fun updateSale(sale: Sale, newFuelTypeId: Long, newLiters: Double)

    /** Удаляет продажу. */
    suspend fun deleteSale(sale: Sale)

    /** Получает продажу по ID. */
    suspend fun getSaleById(saleId: Long): Sale?

    // --- Fuel Types ---

    /** Добавляет или обновляет тип топлива. */
    suspend fun saveFuelType(fuelType: FuelType)

    /** Удаляет тип топлива. */
    suspend fun deleteFuelType(fuelType: FuelType)

    /** Формирует отчёт по смене. */
    suspend fun getShiftReport(shiftId: Long): ShiftReport
}
