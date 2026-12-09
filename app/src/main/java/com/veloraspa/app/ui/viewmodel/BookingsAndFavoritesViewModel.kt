package com.veloraspa.app.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.R
import com.veloraspa.app.data.local.BookingEntity
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.data.local.Favorite
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.data.repository.BookingRepository
import com.veloraspa.app.data.repository.FavoriteRepository
import com.veloraspa.app.data.repository.ServiceRepository
import com.veloraspa.app.data.repository.SpecialistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// One booking row ready for the UI (names already looked up)
data class BookingItemUi(
    val id: Int,
    val serviceName: String?,
    val specialistName: String?,
    val date: String,
    val time: String,
    val status: String
)

enum class BookingsTab { UPCOMING, HISTORY }

enum class FavoritesTab { SERVICES, SPECIALISTS }

data class BookingsAndFavoritesUiState(
    val isLoading: Boolean = true,
    val selectedBookingsTab: BookingsTab = BookingsTab.UPCOMING,
    val upcomingBookings: List<BookingItemUi> = emptyList(),
    val pastBookings: List<BookingItemUi> = emptyList(),
    val selectedFavoritesTab: FavoritesTab = FavoritesTab.SERVICES,
    val favoriteServices: List<ServiceEntity> = emptyList(),
    val favoriteSpecialists: List<Specialist> = emptyList(),
    @StringRes val messageRes: Int? = null
) {
    val visibleBookings: List<BookingItemUi>
        get() = if (selectedBookingsTab == BookingsTab.UPCOMING) upcomingBookings else pastBookings
}

class BookingsAndFavoritesViewModel(
    private val userId: Int,
    private val bookingRepository: BookingRepository,
    private val favoriteRepository: FavoriteRepository,
    private val serviceRepository: ServiceRepository,
    private val specialistRepository: SpecialistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingsAndFavoritesUiState())
    val uiState: StateFlow<BookingsAndFavoritesUiState> = _uiState.asStateFlow()

    private val clientId = userId.toString()

    init {
        viewModelScope.launch {
            seedDemoDataIfEmpty()
            observeData()
        }
    }

    private suspend fun observeData() {
        combine(
            bookingRepository.getBookingsByClient(clientId),
            favoriteRepository.getFavorites(userId),
            serviceRepository.allServices,
            specialistRepository.allSpecialists
        ) { bookings, favorites, services, specialists ->
            val servicesById = services.associateBy { it.id }
            val specialistsById = specialists.associateBy { it.id }

            val bookingItems = bookings.map { booking ->
                BookingItemUi(
                    id = booking.id,
                    serviceName = servicesById[booking.serviceId]?.name,
                    specialistName = specialistsById[booking.specialistId]?.name,
                    date = booking.date,
                    time = booking.time,
                    status = booking.status
                )
            }

            val favoriteServices = favorites
                .filter { it.itemType == Favorite.TYPE_SERVICE }
                .mapNotNull { servicesById[it.itemId.toString()] }

            val favoriteSpecialists = favorites
                .filter { it.itemType == Favorite.TYPE_SPECIALIST }
                .mapNotNull { specialistsById[it.itemId] }

            DataSnapshot(
                upcoming = bookingItems.filter { it.status.isUpcomingStatus() },
                past = bookingItems.filterNot { it.status.isUpcomingStatus() },
                favoriteServices = favoriteServices,
                favoriteSpecialists = favoriteSpecialists
            )
        }.collect { snapshot ->
            _uiState.update {
                it.copy(
                    isLoading = false,
                    upcomingBookings = snapshot.upcoming,
                    pastBookings = snapshot.past,
                    favoriteServices = snapshot.favoriteServices,
                    favoriteSpecialists = snapshot.favoriteSpecialists
                )
            }
        }
    }

    fun onBookingsTabSelected(tab: BookingsTab) {
        _uiState.update { it.copy(selectedBookingsTab = tab) }
    }

    fun onFavoritesTabSelected(tab: FavoritesTab) {
        _uiState.update { it.copy(selectedFavoritesTab = tab) }
    }

    fun onCancelBooking(bookingId: Int) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
            _uiState.update { it.copy(messageRes = R.string.bookings_cancelled_message) }
        }
    }

    fun onRemoveFavoriteService(service: ServiceEntity) {
        val itemId = service.id.toIntOrNull() ?: return
        viewModelScope.launch {
            favoriteRepository.removeFavorite(userId, itemId, Favorite.TYPE_SERVICE)
            _uiState.update { it.copy(messageRes = R.string.favorites_removed_message) }
        }
    }

    fun onRemoveFavoriteSpecialist(specialist: Specialist) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(userId, specialist.id, Favorite.TYPE_SPECIALIST)
            _uiState.update { it.copy(messageRes = R.string.favorites_removed_message) }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(messageRes = null) }
    }

    // Adds sample data the first time, so the screens are not empty
    // before the booking flow saves real bookings to Room.
    private suspend fun seedDemoDataIfEmpty() {
        if (bookingRepository.getBookingsByClient(clientId).first().isNotEmpty()) return

        specialistRepository.seedInitialDataIfEmpty()
        if (serviceRepository.allServices.first().isEmpty()) {
            serviceRepository.insertServices(DEMO_SERVICES)
        }

        val services = serviceRepository.allServices.first()
        val specialists = specialistRepository.allSpecialists.first()
        if (services.isEmpty() || specialists.isEmpty()) return

        val demoBookings = listOf(
            Triple("2026-12-15", "10:00 AM", BookingStatus.CONFIRMED),
            Triple("2026-12-18", "02:00 PM", BookingStatus.CONFIRMED),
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

        services.first().id.toIntOrNull()?.let {
            favoriteRepository.addFavorite(userId, it, Favorite.TYPE_SERVICE)
        }
        favoriteRepository.addFavorite(userId, specialists.first().id, Favorite.TYPE_SPECIALIST)
    }

    private fun String.isUpcomingStatus(): Boolean =
        this == BookingStatus.CONFIRMED || this == PENDING_STATUS

    private data class DataSnapshot(
        val upcoming: List<BookingItemUi>,
        val past: List<BookingItemUi>,
        val favoriteServices: List<ServiceEntity>,
        val favoriteSpecialists: List<Specialist>
    )

    class Factory(
        private val userId: Int,
        private val bookingRepository: BookingRepository,
        private val favoriteRepository: FavoriteRepository,
        private val serviceRepository: ServiceRepository,
        private val specialistRepository: SpecialistRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BookingsAndFavoritesViewModel::class.java)) {
                return BookingsAndFavoritesViewModel(
                    userId = userId,
                    bookingRepository = bookingRepository,
                    favoriteRepository = favoriteRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    companion object {
        private const val PENDING_STATUS = "Pending"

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
