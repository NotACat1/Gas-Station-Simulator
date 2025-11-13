package com.example.lr3_2.ui.screens.shift_report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lr3_2.domain.model.ShiftReport
import com.example.lr3_2.domain.usecase.GetShiftReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана отчета по смене.
 *
 * Отвечает за загрузку и хранение данных отчета с помощью [GetShiftReportUseCase].
 * Работает в рамках жизненного цикла Compose с использованием Hilt для DI.
 *
 * @param savedStateHandle Содержит параметры навигации (в частности, `shiftId`).
 * @param getShiftReportUseCase Use case для получения детального отчета по смене.
 */
@HiltViewModel
class ShiftReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getShiftReportUseCase: GetShiftReportUseCase
) : ViewModel() {

    /** Идентификатор смены, переданный через навигацию. */
    val shiftId: Long = checkNotNull(savedStateHandle["shiftId"])

    private val _report = MutableStateFlow<ShiftReport?>(null)

    /** Поток с текущим состоянием отчета по смене. */
    val report: StateFlow<ShiftReport?> = _report.asStateFlow()

    init {
        loadReport()
    }

    /**
     * Загружает отчет по смене из репозитория.
     *
     * Использует корутину для выполнения запроса в фоновом потоке.
     */
    private fun loadReport() {
        viewModelScope.launch {
            try {
                val shiftReport = getShiftReportUseCase(shiftId)
                _report.value = shiftReport
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
