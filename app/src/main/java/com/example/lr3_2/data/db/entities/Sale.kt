package com.example.lr3_2.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Сущность, представляющая продажу топлива в рамках определённой смены.
 *
 * @property id Уникальный идентификатор продажи (генерируется автоматически).
 * @property shiftId ID смены, в которой была произведена продажа.
 * @property fuelTypeId ID типа топлива, проданного в этой транзакции.
 * @property liters Количество проданных литров.
 * @property pricePerLiter Цена за литр топлива на момент продажи.
 * @property totalPrice Общая сумма продажи (литры × цена за литр).
 * @property timestamp Метка времени, когда была совершена продажа (в миллисекундах).
 *
 * Таблица `sales` содержит внешние ключи:
 * - [Shift.id] с каскадным удалением (при удалении смены удаляются все продажи);
 * - [FuelType.id] с ограничением удаления (нельзя удалить топливо, участвующее в продажах).
 */
@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = Shift::class,
            parentColumns = ["id"],
            childColumns = ["shiftId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FuelType::class,
            parentColumns = ["id"],
            childColumns = ["fuelTypeId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val shiftId: Long,
    val fuelTypeId: Long,
    val liters: Double,
    val pricePerLiter: Double,
    val totalPrice: Double,
    val timestamp: Long
)
