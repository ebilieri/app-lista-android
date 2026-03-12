package com.listaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.listaapp.ui.navigation.ListaNavHost
import com.listaapp.ui.theme.ListaAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ListaApp

        setContent {
            ListaAppTheme {
                val navController = rememberNavController()
                ListaNavHost(
                    navController = navController,
                    listaRepository = app.listaRepository,
                    itemListaRepository = app.itemListaRepository
                )
            }
        }
    }
}
