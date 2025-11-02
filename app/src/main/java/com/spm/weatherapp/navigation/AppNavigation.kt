package com.spm.weatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.spm.weatherapp.ui.view.screen.SplashScreen
import kotlinx.serialization.Serializable

@Composable
fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = AppRoute.SplashScreen.path) {
            SplashScreen()
        }
        composable(route = AppRoute.AuthScreen.path) {
            AuthNavGraph()
        }
        composable(route = AppRoute.HomePage.path) {
            HomeNavGraph()
        }
    }
}

sealed class AppRoute(val path: String) {
    data object SplashScreen : AppRoute("splash")
    data object AuthScreen : AppRoute("auth")
    data object HomePage : AppRoute("homepage_nav_graph")
}