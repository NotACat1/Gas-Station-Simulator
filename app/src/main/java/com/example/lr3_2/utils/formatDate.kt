package com.example.lr3_2.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Форматирует временную метку [timestamp] в строку формата `dd.MM.yyyy HH:mm`.
 *
 * Используется для отображения времени начала и окончания смен,
 * а также времени продажи топлива.
 *
 * @param timestamp Временная метка в миллисекундах.
 * @return Отформатированная дата и время в виде строки.
 */
fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
