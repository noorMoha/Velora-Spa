package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.R
import com.veloraspa.app.data.MockDataSource
import com.veloraspa.app.data.local.BookingEntity
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.data.repository.BookingRepository
import com.veloraspa.app.model.Booking
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookAppointmentUiState(
    val selectedDay: Int = 8,
    val selectedTime: String = "10:00 AM",
    val specialistName: String = "Sophia Chen",
    val specialistRole: String = "Senior Esthetician",
    val specialistRating: String = "3.9 (93)",
    val isSaving: Boolean = false,
    val bookingConfirmed: Boolean = false,
    val confirmedDate: String = "",
    val confirmedTime: String = "",
    val errorMessageResId: Int? = null
)

class BookAppointmentViewModel(
    private val userId: Int = 0,
    private val bookingRepository: BookingRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookAppointmentUiState())
    val uiState: StateFlow<BookAppointmentUiState> = _uiState.asStateFlow()

    fun onDaySelected(day: Int) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun onTimeSelected(time: String) {
        _uiState.update { it.copy(selectedTime = time) }
    }

    fun confirmBooking(
        formattedDate: String,
        serviceId: String = "1",
        specialistId: Int = 1
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessageResId = null) }
            try {
                delay(300)
                val currentState = _uiState.value
                val clientId = userId.toString()

                bookingRepository?.insertBooking(
                    BookingEntity(
                        clientId = clientId,
                        serviceId = serviceId,
                        specialistId = specialistId,
                        date = formattedDate,
                        time = currentState.selectedTime,
                        status = BookingStatus.CONFIRMED
                    )
                )

                val newBooking = Booking(
                    bookingId = "B${System.currentTimeMillis().toString().takeLast(4)}",
                    serviceName = "Spa Treatment",
                    specialistName = currentState.specialistName,
                    date = formattedDate,
                    time = currentState.selectedTime,
                    status = BookingStatus.CONFIRMED
                )
                MockDataSource.bookingsList.add(newBooking)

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
        private val bookingRepository: BookingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BookAppointmentViewModel::class.java)) {
                return BookAppointmentViewModel(
                    userId = userId,
                    bookingRepository = bookingRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}