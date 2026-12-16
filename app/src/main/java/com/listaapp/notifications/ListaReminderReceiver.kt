package com.listaapp.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.listaapp.data.database.ListaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ListaReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ListaReminderScheduler.ACTION_REMINDER) return
        val listaId = intent.getLongExtra(ListaReminderScheduler.EXTRA_LISTA_ID, -1L)
        if (listaId <= 0L) return
        val scheduledAt = intent.getLongExtra(ListaReminderScheduler.EXTRA_SCHEDULED_AT, -1L)

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = ListaDatabase.getInstance(appContext)
                val listaDao = database.listaDao()
                val itemDao = database.itemListaDao()

                val lista = listaDao.getByIdOnce(listaId) ?: return@launch
                val dataExecucaoDb = lista.dataExecucao ?: return@launch
                if (lista.notificacaoEnviada) return@launch
                if (scheduledAt > 0L && dataExecucaoDb != scheduledAt) return@launch

                // Marca atomicamente como enviada antes de exibir, garantindo disparo único
                val linhasAtualizadas = listaDao.marcarNotificacaoComoEnviadaSePendente(listaId)
                if (linhasAtualizadas == 0) return@launch

                val itens = itemDao.getByListaIdOnce(listaId)
                val pendentes = itens.count { !it.concluido }
                // Se todas as tarefas já estiverem concluídas, evita notificação desnecessária
                if (itens.isNotEmpty() && pendentes == 0) return@launch

                NotificationHelper.showListaReminderNotification(
                    context = appContext,
                    listaId = lista.id,
                    nomeLista = lista.nome,
                    pendentes = pendentes,
                    total = itens.size
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
