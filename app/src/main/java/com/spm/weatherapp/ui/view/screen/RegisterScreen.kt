package com.spm.weatherapp.ui.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spm.weatherapp.R
import com.spm.weatherapp.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun RegisterScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onLoginClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RegisterContent(
        onRegisterClick = viewModel::signUp,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onNameChange = viewModel::onNameChange,
        password = uiState.password,
        login = uiState.username,
        name = uiState.name,
        error = uiState.resultError,
        nameError = uiState.nameErrorText,
        userNameError = uiState.userNameErrorText,
        passwordError = uiState.passwordErrorText,
        registrationState = uiState.registration,
        onRegistrationConsumed = viewModel::onRegistrationConsumed,
        onLoginClick = onLoginClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
    onRegisterClick: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onRegistrationConsumed: () -> Unit,
    password: String,
    login: String,
    error: String,
    name: String,
    nameError: String,
    userNameError: String,
    passwordError: String,
    onLoginClick: () -> Unit,
    registrationState: String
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
                scope.launch { snackbarHostState.showSnackbar("Failed to register") }
        }
        LaunchedEffect(nameError) {
            if (nameError.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar(nameError) }
        }
        LaunchedEffect(userNameError) {
            if (userNameError.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar(userNameError) }
        }
        LaunchedEffect(passwordError) {
            if (passwordError.isNotBlank())
                scope.launch { snackbarHostState.showSnackbar(passwordError) }
        }

        LaunchedEffect(registrationState) {
            if (registrationState == "success") {
                snackbarHostState.showSnackbar("Successfully registered")
                onLoginClick()
                // tell VM we handled it (see VM change below)
                onRegistrationConsumed()
            }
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
                    value = name,
                    onValueChange = { onNameChange(it) },
                    label = { Text("Name") },
                    singleLine = true
                )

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
                modifier = Modifier.width(120.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color("#FF0000".toColorInt()),
                ),
                onClick = onRegisterClick
            ) {
                Text(text = "Register", color = Color("#000000".toColorInt()))
            }

            TextButton(
                onClick = onLoginClick
            ) {
                Text(text = "Already have an account? Login")
            }
        }
    }
}