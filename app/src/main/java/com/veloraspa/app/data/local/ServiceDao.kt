package com.veloraspa.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {

    @Query("SELECT * FROM services ORDER BY name ASC")
    fun getAllServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE category = :category AND isActive = 1 ORDER BY name ASC")
    fun getServicesByCategory(category: String): Flow<List<ServiceEntity>>

    @Query(
        "SELECT * FROM services WHERE isActive = 1 AND " +
                "(name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') " +
                "ORDER BY name ASC"
    )
    fun searchServices(query: String): Flow<List<ServiceEntity>>

    @Query("UPDATE services SET isActive = :isActive WHERE id = :serviceId")
    suspend fun setServiceActiveStatus(serviceId: String, isActive: Boolean)

    @Delete
    suspend fun deleteService(service: ServiceEntity)

    @Query("DELETE FROM services WHERE id = :serviceId")
    suspend fun deleteServiceById(serviceId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Update
    suspend fun updateService(service: ServiceEntity)

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: String): ServiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity)
}