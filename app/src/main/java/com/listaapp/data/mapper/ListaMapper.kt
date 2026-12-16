package com.listaapp.data.mapper

import com.listaapp.data.database.dao.ListaComContagem
import com.listaapp.data.database.entity.ListaEntity
import com.listaapp.domain.model.Lista
import com.listaapp.domain.model.OrdenacaoItem
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun ListaEntity.toDomain(): Lista {
    return Lista(
        id = id,
        nome = nome,
        dataCriacao = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(dataCriacao),
            ZoneId.systemDefault()
        ),
        ordenacao = OrdenacaoItem.fromStorage(ordenacao)
    )
}

fun ListaComContagem.toDomain(): Lista {
    return Lista(
        id = id,
        nome = nome,
        dataCriacao = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(dataCriacao),
            ZoneId.systemDefault()
        ),
        ordenacao = OrdenacaoItem.fromStorage(ordenacao),
        totalItens = totalItens,
        itensConcluidos = itensConcluidos
    )
}

fun Lista.toEntity(): ListaEntity {
    return ListaEntity(
        id = id,
        nome = nome,
        dataCriacao = dataCriacao.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        ordenacao = ordenacao.name
    )
}
