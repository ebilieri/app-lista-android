package com.listaapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.listaapp.data.database.entity.ItemListaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemListaDao {

    @Query("SELECT * FROM itens_lista WHERE listaId = :listaId ORDER BY ordem ASC")
    fun getByListaId(listaId: Long): Flow<List<ItemListaEntity>>

    @Query("SELECT * FROM itens_lista WHERE listaId = :listaId ORDER BY ordem ASC")
    suspend fun getByListaIdOnce(listaId: Long): List<ItemListaEntity>

    @Query("SELECT * FROM itens_lista WHERE id = :id")
    fun getById(id: Long): Flow<ItemListaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemListaEntity): Long

    @Update
    suspend fun update(item: ItemListaEntity)

    @Delete
    suspend fun delete(item: ItemListaEntity)

    @Query("DELETE FROM itens_lista WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE itens_lista SET concluido = :concluido WHERE id = :id")
    suspend fun updateConcluido(id: Long, concluido: Boolean)

    @Query("UPDATE itens_lista SET ordem = :ordem WHERE id = :id")
    suspend fun updateOrdem(id: Long, ordem: Int)

    @Transaction
    suspend fun updateOrdens(ordens: List<Pair<Long, Int>>) {
        ordens.forEach { (id, ordem) ->
            updateOrdem(id, ordem)
        }
    }

    @Query("SELECT COALESCE(MAX(ordem), -1) + 1 FROM itens_lista WHERE listaId = :listaId")
    suspend fun getNextOrdem(listaId: Long): Int
}
