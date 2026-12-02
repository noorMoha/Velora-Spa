package com.veloraspa.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["userId", "itemId", "itemType"], unique = true)]
)
data class Favorite(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val itemId: Int,
    // "SERVICE" or "SPECIALIST"
    val itemType: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_SERVICE = "SERVICE"
        const val TYPE_SPECIALIST = "SPECIALIST"
    }
}
