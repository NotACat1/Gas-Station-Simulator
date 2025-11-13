package com.example.lr3_2.ui.screens.settings

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.lr3_2.data.db.entities.FuelType

/**
 * Экран управления видами топлива.
 *
 * Позволяет:
 * - добавлять и редактировать виды топлива (название, цену);
 * - удалять существующие виды топлива;
 * - просматривать текущий список доступных видов.
 *
 * Также реализует валидацию введённых данных и отображение ошибок.
 *
 * @param viewModel [FuelSettingsViewModel] — модель представления, обрабатывающая бизнес-логику.
 * @param onNavigateBack функция обратного вызова для возврата к предыдущему экрану.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelSettingsScreen(
    viewModel: FuelSettingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val fuelTypes by viewModel.fuelTypes.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var fuelName by remember { mutableStateOf("") }
    var fuelPrice by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf<FuelType?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки топлива") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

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
                        "Добавление/редактирование топлива",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fuelName,
                        onValueChange = {
                            fuelName = it
                            viewModel.clearError()
                        },
                        label = { Text("Название топлива (АИ-92, ДТ и т.п.)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = uiState.error?.contains("Название") == true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fuelPrice,
                        onValueChange = {
                            fuelPrice = it
                            viewModel.clearError()
                        },
                        label = { Text("Цена за литр, ₽") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = uiState.error?.contains("Цена") == true
                    )

                    uiState.error?.let {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.saveFuelType(fuelName, fuelPrice) {
                                fuelName = ""
                                fuelPrice = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = fuelName.isNotBlank() && fuelPrice.isNotBlank()
                    ) {
                        Text("Сохранить")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Список доступных видов топлива",
                style = MaterialTheme.typography.titleMedium
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(fuelTypes) { fuel ->
                    FuelTypeItem(
                        fuel = fuel,
                        onEdit = {
                            fuelName = fuel.name
                            fuelPrice = "%.2f".format(fuel.pricePerLiter)
                            viewModel.clearError()
                        },
                        onDelete = { showDeleteDialog = fuel }
                    )
                }

                if (fuelTypes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Пока нет добавленных видов топлива",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Диалог подтверждения удаления
    showDeleteDialog?.let { fuel ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Удалить топливо?") },
            text = {
                Text(
                    "Вы действительно хотите удалить «${fuel.name}»?\n" +
                            "Если это топливо используется в отчетах, могут возникнуть ошибки."
                )
            },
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
                            viewModel.deleteFuel(fuel)
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Удалить")
                    }
                }

            }
        )
    }
}

/**
 * Элемент списка для отображения одного вида топлива.
 *
 * Отображает:
 * - название топлива;
 * - цену за литр;
 * - кнопки для редактирования и удаления.
 *
 * Может быть нажат для быстрого редактирования выбранного топлива.
 *
 * @param fuel объект [FuelType], содержащий данные о топливе.
 * @param onEdit обработчик события редактирования топлива.
 * @param onDelete обработчик события удаления топлива.
 */
@Composable
fun FuelTypeItem(
    fuel: FuelType,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    fuel.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "%.2f ₽/л".format(fuel.pricePerLiter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Редактировать",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
