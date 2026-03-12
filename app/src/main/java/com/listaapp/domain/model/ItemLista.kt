package com.listaapp.domain.model

import java.time.LocalDateTime

data class ItemLista(
    val id: Long = 0,
    val listaId: Long,
    val descricao: String,
    val concluido: Boolean = false,
    val ordem: Int = 0,
    val dataCriacao: LocalDateTime = LocalDateTime.now()
)
