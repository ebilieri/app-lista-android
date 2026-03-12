package com.listaapp.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "itens_lista",
    foreignKeys = [
        ForeignKey(
            entity = ListaEntity::class,
            parentColumns = ["id"],
            childColumns = ["listaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listaId")]
)
data class ItemListaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val listaId: Long,
    val descricao: String,
    val concluido: Boolean = false,
    val ordem: Int = 0,
    val dataCriacao: Long
)
