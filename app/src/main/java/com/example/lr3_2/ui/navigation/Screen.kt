package com.example.lr3_2.ui.navigation

/**
 * Описывает маршруты (экранные состояния) навигации приложения.
 *
 * Каждый объект представляет уникальный путь для [AppNavigation].
 *
 * @property route Строка маршрута, используемая навигационным контроллером.
 */
sealed class Screen(val route: String) {

    /** Экран управления сменами. */
    object ShiftManagement : Screen("shift_management")

    /** Экран активной смены. */
    object ActiveShift : Screen("active_shift/{shiftId}") {
        /**
         * Создает маршрут для конкретной активной смены.
         *
         * @param shiftId Идентификатор смены.
         */
        fun createRoute(shiftId: Long) = "active_shift/$shiftId"
    }

    /** Экран отчета по смене. */
    object ShiftReport : Screen("shift_report/{shiftId}") {
        /**
         * Создает маршрут для отчета по конкретной смене.
         *
         * @param shiftId Идентификатор смены.
         */
        fun createRoute(shiftId: Long) = "shift_report/$shiftId"
    }

    /** Экран настроек видов топлива. */
    object FuelSettings : Screen("fuel_settings")
}
