package com.spm.weatherapp.domain

data class ValidationError(
    val identifier: String,
    val errorMessage: String,
    val severity: Int
)