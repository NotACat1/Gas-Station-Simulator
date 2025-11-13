package com.example.lr3_2.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Сущность, представляющая тип топлива на автозаправочной станции.
 *
 * @property id Уникальный идентификатор типа топлива (генерируется автоматически).
 * @property name Название топлива (например, "АИ-92", "ДТ").
 * @property pricePerLiter Текущая цена за литр топлива.
 *
 * Таблица `fuel_types` имеет уникальный индекс по полю [name],
 * что предотвращает дублирование одноимённых типов топлива.
 */
@Entity(
    tableName = "fuel_types",
    indices = [Index(value = ["name"], unique = true)]
)
data class FuelType(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val pricePerLiter: Double
)
