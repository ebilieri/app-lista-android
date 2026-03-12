package com.listaapp

import android.app.Application
import com.listaapp.data.database.ListaDatabase
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository

class ListaApp : Application() {

    val database by lazy { ListaDatabase.getInstance(this) }
    val listaRepository by lazy { ListaRepository(database.listaDao()) }
    val itemListaRepository by lazy { ItemListaRepository(database.itemListaDao()) }
}
