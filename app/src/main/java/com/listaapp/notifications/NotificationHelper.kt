package com.listaapp.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.listaapp.MainActivity
import com.listaapp.R

object NotificationHelper {

    const val CHANNEL_ID = "lembretes_listas"
    const val EXTRA_LISTA_ID = "extra_lista_id"
    private const val NOTIFICATION_ID_OFFSET = 10_000

    fun notificationIdFor(listaId: Long): Int {
        return NOTIFICATION_ID_OFFSET + (listaId and 0x0FFFFFFF).toInt()
    }

    fun createNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lembretes de listas",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Aviso único quando chegar a data e hora agendadas para executar uma lista de tarefas."
            enableVibration(true)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showListaReminderNotification(
        context: Context,
        listaId: Long,
        nomeLista: String,
        pendentes: Int,
        total: Int
    ) {
        if (!hasNotificationPermission(context)) return

        createNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_LISTA_ID, listaId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationIdFor(listaId),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val textoCorpo = when {
            total == 0 -> "Chegou o horário agendado para executar esta lista."
            pendentes == 1 -> "1 tarefa pendente pronta para ser executada."
            else -> "$pendentes tarefas pendentes prontas para serem executadas."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_reminder)
            .setContentTitle(nomeLista)
            .setContentText(textoCorpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(textoCorpo))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(notificationIdFor(listaId), notification)
        } catch (_: SecurityException) {
            // Permissão revogada entre a checagem e a exibição
        }
    }

    fun cancelNotification(context: Context, listaId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationIdFor(listaId))
    }
}
