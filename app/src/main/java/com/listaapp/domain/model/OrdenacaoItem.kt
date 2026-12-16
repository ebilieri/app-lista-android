package com.listaapp.domain.model

import java.text.Collator
import java.util.Locale

enum class OrdenacaoItem {
    MANUAL,
    NOME_ASC,
    RECENTES;

    companion object {
        fun fromStorage(value: String?): OrdenacaoItem {
            if (value.isNullOrBlank()) return MANUAL
            return entries.firstOrNull { it.name == value } ?: MANUAL
        }
    }
}

fun List<ItemLista>.ordenarPor(ordenacao: OrdenacaoItem): List<ItemLista> {
    return when (ordenacao) {
        OrdenacaoItem.MANUAL -> sortedWith(
            compareBy<ItemLista> { it.ordem }.thenBy { it.id }
        )
        OrdenacaoItem.NOME_ASC -> {
            val collator = Collator.getInstance(Locale.forLanguageTag("pt-BR")).apply {
                strength = Collator.PRIMARY
            }
            sortedWith { a, b ->
                val comparacao = collator.compare(a.descricao.trim(), b.descricao.trim())
                if (comparacao != 0) comparacao else a.id.compareTo(b.id)
            }
        }
        OrdenacaoItem.RECENTES -> sortedWith(
            compareByDescending<ItemLista> { it.dataCriacao }.thenByDescending { it.id }
        )
    }
}
