package com.listaapp.domain.model

import java.time.LocalDateTime
import java.util.Locale

private val LOCALE_PT_BR: Locale = Locale.forLanguageTag("pt-BR")
private val ESPACOS_MULTIPLOS_REGEX = Regex("\\s+")

fun String.normalizarDescricaoItem(): String {
    return trim()
        .replace(ESPACOS_MULTIPLOS_REGEX, " ")
        .lowercase(LOCALE_PT_BR)
}

data class ItemLista(
    val id: Long = 0,
    val listaId: Long,
    val descricao: String,
    val concluido: Boolean = false,
    val ordem: Int = 0,
    val dataCriacao: LocalDateTime = LocalDateTime.now()
)
