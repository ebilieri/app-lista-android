package com.listaapp.domain.model

import java.time.LocalDateTime

data class Lista(
    val id: Long = 0,
    val nome: String,
    val dataCriacao: LocalDateTime = LocalDateTime.now(),
    val ordenacao: OrdenacaoItem = OrdenacaoItem.MANUAL,
    val dataExecucao: LocalDateTime? = null,
    val notificacaoEnviada: Boolean = false,
    val totalItens: Int = 0,
    val itensConcluidos: Int = 0
) {
    val itensPendentes: Int
        get() = (totalItens - itensConcluidos).coerceAtLeast(0)

    val progresso: Float
        get() = if (totalItens == 0) 0f else itensConcluidos.toFloat() / totalItens.toFloat()

    val todasConcluidas: Boolean
        get() = totalItens > 0 && itensConcluidos == totalItens
}
