package com.listaapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.listaapp.data.database.entity.ListaEntity
import kotlinx.coroutines.flow.Flow

data class ListaComContagem(
    val id: Long,
    val nome: String,
    val dataCriacao: Long,
    val ordenacao: String,
    val totalItens: Int,
    val itensConcluidos: Int
)

@Dao
interface ListaDao {

    @Query(
        """
        SELECT l.id, l.nome, l.dataCriacao, l.ordenacao,
               COUNT(i.id) AS totalItens,
               COALESCE(SUM(CASE WHEN i.concluido = 1 THEN 1 ELSE 0 END), 0) AS itensConcluidos
        FROM listas l
        LEFT JOIN itens_lista i ON l.id = i.listaId
        GROUP BY l.id
        ORDER BY l.dataCriacao DESC
        """
    )
    fun getAllOrderByData(): Flow<List<ListaComContagem>>

    @Query(
        """
        SELECT l.id, l.nome, l.dataCriacao, l.ordenacao,
               COUNT(i.id) AS totalItens,
               COALESCE(SUM(CASE WHEN i.concluido = 1 THEN 1 ELSE 0 END), 0) AS itensConcluidos
        FROM listas l
        LEFT JOIN itens_lista i ON l.id = i.listaId
        GROUP BY l.id
        ORDER BY l.nome COLLATE NOCASE ASC
        """
    )
    fun getAllOrderByNome(): Flow<List<ListaComContagem>>

    @Query("SELECT * FROM listas WHERE id = :id")
    fun getById(id: Long): Flow<ListaEntity?>

    @Query("SELECT * FROM listas WHERE id = :id")
    suspend fun getByIdOnce(id: Long): ListaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lista: ListaEntity): Long

    @Update
    suspend fun update(lista: ListaEntity)

    @Query("UPDATE listas SET ordenacao = :ordenacao WHERE id = :id")
    suspend fun updateOrdenacao(id: Long, ordenacao: String)

    @Delete
    suspend fun delete(lista: ListaEntity)

    @Query("DELETE FROM listas WHERE id = :id")
    suspend fun deleteById(id: Long)
}
