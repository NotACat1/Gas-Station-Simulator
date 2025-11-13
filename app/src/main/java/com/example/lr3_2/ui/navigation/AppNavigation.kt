package com.example.lr3_2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lr3_2.ui.screens.active_shift.ActiveShiftScreen
import com.example.lr3_2.ui.screens.settings.FuelSettingsScreen
import com.example.lr3_2.ui.screens.shift_management.ShiftManagementScreen
import com.example.lr3_2.ui.screens.shift_report.ShiftReportScreen

/**
 * Главный навигационный граф приложения.
 *
 * Определяет маршруты и связи между основными экранами приложения:
 * - Управление сменами
 * - Активная смена
 * - Отчёт по смене
 * - Настройки топлива
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.ShiftManagement.route
    ) {
        composable(Screen.ShiftManagement.route) {
            ShiftManagementScreen(
                onNavigateToActiveShift = { shiftId ->
                    navController.navigate(Screen.ActiveShift.createRoute(shiftId))
                },
                onNavigateToReport = { shiftId ->
                    navController.navigate(Screen.ShiftReport.createRoute(shiftId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.FuelSettings.route)
                }
            )
        }

        composable(
            route = Screen.ActiveShift.route,
            arguments = listOf(navArgument("shiftId") { type = NavType.LongType })
        ) {
            ActiveShiftScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ShiftReport.route,
            arguments = listOf(navArgument("shiftId") { type = NavType.LongType })
        ) {
            ShiftReportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.FuelSettings.route) {
            FuelSettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
