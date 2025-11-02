package com.spm.weatherapp.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponseDto(
    val message: String,
//    val userId: Long,
//    val token: String?,
//    val isExpired: Boolean,
//    val user: UserDto
)