package com.listaapp.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.notifications.ListaReminderScheduler
import com.listaapp.ui.screens.DetalhesListaScreen
import com.listaapp.ui.screens.HomeScreen
import com.listaapp.ui.screens.LaunchScreen
import com.listaapp.ui.screens.SobreScreen
import com.listaapp.ui.viewmodel.ItemListaViewModel
import com.listaapp.ui.viewmodel.ListaViewModel

private const val TRANSITION_DURATION_MS = 280

@Composable
fun ListaNavHost(
    navController: NavHostController,
    listaRepository: ListaRepository,
    itemListaRepository: ItemListaRepository,
    reminderScheduler: ListaReminderScheduler,
    pendingListaId: Long? = null,
    onPendingListaConsumed: () -> Unit = {}
) {
    val startDestination = remember {
        if (pendingListaId != null) Screen.Home.route else Screen.Launch.route
    }

    LaunchedEffect(pendingListaId) {
        val targetId = pendingListaId ?: return@LaunchedEffect
        if (navController.currentDestination?.route == Screen.Launch.route) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Launch.route) { inclusive = true }
                launchSingleTop = true
            }
        }
        navController.navigate(Screen.DetalhesLista.createRoute(targetId)) {
            launchSingleTop = true
        }
        onPendingListaConsumed()
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth / 5 },
                animationSpec = tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(TRANSITION_DURATION_MS))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth / 8 },
                animationSpec = tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(TRANSITION_DURATION_MS))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth / 8 },
                animationSpec = tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(TRANSITION_DURATION_MS))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth / 5 },
                animationSpec = tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(TRANSITION_DURATION_MS))
        }
    ) {
        composable(
            route = Screen.Launch.route,
            enterTransition = { fadeIn(tween(150)) },
            exitTransition = {
                fadeOut(tween(320, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 1.04f, animationSpec = tween(320, easing = FastOutSlowInEasing))
            }
        ) {
            LaunchScreen(
                onFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Launch.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.Home.route,
            enterTransition = {
                if (initialState.destination.route == Screen.Launch.route) {
                    fadeIn(tween(340, easing = FastOutSlowInEasing))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth / 5 },
                        animationSpec = tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(TRANSITION_DURATION_MS))
                }
            }
        ) {
            val viewModel: ListaViewModel = viewModel(
                factory = ListaViewModel.Factory(
                    repository = listaRepository,
                    itemRepository = itemListaRepository,
                    reminderScheduler = reminderScheduler
                )
            )
            HomeScreen(
                viewModel = viewModel,
                onListaClick = { listaId ->
                    navController.navigate(Screen.DetalhesLista.createRoute(listaId))
                },
                onAbrirSobre = {
                    navController.navigate(Screen.Sobre.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.Sobre.route) {
            SobreScreen(
                onNavigateBack = { navController.popBackStack() }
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
                    itemRepository = itemListaRepository,
                    reminderScheduler = reminderScheduler
                )
            )
            DetalhesListaScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
