package com.spm.weatherapp.domain

data class User(
    val id: Long,
    val name: String?,
    val userName: String?,
    val passwordHash: String?
)
