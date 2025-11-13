package com.example.lr3_2.ui.screens.shift_report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.lr3_2.domain.model.FuelReport
import com.example.lr3_2.domain.model.ShiftReport
import com.example.lr3_2.utils.formatDate

/**
 * Экран отображения отчета по смене.
 *
 * Показывает основную информацию о смене, продажи по каждому виду топлива
 * и общую выручку. Управляется через [ShiftReportViewModel].
 *
 * @param viewModel ViewModel, предоставляющая данные отчета.
 * @param onNavigateBack Обработчик для возврата к предыдущему экрану.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftReportScreen(
    viewModel: ShiftReportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val report by viewModel.report.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Отчет по смене №${viewModel.shiftId}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        val currentReport = report

        if (currentReport == null) {
            // Центрированный индикатор загрузки
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                ReportHeader(report = currentReport)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = DividerDefaults.Thickness, color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = "Продажи по топливу",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentReport.fuelReports) { fuelReport ->
                        FuelReportItem(report = fuelReport)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    thickness = DividerDefaults.Thickness, color = MaterialTheme.colorScheme.outlineVariant
                )
                TotalSummary(total = currentReport.totalRevenue)

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Заголовок отчета по смене.
 *
 * Отображает идентификатор смены, дату начала и окончания.
 *
 * @param report Объект отчета по смене.
 */
@Composable
fun ReportHeader(report: ShiftReport) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Смена №${report.shift.id}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Начало: ${formatDate(report.shift.startTime)}",
                style = MaterialTheme.typography.bodyMedium
            )
            report.shift.endTime?.let {
                Text(
                    "Окончание: ${formatDate(it)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/**
 * Элемент списка, отображающий продажи по конкретному виду топлива.
 *
 * @param report Отчет по топливу.
 */
@Composable
fun FuelReportItem(report: FuelReport) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                report.fuelName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Продано: ${"%.2f".format(report.totalLiters)} л",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Выручка: ${"%.2f".format(report.totalRevenue)} ₽",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Итоговый блок, показывающий общую выручку по смене.
 *
 * @param total Общая сумма выручки.
 */
@Composable
fun TotalSummary(total: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Общая выручка",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${"%.2f".format(total)} ₽",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}


