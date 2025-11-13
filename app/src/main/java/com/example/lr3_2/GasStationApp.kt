package com.example.lr3_2

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Главный класс приложения заправочной станции.
 *
 * Аннотируется [HiltAndroidApp], что позволяет Hilt выполнять
 * автоматическую инициализацию зависимостей при старте приложения.
 *
 * Используется как точка входа для dependency injection во всем приложении.
 */
@HiltAndroidApp
class GasStationApp : Application()
