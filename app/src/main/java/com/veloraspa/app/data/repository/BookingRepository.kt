package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.BookingDao
import com.veloraspa.app.data.local.BookingEntity
import com.veloraspa.app.data.local.BookingStatus
import kotlinx.coroutines.flow.Flow

class BookingRepository(private val bookingDao: BookingDao) {
    suspend fun insertBooking(booking: BookingEntity) {
        bookingDao.insertBooking(booking)
    }

    fun getAllBookings(): Flow<List<BookingEntity>> = bookingDao.getAllBookings()

    fun getBookingsByClient(clientId: String): Flow<List<BookingEntity>> =
        bookingDao.getBookingsByClient(clientId)

    fun getBookingsByStatus(status: String): Flow<List<BookingEntity>> =
        bookingDao.getBookingsByStatus(status)

    fun getBookingById(bookingId: Int): Flow<BookingEntity?> =
        bookingDao.getBookingById(bookingId)

    suspend fun confirmBooking(bookingId: Int) {
        bookingDao.updateBookingStatus(bookingId, BookingStatus.CONFIRMED)
    }

    suspend fun completeBooking(bookingId: Int) {
        bookingDao.updateBookingStatus(bookingId, BookingStatus.COMPLETED)
    }

    suspend fun cancelBooking(bookingId: Int) {
        bookingDao.updateBookingStatus(bookingId, BookingStatus.CANCELLED)
    }
}
