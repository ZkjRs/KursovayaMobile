package com.example.weatherforecast.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Ясно"
    1, 2, 3 -> "Облачно"
    45, 48 -> "Туман"
    51, 53, 55 -> "Морось"
    56, 57 -> "Ледяная морось"
    61, 63, 65 -> "Дождь"
    66, 67 -> "Ледяной дождь"
    71, 73, 75 -> "Снег"
    77 -> "Снежная крупа"
    80, 81, 82 -> "Ливень"
    85, 86 -> "Снегопад"
    95 -> "Гроза"
    96, 99 -> "Гроза с градом"
    else -> "Неизвестно"
}

fun weatherIcon(code: Int): ImageVector = when (code) {
    0 -> Icons.Default.WbSunny
    1, 2, 3 -> Icons.Default.Cloud
    45, 48 -> Icons.Default.CloudQueue
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Default.Grain
    71, 73, 75, 77, 85, 86 -> Icons.Default.AcUnit
    95, 96, 99 -> Icons.Default.Thunderstorm
    else -> Icons.Default.Cloud
}

fun formatDate(date: String): String {
    val parsed = LocalDate.parse(date)
    val formatter = DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))
    return parsed.format(formatter)
}

fun formatTemperature(value: Double): String = "${value.toInt()}°"

fun formatHour(time: String): String {
    val hour = time.substringAfter("T").take(5)
    return hour
}

fun countryName(code: String): String = when (code.uppercase()) {
    "RU" -> "Россия"
    "US" -> "США"
    "GB" -> "Великобритания"
    "DE" -> "Германия"
    "FR" -> "Франция"
    "IT" -> "Италия"
    "ES" -> "Испания"
    "CN" -> "Китай"
    "JP" -> "Япония"
    else -> code
}
