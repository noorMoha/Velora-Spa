package com.veloraspa.app.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.R
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.data.repository.BookingRepository
import com.veloraspa.app.data.repository.DemoDataSeeder
import com.veloraspa.app.data.repository.FavoriteRepository
import com.veloraspa.app.data.repository.ServiceRepository
import com.veloraspa.app.data.repository.SpecialistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Filter chips on the admin All Appointments screen
enum class AppointmentFilter(val status: String?, @StringRes val labelRes: Int) {
    ALL(null, R.string.appointments_filter_all),
    PENDING(BookingStatus.PENDING, R.string.bookings_status_pending),
    CONFIRMED(BookingStatus.CONFIRMED, R.string.bookings_status_confirmed),
    COMPLETED(BookingStatus.COMPLETED, R.string.bookings_status_completed),
    CANCELLED(BookingStatus.CANCELLED, R.string.bookings_status_cancelled)
}

data class AllAppointmentsUiState(
    val isLoading: Boolean = true,
    val selectedFilter: AppointmentFilter = AppointmentFilter.ALL,
    val appointments: List<BookingItemUi> = emptyList(),
    @StringRes val messageRes: Int? = null
) {
    val visibleAppointments: List<BookingItemUi>
        get() = selectedFilter.status?.let { status ->
            appointments.filter { it.status == status }
        } ?: appointments
}

class AllAppointmentsViewModel(
    private val bookingRepository: BookingRepository,
    private val favoriteRepository: FavoriteRepository,
    private val serviceRepository: ServiceRepository,
    private val specialistRepository: SpecialistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AllAppointmentsUiState())
    val uiState: StateFlow<AllAppointmentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            DemoDataSeeder(
                bookingRepository, favoriteRepository, serviceRepository, specialistRepository
            ).seedIfNoBookings()
            observeAppointments()
        }
    }

    private suspend fun observeAppointments() {
        combine(
            bookingRepository.getAllBookings(),
            serviceRepository.allServices,
            specialistRepository.allSpecialists
        ) { bookings, services, specialists ->
            val servicesById = services.associateBy { it.id }
            val specialistsById = specialists.associateBy { it.id }
            bookings.map { booking ->
                BookingItemUi(
                    id = booking.id,
                    serviceName = servicesById[booking.serviceId]?.name,
                    specialistName = specialistsById[booking.specialistId]?.name,
                    date = booking.date,
                    time = booking.time,
                    status = booking.status
                )
            }
        }.collect { items ->
            _uiState.update { it.copy(isLoading = false, appointments = items) }
        }
    }

    fun onFilterSelected(filter: AppointmentFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onConfirm(bookingId: Int) {
        viewModelScope.launch {
            bookingRepository.confirmBooking(bookingId)
            _uiState.update { it.copy(messageRes = R.string.appointments_confirmed_message) }
        }
    }

    fun onComplete(bookingId: Int) {
        viewModelScope.launch {
            bookingRepository.completeBooking(bookingId)
            _uiState.update { it.copy(messageRes = R.string.appointments_completed_message) }
        }
    }

    fun onCancel(bookingId: Int) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
            _uiState.update { it.copy(messageRes = R.string.bookings_cancelled_message) }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(messageRes = null) }
    }

    class Factory(
        private val bookingRepository: BookingRepository,
        private val favoriteRepository: FavoriteRepository,
        private val serviceRepository: ServiceRepository,
        private val specialistRepository: SpecialistRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AllAppointmentsViewModel::class.java)) {
                return AllAppointmentsViewModel(
                    bookingRepository = bookingRepository,
                    favoriteRepository = favoriteRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
