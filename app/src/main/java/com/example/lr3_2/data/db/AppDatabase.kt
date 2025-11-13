package com.example.lr3_2.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lr3_2.data.db.dao.*
import com.example.lr3_2.data.db.entities.*

/**
 * Главная база данных приложения.
 *
 * Содержит таблицы:
 * - [Shift]
 * - [FuelType]
 * - [Sale]
 *
 * И предоставляет доступ к соответствующим DAO.
 */
@Database(
    entities = [Shift::class, FuelType::class, Sale::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /** DAO для работы со сменами. */
    abstract fun shiftDao(): ShiftDao

    /** DAO для работы с типами топлива. */
    abstract fun fuelTypeDao(): FuelTypeDao

    /** DAO для работы с продажами. */
    abstract fun saleDao(): SaleDao

    companion object {
        /** Имя файла базы данных. */
        const val DATABASE_NAME = "gas_station_db"
    }
}
