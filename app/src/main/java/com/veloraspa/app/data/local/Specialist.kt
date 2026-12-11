package com.veloraspa.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "specialists")
data class Specialist(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val specialty: String,
    val rating: Double = 5.0,
    val schedule: String = "Sun - Thu, 9:00 AM - 5:00 PM",
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)
