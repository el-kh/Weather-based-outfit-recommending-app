package com.spm.weatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.spm.weatherapp.ui.view.route.HomePageRoute

@Composable
fun HomeNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute.HomePage.path
    ) {
        composable(route = HomeRoute.HomePage.path) {
            HomePageRoute(
                onAccountClick = {
                    navController.navigate(HomeRoute.Account) {
                        popUpTo(HomeRoute.HomePage) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(route = HomeRoute.Account.path) {
//            AccountRoute(onHomeClick = {
//                navController.navigate(HomeRoute.HomePage) {
//                    popUpTo(HomeRoute.Account) {
//                        inclusive = true
//                    }
//
//                }
//            })
        }
    }
}


sealed class HomeRoute(val path: String) {
    data object HomePage : HomeRoute("homepage")

    data object Account : HomeRoute("account")

}