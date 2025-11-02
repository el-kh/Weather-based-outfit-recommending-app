package com.spm.weatherapp.repository

import com.spm.weatherapp.domain.LoginData
import com.spm.weatherapp.domain.LoginRequest
import com.spm.weatherapp.domain.RegisterData
import com.spm.weatherapp.domain.ResourceResponse
import com.spm.weatherapp.dto.LogoutResponseDto
import com.spm.weatherapp.dto.RegisterRequestDto

interface AuthRepository {
    suspend fun login(loginRequest: LoginRequest): ResourceResponse<LoginData>
    suspend fun register(registerRequest: RegisterRequestDto): ResourceResponse<RegisterData>
    suspend fun logout(accessToken: String, refreshToken: String): ResourceResponse<LogoutResponseDto>
    suspend fun activateAccount(token:String): ResourceResponse<String>
}