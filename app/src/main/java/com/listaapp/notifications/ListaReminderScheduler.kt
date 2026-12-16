package com.listaapp.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import java.time.LocalDateTime
import java.time.ZoneId

class ListaReminderScheduler(private val context: Context) {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun schedule(listaId: Long, dataExecucao: LocalDateTime) {
        val triggerAtMillis = dataExecucao
            .withSecond(0)
            .withNano(0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        scheduleAtMillis(listaId, triggerAtMillis)
    }

    fun scheduleAtMillis(listaId: Long, triggerAtMillis: Long) {
        val manager = alarmManager ?: return
        cancel(listaId)

        if (triggerAtMillis <= System.currentTimeMillis()) return

        val pendingIntent = buildPendingIntent(
            listaId = listaId,
            scheduledAtMillis = triggerAtMillis,
            flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            manager.canScheduleExactAlarms()

        try {
            if (canUseExact) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(listaId: Long) {
        val manager = alarmManager
        val existing = buildPendingIntent(
            listaId = listaId,
            scheduledAtMillis = 0L,
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            manager?.cancel(existing)
            existing.cancel()
        }
        NotificationHelper.cancelNotification(appContext, listaId)
    }

    suspend fun rescheduleAllPending(
        listaRepository: ListaRepository,
        itemRepository: ItemListaRepository
    ) {
        val agora = System.currentTimeMillis()
        val pendentes = listaRepository.getComAgendamentoPendente()
        val zone = ZoneId.systemDefault()

        for (lista in pendentes) {
            val dataExecucao = lista.dataExecucao ?: continue
            val triggerAtMillis = dataExecucao
                .withSecond(0)
                .withNano(0)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()

            when {
                triggerAtMillis > agora -> {
                    scheduleAtMillis(lista.id, triggerAtMillis)
                }
                agora - triggerAtMillis <= JANELA_ATRASO_BOOT_MS -> {
                    val marcado = listaRepository.marcarNotificacaoComoEnviadaSePendente(lista.id)
                    if (marcado) {
                        val itens = itemRepository.getByListaIdOnce(lista.id)
                        val qtdPendentes = itens.count { !it.concluido }
                        if (itens.isEmpty() || qtdPendentes > 0) {
                            NotificationHelper.showListaReminderNotification(
                                context = appContext,
                                listaId = lista.id,
                                nomeLista = lista.nome,
                                pendentes = qtdPendentes,
                                total = itens.size
                            )
                        }
                    }
                }
                else -> {
                    // Lembrete antigo demais (> 2h): expira silenciosamente sem spam de notificações
                    listaRepository.marcarNotificacaoComoEnviadaSePendente(lista.id)
                }
            }
        }
    }

    private fun buildPendingIntent(
        listaId: Long,
        scheduledAtMillis: Long,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(appContext, ListaReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_LISTA_ID, listaId)
            putExtra(EXTRA_SCHEDULED_AT, scheduledAtMillis)
        }
        return PendingIntent.getBroadcast(
            appContext,
            requestCodeFor(listaId),
            intent,
            flags
        )
    }

    private fun requestCodeFor(listaId: Long): Int {
        return REQUEST_CODE_OFFSET + (listaId and 0x0FFFFFFF).toInt()
    }

    companion object {
        const val ACTION_REMINDER = "br.com.ebilieri.anotai.action.LISTA_REMINDER"
        const val EXTRA_LISTA_ID = "extra_lista_id"
        const val EXTRA_SCHEDULED_AT = "extra_scheduled_at"
        private const val REQUEST_CODE_OFFSET = 20_000
        private const val JANELA_ATRASO_BOOT_MS = 2 * 60 * 60 * 1000L // 2 horas
    }
}
