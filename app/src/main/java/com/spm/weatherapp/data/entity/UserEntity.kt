package com.spm.weatherapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey
    val id: Long = 0,
    @ColumnInfo(name = "name")
    val name: String? = null,
    @ColumnInfo(name = "user_name")
    val userName: String? = null,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String? = null,
)