package com.example.citrus.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // Firebase UID
    val name: String?,
    val email: String?,
    val phone: String?,
    val photoUri: String? = null, // Local file path
    val isLocationEnabled: Boolean = false
)
