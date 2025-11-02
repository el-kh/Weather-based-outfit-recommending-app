package com.spm.weatherapp.api.response

import kotlinx.serialization.Serializable

@Serializable
data class ValidationErrorDto(
    val identifier: String,
    val errorMessage: String,
    val severity: Int
)