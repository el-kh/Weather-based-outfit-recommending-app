package com.spm.weatherapp.mapper

import com.spm.weatherapp.data.entity.UserEntity
import com.spm.weatherapp.domain.LoginData
import com.spm.weatherapp.domain.RegisterData
import com.spm.weatherapp.domain.User
import com.spm.weatherapp.dto.LoginResponseDto
import com.spm.weatherapp.dto.LogoutResponseDto
import com.spm.weatherapp.dto.RegisterResponseDto
import com.spm.weatherapp.dto.UserDto


fun RegisterResponseDto.toDomain(): RegisterData {
    return RegisterData(
        message = message
    )
}
fun LogoutResponseDto.toDomain():String = message

fun LoginResponseDto.toDomain(): LoginData {
    return LoginData(
        message = message,
        accessToken = access_token,
        refreshToken = refresh_token,
        tokenType = token_type,
        expiresIn = expires_in,
        id = id,
        name = name
//        userId = userId,
//        token = token,
//        user = user.toDomain(),
    )
}



private fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = firstName,
//        lastName = lastName,
        userName = username,
        passwordHash = passwordHash)
}


fun List<UserEntity>.toDomainList():List<User>{
    return map { it.toDomain() }
}

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        name = name,
//        lastName = lastName,
        userName = userName,
        passwordHash = passwordHash
    )
}



fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
//        lastName = lastName,
        userName = userName
    )
}
