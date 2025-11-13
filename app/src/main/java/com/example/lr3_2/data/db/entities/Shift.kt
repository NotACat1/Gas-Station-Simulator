package com.example.lr3_2.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность, описывающая рабочую смену на АЗС.
 *
 * @property id Уникальный идентификатор смены (генерируется автоматически).
 * @property startTime Время начала смены (в миллисекундах UNIX-времени).
 * @property endTime Время завершения смены или `null`, если смена ещё активна.
 * @property isActive Флаг, указывающий, активна ли смена в данный момент.
 *
 * Таблица `shifts` хранит историю всех смен с возможностью
 * получения активной и завершённых смен.
 */
@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val isActive: Boolean
)
