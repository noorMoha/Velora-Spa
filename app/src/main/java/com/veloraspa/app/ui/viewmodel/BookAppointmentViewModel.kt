package com.veloraspa.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.R
import com.veloraspa.app.data.local.BookingEntity
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.data.local.VeloraDatabase
import com.veloraspa.app.data.repository.BookingRepository
import com.veloraspa.app.data.repository.ServiceRepository
import com.veloraspa.app.data.repository.SpecialistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookAppointmentUiState(
    val selectedDay: Int = 8,
    val selectedTime: String = "10:00 AM",
    val serviceName: String = "Spa Treatment",
    val specialistName: String = "Sophia Chen",
    val specialistRole: String = "Senior Esthetician",
    val specialistRating: String = "4.8",
    val isSaving: Boolean = false,
    val bookingConfirmed: Boolean = false,
    val confirmedDate: String = "",
    val confirmedTime: String = "",
    val errorMessageResId: Int? = null
)

class BookAppointmentViewModel(
    private val userId: Int,
    private val serviceId: String,
    private val specialistId: Int,
    private val bookingRepository: BookingRepository,
    private val serviceRepository: ServiceRepository,
    private val specialistRepository: SpecialistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookAppointmentUiState())
    val uiState: StateFlow<BookAppointmentUiState> = _uiState.asStateFlow()

    init {
        loadSelectionDetails()
    }

    private fun loadSelectionDetails() {
        viewModelScope.launch {
            val service = serviceRepository.getServiceById(serviceId)
            val specialists = specialistRepository.allSpecialists.firstOrNull().orEmpty()
            val specialist = specialists.find { it.id == specialistId } ?: specialists.firstOrNull()

            _uiState.update { state ->
                state.copy(
                    serviceName = service?.name ?: state.serviceName,
                    specialistName = specialist?.name ?: state.specialistName,
                    specialistRole = specialist?.specialty ?: state.specialistRole,
                    specialistRating = specialist?.rating?.toString() ?: state.specialistRating
                )
            }
        }
    }

    fun onDaySelected(day: Int) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun onTimeSelected(time: String) {
        _uiState.update { it.copy(selectedTime = time) }
    }

    fun confirmBooking(formattedDate: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessageResId = null) }
            try {
                val currentState = _uiState.value
                val newBooking = BookingEntity(
                    clientId = userId.toString(),
                    serviceId = serviceId,
                    specialistId = specialistId,
                    date = formattedDate,
                    time = currentState.selectedTime,
                    status = BookingStatus.CONFIRMED
                )
                bookingRepository.insertBooking(newBooking)

                _uiState.update { state ->
                    state.copy(
                        isSaving = false,
                        bookingConfirmed = true,
                        confirmedDate = formattedDate,
                        confirmedTime = state.selectedTime
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessageResId = R.string.book_appointment_error_save
                    )
                }
            }
        }
    }

    fun consumeBookingConfirmedEvent() {
        _uiState.update { it.copy(bookingConfirmed = false) }
    }

    class Factory(
        private val userId: Int,
        private val serviceId: String,
        private val specialistId: Int,
        private val bookingRepository: BookingRepository,
        private val serviceRepository: ServiceRepository,
        private val specialistRepository: SpecialistRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BookAppointmentViewModel::class.java)) {
                return BookAppointmentViewModel(
                    userId = userId,
                    serviceId = serviceId,
                    specialistId = specialistId,
                    bookingRepository = bookingRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    companion object {
        fun provideFactory(
            context: Context,
            userId: Int = 0,
            serviceId: String = "1",
            specialistId: Int = 1
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = VeloraDatabase.getDatabase(context)
                return BookAppointmentViewModel(
                    userId = userId,
                    serviceId = serviceId,
                    specialistId = specialistId,
                    bookingRepository = BookingRepository(db.bookingDao()),
                    serviceRepository = ServiceRepository(db.serviceDao()),
                    specialistRepository = SpecialistRepository(db.specialistDao())
                ) as T
            }
        }
    }
}