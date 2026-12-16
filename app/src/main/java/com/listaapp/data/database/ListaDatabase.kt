package com.listaapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.listaapp.data.database.dao.ItemListaDao
import com.listaapp.data.database.dao.ListaDao
import com.listaapp.data.database.entity.ItemListaEntity
import com.listaapp.data.database.entity.ListaEntity

@Database(
    entities = [ListaEntity::class, ItemListaEntity::class],
    version = 3,
    exportSchema = false
)
abstract class ListaDatabase : RoomDatabase() {

    abstract fun listaDao(): ListaDao
    abstract fun itemListaDao(): ItemListaDao

    companion object {
        @Volatile
        private var INSTANCE: ListaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE listas ADD COLUMN ordenacao TEXT NOT NULL DEFAULT 'MANUAL'"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE listas ADD COLUMN dataExecucao INTEGER DEFAULT NULL"
                )
                db.execSQL(
                    "ALTER TABLE listas ADD COLUMN notificacaoEnviada INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getInstance(context: Context): ListaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ListaDatabase::class.java,
                    "lista_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
