package com.listaapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.listaapp.data.database.entity.ItemListaEntity
import com.listaapp.domain.model.normalizarDescricaoItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemListaDao {

    @Query("SELECT * FROM itens_lista WHERE listaId = :listaId ORDER BY ordem ASC, id ASC")
    fun getByListaId(listaId: Long): Flow<List<ItemListaEntity>>

    @Query("SELECT * FROM itens_lista WHERE listaId = :listaId ORDER BY ordem ASC, id ASC")
    suspend fun getByListaIdOnce(listaId: Long): List<ItemListaEntity>

    @Query("SELECT * FROM itens_lista WHERE id = :id")
    fun getById(id: Long): Flow<ItemListaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemListaEntity): Long

    @Transaction
    suspend fun insertIfNotDuplicate(item: ItemListaEntity): Long? {
        val descricaoNormalizada = item.descricao.normalizarDescricaoItem()
        if (descricaoNormalizada.isEmpty()) return null
        val existentes = getByListaIdOnce(item.listaId)
        if (existentes.any { it.descricao.normalizarDescricaoItem() == descricaoNormalizada }) {
            return null
        }
        val ordem = getNextOrdem(item.listaId)
        return insert(item.copy(descricao = item.descricao.trim(), ordem = ordem))
    }

    @Update
    suspend fun update(item: ItemListaEntity)

    @Transaction
    suspend fun updateIfNotDuplicate(item: ItemListaEntity): Boolean {
        val descricaoNormalizada = item.descricao.normalizarDescricaoItem()
        if (descricaoNormalizada.isEmpty()) return false
        val existentes = getByListaIdOnce(item.listaId)
        if (existentes.any { it.id != item.id && it.descricao.normalizarDescricaoItem() == descricaoNormalizada }) {
            return false
        }
        update(item.copy(descricao = item.descricao.trim()))
        return true
    }

    @Transaction
    suspend fun restoreIfNotDuplicate(item: ItemListaEntity): Long? {
        val descricaoNormalizada = item.descricao.normalizarDescricaoItem()
        if (descricaoNormalizada.isEmpty()) return null
        val existentes = getByListaIdOnce(item.listaId)
        if (existentes.any { it.id != item.id && it.descricao.normalizarDescricaoItem() == descricaoNormalizada }) {
            return null
        }
        return insert(item)
    }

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
