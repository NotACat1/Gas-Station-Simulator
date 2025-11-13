package com.example.lr3_2.ui.screens.shift_management

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.lr3_2.data.db.entities.Shift
import com.example.lr3_2.data.model.ShiftWithRevenue
import com.example.lr3_2.utils.formatDate

/**
 * Экран управления сменами.
 *
 * Позволяет:
 * - просматривать активную смену;
 * - начинать новую смену;
 * - переходить к работе с активной сменой;
 * - просматривать завершённые смены с выручкой;
 * - удалять старые смены;
 * - открывать экран настроек.
 *
 * Обеспечивает навигацию к:
 * - активной смене ([onNavigateToActiveShift]);
 * - отчёту по смене ([onNavigateToReport]);
 * - экрану настроек ([onNavigateToSettings]).
 *
 * @param viewModel [ShiftManagementViewModel] — модель представления, управляющая данными смен.
 * @param onNavigateToActiveShift навигация к экрану активной смены по её идентификатору.
 * @param onNavigateToReport навигация к экрану отчёта по завершённой смене.
 * @param onNavigateToSettings навигация к экрану настроек топлива.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftManagementScreen(
    viewModel: ShiftManagementViewModel = hiltViewModel(),
    onNavigateToActiveShift: (Long) -> Unit,
    onNavigateToReport: (Long) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val activeShift by viewModel.activeShift.collectAsState()
    val pastShifts by viewModel.pastShifts.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<Shift?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Управление сменами") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Текущая смена",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            ActiveShiftCard(
                activeShift = activeShift,
                onStartShift = { viewModel.startShift() },
                onContinueShift = { activeShift?.id?.let(onNavigateToActiveShift) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.color
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "История смен",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (pastShifts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Нет завершённых смен",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(pastShifts) { shiftWithRevenue ->
                        ShiftItem(
                            shiftWithRevenue = shiftWithRevenue,
                            onClick = { onNavigateToReport(shiftWithRevenue.shift.id) },
                            onDelete = { showDeleteDialog = shiftWithRevenue.shift }
                        )
                    }
                }
            }
        }
    }

    // Диалог подтверждения удаления
    showDeleteDialog?.let { shift ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Удалить смену?") },
            text = { Text("Вы уверены, что хотите удалить смену №${shift.id}? Это действие необратимо.") },
            confirmButton = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly // можно заменить на Center или End
                ) {
                    OutlinedButton(onClick = { showDeleteDialog = null }) {
                        Text("Отмена")
                    }
                    Button(
                        onClick = {
                            viewModel.deleteShift(shift)
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Удалить")
                    }
                }
            }
        )
    }

    // Навигация при запуске новой смены
    val navigationEvent by viewModel.navigateToActiveShift.collectAsState()
    navigationEvent?.let { shiftId ->
        onNavigateToActiveShift(shiftId)
        viewModel.onNavigationHandled()
    }
}

/**
 * Карточка состояния активной смены.
 *
 * Отображает:
 * - информацию об активной смене (номер, время начала);
 * - кнопку для продолжения работы;
 * - или, если смена отсутствует, кнопку для начала новой смены.
 *
 * Используется на экране [ShiftManagementScreen].
 *
 * @param activeShift объект [Shift], представляющий активную смену, или `null`, если смена отсутствует.
 * @param onStartShift обработчик события начала новой смены.
 * @param onContinueShift обработчик перехода к текущей активной смене.
 */
@Composable
fun ActiveShiftCard(
    activeShift: Shift?,
    onStartShift: () -> Unit,
    onContinueShift: () -> Unit
) {
    val backgroundColor = if (activeShift == null)
        MaterialTheme.colorScheme.surfaceVariant
    else
        MaterialTheme.colorScheme.primaryContainer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(backgroundColor)
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (activeShift == null) {
                Text(
                    "Нет активной смены",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onStartShift) {
                    Text("Начать смену")
                }
            } else {
                Text(
                    "Активная смена №${activeShift.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Начало: ${formatDate(activeShift.startTime)}")
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onContinueShift,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Продолжить работу")
                }
            }
        }
    }
}

/**
 * Элемент списка завершённых смен.
 *
 * Отображает:
 * - идентификатор смены;
 * - время начала и окончания;
 * - общую выручку за смену.
 *
 * Предоставляет возможность:
 * - открыть отчёт по смене;
 * - удалить смену.
 *
 * @param shiftWithRevenue объект [ShiftWithRevenue], содержащий данные смены и её выручку.
 * @param onClick обработчик перехода к отчёту по выбранной смене.
 * @param onDelete обработчик удаления смены.
 */
@Composable
fun ShiftItem(
    shiftWithRevenue: ShiftWithRevenue,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val shift = shiftWithRevenue.shift
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Смена №${shift.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Начало: ${formatDate(shift.startTime)}",
                    style = MaterialTheme.typography.bodySmall
                )
                shift.endTime?.let {
                    Text(
                        "Окончание: ${formatDate(it)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    "Выручка: ${"%.2f".format(shiftWithRevenue.totalRevenue)} ₽",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить смену",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}