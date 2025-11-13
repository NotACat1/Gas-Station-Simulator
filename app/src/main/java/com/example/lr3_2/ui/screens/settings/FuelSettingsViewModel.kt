package com.example.lr3_2.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lr3_2.data.db.entities.FuelType
import com.example.lr3_2.domain.usecase.DeleteFuelTypeUseCase
import com.example.lr3_2.domain.usecase.GetFuelTypesUseCase
import com.example.lr3_2.domain.usecase.SaveFuelTypeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Состояние UI экрана настроек топлива.
 *
 * @property error Текст ошибки, отображаемый пользователю.
 */
data class FuelSettingsUiState(
    val error: String? = null
)

/**
 * ViewModel для экрана управления типами топлива.
 *
 * Отвечает за получение, добавление, обновление и удаление видов топлива,
 * а также за валидацию пользовательского ввода.
 *
 * @property getFuelTypesUseCase Use case для получения списка видов топлива.
 * @property saveFuelTypeUseCase Use case для добавления или обновления топлива.
 * @property deleteFuelTypeUseCase Use case для удаления топлива.
 */
@HiltViewModel
class FuelSettingsViewModel @Inject constructor(
    private val getFuelTypesUseCase: GetFuelTypesUseCase,
    private val saveFuelTypeUseCase: SaveFuelTypeUseCase,
    private val deleteFuelTypeUseCase: DeleteFuelTypeUseCase
) : ViewModel() {
    /**
     * Текущее состояние списка видов топлива.
     */
    val fuelTypes: StateFlow<List<FuelType>> = getFuelTypesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Состояние UI для отображения ошибок и обновлений.
     */
    private val _uiState = MutableStateFlow(FuelSettingsUiState())
    val uiState = _uiState.asStateFlow()

    /**
     * Сохраняет или обновляет тип топлива после проверки введённых данных.
     *
     * @param name Название топлива.
     * @param priceStr Цена за литр в строковом формате.
     * @param onSuccess Колбэк, вызываемый при успешном сохранении.
     */
    fun saveFuelType(name: String, priceStr: String, onSuccess: () -> Unit) {
        // Заменяем запятую на точку, чтобы корректно парсить "47,25"
        val normalized = priceStr.replace(',', '.')
        val price = normalized.toDoubleOrNull()

        when {
            name.isBlank() -> {
                _uiState.update { it.copy(error = "Название не может быть пустым") }
                return
            }
            priceStr.isBlank() -> {
                _uiState.update { it.copy(error = "Цена не может быть пустой") }
                return
            }
            price == null -> {
                _uiState.update { it.copy(error = "Введите корректное числовое значение цены (например, 47.25)") }
                return
            }
            price <= 0 -> {
                _uiState.update { it.copy(error = "Цена должна быть положительным числом") }
                return
            }
            // Проверка на количество знаков после запятой
            !priceStr.matches(Regex("""^\d+([.,]\d{1,2})?$""")) -> {
                _uiState.update { it.copy(error = "Цена должна содержать не более двух знаков после запятой") }
                return
            }
        }

        viewModelScope.launch {
            try {
                val existingFuel = fuelTypes.first().find { it.name.equals(name, ignoreCase = true) }
                val fuel = existingFuel?.copy(
                    pricePerLiter = price
                ) ?: FuelType(
                    name = name,
                    pricePerLiter = price
                )

                saveFuelTypeUseCase(fuel)
                _uiState.update { it.copy(error = null) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Ошибка при сохранении топлива") }
            }
        }
    }

    /**
     * Удаляет указанный тип топлива.
     *
     * @param fuelType Объект [FuelType], который нужно удалить.
     */
    fun deleteFuel(fuelType: FuelType) {
        viewModelScope.launch {
            try {
                deleteFuelTypeUseCase(fuelType)
                _uiState.update { it.copy(error = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Ошибка удаления топлива") }
            }
        }
    }

    /**
     * Сбрасывает сообщение об ошибке.
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
