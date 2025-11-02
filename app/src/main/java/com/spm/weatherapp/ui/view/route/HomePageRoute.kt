package com.spm.weatherapp.ui.view.route

import androidx.compose.runtime.Composable
import com.spm.weatherapp.ui.view.screen.HomePageScreen
import com.spm.weatherapp.viewmodel.LoginViewModel
import org.koin.androidx.compose.koinViewModel

//import org.koin.androidx.compose.koinViewModel

@Composable
fun HomePageRoute(
    onAccountClick: () -> Unit,
) {
    val loginvm: LoginViewModel = koinViewModel()

    HomePageScreen(
        onAccountClick = onAccountClick,
        onLogout = loginvm::onLogOutClick
    )
}