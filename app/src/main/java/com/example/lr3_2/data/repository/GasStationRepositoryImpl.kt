package com.example.lr3_2.data.repository

import com.example.lr3_2.data.db.dao.FuelTypeDao
import com.example.lr3_2.data.db.dao.SaleDao
import com.example.lr3_2.data.db.dao.ShiftDao
import com.example.lr3_2.data.db.entities.*
import com.example.lr3_2.data.model.ShiftWithRevenue
import com.example.lr3_2.domain.model.FuelReport
import com.example.lr3_2.domain.model.ShiftReport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Реализация [GasStationRepository], обеспечивающая доступ к данным через DAO-слои Room.
 * Инкапсулирует бизнес-логику управления сменами, продажами и типами топлива.
 *
 * @constructor Внедряет DAO-объекты через Hilt.
 */
class GasStationRepositoryImpl @Inject constructor(
    private val shiftDao: ShiftDao,
    private val fuelTypeDao: FuelTypeDao,
    private val saleDao: SaleDao
) : GasStationRepository {

    /** @inheritdoc */
    override fun getActiveShift(): Flow<Shift?> = shiftDao.getActiveShift()

    /** @inheritdoc */
    override fun getPastShifts(): Flow<List<Shift>> = shiftDao.getPastShifts()

    /** @inheritdoc */
    override fun getPastShiftsWithRevenue(): Flow<List<ShiftWithRevenue>> = shiftDao.getPastShiftsWithRevenue()

    /** @inheritdoc */
    override fun getFuelTypes(): Flow<List<FuelType>> = fuelTypeDao.getFuelTypes()

    /** @inheritdoc */
    override fun getSalesForShift(shiftId: Long): Flow<List<Sale>> = saleDao.getSalesForShift(shiftId)

    /**
     * Начинает новую смену с текущим временем в качестве времени старта.
     *
     * @return объект [Shift], представляющий новую активную смену.
     */
    override suspend fun startShift(): Shift {
        val newShift = Shift(
            startTime = System.currentTimeMillis(),
            endTime = null,
            isActive = true
        )
        val id = shiftDao.startShift(newShift)
        return newShift.copy(id = id)
    }

    /**
     * Завершает текущую смену, устанавливая [endTime] и помечая её как неактивную.
     *
     * @param shift объект смены для завершения.
     */
    override suspend fun endShift(shift: Shift) {
        val updatedShift = shift.copy(
            endTime = System.currentTimeMillis(),
            isActive = false
        )
        shiftDao.endShift(updatedShift)
    }

    /**
     * Удаляет смену из базы данных.
     *
     * @param shift объект смены для удаления.
     */
    override suspend fun deleteShift(shift: Shift) {
        shiftDao.deleteShift(shift)
    }

    /**
     * Добавляет новую продажу топлива.
     *
     * @param shiftId ID смены, в рамках которой производится продажа.
     * @param fuelTypeId ID типа топлива.
     * @param liters Количество проданных литров.
     *
     * @throws IllegalArgumentException если указанный тип топлива не найден.
     */
    override suspend fun addSale(shiftId: Long, fuelTypeId: Long, liters: Double) {
        val fuelType = fuelTypeDao.getFuelTypeById(fuelTypeId)
        requireNotNull(fuelType) { "Такой вид топлива не найден" }

        val sale = Sale(
            shiftId = shiftId,
            fuelTypeId = fuelTypeId,
            liters = liters,
            pricePerLiter = fuelType.pricePerLiter,
            totalPrice = liters * fuelType.pricePerLiter,
            timestamp = System.currentTimeMillis()
        )
        saleDao.addSale(sale)
    }

    /**
     * Обновляет существующую продажу, изменяя количество и/или тип топлива.
     *
     * @param sale исходная продажа.
     * @param newFuelTypeId новый ID типа топлива.
     * @param newLiters новое количество литров.
     *
     * @throws IllegalArgumentException если указанный тип топлива не найден.
     */
    override suspend fun updateSale(sale: Sale, newFuelTypeId: Long, newLiters: Double) {
        val fuelType = fuelTypeDao.getFuelTypeById(newFuelTypeId)
        requireNotNull(fuelType) { "Такой вид топлива не найден" }

        val updatedSale = sale.copy(
            fuelTypeId = newFuelTypeId,
            liters = newLiters,
            pricePerLiter = fuelType.pricePerLiter,
            totalPrice = newLiters * fuelType.pricePerLiter,
            timestamp = System.currentTimeMillis()
        )
        saleDao.updateSale(updatedSale)
    }

    /** @inheritdoc */
    override suspend fun deleteSale(sale: Sale) {
        saleDao.deleteSale(sale)
    }

    /** @inheritdoc */
    override suspend fun getSaleById(saleId: Long): Sale? = saleDao.getSaleById(saleId)

    /** @inheritdoc */
    override suspend fun saveFuelType(fuelType: FuelType) {
        fuelTypeDao.saveFuelType(fuelType)
    }

    /**
     * Удаляет тип топлива, если он не используется в продажах.
     *
     * @param fuelType объект топлива для удаления.
     * @throws IllegalStateException если топливо участвует в существующих продажах.
     */
    override suspend fun deleteFuelType(fuelType: FuelType) {
        try {
            fuelTypeDao.deleteFuelType(fuelType)
        } catch (e: Exception) {
            throw IllegalStateException(
                "Невозможно удалить топливо, так как оно используется в существующих продажах.",
                e
            )
        }
    }

    /**
     * Формирует отчёт по указанной смене, включая статистику по каждому типу топлива.
     *
     * @param shiftId ID смены.
     * @return объект [ShiftReport], содержащий данные о выручке и продажах.
     * @throws IllegalStateException если смена не найдена.
     */
    override suspend fun getShiftReport(shiftId: Long): ShiftReport {
        val shift = shiftDao.getShiftById(shiftId) ?: throw IllegalStateException("Смена не найдена")
        val sales = saleDao.getSalesForShiftOnce(shiftId)
        val fuelTypes = fuelTypeDao.getFuelTypes().first()

        val fuelReports = sales
            .groupBy { it.fuelTypeId }
            .map { (fuelTypeId, salesList) ->
                val fuelType = fuelTypes.find { it.id == fuelTypeId }
                FuelReport(
                    fuelName = fuelType?.name ?: "Неизвестное топливо",
                    totalLiters = salesList.sumOf { it.liters },
                    totalRevenue = salesList.sumOf { it.totalPrice }
                )
            }

        return ShiftReport(
            shift = shift,
            fuelReports = fuelReports,
            totalRevenue = fuelReports.sumOf { it.totalRevenue }
        )
    }
}
