package com.listaapp

import android.app.Application
import com.listaapp.data.database.ListaDatabase
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.notifications.ListaReminderScheduler
import com.listaapp.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AnotaiApp : Application() {

    val database by lazy { ListaDatabase.getInstance(this) }
    val listaRepository by lazy { ListaRepository(database.listaDao()) }
    val itemListaRepository by lazy { ItemListaRepository(database.itemListaDao()) }
    val reminderScheduler by lazy { ListaReminderScheduler(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        appScope.launch {
            reminderScheduler.rescheduleAllPending(
                listaRepository = listaRepository,
                itemRepository = itemListaRepository
            )
        }
    }
}
