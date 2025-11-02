package com.spm.weatherapp.ui.view.screen

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spm.weatherapp.R
import com.spm.weatherapp.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    webClientID: String,
    onRegisterClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LoginContent(
        onGoogleSignInClick = viewModel::onGoogleSignInClick,
        onLoginClick = viewModel::login,
        webClientID = webClientID,
        error = uiState.resultError,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        password = uiState.password,
        login = uiState.username,
        userNameError = uiState.userNameErrorText,
        passwordError = uiState.passwordErrorText,
        manualLogin = viewModel::loginManual,
        onRegisterClick = onRegisterClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginContent(
    webClientID: String,
    onGoogleSignInClick: (String, Context) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    manualLogin: (Boolean) -> Unit,
    error: String,
    password: String,
    login: String,
    userNameError: String,
    passwordError: String
) {
    val context = LocalContext.current
    var visible by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = { Text(text = "Weather App") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color("#EFEEE6".toColorInt()),
//                    scrolledContainerColor = ,
//                    navigationIconContentColor = Color("#EFBBE6".toColorInt()),
//                    titleContentColor = Color.DarkGray,
                    actionIconContentColor = Color("#EFBBE6".toColorInt()),
                )
            )
        },
        containerColor = Color("#EFEEE6".toColorInt())
    ) { contentPadding ->

        LaunchedEffect(error) {
            if (error.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar("Incorrect Credentials") }
        }
        LaunchedEffect(userNameError) {
            if (userNameError.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar(userNameError) }
        }
        LaunchedEffect(passwordError) {
            if (passwordError.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar(passwordError) }
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(0.6f),
                    shape = RoundedCornerShape(25.dp),
                    value = login,
                    onValueChange = { onUsernameChange(it) },
                    label = { Text("Email") },
                    singleLine = true
                )

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(0.6f),
                    shape = RoundedCornerShape(25.dp),
                    value = password,
                    onValueChange = { onPasswordChange(it) },
                    singleLine = true,
                    label = { Text("Password") },
                    visualTransformation = if (!visible) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                painter = painterResource(if (visible) R.drawable.baseline_visibility_off_24 else R.drawable.baseline_visibility_24),
                                contentDescription = ""
                            )
                        }
                    }
                )
            }

            OutlinedButton(
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color("#0088FF".toColorInt())
                ),
                onClick = {
                    if (error == "Cancelled") {
                        onLoginClick()
                    } else {
                        manualLogin(false)
                    }
                }
            ) {
                Text(text = "Login", color = Color("#FFFFFF".toColorInt()))
            }

            TextButton(
                onClick = onRegisterClick
            ) {
                Text(text = "Don't have an account? Register now")
            }

            val inter = remember { MutableInteractionSource() }


            Icon(
                tint = Color.Unspecified,
                painter = painterResource(R.drawable.android_light_rd_si),
                contentDescription = "",
                modifier = Modifier
                    .clip(RoundedCornerShape(25.dp))
                    .clickable(
                        onClick = { onGoogleSignInClick(webClientID, context) },
                        interactionSource = inter,
                        indication = ripple(true)
                    )
            )

        }
    }
}

@Preview
@Composable
fun LoginScreenPreview() {
//    LoginScreen(
//        LoginViewModel(
//            credentialManager = CredentialManager.create(context = context),
//            socketManager = SocketManager()
//        ),
//        webClientID = "896590223179-iuoll557ovkic3ner8ropdj2lhu56ser.apps.googleusercontent.com",
//        activity = MainActivity
//    )
}