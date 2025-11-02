package com.spm.weatherapp.domain


data class LoginData(
    val message: String,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val id: Long,
    val name: String?

//    val userId: Long,
//    val token: String?,
//    val user: User
)