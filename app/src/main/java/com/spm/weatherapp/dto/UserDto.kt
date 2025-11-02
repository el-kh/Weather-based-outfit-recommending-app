package com.spm.weatherapp.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long,
    val createdDate: String,
    val modifyDate: String,
    val isDeleted: Boolean,
    val firstName: String?,
    val lastName: String?,
    val username: String?,
    val passwordHash: String?
)
