package com.spm.weatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.spm.weatherapp.R
import com.spm.weatherapp.ui.view.screen.LoginScreen
import com.spm.weatherapp.ui.view.screen.RegisterScreen


@Composable
fun AuthNavGraph() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        route = AppRoute.AuthScreen.path,
        startDestination = AuthRoute.LoginRoute.path
    ) {
        composable(route = AuthRoute.LoginRoute.path) {
            LoginScreen(
                webClientID = "${R.string.web_client}",
                onRegisterClick = {
                    navController.navigate(AuthRoute.RegisterRoute.path) {
                        popUpTo(AuthRoute.LoginRoute.path) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(route = AuthRoute.RegisterRoute.path) {
            RegisterScreen(
                onLoginClick = {
                    navController.navigate(AuthRoute.LoginRoute.path) {
                        popUpTo(AuthRoute.RegisterRoute.path) {
                            inclusive = true
                        }
                    }
                }

            )
        }
    }
}

sealed class AuthRoute(val path: String) {
    data object LoginRoute : AuthRoute("login")
    data object RegisterRoute : AuthRoute("register")
}