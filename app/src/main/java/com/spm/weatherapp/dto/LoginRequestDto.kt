package com.spm.weatherapp.dto

import kotlinx.serialization.Serializable

@Serializable
class LoginRequestDto(val email: String, val password: String)