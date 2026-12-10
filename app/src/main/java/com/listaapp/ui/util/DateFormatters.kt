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
