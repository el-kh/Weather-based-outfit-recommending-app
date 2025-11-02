package com.spm.weatherapp.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class LoginDto(
    @SerialName("token")
    val token: String,
    @SerialName("user")
    val user: UserDto
)

@Serializable
data class LoginResponseDto(
    val message: String,
    val access_token: String,
    val refresh_token: String,
    val token_type: String,
    val expires_in: Int,
    val name: String?,
    val id: Long,

//    val token: String?,
//    val isExpired: Boolean,
//    val user: UserDto
)
