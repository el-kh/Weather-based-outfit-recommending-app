package com.spm.weatherapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.spm.weatherapp.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Upsert
    suspend fun upsertUser(userEntity: UserEntity)

    @Delete
    suspend fun delete(userEntity: UserEntity)

    @Query("DELETE FROM user")
    suspend fun deleteAll()

    @Query("SELECT * FROM user")
    fun getAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getFirstUser(): UserEntity?

    @Query("SELECT * FROM user WHERE id IN (:userIds)")
    fun loadAllByIds(userIds: IntArray): List<UserEntity>

//    @Query("SELECT * FROM user WHERE name LIKE :first AND " +
//            "name LIKE :last LIMIT 1")
//    fun findByName(first: String, last: String): Flow<UserEntity>

    @Insert
    fun insertAll(vararg userEntities: UserEntity)


}