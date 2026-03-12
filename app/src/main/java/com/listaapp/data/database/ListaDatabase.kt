package com.listaapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.listaapp.data.database.dao.ItemListaDao
import com.listaapp.data.database.dao.ListaDao
import com.listaapp.data.database.entity.ItemListaEntity
import com.listaapp.data.database.entity.ListaEntity

@Database(
    entities = [ListaEntity::class, ItemListaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ListaDatabase : RoomDatabase() {

    abstract fun listaDao(): ListaDao
    abstract fun itemListaDao(): ItemListaDao

    companion object {
        @Volatile
        private var INSTANCE: ListaDatabase? = null

        fun getInstance(context: Context): ListaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ListaDatabase::class.java,
                    "lista_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
