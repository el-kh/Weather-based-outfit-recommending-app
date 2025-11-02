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
// Client ID

//896590223179-bsog2htl30o9tvkgteft7mi5q90pk8uj.apps.googleusercontent.com


// Web app
// Client ID
//896590223179-iuoll557ovkic3ner8ropdj2lhu56ser.apps.googleusercontent.com

// Client Secret
// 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