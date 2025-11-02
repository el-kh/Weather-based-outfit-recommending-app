package com.spm.weatherapp.domain

import com.spm.weatherapp.dto.LoginRequestDto

data class LoginRequest(
    val userId: Int = -1,
    val email: String,
    val password: String
)

fun LoginRequest.toDto(): LoginRequestDto {
    return LoginRequestDto(email = email, password = password)
}