package com.listaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.listaapp.notifications.NotificationHelper
import com.listaapp.ui.navigation.ListaNavHost
import com.listaapp.ui.theme.ListaAppTheme

class MainActivity : ComponentActivity() {

    private var pendingListaIdFromNotification by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingListaIdFromNotification = extractListaId(intent)
        val app = application as ListaApp

        setContent {
            ListaAppTheme {
                val navController = rememberNavController()
                ListaNavHost(
                    navController = navController,
                    listaRepository = app.listaRepository,
                    itemListaRepository = app.itemListaRepository,
                    reminderScheduler = app.reminderScheduler,
                    pendingListaId = pendingListaIdFromNotification,
                    onPendingListaConsumed = { pendingListaIdFromNotification = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractListaId(intent)?.let { listaId ->
            pendingListaIdFromNotification = listaId
        }
    }

    private fun extractListaId(intent: Intent?): Long? {
        val id = intent?.getLongExtra(NotificationHelper.EXTRA_LISTA_ID, -1L) ?: -1L
        return if (id > 0L) id else null
    }
}
