package com.spm.weatherapp.repository

import com.spm.weatherapp.domain.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserFromDbFlow(): Flow<List<User>>
    suspend fun setUserToDb(user: User)
    suspend fun getUserFromDb():User?
    suspend fun removeUserFromDb()
}