package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.BookingEntity
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.data.local.Favorite
import com.veloraspa.app.data.local.ServiceEntity
import kotlinx.coroutines.flow.first

// Adds sample data the first time, so the bookings screens are not empty
// before the booking flow saves real bookings to Room.
class DemoDataSeeder(
    private val bookingRepository: BookingRepository,
    private val favoriteRepository: FavoriteRepository,
    private val serviceRepository: ServiceRepository,
    private val specialistRepository: SpecialistRepository
) {

    // Seeds bookings and favorites for one client if that client has no bookings yet
    suspend fun seedForClientIfEmpty(userId: Int) {
        val clientId = userId.toString()
        if (bookingRepository.getBookingsByClient(clientId).first().isNotEmpty()) return
        if (insertDemoBookings(clientId)) {
            insertDemoFavorites(userId)
        }
    }

    // Seeds bookings for the admin view if the whole bookings table is empty
    suspend fun seedIfNoBookings() {
        if (bookingRepository.getAllBookings().first().isNotEmpty()) return
        insertDemoBookings(GUEST_CLIENT_ID)
    }

    private suspend fun insertDemoBookings(clientId: String): Boolean {
        specialistRepository.seedInitialDataIfEmpty()
        if (serviceRepository.allServices.first().isEmpty()) {
            serviceRepository.insertServices(DEMO_SERVICES)
        }

        val services = serviceRepository.allServices.first()
        val specialists = specialistRepository.allSpecialists.first()
        if (services.isEmpty() || specialists.isEmpty()) return false

        val demoBookings = listOf(
            Triple("2026-12-15", "10:00 AM", BookingStatus.CONFIRMED),
            Triple("2026-12-18", "02:00 PM", BookingStatus.PENDING),
            Triple("2026-11-28", "11:30 AM", BookingStatus.COMPLETED),
            Triple("2026-11-20", "04:00 PM", BookingStatus.CANCELLED)
        )
        demoBookings.forEachIndexed { index, (date, time, status) ->
            bookingRepository.insertBooking(
                BookingEntity(
                    clientId = clientId,
                    serviceId = services[index % services.size].id,
                    specialistId = specialists[index % specialists.size].id,
                    date = date,
                    time = time,
                    status = status
                )
            )
        }
        return true
    }

    private suspend fun insertDemoFavorites(userId: Int) {
        val services = serviceRepository.allServices.first()
        val specialists = specialistRepository.allSpecialists.first()
        services.firstOrNull()?.id?.toIntOrNull()?.let {
            favoriteRepository.addFavorite(userId, it, Favorite.TYPE_SERVICE)
        }
        specialists.firstOrNull()?.let {
            favoriteRepository.addFavorite(userId, it.id, Favorite.TYPE_SPECIALIST)
        }
    }

    companion object {
        private const val GUEST_CLIENT_ID = "0"

        private val DEMO_SERVICES = listOf(
            ServiceEntity(
                id = "1",
                name = "Signature Massage",
                category = "Massage",
                price = 90.0,
                duration = "60 min",
                description = "Experience ultimate relaxation with our signature treatment."
            ),
            ServiceEntity(
                id = "2",
                name = "Rose Facial",
                category = "Facials",
                price = 75.0,
                duration = "45 min",
                description = "Nourishing facial treatment using organic rose extracts."
            ),
            ServiceEntity(
                id = "3",
                name = "Warm Bamboo Massage",
                category = "Massage",
                price = 110.0,
                duration = "75 min",
                description = "A soothing massage using warm bamboo sticks."
            )
        )
    }
}
