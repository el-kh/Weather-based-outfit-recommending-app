package com.spm.weatherapp.dto

import kotlinx.serialization.Serializable

@Serializable
class RegisterRequestDto(val email: String, val password: String, val name: String)