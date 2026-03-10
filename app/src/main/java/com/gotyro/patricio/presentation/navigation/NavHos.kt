package com.gotyro.patricio.presentation.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.gotyro.patricio.presentation.screens.BoletoUI
import com.gotyro.patricio.presentation.screens.MainScreen

@Composable
fun NavigationWrapper(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Home,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {

        composable<Home> {
            MainScreen(navHostController =  navController)
        }

        composable<BoletoScreen> { backStackEntry ->

            val args = backStackEntry.toRoute<BoletoScreen>()

            BoletoUI(
                boleto = args.boleto
            )
        }
    }
}