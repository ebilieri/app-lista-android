package com.listaapp.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.listaapp.data.database.ListaDatabase
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (
            action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = ListaDatabase.getInstance(appContext)
                val listaRepository = ListaRepository(database.listaDao())
                val itemRepository = ItemListaRepository(database.itemListaDao())
                ListaReminderScheduler(appContext).rescheduleAllPending(
                    listaRepository = listaRepository,
                    itemRepository = itemRepository
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
