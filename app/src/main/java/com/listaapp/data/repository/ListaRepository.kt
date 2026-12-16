package com.listaapp.data.repository

import com.listaapp.data.database.dao.ListaDao
import com.listaapp.data.mapper.toDomain
import com.listaapp.data.mapper.toEntity
import com.listaapp.domain.model.Lista
import com.listaapp.domain.model.OrdenacaoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ListaRepository(private val listaDao: ListaDao) {

    fun getAllOrderByData(): Flow<List<Lista>> {
        return listaDao.getAllOrderByData().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getAllOrderByNome(): Flow<List<Lista>> {
        return listaDao.getAllOrderByNome().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getById(id: Long): Flow<Lista?> {
        return listaDao.getById(id).map { it?.toDomain() }
    }

    suspend fun getByIdOnce(id: Long): Lista? {
        return listaDao.getByIdOnce(id)?.toDomain()
    }

    suspend fun insert(lista: Lista): Long {
        return listaDao.insert(lista.toEntity())
    }

    suspend fun update(lista: Lista) {
        listaDao.update(lista.toEntity())
    }

    suspend fun updateOrdenacao(id: Long, ordenacao: OrdenacaoItem) {
        listaDao.updateOrdenacao(id, ordenacao.name)
    }

    suspend fun deleteById(id: Long) {
        listaDao.deleteById(id)
    }
}
