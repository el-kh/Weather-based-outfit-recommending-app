package com.spm.weatherapp.repository

import com.spm.weatherapp.data.dao.UserDao
import com.spm.weatherapp.domain.User
import com.spm.weatherapp.mapper.toDomain
import com.spm.weatherapp.mapper.toDomainList
import com.spm.weatherapp.mapper.toEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class UserRepositoryImpl(
    private val userDao: UserDao,
    private val dispatcherIO: CoroutineDispatcher
) : UserRepository {
    override fun getUserFromDbFlow(): Flow<List<User>> {
        return userDao.getAll().map {
            it.toDomainList()
        }
    }

    override suspend fun getUserFromDb():User? {
        return userDao.getFirstUser()?.toDomain()
    }

    override suspend fun setUserToDb(user: User) = withContext(dispatcherIO) {
        userDao.upsertUser(user.toEntity())
    }

    override suspend fun removeUserFromDb() {
        withContext(dispatcherIO) {}
        userDao.deleteAll()
    }
}