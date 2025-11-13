package com.example.lr3_2.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lr3_2.data.db.AppDatabase
import com.example.lr3_2.data.db.dao.*
import com.example.lr3_2.data.db.entities.FuelType
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.*
import javax.inject.Provider
import javax.inject.Singleton

/**
 * Dagger Hilt-модуль для предоставления зависимостей, связанных с базой данных Room.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Предоставляет экземпляр [AppDatabase] и выполняет начальное заполнение таблицы топлива.
     *
     * @param context контекст приложения.
     * @param fuelTypeDaoProvider провайдер DAO для вставки данных при создании БД.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        fuelTypeDaoProvider: Provider<FuelTypeDao>
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addCallback(PrepopulateCallback(fuelTypeDaoProvider))
            .build()
    }

    /**
     * Callback, вызываемый при создании базы данных, для добавления стартовых типов топлива.
     */
    private class PrepopulateCallback(
        private val fuelTypeDaoProvider: Provider<FuelTypeDao>
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val fuelTypeDao = fuelTypeDaoProvider.get()
                fuelTypeDao.saveFuelType(FuelType(name = "СУГ", pricePerLiter = 28.99))
                fuelTypeDao.saveFuelType(FuelType(name = "КПГ", pricePerLiter = 29.21))
                fuelTypeDao.saveFuelType(FuelType(name = "ДТ", pricePerLiter = 74.04))
                fuelTypeDao.saveFuelType(FuelType(name = "АИ-92", pricePerLiter = 61.71))
                fuelTypeDao.saveFuelType(FuelType(name = "АИ-95", pricePerLiter = 67.86))
                fuelTypeDao.saveFuelType(FuelType(name = "АИ-98", pricePerLiter = 90.68))
                fuelTypeDao.saveFuelType(FuelType(name = "АИ-100", pricePerLiter = 91.14))
            }
        }
    }

    /** Предоставляет DAO для работы со сменами. */
    @Provides
    fun provideShiftDao(database: AppDatabase): ShiftDao = database.shiftDao()

    /** Предоставляет DAO для работы с типами топлива. */
    @Provides
    fun provideFuelTypeDao(database: AppDatabase): FuelTypeDao = database.fuelTypeDao()

    /** Предоставляет DAO для работы с продажами. */
    @Provides
    fun provideSaleDao(database: AppDatabase): SaleDao = database.saleDao()
}
