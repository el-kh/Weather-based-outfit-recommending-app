package com.spm.weatherapp.credential

import android.content.Context
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.spm.weatherapp.domain.LoginRequest
import com.spm.weatherapp.repository.AuthRepository
import com.spm.weatherapp.util.LoginUseCase

class AccountManager(
    private val loginUseCase: LoginUseCase,
    private val credentialManager: CredentialManager,
    // MUST be an Activity context for CM UI
    private val activityContext: Context
) {
    /** Try reading a saved password and logging in with it. */
    suspend fun attemptAutoLogin(): LoginResult = try {
        val resp = credentialManager.getCredential(
            context = activityContext,
            request = GetCredentialRequest(listOf(GetPasswordOption()))
        )
        val pwd = resp.credential as PasswordCredential
        val s = loginUseCase.login(email = pwd.id, password = pwd.password)
        LoginResult.Success(s.username)
    } catch (_: NoCredentialException) {
        LoginResult.NoCredentials
    } catch (_: GetCredentialCancellationException) {
        LoginResult.Cancelled
    } catch (e: GetCredentialException) {
        LoginResult.Failure((e.errorMessage ?: e.message ?: "Credential error") as String)
    }

    /** Manual login with the typed credentials; optionally save them to CM on success. */
    suspend fun loginWithPassword(
        username: String,
        password: String,
        saveToCredentialManager: Boolean = true
    ): LoginResult = try {
        val s = loginUseCase.login(email = username, password = password)

        if (saveToCredentialManager) {
            try {
                credentialManager.createCredential(
                    context = activityContext,
                    request = CreatePasswordRequest(id = username, password = password)
                )
            } catch (_: CreateCredentialCancellationException) {
                // user declined save — that's fine, don't fail login
            } catch (_: CreateCredentialException) {
                // saving failed — log if you want, but don't fail login
            }
        }
        LoginResult.Success(s.username)
    } catch (e: Exception) {
        LoginResult.Failure(e.message ?: "Login failed")
    }

    /** Register on your backend first, then offer to save the password. */
    suspend fun signUp(username: String, password: String, name: String): SignUpResult =
        try {
            val state = loginUseCase.register(username, password, name) // <- backend first

            if (state.resultError.isNotBlank()) {
                SignUpResult.Failure(errorMessage = state.resultError)
            } else {
                try {
                    credentialManager.createCredential(
                        context = activityContext,
                        request = CreatePasswordRequest(id = username, password = password)
                    )
                } catch (_: CreateCredentialCancellationException) {
                } catch (e: CreateCredentialException) {
                    // Optional: surface a non-blocking message
                }

                SignUpResult.Success(username)
            }
        } catch (e: IllegalArgumentException) {
            SignUpResult.Failure(e.message ?: "Invalid input")
        } catch (e: Exception) {
            SignUpResult.Failure(e.message ?: "Sign up failed")
        }

    suspend fun logout() {
        loginUseCase.logout()
    }
}

sealed interface SignUpResult {
    data class Success(val username: String) : SignUpResult
    data object Cancelled : SignUpResult
    data class Failure(val errorMessage: String) : SignUpResult
}

sealed interface LoginResult {
    data class Success(val username: String) : LoginResult
    data class Failure(val errorMessage: String) : LoginResult
    data object Cancelled : LoginResult
    data object NoCredentials : LoginResult
}