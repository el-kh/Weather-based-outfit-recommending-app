package com.spm.weatherapp.viewmodel

import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.PasswordCredential
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.spm.weatherapp.credential.AccountManager
import com.spm.weatherapp.credential.LoginResult
import com.spm.weatherapp.credential.SignUpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val accountManager: AccountManager,
    private val credentialManager: CredentialManager,
//    private val socketManager: SocketManager
) : ViewModel() {


    private val _loginUiState = MutableStateFlow<LoginUiState>(LoginUiState.Loading)
    val loginUiState = _loginUiState.asStateFlow()

    private val _uiState = MutableStateFlow(LoginUiStates())
    val uiState = _uiState.asStateFlow()

    fun onUsernameChange(newText: String) {
        _uiState.update { it.copy(username = newText, passwordErrorText = "", nameErrorText = "", resultError = "", userNameErrorText = "") }
    }

    fun onPasswordChange(newText: String) {
        _uiState.update { it.copy(password = newText, passwordErrorText = "", nameErrorText = "", resultError = "", userNameErrorText = "") }
    }

    fun onNameChange(newText: String) {
        _uiState.update { it.copy(name = newText, passwordErrorText = "", nameErrorText = "", resultError = "", userNameErrorText = "") }
    }

    fun onRegistrationConsumed() {
        _uiState.update { it.copy(registration = "") }
    }

    fun onGoogleSignInClick(webClientId: String, context: Context) {
        viewModelScope.launch {
            _loginUiState.value = LoginUiState.Loading

            val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                // nonce string to use when generating a Google ID token
//            .setNonce(nonce)
                .build()

            val request: GetCredentialRequest = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            try {
                val result = credentialManager.getCredential(
                    request = request,
                    context = context,
                )
                handleSignIn(result)
            } catch (e: GetCredentialException) {
                val msg = buildString {
                    append("${e::class.simpleName}: ${e.message}")
                    e.cause?.let { append(" | cause: ${it::class.simpleName}: ${it.message}") }
                }
                Log.e(TAG, "Sign-in failed -> $msg", e)

                _loginUiState.value = when (e) {
                    is NoCredentialException -> LoginUiState.Error("No eligible Google accounts found.")
                    is GetCredentialCancellationException -> LoginUiState.Cancelled
                    is GetCredentialProviderConfigurationException -> LoginUiState.Error("Provider configuration error (check dependencies / Play services).")
                    is GetCredentialUnknownException -> LoginUiState.Error("Unknown error: ${e.message}")
                    else -> LoginUiState.Error("Sign-in failed: ${e::class.simpleName}")
                }
            }
        }
    }

    fun signUp() {
        viewModelScope.launch {
            val username = uiState.value.username
            val password = uiState.value.password
            val name = uiState.value.name

            if (username.isBlank()) {
                _uiState.update { it.copy(userNameErrorText = "Username required") }
                return@launch
            } else _uiState.update { it.copy(userNameErrorText = "") }

            if (password.isBlank()) {
                _uiState.update { it.copy(passwordErrorText = "Password required") }
                return@launch
            } else _uiState.update { it.copy(passwordErrorText = "") }

            if (name.isBlank()) {
                _uiState.update { it.copy(nameErrorText = "Name required") }
                return@launch
            } else _uiState.update { it.copy(nameErrorText = "") }

            val res = accountManager.signUp(
                username = uiState.value.username,
                password = uiState.value.password,
                name = uiState.value.name
            )
            when (res) {
                SignUpResult.Cancelled -> {
                    _uiState.update { it.copy(resultError = "Cancelled") }
                }

                is SignUpResult.Failure -> {
                    _uiState.update { it.copy(resultError = "Failure") }

                }

                is SignUpResult.Success -> {
                    _uiState.update { it.copy(resultError = "") }
                    _uiState.update { it.copy(nameErrorText = "") }
                    _uiState.update { it.copy(userNameErrorText = "") }
                    _uiState.update { it.copy(nameErrorText = "") }
                    _uiState.update { it.copy(registration = "success") }
                }
            }
        }
    }

    fun login() = viewModelScope.launch {
        val username = uiState.value.username
        val password = uiState.value.password

        if (username.isBlank()) {
            _uiState.update { it.copy(userNameErrorText = "Username required") }
            return@launch
        } else _uiState.update { it.copy(userNameErrorText = "") }

        if (password.isBlank()) {
            _uiState.update { it.copy(passwordErrorText = "Password required") }
            return@launch
        } else _uiState.update { it.copy(passwordErrorText = "") }

        when (val result = accountManager.attemptAutoLogin()) {
            LoginResult.NoCredentials -> {
                _uiState.update {
                    it.copy(
                        resultError = "No saved credentials. Please sign in.",
                    )
                }
            }

            LoginResult.Cancelled -> _uiState.update { it.copy(resultError = "Cancelled") }
            is LoginResult.Failure -> _uiState.update { it.copy(resultError = result.errorMessage) }
            is LoginResult.Success -> _uiState.update {
                it.copy(
                    username = result.username,
                    resultError = "",
                    userNameErrorText = "",
                    passwordErrorText = ""
                )
            }
        }
    }

    /** Called when the user taps your normal “Sign in” button in the form */
    fun loginManual(saveToCM: Boolean = true) = viewModelScope.launch {
        val username = uiState.value.username
        val password = uiState.value.password

        if (username.isBlank())
            _uiState.update { it.copy(userNameErrorText = "Username required") }
        else _uiState.update { it.copy(userNameErrorText = "") }

        if (password.isBlank())
            _uiState.update { it.copy(passwordErrorText = "Password required") }
        else _uiState.update { it.copy(passwordErrorText = "") }
        when (val result = accountManager.loginWithPassword(username, password, saveToCM)) {
            is LoginResult.Success -> _uiState.update {
                it.copy(username = result.username, resultError = "")
            }

            is LoginResult.Failure -> _uiState.update { it.copy(resultError = result.errorMessage) }
            LoginResult.Cancelled -> _uiState.update { it.copy(resultError = "Cancelled") }
            LoginResult.NoCredentials -> _uiState.update { it.copy(resultError = "No Credentials") }
        }
    }

//    fun login() {//username: String, password: String){
//        viewModelScope.launch {
//            val result = accountManager.login()
//
//            when (result) {
//                LoginResult.Cancelled -> {
//                    _uiState.update {
//                        it.copy(resultError = "Cancelled")
//                    }
//                }
//
//                is LoginResult.Failure -> {
//                    _uiState.update {
//                        it.copy(resultError = "Failed")
//                    }
//                }
//
//                LoginResult.NoCredentials -> {
//                    _uiState.update {
//                        it.copy(resultError = "No credentials")
//                    }
//                }
//
//                is LoginResult.Success -> {
//                    _uiState.update {
//                        it.copy(
//                            username = result.username,
//                            resultError = "",
//                            passwordErrorText = "SUCCESSSSSS",
//                            userNameErrorText = ""
//                        )
//                    }
//                }
//            }
//        }
//    }


    private fun handleSignIn(result: GetCredentialResponse) {
        // Handle the successfully returned credential.
        val credential = result.credential
        val responseJson: String
        Log.d("INFO LOG", credential.type)

        when (credential) {

            // Passkey credential
            is PublicKeyCredential -> {
                // Share responseJson such as a GetCredentialResponse to your server to validate and
                // authenticate
                responseJson = credential.authenticationResponseJson
            }

            // Password credential
            is PasswordCredential -> {
                // Send ID and password to your server to validate and authenticate.
                val username = credential.id
                val password = credential.password

                println("SENDING TO SERVER \nID:$username\nPASSWORD:$password")
            }

            // GoogleIdToken credential
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        // Use googleIdTokenCredential and extract the ID to validate and
                        // authenticate on your server.

                        val g = GoogleIdTokenCredential.createFrom(credential.data)

                        val user = GoogleUser(
                            id = g.id,                 // Google user ID (sub)
                            idToken = g.idToken,       // <-- send this to your backend to verify
                            displayName = g.displayName,
                            givenName = g.givenName,
                            familyName = g.familyName,
                            picture = g.profilePictureUri,
                            phone = g.phoneNumber
                        )
//                        if(!socketManager.checkUserToken(user.idToken)){}


                        _loginUiState.value = LoginUiState.Success(user)
                        Log.d("INFO LOG 2", user.toString())

                        Log.d("UISTATE", loginUiState.value.javaClass.simpleName)

                        val info = listOf(
                            g.displayName,
                            g.givenName,
                            g.familyName,
                            g.profilePictureUri,
                            g.phoneNumber
                        )

                        Log.d("INFO LOG", info.toString())

                        // You can use the members of googleIdTokenCredential directly for UX
                        // purposes, but don't use them to store or control access to user
                        // data. For that you first need to validate the token:
                        // pass googleIdTokenCredential.getIdToken() to the backend server.
                        // see [validation instructions](https://developers.google.com/identity/gsi/web/guides/verify-google-id-token)
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e(TAG, "Received an invalid google id token response", e)
                    }
                } else {
                    // Catch any unrecognized custom credential type here.
                    Log.e(TAG, "Unexpected type of credential")
                }
            }

            else -> {
                // Catch any unrecognized credential type here.
                Log.e(TAG, "Unexpected type of credential")
            }
        }
    }


    fun onLogOutClick() {
        viewModelScope.launch {
            accountManager.logout()
        }
    }
}

data class GoogleUser(
    val id: String,
    val idToken: String,
    val displayName: String?,
    val givenName: String?,
    val familyName: String?,
    val picture: Uri?,
    val phone: String?,
)

sealed class LoginUiState {
    data object Idle : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val user: GoogleUser) : LoginUiState()
    data class Password(val username: String, val password: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
    data object Cancelled : LoginUiState()
}

data class LoginUiStates(
    val isLoading: Boolean = false,
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val userNameErrorText: String = "",
    val passwordErrorText: String = "",
    val resultError: String = "",
    val nameErrorText: String = "",
    val registration: String = ""
)