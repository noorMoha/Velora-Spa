package com.veloraspa.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val duration: String,
    val description: String,
    val isActive: Boolean = true
)