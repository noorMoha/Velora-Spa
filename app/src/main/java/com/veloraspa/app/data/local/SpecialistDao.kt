package com.veloraspa.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialistDao {

    @Query("SELECT * FROM specialists ORDER BY id")
    fun getAllSpecialists(): Flow<List<Specialist>>

    @Query("SELECT * FROM specialists WHERE name LIKE '%' || :query || '%' OR specialty LIKE '%' || :query || '%'")
    fun searchSpecialists(query: String): Flow<List<Specialist>>

    @Insert
    suspend fun insert(specialist: Specialist)

    @Update
    suspend fun update(specialist: Specialist)

    @Delete
    suspend fun delete(specialist: Specialist)

    @Query("SELECT COUNT(*) FROM specialists WHERE is_active = 1")
    fun getActiveSpecialistsCount(): Flow<Int>
}