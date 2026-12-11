package com.veloraspa.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val password: String,
    val role: String = "customer" // "customer" أو "admin" أو "staff"
)