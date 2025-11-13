package com.example.lr3_2.data.db.dao

import androidx.room.*
import com.example.lr3_2.data.db.entities.Shift
import com.example.lr3_2.data.model.ShiftWithRevenue
import kotlinx.coroutines.flow.Flow

/**
 * DAO-интерфейс для управления сменами ([Shift]).
 */
@Dao
interface ShiftDao {

    /**
     * Начинает новую смену.
     *
     * @param shift объект смены.
     * @return идентификатор вставленной записи.
     */
    @Insert
    suspend fun startShift(shift: Shift): Long

    /**
     * Завершает указанную смену (обновляет её состояние).
     *
     * @param shift обновлённая смена.
     */
    @Update
    suspend fun endShift(shift: Shift)

    /**
     * Удаляет смену из базы данных.
     *
     * @param shift объект смены для удаления.
     */
    @Delete
    suspend fun deleteShift(shift: Shift)

    /**
     * Получает активную смену, если таковая существует.
     *
     * @return поток, возвращающий активную смену или `null`.
     */
    @Query("SELECT * FROM shifts WHERE isActive = 1 LIMIT 1")
    fun getActiveShift(): Flow<Shift?>

    /**
     * Получает завершённые смены, отсортированные по времени начала.
     *
     * @return поток завершённых смен.
     */
    @Query("SELECT * FROM shifts WHERE isActive = 0 ORDER BY startTime DESC")
    fun getPastShifts(): Flow<List<Shift>>

    /**
     * Получает список завершённых смен с вычисленным доходом.
     *
     * @return поток объектов [ShiftWithRevenue].
     */
    @Query(
        """
        SELECT shifts.*, COALESCE(SUM(sales.totalPrice), 0.0) as totalRevenue 
        FROM shifts 
        LEFT JOIN sales ON shifts.id = sales.shiftId 
        WHERE shifts.isActive = 0 
        GROUP BY shifts.id 
        ORDER BY shifts.startTime DESC
    """
    )
    fun getPastShiftsWithRevenue(): Flow<List<ShiftWithRevenue>>

    /**
     * Получает смену по её идентификатору.
     *
     * @param shiftId ID смены.
     * @return объект [Shift] или `null`, если не найден.
     */
    @Query("SELECT * FROM shifts WHERE id = :shiftId")
    suspend fun getShiftById(shiftId: Long): Shift?
}
