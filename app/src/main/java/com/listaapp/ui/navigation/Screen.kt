package com.listaapp.ui.navigation

sealed class Screen(val route: String) {
    data object Launch : Screen("launch")
    data object Home : Screen("home")
    data object DetalhesLista : Screen("lista/{listaId}") {
        fun createRoute(listaId: Long) = "lista/$listaId"
    }
    data object Sobre : Screen("sobre")
}
