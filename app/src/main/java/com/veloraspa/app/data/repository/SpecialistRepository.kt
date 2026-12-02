package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.data.local.SpecialistDao
import kotlinx.coroutines.flow.Flow

class SpecialistRepository(private val dao: SpecialistDao) {

    val allSpecialists: Flow<List<Specialist>> = dao.getAllSpecialists()

    fun search(query: String): Flow<List<Specialist>> = dao.searchSpecialists(query)

    suspend fun add(name: String, specialty: String, schedule: String) {
        dao.insert(Specialist(name = name, specialty = specialty, schedule = schedule))
    }

    suspend fun setActive(specialist: Specialist, active: Boolean) {
        dao.update(specialist.copy(isActive = active))
    }

    suspend fun update(specialist: Specialist) {
        dao.update(specialist)
    }

    suspend fun delete(specialist: Specialist) {
        dao.delete(specialist)
    }
}