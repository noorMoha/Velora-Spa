package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.ServiceDao
import com.veloraspa.app.data.local.ServiceEntity
import kotlinx.coroutines.flow.Flow

class ServiceRepository(private val dao: ServiceDao) {

    val allServices: Flow<List<ServiceEntity>> = dao.getAllServices()

    val activeServices: Flow<List<ServiceEntity>> = dao.getActiveServices()

    fun search(query: String): Flow<List<ServiceEntity>> = dao.searchServices(query)

    fun filterByCategory(category: String): Flow<List<ServiceEntity>> =
        dao.getServicesByCategory(category)

    suspend fun getServiceById(serviceId: String): ServiceEntity? {
        return dao.getServiceById(serviceId)
    }

    suspend fun insertService(service: ServiceEntity) {
        dao.insertService(service)
    }

    suspend fun insertServices(services: List<ServiceEntity>) {
        dao.insertServices(services)
    }

    suspend fun updateService(service: ServiceEntity) {
        dao.updateService(service)
    }

    suspend fun setServiceActiveStatus(serviceId: String, isActive: Boolean) {
        dao.setServiceActiveStatus(serviceId, isActive)
    }

    suspend fun deleteService(service: ServiceEntity) {
        dao.deleteService(service)
    }

    suspend fun deleteServiceById(serviceId: String) {
        dao.deleteServiceById(serviceId)
    }
}
