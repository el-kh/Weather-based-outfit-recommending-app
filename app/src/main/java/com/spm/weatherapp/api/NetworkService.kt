package com.spm.weatherapp.api

import com.spm.weatherapp.network.NetworkResponse
import com.spm.weatherapp.dto.LoginRequestDto
import com.spm.weatherapp.dto.LoginResponseDto
import com.spm.weatherapp.dto.LogoutResponseDto
import com.spm.weatherapp.dto.RegisterRequestDto
import com.spm.weatherapp.dto.RegisterResponseDto
import com.spm.weatherapp.network.ApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface NetworkService {
    @POST("/auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequestDto
    ): NetworkResponse<ApiResponse<LoginResponseDto>>

    @POST("/auth/register")
    suspend fun register(
        @Body registerRequest: RegisterRequestDto
    ): NetworkResponse<ApiResponse<RegisterResponseDto>>

    @POST("auth/logout")
    suspend fun logout(@Header("Cookie") cookie: String): NetworkResponse<ApiResponse<LogoutResponseDto>>

    @GET("/auth/activate")
    suspend fun activate(@Query("token") token: String): NetworkResponse<ApiResponse<String>>
}