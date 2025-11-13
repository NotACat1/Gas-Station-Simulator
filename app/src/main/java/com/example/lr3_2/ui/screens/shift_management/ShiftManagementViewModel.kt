package com.example.lr3_2.ui.screens.shift_management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lr3_2.data.db.entities.Shift
import com.example.lr3_2.data.model.ShiftWithRevenue
import com.example.lr3_2.domain.usecase.DeleteShiftUseCase
import com.example.lr3_2.domain.usecase.GetActiveShiftUseCase
import com.example.lr3_2.domain.usecase.GetPastShiftsUseCase
import com.example.lr3_2.domain.usecase.StartShiftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана управления сменами.
 *
 * Управляет запуском, удалением и отображением активных и прошедших смен.
 *
 * @property getActiveShiftUseCase Use case для получения активной смены.
 * @property getPastShiftsUseCase Use case для получения списка завершённых смен.
 * @property startShiftUseCase Use case для запуска новой смены.
 * @property deleteShiftUseCase Use case для удаления смены.
 */
@HiltViewModel
class ShiftManagementViewModel @Inject constructor(
    private val getActiveShiftUseCase: GetActiveShiftUseCase,
    private val getPastShiftsUseCase: GetPastShiftsUseCase,
    private val startShiftUseCase: StartShiftUseCase,
    private val deleteShiftUseCase: DeleteShiftUseCase
) : ViewModel() {
    /**
     * Текущая активная смена (или null, если активной смены нет).
     */
    val activeShift: StateFlow<Shift?> = getActiveShiftUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /**
     * Список завершённых смен с информацией о выручке.
     */
    val pastShifts: StateFlow<List<ShiftWithRevenue>> = getPastShiftsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Событие навигации к экрану активной смены после её запуска.
     */
    private val _navigateToActiveShift = MutableStateFlow<Long?>(null)
    val navigateToActiveShift = _navigateToActiveShift.asStateFlow()

    /**
     * Запускает новую смену и инициирует переход к экрану активной смены.
     */
    fun startShift() {
        viewModelScope.launch {
            val newShift = startShiftUseCase()
            _navigateToActiveShift.value = newShift.id
        }
    }

    /**
     * Удаляет указанную смену.
     *
     * @param shift Смена, которую нужно удалить.
     */
    fun deleteShift(shift: Shift) {
        viewModelScope.launch {
            deleteShiftUseCase(shift)
        }
    }

    /**
     * Сбрасывает событие навигации после обработки в UI.
     */
    fun onNavigationHandled() {
        _navigateToActiveShift.value = null
    }
}