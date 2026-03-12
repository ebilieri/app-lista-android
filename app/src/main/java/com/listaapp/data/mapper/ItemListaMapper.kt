package com.listaapp.data.mapper

import com.listaapp.data.database.entity.ItemListaEntity
import com.listaapp.domain.model.ItemLista
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun ItemListaEntity.toDomain(): ItemLista {
    return ItemLista(
        id = id,
        listaId = listaId,
        descricao = descricao,
        concluido = concluido,
        ordem = ordem,
        dataCriacao = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(dataCriacao),
            ZoneId.systemDefault()
        )
    )
}

fun ItemLista.toEntity(): ItemListaEntity {
    return ItemListaEntity(
        id = id,
        listaId = listaId,
        descricao = descricao,
        concluido = concluido,
        ordem = ordem,
        dataCriacao = dataCriacao.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
}
