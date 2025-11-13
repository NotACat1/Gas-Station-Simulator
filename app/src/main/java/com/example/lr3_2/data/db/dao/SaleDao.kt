package com.example.lr3_2.data.db.dao

import androidx.room.*
import com.example.lr3_2.data.db.entities.Sale
import kotlinx.coroutines.flow.Flow

/**
 * DAO-интерфейс для управления продажами топлива ([Sale]).
 */
@Dao
interface SaleDao {

    /**
     * Добавляет новую продажу в базу данных.
     *
     * @param sale объект продажи.
     */
    @Insert
    suspend fun addSale(sale: Sale)

    /**
     * Обновляет существующую запись о продаже.
     *
     * @param sale обновлённая запись продажи.
     */
    @Update
    suspend fun updateSale(sale: Sale)

    /**
     * Удаляет запись о продаже из базы данных.
     *
     * @param sale объект продажи для удаления.
     */
    @Delete
    suspend fun deleteSale(sale: Sale)

    /**
     * Возвращает поток продаж для конкретной смены.
     *
     * @param shiftId ID смены.
     * @return [Flow] списка продаж, отсортированных по времени (по убыванию).
     */
    @Query("SELECT * FROM sales WHERE shiftId = :shiftId ORDER BY timestamp DESC")
    fun getSalesForShift(shiftId: Long): Flow<List<Sale>>

    /**
     * Возвращает список продаж для указанной смены один раз (без потока).
     *
     * @param shiftId ID смены.
     * @return список продаж.
     */
    @Query("SELECT * FROM sales WHERE shiftId = :shiftId")
    suspend fun getSalesForShiftOnce(shiftId: Long): List<Sale>

    /**
     * Получает запись о продаже по её ID.
     *
     * @param saleId ID продажи.
     * @return объект [Sale] или `null`, если не найден.
     */
    @Query("SELECT * FROM sales WHERE id = :saleId LIMIT 1")
    suspend fun getSaleById(saleId: Long): Sale?
}
