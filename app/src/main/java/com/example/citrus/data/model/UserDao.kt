package com.example.citrus.data.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("UPDATE users SET name = :name WHERE id = :userId")
    suspend fun updateName(userId: String, name: String)

    @Query("UPDATE users SET phone = :phone WHERE id = :userId")
    suspend fun updatePhone(userId: String, phone: String)

    @Query("UPDATE users SET photoUri = :photoUri WHERE id = :userId")
    suspend fun updatePhoto(userId: String, photoUri: String)

    @Query("UPDATE users SET isLocationEnabled = :isEnabled WHERE id = :userId")
    suspend fun updateLocationPreference(userId: String, isEnabled: Boolean)
}
