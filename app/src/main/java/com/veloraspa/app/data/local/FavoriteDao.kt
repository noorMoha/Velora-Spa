package com.veloraspa.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun getFavoritesByUser(userId: Int): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND itemType = :itemType ORDER BY createdAt DESC")
    fun getFavoritesByType(userId: Int, itemType: String): Flow<List<Favorite>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND itemId = :itemId AND itemType = :itemType)")
    fun isFavorite(userId: Int, itemId: Int, itemType: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: Favorite)

    @Delete
    suspend fun delete(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE userId = :userId AND itemId = :itemId AND itemType = :itemType")
    suspend fun removeFavorite(userId: Int, itemId: Int, itemType: String)
}
