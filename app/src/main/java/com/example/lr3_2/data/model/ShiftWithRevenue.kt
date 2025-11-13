package com.example.lr3_2.data.model

import androidx.room.Embedded
import com.example.lr3_2.data.db.entities.Shift

/**
 * Модель, объединяющая данные смены и её общий доход.
 *
 * @property shift объект [Shift].
 * @property totalRevenue общий доход за смену.
 */
data class ShiftWithRevenue(
    @Embedded
    val shift: Shift,
    val totalRevenue: Double
)
