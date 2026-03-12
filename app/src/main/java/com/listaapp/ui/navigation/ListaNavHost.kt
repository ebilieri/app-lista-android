package com.listaapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.ui.screens.DetalhesListaScreen
import com.listaapp.ui.screens.HomeScreen
import com.listaapp.ui.viewmodel.ItemListaViewModel
import com.listaapp.ui.viewmodel.ListaViewModel

@Composable
fun ListaNavHost(
    navController: NavHostController,
    listaRepository: ListaRepository,
    itemListaRepository: ItemListaRepository
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            val viewModel: ListaViewModel = viewModel(
                factory = ListaViewModel.Factory(listaRepository)
            )
            HomeScreen(
                viewModel = viewModel,
                onListaClick = { listaId ->
                    navController.navigate(Screen.DetalhesLista.createRoute(listaId))
                }
            )
        }

        composable(
            route = Screen.DetalhesLista.route,
            arguments = listOf(
                navArgument("listaId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val listaId = backStackEntry.arguments?.getLong("listaId") ?: return@composable
            val viewModel: ItemListaViewModel = viewModel(
                factory = ItemListaViewModel.Factory(
                    listaId = listaId,
                    listaRepository = listaRepository,
                    itemRepository = itemListaRepository
                )
            )
            DetalhesListaScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
