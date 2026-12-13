package com.example.homie.ui.messages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.example.homie.ui.dayMonth
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Hora del mensaje: «18:05» si es de hoy; si no, «9 de diciembre». */
@Composable
@ReadOnlyComposable
fun timeLabel(epochMillis: Long): String {
    val dateTime = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
    return if (dateTime.toLocalDate() == LocalDate.now()) {
        "%02d:%02d".format(dateTime.hour, dateTime.minute)
    } else {
        dayMonth(dateTime.toLocalDate())
    }
}
