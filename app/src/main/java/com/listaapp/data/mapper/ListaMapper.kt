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
        ordenacao = OrdenacaoItem.fromStorage(ordenacao),
        dataExecucao = dataExecucao?.let { millis ->
            LocalDateTime.ofInstant(
                Instant.ofEpochMilli(millis),
                ZoneId.systemDefault()
            )
        },
        notificacaoEnviada = notificacaoEnviada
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
        dataExecucao = dataExecucao?.let { millis ->
            LocalDateTime.ofInstant(
                Instant.ofEpochMilli(millis),
                ZoneId.systemDefault()
            )
        },
        notificacaoEnviada = notificacaoEnviada,
        totalItens = totalItens,
        itensConcluidos = itensConcluidos
    )
}

fun Lista.toEntity(): ListaEntity {
    val zone = ZoneId.systemDefault()
    return ListaEntity(
        id = id,
        nome = nome,
        dataCriacao = dataCriacao.atZone(zone).toInstant().toEpochMilli(),
        ordenacao = ordenacao.name,
        dataExecucao = dataExecucao?.atZone(zone)?.toInstant()?.toEpochMilli(),
        notificacaoEnviada = notificacaoEnviada
    )
}
