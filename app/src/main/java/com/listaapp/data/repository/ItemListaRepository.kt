package com.listaapp.data.repository

import com.listaapp.data.database.dao.ItemListaDao
import com.listaapp.data.mapper.toDomain
import com.listaapp.data.mapper.toEntity
import com.listaapp.domain.model.ItemLista
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ItemListaRepository(private val itemListaDao: ItemListaDao) {

    fun getByListaId(listaId: Long): Flow<List<ItemLista>> {
        return itemListaDao.getByListaId(listaId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getByListaIdOnce(listaId: Long): List<ItemLista> {
        return itemListaDao.getByListaIdOnce(listaId).map { it.toDomain() }
    }

    suspend fun insert(item: ItemLista): Long {
        val ordem = itemListaDao.getNextOrdem(item.listaId)
        return itemListaDao.insert(item.copy(ordem = ordem).toEntity())
    }

    suspend fun restore(item: ItemLista): Long {
        return itemListaDao.insert(item.toEntity())
    }

    suspend fun update(item: ItemLista) {
        itemListaDao.update(item.toEntity())
    }

    suspend fun deleteById(id: Long) {
        itemListaDao.deleteById(id)
    }

    suspend fun toggleConcluido(id: Long, concluido: Boolean) {
        itemListaDao.updateConcluido(id, concluido)
    }

    suspend fun updateOrdem(id: Long, ordem: Int) {
        itemListaDao.updateOrdem(id, ordem)
    }

    suspend fun updateOrdens(ordens: List<Pair<Long, Int>>) {
        itemListaDao.updateOrdens(ordens)
    }
}
