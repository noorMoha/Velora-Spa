package com.veloraspa.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE LOWER(TRIM(email)) = LOWER(TRIM(:email)) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query(
        """
        SELECT * FROM users
        WHERE LOWER(TRIM(email)) = LOWER(TRIM(:email))
          AND password = :password
        LIMIT 1
        """
    )
    suspend fun login(email: String, password: String): UserEntity?

    @Query(
        """
        SELECT * FROM users
        WHERE LOWER(TRIM(email)) = LOWER(TRIM(:email))
          AND password = :password
          AND role = :role
        LIMIT 1
        """
    )
    suspend fun loginWithRole(email: String, password: String, role: String): UserEntity?
}