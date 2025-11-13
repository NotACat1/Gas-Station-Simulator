package com.example.lr3_2.data.db.dao

import androidx.room.*
import com.example.lr3_2.data.db.entities.FuelType
import kotlinx.coroutines.flow.Flow

/**
 * DAO-интерфейс для доступа к таблице [FuelType].
 * Предоставляет операции CRUD для управления типами топлива.
 */
@Dao
interface FuelTypeDao {

    /**
     * Получает список всех типов топлива, отсортированных по названию.
     *
     * @return [Flow], содержащий актуальный список типов топлива.
     */
    @Query("SELECT * FROM fuel_types ORDER BY name")
    fun getFuelTypes(): Flow<List<FuelType>>

    /**
     * Вставляет новый тип топлива в базу данных.
     * Если тип топлива с таким именем уже существует, вставка игнорируется.
     *
     * @param fuelType объект [FuelType] для вставки.
     * @return ID вставленной записи или `-1L`, если вставка была проигнорирована.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFuelType(fuelType: FuelType): Long

    /**
     * Обновляет существующий тип топлива в базе данных.
     *
     * @param fuelType обновлённый объект топлива.
     */
    @Update
    suspend fun updateFuelType(fuelType: FuelType)

    /**
     * Сохраняет тип топлива в базе данных.
     * Если запись с таким именем существует — выполняется обновление.
     * В противном случае — вставка.
     *
     * @param fuelType объект топлива для сохранения.
     */
    suspend fun saveFuelType(fuelType: FuelType) {
        val id = insertFuelType(fuelType)
        if (id == -1L) {
            updateFuelType(fuelType)
        }
    }

    /**
     * Удаляет тип топлива из базы данных.
     *
     * @param fuelType объект топлива для удаления.
     */
    @Delete
    suspend fun deleteFuelType(fuelType: FuelType)

    /**
     * Получает тип топлива по его идентификатору.
     *
     * @param fuelTypeId ID топлива.
     * @return объект [FuelType] или `null`, если не найден.
     */
    @Query("SELECT * FROM fuel_types WHERE id = :fuelTypeId")
    suspend fun getFuelTypeById(fuelTypeId: Long): FuelType?
}
