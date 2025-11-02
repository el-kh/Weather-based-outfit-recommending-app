package com.spm.weatherapp.util

import android.util.Log
import com.spm.weatherapp.domain.LoginRequest
import com.spm.weatherapp.domain.ResourceResponse
import com.spm.weatherapp.domain.User
import com.spm.weatherapp.dto.RegisterRequestDto
import com.spm.weatherapp.repository.AuthRepository
import com.spm.weatherapp.repository.UserRepository
import com.spm.weatherapp.storage.KeyValueStorage
import com.spm.weatherapp.viewmodel.LoginUiStates
import kotlinx.coroutines.flow.first


class LoginUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val keyValueStorage: KeyValueStorage,
) {
    suspend fun login(email: String, password: String): LoginUiStates {
        return when (val loginResponse = authRepository.login(
            LoginRequest(
                email = email,
                password = password
            )
        )) {
            is ResourceResponse.Error -> {
                Log.d("ERROR", "ddd")
                LoginUiStates(
                    username = email,
                    password = password,
                    resultError = loginResponse.errors.firstOrNull() ?: ""
                )
            }

            is ResourceResponse.ErrorValidation -> {
                Log.d("VALIDATIONERROR", "ddd")

                LoginUiStates(
                    username = email,
                    password = password,
                    resultError = loginResponse.errors.firstOrNull()?.errorMessage.orEmpty()
                )
            }

            is ResourceResponse.Fail -> {
                Log.d("FAIL", "adsdsa")
                LoginUiStates(
                    username = email,
                    password = password,
                    resultError = loginResponse.toString()
                )
            }

            is ResourceResponse.Success -> {
                Log.d("LOGGG", "EXAV")
                val user = User(
                    id = loginResponse.data.id,
                    userName = email,
                    name = loginResponse.data.name,
                    passwordHash = null,
                )
                userRepository.setUserToDb(user)
                keyValueStorage.saveString(ACCESS_TOKEN, loginResponse.data.accessToken)
                keyValueStorage.saveString(REFRESH_TOKEN, loginResponse.data.refreshToken)
                LoginUiStates(username = email, password = password)
            }
        }
    }

    suspend fun register(email: String, password: String, name: String): LoginUiStates {
        return when (val registerResponse = authRepository.register(
            registerRequest = RegisterRequestDto(
                email = email,
                password = password,
                name = name
            )
        )) {
            is ResourceResponse.Error -> {
                LoginUiStates(
                    name = name,
                    username = email,
                    password = password,
                    resultError = "Error"
                )
            }

            is ResourceResponse.ErrorValidation -> LoginUiStates(
                name = name,
                username = email,
                password = password,
                resultError = "ErrorValidation"
            )

            is ResourceResponse.Fail -> LoginUiStates(
                name = name,
                username = email,
                password = password,
                resultError = "Failed"
            )

            is ResourceResponse.Success -> {
                LoginUiStates(username = email, password = password, name = name, resultError = "")
            }

        }
    }

    suspend fun logout() {
        val accessToken = keyValueStorage.getString(ACCESS_TOKEN).first()
        val refreshToken = keyValueStorage.getString(REFRESH_TOKEN).first()

        return when (val response = authRepository.logout(accessToken, refreshToken)) {
            is ResourceResponse.Error -> {}
            is ResourceResponse.ErrorValidation -> {}
            is ResourceResponse.Fail -> {

            }

            is ResourceResponse.Success -> {
                keyValueStorage.saveString(ACCESS_TOKEN, "")
                keyValueStorage.saveString(REFRESH_TOKEN, "")
                userRepository.removeUserFromDb()
            }
        }
    }
}