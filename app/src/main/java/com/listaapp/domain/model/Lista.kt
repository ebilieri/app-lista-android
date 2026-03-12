package com.listaapp.domain.model

import java.time.LocalDateTime

data class Lista(
    val id: Long = 0,
    val nome: String,
    val dataCriacao: LocalDateTime = LocalDateTime.now()
)
