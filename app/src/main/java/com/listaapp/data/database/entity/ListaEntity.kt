package com.listaapp.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.listaapp.domain.model.OrdenacaoItem

@Entity(tableName = "listas")
data class ListaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val dataCriacao: Long,
    @ColumnInfo(defaultValue = "MANUAL")
    val ordenacao: String = OrdenacaoItem.MANUAL.name,
    val dataExecucao: Long? = null,
    @ColumnInfo(defaultValue = "0")
    val notificacaoEnviada: Boolean = false
)
