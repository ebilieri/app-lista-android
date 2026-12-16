package com.listaapp.ui.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localePtBr = Locale.forLanguageTag("pt-BR")
private val horaFormatter = DateTimeFormatter.ofPattern("HH:mm", localePtBr)
private val diaMesFormatter = DateTimeFormatter.ofPattern("dd 'de' MMM", localePtBr)
private val dataCompletaFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", localePtBr)

fun LocalDateTime.formatarDataAmigavel(hoje: LocalDate = LocalDate.now()): String {
    val data = toLocalDate()
    return when {
        data == hoje -> "Hoje às ${format(horaFormatter)}"
        data == hoje.minusDays(1) -> "Ontem às ${format(horaFormatter)}"
        data.year == hoje.year -> format(diaMesFormatter).replace(".", "")
        else -> format(dataCompletaFormatter)
    }
}

fun LocalDateTime.formatarAgendamento(hoje: LocalDate = LocalDate.now()): String {
    val data = toLocalDate()
    val hora = format(horaFormatter)
    return when {
        data == hoje -> "Hoje às $hora"
        data == hoje.plusDays(1) -> "Amanhã às $hora"
        data == hoje.minusDays(1) -> "Ontem às $hora"
        data.year == hoje.year -> "${format(diaMesFormatter).replace(".", "")} às $hora"
        else -> "${format(dataCompletaFormatter)} às $hora"
    }
}

fun LocalDate.formatarDataCurta(): String {
    return format(dataCompletaFormatter)
}

fun LocalDateTime.formatarHora(): String {
    return format(horaFormatter)
}
