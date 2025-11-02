package com.spm.weatherapp.repository

import android.util.Log
import com.spm.weatherapp.api.NetworkService
import com.spm.weatherapp.domain.LoginData
import com.spm.weatherapp.domain.LoginRequest
import com.spm.weatherapp.domain.RegisterData
import com.spm.weatherapp.domain.ResourceResponse
import com.spm.weatherapp.domain.toDto
import com.spm.weatherapp.dto.LogoutResponseDto
import com.spm.weatherapp.dto.RegisterRequestDto
import com.spm.weatherapp.mapper.mapDomain
import com.spm.weatherapp.mapper.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val networkService: NetworkService,
    private val dispatcherIO: CoroutineDispatcher
) : AuthRepository {
    override suspend fun login(loginRequest: LoginRequest): ResourceResponse<LoginData> =
        withContext(dispatcherIO) {
//            networkService.login(loginRequest.toDto()).toResource {it.toDomain()}
            networkService.login(loginRequest.toDto()).mapDomain { it!!.toDomain() }
        }

    override suspend fun register(registerRequest: RegisterRequestDto): ResourceResponse<RegisterData> =
        withContext(dispatcherIO) {
            networkService.register(registerRequest = registerRequest)
                .mapDomain { it!!.toDomain() }
        }

    override suspend fun logout(
        accessToken: String,
        refreshToken: String
    ): ResourceResponse<LogoutResponseDto> = withContext(dispatcherIO) {
        networkService.logout("access_token=$accessToken; refresh_token=$refreshToken")
            .mapDomain { it!! }
    }

    override suspend fun activateAccount(token: String): ResourceResponse<String> =
        withContext(dispatcherIO) {
            networkService.activate(token = token).mapDomain { it!! }
        }
}