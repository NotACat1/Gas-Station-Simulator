package com.example.lr3_2.ui.screens.active_shift

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.lr3_2.data.db.entities.FuelType
import com.example.lr3_2.data.db.entities.Sale
import kotlinx.coroutines.delay
import com.example.lr3_2.utils.formatDate

/**
 * Экран отображения активной смены с возможностью добавления, редактирования и удаления продаж.
 *
 * Содержит:
 * - форму для добавления или изменения заказа (топливо, количество литров);
 * - список текущих продаж;
 * - кнопку завершения смены;
 * - всплывающие сообщения об ошибках и успехах;
 * - подтверждение удаления заказа.
 *
 * Также автоматически:
 * - очищает уведомления через 3 секунды;
 * - подставляет данные в поля при редактировании;
 * - возвращает на предыдущий экран после завершения смены.
 *
 * @param viewModel [ActiveShiftViewModel] — модель представления, управляющая состоянием экрана.
 * @param onNavigateBack функция обратного вызова для возврата на предыдущий экран.
 */
@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveShiftScreen(
    viewModel: ActiveShiftViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val fuelTypes by viewModel.fuelTypes.collectAsState()
    val saleState by viewModel.saleState.collectAsState()
    val salesList by viewModel.sales.collectAsState()
    val editingSale by viewModel.editingSale.collectAsState()

    var selectedFuel by remember { mutableStateOf<FuelType?>(null) }
    var liters by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showDeleteSaleDialog by remember { mutableStateOf<Sale?>(null) }

    // Событие окончания смены
    val shiftEnded by viewModel.shiftEnded.collectAsState()
    if (shiftEnded) {
        LaunchedEffect(Unit) {
            onNavigateBack()
            viewModel.onShiftEndHandled()
        }
    }

    // Очистка сообщений через 3 секунды
    LaunchedEffect(saleState.isSuccess, saleState.error) {
        if (saleState.isSuccess || saleState.error != null) {
            delay(3000)
            viewModel.clearSaleUiState()
        }
    }

    // Подгрузка данных при редактировании
    LaunchedEffect(editingSale) {
        if (editingSale != null) {
            selectedFuel = fuelTypes.find { it.id == editingSale!!.fuelTypeId }
            liters = editingSale!!.liters.toString()
        } else {
            selectedFuel = null
            liters = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Активная смена №${viewModel.shiftId}") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            if (editingSale == null) "Новый заказ" else "Редактирование заказа",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(8.dp))

                        // Выбор топлива
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedFuel?.name ?: "Выберите топливо",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(
                                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                        enabled = true
                                    )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                fuelTypes.forEach { fuel ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${fuel.name} (${String.format("%.2f ₽/л", fuel.pricePerLiter)})"
                                            )
                                        },
                                        onClick = {
                                            selectedFuel = fuel
                                            expanded = false
                                            viewModel.clearSaleUiState()
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = liters,
                            onValueChange = {
                                liters = it
                                viewModel.clearSaleUiState()
                            },
                            label = { Text("Количество литров") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.saveSale(selectedFuel, liters)
                                },
                                modifier = Modifier.weight(1f),
                                enabled = selectedFuel != null && (liters.toDoubleOrNull() ?: 0.0) > 0
                            ) {
                                Text(if (editingSale == null) "Добавить" else "Сохранить")
                            }

                            if (editingSale != null) {
                                OutlinedButton(
                                    onClick = { viewModel.cancelEditing() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Отмена")
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Сообщения об успехе / ошибке
                        when {
                            saleState.error != null -> {
                                AssistChip(
                                    onClick = { },
                                    label = { Text(saleState.error!!) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        labelColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                )
                            }

                            saleState.isSuccess -> {
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            if (editingSale == null)
                                                "Заказ успешно добавлен!"
                                            else
                                                "Заказ обновлён!"
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Заказы в смене",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(salesList) { sale ->
                SaleItem(
                    sale = sale,
                    fuelName = fuelTypes.find { it.id == sale.fuelTypeId }?.name ?: "Неизвестно",
                    onEdit = { viewModel.onEditSaleClicked(sale) },
                    onDelete = { showDeleteSaleDialog = sale }
                )
            }

            if (salesList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Пока нет заказов в этой смене",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.endShift() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Завершить смену")
                }
            }
        }
    }

    // Диалог удаления заказа
    showDeleteSaleDialog?.let { sale ->
        AlertDialog(
            onDismissRequest = { showDeleteSaleDialog = null },
            title = { Text("Удалить заказ?") },
            text = { Text("Вы действительно хотите удалить заказ на ${sale.liters} л топлива?") },
            confirmButton = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly // можно заменить на Center или End
                ) {
                    OutlinedButton(onClick = { showDeleteSaleDialog = null }) {
                        Text("Отмена")
                    }
                    Button(
                        onClick = {
                            viewModel.deleteSale(sale)
                            showDeleteSaleDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Удалить")
                    }

                }

            },
            dismissButton = {

            }
        )
    }
}

/**
 * Элемент списка, отображающий информацию о продаже топлива в активной смене.
 *
 * Отображает:
 * - тип топлива;
 * - количество литров;
 * - сумму продажи;
 * - время создания заказа.
 *
 * Также содержит кнопки для редактирования и удаления конкретной продажи.
 *
 * @param sale объект [Sale], представляющий конкретную продажу.
 * @param fuelName название топлива, соответствующее продаже.
 * @param onEdit обработчик нажатия на кнопку редактирования.
 * @param onDelete обработчик нажатия на кнопку удаления.
 */
@SuppressLint("DefaultLocale")
@Composable
fun SaleItem(
    sale: Sale,
    fuelName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "$fuelName — ${String.format("%.2f л", sale.liters)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    "Сумма: ${String.format("%.2f ₽", sale.totalPrice)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    formatDate(sale.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

