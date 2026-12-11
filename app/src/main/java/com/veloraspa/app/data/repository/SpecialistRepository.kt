package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.data.local.SpecialistDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SpecialistRepository(private val dao: SpecialistDao) {

    val allSpecialists: Flow<List<Specialist>> = dao.getAllSpecialists()

    fun search(query: String): Flow<List<Specialist>> = dao.searchSpecialists(query)

    suspend fun seedInitialDataIfEmpty() {
        if (dao.getAllSpecialists().first().isEmpty()) {
            dao.insert(
                Specialist(
                    name = "Evelyn Vance",
                    specialty = "Lead Massage Specialist",
                    rating = 4.5,
                    schedule = "Sun - Thu, 9:00 AM - 5:00 PM",
                    isActive = true
                )
            )
            dao.insert(
                Specialist(
                    name = "Sophia Chen",
                    specialty = "Senior Esthetician",
                    rating = 3.9,
                    schedule = "Mon - Fri, 11:00 AM - 7:00 PM",
                    isActive = true
                )
            )
            dao.insert(
                Specialist(
                    name = "Elena Rostova",
                    specialty = "Body Care Expert",
                    rating = 4.3,
                    schedule = "Sat - Wed, 10:00 AM - 6:00 PM",
                    isActive = false
                )
            )
        }
    }

    suspend fun add(
        name: String,
        specialty: String,
        schedule: String,
        isActive: Boolean = true
    ) {
        dao.insert(
            Specialist(
                name = name,
                specialty = specialty,
                schedule = schedule,
                isActive = isActive
            )
        )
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