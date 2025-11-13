package com.example.lr3_2.di

import com.example.lr3_2.data.repository.GasStationRepository
import com.example.lr3_2.data.repository.GasStationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dagger Hilt-модуль для связывания интерфейса [GasStationRepository]
 * с его реализацией [GasStationRepositoryImpl].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Привязывает реализацию [GasStationRepositoryImpl] к интерфейсу [GasStationRepository].
     */
    @Binds
    @Singleton
    abstract fun bindGasStationRepository(
        gasStationRepositoryImpl: GasStationRepositoryImpl
    ): GasStationRepository
}
