package com.spm.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spm.weatherapp.navigation.AppRoute
import com.spm.weatherapp.provider.AuthProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainViewModel(private val authProvider: AuthProvider): ViewModel() {
    private val _isLoggedInSharedFlow = MutableSharedFlow<Boolean>()
    val isLoggedInSharedFlow = _isLoggedInSharedFlow

    val destinationState = authProvider.isAuthenticated.map {
        if (it) {
            _isLoggedInSharedFlow.emit(true)
            AppRoute.HomePage.path
        } else {
            AppRoute.AuthScreen.path
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppRoute.SplashScreen.path
    )
}