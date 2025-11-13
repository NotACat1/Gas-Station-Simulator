package com.example.lr3_2.ui.screens.active_shift

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lr3_2.data.db.entities.FuelType
import com.example.lr3_2.data.db.entities.Sale
import com.example.lr3_2.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Состояние UI при работе с продажами.
 *
 * @property isSuccess Флаг успешной операции.
 * @property isLoading Флаг загрузки.
 * @property error Текст ошибки (если есть).
 */
data class SaleUiState(
    val isSuccess: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel для экрана активной смены.
 *
 * Управляет состоянием текущей смены, списком продаж и операциями с ними:
 * добавлением, редактированием, удалением и завершением смены.
 *
 * @property shiftId Идентификатор активной смены, полученный из [SavedStateHandle].
 * @property getFuelTypesUseCase Use case для получения списка видов топлива.
 * @property addSaleUseCase Use case для добавления новой продажи.
 * @property endShiftUseCase Use case для завершения смены.
 * @property getActiveShiftUseCase Use case для получения текущей активной смены.
 * @property getSalesForShiftUseCase Use case для получения списка продаж в рамках смены.
 * @property updateSaleUseCase Use case для обновления данных о продаже.
 * @property deleteSaleUseCase Use case для удаления продажи.
 */
@HiltViewModel
class ActiveShiftViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFuelTypesUseCase: GetFuelTypesUseCase,
    private val addSaleUseCase: AddSaleUseCase,
    private val endShiftUseCase: EndShiftUseCase,
    private val getActiveShiftUseCase: GetActiveShiftUseCase,
    private val getSalesForShiftUseCase: GetSalesForShiftUseCase,
    private val updateSaleUseCase: UpdateSaleUseCase,
    private val deleteSaleUseCase: DeleteSaleUseCase
) : ViewModel() {

    val shiftId: Long = checkNotNull(savedStateHandle["shiftId"])

    /**
     * Список доступных видов топлива.
     */
    val fuelTypes: StateFlow<List<FuelType>> = getFuelTypesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Список продаж, относящихся к текущей смене.
     */
    val sales: StateFlow<List<Sale>> = getSalesForShiftUseCase(shiftId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Состояние текущей продажи — успех, ошибка или загрузка.
     */
    private val _saleState = MutableStateFlow(SaleUiState())
    val saleState = _saleState.asStateFlow()

    /**
     * Флаг завершения смены.
     * Используется для навигации или обновления UI после успешного завершения.
     */
    private val _shiftEnded = MutableStateFlow(false)
    val shiftEnded = _shiftEnded.asStateFlow()

    /**
     * Текущая редактируемая продажа, если пользователь находится в режиме редактирования.
     */
    private val _editingSale = MutableStateFlow<Sale?>(null)
    val editingSale = _editingSale.asStateFlow()

    /**
     * Сохраняет новую или отредактированную продажу после проверки введённых данных.
     *
     * @param selectedFuel выбранный вид топлива.
     * @param litersStr введённое количество литров (строкой).
     */
    fun saveSale(selectedFuel: FuelType?, litersStr: String) {
        // Замена запятой на точку для корректного парсинга "12,5"
        val normalized = litersStr.replace(',', '.')
        val liters = normalized.toDoubleOrNull()

        // Проверки с понятными ошибками
        when {
            selectedFuel == null -> {
                _saleState.value = SaleUiState(error = "Выберите вид топлива из списка.")
                return
            }
            litersStr.isBlank() -> {
                _saleState.value = SaleUiState(error = "Введите количество литров.")
                return
            }
            liters == null -> {
                _saleState.value = SaleUiState(error = "Количество литров должно быть числом (например, 15.5).")
                return
            }
            liters <= 0 -> {
                _saleState.value = SaleUiState(error = "Количество литров должно быть больше нуля.")
                return
            }
            !litersStr.matches(Regex("""^\d+([.,]\d{1,2})?$""")) -> {
                _saleState.value = SaleUiState(error = "Можно указать не более двух знаков после запятой.")
                return
            }
            liters > 10000 -> {
                _saleState.value = SaleUiState(error = "Количество литров слишком большое (максимум 10 000 л).")
                return
            }
        }

        viewModelScope.launch {
            _saleState.value = SaleUiState(isLoading = true)
            try {
                val editing = _editingSale.value
                if (editing != null) {
                    updateSaleUseCase(editing, selectedFuel.id, liters)
                } else {
                    addSaleUseCase(shiftId, selectedFuel.id, liters)
                }
                _saleState.value = SaleUiState(isSuccess = true)
                cancelEditing()
            } catch (e: Exception) {
                _saleState.value = SaleUiState(error = e.message ?: "Ошибка при сохранении заказа.")
            }
        }
    }

    /**
     * Удаляет указанную продажу.
     *
     * @param sale объект [Sale], который требуется удалить.
     */
    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            try {
                deleteSaleUseCase(sale)
                if (_editingSale.value?.id == sale.id) cancelEditing()
            } catch (e: Exception) {
                _saleState.value = SaleUiState(error = e.message ?: "Ошибка при удалении заказа.")
            }
        }
    }

    /**
     * Устанавливает режим редактирования для выбранной продажи.
     *
     * @param sale продажа, выбранная для редактирования.
     */
    fun onEditSaleClicked(sale: Sale) {
        _editingSale.value = sale
    }

    /**
     * Отменяет текущий режим редактирования.
     */
    fun cancelEditing() {
        _editingSale.value = null
    }

    /**
     * Сбрасывает состояние UI после успешной операции или ошибки.
     */
    fun clearSaleUiState() {
        _saleState.update { it.copy(isSuccess = false, error = null, isLoading = false) }
    }

    /**
     * Завершает текущую смену, если она активна.
     */
    fun endShift() {
        viewModelScope.launch {
            try {
                val activeShift = getActiveShiftUseCase().first()
                if (activeShift != null && activeShift.id == shiftId) {
                    endShiftUseCase(activeShift)
                    _shiftEnded.value = true
                } else {
                    _saleState.value = SaleUiState(error = "Не удалось завершить: смена не найдена.")
                }
            } catch (e: Exception) {
                _saleState.value = SaleUiState(error = e.message ?: "Ошибка при завершении смены.")
            }
        }
    }

    /**
     * Сбрасывает флаг завершения смены после обработки в UI.
     */
    fun onShiftEndHandled() {
        _shiftEnded.value = false
    }
}
