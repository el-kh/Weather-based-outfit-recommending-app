package com.spm.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spm.weatherapp.navigation.AppNavigation
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        val viewModel = LoginViewModel(
//            credentialManager = CredentialManager.create(this),
//            socketManager = SocketManager()
//        )
        setContent {
            val startDestination by viewModel.destinationState.collectAsStateWithLifecycle()
            AppNavigation(startDestination = startDestination)
        }
    }
}