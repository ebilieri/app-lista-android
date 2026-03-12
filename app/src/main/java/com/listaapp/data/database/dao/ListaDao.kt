package com.listaapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.listaapp.data.database.entity.ListaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListaDao {

    @Query("SELECT * FROM listas ORDER BY dataCriacao DESC")
    fun getAllOrderByData(): Flow<List<ListaEntity>>

    @Query("SELECT * FROM listas ORDER BY nome ASC")
    fun getAllOrderByNome(): Flow<List<ListaEntity>>

    @Query("SELECT * FROM listas WHERE id = :id")
    fun getById(id: Long): Flow<ListaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lista: ListaEntity): Long

    @Update
    suspend fun update(lista: ListaEntity)

    @Delete
    suspend fun delete(lista: ListaEntity)

    @Query("DELETE FROM listas WHERE id = :id")
    suspend fun deleteById(id: Long)
}
